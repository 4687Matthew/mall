package com.mall.order.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.cart.model.Sku;
import com.mall.api.common.interfaces.Priceable;
import com.mall.api.order.entity.OrderHeader;
import com.mall.api.order.entity.enums.OrderStatus;
import com.mall.api.product.dto.DeductStockDTO;
import com.mall.api.product.feign.SkuFeignClient;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.exception.BizException;
import com.mall.order.client.AsyncOrderClient;
import com.mall.order.dto.submitOrderDto;
import com.mall.order.entity.OrderAddress;
import com.mall.order.entity.OrderItem;
import com.mall.order.mapper.OrderAddressMapper;
import com.mall.order.mapper.OrderHeaderMapper;
import com.mall.order.mapper.OrderItemMapper;
import com.mall.order.service.IOrderHeaderService;
import com.mall.order.vo.OrderResult;
import com.mall.order.vo.OrderSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 订单头表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
@Service
@RequiredArgsConstructor
public class OrderHeaderServiceImpl extends ServiceImpl<OrderHeaderMapper, OrderHeader> implements IOrderHeaderService {

    private final AsyncOrderClient asyncOrderClient;

    private final OrderHeaderMapper orderHeaderMapper;

    private final OrderAddressMapper orderAddressMapper;

    private final OrderItemMapper orderItemMapper;

    private final SkuFeignClient skuFeignClient;

    @Override
    public OrderResult creatOrder() {
        // 并行发起两个远程调用
        CompletableFuture<List<Sku>> skuFuture = asyncOrderClient.getSkus();
        CompletableFuture<List<UserAddressDto>> addrFuture = asyncOrderClient.getAddresses();

        // 等待全部完成（最多等 3 秒，可自定义）
        try {
            CompletableFuture.allOf(skuFuture, addrFuture).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException("聚合远程数据超时", e);
        }

        // 获取结果
        List<Sku> skus = skuFuture.join();
        List<UserAddressDto> addresses = addrFuture.join();

        // 2. 组装返回对象
        return OrderResult.builder()
                .goods(skus)
                .userAddresses(addresses)
                .summary(buildOrderSummary(skus))
                .build();
    }

    /**
     * 纯函数：根据商品列表计算订单金额汇总
     */
    @Override
    public OrderSummary buildOrderSummary(List<? extends Priceable> skus) {

        skus.forEach(Priceable::calc);

        // 1. 总件数
        int goodsCount = skus.stream()
                .mapToInt(s -> s.getCount() == null ? 0 : s.getCount())
                .sum();

        // 2. 商品总价（分）
        Long totalFee = skus.stream()
                .mapToLong(s -> s.getTotalPrice() == null ? 0L : s.getTotalPrice())
                .sum();

        // 3. 运费（分）——这里先按 0，后续可按模板/地址调整
        Long postFee = 0L;

        // 4. 应付总额（分）
        Long payFee = totalFee + postFee;

        return OrderSummary.builder()
                .goodsCount(goodsCount)
                .totalPrice(totalFee)
                .postFee(postFee)
                .totalPayPrice(payFee)
                .build();
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public String submitOrder(submitOrderDto dto) {
        /* ---------- 1. 基础校验 ---------- */
        if (dto.getGoods() == null || dto.getGoods().isEmpty()) {
            throw new BizException("商品不能为空");
        }
        if (dto.getTotalAmount() == null || dto.getTotalAmount() <= 0) {
            throw new BizException("订单金额非法");
        }
        String userId = StpUtil.getLoginId().toString();
        Byte payType = dto.getPayType();

        /* ---------- 2. 商品信息校验 + 算价 ---------- */
        List<DeductStockDTO> toDeductList = dto.getGoods()
                .stream()
                .map(g -> new DeductStockDTO(g.getId(), g.getCount()))
                .toList();

        List<DeductStockDTO> deductStockDTOS = skuFeignClient.deductStockBatch(toDeductList);

        Map<String, Long> priceMap = deductStockDTOS.stream()
                .collect(Collectors.toMap(DeductStockDTO::getId, DeductStockDTO::getPrice));

        List<OrderItem> itemList = new ArrayList<>(dto.getGoods().size());
        long calcTotal = 0L;

        for (Sku dbSku : dto.getGoods()) {
            // 用数据库实时价，而不再是前端传来的价格
            long realPrice = priceMap.getOrDefault(dbSku.getId(), dbSku.getPrice());

            OrderItem item = OrderItem.builder()
                    .orderId(null)
                    .spuId(dbSku.getSpuId())
                    .skuId(dbSku.getId())
                    .skuTitle(dbSku.getName())
                    .skuImage(dbSku.getImage())
                    .attrsText(dbSku.getAttrMap().toString())
                    .price(realPrice)
                    .count(dbSku.getCount())
                    .totalAmount(realPrice * dbSku.getCount())
                    .build();

            itemList.add(item);
            calcTotal += item.getTotalAmount();
        }

        /* ---------- 3. 订单总价校验 ---------- */
        if (calcTotal != dto.getTotalAmount()) {
            log.warn("calcTotal is " + calcTotal + "totalAmount is " + dto.getTotalAmount());
            throw new BizException("订单金额校验失败，请刷新后重试");
        }

        // 把地址转成快照对象
        OrderAddress snapshot = dto.getAddress();
        snapshot.setUserId(userId);

        /* ---------- 5. 订单号 & 订单头 ---------- */
        OrderHeader header = getOrderHeader(userId, calcTotal, payType);
        orderHeaderMapper.insert(header);

        String orderId = header.getId();
        snapshot.setOrderId(orderId);
        orderAddressMapper.insert(snapshot);

        /* ---------- 6. 订单项 + 回填 order_id ---------- */
        itemList.forEach(i -> i.setOrderId(orderId));
        orderItemMapper.insert(itemList);

        return header.getId();
    }

    @Override
    public void updateStatusById(String orderId, OrderStatus orderStatus) {
        int rows = baseMapper.updateStatusById(orderId, OrderStatus.WAIT_DELIVER.getCode());
        if (rows == 0) {
            // ① 记录告警，② 抛业务异常触发重试或人工介入
            log.warn("[OrderHeader状态更新] 未匹配到任何行，orderNo=" + orderId);
            throw new BizException("商品状态更新失败");
        }
    }

    /**
     * 根据订单ID列表，一次性查询所有订单项并按orderId分组
     */
    @Override
    public Map<String, List<OrderItem>> getItemMapByOrderIds(List<String> orderIds) {
        if (CollectionUtils.isEmpty(orderIds)) {
            return Collections.emptyMap();
        }
        List<OrderItem> items = orderItemMapper.listByOrderIds(Set.copyOf(orderIds));
        return items.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));
    }

    @Override
    public OrderAddress getOrderAddress(String id) {
        return orderAddressMapper.selectByOrderId(id);
    }

    @Override
    public void updateRefundStatus(OrderHeader orderHeader) {
        baseMapper.update(null,
                new LambdaUpdateWrapper<OrderHeader>()
                        .eq(OrderHeader::getId, orderHeader.getId())
                        .set(OrderHeader::getStatus, orderHeader.getStatus())
                        .set(OrderHeader::getUpdatedTime, LocalDateTime.now()));
    }

    private static OrderHeader getOrderHeader(String userId, long calcTotal, Byte payType) {
        String orderNo = IdUtil.getSnowflakeNextIdStr(); // hutool 雪花
        return OrderHeader.builder()
                .orderNo(orderNo)
                .userId(userId)
                .totalAmount(calcTotal)
                .payAmount(calcTotal)   // 暂无优惠，实付=总价
                .freightAmount(0L)      // 可扩展运费模块
                .payType(payType)  // 1-在线支付
                .status(OrderStatus.WAIT_PAYMENT.getCode())           // 1-待付款
                .createdTime(null)
                .updatedTime(null)  // 与 createdAt 同值
                .build();
    }

}

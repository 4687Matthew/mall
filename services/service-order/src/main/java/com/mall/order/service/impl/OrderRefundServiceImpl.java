package com.mall.order.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.order.entity.OrderRefund;
import com.mall.api.order.entity.enums.RefundStatus;
import com.mall.order.mapper.OrderRefundMapper;
import com.mall.order.service.IOrderRefundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-11-20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderRefundServiceImpl extends ServiceImpl<OrderRefundMapper, OrderRefund> implements IOrderRefundService {

    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public String creatRefund(String orderId) {
        String userId = StpUtil.getLoginId().toString();

        /* ===== 1. 幂等：同一用户+同一订单 只允许一条“未终态”退款 ===== */
        LambdaQueryWrapper<OrderRefund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderRefund::getOrderId, orderId)
                .eq(OrderRefund::getUserId, userId)
                .in(OrderRefund::getStatus,
                        RefundStatus.APPLYING.getCode(),
                        RefundStatus.SUCCESS.getCode());

        OrderRefund exist = baseMapper.selectOne(wrapper);

        if (exist != null) {
            log.warn("[creatRefund] 订单 {} 已存在未终态退款单 {}", orderId, exist.getId());
            // 把原单号再发一次，下游用 id 做幂等
            Message<String> message = MessageBuilder.withPayload(JSON.toJSONString(exist)).build();
            rocketMQTemplate.sendMessageInTransaction("refundApplying", message, null);
            return "退款处理中";   // 返回原业务单号
        }

        /* ===== 3. 不存在 → 创建新单并发送 ===== */
        OrderRefund orderRefund = new OrderRefund();
        orderRefund.setUserId(userId);
        orderRefund.setOrderId(orderId);
        orderRefund.setStatus(RefundStatus.APPLYING.getCode());
        baseMapper.insert(orderRefund);

        Message<String> message = MessageBuilder.withPayload(JSON.toJSONString(orderRefund)).build();
        rocketMQTemplate.sendMessageInTransaction("refundApplying", message, null);

        return "退款处理中";
    }

    @Override
    public void updateRefundStatus(OrderRefund dto) {
        baseMapper.update(null,
                new LambdaUpdateWrapper<OrderRefund>()
                        .eq(OrderRefund::getId, dto.getId())
                        .set(OrderRefund::getStatus, dto.getStatus())
                        .set(OrderRefund::getUpdateTime, LocalDateTime.now()));
    }
}

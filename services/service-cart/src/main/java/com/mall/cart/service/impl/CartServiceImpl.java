package com.mall.cart.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.model.Cart;
import com.mall.api.cart.model.Sku;
import com.mall.api.cart.model.Spu;
import com.mall.cart.dto.SpuCount;
import com.mall.cart.mapper.CartMapper;
import com.mall.cart.mapper.SpuMapper;
import com.mall.cart.service.ICartService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Example;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CartServiceImpl implements ICartService {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private SpuMapper spuMapper;

    @Resource
    private MongoTemplate mongoTemplate;

    @Override
    public void add(CartDTO cartDTO) {
        log.info("cart 读取 token = {}", StpUtil.getTokenValue());
        log.info("cart 反查 id   = {}", StpUtil.getLoginIdDefaultNull());
        String loginId = StpUtil.getLoginId().toString();
        Spu spu = new Spu(cartDTO.getSpuId(),cartDTO.getData(),cartDTO.getSaleProperties());
        spuMapper.save(spu);
        Cart cart = new Cart(loginId + cartDTO.getSkuId(),
                loginId,
                cartDTO.getSkuId(),
                cartDTO.getSpuId(),
                cartDTO.getStock(),
                cartDTO.getCount(),
                cartDTO.getIsEffective(),
                cartDTO.getSelected(),
                cartDTO.getIsSeckill()
        );
        cartMapper.save(cart);
    }

    @Override
    public List<CartDTO> find() {
        log.info("find cart 读取 token = {}", StpUtil.getTokenValue());
        log.info("cart 反查 id   = {}", StpUtil.getLoginIdDefaultNull());
        Object loginId = StpUtil.getLoginId();
        // 1. 按 userName 查购物车
        Cart probe = new Cart();
        probe.setUserName(loginId.toString());
        Example<Cart> ex = Example.of(probe);
        List<Cart> carts = cartMapper.findAll(ex);

        if (carts.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 一次性把需要用到的 spu 全部查出来（避免 N+1）
        List<String> spuIds = carts.stream()
                .map(Cart::getSpuId)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Spu> spuMap = spuMapper.findAllById(spuIds)
                .stream()
                .collect(Collectors.toMap(Spu::get_id, Function.identity()));

        // 3. 拼装 DTO
        return carts.stream()
                .map(cart -> {
                    Spu spu = spuMap.get(cart.getSpuId());
                    CartDTO dto = new CartDTO();
                    dto.set_id(cart.get_id());
                    dto.setUserName(cart.getUserName());
                    dto.setSkuId(cart.getSkuId());
                    dto.setSpuId(cart.getSpuId());
                    dto.setIsEffective(cart.getIsEffective());
                    dto.setStock(cart.getStock());
                    dto.setCount(cart.getCount());
                    dto.setSelected(cart.getSelected());
                    if (spu != null) {
                        dto.setData(spu.getData());
                        dto.setSaleProperties(spu.getSaleProperties());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Sku> summary() {
        log.info("summary cart 读取 token = {}", StpUtil.getTokenValue());
        log.info("cart 反查 id   = {}", StpUtil.getLoginIdDefaultNull());
        return this.find()
                .stream()
                .flatMap(cartDTO -> cartDTO.getData()
                        .stream()
                        .filter(sku -> Objects.equals(sku.getId(), cartDTO.getSkuId()))
                        .peek(sku -> {
                            sku.setCount(cartDTO.getCount());
                        }))
                .collect(Collectors.toList());
    }

    @Override
    public void update(Cart cart) {
        String id = cart.getUserName() + cart.getSkuId();

        Update update = new Update();
        if (cart.getCount() != null) {
            update.set("count", cart.getCount());
        }
        if (cart.getSelected() != null) {
            update.set("selected", cart.getSelected());
        }

        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(id)),
                update,
                Cart.class
        );
    }

    @Override
    public void delete(List<String> skuIds) {
        // 参数校验：空列表直接返回，避免后续无意义查询
        log.info("skuIds---------------------------{}",skuIds);
        if (skuIds == null || skuIds.isEmpty()) {
            return;
        }
        String loginId = StpUtil.getLoginId().toString();
        log.info("cart 反查 id   = {}", loginId);
        /* 1. 构造购物车主键并批量删除 */
        List<String> cartIds = skuIds.stream()
                .map(sku -> loginId + sku)
                .toList();

        /* 2. 取出这些 SKU 对应的所有 SPU ID，用于后续聚合统计 */
        Set<String> spuIds = cartMapper.findAllBySkuIdIn(skuIds)
                .stream()
                .map(Cart::getSpuId)
                .collect(Collectors.toSet());

        cartMapper.deleteAllById(cartIds);          // 物理删除购物车记录

        // 如果删除的 SKU 已经找不到对应 SPU，则无需再走后续清理逻辑
        if (spuIds.isEmpty()) {
            return;
        }

        /* 3. 统计每个 SPU 在购物车中还剩余多少 SKU（聚合查询） */
        // ① 调用 MongoDB 聚合：按 spuId 分组计数
        // ② 把聚合结果转成 Map<spuId, count>
        Map<String, Long> hitMap = cartMapper.countRemainingSkuBySpuIds(spuIds).stream()
                .collect(Collectors.toMap(SpuCount::get_id, SpuCount::getCount));

        // ③ 用参数 spuIds 补零：没出现的 SPU 剩余数量记为 0
        Map<String, Long> spuRemainCount = spuIds.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        spuId -> hitMap.getOrDefault(spuId, 0L)));

        /* 4. 清理“已经没有 SKU 留在购物车”的 SPU */
        List<String> needDeleteSpuIds = spuIds.stream()
                .filter(spuId -> spuRemainCount.get(spuId) == 0) // 剩余数为 0
                .toList();

        if (!needDeleteSpuIds.isEmpty()) {
            spuMapper.deleteAllById(needDeleteSpuIds); // 物理删除 SPU 记录
        }
    }

    @Override
    public void checkAllCart(List<String> skuIds, Boolean selected) {
        String loginId = StpUtil.getLoginId().toString();
        List<String> result = skuIds.stream()
                .map(item -> loginId + item)
                .toList();

        Update update = new Update();
        if (selected != null) {
            update.set("selected", selected);
        }

        mongoTemplate.updateMulti(
                Query.query(Criteria.where("_id").in(result)),
                update,
                Cart.class
        );
    }

    //修改sku规格
    @Override
    public void updateCartSku(String oldSkuId, String newSkuId) {
        Cart bySkuId = cartMapper.findBySkuId(oldSkuId);
        cartMapper.delete(bySkuId);
        bySkuId.setSkuId(newSkuId);
        bySkuId.set_id("test"+newSkuId);
        cartMapper.save(bySkuId);
    }

}


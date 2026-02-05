package com.mall.pay.listener;

import com.alibaba.fastjson2.JSON;
import com.mall.pay.entity.OrderPay;
import com.mall.pay.mapper.OrderPayMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RocketMQTransactionListener
public class OrderPayListener implements RocketMQLocalTransactionListener {

    @Resource
    private OrderPayMapper orderPayMapper;

    @Override
    public RocketMQLocalTransactionState executeLocalTransaction(Message message, Object arg) {
        try {
            OrderPay orderPay = JSON.parseObject(
                    new String((byte[]) message.getPayload(), StandardCharsets.UTF_8),
                    OrderPay.class);
            log.info("【本地事务开始】插入订单支付记录：{}", orderPay);
            orderPayMapper.insert(orderPay);          // ② 本地事务
            return RocketMQLocalTransactionState.COMMIT;
        } catch (Exception e) {
            log.error("【本地事务失败】回滚消息", e);
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }

    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message message) {
        // ③ 回查：根据业务主键判是否写入成功
        OrderPay orderPay = JSON.parseObject(
                new String((byte[]) message.getPayload(), StandardCharsets.UTF_8),
                OrderPay.class);

        return orderPayMapper.selectById(orderPay.getId()) != null
                ? RocketMQLocalTransactionState.COMMIT
                : RocketMQLocalTransactionState.ROLLBACK;
    }
}

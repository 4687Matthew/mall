package com.mall.cart.listener;

import com.alibaba.fastjson2.JSON;
import com.mall.api.order.feign.OrderFeignClient;
import com.mall.cart.service.ICartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "paySuccess",consumerGroup = "cart-paySuccess")
public class PaySuccessListener implements RocketMQListener<String>, RocketMQPushConsumerLifecycleListener {

    private final OrderFeignClient orderFeignClient;

    private final ICartService cartService;

    @Override
    public void onMessage(String o) {
        log.info("onMessage");
    }

    @Override
    public void prepareStart(DefaultMQPushConsumer defaultMQPushConsumer) {
        defaultMQPushConsumer.registerMessageListener(new MessageListenerConcurrently() {
            @Override
            public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> list, ConsumeConcurrentlyContext consumeConcurrentlyContext) {
                log.info("[cart-paySuccess监听事务开始]");
                for (MessageExt msg : list) {
                    String result = new String(msg.getBody(), StandardCharsets.UTF_8);
                    Map<String,String> map = JSON.parseObject(result, Map.class);
                    List<String> skuIds = orderFeignClient.getSkuIdByOrderId(map.get("orderId")).getResult();
                    log.warn("skuIds--------------------------->{}",skuIds);
                    cartService.delete(skuIds);
                }
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            }
        });
    }

}

package com.mall.pay.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.mall.api.order.entity.OrderHeader;
import com.mall.api.order.entity.OrderRefund;
import com.mall.api.order.entity.enums.OrderStatus;
import com.mall.api.order.entity.enums.RefundStatus;
import com.mall.api.order.feign.OrderFeignClient;
import com.mall.pay.entity.OrderPay;
import com.mall.pay.service.IOrderPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = "refundApplying",
        consumerGroup = "pay-refundApplying",
        maxReconsumeTimes = 3,          // 最多重试 5 次
        consumeMode = ConsumeMode.CONCURRENTLY)
public class RefundApplyingListener implements RocketMQListener<String>, RocketMQPushConsumerLifecycleListener {

    private final IOrderPayService orderPayService;          // 建议用接口
    private final OrderFeignClient orderFeignClient;
    private final AlipayClient alipayClient;
    private final SimpMessagingTemplate ws;

    @Override
    public void onMessage(String body) {
        log.info("onMessage");
    }

    @Override
    public void prepareStart(DefaultMQPushConsumer consumer) {
        consumer.registerMessageListener((MessageListenerConcurrently) (list, context) -> {
            for (MessageExt msg : list) {
                String body = new String(msg.getBody(), StandardCharsets.UTF_8);
                log.info("[refundApplying] 收到消息 {}", body);
                try {
                    handleRefund(body);
                } catch (Exception e) {
                    log.error("[refundApplying] 处理失败，稍后重试", e);
                    return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                }
            }
            return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
        });
    }

    /**
     * {
     *   "timestamp": "2025-11-24T22:16:56.441+08:00",
     *   "method": "alipay.trade.refund",
     *   "result": "SUCCESS",
     *   "code": "10000",
     *   "msg": null,
     *   "sub_code": null,
     *   "sub_msg": null,
     *   "trade_no": "2025112422001447250508903987",
     *   "out_request_no": "RF1992960622683377666",
     *   "refund_amount": "7427.98",
     *   "refund_fee": "7427.98",
     *   "send_back_fee": "0.00",
     *   "trace_id": "06022481176399381528162911372528",
     *   "duration_ms": 1672,
     *   "sign_verified": true
     * }
     */
    private void handleRefund(String body) {
        OrderRefund orderRefund = JSON.parseObject(body, OrderRefund.class);
        String refundId = orderRefund.getId();

        /* ===== 1. 幂等 ===== */
        if (orderFeignClient.refundExists(refundId).getResult()) {
            log.warn("[refundApplying] 已处理过，跳过 refundId={}", refundId);
            return;
        }

        /* ===== 2. 查询支付信息 ===== */
        OrderPay orderPay = orderPayService.findByOrderId(orderRefund.getOrderId());
        if (orderPay == null || StrUtil.isBlank(orderPay.getTradeNo())) {
            log.error("[refundApplying] 找不到支付记录，orderId={}", orderRefund.getOrderId());
            throw new RuntimeException("支付记录缺失");
        }

        /* ===== 3. 组装退款请求 ===== */
        String outRequestNo = "RF" + refundId;
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        JSONObject biz = new JSONObject();
        biz.put("trade_no", orderPay.getTradeNo());
        biz.put("refund_amount", BigDecimal.valueOf(orderPay.getPayAmount(), 2).toPlainString());
        biz.put("out_request_no", outRequestNo);
        request.setBizContent(biz.toString());

        /* ===== 4. 调用支付宝 ===== */
        AlipayTradeRefundResponse resp;
        try {
            resp = alipayClient.execute(request);
        } catch (AlipayApiException e) {
            // 网络层异常 → 可重试
            if (e.getCause() instanceof SocketTimeoutException ||
                    e.getCause() instanceof ConnectException) {
                log.warn("[refundApplying] 支付宝网络超时，稍后重试", e);
                throw new RuntimeException("支付宝网络超时");   // MQ 会重投
            }
            // 其余为终态失败 → 不再重试
            log.error("[refundApplying] 支付宝终态失败，不再重试", e);
            orderRefund.setStatus(RefundStatus.FAIL.getCode());
            orderRefund.setRemark("支付宝终态失败：" + e.getMessage());
            orderFeignClient.updateRefundStatus(orderRefund);
            return;   // 不抛异常，MQ ACK
        }

        /* ===== 5. 结果处理 ===== */
        if (resp.isSuccess()) {
            String fundChange = resp.getFundChange();   // "Y" / "N" / null
            log.info("[refundApplying] 退款成功，refundId={}, tradeNo={}, amount={}, fundChange={}",
                    refundId, orderPay.getTradeNo(), orderPay.getPayAmount(), fundChange);

            orderRefund.setStatus(RefundStatus.SUCCESS.getCode());
            orderFeignClient.updateRefundStatus(orderRefund);

            OrderHeader orderHeader = new OrderHeader();
            orderHeader.setId(orderRefund.getOrderId());
            orderHeader.setStatus(OrderStatus.CANCELLED.getCode());
            orderFeignClient.updateOrderStatus(orderHeader);
            ws.convertAndSend("/topic/payStatus/" + orderRefund.getOrderId(), Map.of("Result","success","remark", "退款成功"));
            return;
        }

        String subCode = resp.getSubCode();
        if ("ACQ.TRADE_HAS_CLOSE".equals(subCode) ||
                "ACQ.REPEAT_REQUEST".equals(subCode) ||
                "ACQ.REFUND_AMOUNT_GREATER_THAN_SETTLE_AMOUNT".equals(subCode)) {
            String failReason = switch (subCode) {
                case "ACQ.TRADE_HAS_CLOSE"     -> "订单已关闭，无金额可退";
                case "ACQ.REPEAT_REQUEST"      -> "退款已受理，请勿重复提交";
                case "ACQ.REFUND_AMOUNT_GREATER_THAN_SETTLE_AMOUNT" -> "退款金额大于可退余额";
                default -> "支付宝退款失败：" + subCode;
            };

            log.info("[refundApplying] 支付宝终态失败，refundId={}, reason={}", refundId, failReason);
            orderRefund.setStatus(RefundStatus.FAIL.getCode());
            orderRefund.setRemark(failReason);   // <-- 展示给用户
            orderFeignClient.updateRefundStatus(orderRefund);
            ws.convertAndSend("/topic/payStatus/" + orderRefund.getOrderId(), Map.of("Result","false","remark", failReason));
            return;
        }

        if ("20000".equals(resp.getCode()) || "aop.ACQ.SYSTEM_ERROR".equals(subCode)) {
            log.warn("[refundApplying] 支付宝系统繁忙/超时，稍后重试，resp={}",
                    JSON.toJSONString(resp));
            ws.convertAndSend("/topic/payStatus/" + orderRefund.getOrderId(), Map.of("Result","false","remark", "退款失败:支付宝系统繁忙"));
            throw new RuntimeException("支付宝系统繁忙：" + subCode);
        }

        log.error("[refundApplying] 支付宝退款失败，可重试，refundId={}, code={}, msg={}",
                refundId, resp.getCode(), resp.getMsg());
        throw new RuntimeException("支付宝退款失败：" + subCode);
    }
}

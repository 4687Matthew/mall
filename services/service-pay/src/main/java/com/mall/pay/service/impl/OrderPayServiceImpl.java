package com.mall.pay.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.mall.api.order.entity.OrderHeader;
import com.mall.common.pay.alipay.AliSignature;
import com.mall.common.pay.alipay.AlipayNotifyParam;
import com.mall.common.pay.alipay.AlipayProperties;
import com.mall.pay.entity.OrderPay;
import com.mall.pay.mapper.OrderPayMapper;
import com.mall.pay.service.IOrderPayService;
import com.mall.util.Signature;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * <p>
 * 订单支付记录表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-11-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderPayServiceImpl extends ServiceImpl<OrderPayMapper, OrderPay> implements IOrderPayService {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    private final AlipayClient alipayClient;

    private final AlipayProperties props;

    private final Signature signature;

    private final AliSignature aliSignature;

    private final SimpMessagingTemplate ws;

    @Override
    public Boolean test() {
        OrderPay orderPay = new OrderPay();
        orderPay.setId(null);                       // ASSIGN_ID 生成
        orderPay.setOrderId("1");                 // 随便一个订单号
        orderPay.setPayAmount(19_900L);             // 199 元 → 分
        orderPay.setChannel("wechat");              // wechat / alipay
        orderPay.setTradeNo("4200001234567890123456"); // 微信/支付宝 64 位内
        orderPay.setStatus((byte) 1);                   // 1-成功

        //构建消息
        Message<String> message = MessageBuilder.withPayload(JSON.toJSONString(orderPay)).build();

        //发消息
        rocketMQTemplate.sendMessageInTransaction("pay",message,null);

        return Boolean.TRUE;

    }

    @Override
    public String pay(String sign) throws JsonProcessingException, AlipayApiException {

        OrderHeader security = signature.decryptAndVerify(sign, OrderHeader.class);

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        // ① 每次请求自己决定回调地址
        request.setNotifyUrl(props.getNotifyUrl());
        request.setBizContent(new JSONObject()
                .fluentPut("out_trade_no", security.getId())
                .fluentPut("total_amount", BigDecimal.valueOf(security.getTotalAmount(), 2))
                .fluentPut("subject", security.getOrderNo())
                .fluentPut("product_code", "FAST_INSTANT_TRADE_PAY")
                .toJSONString());

        return alipayClient.pageExecute(request).getBody();

    }

    @Override
    public OrderPay findByOrderId(String orderId) {
        return baseMapper.findByOrderId(orderId);
    }

    /***
     *{
     *   "gmt_create": "2025-11-10 16:40:35",
     *   "charset": "utf-8",
     *   "gmt_payment": "2025-11-10 16:41:01",
     *   "notify_time": "2025-11-10 16:41:03",
     *   "subject": "订单编号1987802383576309760",
     *   "sign": "OJKIyKYNdttWfcWmAIxhBhk7DtNokOu0re7/oPhekbRmpn5Dnzj7psVEioX6BzMwO8m2Dtp1Fo+BMXXoB0VoqARE5c+K+tS3n/KTCU/j+JTOcapWdk4NjPHIUW9El6G4maBUp3ujdGXm+ak261UHKmtslcTGl6tY7BznvA4R4F0a9dXumDKtw1rI1kFX6xk1kNbcUDGENBGk1Ack9UtwiKOUZwNhfA43/D4fR1mHK+oBGeTV5v30JIvRU+wv14IUlMpR4N+nGQBd1xhk9XSnvIvorMLSh66YSoRvqEeBxLqwi+MEjeqoAttMkPo6NNtPDZPJF+uPKQCT13/wLhoqrA==",
     *   "buyer_id": "2088722086647259",
     *   "invoice_amount": "671.98",
     *   "version": "1.0",
     *   "notify_id": "2025111001222164102047250507423564",
     *   "fund_bill_list": "[{\"amount\":\"671.98\",\"fundChannel\":\"ALIPAYACCOUNT\"}]",
     *   "notify_type": "trade_status_sync",
     *   "out_trade_no": "1987802383576309760",
     *   "total_amount": "671.98",
     *   "trade_status": "TRADE_SUCCESS",
     *   "trade_no": "2025111022001447250508790368",
     *   "auth_app_id": "9021000157642104",
     *   "receipt_amount": "671.98",
     *   "point_amount": "0.00",
     *   "buyer_pay_amount": "671.98",
     *   "app_id": "9021000157642104",
     *   "sign_type": "RSA2",
     *   "seller_id": "2088721086588333"
     * }
     */
    @Override
    public String notifyReq(Map<String, String> params) throws AlipayApiException {

        if(!aliSignature.check(params)){
            return "验签失败";
        }

        /* 3. 打印核心字段，方便肉眼比对 */
        log.info("★★★ 收到支付宝异步通知 ★★★");
        log.info("out_trade_no : {}", params.get("out_trade_no"));
        log.info("trade_no     : {}", params.get("trade_no"));
        log.info("trade_status : {}", params.get("trade_status"));
        log.info("total_amount : {}", params.get("total_amount"));
        log.info("所有原始参数 : {}", params);

        AlipayNotifyParam alipayNotifyParam = AlipayNotifyParam.of(params);

        long totalAmount = new BigDecimal(params.get("total_amount"))
                .multiply(BigDecimal.valueOf(100))
                .longValue();

        /* 4. 这里写你自己的业务：幂等、订单状态更新……
           举例：只有 TRADE_SUCCESS 或 TRADE_FINISHED 才算真正到账 */
        String tradeStatus = params.get("trade_status");
        if ("TRADE_SUCCESS".equals(tradeStatus)) {

            OrderPay alipay = OrderPay.builder()
                    .orderId(alipayNotifyParam.getOutTradeNo())
                    .payAmount(totalAmount)
                    .channel("alipay")
                    .tradeNo(alipayNotifyParam.getTradeNo())
                    .status((byte) 1)
                    .paidAt(alipayNotifyParam.getGmtPayment())
                    .createdAt(alipayNotifyParam.getGmtCreate()).build();

            Message<String> message = MessageBuilder.withPayload(JSON.toJSONString(alipay)).build();

            //发消息
            rocketMQTemplate.sendMessageInTransaction("paySuccess",message,null);
            // websocket
            ws.convertAndSend("/topic/payStatus/" + alipayNotifyParam.getOutTradeNo(), Map.of("Result","success","remark", "支付成功"));

        }

        return "success";
    }

}

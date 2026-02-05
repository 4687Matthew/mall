package com.mall.common.pay.alipay;

import lombok.Data;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.core.convert.support.DefaultConversionService;

import java.util.Map;

@Data
public class AlipayNotifyParam {

    private String gmtCreate;
    private String charset;
    private String gmtPayment;
    private String notifyTime;
    private String subject;
    private String sign;
    private String buyerId;
    private String invoiceAmount;
    private String version;
    private String notifyId;
    private String fundBillList;
    private String notifyType;
    private String outTradeNo;
    private String totalAmount;
    private String tradeStatus;
    private String tradeNo;
    private String authAppId;
    private String receiptAmount;
    private String pointAmount;
    private String buyerPayAmount;
    private String appId;
    private String signType;
    private String sellerId;

    /* ==================== 工具方法 ==================== */

    /** 下划线转驼峰 */
    private static String u2Camel(String key) {
        StringBuilder sb = new StringBuilder();
        boolean nextUpper = false;
        for (char c : key.toCharArray()) {
            if (c == '_') {
                nextUpper = true;
            } else {
                sb.append(nextUpper ? Character.toUpperCase(c) : Character.toLowerCase(c));
                nextUpper = false;
            }
        }
        return sb.toString();
    }

    /** 一行把支付宝原始 map 变成对象 */
    public static AlipayNotifyParam of(Map<String, String> raw) {
        AlipayNotifyParam target = new AlipayNotifyParam();
        BeanWrapper wrapper = PropertyAccessorFactory.forBeanPropertyAccess(target);
        wrapper.setConversionService(new DefaultConversionService());
        raw.forEach((k, v) -> {
            String field = u2Camel(k);
            if (wrapper.isWritableProperty(field)) {
                wrapper.setPropertyValue(field, v);
            }
        });
        return target;
    }

}

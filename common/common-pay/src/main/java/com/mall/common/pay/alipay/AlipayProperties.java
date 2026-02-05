package com.mall.common.pay.alipay;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "alipay")
public class AlipayProperties {
    /** 网关 */
    private String serverUrl = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    /** 固定 json */
    private String format = "json";
    /** 固定 utf-8 */
    private String charset = "utf-8";
    /** 固定 RSA2 */
    private String signType = "RSA2";

    /** 以下四项必填 */
    private String appId;
    private String privateKey;      // 你的应用私钥
    private String alipayPublicKey; // 支付宝公钥（不是应用公钥）
    private String notifyUrl;       // 可运行时注入
}

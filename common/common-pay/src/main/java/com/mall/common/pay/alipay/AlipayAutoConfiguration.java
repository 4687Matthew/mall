package com.mall.common.pay.alipay;

import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AlipayProperties.class)
public class AlipayAutoConfiguration {

    private final AlipayProperties prop;

    public AlipayAutoConfiguration(AlipayProperties prop) {
        this.prop = prop;
    }

    @Bean
    @ConditionalOnMissingBean
    public AlipayClient alipayClient() throws Exception {
        AlipayConfig alipayConfig = new AlipayConfig();
        alipayConfig.setServerUrl(prop.getServerUrl());
        alipayConfig.setAppId(prop.getAppId());
        alipayConfig.setPrivateKey(prop.getPrivateKey());
        alipayConfig.setFormat(prop.getFormat());
        alipayConfig.setCharset(prop.getCharset());
        alipayConfig.setSignType(prop.getSignType());

        /* ---------- 超时时间 ---------- */
        alipayConfig.setConnectTimeout(30 * 1000);   // 连接超时 5 秒
        alipayConfig.setReadTimeout(60 * 1000);     // 读取超时 10 秒

        // 证书模式
        alipayConfig.setPrivateKey(prop.getPrivateKey());
        alipayConfig.setAlipayPublicKey(prop.getAlipayPublicKey());

        return new DefaultAlipayClient(alipayConfig);
    }

    @Bean
    public AliSignature aliSignature(){
        return new AliSignature(prop);
    }

}

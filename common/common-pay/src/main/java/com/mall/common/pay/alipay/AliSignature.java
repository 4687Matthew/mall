package com.mall.common.pay.alipay;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayConstants;
import com.alipay.api.internal.util.AlipaySignature;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class AliSignature {

    private final AlipayProperties alipayProperties;

    /**
     * 支付宝异步通知验签
     * @param params  支付宝原始参数（不含 sign、sign_type）
     * @return true-验签通过
     */
    public boolean check(Map<String, String> params) throws AlipayApiException {
        String signType = params.get("sign_type");
        if (!"RSA2".equals(signType)) {
            return false;
        }

        // 2. 直接调用官方工具
        return AlipaySignature.rsaCheckV1(params, alipayProperties.getAlipayPublicKey(),
                AlipayConstants.CHARSET_UTF8, "RSA2");
    }

}

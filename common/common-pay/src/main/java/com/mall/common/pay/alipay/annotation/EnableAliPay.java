package com.mall.common.pay.alipay.annotation;

import com.mall.common.pay.alipay.AlipayAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(AlipayAutoConfiguration.class)
public @interface EnableAliPay {
}

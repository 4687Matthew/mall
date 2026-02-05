package com.mall.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 日志收集注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogCollect {

    /**
     * 操作描述
     */
    String value() default "";

    /**
     * 请求方式(GET/POST/PUT/DELETE)
     */
    String type() default "";

    /**
     * 是否保存请求参数
     */
    boolean saveRequestData() default true;

    /**
     * 是否保存响应结果
     */
    boolean saveResponseData() default false;

    /**
     * 是否忽略某些参数（如密码等敏感信息）
     */
    String[] excludeParams() default {};

}

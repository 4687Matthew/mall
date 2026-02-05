package com.mall.cart.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.time.Instant;

@Configuration
public class JacksonInstantConfig {

    /**
     * 覆盖 Spring 默认的 ObjectMapper，保证 Instant 类型一定走我们的解析器
     */
    @Bean
    @Primary   // 必须加，防止其它配置把同类型 Bean 顶掉
    public ObjectMapper objectMapper() {
        JavaTimeModule module = new JavaTimeModule();

        // 1. 注册 Instant 的宽松解析器
        module.addDeserializer(Instant.class, new LenientInstantDeserializer());

        return Jackson2ObjectMapperBuilder.json()
                .modules(module)
                // 2. 禁用 TIMESTAMP 格式，保持 ISO 字符串
                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }
}

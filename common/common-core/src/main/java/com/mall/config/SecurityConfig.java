package com.mall.config;

import com.mall.util.Signature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecurityConfig {

    @Bean
    public Signature signature(){
        return new Signature();
    }

}

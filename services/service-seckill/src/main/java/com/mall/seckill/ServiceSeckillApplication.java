package com.mall.seckill;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {"com.mall.api.search.feign","com.mall.api.user.feign","com.mall.api.druid.feign"})
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.mall.seckill", "com.mall.common.satoken","com.mall.common.mybatisplus"})
@SpringBootApplication
public class ServiceSeckillApplication {

    public static void main(String[] args) { SpringApplication.run(ServiceSeckillApplication.class, args); }

}

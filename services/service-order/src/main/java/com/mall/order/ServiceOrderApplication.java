package com.mall.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableFeignClients(basePackages = {"com.mall.api.cart.feign","com.mall.api.user.feign","com.mall.api.product.feign"})
@ComponentScan({"com.mall.config","com.mall.order","com.mall.common.satoken","com.mall.api.order"})
@EnableDiscoveryClient
@SpringBootApplication
@EnableAsync
public class ServiceOrderApplication {

    public static void main(String[] args) { SpringApplication.run(ServiceOrderApplication.class, args); }

}

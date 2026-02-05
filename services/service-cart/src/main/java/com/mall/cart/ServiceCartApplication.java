package com.mall.cart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableDiscoveryClient
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.mall.api.order.feign"})
@ComponentScan({"com.mall.cart","com.mall.common.satoken"})
public class ServiceCartApplication {

    public static void main(String[] args) { SpringApplication.run(ServiceCartApplication.class, args); }

}

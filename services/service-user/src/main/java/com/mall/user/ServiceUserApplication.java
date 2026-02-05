package com.mall.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.mall.user", "com.mall.common.satoken","com.mall.annotation"})
@SpringBootApplication
public class ServiceUserApplication {

    public static void main(String[] args) { SpringApplication.run(ServiceUserApplication.class, args); }

}

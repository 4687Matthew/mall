package com.mall.pay;

import com.mall.common.pay.alipay.annotation.EnableAliPay;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableAliPay
@EnableDiscoveryClient
@EnableFeignClients("com.mall.api.order.feign")
@ComponentScan({"com.mall.config","com.mall.pay","com.mall.common.satoken"})
@SpringBootApplication
public class ServicePayApplication {

    public static void main(String[] args) { SpringApplication.run(ServicePayApplication.class, args); }

}

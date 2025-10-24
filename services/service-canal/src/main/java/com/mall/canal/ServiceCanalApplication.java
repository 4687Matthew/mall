package com.mall.canal;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients(basePackages={"com.mall.api.search.feign","com.mall.feign"})
@EnableCaching
@SpringBootApplication
public class ServiceCanalApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceCanalApplication.class, args);
    }

}

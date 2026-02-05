package com.mall.service.druid;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan({"com.mall.service.druid","com.mall.common.satoken","com.mall.api.druid"})
@MapperScan(basePackages = {"com.mall.service.druid.mapper"})
@SpringBootApplication
public class ServiceDruidApplication {

    public static void main(String[] args) { SpringApplication.run(ServiceDruidApplication.class, args); }

}

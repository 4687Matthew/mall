package com.mall.search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@SpringBootApplication
@EnableElasticsearchRepositories(basePackages = "com.mall.search.mapper")
public class ServiceSearchApplication {

    public static void main(String[] args) { SpringApplication.run(ServiceSearchApplication.class, args); }

}

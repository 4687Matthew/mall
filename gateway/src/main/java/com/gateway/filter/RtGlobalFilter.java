package com.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class RtGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        String uri = request.getURI().toString();
        LocalDateTime startTime = LocalDateTime.now(); // 获取当前时间
        log.info("请求路径: {}, 开始时间: {}", uri, startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // 前置逻辑

        return chain.filter(exchange).doFinally(signalType -> {
            LocalDateTime endTime = LocalDateTime.now(); // 获取当前时间
            log.info("请求路径: {}, 结束时间: {}", uri, endTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }); // 后置逻辑
    }

    @Override
    public int getOrder() {
        return 0;
    }
}

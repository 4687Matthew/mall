package com.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class TokenGlobalFilter implements GlobalFilter, Ordered {

    // 1. 白名单：支持通配符 ANT 风格
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();
    private static final List<String> WHITE_LIST = List.of(
            "/**",               // 你现在的 bing 路由
            "/static/**",
            "/js/**",
            "/img/**"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // 2. 白名单直接放行
        if (WHITE_LIST.stream().anyMatch(p -> PATH_MATCHER.match(p, path))) {
            return chain.filter(exchange);
        }


        // 获取请求头中的 Token
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");

        // 校验 Token
        if (token == null || token.isEmpty()) {
            // 如果 Token 为空，返回 401 Unauthorized
            exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // 继续执行后续的过滤器链
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // 设置过滤器的优先级，值越小优先级越高
        return -1;
    }
}

package com.mall.common.satoken.interceptor;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // 必须最高优先级
public class HeaderDebugFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(HeaderDebugFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        // 打印所有请求头
        Collections.list(request.getHeaderNames())
                .forEach(name -> log.info("DEBUG-HEADER {}: {}", name, request.getHeader(name)));

        chain.doFilter(request, response);
    }
}

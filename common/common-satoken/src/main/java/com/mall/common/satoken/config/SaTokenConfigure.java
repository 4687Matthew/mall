package com.mall.common.satoken.config;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.mall.common.satoken.interceptor.FeignTokenInterceptor;
import com.mall.common.satoken.interceptor.InnerCallProperties;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Collections;

@Slf4j
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        /* 1. Sa-Token 登录校验拦截器 */
        registry.addInterceptor(new SaInterceptor(handler ->
                SaRouter.match("/**")
                        .notMatch("/favicon.ico", "/doc.html",
                                "/webjars/**", "/v3/api-docs/**", "/error","/login",
                                "/register","/pay/notify")
                        .check(r -> {
                            SaRequest req = SaHolder.getRequest();
                            log.info("SaRouter 命中路径={}, token={}",
                                    req.getUrl(),
                                    StpUtil.getTokenValue());
                            if (InnerCallProperties.isInnerCall(req)) {
                                log.debug("inner call skip login check: {}", req.getUrl());
                                return;
                            }
                            StpUtil.checkLogin();
                        })
        )).addPathPatterns("/**");

        /* 2. 把 token 绑到当前线程，供 @Async / Feign 异步线程使用 */
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull Object handler) {
                Collections.list(request.getHeaderNames())
                        .forEach(name -> log.info("Interceptor {}: {}", name, request.getHeader(name)));
                SaTokenThreadLocal.set(StpUtil.getTokenValue());
                return true;
            }

            @Override
            public void afterCompletion(@NonNull HttpServletRequest request,
                                        @NonNull HttpServletResponse response,
                                        @NonNull Object handler,
                                        Exception ex) {
                SaTokenThreadLocal.clear();
            }
        }).order(0);   // 先执行，保证 Feign 拦截器执行前已绑定
    }

    /* Feign 拦截器（保持不变） */
    @Bean
    public FeignTokenInterceptor feignTokenInterceptor() {
        return new FeignTokenInterceptor();
    }

    @PostConstruct
    public void initSaTokenConfig() {
        log.info("SaToken配置完成: {}", SaManager.getConfig());
    }
}

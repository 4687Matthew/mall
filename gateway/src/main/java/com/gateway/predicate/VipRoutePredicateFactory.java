package com.gateway.predicate;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory;
import org.springframework.cloud.gateway.handler.predicate.GatewayPredicate;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ServerWebExchange;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

@Component // 标识为Spring组件，会被自动扫描注册

public class VipRoutePredicateFactory extends AbstractRoutePredicateFactory<VipRoutePredicateFactory.Config> {

    /**
     * 构造函数
     * 必须调用父类构造器并传入配置类类型
     */
    public VipRoutePredicateFactory() {
        super(Config.class); // 重要：必须传递配置类的Class对象
    }

    /**
     * 定义配置参数的快捷绑定顺序
     * 当使用短配置格式时，参数将按此顺序赋值
     */

    @Override
    public List<String> shortcutFieldOrder() {
        return Arrays.asList("param", "value");// 第一个值赋给param，第二个值赋给value
    }

    /**
     * 核心方法：创建断言逻辑
     *
     * @param config 包含配置参数的Config对象
     * @return 返回GatewayPredicate实例
     */
    @Override
    public Predicate<ServerWebExchange> apply(Config config) {
        // 返回一个匿名GatewayPredicate实现
        return new GatewayPredicate() {
            /**
             * 实际断言判断逻辑
             * @param exchange 包含请求/响应信息的上下文对象
             * @return 返回是否匹配的布尔值
             */
            @Override
            public boolean test(ServerWebExchange exchange) {
            // 1. 从交换对象获取请求信息
                ServerHttpRequest request = exchange.getRequest();
            // 2. 从查询参数中获取指定参数值
            // getFirst()方法获取同名参数的第一个值
                String paramValue = request.getQueryParams().getFirst(config.getParam());
            // 3. 验证逻辑：
            // - 参数值存在且非空
            // - 参数值等于配置的期望值
                return StringUtils.hasText(paramValue) &&
                        paramValue.equals(config.getValue());
            }

        };

    }
    /**
     * 静态配置类
     * 作用：接收配置文件中的参数值
     */
    @Setter
    @Getter
    @Validated // 启用参数校验
    public static class Config {

        // Getter和Setter方法（必须提供，供框架调用）
        @NotEmpty(message = "参数名不能为空")
        private String param; // 要检查的查询参数名

        @NotEmpty(message = "匹配值不能为空")
        private String value; // 期望的参数值

    }

}

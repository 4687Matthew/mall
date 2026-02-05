package com.gateway.filter;

import com.alibaba.fastjson2.JSON;
import com.gateway.hot.HotQueue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiFilter implements GlobalFilter, Ordered {

    private final HotQueue hotQueue;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath(); // 获取原始路径

        if ("/api/seckill/seckillOrder/create".equals(path)) {
            MultiValueMap<String, HttpCookie> cookies = request.getCookies();
            List<HttpCookie> mall = cookies.get("mall");

            if(mall == null || mall.isEmpty()) {
                Map<String, Object> rsp = new HashMap<>();
                rsp.put("code", 500);
                rsp.put("message", "token为空");

                byte[] bytes = JSON.toJSONString(rsp).getBytes(StandardCharsets.UTF_8);

                ServerHttpResponse response = exchange.getResponse();
                response.setStatusCode(HttpStatus.OK);
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

                return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
            }

            String token   = Optional.ofNullable(exchange.getRequest().getCookies().getFirst("mall"))
                    .map(HttpCookie::getValue).orElse(null);
            String spuId   = exchange.getRequest().getQueryParams().getFirst("spuId");
            String skuId   = exchange.getRequest().getQueryParams().getFirst("skuId");
            String numStr  = exchange.getRequest().getQueryParams().getFirst("num");

            if (token == null || spuId == null || skuId == null || numStr == null) {
                return jsonResponse(exchange, HttpStatus.BAD_REQUEST, "参数缺失");
            }

            // 2. 统一热点排队逻辑
            int status = hotQueue.hotToQueue(token, spuId, skuId, Integer.valueOf(numStr));

            // 3. 根据状态码返回对应 HTTP 语义
            return switch (status) {
                case HotQueue.Status.NOT_HOT ->
                    // 非热点，直接走后端下单
                        chain.filter(exchange);
                case HotQueue.Status.BUCKET_OVER ->
                        jsonResponse(exchange, HttpStatus.TOO_MANY_REQUESTS, "抢购拥挤，请稍后再试");
                case HotQueue.Status.SOLD_OUT -> jsonResponse(exchange, HttpStatus.ACCEPTED, "已售罄");
                case HotQueue.Status.HAS_QUEUE -> jsonResponse(exchange, HttpStatus.ACCEPTED, "已在排队中");
                default -> jsonResponse(exchange, HttpStatus.ACCEPTED, "排队中");
            };
        }

        return chain.filter(exchange);

    }

    /* 工具：快速写 JSON 响应 */
    private Mono<Void> jsonResponse(ServerWebExchange exchange, HttpStatus status, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = JSON.toJSONString(Map.of("code", status.value(), "message", msg))
                .getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return 1;
    }

}

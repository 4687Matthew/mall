package com.mall.template;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class PurgeTemplate {

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 删除 Nginx 缓存
     * @param uri 原始资源路径，例如 /sku/1001
     */
    public void purgeNginxCache(String uri) {
        String purgeUrl = "http://ubuntu3/purge" + uri;
        try {
            restTemplate.exchange(purgeUrl, HttpMethod.GET, null, String.class);
            log.info("purge nginx cache -> {}", purgeUrl);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Nginx 未找到 purge 接口, url={}", purgeUrl);
            // 可选：降级、发告警、忽略
        } catch (Exception e) {
            log.error("purge failed, url={}", purgeUrl, e);
        }
    }

}

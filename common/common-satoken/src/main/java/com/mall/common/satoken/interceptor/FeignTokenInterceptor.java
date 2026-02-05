package com.mall.common.satoken.interceptor;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.mall.common.satoken.config.SaTokenThreadLocal;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class FeignTokenInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        // 1. Web 环境且存在请求，走常规逻辑
        if (SaManager.getSaTokenContext().isValid()) {
            String token = StpUtil.getTokenValue();
            if (StrUtil.isNotBlank(token)) {
                template.header(SaManager.getConfig().getTokenName(), token);
            }
        }
        // 2. 非 Web 环境（@Async 等），用 ThreadLocal 里的 token
        else {
            String token = SaTokenThreadLocal.get();
            if (StrUtil.isNotBlank(token)) {
                template.header(SaManager.getConfig().getTokenName(), token);
            }
        }

        // 3. 内部调用密钥（始终带）
        template.header(InnerCallProperties.getHeaderKey(),
                InnerCallProperties.getHeaderValue());
    }

}

package com.mall.common.satoken.interceptor;

import cn.dev33.satoken.context.model.SaRequest;
import lombok.Getter;

public class InnerCallProperties {
    @Getter
    private static final String headerKey  = "X-Internal-Key";
    @Getter
    private static final String headerValue= "pay2orderSecret";

    /** 是否为内部调用 */
    public static boolean isInnerCall(SaRequest req) {
        return headerValue.equals(req.getHeader(headerKey));
    }

}

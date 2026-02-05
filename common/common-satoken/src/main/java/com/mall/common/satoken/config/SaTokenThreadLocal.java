package com.mall.common.satoken.config;

public class SaTokenThreadLocal {
    /** 把 token 放在 InheritableThreadLocal 里，子线程自动继承 */
    private static final InheritableThreadLocal<String> TOKEN_HOLDER =
            new InheritableThreadLocal<>();

    public static void set(String token) {
        TOKEN_HOLDER.set(token);
    }

    public static String get() {
        return TOKEN_HOLDER.get();
    }

    public static void clear() {
        TOKEN_HOLDER.remove();
    }
}

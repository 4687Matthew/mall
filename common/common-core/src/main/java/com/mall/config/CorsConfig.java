package com.mall.config;

//@Configuration
//public class CorsConfig {
//    @Bean
//    public CorsFilter corsFilter() {
//        CorsConfiguration config = new CorsConfiguration();
//        // 1. 去掉空格，精确匹配前端 origin
//        config.addAllowedOrigin("http://zcafb568.natappfree.cc");
//        // 2. 不要用 *，显式列出常用头
//        config.addAllowedHeader("Content-Type");
//        config.addAllowedHeader("Accept");
//        config.addAllowedHeader("X-Requested-With");
//        // 3. 允许的方法
//        config.addAllowedMethod("*");
//        // 4. 关键：允许浏览器带 Cookie
//        config.setAllowCredentials(true);
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return new CorsFilter(source);
//    }
//}

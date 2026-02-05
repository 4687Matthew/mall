package com.mall.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.crypto.symmetric.AES;

import java.nio.charset.StandardCharsets;

public class AESUtil {

    /* 默认 32 字节密钥（256 bit） */
    private static final String DEFAULT_KEY = "0123456789ABCDEF0123456789ABCDEF";

    /* ========== 加密 ========== */
    public static String encode(String plainText) {
        return encode(plainText, DEFAULT_KEY);
    }

    public static String encode(String plainText, String key) {
        AES aes = new AES("ECB", "PKCS7Padding",
                key.getBytes(StandardCharsets.UTF_8),
                null);
        return Base64.encodeUrlSafe(aes.encrypt(plainText));
    }

    /* ========== 解密 ========== */
    public static String decode(String base64CipherText) {
        return decode(base64CipherText, DEFAULT_KEY);
    }

    public static String decode(String base64CipherText, String key) {
        AES aes = new AES("ECB", "PKCS7Padding",
                key.getBytes(StandardCharsets.UTF_8),
                null);
        return new String(aes.decrypt(Base64.decode(base64CipherText)), StandardCharsets.UTF_8);
    }

}

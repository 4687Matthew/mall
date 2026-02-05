package com.mall.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mall.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.TreeMap;

@Slf4j
public class Signature {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final String salt = "a4f7e3b2c8d9e1f2a4f7e3b2c8d9e1f2";

    /* ---------------------------------------  1. 明文签名 + 验签  --------------------------------------- */

    /**
     * 只给对象加签，返回明文 Map（字段顺序固定）
     */
    public Object signObject(Object obj) {
        return signToMap(obj);
    }

    /**
     * 验证明文 Map 的签名，并转回指定类型
     */
    public <T> T verifyObject(Object obj, Class<T> clazz) throws JsonProcessingException {
        return verifyMap(obj, clazz);
    }

    /* ---------------------------------------  2. 先签名再加密 / 先解密再验签  --------------------------------------- */

    /**
     * 签名后整体 AES 加密，返回 Base64 密文
     */
    public String encryptAndSign(Object obj) {
        try {
            Map<String, String> map = signToMap(obj);
            return AESUtil.encode(MAPPER.writeValueAsString(map));
        } catch (Exception e) {
            log.error("加密并签名失败，输入对象: {}", obj, e);
            throw new BizException("加密并签名失败");
        }
    }

    /**
     * 先 AES 解密，再验签，最后转 Bean
     */
    public <T> T decryptAndVerify(String ciphertext, Class<T> clazz) throws JsonProcessingException {
        if (!StringUtils.hasText(ciphertext)) {
            throw new BizException("密文为空");
        }
        try {
            String plain = AESUtil.decode(ciphertext);
            return verifyMap(plain, clazz);
        } catch (JsonProcessingException e) {
            throw e;   // 明确抛给上层
        } catch (Exception e) {
            log.error("解密或验签失败", e);
            throw new BizException("解密或验签失败");
        }
    }

    /* =======================================  私有公用方法  ======================================= */

    private TreeMap<String, String> signToMap(Object obj) {
        try {
            JavaType mapType = MAPPER.getTypeFactory()
                    .constructMapType(TreeMap.class, String.class, String.class);
            TreeMap<String, String> map = MAPPER.convertValue(obj, mapType);
            map.remove("signature");          // 防止循环签
            String json = MAPPER.writeValueAsString(map);
            map.put("signature", MD5.md5(json, salt));
            return map;
        } catch (Exception e) {
            log.error("签名失败，输入对象: {}", obj, e);
            throw new BizException("签名失败");
        }
    }

    private <T> T verifyMap(Object obj, Class<T> clazz) throws JsonProcessingException {
        JavaType mapType = MAPPER.getTypeFactory()
                .constructMapType(TreeMap.class, String.class, String.class);
        TreeMap<String, String> map;
        if (obj instanceof String) {
            // 允许直接传入 JSON 字符串
            map = MAPPER.readValue((String) obj, mapType);
        } else {
            map = MAPPER.convertValue(obj, mapType);
        }
        String sign = map.remove("signature");
        if (sign == null) {
            throw new BizException("缺少 signature 字段");
        }
        String rebuild = MD5.md5(MAPPER.writeValueAsString(map), salt);
        if (!sign.equals(rebuild)) {
            throw new BizException("验签失败");
        }
        return MAPPER.convertValue(map, clazz);
    }

}

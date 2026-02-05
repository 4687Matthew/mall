package com.mall.util;

import cn.hutool.crypto.digest.DigestAlgorithm;
import cn.hutool.crypto.digest.Digester;

//摘要加密,加密后不可解密，用于验签防数据篡改
public class MD5 {

    /**
     * MD5加密
     * @param text 明文
     * @return 暗文
     */
    public static String md5(String text){
        Digester md5 = new Digester(DigestAlgorithm.MD5);
        return md5.digestHex(text);
    }

    /**
     *
     * @param text 明文
     * @param salt 盐
     * @return 暗文
     */
    public static String md5(String text, String salt){
        Digester md5 = new Digester(DigestAlgorithm.MD5);
        return md5.digestHex(text+salt);
    }

}

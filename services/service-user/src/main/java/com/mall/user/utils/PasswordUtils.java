package com.mall.user.utils;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;

public class PasswordUtils {

    //slat盐值16位
    //加密
    public static String encrypt(String slat,String password){

        //随机生成密钥
        byte[] key = SecureUtil.generateKey(SymmetricAlgorithm.AES.getValue(),slat.getBytes()).getEncoded();

        // 构建
        AES aes = SecureUtil.aes(key);

        return aes.encryptBase64(password);
    }

    //解密
    public static String decrypt(String slat,String password){

        //随机生成密钥
        byte[] key = SecureUtil.generateKey(SymmetricAlgorithm.AES.getValue(),slat.getBytes()).getEncoded();

        // 构建
        AES aes = SecureUtil.aes(key);

        return aes.decryptStr(password);
    }

}

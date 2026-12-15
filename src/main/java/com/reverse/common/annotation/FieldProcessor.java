package com.reverse.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 属性字节增加注解
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface FieldProcessor {
    /**
     * 处理类型
     */
    ProcessorType type() default ProcessorType.NONE;

    /**
     * 参数（如截取长度、替换规则等）
     */
    String param() default "";

    /**
     * 加密算法（当type=ENCRYPT/DECRYPT时有效）
     */
    CryptoAlgorithm algorithm() default CryptoAlgorithm.AES;

    /**
     * 私钥，对称加解密及非对称加解密
     */
    String secretKey() default "";

    /**
     * 公钥，非非常加解密，M2等
     */
    String publicKey() default "";

    /**
     * 处理类型枚举
     */
    public enum ProcessorType {

        /**
         * 不处理
         */
        NONE,
        /**
         * 加密
         */
        ENCRYPT,
        /**
         * 解密
         */
        DECRYPT,
        /**
         * 替换
         */
        REPLACE,
        /**
         * 截取
         */
        TRUNCATE,
        /**
         * 脱敏
         */
        MASK
    }

    /**
     * 加密算法枚举
     */
    public enum CryptoAlgorithm {
        AES, DES, RSA, BASE64
    }

}

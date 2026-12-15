package com.reverse.common.util;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import com.reverse.common.processor.FieldProcessModule;

/**
 * EnhanceJsonUtils
 * 使用Jackson处理Json序列化和反序列化,使用setter进行反序列化，不使用字段直接赋值。
 * 利用byte-buddy的set方法进行增强
 */
public final class EnhanceJsonUtils {
    private static ObjectMapper objectMapper = new ObjectMapper();

    static {

        // 禁用字段直接访问
        objectMapper.setVisibility(objectMapper.getSerializationConfig().getDefaultVisibilityChecker().with(JsonAutoDetect.Visibility.ANY).withFieldVisibility(JsonAutoDetect.Visibility.ANY).withGetterVisibility(JsonAutoDetect.Visibility.PUBLIC_ONLY).withSetterVisibility(JsonAutoDetect.Visibility.PUBLIC_ONLY).withCreatorVisibility(JsonAutoDetect.Visibility.PUBLIC_ONLY));
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, Boolean.FALSE);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, Boolean.FALSE);
        objectMapper.configure(MapperFeature.DEFAULT_VIEW_INCLUSION, Boolean.FALSE);
        objectMapper.configure(SerializationFeature.WRITE_DATE_KEYS_AS_TIMESTAMPS, Boolean.FALSE);
        objectMapper.registerModule(new FieldProcessModule());

    }

    /**
     * 对象序列化为字符串
     *
     * @param obj 源对象
     * @param <T> 范型
     * @return 目标字符串
     */
    public static <T> String toString(T obj) {
        if (obj == null) {
            throw new RuntimeException("JsonUtils toString Error: Null Object.");
        }

        try {
            return obj instanceof String ? (String) obj : objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JsonUtils toString Error.", e);
        }
    }

    /**
     * 字符串解码为对象
     *
     * @param str   被解码字符串
     * @param clazz 类元
     * @param <T>   范型 任意非基本类型
     * @return 目标对象
     */
    @SuppressWarnings("unchecked")
    public static <T> T toObject(String str, Class<T> clazz) {
        if (str == null || str.isEmpty() || clazz == null) {
            throw new RuntimeException("JsonUtils toObject Error: Null Object.");
        }

        try {
            return clazz.equals(String.class) ? (T) str : objectMapper.readValue(str, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JsonUtils toObject Error.", e);
        }
    }

    public static <T> T decode(String json, TypeReference<T> reference) {
        try {
            return objectMapper.readValue(json, reference);
        } catch (Exception e) {
            throw new RuntimeException("json decode error ", e);
        }
    }

}

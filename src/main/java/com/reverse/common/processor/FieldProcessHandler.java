package com.reverse.common.processor;

import com.reverse.common.annotation.FieldProcessor;
import com.reverse.common.util.CryptoUtil;
import com.reverse.common.util.StringUtil;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public class FieldProcessHandler implements InvocationHandler {
    private final Object target;
    private final Map<String, FieldProcessor> fieldProcessMap;

    public FieldProcessHandler(Object target) {
        this.target = target;
        this.fieldProcessMap = new HashMap<>();
        initFieldProcessors();
    }

    private void initFieldProcessors() {
        Class<?> clazz = target.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            FieldProcessor annotation = field.getAnnotation(FieldProcessor.class);
            if (annotation != null) {
                fieldProcessMap.put(field.getName(), annotation);
            }
        }
    }

    public static <T> T createProxy(T target) {
        return (T) Proxy.newProxyInstance(target.getClass().getClassLoader(), target.getClass().getInterfaces(), new FieldProcessHandler(target));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String methodName = method.getName();

        // 处理getter方法
        if (methodName.startsWith("get")) {
            String fieldName = getFieldNameFromMethod(methodName, "get");
            FieldProcessor processor = fieldProcessMap.get(fieldName);

            if (processor != null) {
                Object result = method.invoke(target, args);
                return processGet(result, processor);
            }
        }
        // 处理setter方法
        else if (methodName.startsWith("set")) {
            String fieldName = getFieldNameFromMethod(methodName, "set");
            FieldProcessor processor = fieldProcessMap.get(fieldName);

            if (processor != null && args != null && args.length > 0) {
                Object processedValue = processSet(args[0], processor);
                return method.invoke(target, processedValue);
            }
        }

        return method.invoke(target, args);
    }

    private String getFieldNameFromMethod(String methodName, String prefix) {
        String fieldName = methodName.substring(prefix.length());
        return Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
    }

    private Object processGet(Object value, FieldProcessor processor) {
        if (value == null) {
            return null;
        }

        switch (processor.type()) {
            case DECRYPT:
                return CryptoUtil.decrypt(value.toString(), processor.algorithm(), processor.secretKey());
            case TRUNCATE:
                int maxLength = Integer.parseInt(processor.param());
                String strValue = value.toString();
                return strValue.length() <= maxLength ? strValue : strValue.substring(0, maxLength);
            case MASK:
                return StringUtil.mask(value.toString(), processor.param());
            default:
                return value;
        }
    }

    private Object processSet(Object value, FieldProcessor processor) {
        if (value == null) {
            return null;
        }

        switch (processor.type()) {
            case ENCRYPT:
                return CryptoUtil.encrypt(value.toString(), processor.algorithm(), processor.secretKey());
            case REPLACE:
                return StringUtil.replace(value.toString(), processor.param());
            default:
                return value;
        }
    }

}

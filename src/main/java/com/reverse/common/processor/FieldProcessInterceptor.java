package com.reverse.common.processor;

import com.reverse.common.annotation.FieldProcessor;
import com.reverse.common.util.CryptoUtil;
import com.reverse.common.util.StringUtil;
import net.bytebuddy.implementation.bind.annotation.AllArguments;
import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.SuperCall;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

public class FieldProcessInterceptor {
    private final Object target;
    private final Map<String, FieldProcessor> fieldProcessMap = new HashMap<>();

    public FieldProcessInterceptor(Object target) {
        this.target = target;
        initFieldProcessors();
    }

    private void initFieldProcessors() {
        for (Field field : target.getClass().getDeclaredFields()) {
            FieldProcessor annotation = field.getAnnotation(FieldProcessor.class);
            if (annotation != null) {
                fieldProcessMap.put(field.getName(), annotation);
            }
        }
    }

    @RuntimeType
    public Object intercept(
            @Origin Method method,
            @AllArguments Object[] args,
            @SuperCall Callable<?> callable) throws Exception {

        String methodName = method.getName();
        if (methodName.startsWith("get")) {
            String fieldName = resolveFieldName(methodName, "get");
            FieldProcessor processor = fieldProcessMap.get(fieldName);

            if (processor != null) {
                Object result = callable.call();
                return processGet(result, processor);
            }
        } else if (methodName.startsWith("set")) {
            String fieldName = resolveFieldName(methodName, "set");
            FieldProcessor processor = fieldProcessMap.get(fieldName);

            if (processor != null && args != null && args.length > 0) {
                Object processedValue = processSet(args[0], processor);
                return method.invoke(target, processedValue);
            }
        }

        return callable.call();
    }

    private String resolveFieldName(String methodName, String prefix) {
        String fieldName = methodName.substring(prefix.length());
        return Character.toLowerCase(fieldName.charAt(0)) + fieldName.substring(1);
    }

    private Object processGet(Object value, FieldProcessor processor) {
        if (value == null) return null;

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
        if (value == null) return null;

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

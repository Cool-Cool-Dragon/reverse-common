package com.reverse.common.processor;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.BeanDeserializer;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.reverse.common.annotation.FieldProcessor;
import com.reverse.common.util.CryptoUtil;
import com.reverse.common.util.StringUtil;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class FieldProcessModule extends SimpleModule {
    private static final ConcurrentMap<Class<?>, List<ProcessableField>> FIELD_CACHE = new ConcurrentHashMap<>();

    public FieldProcessModule() {
        setDeserializerModifier(new BeanDeserializerModifier() {
            @Override
            public JsonDeserializer<?> modifyDeserializer(DeserializationConfig config,
                                                          BeanDescription beanDesc, JsonDeserializer<?> deserializer) {
                Class<?> beanClass = beanDesc.getBeanClass();
                List<ProcessableField> processableFields = getProcessableFields(beanClass);

                if (!processableFields.isEmpty()) {
                    return new FieldProcessDeserializer(
                            (BeanDeserializer) deserializer,
                            beanClass,
                            processableFields);
                }
                return deserializer;
            }
        });
    }

    private List<ProcessableField> getProcessableFields(Class<?> beanClass) {
        return FIELD_CACHE.computeIfAbsent(beanClass, k -> {
            List<ProcessableField> fields = new ArrayList<>();
            Class<?> current = beanClass;

            while (current != Object.class) {
                for (Field field : current.getDeclaredFields()) {
                    FieldProcessor annotation = field.getAnnotation(FieldProcessor.class);
                    if (annotation != null) {
                        field.setAccessible(true);
                        fields.add(new ProcessableField(field, annotation));
                    }
                }
                current = current.getSuperclass();
            }
            return fields;
        });
    }

    private boolean isWrapperClass(Class<?> clazz) {
        return clazz == Byte.class ||
                clazz == Short.class ||
                clazz == Integer.class ||
                clazz == Long.class ||
                clazz == Float.class ||
                clazz == Double.class ||
                clazz == Character.class ||
                clazz == Boolean.class;
    }

    private static class FieldProcessDeserializer extends BeanDeserializer {
        private final List<ProcessableField> processableFields;

        protected FieldProcessDeserializer(BeanDeserializer src,
                                           Class<?> beanClass,
                                           List<ProcessableField> processableFields) {
            super(src);
            this.processableFields = processableFields;
        }

        @Override
        public Object deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            Object bean = super.deserialize(p, ctxt);
            if (bean != null) {
                processFields(bean);
            }
            return bean;
        }

        private void processFields(Object bean) {
            for (ProcessableField pf : processableFields) {
                try {
                    Object value = pf.field.get(bean);
                    // 处理原始类型和null值
                    if (value != null || pf.field.getType().isPrimitive()) {
                        Object processedValue = processValue(value, pf.annotation, pf.field);
                        pf.field.set(bean, processedValue);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Failed to process field: " + pf.field.getName(), e);
                }
            }
        }

        private Object processValue(Object value, FieldProcessor annotation, Field field) {
            if (value == null) {
                return getDefaultValue(field.getType());
            }

            try {
                String stringValue = value.toString();
                Class<?> fieldType = field.getType();

                switch (annotation.type()) {
                    case ENCRYPT:
                        String encrypted = CryptoUtil.encrypt(stringValue, annotation.algorithm(), annotation.secretKey());
                        return convertToType(encrypted, fieldType);
                    case DECRYPT:
                        String decrypted = CryptoUtil.decrypt(stringValue, annotation.algorithm(), annotation.secretKey());
                        return convertToType(decrypted, fieldType);
                    case REPLACE:
                        String replaced = StringUtil.replace(stringValue, annotation.param());
                        return convertToType(replaced, fieldType);
                    case TRUNCATE:
                        int maxLength = Integer.parseInt(annotation.param());
                        String truncated = stringValue.length() <= maxLength ?
                                stringValue : stringValue.substring(0, maxLength);
                        return convertToType(truncated, fieldType);
                    case MASK:
                        String masked = StringUtil.mask(stringValue, annotation.param());
                        return convertToType(masked, fieldType);
                    default:
                        return value;
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to process field value: " + field.getName(), e);
            }
        }

        private Object convertToType(String value, Class<?> targetType) {
            if (value == null) {
                return getDefaultValue(targetType);
            }

            try {
                if (targetType == String.class) {
                    return value;
                } else if (targetType == Long.class || targetType == long.class) {
                    return Long.parseLong(value);
                } else if (targetType == Integer.class || targetType == int.class) {
                    return Integer.parseInt(value);
                } else if (targetType == Double.class || targetType == double.class) {
                    return Double.parseDouble(value);
                } else if (targetType == Float.class || targetType == float.class) {
                    return Float.parseFloat(value);
                } else if (targetType == Boolean.class || targetType == boolean.class) {
                    return Boolean.parseBoolean(value);
                } else if (targetType == Short.class || targetType == short.class) {
                    return Short.parseShort(value);
                } else if (targetType == Byte.class || targetType == byte.class) {
                    return Byte.parseByte(value);
                }
            } catch (NumberFormatException e) {
                return getDefaultValue(targetType);
            }

            return value;
        }

        private Object getDefaultValue(Class<?> type) {
            if (!type.isPrimitive()) {
                return null;
            }

            if (type == long.class) return 0L;
            if (type == int.class) return 0;
            if (type == double.class) return 0.0;
            if (type == float.class) return 0.0f;
            if (type == boolean.class) return false;
            if (type == short.class) return (short) 0;
            if (type == byte.class) return (byte) 0;
            if (type == char.class) return '\u0000';

            return null;
        }
    }

    private static class ProcessableField {
        final Field field;
        final FieldProcessor annotation;
        final Class<?> fieldType;
        final boolean isPrimitive;

        ProcessableField(Field field, FieldProcessor annotation) {
            this.field = field;
            this.annotation = annotation;
            this.fieldType = field.getType();
            this.isPrimitive = fieldType.isPrimitive();
        }
    }

}

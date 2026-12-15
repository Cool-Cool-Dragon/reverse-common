package com.reverse.common.processor;

import com.reverse.common.annotation.FieldProcessor;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.matcher.ElementMatchers;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class FieldProcessBeanPostProcessor implements BeanPostProcessor {
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        // 检查类是否包含需要处理的字段
        boolean hasProcessableFields = Arrays.stream(bean.getClass().getDeclaredFields())
                .anyMatch(field -> field.isAnnotationPresent(FieldProcessor.class));

        if (!hasProcessableFields) {
            return bean;
        }

        try {
            // 使用Byte Buddy增强Bean
            return new ByteBuddy()
                    .subclass(bean.getClass())
                    .method(ElementMatchers.isGetter().or(ElementMatchers.isSetter()))
                    .intercept(MethodDelegation.to(new FieldProcessInterceptor(bean)))
                    .make()
                    .load(bean.getClass().getClassLoader())
                    .getLoaded()
                    .newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to enhance bean " + beanName, e);
        }
    }

}

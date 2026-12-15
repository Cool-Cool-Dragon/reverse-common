package com.reverse.common.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited

public @interface DistributedLock {
    /**
     * 锁的名称
     */
    String key() default "";

    /**
     * 尝试获取锁的最大等待事件（单位为秒）
     */
    long waitTime() default 10;

    /**
     * 锁持有的时间（单位为秒）
     */
    long leaseTime() default 10;

}

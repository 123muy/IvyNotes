package org.example.ivynotes.aop;

import java.lang.annotation.*;

/**
 * 接口限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    /** 最大请求数 */
    int maxCount() default 5;
    /** 时间窗口(秒) */
    int seconds() default 60;
    /** 自定义 key */
    String key() default "";
}


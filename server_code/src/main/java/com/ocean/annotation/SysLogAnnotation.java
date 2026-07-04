package com.ocean.annotation;

import java.lang.annotation.*;

/**
 * 系统日志注解
 * 在需要记录日志的方法上使用此注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SysLogAnnotation {
    /**
     * 操作描述
     */
    String value() default "";
}


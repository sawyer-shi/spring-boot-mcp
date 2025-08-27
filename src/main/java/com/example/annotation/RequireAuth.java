package com.example.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API Authentication Annotation / API鉴权注解
 * 
 * This annotation is used to mark methods or classes that require authentication.
 * When applied, the system will validate the API key before allowing access.
 * 
 * 此注解用于标记需要鉴权的方法或类。
 * 当应用此注解时，系统将在允许访问前验证API密钥。
 * 
 * Usage / 使用方式:
 * - Apply to method: @RequireAuth
 * - Apply to class: All methods in the class will require authentication
 * 
 * - 应用于方法: @RequireAuth
 * - 应用于类: 类中所有方法都将需要鉴权
 * 
 * @author System
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAuth {
    
    /**
     * Authentication description / 鉴权描述
     * Optional description for this authentication requirement
     * 此鉴权要求的可选描述
     */
    String value() default "API Key Authentication Required";
    
    /**
     * Skip authentication for specific conditions / 特定条件下跳过鉴权
     * When set to true, authentication will be skipped
     * 设置为true时将跳过鉴权
     */
    boolean skip() default false;
}

package com.rongxiaotong.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** RBAC 注解：标注在 Controller 方法或类上，由 JwtInterceptor 统一校验。 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    RoleEnum[] value() default {};
}

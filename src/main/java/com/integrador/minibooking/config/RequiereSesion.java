package com.integrador.minibooking.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiereSesion {
    Acceso value() default Acceso.AUTENTICADO;

    enum Acceso {
        AUTENTICADO,
        ADMINISTRACION,
        SUPER_ADMIN
    }
}

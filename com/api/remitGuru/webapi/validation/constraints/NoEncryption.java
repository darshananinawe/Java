package com.api.remitGuru.webapi.validation.constraints;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Target({ ElementType.PARAMETER,ElementType.METHOD })
@Retention(RUNTIME)
public @interface NoEncryption {

}

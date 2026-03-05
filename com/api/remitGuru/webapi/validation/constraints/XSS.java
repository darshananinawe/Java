package com.api.remitGuru.webapi.validation.constraints;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

import com.api.remitGuru.webapi.validation.validator.XSSValidator;

@Documented
@Constraint(validatedBy = XSSValidator.class)
@Target({ANNOTATION_TYPE, TYPE})
@Retention(RUNTIME)
public @interface XSS {

    String message() default "{XSS error message.}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}

	
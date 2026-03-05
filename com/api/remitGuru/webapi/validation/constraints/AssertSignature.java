package com.api.remitGuru.webapi.validation.constraints;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

import com.api.remitGuru.webapi.validation.validator.SignatureValidator;

@Target({ TYPE, ANNOTATION_TYPE })
@Retention(RUNTIME)
@Constraint(validatedBy = { SignatureValidator.class })
public @interface AssertSignature {

	String message() default "{com.api.remitGuru.data-integrity-violated.message}";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

//	String[] fields();
}

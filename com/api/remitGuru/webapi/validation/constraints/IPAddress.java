package com.api.remitGuru.webapi.validation.constraints;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

import com.api.remitGuru.webapi.validation.validator.IPAddressValidator;

@Target({ FIELD })
@Retention(RUNTIME)
@Constraint(validatedBy = IPAddressValidator.class)
public @interface IPAddress {

	String message() default "Invalid IP address: expected IPV4/IPV6 address";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}

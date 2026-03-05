package com.api.oneRemit.benefit.validations;

import javax.validation.Payload;
import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import javax.validation.Constraint;

@Target({TYPE,ANNOTATION_TYPE,FIELD,PARAMETER})
@Retention(RUNTIME)
@Constraint(validatedBy = MandatoryValidator.class)
public @interface Mandatory {
	String message();
	
	Class<?>[] groups() default { };
	
	Class<? extends Payload>[] payload() default {}; 
}

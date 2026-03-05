package com.api.oneRemit.benefit.validations;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class MandatoryValidator implements ConstraintValidator<Mandatory, String>{

	@Override
	public void initialize(Mandatory constraintAnnotation) {
	}
	@Override
	public boolean isValid(String field, ConstraintValidatorContext arg1) {
		
		if(field == null ) return false;
		if(field.trim().length() <= 0) return false;
		else return true;
	}

}

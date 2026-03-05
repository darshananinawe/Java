package com.api.remitGuru.webapi.validation.validator;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import com.api.remitGuru.webapi.validation.constraints.ValidChannelId;

public class ChannelIdValidator implements ConstraintValidator <ValidChannelId, CharSequence> {

	@Override
	public void initialize(ValidChannelId arg0) {
		// TODO Auto-generated method stub
		
	}

	@Override
    public boolean isValid(CharSequence charSequence, ConstraintValidatorContext context) {
        if(charSequence == null){
            return true;
        }
        return SiteValidations.validateChannelId(charSequence.toString(),context);
    }	
}

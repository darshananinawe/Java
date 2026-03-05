package com.api.remitGuru.webapi.validation.validator;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import com.api.remitGuru.webapi.validation.constraints.XSS;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class XSSValidator implements ConstraintValidator<XSS, Object> {
	
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
       // Class<?> aClass = value.getClass();
        ObjectMapper mapper = new ObjectMapper();
        try {
            String jsonString = mapper.writeValueAsString(value);
            return xSSCheck(jsonString);
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    private boolean xSSCheck(String requestBody) {
        //TODO: Implement RegEx to validate against special chars
    	
    	
        //return !requestBody.contains("@");
    	return SiteValidations.checkForXSSError(requestBody);
    }

	@Override
	public void initialize(XSS arg0) {
		// TODO Auto-generated method stub
		
	}
}
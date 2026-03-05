package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

public class CSRFRequest extends RemitAPIRequestDTO {
	
	@NotNull
	@NotEmpty
	String paramName;

	@NotNull
	@NotEmpty
	String paramValue;
	public CSRFRequest() {
	}
	public String getParamName() {
		return paramName;
	}
	public void setParamName(String paramName) {
		this.paramName = paramName;
	}
	public String getParamValue() {
		return paramValue;
	}
	public void setParamValue(String paramValue) {
		this.paramValue = paramValue;
	}

}
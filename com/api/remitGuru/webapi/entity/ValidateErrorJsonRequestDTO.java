package com.api.remitGuru.webapi.entity;

public class ValidateErrorJsonRequestDTO extends RemitAPIRequestDTO {

	private String field;

	public String getField() {
		return field;
	}

	public void setField(String field) {
		this.field = field;
	}

	@Override
	public String toString() {
		return "ValidateErrorJsonRequestDTO [field=" + field + "]";
	}
	
}

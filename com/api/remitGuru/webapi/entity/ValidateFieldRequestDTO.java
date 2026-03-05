package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class ValidateFieldRequestDTO extends RemitAPIRequestDTO {

	private String fieldId;
	private String fieldName;
	
	@UpperCase
	private String validationRule;
	
	private String fieldValue;
	private String param1;
	private String param2;
	private String param3;
	private String param4;
	private String param5;
	private String param6;
	
	public String getFieldId() {
		return fieldId;
	}
	public void setFieldId(String fieldId) {
		this.fieldId = fieldId;
	}
	public String getFieldName() {
		return fieldName;
	}
	public void setFieldName(String fieldName) {
		this.fieldName = fieldName;
	}
	
	public String getValidationRule() {
		return (validationRule == null ? "" : validationRule);
	}
	public void setValidationRule(String validationRule) {
		this.validationRule = validationRule;
	}
	public String getFieldValue() {
		return fieldValue;
	}
	public void setFieldValue(String fieldValue) {
		this.fieldValue = fieldValue;
	}
	public String getParam1() {
		return param1;
	}
	public void setParam1(String param1) {
		this.param1 = param1;
	}
	public String getParam2() {
		return param2;
	}
	public void setParam2(String param2) {
		this.param2 = param2;
	}
	public String getParam3() {
		return param3;
	}
	public void setParam3(String param3) {
		this.param3 = param3;
	}
	public String getParam4() {
		return param4;
	}
	public void setParam4(String param4) {
		this.param4 = param4;
	}	
	public String getParam5() {
		return param5;
	}
	public void setParam5(String param5) {
		this.param5 = param5;
	}
	public String getParam6() {
		return param6;
	}
	public void setParam6(String param6) {
		this.param6 = param6;
	}
	
	@Override
	public String toString() {
		return "ValidateFieldRequestDTO [fieldId=" + fieldId + ", fieldName=" + fieldName + ", validationRule="
				+ validationRule + ", fieldValue=" + fieldValue + ", param1=" + param1 + ", param2=" + param2
				+ ", param3=" + param3 + ", param4=" + param4 + ", param5=" + param5 + ", param6=" + param6 + "]";
	}	
}

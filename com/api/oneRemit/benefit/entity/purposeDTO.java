package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class purposeDTO {
	
	@Mandatory(message = "purposeCode is mandatory field")
	String purposeCode;
	@Mandatory(message = "purposeName is mandatory field")
    String purposeName;
	public String getPurposeCode() {
		return purposeCode;
	}
	public void setPurposeCode(String purposeCode) {
		this.purposeCode = purposeCode;
	}
	public String getPurposeName() {
		return purposeName;
	}
	public void setPurposeName(String purposeName) {
		this.purposeName = purposeName;
	}
	@Override
	public String toString() {
		return "purposeDTO [purposeCode=" + purposeCode + ", purposeName=" + purposeName + "]";
	}
	

}

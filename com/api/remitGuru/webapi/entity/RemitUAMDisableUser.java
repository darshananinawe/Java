package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

public class RemitUAMDisableUser extends RemitAPIRequestDTO {

	@NotNull
	@NotEmpty
	String loginId;
	
	String isacRefNumber;

	public RemitUAMDisableUser() {
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getIsacRefNumber() {
		return isacRefNumber;
	}

	public void setIsacRefNumber(String isacRefNumber) {
		this.isacRefNumber = isacRefNumber;
	}
	
}

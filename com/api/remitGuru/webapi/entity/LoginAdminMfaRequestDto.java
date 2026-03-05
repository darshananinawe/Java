package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

public class LoginAdminMfaRequestDto extends RemitAPIRequestDTO {

	@NotNull
	private String loginId;
	@NotNull
	private String password;
	@NotNull
	private String macAddress;

	
	public String getLoginId() {
		return loginId;
	}

	public String getPassword() {
		return password;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getMacAddress() {
		return macAddress;
	}

	public void setMacAddress(String macAddress) {
		this.macAddress = macAddress;
	}

	@Override
	public String toString() {
		return "LoginAdminMfaRequestDto [loginId=" + loginId + ", macAddress=" + macAddress + "]";
	}

}

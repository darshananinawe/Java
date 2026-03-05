package com.api.remitGuru.webapi.entity;

public class UnlockAccountRequestDTO extends RemitAPIRequestDTO {

	private String loginId;
	private String dob;

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	@Override
	public String toString() {
		return "UnlockAccountRequestDTO [loginId=" + loginId + ", dob=" + dob + "]";
	}

}

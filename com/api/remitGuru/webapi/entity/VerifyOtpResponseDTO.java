package com.api.remitGuru.webapi.entity;

public class VerifyOtpResponseDTO extends RemitAPIResponseDTO {

	private String loginId;
	private String firstName;
	private String lastName;
	private String verifiedToken;

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	@Override
	public String toString() {
		return "VerifyOtpResponseDTO [loginId=" + loginId + ", firstName=" + firstName + ", lastName=" + lastName
				+ ", verifiedToken=" + verifiedToken + "]";
	}

}

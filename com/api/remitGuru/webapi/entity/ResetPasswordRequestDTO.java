package com.api.remitGuru.webapi.entity;

public class ResetPasswordRequestDTO extends RemitAPIRequestDTO {

	private String password;
	private String verificationToken;
	private String verifiedToken;
	private String verifyType;
	private String dob;

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getVerificationToken() {
		return verificationToken;
	}

	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	public String getVerifyType() {
		return verifyType;
	}

	public void setVerifyType(String verifyType) {
		this.verifyType = verifyType;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}
	

	@Override
	public String toString() {
		return "ResetPasswordRequestDTO [verificationToken=" + verificationToken
				+ ", verifiedToken=" + verifiedToken + ", verifyType=" + verifyType + ", dob=" + dob + "]";
	}

}

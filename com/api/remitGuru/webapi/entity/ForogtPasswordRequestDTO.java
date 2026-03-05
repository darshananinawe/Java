package com.api.remitGuru.webapi.entity;

import org.hibernate.validator.constraints.NotBlank;

public class ForogtPasswordRequestDTO extends RemitAPIRequestDTO {

	@NotBlank
	private String loginId;

	private String dob;
	private String verifyType;
	private String isNRIUser = "N";
	private String otpOption;
	private String verificationToken;

	public String getIsNRIUser() {
		return isNRIUser;
	}

	public void setIsNRIUser(String isNRIUser) {
		this.isNRIUser = isNRIUser;
	}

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

	public String getVerifyType() {
		return verifyType;
	}

	public void setVerifyType(String verifyType) {
		this.verifyType = verifyType;
	}
	
	public String getOtpOption() {
		return otpOption;
	}

	public void setOtpOption(String otpOption) {
		this.otpOption = otpOption;
	}

	public String getVerificationToken() {
		return verificationToken;
	}

	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}

	@Override
	public String toString() {
		return "ForogtPasswordRequestDTO [loginId=" + loginId + ", dob=" + dob + ", verifyType=" + verifyType
				+ ", isNRIUser=" + isNRIUser + ", otpOption=" + otpOption + ", verificationToken=" + verificationToken + "]";
	}
}

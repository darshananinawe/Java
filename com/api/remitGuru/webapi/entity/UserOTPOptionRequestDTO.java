package com.api.remitGuru.webapi.entity;

public class UserOTPOptionRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String mobileNo;
	private String mobilePhoneCode;
	private String isNewNumber = "N";
	private String areaCode;
	private String phoneNo;
	private String emailId;
	private String otpType;
	
	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getAreaCode() {
		return areaCode;
	}

	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}

	public String getPhoneNo() {
		return phoneNo;
	}

	public void setPhoneNo(String phoneNo) {
		this.phoneNo = phoneNo;
	}

	public String getIsNewNumber() {
		return isNewNumber;
	}

	public void setIsNewNumber(String isNewNumber) {
		this.isNewNumber = isNewNumber;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getOtpType() {
		return otpType;
	}

	public void setOtpType(String otpType) {
		this.otpType = otpType;
	}

	@Override
	public String toString() {
		return "UserOTPOptionRequestDTO [loginId=" + loginId + ", mobileNo=" + mobileNo + ", mobilePhoneCode="
				+ mobilePhoneCode + ", isNewNumber=" + isNewNumber + ", areaCode=" + areaCode + ", phoneNo=" + phoneNo
				+ ", emailId=" + emailId + ", otpType=" + otpType + "]";
	}

}

package com.api.remitGuru.webapi.entity;

public class ForgotLoginIdRequestDTO extends RemitAPIRequestDTO {

	private String mobilePhoneCode;

	private String mobileNo;
	private String emailId;
	private String otpOption;

	public String getOtpOption() {
		return otpOption;
	}

	public void setOtpOption(String otpOption) {
		this.otpOption = otpOption;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	@Override
	public String toString() {
		return "ForgotLoginIdRequestDTO [mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo + ", emailId="
				+ emailId + "]";
	}

}

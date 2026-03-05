package com.api.remitGuru.webapi.entity;

public class SendOtpRequestDTO extends RemitAPIRequestDTO {

	private String loginId;
	private String senderName;
	private String otpType;
	private String mobilePhoneCode;
	private String mobileNo;
	private String emailId;
	private String areaCode;
	private String phoneNo;
	private String resendFlag;
	private String otpOption;
	private String otpService;
	
	private String param1;
	private String param2;
	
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

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getSenderName() {
		return senderName;
	}

	public void setSenderName(String senderName) {
		this.senderName = senderName;
	}

	public String getOtpType() {
		return otpType;
	}

	public void setOtpType(String otpType) {
		this.otpType = otpType;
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

	public String getResendFlag() {
		return resendFlag;
	}

	public void setResendFlag(String resendFlag) {
		this.resendFlag = resendFlag;
	}

	public String getOtpOption() {
		return otpOption;
	}

	public void setOtpOption(String otpOption) {
		this.otpOption = otpOption;
	}
	
	public String getOtpService() {
		return otpService;
	}

	public void setOtpService(String otpService) {
		this.otpService = otpService;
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

	@Override
	public String toString() {
		return "SendOtpRequestDTO [loginId=" + loginId + ", senderName=" + senderName + ", otpType=" + otpType + ", mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo + ", emailId=" + emailId + ", areaCode=" + areaCode + ", phoneNo=" + phoneNo + ", resendFlag=" + resendFlag + ", otpOption=" + otpOption + ", otpService=" + otpService
				+ ", param1=" + param1 + ", param2=" + param2 + "]";
	}

}

package com.api.remitGuru.webapi.entity;

public class EditSenderProfileRequestDTO extends RemitAPIRequestDTO {

	private String mobilePhoneCode;
	private String mobileNo;
	private String areaCode;
	private String phoneNo;
	private String emailId;
	private String sendCountryCode;
	private String verifiedToken;
	private String twofa = "Y";
	
	public String getTwofa() {
		return twofa;
	}
	public void setTwofa(String twofa) {
		this.twofa = twofa;
	}
	public String getVerifiedToken() {
		return verifiedToken;
	}
	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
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
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	
	@Override
	public String toString() {
		return "EditSenderProfileRequestDTO [mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo
				+ ", areaCode=" + areaCode + ", phoneNo=" + phoneNo + ", emailId=" + emailId + ", sendCountryCode="
				+ sendCountryCode + ", verifiedToken=" + verifiedToken + ", twofa=" + twofa + "]";
	}
	
}

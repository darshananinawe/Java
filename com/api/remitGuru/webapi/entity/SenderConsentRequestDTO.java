package com.api.remitGuru.webapi.entity;

public class SenderConsentRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;
	private String fullName;
	private String emailId;
	private String mobileNo;
	private String countryCode;
	private String consentLocation;
	private String consentFrom;
	private String consentType;
	private String isConsentCheck;
	private String nickName;
	
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getConsentLocation() {
		return consentLocation;
	}
	public void setConsentLocation(String consentLocation) {
		this.consentLocation = consentLocation;
	}
	public String getConsentFrom() {
		return consentFrom;
	}
	public void setConsentFrom(String consentFrom) {
		this.consentFrom = consentFrom;
	}
	public String getConsentType() {
		return consentType;
	}
	public void setConsentType(String consentType) {
		this.consentType = consentType;
	}
	public String getIsConsentCheck() {
		return isConsentCheck;
	}
	public void setIsConsentCheck(String isConsentCheck) {
		this.isConsentCheck = isConsentCheck;
	}
	
	public String getNickName() {
		return nickName;
	}
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	
	@Override
	public String toString() {
		return "SenderConsentRequestDTO [rgtn=" + rgtn + ", fullName=" + fullName + ", emailId=" + emailId
				+ ", mobileNo=" + mobileNo + ", countryCode=" + countryCode + ", consentLocation=" + consentLocation
				+ ", consentFrom=" + consentFrom + ", consentType=" + consentType + ", isConsentCheck=" + isConsentCheck
				+ ", nickName=" + nickName + "]";
	}
	
	

}

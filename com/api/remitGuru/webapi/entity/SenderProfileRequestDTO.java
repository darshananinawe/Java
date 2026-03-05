package com.api.remitGuru.webapi.entity;

public class SenderProfileRequestDTO extends RemitAPIRequestDTO {

	private String mobilePhoneCode;
	private String mobileNo;
	
	private String altMobilePhoneCode;
	private String altMobileNo;
	private String industry;
	private String income;
	private String altEmailId;
	private String phoneCityCode;
	private String address;
	private String city;
	private String region;
	private String postCode;
	private String isMobileVerified;
	private String address2;
	private String emailId;
	private String isEmailVerified;
	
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
	public String getAltMobilePhoneCode() {
		return altMobilePhoneCode;
	}
	public void setAltMobilePhoneCode(String altMobilePhoneCode) {
		this.altMobilePhoneCode = altMobilePhoneCode;
	}
	public String getAltMobileNo() {
		return altMobileNo;
	}
	public void setAltMobileNo(String altMobileNo) {
		this.altMobileNo = altMobileNo;
	}
	public String getIndustry() {
		return industry;
	}
	public void setIndustry(String industry) {
		this.industry = industry;
	}
	public String getIncome() {
		return income;
	}
	public void setIncome(String income) {
		this.income = income;
	}
	
	public String getAltEmailId() {
		return altEmailId;
	}
	public void setAltEmailId(String altEmailId) {
		this.altEmailId = altEmailId;
	}
	public String getPhoneCityCode() {
		return phoneCityCode;
	}
	public void setPhoneCityCode(String phoneCityCode) {
		this.phoneCityCode = phoneCityCode;
	}
	
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	
	public String getRegion() {
		return region;
	}
	public void setRegion(String region) {
		this.region = region;
	}
	
	public String getPostCode() {
		return postCode;
	}
	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}
	
	public String getIsMobileVerified() {
		return isMobileVerified;
	}
	public void setIsMobileVerified(String isMobileVerified) {
		this.isMobileVerified = isMobileVerified;
	}
	
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	
	public String getIsEmailVerified() {
		return isEmailVerified;
	}
	public void setIsEmailVerified(String isEmailVerified) {
		this.isEmailVerified = isEmailVerified;
	}
	@Override
	public String toString() {
		return "SenderProfileRequestDTO [mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo
				+ ", altMobilePhoneCode=" + altMobilePhoneCode + ", altMobileNo=" + altMobileNo + ", industry="
				+ industry + ", income=" + income + ", altEmailId=" + altEmailId + ", phoneCityCode=" + phoneCityCode + 
				", address=" + address + ", city=" + city + ", region=" + region + ", postCode=" + postCode + ", isMobileVerified=" + isMobileVerified + ",address2=" + address2 + ",emailId=" + emailId + ",isEmailVerified=" + isEmailVerified + "]";
	}	
}

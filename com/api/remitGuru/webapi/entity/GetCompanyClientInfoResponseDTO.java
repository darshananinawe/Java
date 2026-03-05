package com.api.remitGuru.webapi.entity;

public class GetCompanyClientInfoResponseDTO extends RemitAPIResponseDTO {

	private String firstname;
	private String middlename;
	private String lastname;
	private String clientType;
	private String emailId;
	private String mobileNo;
	private String companyName;
	private String address1;
	private String address2;
	private String country;
	private String state;
	private String city;
	private String userId;
	private String ccId;
	private String zipCode;
	
	public String getFirstname() {
		return firstname;
	}
	public void setFirstname(String firstname) {
		this.firstname = firstname;
	}
	public String getMiddlename() {
		return middlename;
	}
	public void setMiddlename(String middlename) {
		this.middlename = middlename;
	}
	public String getLastname() {
		return lastname;
	}
	public void setLastname(String lastname) {
		this.lastname = lastname;
	}
	public String getClientType() {
		return clientType;
	}
	public void setClientType(String clientType) {
		this.clientType = clientType;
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
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}	
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getCcId() {
		return ccId;
	}
	public void setCcId(String ccId) {
		this.ccId = ccId;
	}	
	public String getZipCode() {
		return zipCode;
	}
	public void setZipCode(String zipCode) {
		this.zipCode = zipCode;
	}
	
	
	@Override
	public String toString() {
		return "GetCompanyClientInfoResponseDTO [firstname=" + firstname + ", middlename=" + middlename + ", lastname="
				+ lastname + ", clientType=" + clientType + ", emailId=" + emailId + ", mobileNo=" + mobileNo
				+ ", companyName=" + companyName + ", address1=" + address1 + ", address2=" + address2 + ", country="
				+ country + ", state=" + state + ", city=" + city + ", userId=" + userId + ", ccId=" + ccId
				+ ", zipCode=" + zipCode + "]";
	}
	
	
}

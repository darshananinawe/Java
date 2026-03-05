package com.api.remitGuru.webapi.entity;

public class IfrUserRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String customerType;
	private String cifId;
	private String mobile;
	private String email;
	private String firstName;
	private String middleName;
	private String sendCountry;	
	private String lastName;
	private String address1;				
	private String state;	
	private String city;	
	private String recvCountry;	
	private String zip;
	private String mobileCountryCode;
	private String accountNumbers;
	private String bankName;
	private String SchemeCode;
	private String sourceType;
	private String dateOfBirth;
	private String ifsc;
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getCustomerType() {
		return customerType;
	}
	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}
	public String getCifId() {
		return cifId;
	}
	public void setCifId(String cifId) {
		this.cifId = cifId;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getMiddleName() {
		return middleName;
	}
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}
	public String getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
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
	public String getRecvCountry() {
		return recvCountry;
	}
	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}
	public String getZip() {
		return zip;
	}
	public void setZip(String zip) {
		this.zip = zip;
	}
	public String getMobileCountryCode() {
		return mobileCountryCode;
	}
	public void setMobileCountryCode(String mobileCountryCode) {
		this.mobileCountryCode = mobileCountryCode;
	}
	public String getAccountNumbers() {
		return accountNumbers;
	}
	public void setAccountNumbers(String accountNumbers) {
		this.accountNumbers = accountNumbers;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getSchemeCode() {
		return SchemeCode;
	}
	public void setSchemeCode(String schemeCode) {
		SchemeCode = schemeCode;
	}
	
	public String getSourceType() {
		return sourceType;
	}
	public void setSourceType(String sourceType) {
		this.sourceType = sourceType;
	}
	
	public String getDateOfBirth() {
		return dateOfBirth;
	}
	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}
	public String getIfsc() {
		return ifsc;
	}
	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}
	@Override
	public String toString() {
		return "IfrUserRequestDTO [loginId=" + loginId + ", customerType=" + customerType + ", cifId=" + cifId
				+ ", mobile=" + mobile + ", email=" + email + ", firstName=" + firstName + ", middleName="
				+ middleName + ", sendCountry=" + sendCountry + ", lastName=" + lastName + ", address1=" + address1
				+ ", state=" + state + ", city=" + city + ", recvCountry=" + recvCountry + ", zip=" + zip
				+ ", mobileCountryCode=" + mobileCountryCode + ", accountNumbers=" + accountNumbers + ", bankName="
				+ bankName + ", SchemeCode=" + SchemeCode + ", sourceType=" + sourceType + ", dateOfBirth=" + dateOfBirth + ", ifsc=" + ifsc + "]";
	}
}

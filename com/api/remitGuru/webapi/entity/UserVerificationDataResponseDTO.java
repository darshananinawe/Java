package com.api.remitGuru.webapi.entity;

public class UserVerificationDataResponseDTO extends RemitAPIResponseDTO {
	
	private String firstName;
	private String middleName;
	private String lastName;
    
	private String emailId;
	private String dob;
	private String gender;
	private String mobilePhoneCode;
	
	private String mobileNo;

	private String altMobilePhoneCode;
	
	private String altMobileNo;

	private String address1;
	private String address2;
	private String address3;
	private String address4;
	private String address5;
	private String state;
	private String city;
	private String zip;
	private String countryCode;

	private String industry;
	private String income;
	
	private String occupation;
	private String stateCode;
	
	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getStateCode() {
		return stateCode;
	}

	public void setStateCode(String stateCode) {
		this.stateCode = stateCode;
	}

	private String sin;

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

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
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

	public String getAddress3() {
		return address3;
	}

	public void setAddress3(String address3) {
		this.address3 = address3;
	}

	public String getAddress4() {
		return address4;
	}

	public void setAddress4(String address4) {
		this.address4 = address4;
	}

	public String getAddress5() {
		return address5;
	}

	public void setAddress5(String address5) {
		this.address5 = address5;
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

	public String getZip() {
		return zip;
	}

	public void setZip(String zip) {
		this.zip = zip;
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

	public String getSin() {
		return sin;
	}

	public void setSin(String sin) {
		this.sin = sin;
	}

	@Override
	public String toString() {
		return "UserVerificationDataResponseDTO [firstName=" + firstName + ", middleName=" + middleName + ", lastName="
				+ lastName + ", emailId=" + emailId + ", dob=" + dob + ", gender=" + gender + ", mobilePhoneCode="
				+ mobilePhoneCode + ", mobileNo=" + mobileNo + ", altMobilePhoneCode=" + altMobilePhoneCode
				+ ", altMobileNo=" + altMobileNo + ", address1=" + address1 + ", address2=" + address2 + ", address3="
				+ address3 + ", address4=" + address4 + ", address5=" + address5 + ", state=" + state + ", city=" + city
				+ ", zip=" + zip + ", countryCode=" + countryCode + ", industry=" + industry + ", income=" + income
				+ ", occupation=" + occupation + ", stateCode=" + stateCode + ", sin=" + sin + "]";
	}
}

package com.api.remitGuru.webapi.entity;

public class CheckDedupRequestDTO  extends RemitAPIRequestDTO {

	private String countryCode;
	private String emailId;
	private String mobilePhoneCode;
	private String mobileNo;		
	private String firstName;
	private String lastName;
	private String middleName;
	private String dob;
	private String uniqueIdentifierType;
	private String uniqueIdentifierValue;
	private String custType;
	private String prevEmailId;
	private String prevMobileNo;
	private String citizenship;
	private String action ;
	private String isExistingUser = "N";
	
	public String getIsExistingUser() {
		return isExistingUser;
	}
	public void setIsExistingUser(String isExistingUser) {
		this.isExistingUser = isExistingUser;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
	public String getPrevEmailId() {
		return prevEmailId;
	}
	public void setPrevEmailId(String prevEmailId) {
		this.prevEmailId = prevEmailId;
	}
	public String getPrevMobileNo() {
		return prevMobileNo;
	}
	public void setPrevMobileNo(String prevMobileNo) {
		this.prevMobileNo = prevMobileNo;
	}

	public String getCitizenship() {
		return citizenship;
	}
	public void setCitizenship(String citizenship) {
		this.citizenship = citizenship;
	}

	public String getUniqueIdentifierType() {
		return uniqueIdentifierType;
	}
	public void setUniqueIdentifierType(String uniqueIdentifierType) {
		this.uniqueIdentifierType = uniqueIdentifierType;
	}
	public String getUniqueIdentifierValue() {
		return uniqueIdentifierValue;
	}
	public void setUniqueIdentifierValue(String uniqueIdentifierValue) {
		this.uniqueIdentifierValue = uniqueIdentifierValue;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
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
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	
	public String getMiddleName() {
		return middleName;
	}
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}
	public String getDob() {
		return dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
	}
	
	public String getCustType() {
		return custType;
	}
	public void setCustType(String custType) {
		this.custType = custType;
	}
	@Override
	public String toString() {
		return "CheckDedupRequestDTO [countryCode=" + countryCode + ", emailId=" + emailId + ", mobilePhoneCode="
				+ mobilePhoneCode + ", mobileNo=" + mobileNo + ", firstName=" + firstName + ", lastName=" + lastName
				+ ", middleName=" + middleName + ", dob=" + dob + ", uniqueIdentifierType=" + uniqueIdentifierType
				+ ", uniqueIdentifierValue=" + uniqueIdentifierValue + ", custType=" + custType + ", prevEmailId="
				+ prevEmailId + ", prevMobileNo=" + prevMobileNo + ", citizenship=" + citizenship + ", action=" + action
				+ ", isExistingUser=" + isExistingUser + "]";
	}
 
}

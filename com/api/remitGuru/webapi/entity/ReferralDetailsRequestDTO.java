package com.api.remitGuru.webapi.entity;

public class ReferralDetailsRequestDTO extends RemitAPIRequestDTO {

	private String firstName;
	private String lastName;
	private String emailId;
	private String mobilePhoneCode;
	private String mobileNo;
	private String countryCode;
	private String LoginId;
	public String getLoginId() {
		return LoginId;
	}

	public void setLoginId(String loginId) {
		LoginId = loginId;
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

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	
	@Override
	public String toString() {
		return "ReferralDetailsRequestDTO [LoginId=" + LoginId + ", firstName=" + firstName + ", lastName=" + lastName
				+ ", emailId=" + emailId + ", mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo
				+ ", countryCode=" + countryCode + "]";
	}

}

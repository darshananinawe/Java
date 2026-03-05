package com.api.remitGuru.webapi.entity;

public class C2RCRNDataResponseDTO extends RemitAPIResponseDTO {
	private String title;
	private String first_name;
	private String middle_name;
	private String last_name;
	private String date_of_birth;
	private String Gender;
	private String address1;
	private String address2;
	private String address3;
	private String city;
	private String state;
	private String country;
	private String zip;
	private String phone;
	private String email_id;
	private String MOBILE_NO;
	private String mobileCountryCode;
	private String accessToken;
	private String bankAcctStatusCode;
	private String accountNumber;
	
	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getFirst_name() {
		return first_name;
	}

	public void setFirst_name(String first_name) {
		this.first_name = first_name;
	}

	public String getMiddle_name() {
		return middle_name;
	}

	public void setMiddle_name(String middle_name) {
		this.middle_name = middle_name;
	}

	public String getLast_name() {
		return last_name;
	}

	public void setLast_name(String last_name) {
		this.last_name = last_name;
	}

	public String getDate_of_birth() {
		return date_of_birth;
	}

	public void setDate_of_birth(String date_of_birth) {
		this.date_of_birth = date_of_birth;
	}

	public String getGender() {
		return Gender;
	}

	public void setGender(String gender) {
		Gender = gender;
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

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getZip() {
		return zip;
	}

	public void setZip(String zip) {
		this.zip = zip;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail_id() {
		return email_id;
	}

	public void setEmail_id(String email_id) {
		this.email_id = email_id;
	}

	public String getMOBILE_NO() {
		return MOBILE_NO;
	}

	public void setMOBILE_NO(String mOBILE_NO) {
		MOBILE_NO = mOBILE_NO;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	
	public String getBankAcctStatusCode() {
		return bankAcctStatusCode;
	}

	public void setBankAcctStatusCode(String bankAcctStatusCode) {
		this.bankAcctStatusCode = bankAcctStatusCode;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getMobileCountryCode() {
		return mobileCountryCode;
	}

	public void setMobileCountryCode(String mobileCountryCode) {
		this.mobileCountryCode = mobileCountryCode;
	}

	@Override
	public String toString() {
		return "C2RCRNDataResponseDTO [title=" + title + ", first_name=" + first_name + ", middle_name=" + middle_name + ", last_name=" + last_name
				+ ", date_of_birth=" + date_of_birth + ", Gender=" + Gender + ", address1=" + address1 + ", address2=" + address2 + ", address3=" + address3 + ", city=" + city + ", state=" + state + ", country=" + country + ", zip=" + zip + ", phone=" + phone + ", email_id=" + email_id + ", MOBILE_NO=" + MOBILE_NO + ", accessToken=" + accessToken + ",bankAcctStatusCode=" + bankAcctStatusCode + ",accountNumber=" + accountNumber + ", mobileCountryCode=" + mobileCountryCode + "]";
	}
}

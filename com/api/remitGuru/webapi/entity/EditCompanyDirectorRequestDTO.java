package com.api.remitGuru.webapi.entity;

public class EditCompanyDirectorRequestDTO extends RemitAPIRequestDTO {
	
	private String userId;
	private String emailId;
	private String salutation;
	private String nationality;
	private String gender;
	private String address1;
	private String address2;	
	private String state;
	private String city;
	private String country;
	private String postalCode;
	private String sendCountry;
	private String passportNumber;
	private String passportExpiryDate;
	private String drivingLicenceNumber;
	private String drivingLicenceExpiryDate;
	private String userType;
	private String userTypePEP;
	private String userTypeIAS;
	private String panNumber;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getSalutation() {
		return salutation;
	}
	public void setSalutation(String salutation) {
		this.salutation = salutation;
	}
	public String getNationality() {
		return nationality;
	}
	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	public String getGender() {
		return gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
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
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getPostalCode() {
		return postalCode;
	}
	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}
	public String getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}
	public String getPassportNumber() {
		return passportNumber;
	}
	public void setPassportNumber(String passportNumber) {
		this.passportNumber = passportNumber;
	}
	public String getPassportExpiryDate() {
		return passportExpiryDate;
	}
	public void setPassportExpiryDate(String passportExpiryDate) {
		this.passportExpiryDate = passportExpiryDate;
	}
	public String getDrivingLicenceNumber() {
		return drivingLicenceNumber;
	}
	public void setDrivingLicenceNumber(String drivingLicenceNumber) {
		this.drivingLicenceNumber = drivingLicenceNumber;
	}
	public String getDrivingLicenceExpiryDate() {
		return drivingLicenceExpiryDate;
	}
	public void setDrivingLicenceExpiryDate(String drivingLicenceExpiryDate) {
		this.drivingLicenceExpiryDate = drivingLicenceExpiryDate;
	}
	public String getUserType() {
		return userType;
	}
	public void setUserType(String userType) {
		this.userType = userType;
	}
	public String getUserTypePEP() {
		return userTypePEP;
	}
	public void setUserTypePEP(String userTypePEP) {
		this.userTypePEP = userTypePEP;
	}
	public String getUserTypeIAS() {
		return userTypeIAS;
	}
	public void setUserTypeIAS(String userTypeIAS) {
		this.userTypeIAS = userTypeIAS;
	}
	public String getPanNumber() {
		return panNumber;
	}
	public void setPanNumber(String panNumber) {
		this.panNumber = panNumber;
	}
	
	@Override
	public String toString() {
		return "EditCompanyDirectorRequestDTO [userId=" + userId + ", emailId=" + emailId + ", salutation=" + salutation
				+ ", nationality=" + nationality + ", gender=" + gender + ", address1=" + address1 + ", address2="
				+ address2 + ", state=" + state + ", city=" + city + ", country=" + country + ", postalCode="
				+ postalCode + ", sendCountry=" + sendCountry + ", passportNumber=" + passportNumber
				+ ", passportExpiryDate=" + passportExpiryDate + ", drivingLicenceNumber=" + drivingLicenceNumber
				+ ", drivingLicenceExpiryDate=" + drivingLicenceExpiryDate + ", userType=" + userType + ", userTypePEP="
				+ userTypePEP + ", userTypeIAS=" + userTypeIAS + ", panNumber=" + panNumber + "]";
	}	
}

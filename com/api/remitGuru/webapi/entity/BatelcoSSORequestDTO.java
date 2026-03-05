package com.api.remitGuru.webapi.entity;

public class BatelcoSSORequestDTO extends RemitAPIRequestXSSByPassDTO {
	
	private String countryIsoCode;
	private String firstName;
	private String middleName;
	private String lastName;
	private String btUserId;
	private String emailId;
	private String dateOfBirth;
	private String gender;
	private String mobilePhoneCode;
	private String mobileNo;
	private String address1;
	private String state;
	private String city;
	private String zip;
	private String nationality;
	private String typeOfId;
	private String idExpiryDate;
	private String occupation;
	private String senderStatus;
	
	public String getCountryIsoCode() {
		return countryIsoCode;
	}
	public void setCountryIsoCode(String countryIsoCode) {
		this.countryIsoCode = countryIsoCode;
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
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getBtUserId() {
		return btUserId;
	}
	public void setBtUserId(String btUserId) {
		this.btUserId = btUserId;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getDateOfBirth() {
		return dateOfBirth;
	}
	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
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
	public String getZip() {
		return zip;
	}
	public void setZip(String zip) {
		this.zip = zip;
	}
	public String getNationality() {
		return nationality;
	}
	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	public String getTypeOfId() {
		return typeOfId;
	}
	public void setTypeOfId(String typeOfId) {
		this.typeOfId = typeOfId;
	}
	public String getIdExpiryDate() {
		return idExpiryDate;
	}
	public void setIdExpiryDate(String idExpiryDate) {
		this.idExpiryDate = idExpiryDate;
	}
	public String getOccupation() {
		return occupation;
	}
	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}
	public String getSenderStatus() {
		return senderStatus;
	}
	public void setSenderStatus(String senderStatus) {
		this.senderStatus = senderStatus;
	}
	@Override
	public String toString() {
		return "BatelcoSSORequestDTO [countryIsoCode=" + countryIsoCode + ", firstName=" + firstName + ", middleName="
				+ middleName + ", lastName=" + lastName + ", btUserId=" + btUserId + ", emailId=" + emailId
				+ ", dateOfBirth=" + dateOfBirth + ", gender=" + gender + ", mobilePhoneCode=" + mobilePhoneCode
				+ ", mobileNo=" + mobileNo + ", address1=" + address1 + ", state=" + state + ", city=" + city + ", zip="
				+ zip + ", nationality=" + nationality + ", typeOfId=" + typeOfId + ", idExpiryDate=" + idExpiryDate
				+ ", occupation=" + occupation + ", senderStatus=" + senderStatus + "]";
	}
}


package com.api.remitGuru.webapi.entity;

public class ViAmericaUpdateSenderRequestDTO extends RemitAPIRequestDTO{
	private String viaIdToken;
	private String loginId;

	private String name;
	private String lastName;
	private String secondLastName;
	private String phone;
	private String phoneCountryCode;
	private String birthDate;
	private String addressLine1;
	private String addressLine2;
	private String countryId;
	private String stateId;
	private String cityName;
	private String employer;
	private String employerPhoneNumber;
	private String employerPNCountryCode;
	private String originFounds;
	private String industry;
	private String occupation;
	private String ssnNumber;
	private String countryIssuerId;
	private String documentNumber;
	private String documentType;
	private String expirationDate;
	private String stateIssuerId;	
	
	private String idIndustry;	
	private String idJob;	
	
	private String idSenderGlobal;// sender id;
	private String zipCode;
	
	public String getViaIdToken() {
		return viaIdToken;
	}
	public void setViaIdToken(String viaIdToken) {
		this.viaIdToken = viaIdToken;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getSecondLastName() {
		return secondLastName;
	}
	public void setSecondLastName(String secondLastName) {
		this.secondLastName = secondLastName;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getBirthDate() {
		return birthDate;
	}
	public void setBirthDate(String birthDate) {
		this.birthDate = birthDate;
	}
	public String getAddressLine1() {
		return addressLine1;
	}
	public void setAddressLine1(String addressLine1) {
		this.addressLine1 = addressLine1;
	}
	public String getAddressLine2() {
		return addressLine2;
	}
	public void setAddressLine2(String addressLine2) {
		this.addressLine2 = addressLine2;
	}
	public String getCountryId() {
		return countryId;
	}
	public void setCountryId(String countryId) {
		this.countryId = countryId;
	}
	public String getStateId() {
		return stateId;
	}
	public void setStateId(String stateId) {
		this.stateId = stateId;
	}
	public String getCityName() {
		return cityName;
	}
	public void setCityName(String cityName) {
		this.cityName = cityName;
	}
	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}
	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}
	public String getZipCode() {
		return zipCode;
	}
	public void setZipCode(String zipCode) {
		this.zipCode = zipCode;
	}
	
	public String getEmployer() {
		return employer;
	}
	public void setEmployer(String employer) {
		this.employer = employer;
	}
	public String getEmployerPhoneNumber() {
		return employerPhoneNumber;
	}
	public void setEmployerPhoneNumber(String employerPhoneNumber) {
		this.employerPhoneNumber = employerPhoneNumber;
	}
	public String getOriginFounds() {
		return originFounds;
	}
	public void setOriginFounds(String originFounds) {
		this.originFounds = originFounds;
	}
	public String getIndustry() {
		return industry;
	}
	public void setIndustry(String industry) {
		this.industry = industry;
	}
	public String getOccupation() {
		return occupation;
	}
	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}
	public String getSsnNumber() {
		return ssnNumber;
	}
	public void setSsnNumber(String ssnNumber) {
		this.ssnNumber = ssnNumber;
	}
	public String getCountryIssuerId() {
		return countryIssuerId;
	}
	public void setCountryIssuerId(String countryIssuerId) {
		this.countryIssuerId = countryIssuerId;
	}
	public String getDocumentNumber() {
		return documentNumber;
	}
	public void setDocumentNumber(String documentNumber) {
		this.documentNumber = documentNumber;
	}
	public String getDocumentType() {
		return documentType;
	}
	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}
	public String getExpirationDate() {
		return expirationDate;
	}
	public void setExpirationDate(String expirationDate) {
		this.expirationDate = expirationDate;
	}
	public String getStateIssuerId() {
		return stateIssuerId;
	}
	public void setStateIssuerId(String stateIssuerId) {
		this.stateIssuerId = stateIssuerId;
	}
	
	public String getIdIndustry() {
		return idIndustry;
	}
	public void setIdIndustry(String idIndustry) {
		this.idIndustry = idIndustry;
	}
	public String getIdJob() {
		return idJob;
	}
	public void setIdJob(String idJob) {
		this.idJob = idJob;
	}
	
	public String getPhoneCountryCode() {
		return phoneCountryCode;
	}
	public void setPhoneCountryCode(String phoneCountryCode) {
		this.phoneCountryCode = phoneCountryCode;
	}
	public String getEmployerPNCountryCode() {
		return employerPNCountryCode;
	}
	public void setEmployerPNCountryCode(String employerPNCountryCode) {
		this.employerPNCountryCode = employerPNCountryCode;
	}
	@Override
	public String toString() {
		return "ViAmericaBeneficiaryRequestDTO [viaIdToken=" + viaIdToken + ", loginId=" + loginId + ", name=" + name + ", lastName=" + lastName + ", secondLastName=" + secondLastName + ", phone=" + phone + ", birthDate=" + birthDate + ", addressLine1=" + addressLine1 + ", addressLine2=" + addressLine2 + ", countryId=" + countryId + ", stateId="
				+ stateId + ", cityName=" + cityName + ", zipCode=" + zipCode + ", employer=" + employer + ", employerPhoneNumber=" + employerPhoneNumber + ", originFounds=" + originFounds + ", industry =" + industry + ", occupation=" + occupation + ", ssnNumber=" + ssnNumber + ", countryIssuerId=" + countryIssuerId + ", documentNumber=" + documentNumber + ", documentType =" + documentType + ", expirationDate=" + expirationDate + ", stateIssuerId=" + stateIssuerId + ", idIndustry=" + idIndustry + ",idJob=" + idJob + ",phoneCountryCode=" + phoneCountryCode + ",employerPNCountryCode=" + employerPNCountryCode + "]";
	}
}

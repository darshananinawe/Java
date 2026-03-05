package com.api.remitGuru.webapi.entity;

public class CompanyDataResponseDTO extends RemitAPIResponseDTO {
	
	private String recordStatus;
	private String emailId;
	private String registeredBusinessName;
	private String companyType;
	private String dateOfIncorporation;
	private String businessAddress;
	private String businessState;
	private String businessCity;
	private String businessZipCode;
	private String companyName;
	private String countryCode;
	private String mobileNo;
	private String businessAddress1;
	private String website;
	
	public String getBusinessAddress1() {
		return businessAddress1;
	}

	public void setBusinessAddress1(String businessAddress1) {
		this.businessAddress1 = businessAddress1;
	}

	public String getWebsite() {
		return website;
	}

	public void setWebsite(String website) {
		this.website = website;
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
	
	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	
	public String getRecordStatus() {
		return recordStatus;
	}

	public void setRecordStatus(String recordStatus) {
		this.recordStatus = recordStatus;
	}
	
	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	
	public String getRegisteredBusinessName() {
		return registeredBusinessName;
	}

	public void setRegisteredBusinessName(String registeredBusinessName) {
		this.registeredBusinessName = registeredBusinessName;
	}
	
	public String getCompanyType() {
		return companyType;
	}

	public void setCompanyType(String companyType) {
		this.companyType = companyType;
	}
	
	public String getDateOfIncorporation() {
		return dateOfIncorporation;
	}

	public void setDateOfIncorporation(String dateOfIncorporation) {
		this.dateOfIncorporation = dateOfIncorporation;
	}
	
	public String getBusinessAddress() {
		return businessAddress;
	}

	public void setBusinessAddress(String businessAddress) {
		this.businessAddress = businessAddress;
	}
	
	public String getBusinessState() {
		return businessState;
	}

	public void setBusinessState(String businessState) {
		this.businessState = businessState;
	}
	
	public String getBusinessCity() {
		return businessCity;
	}

	public void setBusinessCity(String businessCity) {
		this.businessCity = businessCity;
	}

	public String getBusinessZipCode() {
		return businessZipCode;
	}

	public void setBusinessZipCode(String businessZipCode) {
		this.businessZipCode = businessZipCode;
	}

	@Override
	public String toString() {
		return "CompanyDataResponseDTO [recordStatus=" + recordStatus + ", emailId=" + emailId
				+ ", registeredBusinessName=" + registeredBusinessName + ", companyType=" + companyType
				+ ", dateOfIncorporation=" + dateOfIncorporation + ", businessAddress=" + businessAddress
				+ ", businessState=" + businessState + ", businessCity=" + businessCity + ", businessZipCode="
				+ businessZipCode + ", companyName=" + companyName + ", countryCode=" + countryCode + ", mobileNo="
				+ mobileNo + ", businessAddress1=" + businessAddress1 + ", website=" + website + "]";
	}
}

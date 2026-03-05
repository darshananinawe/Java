package com.api.remitGuru.webapi.entity;

public class OFACScreenClientRequestDTO extends RemitAPIRequestDTO {

	private String apiKey;
	private String includeAlias;
	private String informalName;
	private String minScore;

	private String format;
	private String source;
	private String type;

	private String name;
	private String dob; // "2022-12-21",

	private String citizenship;
	private String phoneNumber;
	private String address1;
	private String address2;
	private String address3;
	private String address4;

	private String city;
	private String stateOrProvince;
	private String postalCode;
	private String country;
	private String passportNumber;
	private String passportCountry;

	private String licenseNumber;
	private String licenseCountry;
	private String gender;
	private String ssn;
	private String taxId;
	private String digitalCurrencyAddress;

	private String idSource;
	private String sourceId;
	private String idType;
	private String idNumber;
	private String idCountry;
	private String idIssueDate;
	private String idExpirationDate;
	private String idDetailsString;

	public String getApiKey() {
		return apiKey;
	}

	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}

	public String getIncludeAlias() {
		return includeAlias;
	}

	public void setIncludeAlias(String includeAlias) {
		this.includeAlias = includeAlias;
	}

	public String getInformalName() {
		return informalName;
	}

	public void setInformalName(String informalName) {
		this.informalName = informalName;
	}

	public String getMinScore() {
		return minScore;
	}

	public void setMinScore(String minScore) {
		this.minScore = minScore;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getCitizenship() {
		return citizenship;
	}

	public void setCitizenship(String citizenship) {
		this.citizenship = citizenship;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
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

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getStateOrProvince() {
		return stateOrProvince;
	}

	public void setStateOrProvince(String stateOrProvince) {
		this.stateOrProvince = stateOrProvince;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getPassportNumber() {
		return passportNumber;
	}

	public void setPassportNumber(String passportNumber) {
		this.passportNumber = passportNumber;
	}

	public String getPassportCountry() {
		return passportCountry;
	}

	public void setPassportCountry(String passportCountry) {
		this.passportCountry = passportCountry;
	}

	public String getLicenseNumber() {
		return licenseNumber;
	}

	public void setLicenseNumber(String licenseNumber) {
		this.licenseNumber = licenseNumber;
	}

	public String getLicenseCountry() {
		return licenseCountry;
	}

	public void setLicenseCountry(String licenseCountry) {
		this.licenseCountry = licenseCountry;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getSsn() {
		return ssn;
	}

	public void setSsn(String ssn) {
		this.ssn = ssn;
	}

	public String getTaxId() {
		return taxId;
	}

	public void setTaxId(String taxId) {
		this.taxId = taxId;
	}

	public String getDigitalCurrencyAddress() {
		return digitalCurrencyAddress;
	}

	public void setDigitalCurrencyAddress(String digitalCurrencyAddress) {
		this.digitalCurrencyAddress = digitalCurrencyAddress;
	}

	public String getIdSource() {
		return idSource;
	}

	public void setIdSource(String idSource) {
		this.idSource = idSource;
	}

	public String getSourceId() {
		return sourceId;
	}

	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}

	public String getIdType() {
		return idType;
	}

	public void setIdType(String idType) {
		this.idType = idType;
	}

	public String getIdNumber() {
		return idNumber;
	}

	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}

	public String getIdCountry() {
		return idCountry;
	}

	public void setIdCountry(String idCountry) {
		this.idCountry = idCountry;
	}

	public String getIdIssueDate() {
		return idIssueDate;
	}

	public void setIdIssueDate(String idIssueDate) {
		this.idIssueDate = idIssueDate;
	}

	public String getIdExpirationDate() {
		return idExpirationDate;
	}

	public void setIdExpirationDate(String idExpirationDate) {
		this.idExpirationDate = idExpirationDate;
	}

	public String getIdDetailsString() {
		return idDetailsString;
	}

	public void setIdDetailsString(String idDetailsString) {
		this.idDetailsString = idDetailsString;
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return "OFACScreenClientRequestDTO [apiKey=" + apiKey + ", includeAlias=" + includeAlias + ", informalName=" + informalName + ", minScore=" + minScore + ", format=" + format + ", source=" + source + ", type=" + type + ", name=" + name + ", dob=" + dob + ", citizenship=" + citizenship + ", phoneNumber=" + phoneNumber + ", address1="
				+ address1 + ", address2=" + address2 + ", address3=" + address3 + ", address4=" + address4 + ", city=" + city + ", stateOrProvince=" + stateOrProvince + ", postalCode=" + postalCode + ", country=" + country + ", passportNumber=" + passportNumber + ", passportCountry=" + passportCountry + ", licenseNumber=" + licenseNumber
				+ ", licenseCountry=" + licenseCountry + ", gender=" + gender + ", ssn=" + ssn + ", taxId=" + taxId + ", digitalCurrencyAddress=" + digitalCurrencyAddress + ", idSource=" + idSource + ", sourceId=" + sourceId + ", idType=" + idType + ", idNumber=" + idNumber + ", idCountry=" + idCountry + ", idIssueDate=" + idIssueDate
				+ ", idExpirationDate=" + idExpirationDate + ", idDetailsString=" + idDetailsString + "]";
	}

}

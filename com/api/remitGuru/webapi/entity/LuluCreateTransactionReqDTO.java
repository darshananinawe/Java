package com.api.remitGuru.webapi.entity;

public class LuluCreateTransactionReqDTO extends RemitAPIRequestDTO {

	private String accessToken;
	private String type;
	private String sourceOfIncome;
	private String purposeOfTxn;
	private String instrument;
	private String message;
	private String customerNumber;
	private String mobilePhoneCode;
	private String mobileNumber;
	private String firstName;
	private String lastName;
	private String dateOfBirth;
	private String gender;
	private String addressType;
	private String addressLine;
	private String streetName;
	private String buildingNumber;
	private String postCode;
	private String poBox;
	private String townName;
	private String countrySubdivision;
	private String countryCode;
	private String nationality;
	private String relationCode;
	private String accountTypeCode;
	private String accountNumber;
	private String routingCode;
	private String quoteId;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getSourceOfIncome() {
		return sourceOfIncome;
	}

	public void setSourceOfIncome(String sourceOfIncome) {
		this.sourceOfIncome = sourceOfIncome;
	}

	public String getPurposeOfTxn() {
		return purposeOfTxn;
	}

	public void setPurposeOfTxn(String purposeOfTxn) {
		this.purposeOfTxn = purposeOfTxn;
	}

	public String getInstrument() {
		return instrument;
	}

	public void setInstrument(String instrument) {
		this.instrument = instrument;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getCustomerNumber() {
		return customerNumber;
	}

	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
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

	public String getAddressType() {
		return addressType;
	}

	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}

	public String getAddressLine() {
		return addressLine;
	}

	public void setAddressLine(String addressLine) {
		this.addressLine = addressLine;
	}

	public String getStreetName() {
		return streetName;
	}

	public void setStreetName(String streetName) {
		this.streetName = streetName;
	}

	public String getBuildingNumber() {
		return buildingNumber;
	}

	public void setBuildingNumber(String buildingNumber) {
		this.buildingNumber = buildingNumber;
	}

	public String getPostCode() {
		return postCode;
	}

	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}

	public String getPoBox() {
		return poBox;
	}

	public void setPoBox(String poBox) {
		this.poBox = poBox;
	}

	public String getTownName() {
		return townName;
	}

	public void setTownName(String townName) {
		this.townName = townName;
	}

	public String getCountrySubdivision() {
		return countrySubdivision;
	}

	public void setCountrySubdivision(String countrySubdivision) {
		this.countrySubdivision = countrySubdivision;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getRelationCode() {
		return relationCode;
	}

	public void setRelationCode(String relationCode) {
		this.relationCode = relationCode;
	}

	public String getAccountTypeCode() {
		return accountTypeCode;
	}

	public void setAccountTypeCode(String accountTypeCode) {
		this.accountTypeCode = accountTypeCode;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getRoutingCode() {
		return routingCode;
	}

	public void setRoutingCode(String routingCode) {
		this.routingCode = routingCode;
	}

	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}

	@Override
	public String toString() {
		return "LuluCreateTransactionReqDTO [accessToken=" + accessToken + ", type=" + type + ", sourceOfIncome=" + sourceOfIncome + ", purposeOfTxn=" + purposeOfTxn + ", instrument=" + instrument + ", message=" + message + ", customerNumber=" + customerNumber + ", mobilePhoneCode=" + mobilePhoneCode + ", mobileNumber=" + mobileNumber
				+ ", firstName=" + firstName + ", lastName=" + lastName + ", dateOfBirth=" + dateOfBirth + ", gender=" + gender + ", addressType=" + addressType + ", addressLine=" + addressLine + ", streetName=" + streetName + ", buildingNumber=" + buildingNumber + ", postCode=" + postCode + ", poBox=" + poBox + ", townName=" + townName
				+ ", countrySubdivision=" + countrySubdivision + ", countryCode=" + countryCode + ", nationality=" + nationality + ", relationCode=" + relationCode + ", accountTypeCode=" + accountTypeCode + ", accountNumber=" + accountNumber + ", routingCode=" + routingCode + ", quoteId=" + quoteId + "]";
	}

}

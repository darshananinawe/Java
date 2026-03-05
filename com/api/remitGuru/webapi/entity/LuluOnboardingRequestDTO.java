package com.api.remitGuru.webapi.entity;

public class LuluOnboardingRequestDTO extends RemitAPIRequestDTO {

	private String accessToken;

	private String salutation;
	private String firstName;
	private String middleName;
	private String lastName;
	private String nationality;
	private String dateOfBirth;
	private String countryOfBirth;
	private String visaTypeCode;
	private String gender;
	private String mobilePhoneCode;
	private String mobileNumber;
	private String email;
	private String professionCode;
	private String countryCode;
	private String countryOfResidence;
	// LuluSenderId
	private String idCode;
	private String id;
	private String issuedCountryCode;

	private String issuedBy;
	private String issuedOn;
	private String validThrough;
	// idFront
	private String idFrontBase64Data;
	private String idFrontContentType;
	private String idFrontDocumentType;
	// idBack;
	private String idBackBase64Data;
	private String idBackContentType;
	private String idBackDocumentType;

	// private List<LuluSenderAddress> senderAddress = new ArrayList<>();
	// "address_type": "PERMANENT"
	private String addressType;
	private String buildingNumber; // line 3
	private String streetName; // line 2
	private String addressLine; // line 1
	private String addressCountryCode; // address country
	private String countrySubdivision; // state
	private String townName; // city
	private String postCode;

	// "address_type": "PRESENT"
	private String addressType2;
	private String buildingNumber2; // line 3
	private String streetName2; // line 2
	private String addressLine2; // line 1
	private String addressCountryCode2; // address country
	private String countrySubdivision2; // state
	private String townName2; // city
	private String postCode2;

	// customerClassification;
	private String annualIncomeRangeId;
	private String employerName;
	private String incomeType;
	private String txVolMonth;
	private String txnCountMonth;
	
	private String occupationId;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	
	public String getOccupationId() {
		return occupationId;
	}

	public void setOccupationId(String occupationId) {
		this.occupationId = occupationId;
	}

	public String getSalutation() {
		return salutation;
	}

	public void setSalutation(String salutation) {
		this.salutation = salutation;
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

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getCountryOfBirth() {
		return countryOfBirth;
	}

	public void setCountryOfBirth(String countryOfBirth) {
		this.countryOfBirth = countryOfBirth;
	}

	public String getVisaTypeCode() {
		return visaTypeCode;
	}

	public void setVisaTypeCode(String visaTypeCode) {
		this.visaTypeCode = visaTypeCode;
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

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getProfessionCode() {
		return professionCode;
	}

	public void setProfessionCode(String professionCode) {
		this.professionCode = professionCode;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getCountryOfResidence() {
		return countryOfResidence;
	}

	public void setCountryOfResidence(String countryOfResidence) {
		this.countryOfResidence = countryOfResidence;
	}

	public String getIdCode() {
		return idCode;
	}

	public void setIdCode(String idCode) {
		this.idCode = idCode;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getIssuedCountryCode() {
		return issuedCountryCode;
	}

	public void setIssuedCountryCode(String issuedCountryCode) {
		this.issuedCountryCode = issuedCountryCode;
	}

	public String getIssuedBy() {
		return issuedBy;
	}

	public void setIssuedBy(String issuedBy) {
		this.issuedBy = issuedBy;
	}

	public String getIssuedOn() {
		return issuedOn;
	}

	public void setIssuedOn(String issuedOn) {
		this.issuedOn = issuedOn;
	}

	public String getValidThrough() {
		return validThrough;
	}

	public void setValidThrough(String validThrough) {
		this.validThrough = validThrough;
	}

	public String getIdFrontBase64Data() {
		return idFrontBase64Data;
	}

	public void setIdFrontBase64Data(String idFrontBase64Data) {
		this.idFrontBase64Data = idFrontBase64Data;
	}

	public String getIdFrontContentType() {
		return idFrontContentType;
	}

	public void setIdFrontContentType(String idFrontContentType) {
		this.idFrontContentType = idFrontContentType;
	}

	public String getIdFrontDocumentType() {
		return idFrontDocumentType;
	}

	public void setIdFrontDocumentType(String idFrontDocumentType) {
		this.idFrontDocumentType = idFrontDocumentType;
	}

	public String getIdBackBase64Data() {
		return idBackBase64Data;
	}

	public void setIdBackBase64Data(String idBackBase64Data) {
		this.idBackBase64Data = idBackBase64Data;
	}

	public String getIdBackContentType() {
		return idBackContentType;
	}

	public void setIdBackContentType(String idBackContentType) {
		this.idBackContentType = idBackContentType;
	}

	public String getIdBackDocumentType() {
		return idBackDocumentType;
	}

	public void setIdBackDocumentType(String idBackDocumentType) {
		this.idBackDocumentType = idBackDocumentType;
	}

	public String getAnnualIncomeRangeId() {
		return annualIncomeRangeId;
	}

	public void setAnnualIncomeRangeId(String annualIncomeRangeId) {
		this.annualIncomeRangeId = annualIncomeRangeId;
	}

	public String getEmployerName() {
		return employerName;
	}

	public void setEmployerName(String employerName) {
		this.employerName = employerName;
	}

	public String getIncomeType() {
		return incomeType;
	}

	public void setIncomeType(String incomeType) {
		this.incomeType = incomeType;
	}

	public String getTxVolMonth() {
		return txVolMonth;
	}

	public void setTxVolMonth(String txVolMonth) {
		this.txVolMonth = txVolMonth;
	}

	public String getTxnCountMonth() {
		return txnCountMonth;
	}

	public void setTxnCountMonth(String txnCountMonth) {
		this.txnCountMonth = txnCountMonth;
	}

	public String getAddressType() {
		return addressType;
	}

	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}

	public String getBuildingNumber() {
		return buildingNumber;
	}

	public void setBuildingNumber(String buildingNumber) {
		this.buildingNumber = buildingNumber;
	}

	public String getStreetName() {
		return streetName;
	}

	public void setStreetName(String streetName) {
		this.streetName = streetName;
	}

	public String getAddressLine() {
		return addressLine;
	}

	public void setAddressLine(String addressLine) {
		this.addressLine = addressLine;
	}

	public String getAddressCountryCode() {
		return addressCountryCode;
	}

	public void setAddressCountryCode(String addressCountryCode) {
		this.addressCountryCode = addressCountryCode;
	}

	public String getCountrySubdivision() {
		return countrySubdivision;
	}

	public void setCountrySubdivision(String countrySubdivision) {
		this.countrySubdivision = countrySubdivision;
	}

	public String getTownName() {
		return townName;
	}

	public void setTownName(String townName) {
		this.townName = townName;
	}

	public String getPostCode() {
		return postCode;
	}

	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}

	public String getAddressType2() {
		return addressType2;
	}

	public void setAddressType2(String addressType2) {
		this.addressType2 = addressType2;
	}

	public String getBuildingNumber2() {
		return buildingNumber2;
	}

	public void setBuildingNumber2(String buildingNumber2) {
		this.buildingNumber2 = buildingNumber2;
	}

	public String getStreetName2() {
		return streetName2;
	}

	public void setStreetName2(String streetName2) {
		this.streetName2 = streetName2;
	}

	public String getAddressLine2() {
		return addressLine2;
	}

	public void setAddressLine2(String addressLine2) {
		this.addressLine2 = addressLine2;
	}

	public String getAddressCountryCode2() {
		return addressCountryCode2;
	}

	public void setAddressCountryCode2(String addressCountryCode2) {
		this.addressCountryCode2 = addressCountryCode2;
	}

	public String getCountrySubdivision2() {
		return countrySubdivision2;
	}

	public void setCountrySubdivision2(String countrySubdivision2) {
		this.countrySubdivision2 = countrySubdivision2;
	}

	public String getTownName2() {
		return townName2;
	}

	public void setTownName2(String townName2) {
		this.townName2 = townName2;
	}

	public String getPostCode2() {
		return postCode2;
	}

	public void setPostCode2(String postCode2) {
		this.postCode2 = postCode2;
	}

	@Override
	public String toString() {
		return "LuluOnboardingRequestDTO [accessToken=" + accessToken + ", salutation=" + salutation + ", firstName=" + firstName + ", middleName=" + middleName + ", lastName=" + lastName + ", nationality=" + nationality + ", dateOfBirth=" + dateOfBirth + ", countryOfBirth=" + countryOfBirth + ", visaTypeCode=" + visaTypeCode + ", gender=" + gender
				+ ", mobilePhoneCode=" + mobilePhoneCode + ", mobileNumber=" + mobileNumber + ", email=" + email + ", professionCode=" + professionCode + ", countryCode=" + countryCode + ", countryOfResidence=" + countryOfResidence + ", idCode=" + idCode + ", id=" + id + ", issuedCountryCode=" + issuedCountryCode + ", issuedBy=" + issuedBy
				+ ", issuedOn=" + issuedOn + ", validThrough=" + validThrough + ", idFrontBase64Data=" + idFrontBase64Data + ", idFrontContentType=" + idFrontContentType + ", idFrontDocumentType=" + idFrontDocumentType + ", idBackBase64Data=" + idBackBase64Data + ", idBackContentType=" + idBackContentType + ", idBackDocumentType="
				+ idBackDocumentType + ", addressType=" + addressType + ", buildingNumber=" + buildingNumber + ", streetName=" + streetName + ", addressLine=" + addressLine + ", addressCountryCode=" + addressCountryCode + ", countrySubdivision=" + countrySubdivision + ", townName=" + townName + ", postCode=" + postCode + ", addressType2="
				+ addressType2 + ", buildingNumber2=" + buildingNumber2 + ", streetName2=" + streetName2 + ", addressLine2=" + addressLine2 + ", addressCountryCode2=" + addressCountryCode2 + ", countrySubdivision2=" + countrySubdivision2 + ", townName2=" + townName2 + ", postCode2=" + postCode2 + ", annualIncomeRangeId=" + annualIncomeRangeId
				+ ", employerName=" + employerName + ", incomeType=" + incomeType + ", txVolMonth=" + txVolMonth + ", txnCountMonth=" + txnCountMonth + "]";
	}

}

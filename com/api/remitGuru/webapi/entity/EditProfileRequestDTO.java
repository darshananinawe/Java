package com.api.remitGuru.webapi.entity;
import java.util.List;
import java.util.Map;

public class EditProfileRequestDTO extends RemitAPIRequestDTO {

	private String dob;
	private String gender;
	private String address1;
	private String address2;
	private String address3;
	private String address4;
	private String address5;
	private String state;
	private String city;
	private String zipCode;
	private String sendCountry;
	private String tnc;
	private String periodicUpdate;
	private String marketingCommunication;
	private String pageName;
	private String industry;
	private String income;
	private String occupation;
	private String profession;
	private String citizenship;
	private String nationality;
	private String pep;
	private String sin;
	private String commAddress1;
	private String commAddress2;
	private String commAddress3;
	private String commCity;
	private String commStateProvince;
	private String commPostalCode;
	private String commCountry;
	private String commAddressType;
	private String salutation;
	private String homePhoneNo;
	private String motherMaidenName;
	private String companyName;
	private String title;
	private String primaryBusinessFunction;
	private String additionalInfo1;
	private String additionalInfo2;
	private String additionalInfo3;
	private String additionalInfo4;
	private String additionalInfo5;
	private String uniqueIdentifierType;
	private String uniqueIdentifierValue;
	private String addressYear;
	private String verifiedToken;
	private String twofa = "N";
	private String isSameCommAddressFlag;
	private String extraInfoRequire;
	private String placeOfBirth;
	private String addressType;
	private String flatNo;
	private String mobilePhoneCode;
	private String mobileNo;
	private String emailId;
	
	private String passportNo;
	private String passportExpiryDt;
	private String passportIssuePlace;
	private String drivingLicenseNo;
	private String sourceOfFund;
	
	private String firstName;
	private String middleName;
	private String lastName;
	private String designation;	
	
	private String isMobileVerified;
	private String isEmailVerified;
	private String nin;
	private String ssn;
	private String altEmailId;
	private String isMigratedUser;
	private String isIWorksUser;
	private String custType;
	private String isVip;
	private String loyaltyNo;
	private String glNo;
	private String isMinor;
	private String parentName;
	private String parentIdType;
	private String parentIdNumber;
	private String language;
	private String firstNameOthLang;
	private String middleNameOthLang;
	private String lastNameOthLang;
	private String residentialStatus;
	private String natureOfTxn;
	private String expectedTxnInMonth;
	private String expectedPerTxnAmount;
	private String isReceiveMoneyFlag;
	private String employer;
	private String employerPhoneNo;
	private String employerPhoneCode;
	private String documentType;
	private String occupationName;
	private String areaCode;
	private String phoneNo;
	private String sendCountryCode;
	private String refCode;
	
	private String luluCustomerNumber;
	private String partner;
	private String agentId;
	private String education;
	private String typeOfCompany;
	private String applyNameMatch;
	
	private String corpId;
	private String corpType;
	private String verbiageRemark;
	
	private String solId;
	private List<Map<String, Object>> assignedBranch;

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public String getCorpType() {
		return corpType;
	}

	public void setCorpType(String corpType) {
		this.corpType = corpType;
	}

	public String getRefCode() {
		return refCode;
	}

	public void setRefCode(String refCode) {
		this.refCode = refCode;
	}

	public String getAreaCode() {
		return areaCode;
	}

	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}

	public String getPhoneNo() {
		return phoneNo;
	}

	public void setPhoneNo(String phoneNo) {
		this.phoneNo = phoneNo;
	}

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	public String getOccupationName() {
		return occupationName;
	}

	public void setOccupationName(String occupationName) {
		this.occupationName = occupationName;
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

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getSourceOfFund() {
		return sourceOfFund;
	}

	public void setSourceOfFund(String sourceOfFund) {
		this.sourceOfFund = sourceOfFund;
	}

	public String getPassportIssuePlace() {
		return passportIssuePlace;
	}

	public void setPassportIssuePlace(String passportIssuePlace) {
		this.passportIssuePlace = passportIssuePlace;
	}

	public String getPassportNo() {
		return passportNo;
	}

	public void setPassportNo(String passportNo) {
		this.passportNo = passportNo;
	}

	public String getPassportExpiryDt() {
		return passportExpiryDt;
	}

	public void setPassportExpiryDt(String passportExpiryDt) {
		this.passportExpiryDt = passportExpiryDt;
	}

	public String getDrivingLicenseNo() {
		return drivingLicenseNo;
	}

	public void setDrivingLicenseNo(String drivingLicenseNo) {
		this.drivingLicenseNo = drivingLicenseNo;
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

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getPlaceOfBirth() {
		return placeOfBirth;
	}

	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
	}

	public String getExtraInfoRequire() {
		return extraInfoRequire;
	}

	public void setExtraInfoRequire(String extraInfoRequire) {
		this.extraInfoRequire = extraInfoRequire;
	}

	public String getIsSameCommAddressFlag() {
		return isSameCommAddressFlag;
	}

	public void setIsSameCommAddressFlag(String isSameCommAddressFlag) {
		this.isSameCommAddressFlag = isSameCommAddressFlag;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	public String getTwofa() {
		return twofa;
	}

	public void setTwofa(String twofa) {
		this.twofa = twofa;
	}

	public String getAddressYear() {
		return addressYear;
	}

	public void setAddressYear(String addressYear) {
		this.addressYear = addressYear;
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

	public String getAdditionalInfo1() {
		return additionalInfo1;
	}

	public void setAdditionalInfo1(String additionalInfo1) {
		this.additionalInfo1 = additionalInfo1;
	}

	public String getAdditionalInfo2() {
		return additionalInfo2;
	}

	public void setAdditionalInfo2(String additionalInfo2) {
		this.additionalInfo2 = additionalInfo2;
	}

	public String getAdditionalInfo3() {
		return additionalInfo3;
	}

	public void setAdditionalInfo3(String additionalInfo3) {
		this.additionalInfo3 = additionalInfo3;
	}

	public String getAdditionalInfo4() {
		return additionalInfo4;
	}

	public void setAdditionalInfo4(String additionalInfo4) {
		this.additionalInfo4 = additionalInfo4;
	}

	public String getAdditionalInfo5() {
		return additionalInfo5;
	}

	public void setAdditionalInfo5(String additionalInfo5) {
		this.additionalInfo5 = additionalInfo5;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getPrimaryBusinessFunction() {
		return primaryBusinessFunction;
	}

	public void setPrimaryBusinessFunction(String primaryBusinessFunction) {
		this.primaryBusinessFunction = primaryBusinessFunction;
	}

	public String getCitizenship() {
		return citizenship;
	}

	public void setCitizenship(String citizenship) {
		this.citizenship = citizenship;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getIncome() {
		return income;
	}

	public void setIncome(String income) {
		this.income = income;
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

	public String getProfession() {
		return profession;
	}

	public void setProfession(String profession) {
		this.profession = profession;
	}

	public String getPep() {
		return pep;
	}

	public void setPep(String pep) {
		this.pep = pep;
	}

	public String getSin() {
		return sin;
	}

	public void setSin(String sin) {
		this.sin = sin;
	}

	public String getPageName() {
		return pageName;
	}

	public void setPageName(String pageName) {
		this.pageName = pageName;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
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

	public String getZipCode() {
		return zipCode;
	}

	public void setZipCode(String zipCode) {
		this.zipCode = zipCode;
	}

	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}

	public String getTnc() {
		return tnc;
	}

	public void setTnc(String tnc) {
		this.tnc = tnc;
	}

	public String getPeriodicUpdate() {
		return periodicUpdate;
	}

	public void setPeriodicUpdate(String periodicUpdate) {
		this.periodicUpdate = periodicUpdate;
	}

	public String getMarketingCommunication() {
		return marketingCommunication;
	}

	public void setMarketingCommunication(String marketingCommunication) {
		this.marketingCommunication = marketingCommunication;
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

	public String getAddress5() {
		return address5;
	}

	public void setAddress5(String address5) {
		this.address5 = address5;
	}

	public String getCommAddress1() {
		return commAddress1;
	}

	public void setCommAddress1(String commAddress1) {
		this.commAddress1 = commAddress1;
	}

	public String getCommAddress2() {
		return commAddress2;
	}

	public void setCommAddress2(String commAddress2) {
		this.commAddress2 = commAddress2;
	}

	public String getCommCity() {
		return commCity;
	}

	public void setCommCity(String commCity) {
		this.commCity = commCity;
	}

	public String getCommStateProvince() {
		return commStateProvince;
	}

	public void setCommStateProvince(String commStateProvince) {
		this.commStateProvince = commStateProvince;
	}

	public String getCommPostalCode() {
		return commPostalCode;
	}

	public void setCommPostalCode(String commPostalCode) {
		this.commPostalCode = commPostalCode;
	}

	public String getSalutation() {
		return salutation;
	}

	public void setSalutation(String salutation) {
		this.salutation = salutation;
	}

	public String getHomePhoneNo() {
		return homePhoneNo;
	}

	public void setHomePhoneNo(String homePhoneNo) {
		this.homePhoneNo = homePhoneNo;
	}

	public String getMotherMaidenName() {
		return motherMaidenName;
	}

	public void setMotherMaidenName(String motherMaidenName) {
		this.motherMaidenName = motherMaidenName;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getCommCountry() {
		return commCountry;
	}

	public void setCommCountry(String commCountry) {
		this.commCountry = commCountry;
	}
	
	public String getAddressType() {
		return addressType;
	}

	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}

	public String getFlatNo() {
		return flatNo;
	}

	public void setFlatNo(String flatNo) {
		this.flatNo = flatNo;
	}

	public String getIsMobileVerified() {
		return isMobileVerified;
	}

	public void setIsMobileVerified(String isMobileVerified) {
		this.isMobileVerified = isMobileVerified;
	}

	public String getIsEmailVerified() {
		return isEmailVerified;
	}

	public void setIsEmailVerified(String isEmailVerified) {
		this.isEmailVerified = isEmailVerified;
	}

	public String getNin() {
		return nin;
	}

	public void setNin(String nin) {
		this.nin = nin;
	}

	public String getSsn() {
		return ssn;
	}

	public void setSsn(String ssn) {
		this.ssn = ssn;
	}

	public String getAltEmailId() {
		return altEmailId;
	}

	public void setAltEmailId(String altEmailId) {
		this.altEmailId = altEmailId;
	}

	public String getIsMigratedUser() {
		return isMigratedUser;
	}

	public void setIsMigratedUser(String isMigratedUser) {
		this.isMigratedUser = isMigratedUser;
	}
	
	public String getIsIWorksUser() {
		return isIWorksUser;
	}

	public void setIsIWorksUser(String isIWorksUser) {
		this.isIWorksUser = isIWorksUser;
	}
	
	public String getCustType() {
		return custType;
	}

	public void setCustType(String custType) {
		this.custType = custType;
	}

	public String getIsVip() {
		return isVip;
	}

	public void setIsVip(String isVip) {
		this.isVip = isVip;
	}

	public String getLoyaltyNo() {
		return loyaltyNo;
	}

	public void setLoyaltyNo(String loyaltyNo) {
		this.loyaltyNo = loyaltyNo;
	}

	public String getGlNo() {
		return glNo;
	}

	public void setGlNo(String glNo) {
		this.glNo = glNo;
	}

	public String getIsMinor() {
		return isMinor;
	}

	public void setIsMinor(String isMinor) {
		this.isMinor = isMinor;
	}

	public String getParentName() {
		return parentName;
	}

	public void setParentName(String parentName) {
		this.parentName = parentName;
	}

	public String getParentIdType() {
		return parentIdType;
	}

	public void setParentIdType(String parentIdType) {
		this.parentIdType = parentIdType;
	}

	public String getParentIdNumber() {
		return parentIdNumber;
	}

	public void setParentIdNumber(String parentIdNumber) {
		this.parentIdNumber = parentIdNumber;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getFirstNameOthLang() {
		return firstNameOthLang;
	}

	public void setFirstNameOthLang(String firstNameOthLang) {
		this.firstNameOthLang = firstNameOthLang;
	}

	public String getMiddleNameOthLang() {
		return middleNameOthLang;
	}

	public void setMiddleNameOthLang(String middleNameOthLang) {
		this.middleNameOthLang = middleNameOthLang;
	}

	public String getLastNameOthLang() {
		return lastNameOthLang;
	}

	public void setLastNameOthLang(String lastNameOthLang) {
		this.lastNameOthLang = lastNameOthLang;
	}
	
	public String getResidentialStatus() {
		return residentialStatus;
	}

	public void setResidentialStatus(String residentialStatus) {
		this.residentialStatus = residentialStatus;
	}

	public String getNatureOfTxn() {
		return natureOfTxn;
	}

	public void setNatureOfTxn(String natureOfTxn) {
		this.natureOfTxn = natureOfTxn;
	}

	public String getExpectedTxnInMonth() {
		return expectedTxnInMonth;
	}

	public void setExpectedTxnInMonth(String expectedTxnInMonth) {
		this.expectedTxnInMonth = expectedTxnInMonth;
	}

	public String getExpectedPerTxnAmount() {
		return expectedPerTxnAmount;
	}

	public void setExpectedPerTxnAmount(String expectedPerTxnAmount) {
		this.expectedPerTxnAmount = expectedPerTxnAmount;
	}

	public String getIsReceiveMoneyFlag() {
		return isReceiveMoneyFlag;
	}

	public void setIsReceiveMoneyFlag(String isReceiveMoneyFlag) {
		this.isReceiveMoneyFlag = isReceiveMoneyFlag;
	}

	public String getEmployer() {
		return employer;
	}

	public void setEmployer(String employer) {
		this.employer = employer;
	}

	public String getEmployerPhoneNo() {
		return employerPhoneNo;
	}

	public void setEmployerPhoneNo(String employerPhoneNo) {
		this.employerPhoneNo = employerPhoneNo;
	}

	public String getEmployerPhoneCode() {
		return employerPhoneCode;
	}

	public void setEmployerPhoneCode(String employerPhoneCode) {
		this.employerPhoneCode = employerPhoneCode;
	}

	public String getDocumentType() {
		return documentType;
	}

	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}
	
	public String getCommAddress3() {
		return commAddress3;
	}

	public void setCommAddress3(String commAddress3) {
		this.commAddress3 = commAddress3;
	}

	public String getCommAddressType() {
		return commAddressType;
	}

	public void setCommAddressType(String commAddressType) {
		this.commAddressType = commAddressType;
	}

	public String getLuluCustomerNumber() {
		return luluCustomerNumber;
	}

	public void setLuluCustomerNumber(String luluCustomerNumber) {
		this.luluCustomerNumber = luluCustomerNumber;
	}

	public String getPartner() {
		return partner;
	}

	public void setPartner(String partner) {
		this.partner = partner;
	}
	
	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getEducation() {
		return education;
	}

	public void setEducation(String education) {
		this.education = education;
	}

	public String getTypeOfCompany() {
		return typeOfCompany;
	}

	public void setTypeOfCompany(String typeOfCompany) {
		this.typeOfCompany = typeOfCompany;
	}

	public String getApplyNameMatch() {
		return applyNameMatch;
	}

	public void setApplyNameMatch(String applyNameMatch) {
		this.applyNameMatch = applyNameMatch;
	}

	public String getVerbiageRemark() {
		return verbiageRemark;
	}

	public void setVerbiageRemark(String verbiageRemark) {
		this.verbiageRemark = verbiageRemark;
	}
	
	public List<Map<String, Object>> getAssignedBranch() {
	    return assignedBranch;
	}
	
	public String getsolId() {
		return solId;
	}
	
	public void setsolId(String solId) {
	    this.solId = solId;
	}

	public void setAssignedBranch(List<Map<String, Object>> assignedBranch) {
	    this.assignedBranch = assignedBranch;
	}

	@Override
	public String toString() {
		return "EditProfileRequestDTO [dob=" + dob + ", gender=" + gender + ", address1=" + address1 + ", address2="
				+ address2 + ", address3=" + address3 + ", address4=" + address4 + ", address5=" + address5 + ", state="
				+ state + ", city=" + city + ", zipCode=" + zipCode + ", sendCountry=" + sendCountry + ", tnc=" + tnc
				+ ", periodicUpdate=" + periodicUpdate + ", marketingCommunication=" + marketingCommunication
				+ ", pageName=" + pageName + ", industry=" + industry + ", income=" + income + ", occupation="
				+ occupation + ", profession=" + profession + ", citizenship=" + citizenship + ", nationality="
				+ nationality + ", pep=" + pep + ", sin=" + sin + ", commAddress1=" + commAddress1 + ", commAddress2="
				+ commAddress2 + ", commAddress3=" + commAddress3 + ", commCity=" + commCity + ", commStateProvince="
				+ commStateProvince + ", commPostalCode=" + commPostalCode + ", commCountry=" + commCountry
				+ ", commAddressType=" + commAddressType + ", salutation=" + salutation + ", homePhoneNo=" + homePhoneNo
				+ ", motherMaidenName=" + motherMaidenName + ", companyName=" + companyName + ", title=" + title
				+ ", primaryBusinessFunction=" + primaryBusinessFunction + ", additionalInfo1=" + additionalInfo1
				+ ", additionalInfo2=" + additionalInfo2 + ", additionalInfo3=" + additionalInfo3 + ", additionalInfo4="
				+ additionalInfo4 + ", additionalInfo5=" + additionalInfo5 + ", uniqueIdentifierType="
				+ uniqueIdentifierType + ", uniqueIdentifierValue=" + uniqueIdentifierValue + ", addressYear="
				+ addressYear + ", verifiedToken=" + verifiedToken + ", twofa=" + twofa + ", isSameCommAddressFlag="
				+ isSameCommAddressFlag + ", extraInfoRequire=" + extraInfoRequire + ", placeOfBirth=" + placeOfBirth
				+ ", addressType=" + addressType + ", flatNo=" + flatNo + ", mobilePhoneCode=" + mobilePhoneCode
				+ ", mobileNo=" + mobileNo + ", emailId=" + emailId + ", passportNo=" + passportNo
				+ ", passportExpiryDt=" + passportExpiryDt + ", passportIssuePlace=" + passportIssuePlace
				+ ", drivingLicenseNo=" + drivingLicenseNo + ", sourceOfFund=" + sourceOfFund + ", firstName="
				+ firstName + ", middleName=" + middleName + ", lastName=" + lastName + ", designation=" + designation
				+ ", isMobileVerified=" + isMobileVerified + ", isEmailVerified=" + isEmailVerified + ", nin=" + nin
				+ ", ssn=" + ssn + ", altEmailId=" + altEmailId + ", isMigratedUser=" + isMigratedUser
				+ ", isIWorksUser=" + isIWorksUser + ", custType=" + custType + ", isVip=" + isVip + ", loyaltyNo="
				+ loyaltyNo + ", glNo=" + glNo + ", isMinor=" + isMinor + ", parentName=" + parentName
				+ ", parentIdType=" + parentIdType + ", parentIdNumber=" + parentIdNumber + ", language=" + language
				+ ", firstNameOthLang=" + firstNameOthLang + ", middleNameOthLang=" + middleNameOthLang
				+ ", lastNameOthLang=" + lastNameOthLang + ", residentialStatus=" + residentialStatus + ", natureOfTxn="
				+ natureOfTxn + ", expectedTxnInMonth=" + expectedTxnInMonth + ", expectedPerTxnAmount="
				+ expectedPerTxnAmount + ", isReceiveMoneyFlag=" + isReceiveMoneyFlag + ", employer=" + employer
				+ ", employerPhoneNo=" + employerPhoneNo + ", employerPhoneCode=" + employerPhoneCode
				+ ", documentType=" + documentType + ", occupationName=" + occupationName + ", areaCode=" + areaCode
				+ ", phoneNo=" + phoneNo + ", sendCountryCode=" + sendCountryCode + ", refCode=" + refCode
				+ ", luluCustomerNumber=" + luluCustomerNumber + ", partner=" + partner + ", agentId=" + agentId
				+ ", education=" + education + ", typeOfCompany=" + typeOfCompany + ", applyNameMatch=" + applyNameMatch
				+ ", corpId=" + corpId + ", corpType=" + corpType + ", verbiageRemark=" + verbiageRemark
				+ ", getCorpId()=" + getCorpId() + ", getCorpType()=" + getCorpType() + ", getRefCode()=" + getRefCode()
				+ ", getAreaCode()=" + getAreaCode() + ", getPhoneNo()=" + getPhoneNo() + ", getSendCountryCode()="
				+ getSendCountryCode() + ", getOccupationName()=" + getOccupationName() + ", getFirstName()="
				+ getFirstName() + ", getMiddleName()=" + getMiddleName() + ", getLastName()=" + getLastName()
				+ ", getDesignation()=" + getDesignation() + ", getSourceOfFund()=" + getSourceOfFund()
				+ ", getPassportIssuePlace()=" + getPassportIssuePlace() + ", getPassportNo()=" + getPassportNo()
				+ ", getPassportExpiryDt()=" + getPassportExpiryDt() + ", getDrivingLicenseNo()="
				+ getDrivingLicenseNo() + ", getMobilePhoneCode()=" + getMobilePhoneCode() + ", getMobileNo()="
				+ getMobileNo() + ", getEmailId()=" + getEmailId() + ", getPlaceOfBirth()=" + getPlaceOfBirth()
				+ ", getExtraInfoRequire()=" + getExtraInfoRequire() + ", getIsSameCommAddressFlag()="
				+ getIsSameCommAddressFlag() + ", getVerifiedToken()=" + getVerifiedToken() + ", getTwofa()="
				+ getTwofa() + ", getAddressYear()=" + getAddressYear() + ", getUniqueIdentifierType()="
				+ getUniqueIdentifierType() + ", getUniqueIdentifierValue()=" + getUniqueIdentifierValue()
				+ ", getAdditionalInfo1()=" + getAdditionalInfo1() + ", getAdditionalInfo2()=" + getAdditionalInfo2()
				+ ", getAdditionalInfo3()=" + getAdditionalInfo3() + ", getAdditionalInfo4()=" + getAdditionalInfo4()
				+ ", getAdditionalInfo5()=" + getAdditionalInfo5() + ", getTitle()=" + getTitle()
				+ ", getPrimaryBusinessFunction()=" + getPrimaryBusinessFunction() + ", getCitizenship()="
				+ getCitizenship() + ", getNationality()=" + getNationality() + ", getIncome()=" + getIncome()
				+ ", getIndustry()=" + getIndustry() + ", getOccupation()=" + getOccupation() + ", getProfession()="
				+ getProfession() + ", getPep()=" + getPep() + ", getSin()=" + getSin() + ", getPageName()="
				+ getPageName() + ", getDob()=" + getDob() + ", getGender()=" + getGender() + ", getAddress1()="
				+ getAddress1() + ", getAddress2()=" + getAddress2() + ", getState()=" + getState() + ", getCity()="
				+ getCity() + ", getZipCode()=" + getZipCode() + ", getSendCountry()=" + getSendCountry()
				+ ", getTnc()=" + getTnc() + ", getPeriodicUpdate()=" + getPeriodicUpdate()
				+ ", getMarketingCommunication()=" + getMarketingCommunication() + ", getAddress3()=" + getAddress3()
				+ ", getAddress4()=" + getAddress4() + ", getAddress5()=" + getAddress5() + ", getCommAddress1()="
				+ getCommAddress1() + ", getCommAddress2()=" + getCommAddress2() + ", getCommCity()=" + getCommCity()
				+ ", getCommStateProvince()=" + getCommStateProvince() + ", getCommPostalCode()=" + getCommPostalCode()
				+ ", getSalutation()=" + getSalutation() + ", getHomePhoneNo()=" + getHomePhoneNo()
				+ ", getMotherMaidenName()=" + getMotherMaidenName() + ", getCompanyName()=" + getCompanyName()
				+ ", getCommCountry()=" + getCommCountry() + ", getAddressType()=" + getAddressType() + ", getFlatNo()="
				+ getFlatNo() + ", getIsMobileVerified()=" + getIsMobileVerified() + ", getIsEmailVerified()="
				+ getIsEmailVerified() + ", getNin()=" + getNin() + ", getSsn()=" + getSsn() + ", getAltEmailId()="
				+ getAltEmailId() + ", getIsMigratedUser()=" + getIsMigratedUser() + ", getIsIWorksUser()="
				+ getIsIWorksUser() + ", getCustType()=" + getCustType() + ", getIsVip()=" + getIsVip()
				+ ", getLoyaltyNo()=" + getLoyaltyNo() + ", getGlNo()=" + getGlNo() + ", getIsMinor()=" + getIsMinor()
				+ ", getParentName()=" + getParentName() + ", getParentIdType()=" + getParentIdType()
				+ ", getParentIdNumber()=" + getParentIdNumber() + ", getLanguage()=" + getLanguage()
				+ ", getFirstNameOthLang()=" + getFirstNameOthLang() + ", getMiddleNameOthLang()="
				+ getMiddleNameOthLang() + ", getLastNameOthLang()=" + getLastNameOthLang()
				+ ", getResidentialStatus()=" + getResidentialStatus() + ", getNatureOfTxn()=" + getNatureOfTxn()
				+ ", getExpectedTxnInMonth()=" + getExpectedTxnInMonth() + ", getExpectedPerTxnAmount()="
				+ getExpectedPerTxnAmount() + ", getIsReceiveMoneyFlag()=" + getIsReceiveMoneyFlag()
				+ ", getEmployer()=" + getEmployer() + ", getEmployerPhoneNo()=" + getEmployerPhoneNo()
				+ ", getEmployerPhoneCode()=" + getEmployerPhoneCode() + ", getDocumentType()=" + getDocumentType()
				+ ", getCommAddress3()=" + getCommAddress3() + ", getCommAddressType()=" + getCommAddressType()
				+ ", getLuluCustomerNumber()=" + getLuluCustomerNumber() + ", getPartner()=" + getPartner()
				+ ", getAgentId()=" + getAgentId() + ", getEducation()=" + getEducation() + ", getTypeOfCompany()="
				+ getTypeOfCompany() + ", getApplyNameMatch()=" + getApplyNameMatch() + ", getVerbiageRemark()="
				+ getVerbiageRemark() + ", getAgencyId()=" + getAgencyId() + ", getBranchId()=" + getBranchId()
				+ ", getRequestId()=" + getRequestId() + ", getRequestType()=" + getRequestType() + ", getChannelId()="
				+ getChannelId() + ", getClientId()=" + getClientId() + ", getGroupId()=" + getGroupId()
				+ ", getSessionId()=" + getSessionId() + ", getIpAddress()=" + getIpAddress() + ", getUserId()="
				+ getUserId() + ", getRemitRequestId()=" + getRemitRequestId() + ", getWebName()=" + getWebName()
				+ ", getDataFormat()=" + getDataFormat() + ", toString()=" + super.toString() + ", getClass()="
				+ getClass() + ", hashCode()=" + hashCode()+ ", getsolId()=" + getsolId() + ", getAssignedBranch()=" + getAssignedBranch() + "]";
	}
	
}

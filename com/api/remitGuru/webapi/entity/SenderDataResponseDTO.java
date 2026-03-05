package com.api.remitGuru.webapi.entity;

public class SenderDataResponseDTO extends RemitAPIResponseDTO {

	private String firstName;
	private String middleName;
	private String lastName;
    
	//@Encrypted
	private String emailId;
	private String dob;
	private String gender;
	private String mobilePhoneCode;
	
	//@Encrypted
	private String mobileNo;

	private String altMobilePhoneCode;
	
	//@Encrypted
	private String altMobileNo;

	private String address1;
	private String address2;
	private String address3;
	private String address4;
	private String address5;
	private String state;
	private String city;
	private String zip;

	private String industry;
	private String income;
	private String occupation;
	private String profession;
	private String citizenship;
	private String nationality;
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
	private String primaryBuisinessFunction;
	private String pep;
	private String sin;
	private String maskedSin;
	private String pepDesc;
	private String incomeDesc;
	private String industryDesc;
	private String occupationDesc;
	private String professionDesc;
	private String titleDesc;
	private String primaryBuisinessFunctionDesc;
	private String citizenshipDesc;
	private String nationalityDesc;
	private String periodicUpdatesFlag;
	private String marketCommunication;
	private String additionalInfo1;
	private String additionalInfo2;
	private String additionalInfo3;
	private String additionalInfo4;
	private String additionalInfo5;
	private String addressYear;
	private String loginId;
	private String isSameCommAddressFlag;
	private String placeOfBirth;
	private String placeOfBirthDesc;
	private String extraInfoRequire;
	private String addressType;
	private String sendCountry;
	private String cif;
	private String flatNo;
	private String age;
	private String wiseProfileId;
	private String wiseRefreshToken;
	
	private String designation;
	private String business;
	private String uniqueIdentifierType;
	private String passportNo;
	private String passportExpiryDt;
	private String drivingLicenseNo;
	
	private String idSenderGlobal;
	private String uniqueIdentifierValue;
	private String sourceOfFund;
	private String sourceOfFundName;
	private String altEmailId;
	private String migratedUserId;
	private String userId;
	private String isMigretedCustomer;
	private String isIWorksCustomer;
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
	private String companyId;
	private String glAccountNo;
	private String buisnessName;
	private String cmEmailId;
	private String cmMobileNo;
	private String economicActivity;
	private String mangerFirstName;
	private String mangerMiddleName;
	private String mangerLastName;
	private String rmId;
	private String rmEmaildId;
	private String rmMobileNo;
	private String comments;
	private String isCommunication;
	private String parentCompanyId;
	private String sendCatgoryId;
	private String employer;
	private String employerPhone;
	private String registrationCode;
	
	private String ssn;
	private String luluCustomerNumber;
	
	private String cityName;
	private String stateName;
	private String sendCountryName;
	
	private String wiseExistingUser;
	
	private String displayFirstName;
	private String displayMiddleName;
	private String displayLastName;
	private String displayLoginID;
	private String displayEmailID;
	private String refCode;
	
	
	private String companyType;
	private String companyBankName;
	private String companyUserAddress;
	private String companyUserCountryofBirth;
	private String companyUserPEPStatus;
	private String companyUserIsActive;
 	private String companyUserEstablishmentDate;
 	
 	private String ownerFirstName  ;
 	private String ownerMiddleName  ;
 	private String ownerLastName  ;
 	private String ownerNationality  ;
 	private String ownerDOB  ;
 	private String ownerMobileNo;
 	private String ownerRmailId ;
 	private String ownerAddress  ;
 	private String ownerCountryofBirth  ;
 	private String ownerPEPStatus ;
 	private String ownerIsActive  ;
 	private String ownerSharePercent  ;
 	private String ownerUserType  ;
	private String OwnerUserAddress;
 	
	
	private String authSignatoryFirstName  ;
 	private String authSignatoryMiddleName  ;
 	private String authSignatoryLastName  ;
 	private String authSignatoryNationality  ;
 	private String authSignatoryDOB  ;
 	private String authSignatoryMobileNo;
 	private String authSignatoryRmailId ;
 	private String authSignatoryAddress  ;
 	private String authSignatoryCountryofBirth  ;
 	private String authSignatoryPEPStatus ;
 	private String authSignatoryIsActive  ;
  	private String authSignatoryUserType  ;
	private String authSignatoryUserAddress;
	
	private String respFirstName  ;
 	private String respMiddleName  ;
 	private String respLastName  ;
 	private String respNationality  ;
 	private String respDOB  ;
 	private String respMobileNo;
 	private String respRmailId ;
 	private String respAddress  ;
 	private String respCountryofBirth  ;
 	private String respPEPStatus ;
 	private String respIsActive  ;
  	private String respUserType  ;
	private String respUserAddress;
	private String branchMobile;
	private String singxCustomerId;
	private String singxSenderId;
	private String isSingxOTPVerified;
	
	private String recvAddFlag;
	private String accAddFlag;
	private String txnBlockFlag;
	private String txnRecordStatus;
	private String txnAuthStatus;
	private String regAuthStatus;
	private String regRecordStatus;
	private String commentFromComplaince;
	private String passportIssuePlace;
	private String senderCorporateProfileStatus;
	private String singxExistingCustomer;
	private String sourceType;
	private String singxTokenCreatedDate;
	private String singxToken;
	private String nationalId;
	private String medicareCardNo;
	private String isMedicareCardNoAvail;
	private String isCorporateDocExpired;
	private String isIdExpired;
	private String corpId;
	private String corpType;
	
	private String isProfileComplete;
	private String publicIpAddress;
	
	
	
	public String getPublicIpAddress() {
		return publicIpAddress;
	}
	public void setPublicIpAddress(String publicIpAddress) {
		this.publicIpAddress = publicIpAddress;
	}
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
	public String getIsCorporateDocExpired() {
		return isCorporateDocExpired;
	}
	public void setIsCorporateDocExpired(String isCorporateDocExpired) {
		this.isCorporateDocExpired = isCorporateDocExpired;
	}
	public String getSenderCorporateProfileStatus() {
		return senderCorporateProfileStatus;
	}
	public void setSenderCorporateProfileStatus(String senderCorporateProfileStatus) {
		this.senderCorporateProfileStatus = senderCorporateProfileStatus;
	}
	public String getCommentFromComplaince() {
		return commentFromComplaince;
	}
	public void setCommentFromComplaince(String commentFromComplaince) {
		this.commentFromComplaince = commentFromComplaince;
	}
	public String getRecvAddFlag() {
		return recvAddFlag;
	}
	public void setRecvAddFlag(String recvAddFlag) {
		this.recvAddFlag = recvAddFlag;
	}
	public String getAccAddFlag() {
		return accAddFlag;
	}
	public void setAccAddFlag(String accAddFlag) {
		this.accAddFlag = accAddFlag;
	}
	public String getTxnBlockFlag() {
		return txnBlockFlag;
	}
	public void setTxnBlockFlag(String txnBlockFlag) {
		this.txnBlockFlag = txnBlockFlag;
	}
	public String getTxnRecordStatus() {
		return txnRecordStatus;
	}
	public void setTxnRecordStatus(String txnRecordStatus) {
		this.txnRecordStatus = txnRecordStatus;
	}
	public String getTxnAuthStatus() {
		return txnAuthStatus;
	}
	public void setTxnAuthStatus(String txnAuthStatus) {
		this.txnAuthStatus = txnAuthStatus;
	}
	public String getRegAuthStatus() {
		return regAuthStatus;
	}
	public void setRegAuthStatus(String regAuthStatus) {
		this.regAuthStatus = regAuthStatus;
	}
	public String getRegRecordStatus() {
		return regRecordStatus;
	}
	public void setRegRecordStatus(String regRecordStatus) {
		this.regRecordStatus = regRecordStatus;
	}
	public String getBranchMobile() {
		return branchMobile;
	}
	public void setBranchMobile(String branchMobile) {
		this.branchMobile = branchMobile;
	}
	public String getCompanyType() {
		return companyType;
	}
	public void setCompanyType(String companyType) {
		this.companyType = companyType;
	}
	public String getCompanyBankName() {
		return companyBankName;
	}
	public void setCompanyBankName(String companyBankName) {
		this.companyBankName = companyBankName;
	}
	public String getCompanyUserAddress() {
		return companyUserAddress;
	}
	public void setCompanyUserAddress(String companyUserAddress) {
		this.companyUserAddress = companyUserAddress;
	}
	public String getCompanyUserCountryofBirth() {
		return companyUserCountryofBirth;
	}
	public void setCompanyUserCountryofBirth(String companyUserCountryofBirth) {
		this.companyUserCountryofBirth = companyUserCountryofBirth;
	}
	public String getCompanyUserPEPStatus() {
		return companyUserPEPStatus;
	}
	public void setCompanyUserPEPStatus(String companyUserPEPStatus) {
		this.companyUserPEPStatus = companyUserPEPStatus;
	}
	public String getCompanyUserIsActive() {
		return companyUserIsActive;
	}
	public void setCompanyUserIsActive(String companyUserIsActive) {
		this.companyUserIsActive = companyUserIsActive;
	}
	public String getCompanyUserEstablishmentDate() {
		return companyUserEstablishmentDate;
	}
	public void setCompanyUserEstablishmentDate(String companyUserEstablishmentDate) {
		this.companyUserEstablishmentDate = companyUserEstablishmentDate;
	}
	public String getOwnerFirstName() {
		return ownerFirstName;
	}
	public void setOwnerFirstName(String ownerFirstName) {
		this.ownerFirstName = ownerFirstName;
	}
	public String getOwnerMiddleName() {
		return ownerMiddleName;
	}
	public void setOwnerMiddleName(String ownerMiddleName) {
		this.ownerMiddleName = ownerMiddleName;
	}
	public String getOwnerLastName() {
		return ownerLastName;
	}
	public void setOwnerLastName(String ownerLastName) {
		this.ownerLastName = ownerLastName;
	}
	public String getOwnerNationality() {
		return ownerNationality;
	}
	public void setOwnerNationality(String ownerNationality) {
		this.ownerNationality = ownerNationality;
	}
	public String getOwnerDOB() {
		return ownerDOB;
	}
	public void setOwnerDOB(String ownerDOB) {
		this.ownerDOB = ownerDOB;
	}
	public String getOwnerMobileNo() {
		return ownerMobileNo;
	}
	public void setOwnerMobileNo(String ownerMobileNo) {
		this.ownerMobileNo = ownerMobileNo;
	}
	public String getOwnerRmailId() {
		return ownerRmailId;
	}
	public void setOwnerRmailId(String ownerRmailId) {
		this.ownerRmailId = ownerRmailId;
	}
	public String getOwnerAddress() {
		return ownerAddress;
	}
	public void setOwnerAddress(String ownerAddress) {
		this.ownerAddress = ownerAddress;
	}
	public String getOwnerCountryofBirth() {
		return ownerCountryofBirth;
	}
	public void setOwnerCountryofBirth(String ownerCountryofBirth) {
		this.ownerCountryofBirth = ownerCountryofBirth;
	}
	public String getOwnerPEPStatus() {
		return ownerPEPStatus;
	}
	public void setOwnerPEPStatus(String ownerPEPStatus) {
		this.ownerPEPStatus = ownerPEPStatus;
	}
	public String getOwnerIsActive() {
		return ownerIsActive;
	}
	public void setOwnerIsActive(String ownerIsActive) {
		this.ownerIsActive = ownerIsActive;
	}
	public String getOwnerSharePercent() {
		return ownerSharePercent;
	}
	public void setOwnerSharePercent(String ownerSharePercent) {
		this.ownerSharePercent = ownerSharePercent;
	}
	public String getOwnerUserType() {
		return ownerUserType;
	}
	public void setOwnerUserType(String ownerUserType) {
		this.ownerUserType = ownerUserType;
	}
	public String getOwnerUserAddress() {
		return OwnerUserAddress;
	}
	public void setOwnerUserAddress(String ownerUserAddress) {
		OwnerUserAddress = ownerUserAddress;
	}
	public String getAuthSignatoryFirstName() {
		return authSignatoryFirstName;
	}
	public void setAuthSignatoryFirstName(String authSignatoryFirstName) {
		this.authSignatoryFirstName = authSignatoryFirstName;
	}
	public String getAuthSignatoryMiddleName() {
		return authSignatoryMiddleName;
	}
	public void setAuthSignatoryMiddleName(String authSignatoryMiddleName) {
		this.authSignatoryMiddleName = authSignatoryMiddleName;
	}
	public String getAuthSignatoryLastName() {
		return authSignatoryLastName;
	}
	public void setAuthSignatoryLastName(String authSignatoryLastName) {
		this.authSignatoryLastName = authSignatoryLastName;
	}
	public String getAuthSignatoryNationality() {
		return authSignatoryNationality;
	}
	public void setAuthSignatoryNationality(String authSignatoryNationality) {
		this.authSignatoryNationality = authSignatoryNationality;
	}
	public String getAuthSignatoryDOB() {
		return authSignatoryDOB;
	}
	public void setAuthSignatoryDOB(String authSignatoryDOB) {
		this.authSignatoryDOB = authSignatoryDOB;
	}
	public String getAuthSignatoryMobileNo() {
		return authSignatoryMobileNo;
	}
	public void setAuthSignatoryMobileNo(String authSignatoryMobileNo) {
		this.authSignatoryMobileNo = authSignatoryMobileNo;
	}
	public String getAuthSignatoryRmailId() {
		return authSignatoryRmailId;
	}
	public void setAuthSignatoryRmailId(String authSignatoryRmailId) {
		this.authSignatoryRmailId = authSignatoryRmailId;
	}
	public String getAuthSignatoryAddress() {
		return authSignatoryAddress;
	}
	public void setAuthSignatoryAddress(String authSignatoryAddress) {
		this.authSignatoryAddress = authSignatoryAddress;
	}
	public String getAuthSignatoryCountryofBirth() {
		return authSignatoryCountryofBirth;
	}
	public void setAuthSignatoryCountryofBirth(String authSignatoryCountryofBirth) {
		this.authSignatoryCountryofBirth = authSignatoryCountryofBirth;
	}
	public String getAuthSignatoryPEPStatus() {
		return authSignatoryPEPStatus;
	}
	public void setAuthSignatoryPEPStatus(String authSignatoryPEPStatus) {
		this.authSignatoryPEPStatus = authSignatoryPEPStatus;
	}
	public String getAuthSignatoryIsActive() {
		return authSignatoryIsActive;
	}
	public void setAuthSignatoryIsActive(String authSignatoryIsActive) {
		this.authSignatoryIsActive = authSignatoryIsActive;
	}
	public String getAuthSignatoryUserType() {
		return authSignatoryUserType;
	}
	public void setAuthSignatoryUserType(String authSignatoryUserType) {
		this.authSignatoryUserType = authSignatoryUserType;
	}
	public String getAuthSignatoryUserAddress() {
		return authSignatoryUserAddress;
	}
	public void setAuthSignatoryUserAddress(String authSignatoryUserAddress) {
		this.authSignatoryUserAddress = authSignatoryUserAddress;
	}
	public String getRespFirstName() {
		return respFirstName;
	}
	public void setRespFirstName(String respFirstName) {
		this.respFirstName = respFirstName;
	}
	public String getRespMiddleName() {
		return respMiddleName;
	}
	public void setRespMiddleName(String respMiddleName) {
		this.respMiddleName = respMiddleName;
	}
	public String getRespLastName() {
		return respLastName;
	}
	public void setRespLastName(String respLastName) {
		this.respLastName = respLastName;
	}
	public String getRespNationality() {
		return respNationality;
	}
	public void setRespNationality(String respNationality) {
		this.respNationality = respNationality;
	}
	public String getRespDOB() {
		return respDOB;
	}
	public void setRespDOB(String respDOB) {
		this.respDOB = respDOB;
	}
	public String getRespMobileNo() {
		return respMobileNo;
	}
	public void setRespMobileNo(String respMobileNo) {
		this.respMobileNo = respMobileNo;
	}
	public String getRespRmailId() {
		return respRmailId;
	}
	public void setRespRmailId(String respRmailId) {
		this.respRmailId = respRmailId;
	}
	public String getRespAddress() {
		return respAddress;
	}
	public void setRespAddress(String respAddress) {
		this.respAddress = respAddress;
	}
	public String getRespCountryofBirth() {
		return respCountryofBirth;
	}
	public void setRespCountryofBirth(String respCountryofBirth) {
		this.respCountryofBirth = respCountryofBirth;
	}
	public String getRespPEPStatus() {
		return respPEPStatus;
	}
	public void setRespPEPStatus(String respPEPStatus) {
		this.respPEPStatus = respPEPStatus;
	}
	public String getRespIsActive() {
		return respIsActive;
	}
	public void setRespIsActive(String respIsActive) {
		this.respIsActive = respIsActive;
	}
	public String getRespUserType() {
		return respUserType;
	}
	public void setRespUserType(String respUserType) {
		this.respUserType = respUserType;
	}
	public String getRespUserAddress() {
		return respUserAddress;
	}
	public void setRespUserAddress(String respUserAddress) {
		this.respUserAddress = respUserAddress;
	}
	public String getRefCode() {
		return refCode;
	}
	public void setRefCode(String refCode) {
		this.refCode = refCode;
	}
	public String getMaskedSin() {
		return maskedSin;
	}
	public void setMaskedSin(String maskedSin) {
		this.maskedSin = maskedSin;
	}
	public String getDisplayFirstName() {
		return displayFirstName;
	}
	public void setDisplayFirstName(String displayFirstName) {
		this.displayFirstName = displayFirstName;
	}
	public String getDisplayMiddleName() {
		return displayMiddleName;
	}
	public void setDisplayMiddleName(String displayMiddleName) {
		this.displayMiddleName = displayMiddleName;
	}
	public String getDisplayLastName() {
		return displayLastName;
	}
	public void setDisplayLastName(String displayLastName) {
		this.displayLastName = displayLastName;
	}
	public String getDisplayLoginID() {
		return displayLoginID;
	}
	public void setDisplayLoginID(String displayLoginID) {
		this.displayLoginID = displayLoginID;
	}
	public String getDisplayEmailID() {
		return displayEmailID;
	}
	public void setDisplayEmailID(String displayEmailID) {
		this.displayEmailID = displayEmailID;
	}
	public String getWiseExistingUser() {
		return wiseExistingUser;
	}
	public void setWiseExistingUser(String wiseExistingUser) {
		this.wiseExistingUser = wiseExistingUser;
	}
	public String getCityName() {
		return cityName;
	}
	public void setCityName(String cityName) {
		this.cityName = cityName;
	}
	public String getStateName() {
		return stateName;
	}
	public void setStateName(String stateName) {
		this.stateName = stateName;
	}
	public String getSendCountryName() {
		return sendCountryName;
	}
	public void setSendCountryName(String sendCountryName) {
		this.sendCountryName = sendCountryName;
	}
	
	public String getSsn() {
		return ssn;
	}
	public void setSsn(String ssn) {
		this.ssn = ssn;
	}
	
	public String getDesignation() {
		return designation;
	}
	public void setDesignation(String designation) {
		this.designation = designation;
	}
	public String getBusiness() {
		return business;
	}
	public void setBusiness(String business) {
		this.business = business;
	}
	public String getUniqueIdentifierType() {
		return uniqueIdentifierType;
	}
	public void setUniqueIdentifierType(String uniqueIdentifierType) {
		this.uniqueIdentifierType = uniqueIdentifierType;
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
	public String getAge() {
		return age;
	}
	public void setAge(String age) {
		this.age = age;
	}
	public String getCif() {
		return cif;
	}
	public void setCif(String cif) {
		this.cif = cif;
	}
	public String getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}
	public String getExtraInfoRequire() {
		return extraInfoRequire;
	}
	public void setExtraInfoRequire(String extraInfoRequire) {
		this.extraInfoRequire = extraInfoRequire;
	}
	public String getPlaceOfBirthDesc() {
		return placeOfBirthDesc;
	}
	public void setPlaceOfBirthDesc(String placeOfBirthDesc) {
		this.placeOfBirthDesc = placeOfBirthDesc;
	}
	public String getPlaceOfBirth() {
		return placeOfBirth;
	}
	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
	}
	public String getIsSameCommAddressFlag() {
		return isSameCommAddressFlag;
	}
	public void setIsSameCommAddressFlag(String isSameCommAddressFlag) {
		this.isSameCommAddressFlag = isSameCommAddressFlag;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getAddressYear() {
		return addressYear;
	}
	public void setAddressYear(String addressYear) {
		this.addressYear = addressYear;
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
	public String getMarketCommunication() {
		return marketCommunication;
	}
	public void setMarketCommunication(String marketCommunication) {
		this.marketCommunication = marketCommunication;
	}
	public String getPeriodicUpdatesFlag() {
		return periodicUpdatesFlag;
	}
	public void setPeriodicUpdatesFlag(String periodicUpdatesFlag) {
		this.periodicUpdatesFlag = periodicUpdatesFlag;
	}
	public String getPep() {
		return pep;
	}
	public void setPep(String pep) {
		this.pep = pep;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getPrimaryBuisinessFunction() {
		return primaryBuisinessFunction;
	}
	public void setPrimaryBuisinessFunction(String primaryBuisinessFunction) {
		this.primaryBuisinessFunction = primaryBuisinessFunction;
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
	public String getCommCountry() {
		return commCountry;
	}
	public void setCommCountry(String commCountry) {
		this.commCountry = commCountry;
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
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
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
	public String getAltMobilePhoneCode() {
		return altMobilePhoneCode;
	}
	public void setAltMobilePhoneCode(String altMobilePhoneCode) {
		this.altMobilePhoneCode = altMobilePhoneCode;
	}
	public String getAltMobileNo() {
		return altMobileNo;
	}
	public void setAltMobileNo(String altMobileNo) {
		this.altMobileNo = altMobileNo;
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
	public String getAddress5() {
		return address5;
	}
	public void setAddress5(String address5) {
		this.address5 = address5;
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
	public String getIndustry() {
		return industry;
	}
	public void setIndustry(String industry) {
		this.industry = industry;
	}
	public String getIncome() {
		return income;
	}
	public void setIncome(String income) {
		this.income = income;
	}
	public String getSin() {
		return sin;
	}
	public void setSin(String sin) {
		this.sin = sin;
	}
	public String getPepDesc() {
		return pepDesc;
	}
	public void setPepDesc(String pepDesc) {
		this.pepDesc = pepDesc;
	}
	public String getIncomeDesc() {
		return incomeDesc;
	}
	public void setIncomeDesc(String incomeDesc) {
		this.incomeDesc = incomeDesc;
	}
	public String getIndustryDesc() {
		return industryDesc;
	}
	public void setIndustryDesc(String industryDesc) {
		this.industryDesc = industryDesc;
	}
	public String getOccupationDesc() {
		return occupationDesc;
	}
	public void setOccupationDesc(String occupationDesc) {
		this.occupationDesc = occupationDesc;
	}
	public String getProfessionDesc() {
		return professionDesc;
	}
	public void setProfessionDesc(String professionDesc) {
		this.professionDesc = professionDesc;
	}
	public String getTitleDesc() {
		return titleDesc;
	}
	public void setTitleDesc(String titleDesc) {
		this.titleDesc = titleDesc;
	}
	public String getPrimaryBuisinessFunctionDesc() {
		return primaryBuisinessFunctionDesc;
	}
	public void setPrimaryBuisinessFunctionDesc(String primaryBuisinessFunctionDesc) {
		this.primaryBuisinessFunctionDesc = primaryBuisinessFunctionDesc;
	}
	public String getCitizenshipDesc() {
		return citizenshipDesc;
	}
	public void setCitizenshipDesc(String citizenshipDesc) {
		this.citizenshipDesc = citizenshipDesc;
	}
	public String getNationalityDesc() {
		return nationalityDesc;
	}
	public void setNationalityDesc(String nationalityDesc) {
		this.nationalityDesc = nationalityDesc;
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
	
	public String getWiseProfileId() {
		return wiseProfileId;
	}
	public void setWiseProfileId(String wiseProfileId) {
		this.wiseProfileId = wiseProfileId;
	}
	public String getWiseRefreshToken() {
		return wiseRefreshToken;
	}
	public void setWiseRefreshToken(String wiseRefreshToken) {
		this.wiseRefreshToken = wiseRefreshToken;
	}
	
	
	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}
	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}
	
	public String getUniqueIdentifierValue() {
		return uniqueIdentifierValue;
	}
	public void setUniqueIdentifierValue(String uniqueIdentifierValue) {
		this.uniqueIdentifierValue = uniqueIdentifierValue;
	}
	
	public String getSourceOfFund() {
		return sourceOfFund;
	}
	public void setSourceOfFund(String sourceOfFund) {
		this.sourceOfFund = sourceOfFund;
	}
	public String getSourceOfFundName() {
		return sourceOfFundName;
	}
	public void setSourceOfFundName(String sourceOfFundName) {
		this.sourceOfFundName = sourceOfFundName;
	}
	
	public String getAltEmailId() {
		return altEmailId;
	}
	public void setAltEmailId(String altEmailId) {
		this.altEmailId = altEmailId;
	}
	public String getMigratedUserId() {
		return migratedUserId;
	}
	public void setMigratedUserId(String migratedUserId) {
		this.migratedUserId = migratedUserId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getIsMigretedCustomer() {
		return isMigretedCustomer;
	}
	public void setIsMigretedCustomer(String isMigretedCustomer) {
		this.isMigretedCustomer = isMigretedCustomer;
	}
	public String getIsIWorksCustomer() {
		return isIWorksCustomer;
	}
	public void setIsIWorksCustomer(String isIWorksCustomer) {
		this.isIWorksCustomer = isIWorksCustomer;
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
	public String getCompanyId() {
		return companyId;
	}
	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}
	public String getGlAccountNo() {
		return glAccountNo;
	}
	public void setGlAccountNo(String glAccountNo) {
		this.glAccountNo = glAccountNo;
	}
	public String getBuisnessName() {
		return buisnessName;
	}
	public void setBuisnessName(String buisnessName) {
		this.buisnessName = buisnessName;
	}
	public String getCmEmailId() {
		return cmEmailId;
	}
	public void setCmEmailId(String cmEmailId) {
		this.cmEmailId = cmEmailId;
	}
	public String getCmMobileNo() {
		return cmMobileNo;
	}
	public void setCmMobileNo(String cmMobileNo) {
		this.cmMobileNo = cmMobileNo;
	}
	public String getEconomicActivity() {
		return economicActivity;
	}
	public void setEconomicActivity(String economicActivity) {
		this.economicActivity = economicActivity;
	}
	public String getMangerFirstName() {
		return mangerFirstName;
	}
	public void setMangerFirstName(String mangerFirstName) {
		this.mangerFirstName = mangerFirstName;
	}
	public String getMangerMiddleName() {
		return mangerMiddleName;
	}
	public void setMangerMiddleName(String mangerMiddleName) {
		this.mangerMiddleName = mangerMiddleName;
	}
	public String getMangerLastName() {
		return mangerLastName;
	}
	public void setMangerLastName(String mangerLastName) {
		this.mangerLastName = mangerLastName;
	}
	public String getRmId() {
		return rmId;
	}
	public void setRmId(String rmId) {
		this.rmId = rmId;
	}
	public String getRmEmaildId() {
		return rmEmaildId;
	}
	public void setRmEmaildId(String rmEmaildId) {
		this.rmEmaildId = rmEmaildId;
	}
	public String getRmMobileNo() {
		return rmMobileNo;
	}
	public void setRmMobileNo(String rmMobileNo) {
		this.rmMobileNo = rmMobileNo;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
	public String getIsCommunication() {
		return isCommunication;
	}
	public void setIsCommunication(String isCommunication) {
		this.isCommunication = isCommunication;
	}
	public String getParentCompanyId() {
		return parentCompanyId;
	}
	public void setParentCompanyId(String parentCompanyId) {
		this.parentCompanyId = parentCompanyId;
	}
	public String getSendCatgoryId() {
		return sendCatgoryId;
	}
	public void setSendCatgoryId(String sendCatgoryId) {
		this.sendCatgoryId = sendCatgoryId;
	}
	
	public String getEmployer() {
		return employer;
	}
	public void setEmployer(String employer) {
		this.employer = employer;
	}
	public String getEmployerPhone() {
		return employerPhone;
	}
	public void setEmployerPhone(String employerPhone) {
		this.employerPhone = employerPhone;
	}
	public String getRegistrationCode() {
		return registrationCode;
	}
	public void setRegistrationCode(String registrationCode) {
		this.registrationCode = registrationCode;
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
	
	public String getSingxCustomerId() {
		return singxCustomerId;
	}
	public void setSingxCustomerId(String singxCustomerId) {
		this.singxCustomerId = singxCustomerId;
	}
	
	public String getSingxSenderId() {
		return singxSenderId;
	}
	public void setSingxSenderId(String singxSenderId) {
		this.singxSenderId = singxSenderId;
	}
	public String getIsSingxOTPVerified() {
		return isSingxOTPVerified;
	}
	public void setIsSingxOTPVerified(String isSingxOTPVerified) {
		this.isSingxOTPVerified = isSingxOTPVerified;
	}
	
	public String getPassportIssuePlace() {
		return passportIssuePlace;
	}
	public void setPassportIssuePlace(String passportIssuePlace) {
		this.passportIssuePlace = passportIssuePlace;
	}
	
	public String getSingxExistingCustomer() {
		return singxExistingCustomer;
	}
	public void setSingxExistingCustomer(String singxExistingCustomer) {
		this.singxExistingCustomer = singxExistingCustomer;
	}
	
	public String getSourceType() {
		return sourceType;
	}
	public void setSourceType(String sourceType) {
		this.sourceType = sourceType;
	}
	
	public String getSingxTokenCreatedDate() {
		return singxTokenCreatedDate;
	}
	public void setSingxTokenCreatedDate(String singxTokenCreatedDate) {
		this.singxTokenCreatedDate = singxTokenCreatedDate;
	}
	
	public String getSingxToken() {
		return singxToken;
	}
	public void setSingxToken(String singxToken) {
		this.singxToken = singxToken;
	}
	
	public String getNationalId() {
		return nationalId;
	}
	public void setNationalId(String nationalId) {
		this.nationalId = nationalId;
	}
	public String getMedicareCardNo() {
		return medicareCardNo;
	}
	public void setMedicareCardNo(String medicareCardNo) {
		this.medicareCardNo = medicareCardNo;
	}
	public String getIsMedicareCardNoAvail() {
		return isMedicareCardNoAvail;
	}
	public void setIsMedicareCardNoAvail(String isMedicareCardNoAvail) {
		this.isMedicareCardNoAvail = isMedicareCardNoAvail;
	}
	public String getIsIdExpired() {
		return isIdExpired;
	}
	public void setIsIdExpired(String isIdExpired) {
		this.isIdExpired = isIdExpired;
	}
	
	public String getIsProfileComplete() {
		return isProfileComplete;
	}
	public void setIsProfileComplete(String isProfileComplete) {
		this.isProfileComplete = isProfileComplete;
	}
	
	@Override
	public String toString() {
		return "SenderDataResponseDTO [firstName=" + firstName + ", middleName=" + middleName + ", lastName=" + lastName
				+ ", emailId=" + emailId + ", dob=" + dob + ", gender=" + gender + ", mobilePhoneCode="
				+ mobilePhoneCode + ", mobileNo=" + mobileNo + ", altMobilePhoneCode=" + altMobilePhoneCode
				+ ", altMobileNo=" + altMobileNo + ", address1=" + address1 + ", address2=" + address2 + ", address3="
				+ address3 + ", address4=" + address4 + ", address5=" + address5 + ", state=" + state + ", city=" + city
				+ ", zip=" + zip + ", industry=" + industry + ", income=" + income + ", occupation=" + occupation
				+ ", profession=" + profession + ", citizenship=" + citizenship + ", nationality=" + nationality
				+ ", commAddress1=" + commAddress1 + ", commAddress2=" + commAddress2 + ", commAddress3=" + commAddress3
				+ ", commCity=" + commCity + ", commStateProvince=" + commStateProvince + ", commPostalCode="
				+ commPostalCode + ", commCountry=" + commCountry + ", commAddressType=" + commAddressType
				+ ", salutation=" + salutation + ", homePhoneNo=" + homePhoneNo + ", motherMaidenName="
				+ motherMaidenName + ", companyName=" + companyName + ", title=" + title + ", primaryBuisinessFunction="
				+ primaryBuisinessFunction + ", pep=" + pep + ", sin=" + sin + ", maskedSin=" + maskedSin + ", pepDesc="
				+ pepDesc + ", incomeDesc=" + incomeDesc + ", industryDesc=" + industryDesc + ", occupationDesc="
				+ occupationDesc + ", professionDesc=" + professionDesc + ", titleDesc=" + titleDesc
				+ ", primaryBuisinessFunctionDesc=" + primaryBuisinessFunctionDesc + ", citizenshipDesc="
				+ citizenshipDesc + ", nationalityDesc=" + nationalityDesc + ", periodicUpdatesFlag="
				+ periodicUpdatesFlag + ", marketCommunication=" + marketCommunication + ", additionalInfo1="
				+ additionalInfo1 + ", additionalInfo2=" + additionalInfo2 + ", additionalInfo3=" + additionalInfo3
				+ ", additionalInfo4=" + additionalInfo4 + ", additionalInfo5=" + additionalInfo5 + ", addressYear="
				+ addressYear + ", loginId=" + loginId + ", isSameCommAddressFlag=" + isSameCommAddressFlag
				+ ", placeOfBirth=" + placeOfBirth + ", placeOfBirthDesc=" + placeOfBirthDesc + ", extraInfoRequire="
				+ extraInfoRequire + ", addressType=" + addressType + ", sendCountry=" + sendCountry + ", cif=" + cif
				+ ", flatNo=" + flatNo + ", age=" + age + ", wiseProfileId=" + wiseProfileId + ", wiseRefreshToken="
				+ wiseRefreshToken + ", designation=" + designation + ", business=" + business
				+ ", uniqueIdentifierType=" + uniqueIdentifierType + ", passportNo=" + passportNo
				+ ", passportExpiryDt=" + passportExpiryDt + ", drivingLicenseNo=" + drivingLicenseNo
				+ ", idSenderGlobal=" + idSenderGlobal + ", uniqueIdentifierValue=" + uniqueIdentifierValue
				+ ", sourceOfFund=" + sourceOfFund + ", sourceOfFundName=" + sourceOfFundName + ", altEmailId="
				+ altEmailId + ", migratedUserId=" + migratedUserId + ", userId=" + userId + ", isMigretedCustomer="
				+ isMigretedCustomer + ", isIWorksCustomer=" + isIWorksCustomer + ", custType=" + custType + ", isVip="
				+ isVip + ", loyaltyNo=" + loyaltyNo + ", glNo=" + glNo + ", isMinor=" + isMinor + ", parentName="
				+ parentName + ", parentIdType=" + parentIdType + ", parentIdNumber=" + parentIdNumber + ", language="
				+ language + ", firstNameOthLang=" + firstNameOthLang + ", middleNameOthLang=" + middleNameOthLang
				+ ", lastNameOthLang=" + lastNameOthLang + ", residentialStatus=" + residentialStatus + ", natureOfTxn="
				+ natureOfTxn + ", expectedTxnInMonth=" + expectedTxnInMonth + ", expectedPerTxnAmount="
				+ expectedPerTxnAmount + ", isReceiveMoneyFlag=" + isReceiveMoneyFlag + ", companyId=" + companyId
				+ ", glAccountNo=" + glAccountNo + ", buisnessName=" + buisnessName + ", cmEmailId=" + cmEmailId
				+ ", cmMobileNo=" + cmMobileNo + ", economicActivity=" + economicActivity + ", mangerFirstName="
				+ mangerFirstName + ", mangerMiddleName=" + mangerMiddleName + ", mangerLastName=" + mangerLastName
				+ ", rmId=" + rmId + ", rmEmaildId=" + rmEmaildId + ", rmMobileNo=" + rmMobileNo + ", comments="
				+ comments + ", isCommunication=" + isCommunication + ", parentCompanyId=" + parentCompanyId
				+ ", sendCatgoryId=" + sendCatgoryId + ", employer=" + employer + ", employerPhone=" + employerPhone
				+ ", registrationCode=" + registrationCode + ", ssn=" + ssn + ", luluCustomerNumber="
				+ luluCustomerNumber + ", cityName=" + cityName + ", stateName=" + stateName + ", sendCountryName="
				+ sendCountryName + ", wiseExistingUser=" + wiseExistingUser + ", displayFirstName=" + displayFirstName
				+ ", displayMiddleName=" + displayMiddleName + ", displayLastName=" + displayLastName
				+ ", displayLoginID=" + displayLoginID + ", displayEmailID=" + displayEmailID + ", refCode=" + refCode
				+ ", companyType=" + companyType + ", companyBankName=" + companyBankName + ", companyUserAddress="
				+ companyUserAddress + ", companyUserCountryofBirth=" + companyUserCountryofBirth
				+ ", companyUserPEPStatus=" + companyUserPEPStatus + ", companyUserIsActive=" + companyUserIsActive
				+ ", companyUserEstablishmentDate=" + companyUserEstablishmentDate + ", ownerFirstName="
				+ ownerFirstName + ", ownerMiddleName=" + ownerMiddleName + ", ownerLastName=" + ownerLastName
				+ ", ownerNationality=" + ownerNationality + ", ownerDOB=" + ownerDOB + ", ownerMobileNo="
				+ ownerMobileNo + ", ownerRmailId=" + ownerRmailId + ", ownerAddress=" + ownerAddress
				+ ", ownerCountryofBirth=" + ownerCountryofBirth + ", ownerPEPStatus=" + ownerPEPStatus
				+ ", ownerIsActive=" + ownerIsActive + ", ownerSharePercent=" + ownerSharePercent + ", ownerUserType="
				+ ownerUserType + ", OwnerUserAddress=" + OwnerUserAddress + ", authSignatoryFirstName="
				+ authSignatoryFirstName + ", authSignatoryMiddleName=" + authSignatoryMiddleName
				+ ", authSignatoryLastName=" + authSignatoryLastName + ", authSignatoryNationality="
				+ authSignatoryNationality + ", authSignatoryDOB=" + authSignatoryDOB + ", authSignatoryMobileNo="
				+ authSignatoryMobileNo + ", authSignatoryRmailId=" + authSignatoryRmailId + ", authSignatoryAddress="
				+ authSignatoryAddress + ", authSignatoryCountryofBirth=" + authSignatoryCountryofBirth
				+ ", authSignatoryPEPStatus=" + authSignatoryPEPStatus + ", authSignatoryIsActive="
				+ authSignatoryIsActive + ", authSignatoryUserType=" + authSignatoryUserType
				+ ", authSignatoryUserAddress=" + authSignatoryUserAddress + ", respFirstName=" + respFirstName
				+ ", respMiddleName=" + respMiddleName + ", respLastName=" + respLastName + ", respNationality="
				+ respNationality + ", respDOB=" + respDOB + ", respMobileNo=" + respMobileNo + ", respRmailId="
				+ respRmailId + ", respAddress=" + respAddress + ", respCountryofBirth=" + respCountryofBirth
				+ ", respPEPStatus=" + respPEPStatus + ", respIsActive=" + respIsActive + ", respUserType="
				+ respUserType + ", respUserAddress=" + respUserAddress + ", branchMobile=" + branchMobile
				+ ", singxCustomerId=" + singxCustomerId + ", singxSenderId=" + singxSenderId + ", isSingxOTPVerified="
				+ isSingxOTPVerified + ", recvAddFlag=" + recvAddFlag + ", accAddFlag=" + accAddFlag + ", txnBlockFlag="
				+ txnBlockFlag + ", txnRecordStatus=" + txnRecordStatus + ", txnAuthStatus=" + txnAuthStatus
				+ ", regAuthStatus=" + regAuthStatus + ", regRecordStatus=" + regRecordStatus
				+ ", commentFromComplaince=" + commentFromComplaince + ", passportIssuePlace=" + passportIssuePlace
				+ ", senderCorporateProfileStatus=" + senderCorporateProfileStatus + ", singxExistingCustomer="
				+ singxExistingCustomer + ", sourceType=" + sourceType + ", singxTokenCreatedDate="
				+ singxTokenCreatedDate + ", singxToken=" + singxToken + ", nationalId=" + nationalId
				+ ", medicareCardNo=" + medicareCardNo + ", isMedicareCardNoAvail=" + isMedicareCardNoAvail
				+ ", isCorporateDocExpired=" + isCorporateDocExpired + ", isIdExpired=" + isIdExpired + ", corpId="
				+ corpId + ", corpType=" + corpType + ", isProfileComplete=" + isProfileComplete + ", publicIpAddress="
				+ publicIpAddress + "]";
	}
	
	
	
}

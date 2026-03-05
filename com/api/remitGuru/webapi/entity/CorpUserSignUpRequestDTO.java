package com.api.remitGuru.webapi.entity;

import java.util.List;

public class CorpUserSignUpRequestDTO extends RemitAPIRequestDTO {

	private String sendCountry;
	private String firstName;
	private String middleName;
	private String lastName;
	private String loginId;
	private String emailId;
	private String dob;
	private String recvCountry;
	private String gender;
	private String mobilePhoneCode;
	private String mobileNo;
	private String marketingRef;
	private String password;
	private String telNo;
	private String passwordType;
	private String altMobilePhoneCode;
	private String altMobileNo;
	private String address1;
	private String address2;
	private String state;
	private String city;
	private String zip;
	private String euroCountry;
	private String remark;
	private String additionalInfo1;
	private String additionalInfo2;
	private String additionalInfo3;
	private String additionalInfo4;
	private String additionalInfo5;
	private String extraInfoRequire;

	private String pageReferer;
	private String lpId;

	private String custType;
	private String sameBankCust;
	private String bankCustID;
	private String accountNo;
	private String nationality;
	private String uniqueIdentifierType;
	private String uniqueIdentifierValue;
	private String tnc;
	private String periodicUpdate;
	private String consentPrimary; 
	private String marketingCommunication;

	private String verifiedToken;
	private String otpFlag;

	private String leadId;	
	
	private String emailVerifiedFlag = "N";
	
	private String utm_source;
	private String utm_campaign;
	private String utm_medium;
	private String utm_content;
	private String utm_term;
	private String utm_adgroup;
	private String deviceId;
	private String deviceModel;
	private String osType;
	private String osVersion;
	private String appVersion;
	
	private String twofa = "Y";
	
	private String designation;
	private String business;
	private String occupation;
	private String profession;
	private String companyName;
	private String passportNo;
	private String passportExpiryDt;
	private String drivingLicenseNo;
	private String placeOfBirth;
	private String isMobileVerified;
	private String isEmailVerified;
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
	private String buisnessName;
	private String economicActivity;
	private String parentCompanyId;
	private String mangerFirstName;
	private String mangerMiddleName;
	private String mangerLastName;
	private String rmId;
	private String rmEmailId;
	private String rmMobileNo;
	private String comments;
	private String roleType;
	private String roleId;
	private String roleName;
	private String sharePercent;
	private String companyId;
	private String sendCategoryId;
	private String registrationCode;
	private String merchantId;
	private String ifscCode;
	private String panNumber;
	private String salutation;
	private String agentId;
	private String emailVeriFlag;	
	private String refCode;	
	
	
	private String companyType;
	private String companyBankName;
	private String companyUserAddress;
	private String companyUserCountryofBirth;
	private String companyUserPEPStatus;
	
	private String OwnerUserAddress;
	private String OwnerUserCountryofBirth;
	private String OwnerUserPEPStatus;
	
	
	private String authSignatoryAddress;
	private String authSignatoryCountryofBirth;
	private String authSignatoryPEPStatus;
	
	private String userType;
	private String OwnerIsActive;
	private String companyUserIsActive;
	private String AuthIsActive;
	
	private String expectedTxnInMonth; 
	private String expectedPerTxnAmount;
	private String sourceType;
	private String citizenship;
	private String corpLocation;
	 
	private String glAccountNo;
 
	private String sharePercentage;
 	private String operationType;
 
	private String userRefIdInfo;
	
	private String ownerUserAddress;
	private String ownerUserCountryofBirth;
	private String ownerUserPEPStatus;
 	private String ownerIsActive;		
	
	private String representativeAddress;
	private String representativeCountryofBirth;
	private String representativePEPStatus;	
 	private String representativeIsActive; 	
  	
 	private String authSignatoryIsActive;
 
	private String companyUsereEtablishmentDate ;
	private List<CorpTabsData> authSignatory; // List of authorized signatories
	private List<CorpTabsData> representative; // List of representatives
	private List<CorpTabsData> companyOwner; // List of company owners
	
	private String isParentCompany;
	private String parentCompany;
	private String registrationCountry;		
	private String companyIncorporationDate;
	
	
	private String docType;
	private String docIssueDate; //optional
	private String docExpiryDate;
	private String docIdOrigin;
	private String docIdNumber;


	public String getCompanyIncorporationDate() {
		return companyIncorporationDate;
	}

	public void setCompanyIncorporationDate(String companyIncorporationDate) {
		this.companyIncorporationDate = companyIncorporationDate;
	}

	public String getIsParentCompany() {
		return isParentCompany;
	}

	public void setIsParentCompany(String isParentCompany) {
		this.isParentCompany = isParentCompany;
	}

	public String getParentCompany() {
		return parentCompany;
	}

	public void setParentCompany(String parentCompany) {
		this.parentCompany = parentCompany;
	}

	public String getRegistrationCountry() {
		return registrationCountry;
	}

	public void setRegistrationCountry(String registrationCountry) {
		this.registrationCountry = registrationCountry;
	}

	public List<CorpTabsData> getAuthSignatory() {
		return authSignatory;
	}

	public void setAuthSignatory(List<CorpTabsData> authSignatory) {
		this.authSignatory = authSignatory;
	}

	public List<CorpTabsData> getRepresentative() {
		return representative;
	}

	public void setRepresentative(List<CorpTabsData> representative) {
		this.representative = representative;
	}

	public List<CorpTabsData> getCompanyOwner() {
		return companyOwner;
	}

	public void setCompanyOwner(List<CorpTabsData> companyOwner) {
		this.companyOwner = companyOwner;
	}

	public String getCorpLocation() {
		return corpLocation;
	}

	public void setCorpLocation(String corpLocation) {
		this.corpLocation = corpLocation;
	}

	public String getCitizenship() {
		return citizenship;
	}

	public void setCitizenship(String citizenship) {
		this.citizenship = citizenship;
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

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getOwnerIsActive() {
		return OwnerIsActive;
	}

	public void setOwnerIsActive(String ownerIsActive) {
		OwnerIsActive = ownerIsActive;
	}

	public String getCompanyUserIsActive() {
		return companyUserIsActive;
	}

	public void setCompanyUserIsActive(String companyUserIsActive) {
		this.companyUserIsActive = companyUserIsActive;
	}

	public String getAuthIsActive() {
		return AuthIsActive;
	}

	public void setAuthIsActive(String authIsActive) {
		AuthIsActive = authIsActive;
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

	public String getOwnerUserAddress() {
		return OwnerUserAddress;
	}

	public void setOwnerUserAddress(String ownerUserAddress) {
		OwnerUserAddress = ownerUserAddress;
	}

	public String getOwnerUserCountryofBirth() {
		return OwnerUserCountryofBirth;
	}

	public void setOwnerUserCountryofBirth(String ownerUserCountryofBirth) {
		OwnerUserCountryofBirth = ownerUserCountryofBirth;
	}

	public String getOwnerUserPEPStatus() {
		return OwnerUserPEPStatus;
	}

	public void setOwnerUserPEPStatus(String ownerUserPEPStatus) {
		OwnerUserPEPStatus = ownerUserPEPStatus;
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

	public String getRefCode() {
		return refCode;
	}

	public void setRefCode(String refCode) {
		this.refCode = refCode;
	}

	public String getMerchantId() {
		return merchantId;
	}

	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}

	public String getIfscCode() {
		return ifscCode;
	}

	public void setIfscCode(String ifscCode) {
		this.ifscCode = ifscCode;
	}

	public String getPanNumber() {
		return panNumber;
	}

	public void setPanNumber(String panNumber) {
		this.panNumber = panNumber;
	}

	public String getSalutation() {
		return salutation;
	}

	public void setSalutation(String salutation) {
		this.salutation = salutation;
	}

	public String getRegistrationCode() {
		return registrationCode;
	}

	public void setRegistrationCode(String registrationCode) {
		this.registrationCode = registrationCode;
	}

	public String getPlaceOfBirth() {
		return placeOfBirth;
	}

	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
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

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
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

	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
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

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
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

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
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

	public String getMarketingRef() {
		return marketingRef;
	}

	public void setMarketingRef(String marketingRef) {
		this.marketingRef = marketingRef;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPasswordType() {
		return passwordType;
	}

	public void setPasswordType(String passwordType) {
		this.passwordType = passwordType;
	}

	public String getAltMobilePhoneCode() {
		return (altMobilePhoneCode == null ? "" : altMobilePhoneCode);
	}

	public void setAltMobilePhoneCode(String altMobilePhoneCode) {
		this.altMobilePhoneCode = altMobilePhoneCode;
	}

	public String getAltMobileNo() {
		return (altMobileNo == null ? "" : altMobileNo);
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

	public String getEuroCountry() {
		return euroCountry;
	}

	public void setEuroCountry(String euroCountry) {
		this.euroCountry = euroCountry;
	}

	public String getPageReferer() {
		return pageReferer;
	}

	public void setPageReferer(String pageReferer) {
		this.pageReferer = pageReferer;
	}

	public String getLpId() {
		return lpId;
	}

	public void setLpId(String lpId) {
		this.lpId = lpId;
	}

	public String getCustType() {
		return custType;
	}

	public void setCustType(String custType) {
		this.custType = custType;
	}

	public String getSameBankCust() {
		return sameBankCust;
	}

	public void setSameBankCust(String sameBankCust) {
		this.sameBankCust = sameBankCust;
	}

	public String getBankCustID() {
		return bankCustID;
	}

	public void setBankCustID(String bankCustID) {
		this.bankCustID = bankCustID;
	}

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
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

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	public String getMarketingCommunication() {
		return marketingCommunication;
	}

	public void setMarketingCommunication(String marketingCommunication) {
		this.marketingCommunication = marketingCommunication;
	}

	public String getOtpFlag() {
		return otpFlag;
	}

	public void setOtpFlag(String otpFlag) {
		this.otpFlag = otpFlag;
	}

	public String getLeadId() {
		return leadId;
	}

	public void setLeadId(String leadId) {
		this.leadId = leadId;
	}

	public String getTelNo() {
		return telNo;
	}

	public void setTelNo(String telNo) {
		this.telNo = telNo;
	}
	
	public String getUtm_source() {
		return utm_source;
	}

	public void setUtm_source(String utm_source) {
		this.utm_source = utm_source;
	}

	public String getUtm_campaign() {
		return utm_campaign;
	}

	public void setUtm_campaign(String utm_campaign) {
		this.utm_campaign = utm_campaign;
	}

	public String getUtm_medium() {
		return utm_medium;
	}

	public void setUtm_medium(String utm_medium) {
		this.utm_medium = utm_medium;
	}

	public String getUtm_content() {
		return utm_content;
	}

	public void setUtm_content(String utm_content) {
		this.utm_content = utm_content;
	}

	public String getUtm_term() {
		return utm_term;
	}

	public void setUtm_term(String utm_term) {
		this.utm_term = utm_term;
	}

	public String getUtm_adgroup() {
		return utm_adgroup;
	}

	public void setUtm_adgroup(String utm_adgroup) {
		this.utm_adgroup = utm_adgroup;
	}
		
	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getDeviceModel() {
		return deviceModel;
	}

	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}

	public String getOsType() {
		return osType;
	}

	public void setOsType(String osType) {
		this.osType = osType;
	}

	public String getOsVersion() {
		return osVersion;
	}

	public void setOsVersion(String osVersion) {
		this.osVersion = osVersion;
	}

	public String getAppVersion() {
		return appVersion;
	}

	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}
	
	public String getTwofa() {
		return twofa;
	}

	public void setTwofa(String twofa) {
		this.twofa = twofa;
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
	
	public String getBuisnessName() {
		return buisnessName;
	}

	public void setBuisnessName(String buisnessName) {
		this.buisnessName = buisnessName;
	}

	public String getEconomicActivity() {
		return economicActivity;
	}

	public void setEconomicActivity(String economicActivity) {
		this.economicActivity = economicActivity;
	}

	public String getParentCompanyId() {
		return parentCompanyId;
	}

	public void setParentCompanyId(String parentCompanyId) {
		this.parentCompanyId = parentCompanyId;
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

	public String getRmEmailId() {
		return rmEmailId;
	}

	public void setRmEmailId(String rmEmailId) {
		this.rmEmailId = rmEmailId;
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
	
	public String getRoleType() {
		return roleType;
	}

	public void setRoleType(String roleType) {
		this.roleType = roleType;
	}

	public String getRoleId() {
		return roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}
	
	public String getSharePercent() {
		return sharePercent;
	}

	public void setSharePercent(String sharePercent) {
		this.sharePercent = sharePercent;
	}
	
	public String getCompanyId() {
		return companyId;
	}

	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}
	
	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}
	
	public String getSendCategoryId() {
		return sendCategoryId;
	}

	public void setSendCategoryId(String sendCategoryId) {
		this.sendCategoryId = sendCategoryId;
	}

	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getEmailVeriFlag() {
		return emailVeriFlag;
	}

	public void setEmailVeriFlag(String emailVeriFlag) {
		this.emailVeriFlag = emailVeriFlag;
	}	
	
	public String getConsentPrimary() {
		return consentPrimary;
	}

	public void setConsentPrimary(String consentPrimary) {
		this.consentPrimary = consentPrimary;
	}

	public String getSourceType() {
		return sourceType;
	}

	public void setSourceType(String sourceType) {
		this.sourceType = sourceType;
	}
	
	public String getEmailVerifiedFlag() {
		return emailVerifiedFlag;
	}

	public void setEmailVerifiedFlag(String emailVerifiedFlag) {
		this.emailVerifiedFlag = emailVerifiedFlag;
	}
	
	public String getGlAccountNo() {
		return glAccountNo;
	}

	public void setGlAccountNo(String glAccountNo) {
		this.glAccountNo = glAccountNo;
	}

	public String getSharePercentage() {
		return sharePercentage;
	}

	public void setSharePercentage(String sharePercentage) {
		this.sharePercentage = sharePercentage;
	}

	public String getOperationType() {
		return operationType;
	}

	public void setOperationType(String operationType) {
		this.operationType = operationType;
	}

	public String getUserRefIdInfo() {
		return userRefIdInfo;
	}

	public void setUserRefIdInfo(String userRefIdInfo) {
		this.userRefIdInfo = userRefIdInfo;
	}

	public String getRepresentativeAddress() {
		return representativeAddress;
	}

	public void setRepresentativeAddress(String representativeAddress) {
		this.representativeAddress = representativeAddress;
	}

	public String getRepresentativeCountryofBirth() {
		return representativeCountryofBirth;
	}

	public void setRepresentativeCountryofBirth(String representativeCountryofBirth) {
		this.representativeCountryofBirth = representativeCountryofBirth;
	}

	public String getRepresentativePEPStatus() {
		return representativePEPStatus;
	}

	public void setRepresentativePEPStatus(String representativePEPStatus) {
		this.representativePEPStatus = representativePEPStatus;
	}

	public String getRepresentativeIsActive() {
		return representativeIsActive;
	}

	public void setRepresentativeIsActive(String representativeIsActive) {
		this.representativeIsActive = representativeIsActive;
	}

	public String getAuthSignatoryIsActive() {
		return authSignatoryIsActive;
	}

	public void setAuthSignatoryIsActive(String authSignatoryIsActive) {
		this.authSignatoryIsActive = authSignatoryIsActive;
	}

	public String getCompanyUsereEtablishmentDate() {
		return companyUsereEtablishmentDate;
	}

	public void setCompanyUsereEtablishmentDate(String companyUsereEtablishmentDate) {
		this.companyUsereEtablishmentDate = companyUsereEtablishmentDate;
	}

	public String getDocType() {
		return docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getDocIssueDate() {
		return docIssueDate;
	}

	public void setDocIssueDate(String docIssueDate) {
		this.docIssueDate = docIssueDate;
	}

	public String getDocExpiryDate() {
		return docExpiryDate;
	}

	public void setDocExpiryDate(String docExpiryDate) {
		this.docExpiryDate = docExpiryDate;
	}

	public String getDocIdOrigin() {
		return docIdOrigin;
	}

	public void setDocIdOrigin(String docIdOrigin) {
		this.docIdOrigin = docIdOrigin;
	}
	
	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getDocIdNumber() {
		return docIdNumber;
	}

	public void setDocIdNumber(String docIdNumber) {
		this.docIdNumber = docIdNumber;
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

	public String getExtraInfoRequire() {
		return extraInfoRequire;
	}

	public void setExtraInfoRequire(String extraInfoRequire) {
		this.extraInfoRequire = extraInfoRequire;
	}
 
	
	@Override
	public String toString() {
		return "CorpUserSignUpRequestDTO [sendCountry=" + sendCountry + ", firstName=" + firstName + ", middleName="
				+ middleName + ", lastName=" + lastName + ", loginId=" + loginId + ", emailId=" + emailId + ", dob="
				+ dob + ", recvCountry=" + recvCountry + ", gender=" + gender + ", mobilePhoneCode=" + mobilePhoneCode
				+ ", mobileNo=" + mobileNo + ", marketingRef=" + marketingRef + ", password=" + password + ", telNo="
				+ telNo + ", passwordType=" + passwordType + ", altMobilePhoneCode=" + altMobilePhoneCode
				+ ", altMobileNo=" + altMobileNo + ", address1=" + address1 + ", address2=" + address2 + ", state="
				+ state + ", city=" + city + ", zip=" + zip + ", euroCountry=" + euroCountry + ", pageReferer="
				+ pageReferer + ", lpId=" + lpId + ", custType=" + custType + ", sameBankCust=" + sameBankCust
				+ ", bankCustID=" + bankCustID + ", accountNo=" + accountNo + ", nationality=" + nationality
				+ ", uniqueIdentifierType=" + uniqueIdentifierType + ", uniqueIdentifierValue=" + uniqueIdentifierValue
				+ ", tnc=" + tnc + ", periodicUpdate=" + periodicUpdate + ", consentPrimary=" + consentPrimary
				+ ", marketingCommunication=" + marketingCommunication + ", verifiedToken=" + verifiedToken
				+ ", otpFlag=" + otpFlag + ", leadId=" + leadId + ", emailVerifiedFlag=" + emailVerifiedFlag
				+ ", utm_source=" + utm_source + ", utm_campaign=" + utm_campaign + ", utm_medium=" + utm_medium
				+ ", utm_content=" + utm_content + ", utm_term=" + utm_term + ", utm_adgroup=" + utm_adgroup
				+ ", deviceId=" + deviceId + ", deviceModel=" + deviceModel + ", osType=" + osType + ", osVersion="
				+ osVersion + ", appVersion=" + appVersion + ", twofa=" + twofa + ", designation=" + designation
				+ ", business=" + business + ", occupation=" + occupation + ", profession=" + profession
				+ ", companyName=" + companyName + ", passportNo=" + passportNo + ", passportExpiryDt="
				+ passportExpiryDt + ", drivingLicenseNo=" + drivingLicenseNo + ", placeOfBirth=" + placeOfBirth
				+ ", isMobileVerified=" + isMobileVerified + ", isEmailVerified=" + isEmailVerified + ", isVip=" + isVip
				+ ", loyaltyNo=" + loyaltyNo + ", glNo=" + glNo + ", isMinor=" + isMinor + ", parentName=" + parentName
				+ ", parentIdType=" + parentIdType + ", parentIdNumber=" + parentIdNumber + ", language=" + language
				+ ", firstNameOthLang=" + firstNameOthLang + ", middleNameOthLang=" + middleNameOthLang
				+ ", lastNameOthLang=" + lastNameOthLang + ", buisnessName=" + buisnessName + ", economicActivity="
				+ economicActivity + ", parentCompanyId=" + parentCompanyId + ", mangerFirstName=" + mangerFirstName
				+ ", mangerMiddleName=" + mangerMiddleName + ", mangerLastName=" + mangerLastName + ", rmId=" + rmId
				+ ", rmEmailId=" + rmEmailId + ", rmMobileNo=" + rmMobileNo + ", comments=" + comments + ", roleType="
				+ roleType + ", roleId=" + roleId + ", roleName=" + roleName + ", sharePercent=" + sharePercent
				+ ", companyId=" + companyId + ", sendCategoryId=" + sendCategoryId + ", registrationCode="
				+ registrationCode + ", merchantId=" + merchantId + ", ifscCode=" + ifscCode + ", panNumber="
				+ panNumber + ", salutation=" + salutation + ", agentId=" + agentId + ", emailVeriFlag=" + emailVeriFlag
				+ ", refCode=" + refCode + ", companyType=" + companyType + ", companyBankName=" + companyBankName
				+ ", companyUserAddress=" + companyUserAddress + ", companyUserCountryofBirth="
				+ companyUserCountryofBirth + ", companyUserPEPStatus=" + companyUserPEPStatus + ", OwnerUserAddress="
				+ OwnerUserAddress + ", OwnerUserCountryofBirth=" + OwnerUserCountryofBirth + ", OwnerUserPEPStatus="
				+ OwnerUserPEPStatus + ", authSignatoryAddress=" + authSignatoryAddress
				+ ", authSignatoryCountryofBirth=" + authSignatoryCountryofBirth + ", authSignatoryPEPStatus="
				+ authSignatoryPEPStatus + ", userType=" + userType + ", OwnerIsActive=" + OwnerIsActive
				+ ", companyUserIsActive=" + companyUserIsActive + ", AuthIsActive=" + AuthIsActive
				+ ", expectedTxnInMonth=" + expectedTxnInMonth + ", expectedPerTxnAmount=" + expectedPerTxnAmount
				+ ", sourceType=" + sourceType + ", citizenship=" + citizenship + ", corpLocation=" + corpLocation
				+ ", glAccountNo=" + glAccountNo + ", sharePercentage=" + sharePercentage + ", operationType="
				+ operationType + ", userRefIdInfo=" + userRefIdInfo + ", ownerUserAddress=" + ownerUserAddress
				+ ", ownerUserCountryofBirth=" + ownerUserCountryofBirth + ", ownerUserPEPStatus=" + ownerUserPEPStatus
				+ ", ownerIsActive=" + ownerIsActive + ", representativeAddress=" + representativeAddress
				+ ", representativeCountryofBirth=" + representativeCountryofBirth + ", representativePEPStatus="
				+ representativePEPStatus + ", representativeIsActive=" + representativeIsActive
				+ ", authSignatoryIsActive=" + authSignatoryIsActive + ", companyUsereEtablishmentDate="
				+ companyUsereEtablishmentDate + ", authSignatory=" + authSignatory + ", representative="
				+ representative + ", companyOwner=" + companyOwner + ", isParentCompany=" + isParentCompany 
				+ ", parentCompany=" + parentCompany +", docType=" + docType + ", docIssueDate=" + docIssueDate
				+", docExpiryDate=" + docExpiryDate +", docIdOrigin=" + docIdOrigin +", docIdNumber=" + docIdNumber + ", registrationCountry=" + registrationCountry + ", companyIncorporationDate=" + companyIncorporationDate 
				+ ", remark=" + remark + ", additionalInfo1 = " + additionalInfo1+ ", additionalInfo2 = " + additionalInfo2 + 
				", additionalInfo3 = " + additionalInfo3 +", additionalInfo4 = " + additionalInfo4 +", additionalInfo5 = " + additionalInfo5 + ", extraInfoRequire = " +extraInfoRequire+ "]";
	}

	
	 
	 
	 
	
}

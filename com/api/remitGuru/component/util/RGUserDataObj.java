/**
 * 
 */
package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * @author mansi.gandhi
 *
 */
public class RGUserDataObj implements java.io.Serializable{
	
	private String loggedInGroupId = null;
	private String loggedInEmailId = null;
	private String hostAddress = null;
	private String groupId = null;
	private String roleId = null;
	private String roleType = null;
	private String loginId = null;
	private String password = null;
	private String emailId = null;
	private String alternateEmailId = null;
	private String firstName = null;
	private String middleName = null;
	private String lastName = null;
	private String gender = null;
	private String dob = null;
	private String telNo = null;
	private String fax = null;
	private String mobile = null;
	private String address1 = null;
	private String address2 = null;
	private String address3 = null;
	private String street = null;
	private String city = null;
	private String countryCode = null;
	private String state = null;
	private String zip = null;
	private String education = null;
	private String industry = null;
	private String income = null;
	private String marketingRef = null;
	private String periodicUpdates = "N";
	
	private String tnc;
	private String consentPrimary; 
	
	private String passportNo = null;
	private String passportIssuePlace = null;
	private String passportExpiryDt = null;
	private String passportNationality = null;
	private String mrzNo = null;
	private String passportPersonalNo = null;
	private String drivingLicenseNo = null;
	
	private String address4 = null;
	private String address5 = null;
	
	private String nin = null;
	private String sin = null;

	private String smsFlag = "S";
	private String recvAddFlag = "Y";
	private String accAddFlag = "Y";    		
	private String txnBlockFlag = "N";		
	private String regAuthStatus = "A";		
	private String regRecordStatus = "U";  
	private String regMakerRemarks = ""; 
	private String regCheckerRemarks = "";
	private String txnAuthStatus = "A";   
	private String txnRecordStatus = "U";  
	private String txnMakerRemarks = "";  
	private String txnCheckerRemarks = "";
	private String theme = "Default";
	private String language = "en";
	private String timeZone = "+05:30";
	private String timeZone_tz = "India Standard Time";
	private String ssn = "";
	private String txnBounced = "0";
	private String uniqueIdentifierType = null;
	private String uniqueIdentifierValue = null;
	private String pageReferer = null;
	private String recvCountryCode = null;
	private String userRefNo = null;
	private String channelId = null;
	
	//utm_param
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
	
	//For Branch module starts
	private String entityId = null;
	private String branchId = null;
	private String employeeId = null;
	private String reportsTo = null;
	
	private String sendCategoryId = null;
	private String sendCategoryName = null;
	
	private String marketingCommunication = null;
	private String leadId = null;
	
	
	private String designation = null;
	private String business = null;
	private String occupation = null;
	private String companyName = null;
	private String placeOfBirth = null;
	private String department = null;
	private String departmentCode = null;
	private String employeeCode = null;
	private String branchName = null;
	private String branchCode = null;
	
	private String mobileVerifiedFlag = null;
	private String emailVerifiedFlag = null;
	private String isIWorksCustomer = null;
	private String isVip = null;
	private String custType = null;
	private String loyaltyNo = null;
	private String glNo = null;
	private String isMinor = null;
	private String parentName = null;
	private String parentIdType = null;
	private String parentIdNumber = null;
	private String firstNameOthLang = null;
	private String middleNameOthLang = null;
	private String lastNameOthLang = null;
	private String buisnessName = null;
	private String economicActivity = null;
	private String parentCompanyId = null;
	private String mangerFirstName = null;
	private String mangerMiddleName = null;
	private String mangerLastName = null;
	private String rmId = null;
	private String rmEmailId = null;
	private String rmMobileNo = null;
	private String comments = null;
	private String sharePercent = null;
	private String companyId = null;
	private String nationality = null;
	private String roleName = null;
	private String citizenship = null;
	private String cifNo = null;
	private String agentId = null;
	private String createdBy = null;
	private String updateBy = null;
	private String createdDate = null;
	private String refCode = null;
	private String verbiageRemark = null;
	 

	LinkedHashMap<String,ArrayList> qryMap = new LinkedHashMap<String,ArrayList>();
	private String operation = "";
	private String uamUserRefNo = "";
	
	private String registrationCode;
	
	private String salutation;
	private String twoFactoForLogin = null;

	private String companyType= null;
	private String companyBankName= null;
	private String companyUserAddress= null;
	private String companyUserCountryofBirth= null;
	private String companyUserPEPStatus= null;
	
	private String OwnerUserAddress= null;
	private String OwnerUserCountryofBirth= null;
	private String OwnerUserPEPStatus= null;
	

	private String authSignatoryAddress= null;
	private String authSignatoryCountryofBirth= null;
	private String authSignatoryPEPStatus= null;
	

	private String userType= null;
	private String OwnerIsActive= null;
	private String companyUserIsActive= null;
	private String AuthIsActive= null;
	
	private String expectedTxnInMonth= null;
	private String expectedPerTxnAmount= null;
	private String sourceType= null;
	private String corpLocation= null;
	
	private String idType = null;
	private String idNumber = null;
	private String idIssueDate = null;
	private String idExpiryDate = null;
	private String placeOfIssue = null;
	
	private String profession = null;
	private String pepStatus = null;	
	private String residentialStatus = null;

	public String getPlaceOfIssue() {
		return placeOfIssue;
	}
	public void setPlaceOfIssue(String placeOfIssue) {
		this.placeOfIssue = placeOfIssue;
	}
	public String getResidentialStatus() {
		return residentialStatus;
	}
	public void setResidentialStatus(String residentialStatus) {
		this.residentialStatus = residentialStatus;
	}
	public String getProfession() {
		return profession;
	}
	public void setProfession(String profession) {
		this.profession = profession;
	}
	public String getPepStatus() {
		return pepStatus;
	}
	public void setPepStatus(String pepStatus) {
		this.pepStatus = pepStatus;
	}
	//Getter and Setter for IdType
	public String getIdType() {
		return idType;
	}
	public void setIdType(String idType) {
		this.idType = idType;
	}
	
	//Getter and Setter for IdNumber
	public String getIdNumber() {
		return idNumber;
	}
	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}
	
	//Getter and Setter for IdIssueDate
	public String getIdIssueDate() {
		return idIssueDate;
	}
	public void setIdIssueDate(String idIssueDate) {
		this.idIssueDate = idIssueDate;
	}
	
	//Getter and Setter for IdIssueDate
	public String getIdExpiryDate() {
		return idExpiryDate;
	}
	public void setIdExpiryDate(String idExpiryDate) {
		this.idExpiryDate = idExpiryDate;
	}
	
	
	public String getCorpLocation() {
		return corpLocation;
	}

	public void setCorpLocation(String corpLocation) {
		this.corpLocation = corpLocation;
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

	public String getTwoFactoForLogin() {
		return twoFactoForLogin;
	}

	public void setTwoFactoForLogin(String twoFactoForLogin) {
		this.twoFactoForLogin = twoFactoForLogin;
	}
	
	public String getRefCode() {
		return refCode;
	}

	public void setRefCode(String refCode) {
		this.refCode = refCode;
	}
	
	public String getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(String createdDate) {
		this.createdDate = createdDate;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(String updateBy) {
		this.updateBy = updateBy;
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
		
	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}
	
	public String getPlaceOfBirth() {
		return placeOfBirth;
	}

	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
	}

	public String getCifNo() {
		return cifNo;
	}

	public void setCifNo(String cifNo) {
		this.cifNo = cifNo;
	}

	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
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

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getUamUserRefNo() {
		return uamUserRefNo;
	}

	public void setUamUserRefNo(String uamUserRefNo) {
		this.uamUserRefNo = uamUserRefNo;
	}

	public LinkedHashMap<String, ArrayList> getQryMap() {
		return qryMap;
	}

	public void setQryMap(LinkedHashMap<String, ArrayList> qryMap) {
		this.qryMap = qryMap;
	}
	
	/**
	 * @return the loggedInGroupId
	 */
	public String getLoggedInGroupId() {
		return loggedInGroupId;
	}



	/**
	 * @param loggedInGroupId the loggedInGroupId to set
	 */
	public void setLoggedInGroupId(String loggedInGroupId) {
		this.loggedInGroupId = loggedInGroupId;
	}



	/**
	 * @return the loggedInEmailId
	 */
	public String getLoggedInEmailId() {
		return loggedInEmailId;
	}



	/**
	 * @param loggedInEmailId the loggedInEmailId to set
	 */
	public void setLoggedInEmailId(String loggedInEmailId) {
		this.loggedInEmailId = loggedInEmailId;
	}



	/**
	 * @return the groupId
	 */
	public String getGroupId() {
		return groupId;
	}



	/**
	 * @param groupId the groupId to set
	 */
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}



	/**
	 * @return the emailId
	 */
	public String getEmailId() {
		return emailId;
	}



	/**
	 * @param emailId the emailId to set
	 */
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}



	/**
	 * @return the hostAddress
	 */
	public String getHostAddress() {
		return hostAddress;
	}



	/**
	 * @param hostAddress the hostAddress to set
	 */
	public void setHostAddress(String hostAddress) {
		this.hostAddress = hostAddress;
	}



	/**
	 * @return the roleId
	 */
	public String getRoleId() {
		return roleId;
	}



	/**
	 * @param roleId the roleId to set
	 */
	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}



	/**
	 * @return the roleType
	 */
	public String getRoleType() {
		return roleType;
	}



	/**
	 * @param roleType the roleType to set
	 */
	public void setRoleType(String roleType) {
		this.roleType = roleType;
	}



	/**
	 * @return the loginId
	 */
	public String getLoginId() {
		return loginId;
	}



	/**
	 * @param loginId the loginId to set
	 */
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}



	/**
	 * @return the password
	 */
	public String getPassword() {
		return password;
	}



	/**
	 * @param password the password to set
	 */
	public void setPassword(String password) {
		this.password = password;
	}



	/**
	 * @return the alternateEmailId
	 */
	public String getAlternateEmailId() {
		return alternateEmailId;
	}



	/**
	 * @param alternateEmailId the alternateEmailId to set
	 */
	public void setAlternateEmailId(String alternateEmailId) {
		this.alternateEmailId = alternateEmailId;
	}



	/**
	 * @return the firstName
	 */
	public String getFirstName() {
		return firstName;
	}



	/**
	 * @param firstName the firstName to set
	 */
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}



	/**
	 * @return the middleName
	 */
	public String getMiddleName() {
		return middleName;
	}



	/**
	 * @param middleName the middleName to set
	 */
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}



	/**
	 * @return the lastName
	 */
	public String getLastName() {
		return lastName;
	}



	/**
	 * @param lastName the lastName to set
	 */
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}



	/**
	 * @return the gender
	 */
	public String getGender() {
		return gender;
	}



	/**
	 * @param gender the gender to set
	 */
	public void setGender(String gender) {
		this.gender = gender;
	}



	/**
	 * @return the dob
	 */
	public String getDob() {
		return dob;
	}



	/**
	 * @param dob the dob to set
	 */
	public void setDob(String dob) {
		this.dob = dob;
	}



	/**
	 * @return the telNo
	 */
	public String getTelNo() {
		return telNo;
	}



	/**
	 * @param telNo the telNo to set
	 */
	public void setTelNo(String telNo) {
		this.telNo = telNo;
	}



	/**
	 * @return the fax
	 */
	public String getFax() {
		return fax;
	}



	/**
	 * @param fax the fax to set
	 */
	public void setFax(String fax) {
		this.fax = fax;
	}



	/**
	 * @return the mobile
	 */
	public String getMobile() {
		return mobile;
	}



	/**
	 * @param mobile the mobile to set
	 */
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}



	/**
	 * @return the address1
	 */
	public String getAddress1() {
		return address1;
	}



	/**
	 * @param address1 the address1 to set
	 */
	public void setAddress1(String address1) {
		this.address1 = address1;
	}



	/**
	 * @return the address2
	 */
	public String getAddress2() {
		return address2;
	}



	/**
	 * @param address2 the address2 to set
	 */
	public void setAddress2(String address2) {
		this.address2 = address2;
	}



	/**
	 * @return the address3
	 */
	public String getAddress3() {
		return address3;
	}



	/**
	 * @param address3 the address3 to set
	 */
	public void setAddress3(String address3) {
		this.address3 = address3;
	}



	/**
	 * @return the street
	 */
	public String getStreet() {
		return street;
	}



	/**
	 * @param street the street to set
	 */
	public void setStreet(String street) {
		this.street = street;
	}



	/**
	 * @return the city
	 */
	public String getCity() {
		return city;
	}



	/**
	 * @param city the city to set
	 */
	public void setCity(String city) {
		this.city = city;
	}



	/**
	 * @return the countryCode
	 */
	public String getCountryCode() {
		return countryCode;
	}



	/**
	 * @param countryCode the countryCode to set
	 */
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}



	/**
	 * @return the state
	 */
	public String getState() {
		return state;
	}



	/**
	 * @param state the state to set
	 */
	public void setState(String state) {
		this.state = state;
	}



	/**
	 * @return the zip
	 */
	public String getZip() {
		return zip;
	}



	/**
	 * @param zip the zip to set
	 */
	public void setZip(String zip) {
		this.zip = zip;
	}



	/**
	 * @return the education
	 */
	public String getEducation() {
		return education;
	}



	/**
	 * @param education the education to set
	 */
	public void setEducation(String education) {
		this.education = education;
	}



	/**
	 * @return the industry
	 */
	public String getIndustry() {
		return industry;
	}



	/**
	 * @param industry the industry to set
	 */
	public void setIndustry(String industry) {
		this.industry = industry;
	}



	/**
	 * @return the income
	 */
	public String getIncome() {
		return income;
	}



	/**
	 * @param income the income to set
	 */
	public void setIncome(String income) {
		this.income = income;
	}



	/**
	 * @return the marketingRef
	 */
	public String getMarketingRef() {
		return marketingRef;
	}



	/**
	 * @param marketingRef the marketingRef to set
	 */
	public void setMarketingRef(String marketingRef) {
		this.marketingRef = marketingRef;
	}



	/**
	 * @return the periodicUpdates
	 */
	public String getPeriodicUpdates() {
		return periodicUpdates;
	}



	/**
	 * @param periodicUpdates the periodicUpdates to set
	 */
	public void setPeriodicUpdates(String periodicUpdates) {
		this.periodicUpdates = periodicUpdates;
	}



	/**
	 * @return the passportNo
	 */
	public String getPassportNo() {
		return passportNo;
	}



	/**
	 * @param passportNo the passportNo to set
	 */
	public void setPassportNo(String passportNo) {
		this.passportNo = passportNo;
	}



	/**
	 * @return the passportIssuePlace
	 */
	public String getPassportIssuePlace() {
		return passportIssuePlace;
	}



	/**
	 * @param passportIssuePlace the passportIssuePlace to set
	 */
	public void setPassportIssuePlace(String passportIssuePlace) {
		this.passportIssuePlace = passportIssuePlace;
	}



	/**
	 * @return the passportExpiryDt
	 */
	public String getPassportExpiryDt() {
		return passportExpiryDt;
	}



	/**
	 * @param passportExpiryDt the passportExpiryDt to set
	 */
	public void setPassportExpiryDt(String passportExpiryDt) {
		this.passportExpiryDt = passportExpiryDt;
	}



	/**
	 * @return the passportNationality
	 */
	public String getPassportNationality() {
		return passportNationality;
	}



	/**
	 * @param passportNationality the passportNationality to set
	 */
	public void setPassportNationality(String passportNationality) {
		this.passportNationality = passportNationality;
	}



	/**
	 * @return the mrzNo
	 */
	public String getMrzNo() {
		return mrzNo;
	}



	/**
	 * @param mrzNo the mrzNo to set
	 */
	public void setMrzNo(String mrzNo) {
		this.mrzNo = mrzNo;
	}



	/**
	 * @return the passportPersonalNo
	 */
	public String getPassportPersonalNo() {
		return passportPersonalNo;
	}



	/**
	 * @param passportPersonalNo the passportPersonalNo to set
	 */
	public void setPassportPersonalNo(String passportPersonalNo) {
		this.passportPersonalNo = passportPersonalNo;
	}



	/**
	 * @return the drivingLicenseNo
	 */
	public String getDrivingLicenseNo() {
		return drivingLicenseNo;
	}



	/**
	 * @param drivingLicenseNo the drivingLicenseNo to set
	 */
	public void setDrivingLicenseNo(String drivingLicenseNo) {
		this.drivingLicenseNo = drivingLicenseNo;
	}



	/**
	 * @return the address4
	 */
	public String getAddress4() {
		return address4;
	}



	/**
	 * @param address4 the address4 to set
	 */
	public void setAddress4(String address4) {
		this.address4 = address4;
	}



	/**
	 * @return the address5
	 */
	public String getAddress5() {
		return address5;
	}



	/**
	 * @param address5 the address5 to set
	 */
	public void setAddress5(String address5) {
		this.address5 = address5;
	}



	/**
	 * @return the nin
	 */
	public String getNin() {
		return nin;
	}



	/**
	 * @param nin the nin to set
	 */
	public void setNin(String nin) {
		this.nin = nin;
	}


	/**
	 * @return the smsFlag
	 */
	public String getSmsFlag() {
		return smsFlag;
	}



	/**
	 * @param smsFlag the smsFlag to set
	 */
	public void setSmsFlag(String smsFlag) {
		this.smsFlag = smsFlag;
	}



	/**
	 * @return the recvAddFlag
	 */
	public String getRecvAddFlag() {
		return recvAddFlag;
	}



	/**
	 * @param recvAddFlag the recvAddFlag to set
	 */
	public void setRecvAddFlag(String recvAddFlag) {
		this.recvAddFlag = recvAddFlag;
	}



	/**
	 * @return the accAddFlag
	 */
	public String getAccAddFlag() {
		return accAddFlag;
	}



	/**
	 * @param accAddFlag the accAddFlag to set
	 */
	public void setAccAddFlag(String accAddFlag) {
		this.accAddFlag = accAddFlag;
	}



	/**
	 * @return the txnBlockFlag
	 */
	public String getTxnBlockFlag() {
		return txnBlockFlag;
	}



	/**
	 * @param txnBlockFlag the txnBlockFlag to set
	 */
	public void setTxnBlockFlag(String txnBlockFlag) {
		this.txnBlockFlag = txnBlockFlag;
	}



	/**
	 * @return the regAuthStatus
	 */
	public String getRegAuthStatus() {
		return regAuthStatus;
	}



	/**
	 * @param regAuthStatus the regAuthStatus to set
	 */
	public void setRegAuthStatus(String regAuthStatus) {
		this.regAuthStatus = regAuthStatus;
	}



	/**
	 * @return the regRecordStatus
	 */
	public String getRegRecordStatus() {
		return regRecordStatus;
	}



	/**
	 * @param regRecordStatus the regRecordStatus to set
	 */
	public void setRegRecordStatus(String regRecordStatus) {
		this.regRecordStatus = regRecordStatus;
	}



	/**
	 * @return the regMakerRemarks
	 */
	public String getRegMakerRemarks() {
		return regMakerRemarks;
	}



	/**
	 * @param regMakerRemarks the regMakerRemarks to set
	 */
	public void setRegMakerRemarks(String regMakerRemarks) {
		this.regMakerRemarks = regMakerRemarks;
	}



	/**
	 * @return the regCheckerRemarks
	 */
	public String getRegCheckerRemarks() {
		return regCheckerRemarks;
	}



	/**
	 * @param regCheckerRemarks the regCheckerRemarks to set
	 */
	public void setRegCheckerRemarks(String regCheckerRemarks) {
		this.regCheckerRemarks = regCheckerRemarks;
	}



	/**
	 * @return the txnAuthStatus
	 */
	public String getTxnAuthStatus() {
		return txnAuthStatus;
	}



	/**
	 * @param txnAuthStatus the txnAuthStatus to set
	 */
	public void setTxnAuthStatus(String txnAuthStatus) {
		this.txnAuthStatus = txnAuthStatus;
	}



	/**
	 * @return the txnRecordStatus
	 */
	public String getTxnRecordStatus() {
		return txnRecordStatus;
	}



	/**
	 * @param txnRecordStatus the txnRecordStatus to set
	 */
	public void setTxnRecordStatus(String txnRecordStatus) {
		this.txnRecordStatus = txnRecordStatus;
	}



	/**
	 * @return the txnMakerRemarks
	 */
	public String getTxnMakerRemarks() {
		return txnMakerRemarks;
	}



	/**
	 * @param txnMakerRemarks the txnMakerRemarks to set
	 */
	public void setTxnMakerRemarks(String txnMakerRemarks) {
		this.txnMakerRemarks = txnMakerRemarks;
	}



	/**
	 * @return the txnCheckerRemarks
	 */
	public String getTxnCheckerRemarks() {
		return txnCheckerRemarks;
	}



	/**
	 * @param txnCheckerRemarks the txnCheckerRemarks to set
	 */
	public void setTxnCheckerRemarks(String txnCheckerRemarks) {
		this.txnCheckerRemarks = txnCheckerRemarks;
	}



	/**
	 * @return the theme
	 */
	public String getTheme() {
		return theme;
	}



	/**
	 * @param theme the theme to set
	 */
	public void setTheme(String theme) {
		this.theme = theme;
	}



	/**
	 * @return the language
	 */
	public String getLanguage() {
		return language;
	}



	/**
	 * @param language the language to set
	 */
	public void setLanguage(String language) {
		this.language = language;
	}



	/**
	 * @return the ssn
	 */
	public String getSsn() {
		return ssn;
	}



	/**
	 * @param ssn the ssn to set
	 */
	public void setSsn(String ssn) {
		this.ssn = ssn;
	}



	/**
	 * @return the txnBounced
	 */
	public String getTxnBounced() {
		return txnBounced;
	}



	/**
	 * @param txnBounced the txnBounced to set
	 */
	public void setTxnBounced(String txnBounced) {
		this.txnBounced = txnBounced;
	}
	
	/**
	 * @return the sin
	 */
	public String getSin() {
		return sin;
	}



	/**
	 * @param sin the sin to set
	 */
	public void setSin(String sin) {
		this.sin = sin;
	}
	
	
	
	/**
	 * @return the uniqueIdentifierType
	 */
	public String getUniqueIdentifierType() {
		return uniqueIdentifierType;
	}



	/**
	 * @param uniqueIdentifierType the uniqueIdentifierType to set
	 */
	public void setUniqueIdentifierType(String uniqueIdentifierType) {
		this.uniqueIdentifierType = uniqueIdentifierType;
	}



	/**
	 * @return the uniqueIdentifierValue
	 */
	public String getUniqueIdentifierValue() {
		return uniqueIdentifierValue;
	}



	/**
	 * @param uniqueIdentifierValue the uniqueIdentifierValue to set
	 */
	public void setUniqueIdentifierValue(String uniqueIdentifierValue) {
		this.uniqueIdentifierValue = uniqueIdentifierValue;
	}



	/**
	 * @return the pageReferer
	 */
	public String getPageReferer() {
		return pageReferer;
	}



	/**
	 * @param pageReferer the pageReferer to set
	 */
	public void setPageReferer(String pageReferer) {
		this.pageReferer = pageReferer;
	}



	/**
	 * @return the recvCountryCode
	 */
	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	/**
	 * @param recvCountryCode the recvCountryCode to set
	 */
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	
	public String getUserRefNo() {
		return userRefNo;
	}

	public void setUserRefNo(String userRefNo) {
		this.userRefNo = userRefNo;
	}

	
	public String getEntityId() {
		return entityId;
	}

	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}

	public String getBranchId() {
		return branchId;
	}

	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}

	public String getSendCategoryId() {
		return sendCategoryId;
	}

	public void setSendCategoryId(String sendCategoryId) {
		this.sendCategoryId = sendCategoryId;
	}

	public String getSendCategoryName() {
		return sendCategoryName;
	}

	public void setSendCategoryName(String sendCategoryName) {
		this.sendCategoryName = sendCategoryName;
	}

	public String getMarketingCommunication() {
		return marketingCommunication;
	}

	public void setMarketingCommunication(String marketingCommunication) {
		this.marketingCommunication = marketingCommunication;
	}
	
	public String getChannelId() {
		return channelId;
	}

	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	
	public String getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}

	public String getReportsTo() {
		return reportsTo;
	}

	public void setReportsTo(String reportsTo) {
		this.reportsTo = reportsTo;
	}

	public String getLeadId() {
		return leadId;
	}

	public void setLeadId(String leadId) {
		this.leadId = leadId;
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
	
	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	public String getTimeZone() {
		return timeZone;
	}

	public String getTimeZone_tz() {
		return timeZone_tz;
	}

	public void setTimeZone_tz(String timeZone_tz) {
		this.timeZone_tz = timeZone_tz;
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
	
	public String getOperation() {
		return null == operation ? "" : operation;	
	}
	
	public void setOperation(String operation) {
		this.operation  = operation;
	}
	
	public void setUAMRefId(String uamUserRefNo) {
		this.uamUserRefNo = uamUserRefNo;
	}
	
	public String getUAMRefId() {
		return uamUserRefNo;
	}
	
	public String getMobileVerifiedFlag() {
		return mobileVerifiedFlag;
	}

	public void setMobileVerifiedFlag(String mobileVerifiedFlag) {
		this.mobileVerifiedFlag = mobileVerifiedFlag;
	}

	public String getEmailVerifiedFlag() {
		return emailVerifiedFlag;
	}

	public void setEmailVerifiedFlag(String emailVerifiedFlag) {
		this.emailVerifiedFlag = emailVerifiedFlag;
	}
	
	public String getIsIWorksCustomer() {
		return isIWorksCustomer;
	}

	public void setIsIWorksCustomer(String isIWorksCustomer) {
		this.isIWorksCustomer = isIWorksCustomer;
	}
	
	
	public String getIsVip() {
		return isVip;
	}

	public void setIsVip(String isVip) {
		this.isVip = isVip;
	}
	
	public String getCustType() {
		return custType;
	}

	public void setCustType(String custType) {
		this.custType = custType;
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
	
	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	
	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getCitizenship() {
		return citizenship;
	}

	public void setCitizenship(String citizenship) {
		this.citizenship = citizenship;
	}

	public String getDepartmentCode() {
		return departmentCode;
	}

	public void setDepartmentCode(String departmentCode) {
		this.departmentCode = departmentCode;
	}

	public String getEmployeeCode() {
		return employeeCode;
	}

	public void setEmployeeCode(String employeeCode) {
		this.employeeCode = employeeCode;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	public String getBranchCode() {
		return branchCode;
	}

	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}

	public String getTnc() {
		return tnc;
	}

	public void setTnc(String tnc) {
		this.tnc = tnc;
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
	
	public String getVerbiageRemark() {
		return verbiageRemark;
	}
	public void setVerbiageRemark(String verbiageRemark) {
		this.verbiageRemark = verbiageRemark;
	}
	/**
	 * This method will reset all the fields in the data object
	 */
	public void resetRGUserDataObj()
	{
		 loggedInGroupId = null;
		 loggedInEmailId = null;
		 hostAddress = null;
		 groupId = null;
		 roleId = null;
		 roleType = null;
		 loginId = null;
		 password = null;
		 emailId = null;
		 alternateEmailId = null;
		 firstName = null;
		 middleName = null;
		 lastName = null;
		 gender = null;
		 dob = null;
		 telNo = null;
		 fax = null;
		 mobile = null;
		 address1 = null;
		 address2 = null;
		 address3 = null;
		 street = null;
		 city = null;
		 countryCode = null;
		 state = null;
		 zip = null;
		 education = null;
		 industry = null;
		 income = null;
		 marketingRef = null;
		 periodicUpdates = null;

		 tnc = null;
		 consentPrimary = null;
	
		 passportNo = null;
		 passportIssuePlace = null;
		 passportExpiryDt = null;
		 passportNationality = null;
		 mrzNo = null;
		 passportPersonalNo = null;
		 drivingLicenseNo = null;
	
		 address4 = null;
		 address5 = null;
		 
		 sendCategoryId = null;
		 sendCategoryName = null;
		 marketingCommunication = null;
		 nin = null;
		 sin = null;
		 leadId = null;
		 
		 recvCountryCode = null;
		 userRefNo = null;
		 	 
		 smsFlag = "S";
		 recvAddFlag = "Y";
		 accAddFlag = "Y";    		
		 txnBlockFlag = "N";		
		 regAuthStatus = "A";		
		 regRecordStatus = "U";  
		 regMakerRemarks = ""; 
		 regCheckerRemarks = "";
		 txnAuthStatus = "A";   
		 txnRecordStatus = "U";  
		 txnMakerRemarks = "";  
		 txnCheckerRemarks = "";
		 theme = "Default";
		 language = "en";
		 timeZone = "+05:30";
		 timeZone_tz = "India Standard Time";
		 
		 ssn = "";
		 txnBounced = "0";
		 
		 entityId = null;
		 branchId = null;
		 employeeId = null;
		 reportsTo = null;
		 
		 utm_source = null;
		 utm_campaign = null;
		 utm_medium = null;
		 utm_content = null;
		 utm_term = null;
		 utm_adgroup = null;
		 operation = null;
		 uamUserRefNo = null;
		 
		 qryMap = new LinkedHashMap<String,ArrayList>();
		 
		 channelId = null;
		 
		 deviceId = null;
		 deviceModel = null;
		 osType = null;
		 osVersion = null;
		 appVersion = null;		 

		emailVerifiedFlag = null;
		mobileVerifiedFlag = null;
		isIWorksCustomer = null;
		isVip = null;
		custType = null;
		loyaltyNo  = null;
		glNo = null;
		isMinor = null;
		parentName = null;
		parentIdType = null;
		parentIdNumber = null;
		firstNameOthLang = null;
		middleNameOthLang = null;
		lastNameOthLang = null;
		buisnessName = null;
		economicActivity = null;
		parentCompanyId = null;
		mangerFirstName = null;
		mangerMiddleName = null;
		mangerLastName = null;
		rmId = null;
		rmEmailId = null;
		rmMobileNo = null;
		comments = null;
		sharePercent = null;
		companyId = null; 
		nationality = null;
		roleName = null;
		citizenship = null;
		cifNo = null;
		agentId = null;
		twoFactoForLogin=null;
		refCode=null;
		
		companyType= null;
		companyBankName= null;
		companyUserAddress= null;
		companyUserCountryofBirth= null;
		companyUserPEPStatus= null;

		OwnerUserAddress= null;
		OwnerUserCountryofBirth= null;
		OwnerUserPEPStatus= null;


		authSignatoryAddress= null;
		authSignatoryCountryofBirth= null;
		authSignatoryPEPStatus= null;
		

		 userType= null;
		 OwnerIsActive= null;
		 companyUserIsActive= null;
		 AuthIsActive= null;
		 sourceType= null;
		 verbiageRemark = null;
				
	}

	@Override
	public String toString() {
		return "RGUserDataObj [loggedInGroupId=" + loggedInGroupId + ", loggedInEmailId=" + loggedInEmailId
				+ ", hostAddress=" + hostAddress + ", groupId=" + groupId + ", roleId=" + roleId + ", roleType="
				+ roleType + ", loginId=" + loginId + ", password=" + password + ", emailId=" + emailId
				+ ", alternateEmailId=" + alternateEmailId + ", firstName=" + firstName + ", middleName=" + middleName
				+ ", lastName=" + lastName + ", gender=" + gender + ", dob=" + dob + ", telNo=" + telNo + ", fax=" + fax
				+ ", mobile=" + mobile + ", address1=" + address1 + ", address2=" + address2 + ", address3=" + address3
				+ ", street=" + street + ", city=" + city + ", countryCode=" + countryCode + ", state=" + state
				+ ", zip=" + zip + ", education=" + education + ", industry=" + industry + ", income=" + income
				+ ", marketingRef=" + marketingRef + ", periodicUpdates=" + periodicUpdates + ", tnc=" + tnc
				+ ", consentPrimary=" + consentPrimary + ", passportNo=" + passportNo + ", passportIssuePlace="
				+ passportIssuePlace + ", passportExpiryDt=" + passportExpiryDt + ", passportNationality="
				+ passportNationality + ", mrzNo=" + mrzNo + ", passportPersonalNo=" + passportPersonalNo
				+ ", drivingLicenseNo=" + drivingLicenseNo + ", address4=" + address4 + ", address5=" + address5
				+ ", nin=" + nin + ", sin=" + sin + ", smsFlag=" + smsFlag + ", recvAddFlag=" + recvAddFlag
				+ ", accAddFlag=" + accAddFlag + ", txnBlockFlag=" + txnBlockFlag + ", regAuthStatus=" + regAuthStatus
				+ ", regRecordStatus=" + regRecordStatus + ", regMakerRemarks=" + regMakerRemarks
				+ ", regCheckerRemarks=" + regCheckerRemarks + ", txnAuthStatus=" + txnAuthStatus + ", txnRecordStatus="
				+ txnRecordStatus + ", txnMakerRemarks=" + txnMakerRemarks + ", txnCheckerRemarks=" + txnCheckerRemarks
				+ ", theme=" + theme + ", language=" + language + ", timeZone=" + timeZone + ", timeZone_tz="
				+ timeZone_tz + ", ssn=" + ssn + ", txnBounced=" + txnBounced + ", uniqueIdentifierType="
				+ uniqueIdentifierType + ", uniqueIdentifierValue=" + uniqueIdentifierValue + ", pageReferer="
				+ pageReferer + ", recvCountryCode=" + recvCountryCode + ", userRefNo=" + userRefNo + ", channelId="
				+ channelId + ", utm_source=" + utm_source + ", utm_campaign=" + utm_campaign + ", utm_medium="
				+ utm_medium + ", utm_content=" + utm_content + ", utm_term=" + utm_term + ", utm_adgroup="
				+ utm_adgroup + ", deviceId=" + deviceId + ", deviceModel=" + deviceModel + ", osType=" + osType
				+ ", osVersion=" + osVersion + ", appVersion=" + appVersion + ", entityId=" + entityId + ", branchId="
				+ branchId + ", employeeId=" + employeeId + ", reportsTo=" + reportsTo + ", sendCategoryId="
				+ sendCategoryId + ", sendCategoryName=" + sendCategoryName + ", marketingCommunication="
				+ marketingCommunication + ", leadId=" + leadId + ", designation=" + designation + ", business="
				+ business + ", occupation=" + occupation + ", companyName=" + companyName + ", placeOfBirth="
				+ placeOfBirth + ", department=" + department + ", departmentCode=" + departmentCode + ", employeeCode="
				+ employeeCode + ", branchName=" + branchName + ", branchCode=" + branchCode + ", mobileVerifiedFlag="
				+ mobileVerifiedFlag + ", emailVerifiedFlag=" + emailVerifiedFlag + ", isIWorksCustomer="
				+ isIWorksCustomer + ", isVip=" + isVip + ", custType=" + custType + ", loyaltyNo=" + loyaltyNo
				+ ", glNo=" + glNo + ", isMinor=" + isMinor + ", parentName=" + parentName + ", parentIdType="
				+ parentIdType + ", parentIdNumber=" + parentIdNumber + ", firstNameOthLang=" + firstNameOthLang
				+ ", middleNameOthLang=" + middleNameOthLang + ", lastNameOthLang=" + lastNameOthLang
				+ ", buisnessName=" + buisnessName + ", economicActivity=" + economicActivity + ", parentCompanyId="
				+ parentCompanyId + ", mangerFirstName=" + mangerFirstName + ", mangerMiddleName=" + mangerMiddleName
				+ ", mangerLastName=" + mangerLastName + ", rmId=" + rmId + ", rmEmailId=" + rmEmailId + ", rmMobileNo="
				+ rmMobileNo + ", comments=" + comments + ", sharePercent=" + sharePercent + ", companyId=" + companyId
				+ ", nationality=" + nationality + ", roleName=" + roleName + ", citizenship=" + citizenship
				+ ", cifNo=" + cifNo + ", agentId=" + agentId + ", createdBy=" + createdBy + ", updateBy=" + updateBy
				+ ", createdDate=" + createdDate + ", refCode=" + refCode + ", verbiageRemark=" + verbiageRemark
				+ ", qryMap=" + qryMap + ", operation=" + operation + ", uamUserRefNo=" + uamUserRefNo
				+ ", registrationCode=" + registrationCode + ", salutation=" + salutation + ", twoFactoForLogin="
				+ twoFactoForLogin + ", companyType=" + companyType + ", companyBankName=" + companyBankName
				+ ", companyUserAddress=" + companyUserAddress + ", companyUserCountryofBirth="
				+ companyUserCountryofBirth + ", companyUserPEPStatus=" + companyUserPEPStatus + ", OwnerUserAddress="
				+ OwnerUserAddress + ", OwnerUserCountryofBirth=" + OwnerUserCountryofBirth + ", OwnerUserPEPStatus="
				+ OwnerUserPEPStatus + ", authSignatoryAddress=" + authSignatoryAddress
				+ ", authSignatoryCountryofBirth=" + authSignatoryCountryofBirth + ", authSignatoryPEPStatus="
				+ authSignatoryPEPStatus + ", userType=" + userType + ", OwnerIsActive=" + OwnerIsActive
				+ ", companyUserIsActive=" + companyUserIsActive + ", AuthIsActive=" + AuthIsActive
				+ ", expectedTxnInMonth=" + expectedTxnInMonth + ", expectedPerTxnAmount=" + expectedPerTxnAmount
				+ ", sourceType=" + sourceType + ", corpLocation=" + corpLocation + ", idType=" + idType + ", idNumber="
				+ idNumber + ", idIssueDate=" + idIssueDate + ", idExpiryDate=" + idExpiryDate + ", placeOfIssue="
				+ placeOfIssue + ", profession=" + profession + ", pepStatus=" + pepStatus + ", residentialStatus="
				+ residentialStatus + "]";
	}

	
	
	
	 
	
}

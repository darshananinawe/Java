package com.api.remitGuru.webapi.entity;

public class CorpUserStatusRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String status;
	private String sendCountry;
	private String firstName;
	private String middleName;
	private String lastName;
	private String emailId;
	private String mobilePhoneCode;
	private String mobileNo;
	private String companyName;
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
	private String marketingRef;
	private String marketingCommunication;
	private String glAccountNo;
	private String sendCategoryId;
	private String nationality ;
	private String sharePercentage;
	private String dob;
	private String operationType;
	private String companyId;
	private String state;
	private String city;
	private String address1;
	private String address2;
	private String zip;
	private String telNo;
	private String userRefIdInfo;
	
	private String ownerUserAddress;
	private String ownerUserCountryofBirth;
	private String ownerUserPEPStatus;
	private String userType;
	private String ownerIsActive;		
	
	private String representativeAddress;
	private String representativeCountryofBirth;
	private String representativePEPStatus;	
 	private String representativeIsActive; 	
 	
 	
	private String authSignatoryAddress;
	private String authSignatoryCountryofBirth;
	private String authSignatoryPEPStatus;	
 	private String authSignatoryIsActive;
 	
 	private String parentName;

 	
 	private String companyType ;
	private String companyBankName ;
	private String companyUserAddress;
	private String companyUserCountryofBirth ;
	private String companyUserPEPStatus ;
	private String expectedTxnInMonth;
	private String expectedPerTxnAmount;
	private String companyUserIsActive ;
	private String companyUsereEtablishmentDate ;
	private String corpLocation ;
	private String agentId;
	private String sourceType;
	
	
	public String getSourceType() {
		return sourceType;
	}
	public void setSourceType(String sourceType) {
		this.sourceType = sourceType;
	}
	public String getAgentId() {
		return agentId;
	}
	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}
	public String getUserRefIdInfo() {
		return userRefIdInfo;
	}
	public void setUserRefIdInfo(String userRefIdInfo) {
		this.userRefIdInfo = userRefIdInfo;
	}
	public String getCorpLocation() {
		return corpLocation;
	}
	public void setCorpLocation(String corpLocation) {
		this.corpLocation = corpLocation;
	}
	public String getCompanyUsereEtablishmentDate() {
		return companyUsereEtablishmentDate;
	}
	public void setCompanyUsereEtablishmentDate(String companyUsereEtablishmentDate) {
		this.companyUsereEtablishmentDate = companyUsereEtablishmentDate;
	}
	public String getCompanyUserIsActive() {
		return companyUserIsActive;
	}
	public void setCompanyUserIsActive(String companyUserIsActive) {
		this.companyUserIsActive = companyUserIsActive;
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
	public String getParentName() {
		return parentName;
	}
	public void setParentName(String parentName) {
		this.parentName = parentName;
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
	public String getZip() {
		return zip;
	}
	public void setZip(String zip) {
		this.zip = zip;
	}
	public String getTelNo() {
		return telNo;
	}
	public void setTelNo(String telNo) {
		this.telNo = telNo;
	}
	public String getOperationType() {
		return operationType;
	}
	public void setOperationType(String operationType) {
		this.operationType = operationType;
	}
	public String getSharePercentage() {
		return sharePercentage;
	}
	public void setSharePercentage(String sharePercentage) {
		this.sharePercentage = sharePercentage;
	}
	public String getDob() {
		return dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
	}
	public String getNationality() {
		return nationality;
	}
	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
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
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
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
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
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
	public String getMarketingRef() {
		return marketingRef;
	}
	public void setMarketingRef(String marketingRef) {
		this.marketingRef = marketingRef;
	}
	public String getMarketingCommunication() {
		return marketingCommunication;
	}
	public void setMarketingCommunication(String marketingCommunication) {
		this.marketingCommunication = marketingCommunication;
	}
	public String getGlAccountNo() {
		return glAccountNo;
	}
	public void setGlAccountNo(String glAccountNo) {
		this.glAccountNo = glAccountNo;
	}
	public String getSendCategoryId() {
		return sendCategoryId;
	}
	public void setSendCategoryId(String sendCategoryId) {
		this.sendCategoryId = sendCategoryId;
	}	
	public String getCompanyId() {
		return companyId;
	}
	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}
	
	
	
	public String getOwnerUserAddress() {
		return ownerUserAddress;
	}
	public void setOwnerUserAddress(String ownerUserAddress) {
		this.ownerUserAddress = ownerUserAddress;
	}
	public String getOwnerUserCountryofBirth() {
		return ownerUserCountryofBirth;
	}
	public void setOwnerUserCountryofBirth(String ownerUserCountryofBirth) {
		this.ownerUserCountryofBirth = ownerUserCountryofBirth;
	}
	public String getOwnerUserPEPStatus() {
		return ownerUserPEPStatus;
	}
	public void setOwnerUserPEPStatus(String ownerUserPEPStatus) {
		this.ownerUserPEPStatus = ownerUserPEPStatus;
	}
	public String getUserType() {
		return userType;
	}
	public void setUserType(String userType) {
		this.userType = userType;
	}
	public String getOwnerIsActive() {
		return ownerIsActive;
	}
	public void setOwnerIsActive(String ownerIsActive) {
		this.ownerIsActive = ownerIsActive;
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
	@Override
	public String toString() {
		return "CorpUserStatusRequestDTO [loginId=" + loginId + ", status=" + status + ", sendCountry=" + sendCountry
				+ ", firstName=" + firstName + ", middleName=" + middleName + ", lastName=" + lastName + ", emailId="
				+ emailId + ", mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo + ", companyName="
				+ companyName + ", buisnessName=" + buisnessName + ", economicActivity=" + economicActivity
				+ ", parentCompanyId=" + parentCompanyId + ", mangerFirstName=" + mangerFirstName
				+ ", mangerMiddleName=" + mangerMiddleName + ", mangerLastName=" + mangerLastName + ", rmId=" + rmId
				+ ", rmEmailId=" + rmEmailId + ", rmMobileNo=" + rmMobileNo + ", comments=" + comments
				+ ", marketingRef=" + marketingRef + ", marketingCommunication=" + marketingCommunication
				+ ", glAccountNo=" + glAccountNo + ", sendCategoryId=" + sendCategoryId + ", nationality=" + nationality
				+ ", sharePercentage=" + sharePercentage + ", dob=" + dob + ", operationType=" + operationType
				+ ", companyId=" + companyId + ", state=" + state + ", city=" + city + ", address1=" + address1
				+ ", address2=" + address2 + ", zip=" + zip + ", telNo=" + telNo + ", ownerUserAddress="
				+ ownerUserAddress + ", ownerUserCountryofBirth=" + ownerUserCountryofBirth + ", ownerUserPEPStatus="
				+ ownerUserPEPStatus + ", userType=" + userType + ", ownerIsActive=" + ownerIsActive
				+ ", representativeAddress=" + representativeAddress + ", representativeCountryofBirth="
				+ representativeCountryofBirth + ", representativePEPStatus=" + representativePEPStatus
				+ ", representativeIsActive=" + representativeIsActive + ", authSignatoryAddress="
				+ authSignatoryAddress + ", authSignatoryCountryofBirth=" + authSignatoryCountryofBirth
				+ ", authSignatoryPEPStatus=" + authSignatoryPEPStatus + ", authSignatoryIsActive="
				+ authSignatoryIsActive + ", parentName=" + parentName + ", companyType=" + companyType
				+ ", companyBankName=" + companyBankName + ", companyUserAddress=" + companyUserAddress
				+ ", companyUserCountryofBirth=" + companyUserCountryofBirth + ", companyUserPEPStatus="
				+ companyUserPEPStatus + ", expectedTxnInMonth=" + expectedTxnInMonth + ", expectedPerTxnAmount="
				+ expectedPerTxnAmount + ", companyUserIsActive=" + companyUserIsActive
				+ ", companyUsereEtablishmentDate=" + companyUsereEtablishmentDate + ", corpLocation=" + corpLocation
				 + ", userRefIdInfo=" + userRefIdInfo + ", agentId=" + agentId+ ", sourceType=" + sourceType
				+ "]";
	}
	 
	
}

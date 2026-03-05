package com.api.remitGuru.webapi.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

public class LoginResponseDTO extends RemitAPIResponseDTO {

	private String userId;
	private String ulId;
	private String isVerified;
	private String forceChangePassword;

	private String firstName;
	private String middleName;
	private String lastName;
	private String lastLoginTime;
	private String lastLoginTimeIST;
	private String lastLoginIP;
	private String regCountryCode;
	private String marketingRef;
	private String theme;
	private String language;
	private String timeZone;
	private String recvCountry;
	private String brtoken;	
	private String agencyId;
	private String branchId;

	private String isCaptchaRequired;
 
	
	public String getIsCaptchaRequired() {
		return isCaptchaRequired;
	}

	public void setIsCaptchaRequired(String isCaptchaRequired) {
		this.isCaptchaRequired = isCaptchaRequired;
	}

	public String getBrtoken() {
		return brtoken;
	}

	public void setBrtoken(String brtoken) {
		this.brtoken = brtoken;
	}

	@JsonInclude(value = Include.NON_EMPTY)
	private String sendCountry;
	@JsonInclude(value = Include.NON_EMPTY)
	private String loginId;
	@JsonInclude(value = Include.NON_EMPTY)
	private String emailId;
	@JsonInclude(value = Include.NON_EMPTY)
	private String dob;
	@JsonInclude(value = Include.NON_EMPTY)
	private String gender;
	@JsonInclude(value = Include.NON_EMPTY)
	private String mobilePhoneCode;
	@JsonInclude(value = Include.NON_EMPTY)
	private String mobileNo;
	@JsonInclude(value = Include.NON_EMPTY)
	private String password;
	@JsonInclude(value = Include.NON_EMPTY)
	private String telNo;
	@JsonInclude(value = Include.NON_EMPTY)
	private String altMobilePhoneCode;
	@JsonInclude(value = Include.NON_EMPTY)
	private String altMobileNo;
	@JsonInclude(value = Include.NON_EMPTY)
	private String address1;
	@JsonInclude(value = Include.NON_EMPTY)
	private String address2;
	@JsonInclude(value = Include.NON_EMPTY)
	private String state;
	@JsonInclude(value = Include.NON_EMPTY)
	private String city;
	@JsonInclude(value = Include.NON_EMPTY)
	private String zip;
	
	@JsonInclude(value = Include.NON_EMPTY)
	private String pageReferer;
	
	@JsonInclude(value = Include.NON_EMPTY)
	private String lpId;
	@JsonInclude(value = Include.NON_EMPTY)
	private String sameBankCust;
	@JsonInclude(value = Include.NON_EMPTY)
	private String bankCustID;
	@JsonInclude(value = Include.NON_EMPTY)
	private String accountNo;
	@JsonInclude(value = Include.NON_EMPTY)
	private String nationality;
	@JsonInclude(value = Include.NON_EMPTY)
	private String nextAction;
	@JsonInclude(value = Include.NON_EMPTY)
	private String verificationToken;
	
	@JsonInclude(value = Include.NON_EMPTY)
	private String merchantNickName;
	@JsonInclude(value = Include.NON_EMPTY)
	private String merchantName;
	
	private String ribLeadId;
	private String custType;
	
	public String getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}

	public String getBranchId() {
		return branchId;
	}

	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUlId() {
		return ulId;
	}

	public void setUlId(String ulId) {
		this.ulId = ulId;
	}

	public String getIsVerified() {
		return isVerified;
	}

	public void setIsVerified(String isVerified) {
		this.isVerified = isVerified;
	}

	public String getForceChangePassword() {
		return forceChangePassword;
	}

	public void setForceChangePassword(String forceChangePassword) {
		this.forceChangePassword = forceChangePassword;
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

	public String getLastLoginTime() {
		return lastLoginTime;
	}

	public void setLastLoginTime(String lastLoginTime) {
		this.lastLoginTime = lastLoginTime;
	}

	public String getLastLoginTimeIST() {
		return lastLoginTimeIST;
	}

	public void setLastLoginTimeIST(String lastLoginTimeIST) {
		this.lastLoginTimeIST = lastLoginTimeIST;
	}

	public String getLastLoginIP() {
		return lastLoginIP;
	}

	public void setLastLoginIP(String lastLoginIP) {
		this.lastLoginIP = lastLoginIP;
	}

	public String getRegCountryCode() {
		return regCountryCode;
	}

	public void setRegCountryCode(String regCountryCode) {
		this.regCountryCode = regCountryCode;
	}

	public String getMarketingRef() {
		return marketingRef;
	}

	public void setMarketingRef(String marketingRef) {
		this.marketingRef = marketingRef;
	}

	public String getTheme() {
		return theme;
	}

	public void setTheme(String theme) {
		this.theme = theme;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getTimeZone() {
		return timeZone;
	}

	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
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

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getTelNo() {
		return telNo;
	}

	public void setTelNo(String telNo) {
		this.telNo = telNo;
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

	public String getNextAction() {
		return nextAction;
	}

	public void setNextAction(String nextAction) {
		this.nextAction = nextAction;
	}

	public String getVerificationToken() {
		return verificationToken;
	}

	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}
	
	public String getMerchantNickName() {
		return merchantNickName;
	}

	public void setMerchantNickName(String merchantNickName) {
		this.merchantNickName = merchantNickName;
	}

	public String getMerchantName() {
		return merchantName;
	}

	public void setMerchantName(String merchantName) {
		this.merchantName = merchantName;
	}
	
	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	public String getRibLeadId() {
		return ribLeadId;
	}

	public void setRibLeadId(String ribLeadId) {
		this.ribLeadId = ribLeadId;
	}
	
	@Override
	public String toString() {
		return "LoginResponseDTO [userId=" + userId + ", ulId=" + ulId + ", isVerified=" + isVerified
				+ ", forceChangePassword=" + forceChangePassword + ", firstName=" + firstName + ", middleName="
				+ middleName + ", lastName=" + lastName + ", lastLoginTime=" + lastLoginTime + ", lastLoginTimeIST="
				+ lastLoginTimeIST + ", lastLoginIP=" + lastLoginIP + ", regCountryCode=" + regCountryCode
				+ ", marketingRef=" + marketingRef + ", theme=" + theme + ", language=" + language + ", timeZone="
				+ timeZone + ", recvCountry=" + recvCountry + ", brtoken=" + brtoken + ", agencyId=" + agencyId
				+ ", branchId=" + branchId + ", sendCountry=" + sendCountry + ", loginId=" + loginId + ", emailId="
				+ emailId + ", dob=" + dob + ", gender=" + gender + ", mobilePhoneCode=" + mobilePhoneCode
				+ ", mobileNo=" + mobileNo + ", password=" + password + ", telNo=" + telNo + ", altMobilePhoneCode="
				+ altMobilePhoneCode + ", altMobileNo=" + altMobileNo + ", address1=" + address1 + ", address2="
				+ address2 + ", state=" + state + ", city=" + city + ", zip=" + zip + ", pageReferer=" + pageReferer
				+ ", lpId=" + lpId + ", custType=" + custType + ", sameBankCust=" + sameBankCust + ", bankCustID="
				+ bankCustID + ", accountNo=" + accountNo + ", nationality=" + nationality + ", nextAction="
				+ nextAction + ", verificationToken=" + verificationToken + ", merchantNickName=" + merchantNickName
				+ ", merchantName=" + merchantName + ", ribLeadId=" + ribLeadId + ", isCaptchaRequired=" + isCaptchaRequired + "]";
	}

}

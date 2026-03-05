package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class VerificationDataObj implements java.io.Serializable {

	private String groupId = null;
	private String userId = null;
	private String loginId = null;
	private String emailId = null;
	private String firstName = null;
	private String middleName = null;
	private String lastName = null;
	private String dob = null;
	private String maritalStatus = null;
	private String subpremise = null;
	private String premise = null;
	private String substreet = null;
	private String street = null;
	private String sublocality = null;
	private String locality = null;
	private String postTown = null;
	private String region = null;
	private String pincode = null;
	private String state = null;
	private String countryCode = null;
	private String passportNo = null;
	private String passportIssuePlace = null;
	private String passportExpiryDt = null;
	private String nationality = null;
	private String mrzLine2 = null;
	private String passportPersonalNo = null;
	private String drivingLicenseNo = null;
	private String ssn = null;
	private String nin = null;
	private String sin = null;
	private String otherDetailsType = null;
	private String otherDetailsValue = null;
	private String income = null;
	private String daytimePhone = null;
	private String workTimePhone = null;
	private String mobile = null;
	private String profession = null;
	private String nameOfOrganisation = null;
	private String designation = null;
	private String otherSourceOfIncome = null;
	private String yearsInCurrentProfession = null;
	private String houseHoldIncome = null;
	private String amountOfIncome = null;
	private String reciever = null;
	private String realtionWithReceiver = null;
	private String amountToSend = null;
	private String purposeOfSending = null;
	private String sendModeCode = null;
	private String officeAddress1 = null;
	private String officeAddress2 = null;
	private String officeAddress3 = null;
	private String officeAddress4 = null;
	private String officeAddress5 = null;
	private String uniqueIdentifierType = null;
	private String uniqueIdentifierValue = null;
	private String callingdate = null;
	private String callingTime = null;
	private String callingTime1 = null;
	private String createdBy = null;
	private String updatedBy = null;
	private String roleId = null;
	private String sendCountryCode = null;
	private String sendCurrencyCode = null;
	private String recvCountryCode = null;
	private String recvCurrencyCode = null;
	private String programCode = null;
	private String otherDetails = null;
	private String verificationFormFlag = null;
	private String senderCallingDate = null;
	private String senderTimeFrom = null;
	private String senderTimeFrom1 = null;
	private String senderTimeZone = null;
	private String isQuickReg = null;
	private String regRecordStatus = null;
	private String partner = null;
	
	LinkedHashMap<String,ArrayList> qryMap = new LinkedHashMap<String,ArrayList>();
	
	public LinkedHashMap<String, ArrayList> getQryMap() {
		return qryMap;
	}

	public void setQryMap(LinkedHashMap<String, ArrayList> qryMap) {
		this.qryMap = qryMap;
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
	 * @return the userId
	 */
	public String getUserId() {
		return userId;
	}
	/**
	 * @param userId the userId to set
	 */
	public void setUserId(String userId) {
		this.userId = userId;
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
	 * @return the maritalStatus
	 */
	public String getMaritalStatus() {
		return maritalStatus;
	}
	/**
	 * @param maritalStatus the maritalStatus to set
	 */
	public void setMaritalStatus(String maritalStatus) {
		this.maritalStatus = maritalStatus;
	}
	/**
	 * @return the subpremise
	 */
	public String getSubpremise() {
		return subpremise;
	}
	/**
	 * @param subpremise the subpremise to set
	 */
	public void setSubpremise(String subpremise) {
		this.subpremise = subpremise;
	}
	/**
	 * @return the premise
	 */
	public String getPremise() {
		return premise;
	}
	/**
	 * @param premise the premise to set
	 */
	public void setPremise(String premise) {
		this.premise = premise;
	}
	/**
	 * @return the substreet
	 */
	public String getSubstreet() {
		return substreet;
	}
	/**
	 * @param substreet the substreet to set
	 */
	public void setSubstreet(String substreet) {
		this.substreet = substreet;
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
	 * @return the sublocality
	 */
	public String getSublocality() {
		return sublocality;
	}
	
	/**
	 * @param sublocality the sublocality to set
	 */
	public void setSublocality(String sublocality) {
		this.sublocality = sublocality;
	}
	/**
	 * @return the locality
	 */
	public String getLocality() {
		return locality;
	}
	/**
	 * @param locality the locality to set
	 */
	public void setLocality(String locality) {
		this.locality = locality;
	}
	/**
	 * @return the postTown
	 */
	public String getPostTown() {
		return postTown;
	}
	/**
	 * @param postTown the postTown to set
	 */
	public void setPostTown(String postTown) {
		this.postTown = postTown;
	}
	/**
	 * @return the region
	 */
	public String getRegion() {
		return region;
	}
	/**
	 * @param region the region to set
	 */
	public void setRegion(String region) {
		this.region = region;
	}
	/**
	 * @return the pincode
	 */
	public String getPincode() {
		return pincode;
	}
	/**
	 * @param pincode the pincode to set
	 */
	public void setPincode(String pincode) {
		this.pincode = pincode;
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
	 * @return the nationality
	 */
	public String getNationality() {
		return nationality;
	}
	/**
	 * @param nationality the nationality to set
	 */
	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	/**
	 * @return the mrzLine2
	 */
	public String getMrzLine2() {
		return mrzLine2;
	}
	/**
	 * @param mrzLine2 the mrzLine2 to set
	 */
	public void setMrzLine2(String mrzLine2) {
		this.mrzLine2 = mrzLine2;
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
	 * @return the otherDetailsType
	 */
	public String getOtherDetailsType() {
		return otherDetailsType;
	}
	/**
	 * @param otherDetailsType the otherDetailsType to set
	 */
	public void setOtherDetailsType(String otherDetailsType) {
		this.otherDetailsType = otherDetailsType;
	}
	/**
	 * @return the otherDetailsValue
	 */
	public String getOtherDetailsValue() {
		return otherDetailsValue;
	}
	/**
	 * @param otherDetailsValue the otherDetailsValue to set
	 */
	public void setOtherDetailsValue(String otherDetailsValue) {
		this.otherDetailsValue = otherDetailsValue;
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
	 * @return the daytimePhone
	 */
	public String getDaytimePhone() {
		return daytimePhone;
	}
	/**
	 * @param daytimePhone the daytimePhone to set
	 */
	public void setDaytimePhone(String daytimePhone) {
		this.daytimePhone = daytimePhone;
	}
	/**
	 * @return the workTimePhone
	 */
	public String getWorkTimePhone() {
		return workTimePhone;
	}
	/**
	 * @param workTimePhone the workTimePhone to set
	 */
	public void setWorkTimePhone(String workTimePhone) {
		this.workTimePhone = workTimePhone;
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
	 * @return the profession
	 */
	public String getProfession() {
		return profession;
	}
	/**
	 * @param profession the profession to set
	 */
	public void setProfession(String profession) {
		this.profession = profession;
	}
	/**
	 * @return the nameOfOrganisation
	 */
	public String getNameOfOrganisation() {
		return nameOfOrganisation;
	}
	/**
	 * @param nameOfOrganisation the nameOfOrganisation to set
	 */
	public void setNameOfOrganisation(String nameOfOrganisation) {
		this.nameOfOrganisation = nameOfOrganisation;
	}
	/**
	 * @return the designation
	 */
	public String getDesignation() {
		return designation;
	}
	/**
	 * @param designation the designation to set
	 */
	public void setDesignation(String designation) {
		this.designation = designation;
	}
	/**
	 * @return the otherSourceOfIncome
	 */
	public String getOtherSourceOfIncome() {
		return otherSourceOfIncome;
	}
	/**
	 * @param otherSourceOfIncome the otherSourceOfIncome to set
	 */
	public void setOtherSourceOfIncome(String otherSourceOfIncome) {
		this.otherSourceOfIncome = otherSourceOfIncome;
	}
	/**
	 * @return the yearsInCurrentProfession
	 */
	public String getYearsInCurrentProfession() {
		return yearsInCurrentProfession;
	}
	/**
	 * @param yearsInCurrentProfession the yearsInCurrentProfession to set
	 */
	public void setYearsInCurrentProfession(String yearsInCurrentProfession) {
		this.yearsInCurrentProfession = yearsInCurrentProfession;
	}
	/**
	 * @return the houseHoldIncome
	 */
	public String getHouseHoldIncome() {
		return houseHoldIncome;
	}
	/**
	 * @param houseHoldIncome the houseHoldIncome to set
	 */
	public void setHouseHoldIncome(String houseHoldIncome) {
		this.houseHoldIncome = houseHoldIncome;
	}
	/**
	 * @return the amountOfIncome
	 */
	public String getAmountOfIncome() {
		return amountOfIncome;
	}
	/**
	 * @param amountOfIncome the amountOfIncome to set
	 */
	public void setAmountOfIncome(String amountOfIncome) {
		this.amountOfIncome = amountOfIncome;
	}
	/**
	 * @return the reciever
	 */
	public String getReciever() {
		return reciever;
	}
	/**
	 * @param reciever the reciever to set
	 */
	public void setReciever(String reciever) {
		this.reciever = reciever;
	}
	/**
	 * @return the realtionWithReceiver
	 */
	public String getRealtionWithReceiver() {
		return realtionWithReceiver;
	}
	/**
	 * @param realtionWithReceiver the realtionWithReceiver to set
	 */
	public void setRealtionWithReceiver(String realtionWithReceiver) {
		this.realtionWithReceiver = realtionWithReceiver;
	}
	/**
	 * @return the amountToSend
	 */
	public String getAmountToSend() {
		return amountToSend;
	}
	/**
	 * @param amountToSend the amountToSend to set
	 */
	public void setAmountToSend(String amountToSend) {
		this.amountToSend = amountToSend;
	}
	/**
	 * @return the purposeOfSending
	 */
	public String getPurposeOfSending() {
		return purposeOfSending;
	}
	/**
	 * @param purposeOfSending the purposeOfSending to set
	 */
	public void setPurposeOfSending(String purposeOfSending) {
		this.purposeOfSending = purposeOfSending;
	}
	/**
	 * @return the sendModeCode
	 */
	public String getSendModeCode() {
		return sendModeCode;
	}
	/**
	 * @param sendModeCode the sendModeCode to set
	 */
	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}
	/**
	 * @return the officeAddress1
	 */
	public String getOfficeAddress1() {
		return officeAddress1;
	}
	/**
	 * @param officeAddress1 the officeAddress1 to set
	 */
	public void setOfficeAddress1(String officeAddress1) {
		this.officeAddress1 = officeAddress1;
	}
	/**
	 * @return the officeAddress2
	 */
	public String getOfficeAddress2() {
		return officeAddress2;
	}
	/**
	 * @param officeAddress2 the officeAddress2 to set
	 */
	public void setOfficeAddress2(String officeAddress2) {
		this.officeAddress2 = officeAddress2;
	}
	/**
	 * @return the officeAddress3
	 */
	public String getOfficeAddress3() {
		return officeAddress3;
	}
	/**
	 * @param officeAddress3 the officeAddress3 to set
	 */
	public void setOfficeAddress3(String officeAddress3) {
		this.officeAddress3 = officeAddress3;
	}
	/**
	 * @return the officeAddress4
	 */
	public String getOfficeAddress4() {
		return officeAddress4;
	}
	/**
	 * @param officeAddress4 the officeAddress4 to set
	 */
	public void setOfficeAddress4(String officeAddress4) {
		this.officeAddress4 = officeAddress4;
	}
	/**
	 * @return the officeAddress5
	 */
	public String getOfficeAddress5() {
		return officeAddress5;
	}
	/**
	 * @param officeAddress5 the officeAddress5 to set
	 */
	public void setOfficeAddress5(String officeAddress5) {
		this.officeAddress5 = officeAddress5;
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
	 * @return the callingdate
	 */
	public String getCallingdate() {
		return callingdate;
	}
	/**
	 * @param callingdate the callingdate to set
	 */
	public void setCallingdate(String callingdate) {
		this.callingdate = callingdate;
	}
	/**
	 * @return the callingTime
	 */
	public String getCallingTime() {
		return callingTime;
	}
	/**
	 * @param callingTime the callingTime to set
	 */
	public void setCallingTime(String callingTime) {
		this.callingTime = callingTime;
	}
	/**
	 * @return the callingTime1
	 */
	public String getCallingTime1() {
		return callingTime1;
	}
	/**
	 * @param callingTime1 the callingTime1 to set
	 */
	public void setCallingTime1(String callingTime1) {
		this.callingTime1 = callingTime1;
	}
	/**
	 * @return the createdBy
	 */
	public String getCreatedBy() {
		return createdBy;
	}
	/**
	 * @param createdBy the createdBy to set
	 */
	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}
	/**
	 * @return the updatedBy
	 */
	public String getUpdatedBy() {
		return updatedBy;
	}
	/**
	 * @param updatedBy the updatedBy to set
	 */
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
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
	 * @return the sendCountryCode
	 */
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	/**
	 * @param sendCountryCode the sendCountryCode to set
	 */
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	/**
	 * @return the sendCurrencyCode
	 */
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	/**
	 * @param sendCurrencyCode the sendCurrencyCode to set
	 */
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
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
	/**
	 * @return the recvCurrencyCode
	 */
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}
	/**
	 * @param recvCurrencyCode the recvCurrencyCode to set
	 */
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	/**
	 * @return the programCode
	 */
	public String getProgramCode() {
		return programCode;
	}
	/**
	 * @param programCode the programCode to set
	 */
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	/**
	 * @return the otherDetails
	 */
	public String getOtherDetails() {
		return otherDetails;
	}
	/**
	 * @param otherDetails the otherDetails to set
	 */
	public void setOtherDetails(String otherDetails) {
		this.otherDetails = otherDetails;
	}
	/**
	 * @return the verificationFormFlag
	 */
	public String getVerificationFormFlag() {
		return verificationFormFlag;
	}
	/**
	 * @param verificationFormFlag the verificationFormFlag to set
	 */
	public void setVerificationFormFlag(String verificationFormFlag) {
		this.verificationFormFlag = verificationFormFlag;
	}
	/**
	 * @return the senderCallingDate
	 */
	public String getSenderCallingDate() {
		return senderCallingDate;
	}
	/**
	 * @param senderCallingDate the senderCallingDate to set
	 */
	public void setSenderCallingDate(String senderCallingDate) {
		this.senderCallingDate = senderCallingDate;
	}
	/**
	 * @return the senderTimeFrom
	 */
	public String getSenderTimeFrom() {
		return senderTimeFrom;
	}
	/**
	 * @param senderTimeFrom the senderTimeFrom to set
	 */
	public void setSenderTimeFrom(String senderTimeFrom) {
		this.senderTimeFrom = senderTimeFrom;
	}
	/**
	 * @return the senderTimeFrom1
	 */
	public String getSenderTimeFrom1() {
		return senderTimeFrom1;
	}
	/**
	 * @param senderTimeFrom1 the senderTimeFrom1 to set
	 */
	public void setSenderTimeFrom1(String senderTimeFrom1) {
		this.senderTimeFrom1 = senderTimeFrom1;
	}
	/**
	 * @return the senderTimeZone
	 */
	public String getSenderTimeZone() {
		return senderTimeZone;
	}
	/**
	 * @param senderTimeZone the senderTimeZone to set
	 */
	public void setSenderTimeZone(String senderTimeZone) {
		this.senderTimeZone = senderTimeZone;
	}
	/**
	 * @return the isQuickReg
	 */
	public String getIsQuickReg() {
		return isQuickReg;
	}
	/**
	 * @param isQuickReg the isQuickReg to set
	 */
	public void setIsQuickReg(String isQuickReg) {
		this.isQuickReg = isQuickReg;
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
	
	public String getPartner() {
		return partner;
	}

	public void setPartner(String partner) {
		this.partner = partner;
	}

	public void resetVerificationDataObj()
	{
		groupId = null;
		userId = null;
		loginId = null;
		emailId = null;
		firstName = null;
		middleName = null;
		lastName = null;
		dob = null;
		maritalStatus = null;
		subpremise = null;
		premise = null;
		substreet = null;
		street = null;
		sublocality = null;
		locality = null;
		postTown = null;
		region = null;
		pincode = null;
		state = null;
		countryCode = null;
		passportNo = null;
		passportIssuePlace = null;
		passportExpiryDt = null;
		nationality = null;
		mrzLine2 = null;
		passportPersonalNo = null;
		drivingLicenseNo = null;
		ssn = null;
		nin = null;
		sin = null;
		otherDetailsType = null;
		otherDetailsValue = null;
		income = null;
		daytimePhone = null;
		workTimePhone = null;
		mobile = null;
		profession = null;
		nameOfOrganisation = null;
		designation = null;
		otherSourceOfIncome = null;
		yearsInCurrentProfession = null;
		houseHoldIncome = null;
		amountOfIncome = null;
		reciever = null;
		realtionWithReceiver = null;
		amountToSend = null;
		purposeOfSending = null;
		sendModeCode = null;
		officeAddress1 = null;
		officeAddress2 = null;
		officeAddress3 = null;
		officeAddress4 = null;
		officeAddress5 = null;
		uniqueIdentifierType = null;
		uniqueIdentifierValue = null;
		callingdate = null;
		callingTime = null;
		callingTime1 = null;
		createdBy = null;
		updatedBy = null;
		roleId = null;
		sendCountryCode = null;
		sendCurrencyCode = null;
		recvCountryCode = null;
		recvCurrencyCode = null;
		programCode = null;
		otherDetails = null;
		verificationFormFlag = null;
		senderCallingDate = null;
		senderTimeFrom = null;
		senderTimeFrom1 = null;
		senderTimeZone = null;
		isQuickReg = null;
		regRecordStatus = null;
		partner = null;
		
		 qryMap = new LinkedHashMap<String,ArrayList>();
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "VerificationDataObj [groupId=" + groupId + ", userId=" + userId
				+ ", loginId=" + loginId + ", emailId=" + emailId
				+ ", firstName=" + firstName + ", middleName=" + middleName
				+ ", lastName=" + lastName + ", dob=" + dob
				+ ", maritalStatus=" + maritalStatus + ", subpremise="
				+ subpremise + ", premise=" + premise + ", substreet="
				+ substreet + ", street=" + street + ", sublocality="
				+ sublocality + ", locality=" + locality + ", postTown="
				+ postTown + ", region=" + region + ", pincode=" + pincode
				+ ", state=" + state + ", countryCode=" + countryCode
				+ ", passportNo=" + passportNo + ", passportIssuePlace="
				+ passportIssuePlace + ", passportExpiryDt=" + passportExpiryDt
				+ ", nationality=" + nationality + ", mrzLine2=" + mrzLine2
				+ ", passportPersonalNo=" + passportPersonalNo
				+ ", drivingLicenseNo=" + drivingLicenseNo + ", ssn=" + ssn
				+ ", nin=" + nin + ", sin=" + sin + ", otherDetailsType="
				+ otherDetailsType + ", otherDetailsValue=" + otherDetailsValue
				+ ", income=" + income + ", daytimePhone=" + daytimePhone
				+ ", workTimePhone=" + workTimePhone + ", mobile=" + mobile
				+ ", profession=" + profession + ", nameOfOrganisation="
				+ nameOfOrganisation + ", designation=" + designation
				+ ", otherSourceOfIncome=" + otherSourceOfIncome
				+ ", yearsInCurrentProfession=" + yearsInCurrentProfession
				+ ", houseHoldIncome=" + houseHoldIncome + ", amountOfIncome="
				+ amountOfIncome + ", reciever=" + reciever
				+ ", realtionWithReceiver=" + realtionWithReceiver
				+ ", amountToSend=" + amountToSend + ", purposeOfSending="
				+ purposeOfSending + ", sendModeCode=" + sendModeCode
				+ ", officeAddress1=" + officeAddress1 + ", officeAddress2="
				+ officeAddress2 + ", officeAddress3=" + officeAddress3
				+ ", officeAddress4=" + officeAddress4 + ", officeAddress5="
				+ officeAddress5 + ", uniqueIdentifierType="
				+ uniqueIdentifierType + ", uniqueIdentifierValue="
				+ uniqueIdentifierValue + ", callingdate=" + callingdate
				+ ", callingTime=" + callingTime + ", callingTime1="
				+ callingTime1 + ", createdBy=" + createdBy + ", updatedBy="
				+ updatedBy + ", roleId=" + roleId + ", sendCountryCode="
				+ sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode
				+ ", recvCurrencyCode=" + recvCurrencyCode + ", programCode="
				+ programCode + ", otherDetails=" + otherDetails
				+ ", verificationFormFlag=" + verificationFormFlag
				+ ", senderCallingDate=" + senderCallingDate
				+ ", senderTimeFrom=" + senderTimeFrom + ", senderTimeFrom1="
				+ senderTimeFrom1 + ", senderTimeZone=" + senderTimeZone
				+ ", isQuickReg=" + isQuickReg + ", regRecordStatus="
				+ regRecordStatus 
				+ ", qryMap=" + qryMap + ", partner=" + partner + "]";
	}
}

package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class ReceiverDataObj implements java.io.Serializable {
		
	private String loggedInGroupId	= null;
	private String loggedInUserId	= null;
	private String loggedInLoginId	= null;
	private String loggedInRoleId	= null;
	
	private String groupId			= null;
	private String userId			= null;
	private String loginId			= null;
	private String nickName			= null;
	private String roleIdRecv		= null;
	private String roleType			= null;
	private String firstName		= null;
	private String middleName		= null;
	private String lastName			= null;
	private String gender			= null;
	private String dob				= null;
	private String address1			= null;
	private String address2			= null;
	private String countryCode		= null;
	private String state			= null;
	private String city				= null;
	private String pincode			= null;
	private String emailId			= null;
	private String alternateEmailId	= null;	
	private String resPhone			= null;
	private String offPhone			= null;
	private String mobile			= null;
	private String fax				= null;
	private String receiveModeCode	= null;
	private String accHolderName	= null;
	private String accNumber		= null;
	private String accType			= null;
	private String micr				= null;
	private String bankId			= null;
	private String bankName			= null;
	private String bankBranch		= null;
	private String bankCity			= null;
	private String bankState		= null;
	private String isPartnerBank	= null;
	private String nearestLogisticCity	= null;
	private String ipaddress		= null;
	private String roleIdSender		= null;
	private String groupIdRecv		= null;
	private String loginIdRecv		= null;
	private String isActive			= "Y";
	
	private String sendAmount = null;
	private String sendCountryCode = null;
	private String sendCurrencyCode = null;
	private String status = null;
	private String sendFirstName = null;
	private String sendLastName = null;
	private String sendMobileNo = null;
	private String remark = null;
	private String uniqueIdentifierType = null;
	private String uniqueIdentifierValue = null;
	private String relationship = null;
	private String field1 = null;
	private String field2 = null;
	private String receiverType = null;
	private String purpose = null;
	private String channelId = null;	
	private String currencyCode	= null;
	private String occupation = null;
	private String schemeCode = null;
	private String gst = null;
	private String recvCountryCode = null;
	private String otpStatus = null;
	private String isOwnAccount = null;	
	private String oldReceiverType =null;
	private String oldFirstName =null;
	private String oldMiddleName =null;
	private String oldLastName =null;
	private String oldRelationship =null;
	private String oldRecvCountry =null;
	private String agentId = null;
	private String corrBankSwift = null;
	private String corrBank = null;
	private String corrBankAddress = null;
	private String corrBankCountry = null;
	private String corrBankAccount = null;
	private String bankAddress = null;
	private String branchId		= null;
	private String senderUserId		= null;
	private String recvUserId		= null;
	private String recvRefNo;
	private String favouriteFlag;
	private String vpaId ;
	private String vpaName;
	private String timeZone_tz;
	private String userRefNo;
	private String cardNo;
	private String cardType;
	private String cardExpiry;

	LinkedHashMap<String,ArrayList> qryMap = new LinkedHashMap<String,ArrayList>();
	
	public String getRecvUserId() {
		return recvUserId;
	}

	public void setRecvUserId(String recvUserId) {
		this.recvUserId = recvUserId;
	}
	
	public String getSenderUserId() {
		return senderUserId;
	}

	public void setSenderUserId(String senderUserId) {
		this.senderUserId = senderUserId;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getCardType() {
		return cardType;
	}

	public void setCardType(String cardType) {
		this.cardType = cardType;
	}

	public String getCardExpiry() {
		return cardExpiry;
	}

	public void setCardExpiry(String cardExpiry) {
		this.cardExpiry = cardExpiry;
	}

	public String getTimeZone_tz() {
		return timeZone_tz;
	}

	public void setTimeZone_tz(String timeZone_tz) {
		this.timeZone_tz = timeZone_tz;
	}

	public String getVpaId() {
		return vpaId;
	}

	public void setVpaId(String vpaId) {
		this.vpaId = vpaId;
	}

	public String getVpaName() {
		return vpaName;
	}

	public void setVpaName(String vpaName) {
		this.vpaName = vpaName;
	}

	public String getFavouriteFlag() {
		return favouriteFlag;
	}

	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}

	public String getRecvRefNo() {
		return recvRefNo;
	}

	public void setRecvRefNo(String recvRefNo) {
		this.recvRefNo = recvRefNo;
	}

	public LinkedHashMap<String, ArrayList> getQryMap() {
		return qryMap;
	}

	public void setQryMap(LinkedHashMap<String, ArrayList> qryMap) {
		this.qryMap = qryMap;
	}
	
	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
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
	 * @return the nickName
	 */
	public String getNickName() {
		return nickName;
	}
	/**
	 * @param nickName the nickName to set
	 */
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	/**
	 * @return the roleIdRecv
	 */
	public String getRoleIdRecv() {
		return roleIdRecv;
	}
	/**
	 * @param roleIdRecv the roleIdRecv to set
	 */
	public void setRoleIdRecv(String roleIdRecv) {
		this.roleIdRecv = roleIdRecv;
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
	
	public String getAddress2() {
		return address2;
	}

	public void setAddress2(String address2) {
		this.address2 = address2;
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
	 * @return the resPhone
	 */
	public String getResPhone() {
		return resPhone;
	}
	/**
	 * @param resPhone the resPhone to set
	 */
	public void setResPhone(String resPhone) {
		this.resPhone = resPhone;
	}
	/**
	 * @return the offPhone
	 */
	public String getOffPhone() {
		return offPhone;
	}
	/**
	 * @param offPhone the offPhone to set
	 */
	public void setOffPhone(String offPhone) {
		this.offPhone = offPhone;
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
	 * @return the receiveModeCode
	 */
	public String getReceiveModeCode() {
		return receiveModeCode;
	}
	/**
	 * @param receiveModeCode the receiveModeCode to set
	 */
	public void setReceiveModeCode(String receiveModeCode) {
		this.receiveModeCode = receiveModeCode;
	}
	/**
	 * @return the accHolderName
	 */
	public String getAccHolderName() {
		return accHolderName;
	}
	/**
	 * @param accHolderName the accHolderName to set
	 */
	public void setAccHolderName(String accHolderName) {
		this.accHolderName = accHolderName;
	}
	/**
	 * @return the accNumber
	 */
	public String getAccNumber() {
		return accNumber;
	}
	/**
	 * @param accNumber the accNumber to set
	 */
	public void setAccNumber(String accNumber) {
		this.accNumber = accNumber;
	}
	/**
	 * @return the accType
	 */
	public String getAccType() {
		return accType;
	}
	/**
	 * @param accType the accType to set
	 */
	public void setAccType(String accType) {
		this.accType = accType;
	}
	/**
	 * @return the micr
	 */
	public String getMicr() {
		return micr;
	}
	/**
	 * @param micr the micr to set
	 */
	public void setMicr(String micr) {
		this.micr = micr;
	}
	/**
	 * @return the bankId
	 */
	public String getBankId() {
		return bankId;
	}
	/**
	 * @param bankId the bankId to set
	 */
	public void setBankId(String bankId) {
		this.bankId = bankId;
	}
	/**
	 * @return the bankName
	 */
	public String getBankName() {
		return bankName;
	}
	/**
	 * @param bankName the bankName to set
	 */
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	/**
	 * @return the bankBranch
	 */
	public String getBankBranch() {
		return bankBranch;
	}
	/**
	 * @param bankBranch the bankBranch to set
	 */
	public void setBankBranch(String bankBranch) {
		this.bankBranch = bankBranch;
	}
	/**
	 * @return the bankCity
	 */
	public String getBankCity() {
		return bankCity;
	}
	/**
	 * @param bankCity the bankCity to set
	 */
	public void setBankCity(String bankCity) {
		this.bankCity = bankCity;
	}
	/**
	 * @return the bankState
	 */
	public String getBankState() {
		return bankState;
	}
	/**
	 * @param bankState the bankState to set
	 */
	public void setBankState(String bankState) {
		this.bankState = bankState;
	}
	/**
	 * @return the isPartnerBank
	 */
	public String getIsPartnerBank() {
		return isPartnerBank;
	}
	/**
	 * @param isPartnerBank the isPartnerBank to set
	 */
	public void setIsPartnerBank(String isPartnerBank) {
		this.isPartnerBank = isPartnerBank;
	}
	/**
	 * @return the nearestLogisticCity
	 */
	public String getNearestLogisticCity() {
		return nearestLogisticCity;
	}
	/**
	 * @param nearestLogisticCity the nearestLogisticCity to set
	 */
	public void setNearestLogisticCity(String nearestLogisticCity) {
		this.nearestLogisticCity = nearestLogisticCity;
	}
	/**
	 * @return the ipaddress
	 */
	public String getIpaddress() {
		return ipaddress;
	}
	/**
	 * @param ipaddress the ipaddress to set
	 */
	public void setIpaddress(String ipaddress) {
		this.ipaddress = ipaddress;
	}
	/**
	 * @return the roleIdSender
	 */
	public String getRoleIdSender() {
		return roleIdSender;
	}
	/**
	 * @param roleIdSender the roleIdSender to set
	 */
	public void setRoleIdSender(String roleIdSender) {
		this.roleIdSender = roleIdSender;
	}
	/**
	 * @return the groupIdRecv
	 */
	public String getGroupIdRecv() {
		return groupIdRecv;
	}
	/**
	 * @param groupIdRecv the groupIdRecv to set
	 */
	public void setGroupIdRecv(String groupIdRecv) {
		this.groupIdRecv = groupIdRecv;
	}
	/**
	 * @return the loginIdRecv
	 */
	public String getLoginIdRecv() {
		return loginIdRecv;
	}
	/**
	 * @param loginIdRecv the loginIdRecv to set
	 */
	public void setLoginIdRecv(String loginIdRecv) {
		this.loginIdRecv = loginIdRecv;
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
	 * @return the loggedInUserId
	 */
	public String getLoggedInUserId() {
		return loggedInUserId;
	}
	/**
	 * @param loggedInUserId the loggedInUserId to set
	 */
	public void setLoggedInUserId(String loggedInUserId) {
		this.loggedInUserId = loggedInUserId;
	}
	/**
	 * @return the loggedInLoginId
	 */
	public String getLoggedInLoginId() {
		return loggedInLoginId;
	}
	/**
	 * @param loggedInLoginId the loggedInLoginId to set
	 */
	public void setLoggedInLoginId(String loggedInLoginId) {
		this.loggedInLoginId = loggedInLoginId;
	}
	/**
	 * @return the loggedInRoleId
	 */
	public String getLoggedInRoleId() {
		return loggedInRoleId;
	}
	/**
	 * @param loggedInRoleId the loggedInRoleId to set
	 */
	public void setLoggedInRoleId(String loggedInRoleId) {
		this.loggedInRoleId = loggedInRoleId;
	}
	/**
	 * @return the isActive
	 */
	public String getIsActive() {
		return isActive;
	}
	/**
	 * @param isActive the isActive to set
	 */
	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}
	
	/**
	 * @return the sendAmount
	 */
	public String getSendAmount() {
		return sendAmount;
	}
	/**
	 * @param sendAmount the sendAmount to set
	 */
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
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
	 * @return the status
	 */
	public String getStatus() {
		return status;
	}
	/**
	 * @param status the status to set
	 */
	public void setStatus(String status) {
		this.status = status;
	}
	/**
	 * @return the sendFirstName
	 */
	public String getSendFirstName() {
		return sendFirstName;
	}
	/**
	 * @param sendFirstName the sendFirstName to set
	 */
	public void setSendFirstName(String sendFirstName) {
		this.sendFirstName = sendFirstName;
	}
	/**
	 * @return the sendLastName
	 */
	public String getSendLastName() {
		return sendLastName;
	}
	/**
	 * @param sendLastName the sendLastName to set
	 */
	public void setSendLastName(String sendLastName) {
		this.sendLastName = sendLastName;
	}
	/**
	 * @return the sendMobileNo
	 */
	public String getSendMobileNo() {
		return sendMobileNo;
	}
	/**
	 * @param sendMobileNo the sendMobileNo to set
	 */
	public void setSendMobileNo(String sendMobileNo) {
		this.sendMobileNo = sendMobileNo;
	}
		
	/**
	 * @return the remark
	 */
	public String getRemark() {
		return remark;
	}
	/**
	 * @param remark the remark to set
	 */
	public void setRemark(String remark) {
		this.remark = remark;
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
	 * @return the relationship
	 */
	public String getRelationshipValue() {
		return relationship;
	}
	/**
	 * @param relationship the relationship to set
	 */
	public void setRelationshipValue(String relationship) {
		this.relationship = relationship;
	}
	
	/**
	 * @return the field1
	 */
	public String getField1Value() {
		return field1;
	}
	/**
	 * @param field1 the field1 to set
	 */
	public void setField1Value(String field1) {
		this.field1 = field1;
	}	
	
	/**
	 * @return the field2
	 */
	public String getField2Value() {
		return field2;
	}	

	/**
	 * @param field2 the field2 to set
	 */
	public void setField2Value(String field2) {
		this.field2 = field2;
	}
	
	public String getReceiverType() {
		return receiverType;
	}

	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}
	
	public String getChannelId() {
		return channelId;
	}

	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	
	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getSchemeCode() {
		return schemeCode;
	}

	public void setSchemeCode(String schemeCode) {
		this.schemeCode = schemeCode;
	}

	public String getGst() {
		return gst;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	
	public String getOtpStatus() {
		return otpStatus;
	}

	public void setOtpStatus(String otpStatus) {
		this.otpStatus = otpStatus;
	}

	public void setGst(String gst) {
		this.gst = gst;
	}
	
	public String getOldReceiverType() {
		return oldReceiverType;
	}

	public void setOldReceiverType(String oldReceiverType) {
		this.oldReceiverType = oldReceiverType;
	}

	public String getOldFirstName() {
		return oldFirstName;
	}

	public void setOldFirstName(String oldFirstName) {
		this.oldFirstName = oldFirstName;
	}

	public String getOldMiddleName() {
		return oldMiddleName;
	}

	public void setOldMiddleName(String oldMiddleName) {
		this.oldMiddleName = oldMiddleName;
	}

	public String getOldLastName() {
		return oldLastName;
	}

	public void setOldLastName(String oldLastName) {
		this.oldLastName = oldLastName;
	}

	public String getOldRelationship() {
		return oldRelationship;
	}

	public void setOldRelationship(String oldRelationship) {
		this.oldRelationship = oldRelationship;
	}

	public String getOldRecvCountry() {
		return oldRecvCountry;
	}

	public void setOldRecvCountry(String oldRecvCountry) {
		this.oldRecvCountry = oldRecvCountry;
	}

	public void resetReceiverDataObj()
	{
		loggedInGroupId	= null;             
		loggedInUserId	= null;             
		loggedInLoginId	= null;             
		loggedInRoleId	= null;             
		                                             
		groupId			= null;                     
		userId			= null;                     
		loginId			= null;                     
		nickName		= null;                     
		roleIdRecv		= null;                     
		roleType		= null;                     
		firstName		= null;             
		middleName		= null;             
		lastName		= null;             
		gender			= null;             
		dob				= null;     
		address1		= null; 
		address2		= null;
		countryCode		= null;             
		state			= null;             
		city			= null;     
		pincode			= null;             
		emailId			= null;             
		alternateEmailId= null;	                    
		resPhone		= null;             
		offPhone		= null;             
		mobile			= null;             
		fax				= null;     
		receiveModeCode	= null;                     
		accHolderName	= null;                     
		accNumber		= null;             
		accType			= null;             
		micr			= null;  
		bankId			= null;
		bankName		= null;             
		bankBranch		= null;             
		bankCity		= null;             
		bankState		= null;             
		isPartnerBank	= null;                     
		nearestLogisticCity	= null;             
		ipaddress		= null;             
		roleIdSender	= null;             
		groupIdRecv		= null;             
		loginIdRecv		= null;             
		isActive		= "Y";
		sendAmount = null;
		sendCountryCode = null;
		sendCurrencyCode = null;
		status = null;
		sendFirstName = null;
		sendLastName = null;
		sendMobileNo = null;
		remark = null;
		uniqueIdentifierType = null;
		uniqueIdentifierValue = null;
		relationship = null;
		field1 = null;
		field2 = null;
		receiverType = null;
		purpose = null;
		channelId = null;

		currencyCode = null;
		occupation = null;
		schemeCode = null;
		gst = null;
		recvCountryCode = null;
		otpStatus = null;
		isOwnAccount = null;
		
		oldReceiverType = null;
		oldFirstName = null;
		oldMiddleName = null;
		oldLastName = null;
		oldRelationship = null;
		oldRecvCountry = null;
		agentId = null;


		//extraParam = new LinkedHashMap<>();
		
		qryMap =  new LinkedHashMap<String,ArrayList>();
	}
	public String getRelationship() {
		return relationship;
	}

	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}

	public String getField1() {
		return field1;
	}

	public void setField1(String field1) {
		this.field1 = field1;
	}

	public String getField2() {
		return field2;
	}

	public void setField2(String field2) {
		this.field2 = field2;
	}

	public String getIsOwnAccount() {
		return isOwnAccount;
	}

	public void setIsOwnAccount(String isOwnAccount) {
		this.isOwnAccount = isOwnAccount;
	}

	public String getCorrBankSwift() {
		return corrBankSwift;
	}

	public void setCorrBankSwift(String corrBankSwift) {
		this.corrBankSwift = corrBankSwift;
	}

	public String getCorrBank() {
		return corrBank;
	}

	public void setCorrBank(String corrBank) {
		this.corrBank = corrBank;
	}

	public String getCorrBankAddress() {
		return corrBankAddress;
	}

	public void setCorrBankAddress(String corrBankAddress) {
		this.corrBankAddress = corrBankAddress;
	}

	public String getCorrBankCountry() {
		return corrBankCountry;
	}

	public void setCorrBankCountry(String corrBankCountry) {
		this.corrBankCountry = corrBankCountry;
	}

	public String getCorrBankAccount() {
		return corrBankAccount;
	}

	public void setCorrBankAccount(String corrBankAccount) {
		this.corrBankAccount = corrBankAccount;
	}

	public String getBankAddress() {
		return bankAddress;
	}

	public void setBankAddress(String bankAddress) {
		this.bankAddress = bankAddress;
	}
	
	public String getBranchId() {
		return branchId;
	}

	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}
	public String getUserRefNo() {
		return userRefNo;
	}

	public void setUserRefNo(String userRefNo) {
		this.userRefNo = userRefNo;
	}
	
	@Override
	public String toString() {
		return "ReceiverDataObj [loggedInGroupId=" + loggedInGroupId + ", loggedInUserId=" + loggedInUserId
				+ ", loggedInLoginId=" + loggedInLoginId + ", loggedInRoleId=" + loggedInRoleId + ", groupId=" + groupId
				+ ", userId=" + userId + ", loginId=" + loginId + ", nickName=" + nickName + ", roleIdRecv="
				+ roleIdRecv + ", roleType=" + roleType + ", firstName=" + firstName + ", middleName=" + middleName
				+ ", lastName=" + lastName + ", gender=" + gender + ", dob=" + dob + ", address1=" + address1
				+ ", address2=" + address2 + ", countryCode=" + countryCode + ", state=" + state + ", city=" + city
				+ ", pincode=" + pincode + ", emailId=" + emailId + ", alternateEmailId=" + alternateEmailId
				+ ", resPhone=" + resPhone + ", offPhone=" + offPhone + ", mobile=" + mobile + ", fax=" + fax
				+ ", receiveModeCode=" + receiveModeCode + ", accHolderName=" + accHolderName + ", accNumber="
				+ accNumber + ", accType=" + accType + ", micr=" + micr + ", bankId=" + bankId + ", bankName="
				+ bankName + ", bankBranch=" + bankBranch + ", bankCity=" + bankCity + ", bankState=" + bankState
				+ ", isPartnerBank=" + isPartnerBank + ", nearestLogisticCity=" + nearestLogisticCity + ", ipaddress="
				+ ipaddress + ", roleIdSender=" + roleIdSender + ", groupIdRecv=" + groupIdRecv + ", loginIdRecv="
				+ loginIdRecv + ", isActive=" + isActive + ", sendAmount=" + sendAmount + ", sendCountryCode="
				+ sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode + ", status=" + status + ", sendFirstName="
				+ sendFirstName + ", sendLastName=" + sendLastName + ", sendMobileNo=" + sendMobileNo + ", remark="
				+ remark + ", uniqueIdentifierType=" + uniqueIdentifierType + ", uniqueIdentifierValue="
				+ uniqueIdentifierValue + ", relationship=" + relationship + ", field1=" + field1 + ", field2=" + field2
				+ ", receiverType=" + receiverType + ", purpose=" + purpose + ", channelId=" + channelId
				+ ", currencyCode=" + currencyCode + ", occupation=" + occupation + ", schemeCode=" + schemeCode
				+ ", gst=" + gst + ", recvCountryCode=" + recvCountryCode + ", otpStatus=" + otpStatus
				+ ", isOwnAccount=" + isOwnAccount + ", oldReceiverType=" + oldReceiverType + ", oldFirstName="
				+ oldFirstName + ", oldMiddleName=" + oldMiddleName + ", oldLastName=" + oldLastName
				+ ", oldRelationship=" + oldRelationship + ", oldRecvCountry=" + oldRecvCountry + ", agentId=" + agentId
				+ ", corrBankSwift=" + corrBankSwift + ", corrBank=" + corrBank + ", corrBankAddress=" + corrBankAddress
				+ ", corrBankCountry=" + corrBankCountry + ", corrBankAccount=" + corrBankAccount + ", bankAddress="
				+ bankAddress + ", branchId=" + branchId + ", senderUserId=" + senderUserId + ", recvUserId="
				+ recvUserId + ", recvRefNo=" + recvRefNo + ", favouriteFlag=" + favouriteFlag + ", vpaId=" + vpaId
				+ ", vpaName=" + vpaName + ", timeZone_tz=" + timeZone_tz + ", userRefNo=" + userRefNo + ", cardNo="
				+ cardNo + ", cardType=" + cardType + ", cardExpiry=" + cardExpiry + ", qryMap=" + qryMap + "]";
	}
	
}

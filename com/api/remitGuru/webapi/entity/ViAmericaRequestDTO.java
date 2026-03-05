package com.api.remitGuru.webapi.entity;

import java.util.Map;

public class ViAmericaRequestDTO extends RemitAPIRequestXSSByPassDTO{

	private String loginToken;
	private String sendUserId;
	private String firstName;
	private String middleName;
	private String lastName;
	private String dob;
	private String addressLine1;
	private String addressLine2;
	private String secondLastName;
	private String cityName;
	private String cityId;
	private String stateId;
	private String countryId;
	private String password;
	private String phone;
	private String devicekey;
	private String promotionalSMS;
	private String transactionSMS;
	private String emailId;
	private String viaIdToken;
	private String signupSession;
	private String otp;
	private String currentSession;
	private String nextRequestType;
	private String idSenderGlobal;// sender id;
	private String publicToken;
	private String accessToken;
	private String itemId;
	private String accountId;
	private String method;
	private String amount;
	private String customerID;
	private String optionID;
	private String otpType;	
	private String eventId;	
	private String idPayment;	
	private String recipientUUID;	
	private String senderUUID;	
	
	private Map<String, String> headerData;
	
	public String getLoginToken() {
		return loginToken;
	}

	public void setLoginToken(String loginToken) {
		this.loginToken = loginToken;
	}

	public String getSendUserId() {
		return sendUserId;
	}

	public void setSendUserId(String sendUserId) {
		this.sendUserId = sendUserId;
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

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getAddressLine1() {
		return addressLine1;
	}

	public void setAddressLine1(String addressLine1) {
		this.addressLine1 = addressLine1;
	}

	public String getAddressLine2() {
		return addressLine2;
	}

	public void setAddressLine2(String addressLine2) {
		this.addressLine2 = addressLine2;
	}

	public String getSecondLastName() {
		return secondLastName;
	}

	public void setSecondLastName(String secondLastName) {
		this.secondLastName = secondLastName;
	}

	public String getCityName() {
		return cityName;
	}

	public void setCityName(String cityName) {
		this.cityName = cityName;
	}

	public String getCityId() {
		return cityId;
	}

	public void setCityId(String cityId) {
		this.cityId = cityId;
	}

	public String getStateId() {
		return stateId;
	}

	public void setStateId(String stateId) {
		this.stateId = stateId;
	}

	public String getCountryId() {
		return countryId;
	}

	public void setCountryId(String countryId) {
		this.countryId = countryId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getDevicekey() {
		return devicekey;
	}

	public void setDevicekey(String devicekey) {
		this.devicekey = devicekey;
	}
	
	public String getPromotionalSMS() {
		return promotionalSMS;
	}

	public void setPromotionalSMS(String promotionalSMS) {
		this.promotionalSMS = promotionalSMS;
	}

	public String getTransactionSMS() {
		return transactionSMS;
	}

	public void setTransactionSMS(String transactionSMS) {
		this.transactionSMS = transactionSMS;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getViaIdToken() {
		return viaIdToken;
	}

	public void setViaIdToken(String viaIdToken) {
		this.viaIdToken = viaIdToken;
	}

	public String getSignupSession() {
		return signupSession;
	}

	public void setSignupSession(String signupSession) {
		this.signupSession = signupSession;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getCurrentSession() {
		return currentSession;
	}

	public void setCurrentSession(String currentSession) {
		this.currentSession = currentSession;
	}

	public String getNextRequestType() {
		return nextRequestType;
	}

	public void setNextRequestType(String nextRequestType) {
		this.nextRequestType = nextRequestType;
	}

	public String getMiddleName() {
		return middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}
	
	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}

	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}
	
	public String getPublicToken() {
		return publicToken;
	}

	public void setPublicToken(String publicToken) {
		this.publicToken = publicToken;
	}
	
	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}
	
	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		this.method = method;
	}
	
	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount  = amount;
	}
	
	public String getCustomerID() {
		return customerID;
	}

	public void setCustomerID(String customerID) {
		this.customerID = customerID;
	}

	public String getOptionID() {
		return optionID;
	}

	public void setOptionID(String optionID) {
		this.optionID = optionID;
	}

	public String getOtpType() {
		return otpType;
	}

	public void setOtpType(String otpType) {
		this.otpType = otpType;
	}
	
	public String getEventId() {
		return eventId;
	}

	public void setEventId(String eventId) {
		this.eventId = eventId;
	}
	
	public Map<String, String> getHeaderData() {
		return headerData;
	}

	public void setHeaderData(Map<String, String> headerData) {
		this.headerData = headerData;
	}

	public String getIdPayment() {
		return idPayment;
	}

	public void setIdPayment(String idPayment) {
		this.idPayment = idPayment;
	}

	public String getRecipientUUID() {
		return recipientUUID;
	}

	public void setRecipientUUID(String recipientUUID) {
		this.recipientUUID = recipientUUID;
	}

	public String getSenderUUID() {
		return senderUUID;
	}

	public void setSenderUUID(String senderUUID) {
		this.senderUUID = senderUUID;
	}

	@Override
	public String toString() {
		return "ViAmericaRequestDTO [loginToken=" + loginToken + ", sendUserId=" + sendUserId + ", firstName="
				+ firstName + ", middleName=" + middleName + ", lastName=" + lastName + ", dob=" + dob
				+ ", addressLine1=" + addressLine1 + ", addressLine2=" + addressLine2 + ", secondLastName="
				+ secondLastName + ", cityName=" + cityName + ", cityId=" + cityId + ", stateId=" + stateId
				+ ", countryId=" + countryId + ", phone=" + phone + ", devicekey="
				+ devicekey + ", promotionalSMS=" + promotionalSMS + ", transactionSMS=" + transactionSMS + ", emailId="
				+ emailId + ", viaIdToken=" + viaIdToken + ", signupSession=" + signupSession + ", otp=" + otp
				+ ", currentSession=" + currentSession + ", nextRequestType=" + nextRequestType + ", idSenderGlobal="
				+ idSenderGlobal + ", publicToken=" + publicToken + ", accessToken=" + accessToken + ", itemId="
				+ itemId + ", accountId=" + accountId + ", method=" + method + ", amount =" + amount + ", customerID=" + customerID + ", optionID=" + optionID + ",otpType=" + otpType + ", eventId=" + eventId + "\n headerData : " + headerData + ",idPayment=" + idPayment + ",recipientUUID=" + recipientUUID + ",senderUUID=" + senderUUID + "]";
	}

}

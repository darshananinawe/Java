package com.api.remitGuru.webapi.entity;

public class MastercardPaymentRequestDTO extends RemitAPIRequestDTO {
	
	private String userId;
	private String paymentType;
	private String rgtn;
	private String transRefNumber;
	private String transId;
	private String fromCurrencyCode;
	private String toCurrencyCode;
	private String accountType;
	private String rateId;
	private String fromAmount;
	private String bidRate;
	private String eventRef;
	private String serviceType;
	private String organizationName;
	private String senderCurrency;
	private String govtIdNumber;
	private String govtIdIssueDate;
	private String govtIdExpiryDate;
	private String tokenExpiryTime;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getTransRefNumber() {
		return transRefNumber;
	}
	public void setTransRefNumber(String transRefNumber) {
		this.transRefNumber = transRefNumber;
	}
	public String getTransId() {
		return transId;
	}
	public void setTransId(String transId) {
		this.transId = transId;
	}
	public String getFromCurrencyCode() {
		return fromCurrencyCode;
	}
	public void setFromCurrencyCode(String fromCurrencyCode) {
		this.fromCurrencyCode = fromCurrencyCode;
	}
	public String getToCurrencyCode() {
		return toCurrencyCode;
	}
	public void setToCurrencyCode(String toCurrencyCode) {
		this.toCurrencyCode = toCurrencyCode;
	}
	public String getAccountType() {
		return accountType;
	}
	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}
	public String getRateId() {
		return rateId;
	}
	public void setRateId(String rateId) {
		this.rateId = rateId;
	}
	public String getFromAmount() {
		return fromAmount;
	}
	public void setFromAmount(String fromAmount) {
		this.fromAmount = fromAmount;
	}
	public String getBidRate() {
		return bidRate;
	}
	public void setBidRate(String bidRate) {
		this.bidRate = bidRate;
	}
	public String getEventRef() {
		return eventRef;
	}
	public void setEventRef(String eventRef) {
		this.eventRef = eventRef;
	}
	public String getServiceType() {
		return serviceType;
	}
	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}
	public String getOrganizationName() {
		return organizationName;
	}
	public void setOrganizationName(String organizationName) {
		this.organizationName = organizationName;
	}
	public String getSenderCurrency() {
		return senderCurrency;
	}
	public void setSenderCurrency(String senderCurrency) {
		this.senderCurrency = senderCurrency;
	}
	public String getGovtIdNumber() {
		return govtIdNumber;
	}
	public void setGovtIdNumber(String govtIdNumber) {
		this.govtIdNumber = govtIdNumber;
	}
	public String getGovtIdIssueDate() {
		return govtIdIssueDate;
	}
	public void setGovtIdIssueDate(String govtIdIssueDate) {
		this.govtIdIssueDate = govtIdIssueDate;
	}
	public String getGovtIdExpiryDate() {
		return govtIdExpiryDate;
	}
	public void setGovtIdExpiryDate(String govtIdExpiryDate) {
		this.govtIdExpiryDate = govtIdExpiryDate;
	}
	public String getTokenExpiryTime() {
		return tokenExpiryTime;
	}
	public void setTokenExpiryTime(String tokenExpiryTime) {
		this.tokenExpiryTime = tokenExpiryTime;
	}
	
	@Override
	public String toString() {
		return "MastercardPaymentRequestDTO [userId=" + userId + ", paymentType=" + paymentType + ", rgtn=" + rgtn
				+ ", transRefNumber=" + transRefNumber + ", transId=" + transId + ", fromCurrencyCode="
				+ fromCurrencyCode + ", toCurrencyCode=" + toCurrencyCode + ", accountType=" + accountType + ", rateId="
				+ rateId + ", fromAmount=" + fromAmount + ", bidRate=" + bidRate + ", eventRef=" + eventRef
				+ ", serviceType=" + serviceType + ", organizationName=" + organizationName + ", senderCurrency="
				+ senderCurrency + ", govtIdNumber=" + govtIdNumber + ", govtIdIssueDate=" + govtIdIssueDate
				+ ", govtIdExpiryDate=" + govtIdExpiryDate + ", tokenExpiryTime=" + tokenExpiryTime + "]";
	}
}

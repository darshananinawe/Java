package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class SenderACHAccountAddRequestDTO extends RemitAPIRequestXSSByPassDTO {
	
	@UpperCase
	private String nickname;
	private String accountHolder;
	private String bankName;
	private String routingNumber;
	private String accountNo;
	private String accountType;
	private String processType;
	private String accCurrencyCode;
	private String tncAgree;
	private String sin;
	private String countryCode;
	private String currencyCode;
	private String SSN;
	private String achAccId;
	private String recordToken;
	private String public_token;
	private String accountid;
	private String idPayment;
	
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	public String getSSN() {
		return SSN;
	}
	public void setSSN(String sSN) {
		SSN = sSN;
	}
	public String getNickname() {
		return nickname;
	}
	public void setNickname(String nickname) {
		this.nickname = nickname;
	}
	public String getAccountHolder() {
		return accountHolder;
	}
	public void setAccountHolder(String accountHolder) {
		this.accountHolder = accountHolder;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getRoutingNumber() {
		return routingNumber;
	}
	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}
	public String getAccountNo() {
		return accountNo;
	}
	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	public String getAccountType() {
		return accountType;
	}
	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}
	public String getProcessType() {
		return processType;
	}
	public void setProcessType(String processType) {
		this.processType = processType;
	}
	public String getAccCurrencyCode() {
		return accCurrencyCode;
	}
	public void setAccCurrencyCode(String accCurrencyCode) {
		this.accCurrencyCode = accCurrencyCode;
	}
	public String getTncAgree() {
		return tncAgree;
	}
	public void setTncAgree(String tncAgree) {
		this.tncAgree = tncAgree;
	}
	public String getSin() {
		return sin;
	}
	public void setSin(String sin) {
		this.sin = sin;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getCurrencyCode() {
		return currencyCode;
	}
	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	public String getPublic_token() {
		return public_token;
	}
	public void setPublic_token(String public_token) {
		this.public_token = public_token;
	}
	public String getAccountid() {
		return accountid;
	}
	public void setAccountid(String accountid) {
		this.accountid = accountid;
	}
	
	public String getIdPayment() {
		return idPayment;
	}
	public void setIdPayment(String idPayment) {
		this.idPayment = idPayment;
	}
	
	@Override
	public String toString() {
		return "SenderACHAccountAddRequestDTO [nickname=" + nickname + ", accountHolder=" + accountHolder
				+ ", bankName=" + bankName + ", routingNumber=" + routingNumber + ", accountNo=" + accountNo
				+ ", accountType=" + accountType + ", processType=" + processType + ", accCurrencyCode="
				+ accCurrencyCode + ", tncAgree=" + tncAgree + ", sin=" + sin + ", countryCode=" + countryCode
				+ ", currencyCode=" + currencyCode + ", SSN=" + SSN + ", achAccId=" + achAccId + ", recordToken="
				+ recordToken + ", public_token=" + public_token + ", accountid=" + accountid + ",idPayment=" + idPayment + "]";
	}
	
	

}

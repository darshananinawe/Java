package com.api.remitGuru.webapi.entity;

public class ACHAccountDataResponseDTO extends RemitAPIResponseDTO{
	
	private String countryCode;
	private String currencyCode;
	private String accountHolderName;
	private String accountNo;
	private String bankName;
	private String accountType;
	private String routingNumber;
	private String recordStatus;
	private String createdDate;
	private String nickName;
	private String vendorAccountId;
	private String vendorAccessToken;
	private String unMaskedAccountNo;
	private String unMaskedRoutingNumber;
	
	public String getUnMaskedAccountNo() {
		return unMaskedAccountNo;
	}

	public void setUnMaskedAccountNo(String unMaskedAccountNo) {
		this.unMaskedAccountNo = unMaskedAccountNo;
	}

	public String getUnMaskedRoutingNumber() {
		return unMaskedRoutingNumber;
	}

	public void setUnMaskedRoutingNumber(String unMaskedRoutingNumber) {
		this.unMaskedRoutingNumber = unMaskedRoutingNumber;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public String getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(String createdDate) {
		this.createdDate = createdDate;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getRecordStatus() {
		return recordStatus;
	}

	public void setRecordStatus(String recordStatus) {
		this.recordStatus = recordStatus;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	public String getAccountHolderName() {
		return accountHolderName;
	}

	public void setAccountHolderName(String accountHolderName) {
		this.accountHolderName = accountHolderName;
	}

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}
	
	public String getVendorAccountId() {
		return vendorAccountId;
	}

	public void setVendorAccountId(String vendorAccountId) {
		this.vendorAccountId = vendorAccountId;
	}

	public String getVendorAccessToken() {
		return vendorAccessToken;
	}

	public void setVendorAccessToken(String vendorAccessToken) {
		this.vendorAccessToken = vendorAccessToken;
	}

	@Override
	public String toString() {
		return "ACHAccountDataResponseDTO [countryCode=" + countryCode + ", currencyCode=" + currencyCode
				+ ", accountHolderName=" + accountHolderName + ", accountNo=" + accountNo + ", bankName=" + bankName
				+ ", accountType=" + accountType + ", routingNumber=" + routingNumber + ", recordStatus=" + recordStatus
				+ ", createdDate=" + createdDate + ", nickName=" + nickName + ", vendorAccountId=" + vendorAccountId
				+ ", vendorAccessToken=" + vendorAccessToken + ", unMaskedAccountNo=" + unMaskedAccountNo
				+ ", unMaskedRoutingNumber=" + unMaskedRoutingNumber + "]";
	}
	
}

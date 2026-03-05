package com.api.remitGuru.webapi.entity;

public class SenderAccountDataResponseDTO extends RemitAPIResponseDTO {

	private String nickName;
	private String countryCode;
	private String currencyCode;
	private String accountHolder;
	private String bankName;
	private String bankCode;
	private String accountNo;
	private String accountType;
	private String accCurrencyCode;
	private String transitNumber;
	private String swiftCode;
	private String routingNumber;
	private String iban;
	private String bsbCode;
	private String sortCode;
	private String ifsc;
	private String branchCode;
	private String bankBranch;
	private String bankCity;
	private String bankState;
	private String bankCountry;
	private String isDefaultAcc;
	private String tncagree;
	private String processType;
	private String processingPartner;
	private String remark;
	private String recordStatus;
	private String createdDate;

	public String getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(String createdDate) {
		this.createdDate = createdDate;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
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

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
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

	public String getAccCurrencyCode() {
		return accCurrencyCode;
	}

	public void setAccCurrencyCode(String accCurrencyCode) {
		this.accCurrencyCode = accCurrencyCode;
	}

	public String getTransitNumber() {
		return transitNumber;
	}

	public void setTransitNumber(String transitNumber) {
		this.transitNumber = transitNumber;
	}

	public String getSwiftCode() {
		return swiftCode;
	}

	public void setSwiftCode(String swiftCode) {
		this.swiftCode = swiftCode;
	}

	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}

	public String getIban() {
		return iban;
	}

	public void setIban(String iban) {
		this.iban = iban;
	}

	public String getBsbCode() {
		return bsbCode;
	}

	public void setBsbCode(String bsbCode) {
		this.bsbCode = bsbCode;
	}

	public String getSortCode() {
		return sortCode;
	}

	public void setSortCode(String sortCode) {
		this.sortCode = sortCode;
	}

	public String getIfsc() {
		return ifsc;
	}

	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}

	public String getBranchCode() {
		return branchCode;
	}

	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}

	public String getBankBranch() {
		return bankBranch;
	}

	public void setBankBranch(String bankBranch) {
		this.bankBranch = bankBranch;
	}

	public String getBankCity() {
		return bankCity;
	}

	public void setBankCity(String bankCity) {
		this.bankCity = bankCity;
	}

	public String getBankState() {
		return bankState;
	}

	public void setBankState(String bankState) {
		this.bankState = bankState;
	}

	public String getBankCountry() {
		return bankCountry;
	}

	public void setBankCountry(String bankCountry) {
		this.bankCountry = bankCountry;
	}

	public String getIsDefaultAcc() {
		return isDefaultAcc;
	}

	public void setIsDefaultAcc(String isDefaultAcc) {
		this.isDefaultAcc = isDefaultAcc;
	}

	public String getTncagree() {
		return tncagree;
	}

	public void setTncagree(String tncagree) {
		this.tncagree = tncagree;
	}

	public String getProcessType() {
		return processType;
	}

	public void setProcessType(String processType) {
		this.processType = processType;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getRecordStatus() {
		return recordStatus;
	}

	public void setRecordStatus(String recordStatus) {
		this.recordStatus = recordStatus;
	}


	@Override
	public String toString() {
		return "SenderAccountDataResponseDTO [nickName=" + nickName + ", countryCode=" + countryCode + ", currencyCode="
				+ currencyCode + ", accountHolder=" + accountHolder + ", bankName=" + bankName + ", bankCode="
				+ bankCode + ", accountNo=" + accountNo + ", accountType=" + accountType + ", accCurrencyCode="
				+ accCurrencyCode + ", transitNumber=" + transitNumber + ", swiftCode=" + swiftCode + ", routingNumber="
				+ routingNumber + ", iban=" + iban + ", bsbCode=" + bsbCode + ", sortCode=" + sortCode + ", ifsc="
				+ ifsc + ", branchCode=" + branchCode + ", bankBranch=" + bankBranch + ", bankCity=" + bankCity
				+ ", bankState=" + bankState + ", bankCountry=" + bankCountry + ", isDefaultAcc=" + isDefaultAcc
				+ ", tncagree=" + tncagree + ", processType=" + processType + ", processingPartner=" + processingPartner
				+ ", remark=" + remark + ", recordStatus=" + recordStatus + ", createdDate=" + createdDate + "]";
	}
}
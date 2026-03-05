package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class SenderAccountAddRequestDTO extends RemitAPIRequestDTO {	
	
	@UpperCase
	private String nickname;
	private String countryCode;
	private String currencyCode;
	private String accountHolder;
	private String bankName;
	private String accountNo;
	private String accountType;
	private String processType;
	private String accCurrencyCode;
	private String routingNumber;
	private String transitNumber;
	private String swiftCode;
	private String iban;
	private String bsbCode;
	private String sortCode;
	private String ifsc;
	private String bankNumber;
	private String branchCode;
	private String bankBranch;
	private String bankCity;
	private String bankState;
	private String bankCountry;
	private String isSwiftCodeValid;
	private String isDefaultAcc;
	private String tncAgree;
	private String remark;
	private String processingPartner;
	private String processingMode;
	private String recordToken;
	private String sendAccId;
	private String bankAddress;
	private String customerAccType;
	private String postCode;
	private String accountStatus;
	
	
	
	public String getAccountStatus() {
		return accountStatus;
	}
	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
	}
	public String getCustomerAccType() {
		return customerAccType;
	}
	public void setCustomerAccType(String customerAccType) {
		this.customerAccType = customerAccType;
	}
	public String getSendAccId() {
		return sendAccId;
	}
	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	public String getNickname() {
		return nickname;
	}
	public void setNickname(String nickname) {
		this.nickname = nickname;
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
	public String getRoutingNumber() {
		return routingNumber;
	}
	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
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
	public String getBankNumber() {
		return bankNumber;
	}
	public void setBankNumber(String bankNumber) {
		this.bankNumber = bankNumber;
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
	public String getIsSwiftCodeValid() {
		return isSwiftCodeValid;
	}
	public void setIsSwiftCodeValid(String isSwiftCodeValid) {
		this.isSwiftCodeValid = isSwiftCodeValid;
	}
	public String getIsDefaultAcc() {
		return isDefaultAcc;
	}
	public void setIsDefaultAcc(String isDefaultAcc) {
		this.isDefaultAcc = isDefaultAcc;
	}
	public String getTncAgree() {
		return tncAgree;
	}
	public void setTncAgree(String tncAgree) {
		this.tncAgree = tncAgree;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public String getProcessingPartner() {
		return processingPartner;
	}
	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}
	public String getProcessingMode() {
		return processingMode;
	}
	public void setProcessingMode(String processingMode) {
		this.processingMode = processingMode;
	}
	
	public String getBankAddress() {
		return bankAddress;
	}
	public void setBankAddress(String bankAddress) {
		this.bankAddress = bankAddress;
	}
	
	public String getPostCode() {
		return postCode;
	}
	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}
	@Override
	public String toString() {
		return "SenderAccountAddRequestDTO [nickname=" + nickname + ", countryCode=" + countryCode + ", currencyCode="
				+ currencyCode + ", accountHolder=" + accountHolder + ", bankName=" + bankName + ", accountNo="
				+ accountNo + ", accountType=" + accountType + ", processType=" + processType + ", accCurrencyCode="
				+ accCurrencyCode + ", routingNumber=" + routingNumber + ", transitNumber=" + transitNumber
				+ ", swiftCode=" + swiftCode + ", iban=" + iban + ", bsbCode=" + bsbCode + ", sortCode=" + sortCode
				+ ", ifsc=" + ifsc + ", bankNumber=" + bankNumber + ", branchCode=" + branchCode + ", bankBranch="
				+ bankBranch + ", bankCity=" + bankCity + ", bankState=" + bankState + ", bankCountry=" + bankCountry
				+ ", isSwiftCodeValid=" + isSwiftCodeValid + ", isDefaultAcc=" + isDefaultAcc + ", tncAgree=" + tncAgree
				+ ", remark=" + remark + ", processingPartner=" + processingPartner + ", processingMode="
				+ processingMode + ", recordToken=" + recordToken + ", sendAccId=" + sendAccId + ", bankAddress="
				+ bankAddress + ", customerAccType=" + customerAccType + ", postCode=" + postCode + "]";
	}
	
}

package com.api.remitGuru.webapi.entity;

public class VirtualAccountResponseDTO extends RemitAPIResponseDTO {

	private String bankName;
	private String bankBranch;
	private String BranchCode;
	private String accountNo;
	private String accType;
	private String countryCode;
	private String currencyCode;
	private String amount;
	private String invoiceNumber;
	private String requestorName;
	private String docUploadId;

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getBankBranch() {
		return bankBranch;
	}

	public void setBankBranch(String bankBranch) {
		this.bankBranch = bankBranch;
	}

	public String getBranchCode() {
		return BranchCode;
	}

	public void setBranchCode(String branchCode) {
		BranchCode = branchCode;
	}
	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	
	public String getAccType() {
		return accType;
	}

	public void setAccType(String accType) {
		this.accType = accType;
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
		this.currencyCode  = currencyCode;
	}
	
	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}
	
	public String getInvoiceNumber() {
		return invoiceNumber;
	}

	public void setInvoiceNumber(String invoiceNumber) {
		this.invoiceNumber = invoiceNumber;
	}
	
	public String getRequestorName() {
		return requestorName;
	}

	public void setRequestorName(String requestorName) {
		this.requestorName = requestorName;
	}

	public String getDocUploadId() {
		return docUploadId;
	}

	public void setDocUploadId(String docUploadId) {
		this.docUploadId = docUploadId;
	}

	@Override
	public String toString() {
		return "VirtualAccountResponseDTO [bankName=" + bankName + ", bankBranch=" + bankBranch + ", BranchCode="
				+ BranchCode + ", accountNo=" + accountNo + ", accType=" + accType + ", countryCode=" + countryCode
				+ ", currencyCode=" + currencyCode + ", amount=" + amount + ", invoiceNumber=" + invoiceNumber + "]";
	}
	
}
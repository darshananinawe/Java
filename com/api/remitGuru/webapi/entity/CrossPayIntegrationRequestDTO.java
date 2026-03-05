package com.api.remitGuru.webapi.entity;

public class CrossPayIntegrationRequestDTO extends RemitAPIRequestDTO{
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendCurrencyCode;
	private String amount;
	private String serviceType;
	private String rgtn;
	private String payinDate;
	private String tpTransactionReferenceNumber;
	private String senderType;
	private String senderEntityName;
	private String senderFirstName;
	private String senderLastName;
	private String senderAddress1;
	private String senderContactNumber;
	private String senderGender;
	private String senderDateOfBirth;
	private String senderContactEmail;
	private String senderCountryCode;
	private String senderNationality;
	private String fromCurrencyCode;
	private String receiverType;
	private String receiverEntityName;
	private String receiverLastName;
	private String receiverFirstName;
	private String receiverAddress1;
	private String receiverAddress2;
	private String receiverCountryCode;
	private String sourceOfFunds;
	private String purposeOfTransfer;
	private String payoutAmount;
	private String branchIdentifier;
	private String receiverAccountNumber;
	private String toCurrencyCode;
	private String senderMiddleName;
	private String senderAddress2;
	private String senderPinCode;
	private String senderCity;
	private String senderState;
	private String senderIDType;
	private String senderIDNumber;
	private String receiverMiddleName;
	private String receiverCity;
	private String receiverState;
	private String receiverPinCode;
	private String receiverNationality;
	private String receiverDateOfBirth;
	private String receiverGender;
	private String bankBranchName;
	private String bankCode;
	private String cashPickupAgentName;
	private String walletProviderName;
	private String receiverMobileNumber;
	private String transactionReferenceNumber;
	private String approved;
	private String denied;
	
	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}

	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getServiceType() {
		return serviceType;
	}

	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getPayinDate() {
		return payinDate;
	}

	public void setPayinDate(String payinDate) {
		this.payinDate = payinDate;
	}

	public String getTpTransactionReferenceNumber() {
		return tpTransactionReferenceNumber;
	}

	public void setTpTransactionReferenceNumber(String tpTransactionReferenceNumber) {
		this.tpTransactionReferenceNumber = tpTransactionReferenceNumber;
	}

	public String getSenderType() {
		return senderType;
	}

	public void setSenderType(String senderType) {
		this.senderType = senderType;
	}

	public String getSenderEntityName() {
		return senderEntityName;
	}

	public void setSenderEntityName(String senderEntityName) {
		this.senderEntityName = senderEntityName;
	}

	public String getSenderFirstName() {
		return senderFirstName;
	}

	public void setSenderFirstName(String senderFirstName) {
		this.senderFirstName = senderFirstName;
	}

	public String getSenderLastName() {
		return senderLastName;
	}

	public void setSenderLastName(String senderLastName) {
		this.senderLastName = senderLastName;
	}

	public String getSenderAddress1() {
		return senderAddress1;
	}

	public void setSenderAddress1(String senderAddress1) {
		this.senderAddress1 = senderAddress1;
	}

	public String getSenderContactNumber() {
		return senderContactNumber;
	}

	public void setSenderContactNumber(String senderContactNumber) {
		this.senderContactNumber = senderContactNumber;
	}

	public String getSenderGender() {
		return senderGender;
	}

	public void setSenderGender(String senderGender) {
		this.senderGender = senderGender;
	}

	public String getSenderDateOfBirth() {
		return senderDateOfBirth;
	}

	public void setSenderDateOfBirth(String senderDateOfBirth) {
		this.senderDateOfBirth = senderDateOfBirth;
	}

	public String getSenderContactEmail() {
		return senderContactEmail;
	}

	public void setSenderContactEmail(String senderContactEmail) {
		this.senderContactEmail = senderContactEmail;
	}

	public String getSenderCountryCode() {
		return senderCountryCode;
	}

	public void setSenderCountryCode(String senderCountryCode) {
		this.senderCountryCode = senderCountryCode;
	}

	public String getSenderNationality() {
		return senderNationality;
	}

	public void setSenderNationality(String senderNationality) {
		this.senderNationality = senderNationality;
	}

	public String getFromCurrencyCode() {
		return fromCurrencyCode;
	}

	public void setFromCurrencyCode(String fromCurrencyCode) {
		this.fromCurrencyCode = fromCurrencyCode;
	}

	public String getReceiverType() {
		return receiverType;
	}

	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}

	public String getReceiverEntityName() {
		return receiverEntityName;
	}

	public void setReceiverEntityName(String receiverEntityName) {
		this.receiverEntityName = receiverEntityName;
	}

	public String getReceiverLastName() {
		return receiverLastName;
	}

	public void setReceiverLastName(String receiverLastName) {
		this.receiverLastName = receiverLastName;
	}

	public String getReceiverFirstName() {
		return receiverFirstName;
	}

	public void setReceiverFirstName(String receiverFirstName) {
		this.receiverFirstName = receiverFirstName;
	}

	public String getReceiverAddress1() {
		return receiverAddress1;
	}

	public void setReceiverAddress1(String receiverAddress1) {
		this.receiverAddress1 = receiverAddress1;
	}

	public String getReceiverAddress2() {
		return receiverAddress2;
	}

	public void setReceiverAddress2(String receiverAddress2) {
		this.receiverAddress2 = receiverAddress2;
	}

	public String getReceiverCountryCode() {
		return receiverCountryCode;
	}

	public void setReceiverCountryCode(String receiverCountryCode) {
		this.receiverCountryCode = receiverCountryCode;
	}

	public String getSourceOfFunds() {
		return sourceOfFunds;
	}

	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}

	public String getPurposeOfTransfer() {
		return purposeOfTransfer;
	}

	public void setPurposeOfTransfer(String purposeOfTransfer) {
		this.purposeOfTransfer = purposeOfTransfer;
	}

	public String getPayoutAmount() {
		return payoutAmount;
	}

	public void setPayoutAmount(String payoutAmount) {
		this.payoutAmount = payoutAmount;
	}

	public String getBranchIdentifier() {
		return branchIdentifier;
	}

	public void setBranchIdentifier(String branchIdentifier) {
		this.branchIdentifier = branchIdentifier;
	}

	public String getReceiverAccountNumber() {
		return receiverAccountNumber;
	}

	public void setReceiverAccountNumber(String receiverAccountNumber) {
		this.receiverAccountNumber = receiverAccountNumber;
	}

	public String getToCurrencyCode() {
		return toCurrencyCode;
	}

	public void setToCurrencyCode(String toCurrencyCode) {
		this.toCurrencyCode = toCurrencyCode;
	}

	public String getSenderMiddleName() {
		return senderMiddleName;
	}

	public void setSenderMiddleName(String senderMiddleName) {
		this.senderMiddleName = senderMiddleName;
	}

	public String getSenderAddress2() {
		return senderAddress2;
	}

	public void setSenderAddress2(String senderAddress2) {
		this.senderAddress2 = senderAddress2;
	}

	public String getSenderPinCode() {
		return senderPinCode;
	}

	public void setSenderPinCode(String senderPinCode) {
		this.senderPinCode = senderPinCode;
	}

	public String getSenderCity() {
		return senderCity;
	}

	public void setSenderCity(String senderCity) {
		this.senderCity = senderCity;
	}

	public String getSenderState() {
		return senderState;
	}

	public void setSenderState(String senderState) {
		this.senderState = senderState;
	}

	public String getSenderIDType() {
		return senderIDType;
	}

	public void setSenderIDType(String senderIDType) {
		this.senderIDType = senderIDType;
	}

	public String getSenderIDNumber() {
		return senderIDNumber;
	}

	public void setSenderIDNumber(String senderIDNumber) {
		this.senderIDNumber = senderIDNumber;
	}

	public String getReceiverMiddleName() {
		return receiverMiddleName;
	}

	public void setReceiverMiddleName(String receiverMiddleName) {
		this.receiverMiddleName = receiverMiddleName;
	}

	public String getReceiverCity() {
		return receiverCity;
	}

	public void setReceiverCity(String receiverCity) {
		this.receiverCity = receiverCity;
	}

	public String getReceiverState() {
		return receiverState;
	}

	public void setReceiverState(String receiverState) {
		this.receiverState = receiverState;
	}

	public String getReceiverPinCode() {
		return receiverPinCode;
	}

	public void setReceiverPinCode(String receiverPinCode) {
		this.receiverPinCode = receiverPinCode;
	}

	public String getReceiverNationality() {
		return receiverNationality;
	}

	public void setReceiverNationality(String receiverNationality) {
		this.receiverNationality = receiverNationality;
	}

	public String getReceiverDateOfBirth() {
		return receiverDateOfBirth;
	}

	public void setReceiverDateOfBirth(String receiverDateOfBirth) {
		this.receiverDateOfBirth = receiverDateOfBirth;
	}

	public String getReceiverGender() {
		return receiverGender;
	}

	public void setReceiverGender(String receiverGender) {
		this.receiverGender = receiverGender;
	}

	public String getBankBranchName() {
		return bankBranchName;
	}

	public void setBankBranchName(String bankBranchName) {
		this.bankBranchName = bankBranchName;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getCashPickupAgentName() {
		return cashPickupAgentName;
	}

	public void setCashPickupAgentName(String cashPickupAgentName) {
		this.cashPickupAgentName = cashPickupAgentName;
	}

	public String getWalletProviderName() {
		return walletProviderName;
	}

	public void setWalletProviderName(String walletProviderName) {
		this.walletProviderName = walletProviderName;
	}

	public String getReceiverMobileNumber() {
		return receiverMobileNumber;
	}

	public void setReceiverMobileNumber(String receiverMobileNumber) {
		this.receiverMobileNumber = receiverMobileNumber;
	}

	public String getTransactionReferenceNumber() {
		return transactionReferenceNumber;
	}

	public void setTransactionReferenceNumber(String transactionReferenceNumber) {
		this.transactionReferenceNumber = transactionReferenceNumber;
	}

	public String getApproved() {
		return approved;
	}

	public void setApproved(String approved) {
		this.approved = approved;
	}

	public String getDenied() {
		return denied;
	}

	public void setDenied(String denied) {
		this.denied = denied;
	}

	@Override
	public String toString() {
		return "CrossPayIntegrationRequestDTO [recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", sendCurrencyCode=" + sendCurrencyCode + ", amount=" + amount + ", serviceType=" + serviceType + ", rgtn=" + rgtn + "]";
	}
}

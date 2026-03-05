package com.api.remitGuru.webapi.entity;

public class SingxApiRequestDTO extends RemitAPIRequestDTO 
{
	private String sendCountry;
	private String sendCurrency;
	private String type;
	private String amount;
	private String txnFeeType;
	private String productType;
	private String countryId;
	private String receiverCurrency;
	private String receiverType;
	private String email;
	private String receiverFirstName;
	private String senderRelationship;
	private String receiverLastName;
	private String senderId;
	private String senderIdOthers;
	private String accountNumber;
	private String address;
	private String ifsc;
	private String receiverId;
	private String accountType;
	private String transactionId;
	private String purposeCode;
	private String comments;
	private String quoteId;
	private String rgtn;
	private String fromDate;
	private String toDate;
	private String customerId;
	private String isOTPVerified;
	private String otp;
	private String nationalId;
	private String medicareCardNo;
	private String isMedicareCardNoAvail;
	private String checkDob;
	private String checkCountry;
	private String checkDocumentId;
	private String checkNationalId;
	private String checkMedicare;
	private String checkName;
	private String checkAddres;
	private String checkPostal;
	
	private String[] documentType;
	private String[] documentLabel;
	private String[] documentNumber;
			
	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}

	public String[] getDocumentType() {
		return documentType;
	}

	public void setDocumentType(String[] documentType) {
		this.documentType = documentType;
	}

	public String[] getDocumentLabel() {
		return documentLabel;
	}

	public void setDocumentLabel(String[] documentLabel) {
		this.documentLabel = documentLabel;
	}

	public String[] getDocumentNumber() {
		return documentNumber;
	}

	public void setDocumentNumber(String[] documentNumber) {
		this.documentNumber = documentNumber;
	}

	public String getSendCurrency() {
		return sendCurrency;
	}

	public void setSendCurrency(String sendCurrency) {
		this.sendCurrency = sendCurrency;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getTxnFeeType() {
		return txnFeeType;
	}

	public void setTxnFeeType(String txnFeeType) {
		this.txnFeeType = txnFeeType;
	}

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}
	
	public String getCountryId() {
		return countryId;
	}

	public void setCountryId(String countryId) {
		this.countryId = countryId;
	}

	public String getReceiverCurrency() {
		return receiverCurrency;
	}

	public void setReceiverCurrency(String receiverCurrency) {
		this.receiverCurrency = receiverCurrency;
	}

	public String getReceiverType() {
		return receiverType;
	}

	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getReceiverFirstName() {
		return receiverFirstName;
	}

	public void setReceiverFirstName(String receiverFirstName) {
		this.receiverFirstName = receiverFirstName;
	}

	public String getSenderRelationship() {
		return senderRelationship;
	}

	public void setSenderRelationship(String senderRelationship) {
		this.senderRelationship = senderRelationship;
	}

	public String getReceiverLastName() {
		return receiverLastName;
	}

	public void setReceiverLastName(String receiverLastName) {
		this.receiverLastName = receiverLastName;
	}

	public String getSenderId() {
		return senderId;
	}

	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}

	public String getSenderIdOthers() {
		return senderIdOthers;
	}

	public void setSenderIdOthers(String senderIdOthers) {
		this.senderIdOthers = senderIdOthers;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getIfsc() {
		return ifsc;
	}

	public void setIfsc(String ifsc) {
		this.ifsc = ifsc;
	}

	public String getReceiverId() {
		return receiverId;
	}

	public void setReceiverId(String receiverId) {
		this.receiverId = receiverId;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getPurposeCode() {
		return purposeCode;
	}

	public void setPurposeCode(String purposeCode) {
		this.purposeCode = purposeCode;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getFromDate() {
		return fromDate;
	}

	public void setFromDate(String fromDate) {
		this.fromDate = fromDate;
	}

	public String getToDate() {
		return toDate;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public void setToDate(String toDate) {
		this.toDate = toDate;
	}

	public String getIsOTPVerified() {
		return isOTPVerified;
	}

	public void setIsOTPVerified(String isOTPVerified) {
		this.isOTPVerified = isOTPVerified;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getNationalId() {
		return nationalId;
	}

	public void setNationalId(String nationalId) {
		this.nationalId = nationalId;
	}

	public String getMedicareCardNo() {
		return medicareCardNo;
	}

	public void setMedicareCardNo(String medicareCardNo) {
		this.medicareCardNo = medicareCardNo;
	}

	public String getCheckDob() {
		return checkDob;
	}

	public void setCheckDob(String checkDob) {
		this.checkDob = checkDob;
	}

	public String getCheckCountry() {
		return checkCountry;
	}

	public void setCheckCountry(String checkCountry) {
		this.checkCountry = checkCountry;
	}

	public String getCheckDocumentId() {
		return checkDocumentId;
	}

	public void setCheckDocumentId(String checkDocumentId) {
		this.checkDocumentId = checkDocumentId;
	}

	public String getCheckNationalId() {
		return checkNationalId;
	}

	public void setCheckNationalId(String checkNationalId) {
		this.checkNationalId = checkNationalId;
	}

	public String getCheckMedicare() {
		return checkMedicare;
	}

	public void setCheckMedicare(String checkMedicare) {
		this.checkMedicare = checkMedicare;
	}

	public String getIsMedicareCardNoAvail() {
		return isMedicareCardNoAvail;
	}

	public void setIsMedicareCardNoAvail(String isMedicareCardNoAvail) {
		this.isMedicareCardNoAvail = isMedicareCardNoAvail;
	}

	public String getCheckName() {
		return checkName;
	}

	public void setCheckName(String checkName) {
		this.checkName = checkName;
	}

	public String getCheckAddres() {
		return checkAddres;
	}

	public void setCheckAddres(String checkAddres) {
		this.checkAddres = checkAddres;
	}

	public String getCheckPostal() {
		return checkPostal;
	}

	public void setCheckPostal(String checkPostal) {
		this.checkPostal = checkPostal;
	}

	@Override
	public String toString() {
		return "SingxApiRequestDTO [documentType=" + documentType + ", documentLabel="+ documentLabel + ", documentNumber=" + documentNumber + ", sendCountry=" + sendCountry + ", sendCurrency=" + sendCurrency + ", type=" + type + ", amount=" + amount + ", txnFeeType=" + txnFeeType + ", productType=" + productType + ", transactionId=" + transactionId + ", purposeCode=" + purposeCode + ", comments=" + comments + ", quoteId=" + quoteId + ", rgtn=" + rgtn + ", fromDate=" + fromDate + ", toDate=" + toDate + ", customerId=" + customerId + ", isOTPVerified=" + isOTPVerified + ", otp=" + otp + ", medicareCardNo=" + medicareCardNo + ", nationalId=" + nationalId + ", checkDob=" + checkDob + ", checkCountry=" + checkCountry + ", checkDocumentId=" + checkDocumentId + ", checkNationalId=" + checkNationalId + ", checkMedicare=" + checkMedicare + ", isMmedicareCardNoAvail=" + isMedicareCardNoAvail + ", checkName=" + checkName + ", checkAddres=" + checkAddres + ", checkPostal=" + checkPostal + "]";
	}
}

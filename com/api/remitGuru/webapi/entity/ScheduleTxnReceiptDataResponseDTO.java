package com.api.remitGuru.webapi.entity;

public class ScheduleTxnReceiptDataResponseDTO extends RemitAPIResponseDTO {
	
	private String rptRefNo;
	private String sendModeCode;
	private String programCode;
	private String paymodeType;
	private String programName;
	private String sendCountry;
	private String sendAmount;
	private String sendAmountText;
	private String exRate;
	private String promoCode;
	private String recvCountry;
	private String receiverNickName;
	private String receiverName;
	private String recvBankName;
	private String recvAccNumber;
	private String recvAddress;
	private String recvMobileNo;	
	private String rpBookingDate;
	private String status;
	private String senderBankName;
	private String routingNumber;
	private String senderAccountNo;
	private String purpose;
	private String purposeDesc;
	private String recordToken;	
	private String bankAcc_labelCode;
	private String bankAcc_captionCode;
	private String bankAcc_valueCode;	
	private String customerName;	
	private String customerAddress1;	
	private String customerAddress2;	
	private String customerState;	
	private String customerCity;	
	private String customerZipCode;	
	private String customerMobileNo;	
	private String recvAddress2;	
	private String recvState;	
	private String recvCity;	
	private String recvZipCode;
	private String subPurpose;
	private String subPurposeDesc;
	private String transactionStatusCode;
	private String transactionStatus;
	private String amountPayable;
	private String nextDueDate;
	private String uniqueRefNo;
	
	public String getUniqueRefNo() {
		return uniqueRefNo;
	}

	public void setUniqueRefNo(String uniqueRefNo) {
		this.uniqueRefNo = uniqueRefNo;
	}

	public String getNextDueDate() {
		return nextDueDate;
	}

	public void setNextDueDate(String nextDueDate) {
		this.nextDueDate = nextDueDate;
	}

	public String getAmountPayable() {
		return amountPayable;
	}

	public void setAmountPayable(String amountPayable) {
		this.amountPayable = amountPayable;
	}

	public String getTransactionStatusCode() {
		return transactionStatusCode;
	}

	public void setTransactionStatusCode(String transactionStatusCode) {
		this.transactionStatusCode = transactionStatusCode;
	}

	public String getTransactionStatus() {
		return transactionStatus;
	}

	public void setTransactionStatus(String transactionStatus) {
		this.transactionStatus = transactionStatus;
	}

	public String getSubPurpose() {
		return subPurpose;
	}

	public void setSubPurpose(String subPurpose) {
		this.subPurpose = subPurpose;
	}

	public String getSubPurposeDesc() {
		return subPurposeDesc;
	}

	public void setSubPurposeDesc(String subPurposeDesc) {
		this.subPurposeDesc = subPurposeDesc;
	}

	public String getRptRefNo() {
		return rptRefNo;
	}

	public void setRptRefNo(String rptRefNo) {
		this.rptRefNo = rptRefNo;
	}

	public String getSendModeCode() {
		return sendModeCode;
	}

	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}

	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}

	public String getPaymodeType() {
		return paymodeType;
	}

	public void setPaymodeType(String paymodeType) {
		this.paymodeType = paymodeType;
	}

	public String getProgramName() {
		return programName;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
	}

	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}

	public String getSendAmount() {
		return sendAmount;
	}

	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}

	public String getSendAmountText() {
		return sendAmountText;
	}

	public void setSendAmountText(String sendAmountText) {
		this.sendAmountText = sendAmountText;
	}

	public String getExRate() {
		return exRate;
	}

	public void setExRate(String exRate) {
		this.exRate = exRate;
	}

	public String getPromoCode() {
		return promoCode;
	}

	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	public String getReceiverNickName() {
		return receiverNickName;
	}

	public void setReceiverNickName(String receiverNickName) {
		this.receiverNickName = receiverNickName;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getRecvBankName() {
		return recvBankName;
	}

	public void setRecvBankName(String recvBankName) {
		this.recvBankName = recvBankName;
	}

	public String getRecvAccNumber() {
		return recvAccNumber;
	}

	public void setRecvAccNumber(String recvAccNumber) {
		this.recvAccNumber = recvAccNumber;
	}

	public String getRecvAddress() {
		return recvAddress;
	}

	public void setRecvAddress(String recvAddress) {
		this.recvAddress = recvAddress;
	}

	public String getRecvMobileNo() {
		return recvMobileNo;
	}

	public void setRecvMobileNo(String recvMobileNo) {
		this.recvMobileNo = recvMobileNo;
	}

	public String getRpBookingDate() {
		return rpBookingDate;
	}

	public void setRpBookingDate(String rpBookingDate) {
		this.rpBookingDate = rpBookingDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSenderBankName() {
		return senderBankName;
	}

	public void setSenderBankName(String senderBankName) {
		this.senderBankName = senderBankName;
	}

	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}

	public String getSenderAccountNo() {
		return senderAccountNo;
	}

	public void setSenderAccountNo(String senderAccountNo) {
		this.senderAccountNo = senderAccountNo;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getPurposeDesc() {
		return purposeDesc;
	}

	public void setPurposeDesc(String purposeDesc) {
		this.purposeDesc = purposeDesc;
	}

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	public String getBankAcc_labelCode() {
		return bankAcc_labelCode;
	}

	public void setBankAcc_labelCode(String bankAcc_labelCode) {
		this.bankAcc_labelCode = bankAcc_labelCode;
	}

	public String getBankAcc_captionCode() {
		return bankAcc_captionCode;
	}

	public void setBankAcc_captionCode(String bankAcc_captionCode) {
		this.bankAcc_captionCode = bankAcc_captionCode;
	}

	public String getBankAcc_valueCode() {
		return bankAcc_valueCode;
	}

	public void setBankAcc_valueCode(String bankAcc_valueCode) {
		this.bankAcc_valueCode = bankAcc_valueCode;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCustomerAddress1() {
		return customerAddress1;
	}

	public void setCustomerAddress1(String customerAddress1) {
		this.customerAddress1 = customerAddress1;
	}

	public String getCustomerAddress2() {
		return customerAddress2;
	}

	public void setCustomerAddress2(String customerAddress2) {
		this.customerAddress2 = customerAddress2;
	}

	public String getCustomerState() {
		return customerState;
	}

	public void setCustomerState(String customerState) {
		this.customerState = customerState;
	}

	public String getCustomerCity() {
		return customerCity;
	}

	public void setCustomerCity(String customerCity) {
		this.customerCity = customerCity;
	}

	public String getCustomerZipCode() {
		return customerZipCode;
	}

	public void setCustomerZipCode(String customerZipCode) {
		this.customerZipCode = customerZipCode;
	}

	public String getCustomerMobileNo() {
		return customerMobileNo;
	}

	public void setCustomerMobileNo(String customerMobileNo) {
		this.customerMobileNo = customerMobileNo;
	}

	public String getRecvAddress2() {
		return recvAddress2;
	}

	public void setRecvAddress2(String recvAddress2) {
		this.recvAddress2 = recvAddress2;
	}

	public String getRecvState() {
		return recvState;
	}

	public void setRecvState(String recvState) {
		this.recvState = recvState;
	}

	public String getRecvCity() {
		return recvCity;
	}

	public void setRecvCity(String recvCity) {
		this.recvCity = recvCity;
	}

	public String getRecvZipCode() {
		return recvZipCode;
	}

	public void setRecvZipCode(String recvZipCode) {
		this.recvZipCode = recvZipCode;
	}

	@Override
	public String toString() {
		return "ScheduleTxnReceiptDataResponseDTO [rptRefNo=" + rptRefNo + ", sendModeCode=" + sendModeCode
				+ ", programCode=" + programCode + ", paymodeType=" + paymodeType + ", programName=" + programName
				+ ", sendCountry=" + sendCountry + ", sendAmount=" + sendAmount + ", sendAmountText=" + sendAmountText
				+ ", exRate=" + exRate + ", promoCode=" + promoCode + ", recvCountry=" + recvCountry
				+ ", receiverNickName=" + receiverNickName + ", receiverName=" + receiverName + ", recvBankName="
				+ recvBankName + ", recvAccNumber=" + recvAccNumber + ", recvAddress=" + recvAddress + ", recvMobileNo="
				+ recvMobileNo + ", rpBookingDate=" + rpBookingDate + ", status=" + status + ", senderBankName="
				+ senderBankName + ", routingNumber=" + routingNumber + ", senderAccountNo=" + senderAccountNo
				+ ", purpose=" + purpose + ", purposeDesc=" + purposeDesc + ", recordToken=" + recordToken
				+ ", bankAcc_labelCode=" + bankAcc_labelCode + ", bankAcc_captionCode=" + bankAcc_captionCode
				+ ", bankAcc_valueCode=" + bankAcc_valueCode + ", customerName=" + customerName + ", customerAddress1="
				+ customerAddress1 + ", customerAddress2=" + customerAddress2 + ", customerState=" + customerState
				+ ", customerCity=" + customerCity + ", customerZipCode=" + customerZipCode + ", customerMobileNo="
				+ customerMobileNo + ", recvAddress2=" + recvAddress2 + ", recvState=" + recvState + ", recvCity="
				+ recvCity + ", recvZipCode=" + recvZipCode + ", subPurpose=" + subPurpose + ", subPurposeDesc="
				+ subPurposeDesc + ", transactionStatusCode=" + transactionStatusCode + ", transactionStatus="
				+ transactionStatus + ", amountPayable=" + amountPayable + ", nextDueDate=" + nextDueDate + "]";
	}

}

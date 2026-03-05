package com.api.remitGuru.webapi.entity;

public class PaymentTransactionRequestDTO extends RemitAPIRequestDTO {
	
	private String txnRefNo;
	private String cardReferenceNumber;
	private String customerId;
	private String sendModeCode;
	private String programCode;
	public String getTxnRefNo() {
		return txnRefNo;
	}
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	public String getCardReferenceNumber() {
		return cardReferenceNumber;
	}
	public void setCardReferenceNumber(String cardReferenceNumber) {
		this.cardReferenceNumber = cardReferenceNumber;
	}
	public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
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
	@Override
	public String toString() {
		return "PaymentTransactionRequestDTO [txnRefNo=" + txnRefNo + ", cardReferenceNumber=" + cardReferenceNumber
				+ ", customerId=" + customerId + ", sendModeCode=" + sendModeCode + ", programCode=" + programCode
				+ "]";
	}
	
}

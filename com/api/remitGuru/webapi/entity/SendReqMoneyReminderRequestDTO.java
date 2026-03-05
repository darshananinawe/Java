package com.api.remitGuru.webapi.entity;

public class SendReqMoneyReminderRequestDTO extends RemitAPIRequestDTO {

	
	private String userId;
	private String senderLoginId;
	private String rmId;
	private String invoiceNumber;
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getSenderLoginId() {
		return senderLoginId;
	}
	public void setSenderLoginId(String senderLoginId) {
		this.senderLoginId = senderLoginId;
	}
	public String getRmId() {
		return rmId;
	}
	public void setRmId(String rmId) {
		this.rmId = rmId;
	}
	public String getInvoiceNumber() {
		return invoiceNumber;
	}
	public void setInvoiceNumber(String invoiceNumber) {
		this.invoiceNumber = invoiceNumber;
	}
	@Override
	public String toString() {
		return "SendReqMoneyReminderRequestDTO [userId=" + userId + ", senderLoginId=" + senderLoginId + ", rmId="
				+ rmId + ", invoiceNumber=" + invoiceNumber + "]";
	}
		
	
	
}

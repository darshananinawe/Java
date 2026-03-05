package com.api.remitGuru.webapi.entity;

public class TransactionListRequestDTO extends UserDataListRequestDTO {

	private String txnRefNo;
	private String recvNickName;
	private String status;
	private String bookingDateFrom;
	private String bookingDateTo;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String recvName;

	private String sendModeCode;
	private String programCode;
	
	private String agentId;
	private String merchantId;
	
	private String sendAgent;
	private String sendbranch;
	private String rcvModeCode;
	private String rcvAgent;
	private String agencyToken; 
	private String senderAccOther; 
	
	public String getSenderAccOther() {
		return senderAccOther;
	}
	public void setSenderAccOther(String senderAccOther) {
		this.senderAccOther = senderAccOther;
	}
	public String getAgencyToken() {
		return agencyToken;
	}
	public void setAgencyToken(String agencyToken) {
		this.agencyToken = agencyToken;
	}
	public String getTxnRefNo() {
		return txnRefNo;
	}
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	public String getRecvNickName() {
		return (recvNickName == null ? "" : recvNickName);
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getBookingDateFrom() {
		return bookingDateFrom;
	}
	public void setBookingDateFrom(String bookingDateFrom) {
		this.bookingDateFrom = bookingDateFrom;
	}
	public String getBookingDateTo() {
		return bookingDateTo;
	}
	public void setBookingDateTo(String bookingDateTo) {
		this.bookingDateTo = bookingDateTo;
	}	
	public String getSendCountryCode() {
		return (sendCountryCode == null ? "" : sendCountryCode);
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}	
	public String getSendCurrencyCode() {
		return (sendCurrencyCode == null ? "" : sendCurrencyCode);
	}
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}
	public String getRecvCountryCode() {
		return (recvCountryCode == null ? "" : recvCountryCode);
	}
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	public String getRecvCurrencyCode() {
		return (recvCurrencyCode == null ? "" : recvCurrencyCode);
	}
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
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
	
	public String getRecvName() {
		return recvName;
	}
	public void setRecvName(String recvName) {
		this.recvName = recvName;
	}
	
	public String getAgentId() {
		return agentId;
	}
	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}
	public String getSendAgent() {
		return sendAgent;
	}
	public void setSendAgent(String sendAgent) {
		this.sendAgent = sendAgent;
	}
	public String getSendbranch() {
		return sendbranch;
	}
	public void setSendbranch(String sendbranch) {
		this.sendbranch = sendbranch;
	}
	public String getRcvModeCode() {
		return rcvModeCode;
	}
	public void setRcvModeCode(String rcvModeCode) {
		this.rcvModeCode = rcvModeCode;
	}
	public String getRcvAgent() {
		return rcvAgent;
	}
	public void setRcvAgent(String rcvAgent) {
		this.rcvAgent = rcvAgent;
	}
	
	public String getMerchantId() {
		return merchantId;
	}
	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}
	
	@Override
	public String toString() {
		return "TransactionListRequestDTO [txnRefNo=" + txnRefNo + ", recvNickName=" + recvNickName + ", status="
				+ status + ", bookingDateFrom=" + bookingDateFrom + ", bookingDateTo=" + bookingDateTo
				+ ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", recvName="
				+ recvName + ", sendModeCode=" + sendModeCode + ", programCode=" + programCode + ", agentId=" + agentId
				+ ", sendAgent=" + sendAgent + ", sendbranch=" + sendbranch + ", rcvModeCode=" + rcvModeCode
				+ ", rcvAgent=" + rcvAgent + ", agencyToken=" + agencyToken + ", senderAccOther=" + senderAccOther + ", merchantId=" + merchantId
				+ "]";
	}
 
	
	
}

package com.api.remitGuru.webapi.entity;

public class LastTxnResponseDTO extends RemitAPIResponseDTO {

	private String txnCountryCode;
	private String txnCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendModeCode;
	private String programCode;
	private String txnAmount;
	private String fircPurpose;
	private String message;
	private String achAccId;
	private String receiverNickName;
	
	public String getTxnCountryCode() {
		return txnCountryCode;
	}
	public void setTxnCountryCode(String txnCountryCode) {
		this.txnCountryCode = txnCountryCode;
	}
	public String getTxnCurrencyCode() {
		return txnCurrencyCode;
	}
	public void setTxnCurrencyCode(String txnCurrencyCode) {
		this.txnCurrencyCode = txnCurrencyCode;
	}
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
	public String getTxnAmount() {
		return txnAmount;
	}
	public void setTxnAmount(String txnAmount) {
		this.txnAmount = txnAmount;
	}
	public String getFircPurpose() {
		return fircPurpose;
	}
	public void setFircPurpose(String fircPurpose) {
		this.fircPurpose = fircPurpose;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	public String getReceiverNickName() {
		return receiverNickName;
	}
	public void setReceiverNickName(String receiverNickName) {
		this.receiverNickName = receiverNickName;
	}
	
	@Override
	public String toString() {
		return "LastTxnResponseDTO [txnCountryCode=" + txnCountryCode + ", txnCurrencyCode=" + txnCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", sendModeCode="
				+ sendModeCode + ", programCode=" + programCode + ", txnAmount=" + txnAmount + ", fircPurpose="
				+ fircPurpose + ", message=" + message + ", achAccId=" + achAccId + ", receiverNickName="
				+ receiverNickName + "]";
	}	
}

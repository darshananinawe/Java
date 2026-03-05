package com.api.remitGuru.webapi.entity;

public class CheckAmountRequestDTO extends RemitAPIRequestDTO{
	
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String sendModeCode;
	private String programCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String localAmount;
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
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
	public String getLocalAmount() {
		return localAmount;
	}
	public void setLocalAmount(String localAmount) {
		this.localAmount = localAmount;
	}
	@Override
	public String toString() {
		return "CheckAmountRequestDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", sendModeCode=" + sendModeCode + ", programCode=" + programCode + ", recvCountryCode="
				+ recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", localAmount=" + localAmount + "]";
	}
	
	
	
}

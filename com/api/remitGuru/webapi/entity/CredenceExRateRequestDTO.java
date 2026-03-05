package com.api.remitGuru.webapi.entity;

public class CredenceExRateRequestDTO extends RemitAPIRequestDTO{

	private String credRequestId;
	private String sendCurrencyCode;
	private String recvCurrencyCode;
	private String amount;
		
	public String getCredRequestId() {
		return credRequestId;
	}
	public void setCredRequestId(String credRequestId) {
		this.credRequestId = credRequestId;
	}
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	
	@Override
	public String toString() {
		return "CredenceExRateRequestDTO [credRequestId=" + credRequestId + ", sendCurrencyCode=" + sendCurrencyCode + ", recvCurrencyCode=" + recvCurrencyCode + ", amount=" + amount + "]";
	}
	
}

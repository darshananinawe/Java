package com.api.remitGuru.webapi.entity;

public class RedeemCheckReqDTO extends RemitAPIRequestDTO{
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String txnAmount;
	private String redeemValue;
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
	public String getTxnAmount() {
		return txnAmount;
	}
	public void setTxnAmount(String txnAmount) {
		this.txnAmount = txnAmount;
	}
	public String getRedeemValue() {
		return redeemValue;
	}
	public void setRedeemValue(String redeemValue) {
		this.redeemValue = redeemValue;
	}
	@Override
	public String toString() {
		return "RedeemCheckReqDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", TxnAmount="
				+ txnAmount + ", redeemValue=" + redeemValue + "]";
	}
	
	
}

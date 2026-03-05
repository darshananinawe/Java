package com.api.remitGuru.webapi.entity;

public class PaymentOptionRequestDTO extends RemitAPIRequestDTO {
	
	private String sendCountryCode;
	private String recvCountryCode;
	private String amount;
	private String sendCountryCurrency;
	private String recvCountryCurrency;
	
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getRecvCountryCode() {
		return recvCountryCode;
	}
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}	
	
	public String getSendCountryCurrency() {
		return sendCountryCurrency;
	}
	public void setSendCountryCurrency(String sendCountryCurrency) {
		this.sendCountryCurrency = sendCountryCurrency;
	}
	public String getRecvCountryCurrency() {
		return recvCountryCurrency;
	}
	public void setRecvCountryCurrency(String recvCountryCurrency) {
		this.recvCountryCurrency = recvCountryCurrency;
	}
	@Override
	public String toString() {
		return "paymentOptionRequestDTO [sendCountryCode=" + sendCountryCode + ", recvCountryCode=" + recvCountryCode + ", amount=" + amount + ", sendCountryCurrency=" + sendCountryCurrency + ", recvCountryCurrency=" + recvCountryCurrency + "]";
	}
	
}

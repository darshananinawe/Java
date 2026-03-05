package com.api.remitGuru.webapi.entity;

public class CountryRequestDTO extends RemitAPIRequestDTO {

	private String sendCountryCode;
	private String sendCurrencyCode;
	
	private String recvCountryCode;
	private String recvCurrencyCode;
	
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
	
	@Override
	public String toString() {
		return "CountryRequestDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + "]";
	}	 
}

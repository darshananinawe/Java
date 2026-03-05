package com.api.remitGuru.webapi.entity;

public class CorrBankRequestDTO extends RemitAPIRequestDTO {

	private String sendCountryCode;
	private String sendCurrencyCode;
	private String sendModeCode;
	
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
	
	@Override
	public String toString() {
		return "CorrBankRequestDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", sendModeCode=" + sendModeCode + "]";
	}	
	
}

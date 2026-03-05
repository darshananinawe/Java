package com.api.remitGuru.webapi.entity;

public class SendModeRequestDTO extends RemitAPIRequestDTO {
	
	private String sendCountryCode;

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	@Override
	public String toString() {
		return "SendModeRequestDTO [sendCountryCode=" + sendCountryCode + "]";
	}	
	
}

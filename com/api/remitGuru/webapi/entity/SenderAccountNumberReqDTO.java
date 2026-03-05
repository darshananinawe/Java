package com.api.remitGuru.webapi.entity;

public class SenderAccountNumberReqDTO extends RemitAPIRequestDTO{
	
	private String achAccId;
	private String sendAccId;

	public String getAchAccId() {
		return achAccId;
	}

	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	
	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}

	@Override
	public String toString() {
		return "SenderAccountNumberReqDTO [achAccId=" + achAccId + "]";
	}	
}

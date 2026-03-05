package com.api.remitGuru.webapi.entity;

public class SenderAccountAddResponseDTO extends RemitAPIResponseDTO {

	private String sendAccId;
	
	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}

	@Override
	public String toString() {
		return "AddSenderAccountResponseDTO [sendAccId=" + sendAccId + "]";
	}
}
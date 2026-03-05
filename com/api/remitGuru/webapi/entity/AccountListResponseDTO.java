package com.api.remitGuru.webapi.entity;

public class AccountListResponseDTO extends RemitAPIResponseDTO {

	private String sendAccId;
	
	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}

	@Override
	public String toString() {
		return "AccountListResponseDTO [sendAccId=" + sendAccId + "]";
	}
}
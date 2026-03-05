package com.api.remitGuru.webapi.entity;

public class SenderAccountDeleteRequestDTO extends RemitAPIRequestDTO {	
	
	private String sendAccId;
	private String recordToken;

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}

	@Override
	public String toString() {
		return "SenderAccountDeleteRequestDTO [sendAccId=" + sendAccId + ", recordToken=" + recordToken + "]";
	}
}

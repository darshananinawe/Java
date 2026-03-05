package com.api.remitGuru.webapi.entity;

public class ACHAccountDataRequestDTO extends RemitAPIRequestDTO {

	private String achAccId;
	private String recordToken;

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	public String getAchAccId() {
		return achAccId;
	}

	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}

	@Override
	public String toString() {
		return "ACHAccountDataRequestDTO [achAccId=" + achAccId + ", recordToken=" + recordToken + "]";
	}
	
}

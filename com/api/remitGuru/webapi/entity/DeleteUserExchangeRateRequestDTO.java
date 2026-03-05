package com.api.remitGuru.webapi.entity;

public class DeleteUserExchangeRateRequestDTO extends RemitAPIRequestDTO {

	private String userExRateId;
	private String recordToken;
	
	public String getUserExRateId() {
		return userExRateId;
	}
	public void setUserExRateId(String userExRateId) {
		this.userExRateId = userExRateId;
	}
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	
	@Override
	public String toString() {
		return "DeleteUserExchangeRateRequestDTO [userExRateId=" + userExRateId + ", recordToken=" + recordToken + "]";
	}	
	
}

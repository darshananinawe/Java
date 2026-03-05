package com.api.remitGuru.webapi.entity;

public class RelationshipManagerDetailsReqDTO extends RemitAPIRequestDTO {

	private String userId;
	private String consentLine;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getConsentLine() {
		return consentLine;
	}
	public void setConsentLine(String consentLine) {
		this.consentLine = consentLine;
	}
	@Override
	public String toString() {
		return "RelationshipManagerDetailsReqDTO [userId=" + userId + ", consentLine=" + consentLine + "]";
	}
	
	
	
	
}

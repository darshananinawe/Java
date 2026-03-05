package com.api.remitGuru.webapi.entity;

public class CustSessionStartResDTO extends RemitAPIResponseDTO {
	

	 private String sessionId;
	
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	@Override
	public String toString() {
		return "CustSessionStartResDTO [sessionId=" + sessionId + "]";
	}
	

}

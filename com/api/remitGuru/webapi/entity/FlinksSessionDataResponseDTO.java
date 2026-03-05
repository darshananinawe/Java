package com.api.remitGuru.webapi.entity;

public class FlinksSessionDataResponseDTO extends RemitAPIResponseDTO {
	
	private String sessionId;
	private String referenceId;
	private String flId;
	
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	public String getReferenceId() {
		return referenceId;
	}
	public void setReferenceId(String referenceId) {
		this.referenceId = referenceId;
	}
	public String getFlId() {
		return flId;
	}
	public void setFlId(String flId) {
		this.flId = flId;
	}
	@Override
	public String toString() {
		return "FlinksSessionDataResponseDTO [sessionId=" + sessionId + ", referenceId=" + referenceId + ", flId="
				+ flId + "]";
	}
}

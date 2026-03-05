package com.api.remitGuru.webapi.entity;

public class IfrRegistrationResponseDTO extends RemitAPIResponseDTO {
	
	private String userId;

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	@Override
	public String toString() {
		return "IfrRegistrationResponseDTO [userId=" + userId + "]";
	}
	
	

}


package com.api.remitGuru.webapi.entity;

public class ViewWhatsAppTransactionRequestDTO extends RemitAPIRequestDTO {

	private String userId;

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	@Override
	public String toString() {
		return "ViewWhatsAppTransactionRequestDTO [userId=" + userId + "]";
	}
}

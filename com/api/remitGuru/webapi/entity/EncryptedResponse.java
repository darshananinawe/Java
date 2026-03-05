package com.api.remitGuru.webapi.entity;

public class EncryptedResponse {

	private String body;

	public EncryptedResponse() {
	}
	public EncryptedResponse(String body) {
		this.body = body;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}
	

}

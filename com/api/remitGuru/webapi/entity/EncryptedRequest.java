package com.api.remitGuru.webapi.entity;

public class EncryptedRequest {

	String body;
	String identifier;

	public EncryptedRequest() {
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}

	@Override
	public String toString() {
		return "EncryptedRequest [body=" + body + ", identifier=" + identifier + "]";
	}
	
}
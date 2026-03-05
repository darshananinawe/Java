package com.api.remitGuru.webapi.entity;

public class StatusCodeRequestDTO extends RemitAPIRequestDTO {

	private String statusCode;

	public String getStatusCode() {
		return statusCode;
	}

	@Override
	public String toString() {
		return "StatusCodeRequestDTO [statusCode=" + statusCode + "]";
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}
}

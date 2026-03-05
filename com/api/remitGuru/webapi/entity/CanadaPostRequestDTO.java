package com.api.remitGuru.webapi.entity;

public class CanadaPostRequestDTO extends RemitAPIRequestDTO{

	private String canadaPostRequest;	
	private String canadaPostResponse;
	
	public String getCanadaPostRequest() {
		return canadaPostRequest;
	}

	public void setCanadaPostRequest(String canadaPostRequest) {
		this.canadaPostRequest = canadaPostRequest;
	}

	public String getCanadaPostResponse() {
		return canadaPostResponse;
	}

	public void setCanadaPostResponse(String canadaPostResponse) {
		this.canadaPostResponse = canadaPostResponse;
	}

	@Override
	public String toString() {
		return "CanadaPostRequestDTO [canadaPostRequest=" + canadaPostRequest + ", canadaPostResponse="
				+ canadaPostResponse + "]";
	}

}

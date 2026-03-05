package com.api.remitGuru.webapi.entity;

public class RoyalMailRequestDTO extends RemitAPIRequestDTO {
	
	private String royalMailRequest;	
	private String royalMailResponse;
	
	public String getRoyalMailRequest() {
		return royalMailRequest;
	}

	public void setRoyalMailRequest(String royalMailRequest) {
		this.royalMailRequest = royalMailRequest;
	}

	public String getRoyalMailResponse() {
		return royalMailResponse;
	}

	public void setRoyalMailResponse(String royalMailResponse) {
		this.royalMailResponse = royalMailResponse;
	}

	@Override
	public String toString() {
		return "RoyalMailRequestDTO [royalMailRequest=" + royalMailRequest + ", royalMailResponse=" + royalMailResponse
				+ "]";
	}
	
}

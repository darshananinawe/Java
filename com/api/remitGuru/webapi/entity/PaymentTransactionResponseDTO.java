package com.api.remitGuru.webapi.entity;

public class PaymentTransactionResponseDTO extends RemitAPIResponseDTO {

	private String redirectUrl;
	
	
	public String getRedirectUrl() {
		return redirectUrl;
	}
	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}
	
	@Override
	public String toString() {
		return "PaymentTransactionResponseDTO [redirectUrl=" + redirectUrl + "]";
	}

}

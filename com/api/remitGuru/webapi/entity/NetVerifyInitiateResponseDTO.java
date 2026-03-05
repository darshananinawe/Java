package com.api.remitGuru.webapi.entity;

public class NetVerifyInitiateResponseDTO extends RemitAPIResponseDTO {

	private String redirectUrl;
	private String transactionReference;
	private String noofAttempts;
	
	public String getRedirectUrl() {
		return redirectUrl;
	}
	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}
	public String getTransactionReference() {
		return transactionReference;
	}
	public void setTransactionReference(String transactionReference) {
		this.transactionReference = transactionReference;
	}
	public String getNoofAttempts() {
		return noofAttempts;
	}
	public void setNoofAttempts(String noofAttempts) {
		this.noofAttempts = noofAttempts;
	}
	@Override
	public String toString() {
		return "NetVerifyInitiateResponseDTO [redirectUrl=" + redirectUrl + ", transactionReference="
				+ transactionReference + ", noofAttempts=" + noofAttempts + "]";
	}
}

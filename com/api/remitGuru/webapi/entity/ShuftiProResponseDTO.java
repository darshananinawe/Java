package com.api.remitGuru.webapi.entity;

public class ShuftiProResponseDTO extends RemitAPIResponseDTO {

	private String reference;
	private String callbackUrl;
	private String redirectUrl;
	private String verificationUrl;
	private String declinedCodes;
	private String declinedReasons;
	private String event;
	private String error;

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public String getCallbackUrl() {
		return callbackUrl;
	}

	public void setCallbackUrl(String callbackUrl) {
		this.callbackUrl = callbackUrl;
	}

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	public String getVerificationUrl() {
		return verificationUrl;
	}

	public void setVerificationUrl(String verificationUrl) {
		this.verificationUrl = verificationUrl;
	}

	public String getDeclinedCodes() {
		return declinedCodes;
	}

	public void setDeclinedCodes(String declinedCodes) {
		this.declinedCodes = declinedCodes;
	}

	public String getDeclinedReasons() {
		return declinedReasons;
	}

	public void setDeclinedReasons(String declinedReasons) {
		this.declinedReasons = declinedReasons;
	}

	public String getEvent() {
		return event;
	}

	public void setEvent(String event) {
		this.event = event;
	}

	@Override
	public String toString() {
		return "ShuftiProResponseDTO [reference=" + reference + ", callbackUrl=" + callbackUrl + ", redirectUrl="
				+ redirectUrl + ", verificationUrl=" + verificationUrl + ", declinedCodes=" + declinedCodes
				+ ", declinedReasons=" + declinedReasons + ", event=" + event + ", error=" + error + "]";
	}

}

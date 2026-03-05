package com.api.remitGuru.webapi.entity;

public class NetVerifyInitiateRequestDTO extends RemitAPIRequestDTO {

	private String errorUrl;
	private String successUrl;
	
	public String getErrorUrl() {
		return errorUrl;
	}
	public void setErrorUrl(String errorUrl) {
		this.errorUrl = errorUrl;
	}
	public String getSuccessUrl() {
		return successUrl;
	}
	public void setSuccessUrl(String successUrl) {
		this.successUrl = successUrl;
	}
	
	@Override
	public String toString() {
		return "JumioRequestDTO [errorUrl=" + errorUrl + ", succuessUrl=" + successUrl + "]";
	}
}

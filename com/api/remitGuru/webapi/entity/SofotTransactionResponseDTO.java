package com.api.remitGuru.webapi.entity;

public class SofotTransactionResponseDTO extends RemitAPIResponseDTO {
	
	private String tranId;
	private String redirectUrl;
	private String rgtn;
	
	public String getTranId() {
		return tranId;
	}
	public void setTranId(String tranId) {
		this.tranId = tranId;
	}
	public String getRedirectUrl() {
		return redirectUrl;
	}
	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
	@Override
	public String toString() {
		return "SofotTransactionResponseDTO [tranId=" + tranId + ", redirectUrl=" + redirectUrl + ", rgtn=" + rgtn + "]";
	}
	

}

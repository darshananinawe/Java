package com.api.remitGuru.webapi.entity;

public class ProcessPartnerRequestDTO extends RemitAPIRequestDTO {

	private String recvCountryCode;

	private String recvCurrencyCode;
	
	private String recvMode;
	
	private String isActive;
	
	
	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	public String getRecvMode() {
		return recvMode;
	}

	public void setRecvMode(String recvMode) {
		this.recvMode = recvMode;
	}

	public String getIsActive() {
		return isActive;
	}

	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}

	@Override
	public String toString() {
		return "ProcessPartnerRequestDTO [recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", recvMode="+recvMode+", isActive="+isActive+ "]";
	}

}

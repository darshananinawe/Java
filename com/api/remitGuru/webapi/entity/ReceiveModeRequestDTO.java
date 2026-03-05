package com.api.remitGuru.webapi.entity;

public class ReceiveModeRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String currencyCode;
	private String recvMode;
	private String gCifId;
	private String cifId;
	private String recvCountry;
	
	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	
	public String getRecvMode() {
		return recvMode;
	}

	public void setRecvMode(String recvMode) {
		this.recvMode = recvMode;
	}
	
	public String getgCifId() {
		return gCifId;
	}
	public void setgCifId(String gCifId) {
		this.gCifId = gCifId;
	}
	public String getCifId() {
		return cifId;
	}
	public void setCifId(String cifId) {
		this.cifId = cifId;
	}
	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}
	
	@Override
	public String toString() {
		return "ReceiveModeRequestDTO [countryCode=" + countryCode + ", currencyCode=" + currencyCode + ", recvMode=" + recvMode + ", gCifId=" + gCifId + ", cifId=" + cifId + ", recvCountry=" + recvCountry + "]";
	}
	
}

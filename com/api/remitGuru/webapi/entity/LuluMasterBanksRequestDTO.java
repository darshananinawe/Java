package com.api.remitGuru.webapi.entity;

public class LuluMasterBanksRequestDTO extends RemitAPIRequestDTO {
	
	private String receivingCountryCode;
	private String receivingMode;
	private String accessToken;
	
	public String getReceivingCountryCode() {
		return receivingCountryCode;
	}
	public void setReceivingCountryCode(String receivingCountryCode) {
		this.receivingCountryCode = receivingCountryCode;
	}
	public String getReceivingMode() {
		return receivingMode;
	}
	public void setReceivingMode(String receivingMode) {
		this.receivingMode = receivingMode;
	}
	public String getAccessToken() {
		return accessToken;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	@Override
	public String toString() {
		return "LuluMasterBanksRequestDTO [receivingCountryCode=" + receivingCountryCode + ", receivingMode="
				+ receivingMode + ", accessToken=" + accessToken + "]";
	}

	
}

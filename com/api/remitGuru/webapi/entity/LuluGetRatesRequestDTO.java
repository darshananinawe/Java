package com.api.remitGuru.webapi.entity;

public class LuluGetRatesRequestDTO extends RemitAPIRequestDTO {
	private String accessToken;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	@Override
	public String toString() {
		return "LuluGetCodesRequestDTO [accessToken=" + accessToken + "]";
	}



}

package com.api.remitGuru.webapi.entity;

public class LuluAPIRequestDTO extends RemitAPIRequestDTO {

	private String accessToken;
	private String apiName;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}	

	public String getApiName() {
		return apiName;
	}

	public void setApiName(String apiName) {
		this.apiName = apiName;
	}

	@Override
	public String toString() {
		return "LuluLookupRequestDTO [accessToken=" + accessToken + ", apiName=" + apiName + "]";
	}
}

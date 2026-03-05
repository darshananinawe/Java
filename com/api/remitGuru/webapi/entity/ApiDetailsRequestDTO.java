package com.api.remitGuru.webapi.entity;

public class ApiDetailsRequestDTO extends RemitAPIRequestDTO {

	private String apiName;

	public String getApiName() {
		return apiName;
	}

	public void setApiName(String apiName) {
		this.apiName = apiName;
	}

	@Override
	public String toString() {
		return "ApiDetailsRequestDTO [apiName=" + apiName + "]";
	}

}

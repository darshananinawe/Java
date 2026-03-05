package com.api.remitGuru.webapi.entity;

public class RemitimoneyRequestDTO {

	private String groupId;	
	private String getSSOTokenRequest;
	private String getSSOTokenResponse;

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGetSSOTokenRequest() {
		return getSSOTokenRequest;
	}

	public void setGetSSOTokenRequest(String getSSOTokenRequest) {
		this.getSSOTokenRequest = getSSOTokenRequest;
	}
	
	public String getGetSSOTokenResponse() {
		return getSSOTokenResponse;
	}

	public void setGetSSOTokenResponse(String getSSOTokenResponse) {
		this.getSSOTokenResponse = getSSOTokenResponse;
	}

	@Override
	public String toString() {
		return "RemitimoneyRequestDTO [groupId=" + groupId + ", getSSOTokenRequest=" + getSSOTokenRequest + ", getSSOTokenResponse=" + getSSOTokenResponse + "]";
	}
}

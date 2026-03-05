package com.api.remitGuru.webapi.entity;

public class GetCompanyClientInfoRequestDTO extends RemitAPIRequestDTO {

	
	private String userId;
	private String ccId;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getCcId() {
		return ccId;
	}
	public void setCcId(String ccId) {
		this.ccId = ccId;
	}
	
	@Override
	public String toString() {
		return "GetCompanyClientInfoRequestDTO [userId=" + userId + ", ccId=" + ccId + "]";
	}	
}

package com.api.remitGuru.webapi.entity;

public class DeleteCompanyClientRequestDTO extends RemitAPIRequestDTO {
	
	private String ccId;
	private String userId;
	
	public String getCcId() {
		return ccId;
	}
	public void setCcId(String ccId) {
		this.ccId = ccId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	@Override
	public String toString() {
		return "DeleteCompanyClientRequestDTO [ccId=" + ccId + ", userId=" + userId + "]";
	}
	
	

}

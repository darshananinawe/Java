package com.api.remitGuru.webapi.entity;

public class OnboardingSSOResponseDTO extends RemitAPIResponseDTO {
	
	private String userId;
	private String userLoginId;
	private String loginId;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getUserLoginId() {
		return userLoginId;
	}
	public void setUserLoginId(String userLoginId) {
		this.userLoginId = userLoginId;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	
	@Override
	public String toString() {
		return "OnboardingSSOResponseDTO [userId=" + userId + ", userLoginId=" + userLoginId + ", loginId=" + loginId
				+ "]";
	}	

}

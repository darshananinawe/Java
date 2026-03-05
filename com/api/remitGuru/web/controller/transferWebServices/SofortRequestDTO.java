package com.api.remitGuru.web.controller.transferWebServices;

public class SofortRequestDTO {
	
	private String rgtn;
	private String loginId;
	private String groupId;
	private String userId;
	
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	@Override
	public String toString() {
		return "SofortRequestDTO [rgtn=" + rgtn + ", loginId=" + loginId + ", groupId=" + groupId + ", userId=" + userId
				+ "]";
	}
	
	

}

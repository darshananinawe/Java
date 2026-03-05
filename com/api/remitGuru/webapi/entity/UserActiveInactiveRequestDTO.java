package com.api.remitGuru.webapi.entity;

public class UserActiveInactiveRequestDTO extends UserDataListRequestDTO{
	private String loginId;
	private String comments;
	private String eventType;
	private String activeUser;
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
	
	public String getEventType() {
		return eventType;
	}
	public void setEventType(String eventType) {
		this.eventType = eventType;
	}
	
	public String getActiveUser() {
		return activeUser;
	}
	public void setActiveUser(String activeUser) {
		this.activeUser = activeUser;
	}
	@Override
	public String toString() {
		return "TransactionListRequestDTO [loginId=" + loginId + ", comments=" + comments + ", eventType="
				+ eventType + ", activeUser=" + activeUser + "]";
	}

}

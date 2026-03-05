package com.api.remitGuru.webapi.entity;

public class WiseTransRequirementRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String wiseQuoteID;
	private String nickName;
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getWiseQuoteID() {
		return wiseQuoteID;
	}
	public void setWiseQuoteID(String wiseQuoteID) {
		this.wiseQuoteID = wiseQuoteID;
	}
	public String getNickName() {
		return nickName;
	}
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	@Override
	public String toString() {
		return "WiseTransRequirementRequestDTO [loginId=" + loginId + ", wiseQuoteID=" + wiseQuoteID + ", nickName=" + nickName + "]";
	}
	
}

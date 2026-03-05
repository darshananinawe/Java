package com.api.remitGuru.webapi.entity;

public class WiseRegistrationRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId ;
	private String wiseProfileId ;
	private String registrationCode ;
	private String userData;
	
	public String getUserData() {
		return userData;
	}
	public void setUserData(String userData) {
		this.userData = userData;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getWiseProfileId() {
		return wiseProfileId;
	}
	public void setWiseProfileId(String wiseProfileId) {
		this.wiseProfileId = wiseProfileId;
	}
	public String getRegistrationCode() {
		return registrationCode;
	}
	public void setRegistrationCode(String registrationCode) {
		this.registrationCode = registrationCode;
	}
	
	@Override
	public String toString() {
		return "WiseRegistrationRequestDTO [loginId="+loginId+",wiseProfileId="+wiseProfileId+",registrationCode="+registrationCode+",userData="+userData+"]";
	}

}

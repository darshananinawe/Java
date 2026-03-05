package com.api.remitGuru.webapi.entity;

public class WiseNewRegProfileResponseDTO extends RemitAPIResponseDTO {
	
	private String clientAccessToken;
	private String createUserID;
	private String userAccessToken;
	private String userProfileId;
	private String claimAccount;
	private String registrationCode;
	
	public String getClientAccessToken() {
		return clientAccessToken;
	}
	public void setClientAccessToken(String clientAccessToken) {
		this.clientAccessToken = clientAccessToken;
	}
	public String getCreateUserID() {
		return createUserID;
	}
	public void setCreateUserID(String createUserID) {
		this.createUserID = createUserID;
	}
	public String getUserAccessToken() {
		return userAccessToken;
	}
	public void setUserAccessToken(String userAccessToken) {
		this.userAccessToken = userAccessToken;
	}
	public String getUserProfileId() {
		return userProfileId;
	}
	public void setUserProfileId(String userProfileId) {
		this.userProfileId = userProfileId;
	}
	public String getClaimAccount() {
		return claimAccount;
	}
	public void setClaimAccount(String claimAccount) {
		this.claimAccount = claimAccount;
	}
	
	public String getRegistrationCode() {
		return registrationCode;
	}
	public void setRegistrationCode(String registrationCode) {
		this.registrationCode = registrationCode;
	}
	@Override
	public String toString() {
		return "WiseNewRegProfileResponseDTO [clientAccessToken=" + clientAccessToken + ", createUserID=" + createUserID
				+ ", userAccessToken=" + userAccessToken + ", userProfileId=" + userProfileId + ", claimAccount="
				+ claimAccount + ", registrationCode=" + registrationCode + "]";
	}
	
	
}

package com.api.remitGuru.webapi.entity;

public class VerifyResponseDTO extends RemitAPIResponseDTO {

	private String userId;
	private String userName;
	private String verifiedToken;

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	@Override
	public String toString() {
		return "VerifyResponseDTO [userId=" + userId + ", userName=" + userName + ", verifiedToken=" + verifiedToken
				+ "]";
	}

}

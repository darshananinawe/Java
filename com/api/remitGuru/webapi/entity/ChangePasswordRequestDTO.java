package com.api.remitGuru.webapi.entity;

public class ChangePasswordRequestDTO extends RemitAPIRequestDTO {

	private String oldPassword;
	private String newPassword;
	private String verifiedToken;
	private String twofa = "Y";
	
	public String getVerifiedToken() {
		return verifiedToken;
	}
	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}
	public String getTwofa() {
		return twofa;
	}
	public void setTwofa(String twofa) {
		this.twofa = twofa;
	}
	public String getOldPassword() {
		return oldPassword;
	}
	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}
	public String getNewPassword() {
		return newPassword;
	}
	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}
	
	@Override
	public String toString() {
		return "ChangePasswordRequestDTO [oldPassword=" + oldPassword + ", newPassword=" + newPassword
				+ ", verifiedToken=" + verifiedToken + ", twofa=" + twofa + "]";
	}
	
}

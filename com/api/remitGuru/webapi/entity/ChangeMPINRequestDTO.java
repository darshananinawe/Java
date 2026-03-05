package com.api.remitGuru.webapi.entity;

public class ChangeMPINRequestDTO extends RemitAPIRequestDTO  {
	
	private String currentMpin;
	private String newMpin;
	private String password;
	private String verifiedToken;
	
	public String getCurrentMpin() {
		return currentMpin;
	}

	public void setCurrentMpin(String currentMpin) {
		this.currentMpin = currentMpin;
	}

	public String getNewMpin() {
		return newMpin;
	}

	public void setNewMpin(String newMpin) {
		this.newMpin = newMpin;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}
	
	@Override
	public String toString() {
		return "ChangeMPINRequestDTO [currentMpin=" + currentMpin + ", newMpin=" + newMpin 
				+ ", verifiedToken=" + verifiedToken + "]";
	}
	
}

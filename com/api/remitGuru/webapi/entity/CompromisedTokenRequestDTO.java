package com.api.remitGuru.webapi.entity;

public class CompromisedTokenRequestDTO extends RemitAPIRequestDTO {

	private String id;
	private String passToken;
	private String isActive = "Y";

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPassToken() {
		return passToken;
	}

	public void setPassToken(String passToken) {
		this.passToken = passToken;
	}

	public String getIsActive() {
		return isActive;
	}

	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}

	@Override
	public String toString() {
		return "CheckCompromisedTokenRequestDTO [id=" + id + ", passToken=" + passToken + ", isActive=" + isActive + "]";
	}

}

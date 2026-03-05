package com.api.remitGuru.webapi.entity;

public class UserRiskProfileDTO extends RemitAPIRequestDTO {

	private String verifiedToken;
	private String twofa = "N";
	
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
	
	@Override
	public String toString() {
		return "UserRiskProfileDTO [verifiedToken=" + verifiedToken + ", twofa=" + twofa + "]";
	}
}

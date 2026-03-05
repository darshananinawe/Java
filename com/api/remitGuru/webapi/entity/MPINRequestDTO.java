package com.api.remitGuru.webapi.entity;

public class MPINRequestDTO extends RemitAPIRequestDTO {

	private String mpin;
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
	public String getMpin() {
		return mpin;
	}
	public void setMpin(String mpin) {
		this.mpin = mpin;
	}
	
	@Override
	public String toString() {
		return "MPINRequestDTO [mpin=" + mpin + ", verifiedToken=" + verifiedToken + ", twofa=" + twofa + "]";
	}
}

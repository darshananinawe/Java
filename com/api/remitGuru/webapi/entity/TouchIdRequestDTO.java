package com.api.remitGuru.webapi.entity;

public class TouchIdRequestDTO extends RemitAPIRequestDTO {

	private String touchId;
	private String faceId;
	private String verifiedToken;
	private String twofa = "Y";
	
	public String getTwofa() {
		return twofa;
	}

	public void setTwofa(String twofa) {
		this.twofa = twofa;
	}

	public String getTouchId() {
		return touchId;
	}

	public void setTouchId(String touchId) {
		this.touchId = touchId;
	}
	
	public String getFaceId() {
		return faceId;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	public void setFaceId(String faceId) {
		this.faceId = faceId;
	}

	@Override
	public String toString() {
		return "TouchIdRequestDTO [touchId=" + touchId + ", faceId=" + faceId + ", verifiedToken=" + verifiedToken
				+ ", twofa=" + twofa + "]";
	}
	
}

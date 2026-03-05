package com.api.remitGuru.webapi.entity;

public class TouchIdResponseDTO extends RemitAPIResponseDTO{

	private String touchId;
	private String faceId;
	private String mpin;
	
	public String getMpin() {
		return mpin;
	}

	public void setMpin(String mpin) {
		this.mpin = mpin;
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

	public void setFaceId(String faceId) {
		this.faceId = faceId;
	}

	@Override
	public String toString() {
		return "TouchIdResponseDTO [touchId=" + touchId + ", faceId=" + faceId + ", mpin=" + mpin + "]";
	}
}

package com.api.remitGuru.webapi.entity;

public class RegisterFirebaseTokenRequestDTO  extends RemitAPIRequestDTO {

	private String token;
	private String deviceId;
	private String deviceIdentity;
	
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getDeviceIdentity() {
		return deviceIdentity;
	}
	public void setDeviceIdentity(String deviceIdentity) {
		this.deviceIdentity = deviceIdentity;
	}
	
	@Override
	public String toString() {
		return "RegisterFirebaseTokenDTO [token=" + token + ", deviceId=" + deviceId + ", deviceIdentity="
				+ deviceIdentity + "]";
	}
}

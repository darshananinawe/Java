package com.api.remitGuru.webapi.entity;

public class LuluRequestEkycDTO extends RemitAPIRequestDTO {

	private String accessToken;
	private String channel;
	private String agentLocationId;
	private String ekycProvider;
	private String ecrn;
	private String mobilePhoneCode;
	private String mobileNumber;
	private String email;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getAgentLocationId() {
		return agentLocationId;
	}

	public void setAgentLocationId(String agentLocationId) {
		this.agentLocationId = agentLocationId;
	}

	public String getEkycProvider() {
		return ekycProvider;
	}

	public void setEkycProvider(String ekycProvider) {
		this.ekycProvider = ekycProvider;
	}

	public String getEcrn() {
		return ecrn;
	}

	public void setEcrn(String ecrn) {
		this.ecrn = ecrn;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Override
	public String toString() {
		return "LuluRequestEkycDTO [accessToken=" + accessToken + ", channel=" + channel + ", agentLocationId=" + agentLocationId + ", ekycProvider=" + ekycProvider + ", ecrn=" + ecrn + ", mobilePhoneCode=" + mobilePhoneCode + ", mobileNumber=" + mobileNumber + ", email=" + email + "]";
	}

}

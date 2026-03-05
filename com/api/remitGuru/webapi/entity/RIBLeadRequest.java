package com.api.remitGuru.webapi.entity;

public class RIBLeadRequest {
	
	String ribUserId;
	String m2iUserId;
	String channelId;
	String token;
	public String getRibUserId() {
		return ribUserId;
	}
	public void setRibUserId(String ribUserId) {
		this.ribUserId = ribUserId;
	}
	public String getM2iUserId() {
		return m2iUserId;
	}
	public void setM2iUserId(String m2iUserId) {
		this.m2iUserId = m2iUserId;
	}
	public String getChannelId() {
		return channelId;
	}
	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	@Override
	public String toString() {
		return "RIBLeadRequest [ribUserId=" + ribUserId + ", m2iUserId=" + m2iUserId + ", channelId=" + channelId
				+ ", token=" + token + "]";
	}
}

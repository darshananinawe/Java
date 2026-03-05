package com.api.remitGuru.webapi.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Feature;

public class RIBIntLeadRequest {

	String homeUrl;
	String verifyUrl;
	String channelId;
	String custId;
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	private String MessageType;
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	private String ProcCode;
	
	public String getMessageType() {
		return MessageType;
	}
	public void setMessageType(String messageType) {
		MessageType = messageType;
	}
	public String getProcCode() {
		return ProcCode;
	}
	public void setProcCode(String procCode) {
		ProcCode = procCode;
	}
	public String getHomeUrl() {
		return homeUrl;
	}
	public void setHomeUrl(String homeUrl) {
		this.homeUrl = homeUrl;
	}
	public String getVerifyUrl() {
		return verifyUrl;
	}
	public void setVerifyUrl(String verifyUrl) {
		this.verifyUrl = verifyUrl;
	}
	public String getChannelId() {
		return channelId;
	}
	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	public String getCustId() {
		return custId;
	}
	public void setCustId(String custId) {
		this.custId = custId;
	}
	@Override
	public String toString() {
		return "RIBIntLeadRequest [homeUrl=" + homeUrl + ", verifyUrl=" + verifyUrl + ", channelId=" + channelId
				+ ", custId=" + custId + ", MessageType=" + MessageType + ", ProcCode=" + ProcCode + "]";
	}
}

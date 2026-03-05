package com.api.remitGuru.webapi.entity;

public class SendModeProgramChannelReqDTO extends RemitAPIRequestDTO {
	
	private String sendCountryCode;
	private String channel;

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	@Override
	public String toString() {
		return "SendModeProgramChannelReqDTO [sendCountryCode=" + sendCountryCode + ", channel=" + channel + "]";
	}

	

}

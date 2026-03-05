package com.api.remitGuru.webapi.entity;

//@JsonInclude(value = Include.NON_NULL)
public class RIBLoginResponseDTO extends RemitAPIResponseDTO {

	String url;
	
	/*@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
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
	}*/

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	@Override
	public String toString() {
		return "RIBLoginResponseDTO [url=" + url + "]";
	}
	
}


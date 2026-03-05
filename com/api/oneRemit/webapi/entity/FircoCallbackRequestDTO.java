package com.api.oneRemit.webapi.entity;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "XML")
@XmlAccessorType(XmlAccessType.FIELD)
public class FircoCallbackRequestDTO {
	
	@XmlElement(nillable = true, name = "MessageType")
	private String messageType;
	
	@XmlElement(nillable = true, name = "ProcCode")
	private String procCode;
	
	@XmlElement(nillable = true, name = "ActCode")
	private String actCode;
	
	@XmlElement(nillable = true, name = "TRN")
	private String trn;
	
	@XmlElement(nillable = true, name = "AppCode")
	private String appCode;
	
	@XmlElement(nillable = true, name = "DTime")
	private String dTime;
	
	@XmlElement(nillable = true, name = "ResponseMessage")
	private String responseMessage= "";

	public String getMessageType() {
		return messageType;
	}

	public String getProcCode() {
		return procCode;
	}

	public String getActCode() {
		return actCode;
	}

	public String getTrn() {
		return trn;
	}

	public String getAppCode() {
		return appCode;
	}

	public String getdTime() {
		return dTime;
	}

	public String getResponseMessage() {
		return responseMessage;
	}

	public void setMessageType(String messageType) {
		this.messageType = messageType;
	}

	public void setProcCode(String procCode) {
		this.procCode = procCode;
	}

	public void setActCode(String actCode) {
		this.actCode = actCode;
	}

	public void setTrn(String trn) {
		this.trn = trn;
	}

	public void setAppCode(String appCode) {
		this.appCode = appCode;
	}

	public void setdTime(String dTime) {
		this.dTime = dTime;
	}

	public void setResponseMessage(String responseMessage) {
		this.responseMessage = responseMessage;
	}

	@Override
	public String toString() {
		return "MQXMLRequestDTO [messageType=" + messageType + ", procCode=" + procCode + ", actCode=" + actCode
				+ ", trn=" + trn + ", appCode=" + appCode + ", dTime=" + dTime + ", responseMessage=" + responseMessage
				+ "]";
	}

}
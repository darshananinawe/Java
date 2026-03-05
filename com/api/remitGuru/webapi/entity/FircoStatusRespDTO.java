package com.api.remitGuru.webapi.entity;

public class FircoStatusRespDTO extends RemitAPIResponseDTO {
	
	private String fircoStatus;
	private String fircoMessage;
	
	public String getFircoStatus() {
		return fircoStatus;
	}
	public void setFircoStatus(String fircoStatus) {
		this.fircoStatus = fircoStatus;
	}
	public String getFircoMessage() {
		return fircoMessage;
	}
	public void setFircoMessage(String fircoMessage) {
		this.fircoMessage = fircoMessage;
	}
	
	@Override
	public String toString() {
		return "FircoStatusRespDTO [fircoStatus=" + fircoStatus + ", fircoMessage=" + fircoMessage + "]";
	}

}

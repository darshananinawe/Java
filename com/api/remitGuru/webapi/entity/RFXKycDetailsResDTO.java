package com.api.remitGuru.webapi.entity;

public class RFXKycDetailsResDTO extends RemitAPIResponseDTO {
	
	private String rfxKycStatus;
	
	public String getRfxKycStatus() {
		return rfxKycStatus;
	}
	
	public void setRfxKycStatus(String rfxKycStatus) {
		this.rfxKycStatus = rfxKycStatus;
	}
	
	@Override
	public String toString() {
		return "RFXKycDetailsResDTO [rfxKycStatus=" + rfxKycStatus + "]";
	}
}

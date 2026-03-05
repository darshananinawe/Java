package com.api.remitGuru.webapi.entity;

public class RationalFXResponseDTO extends RemitAPIResponseDTO{
	private String rfxResponseId;

	public String getRfxResponseId() {
		return rfxResponseId;
	}

	public void setRfxResponseId(String rfxResponseId) {
		this.rfxResponseId = rfxResponseId;
	}
	
	@Override
	public String toString() {
		return "RationalFXResponseDTO [rfxResponseId=" + rfxResponseId + "]";
	}
}

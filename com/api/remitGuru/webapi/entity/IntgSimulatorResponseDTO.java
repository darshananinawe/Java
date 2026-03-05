package com.api.remitGuru.webapi.entity;

public class IntgSimulatorResponseDTO extends RemitAPIResponseDTO {

	private String intgResponse;

	public String getIntgResponse() {
		return intgResponse;
	}

	public void setIntgResponse(String intgResponse) {
		this.intgResponse = intgResponse;
	}

	@Override
	public String toString() {
		return "IntgSimulatorResponseDTO [intgResponse=" + intgResponse + "]";
	}
	
}

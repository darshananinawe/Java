package com.api.remitGuru.webapi.entity;

public class TransUnionResponseDTO extends RemitAPIResponseDTO {

	private String tuRequestId;

	public String getTuRequestId() {
		return tuRequestId;
	}

	public void setTuRequestId(String tuRequestId) {
		this.tuRequestId = tuRequestId;
	}

	@Override
	public String toString() {
		return "TransUnionResponseDTO [tuRequestId=" + tuRequestId + "]";
	}
	
	
	
}

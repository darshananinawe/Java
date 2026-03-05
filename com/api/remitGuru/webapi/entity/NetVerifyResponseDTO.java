package com.api.remitGuru.webapi.entity;

public class NetVerifyResponseDTO extends RemitAPIResponseDTO {

	private String noofAttempts;

	public String getNoofAttempts() {
		return noofAttempts;
	}

	public void setNoofAttempts(String noofAttempts) {
		this.noofAttempts = noofAttempts;
	}

	@Override
	public String toString() {
		return "NetVerifyResponseDTO [noofAttempts=" + noofAttempts + "]";
	}
	
}

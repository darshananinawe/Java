package com.api.remitGuru.webapi.entity;

public class TransfFetchRateRespDTO extends RemitAPIResponseDTO {

	private String exRate;
	private String fee;

	public String getExRate() {
		return exRate;
	}

	public void setExRate(String exRate) {
		this.exRate = exRate;
	}
	
	public String getFee() {
		return fee;
	}

	public void setFee(String fee) {
		this.fee = fee;
	}

	@Override
	public String toString() {
		return "TransfFetchRateRespDTO [exRate=" + exRate + ", fee=" + fee + "]";
	}
}

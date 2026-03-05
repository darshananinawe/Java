package com.api.remitGuru.webapi.entity;

public class TransfastTxnResponseDTO extends RemitAPIResponseDTO {
	
	private String tfPin;
	
	public String getTfPin() {
		return tfPin;
	}

	public void setTfPin(String tfPin) {
		this.tfPin = tfPin;
	}

	@Override
	public String toString() {
		return "TransfastTxnResponseDTO [tfPin=" + tfPin + "]";
	}

}

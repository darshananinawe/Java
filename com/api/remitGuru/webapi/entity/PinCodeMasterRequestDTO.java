package com.api.remitGuru.webapi.entity;

public class PinCodeMasterRequestDTO extends RemitAPIRequestDTO {
	
	private String pinCode;
	
	public String getPinCode() {
		return pinCode;
	}

	public void setPinCode(String pinCode) {
		this.pinCode = pinCode;
	}
	
	@Override
	public String toString() {
		return "PinCodeMasterRequestDTO [pinCode=" + pinCode + ",]";
	}
}

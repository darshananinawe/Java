package com.api.remitGuru.webapi.entity;

public class ValidateSwiftResponseDTO extends RemitAPIResponseDTO {

	private String swiftCodeValidToken;
	private String bankName;

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getSwiftCodeValidToken() {
		return swiftCodeValidToken;
	}

	public void setSwiftCodeValidToken(String swiftCodeValidToken) {
		this.swiftCodeValidToken = swiftCodeValidToken;
	}

	@Override
	public String toString() {
		return "ValidateSwiftResponseDTO [swiftCodeValidToken=" + swiftCodeValidToken + ", bankName=" + bankName + "]";
	}

	
}
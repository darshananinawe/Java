package com.api.remitGuru.webapi.entity;

public class ValidateSwiftRequestDTO extends RemitAPIRequestDTO {	
	
	private String bankCode;
	private String countryCode;
	private String bankName;

	public String getCountryCode() {
		return countryCode;
	}
	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	
	@Override
	public String toString() {
		return "ValidateSwiftRequestDTO [bankCode=" + bankCode + ", countryCode=" + countryCode + ", bankName=" + bankName + "]";
	}
	
	
}

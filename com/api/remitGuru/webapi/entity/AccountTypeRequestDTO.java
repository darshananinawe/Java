package com.api.remitGuru.webapi.entity;

public class AccountTypeRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String transferType;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getTransferType() {
		return transferType;
	}
	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}
	
	@Override
	public String toString() {
		return "AccountTypeRequestDTO [countryCode=" + countryCode + ", transferType=" + transferType + "]";
	}	
}

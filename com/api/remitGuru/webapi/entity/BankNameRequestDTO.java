package com.api.remitGuru.webapi.entity;

public class BankNameRequestDTO extends UserDataListRequestDTO {

	private String countryCode;
	private String bankName;
	
	public String getCountryCode() {
		return countryCode;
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
		return "BankNameRequestDTO [countryCode=" + countryCode + ", bankName=" + bankName + "]";
	}
}

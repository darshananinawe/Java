package com.api.remitGuru.webapi.entity;

public class WalletMasterRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String currencyCode;
	
	
	
	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}


	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	@Override
	public String toString() {
		return "ReceiveModeRequestDTO [countryCode=" + countryCode + ", currencyCode=" + currencyCode + "]";
	}

}

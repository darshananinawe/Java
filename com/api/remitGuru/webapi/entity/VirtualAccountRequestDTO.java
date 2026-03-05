package com.api.remitGuru.webapi.entity;

public class VirtualAccountRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String CurrencyCode;
	private String nickName;

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getCurrencyCode() {
		return CurrencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		CurrencyCode = currencyCode;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	@Override
	public String toString() {
		return "VirtualAccountRequestDTO [countryCode=" + countryCode + ", CurrencyCode=" + CurrencyCode + ", nickName="
				+ nickName + "]";
	}
}

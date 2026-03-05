package com.api.remitGuru.webapi.entity;

public class DenominationRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String currencyCode;
	private String agencyId;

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
	
	public String getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}

	@Override
	public String toString() {
		return "ExchangeRateRequestDTO [countryCode=" + countryCode + ", currencyCode=" + currencyCode + ", agencyId=" + agencyId + "]";
	}

}

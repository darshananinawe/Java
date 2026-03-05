package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class GetBenficiaryAsPerCountryDTO {


	@Mandatory(message = "countryCode is mandatory field")
	String countryCode;
	@Mandatory(message = "currencyCode is mandatory field")
    String currencyCode;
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
		return "GetBenficiaryAsPerCountryDTO [countryCode=" + countryCode + ", currencyCode=" + currencyCode + "]";
	}
	
}

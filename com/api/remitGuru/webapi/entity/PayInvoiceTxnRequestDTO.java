package com.api.remitGuru.webapi.entity;

public class PayInvoiceTxnRequestDTO extends RemitAPIRequestDTO {

	public String tfpin;
	public String countryCode;

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getTfpin() {
		return tfpin;
	}

	public void setTfpin(String tfpin) {
		this.tfpin = tfpin;
	}

	@Override
	public String toString() {
		return "PayInvoiceTxnRequestDTO [tfpin=" + tfpin + ", countryCode=" + countryCode + "]";
	}

}

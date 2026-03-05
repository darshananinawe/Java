package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class BranchSenderCountryDTO {

	
	@Mandatory(message = "sendCountryCode is mandatory field")
	String sendCountryCode;
	@Mandatory(message = "sendCurrencyCode is mandatory field")
    String sendCurrencyCode;
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}
	@Override
	public String toString() {
		return "BranchSenderCountryDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ "]";
	}

	
	
}

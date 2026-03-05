package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class BranchReceiverCountryDTO {

	@Mandatory(message = "recvCountryCode is mandatory field")
	String recvCountryCode;
	
	@Mandatory(message = "recvCurrencyCode is mandatory field")
    String recvCurrencyCode;

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	@Override
	public String toString() {
		return "BranchReceiverCountryDTO [recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode
				+ "]";
	}
	
	
}

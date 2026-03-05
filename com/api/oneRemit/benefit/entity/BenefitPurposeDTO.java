package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class BenefitPurposeDTO {
	
	
	//@Mandatory(message = "recvCountryCode is mandatory field")
	String recvCountryCode;
	@Mandatory(message = "tranCode is mandatory field")
    String tranCode;
	@Mandatory(message = "corrBankCode is mandatory field")
    String corrBankCode;

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getTranCode() {
		return tranCode;
	}

	public void setTranCode(String tranCode) {
		this.tranCode = tranCode;
	}

	public String getCorrBankCode() {
		return corrBankCode;
	}

	public void setCorrBankCode(String corrBankCode) {
		this.corrBankCode = corrBankCode;
	}

	@Override
	public String toString() {
		return "BenefitPurposeDTO [recvCountryCode=" + recvCountryCode + ", tranCode=" + tranCode + ", corrBankCode="
				+ corrBankCode + "]";
	}


}

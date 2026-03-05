package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class FundSourcesDTO {
	
	
	@Mandatory(message = "tranCode is mandatory field")
    String tranCode;
	@Mandatory(message = "corrBankCode is mandatory field")
    String corrBankCode;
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
		return "FundSourcesDTO [tranCode=" + tranCode + ", corrBankCode=" + corrBankCode + "]";
	}
}

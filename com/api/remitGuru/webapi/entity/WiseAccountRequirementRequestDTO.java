package com.api.remitGuru.webapi.entity;

public class WiseAccountRequirementRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String destCurrency;
	private String amount;
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getDestCurrency() {
		return destCurrency;
	}
	public void setDestCurrency(String destCurrency) {
		this.destCurrency = destCurrency;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	@Override
	public String toString() {
		return "WiseAccountRequirement [loginId=" + loginId + ", destCurrency=" + destCurrency + ", amount=" + amount
				+ "]";
	}
}

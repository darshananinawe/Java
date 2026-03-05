package com.api.remitGuru.webapi.entity;

public class DisbPartnerRequestDTO extends RemitAPIRequestDTO {

	private String amount;
	private String recvCountry;
	private String recvCurrency;

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	public String getRecvCurrency() {
		return recvCurrency;
	}

	public void setRecvCurrency(String recvCurrency) {
		this.recvCurrency = recvCurrency;
	}
	
	@Override
	public String toString() {
		return "AlfaNowPayoutRequestDTO [amount=" + amount + ", recvCountry=" + recvCountry + ", recvCurrency=" + recvCurrency + "]";
	}

}

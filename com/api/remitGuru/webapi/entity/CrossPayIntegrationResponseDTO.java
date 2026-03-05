package com.api.remitGuru.webapi.entity;

public class CrossPayIntegrationResponseDTO extends RemitAPIResponseDTO{
	
	private String rate;
	private String charges;
	private String amount;
	private String amountType;
	private String totalPayInAmount;
	
	public String getRate() {
		return rate;
	}
	public void setRate(String rate) {
		this.rate = rate;
	}
	public String getCharges() {
		return charges;
	}
	public void setCharges(String charges) {
		this.charges = charges;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getAmountType() {
		return amountType;
	}
	public void setAmountType(String amountType) {
		this.amountType = amountType;
	}
	public String getTotalPayInAmount() {
		return totalPayInAmount;
	}
	public void setTotalPayInAmount(String totalPayInAmount) {
		this.totalPayInAmount = totalPayInAmount;
	}
	
	@Override
	public String toString() {
		return "CrossPayIntegrationResponseDTO [rate=" + rate + ", charges=" + charges + ", amount=" + amount + ", amountType=" + amountType + ", totalPayInAmount=" + totalPayInAmount + "]";
	}
}

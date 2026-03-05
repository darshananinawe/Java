package com.api.remitGuru.webapi.entity;

import org.json.JSONObject;

public class TreasuryRateCalculationDTO {

	private JSONObject rateDetails;
	private double usdRate;
	private double transferRate;
	private String multiplyOrDivide; // D / M
	private String rateSource;
	private double cash_buy;
	private double cash_sell;
	private String currencyname;

	public TreasuryRateCalculationDTO() {
		super();
	}

	public TreasuryRateCalculationDTO(JSONObject rateDetails, double usdRate, double transferRate, String multiplyOrDivide, String rateSource, double cash_buy, double cash_sell, String currencyname) {
		super();
		this.rateDetails = rateDetails;
		this.usdRate = usdRate;
		this.transferRate = transferRate;
		this.multiplyOrDivide = multiplyOrDivide;
		this.rateSource = rateSource;
		this.cash_buy = cash_buy;
		this.cash_sell = cash_sell;
		this.currencyname = currencyname;
	}
	
	

	public String getCurrencyname() {
		return currencyname;
	}

	public void setCurrencyname(String currencyname) {
		this.currencyname = currencyname;
	}

	public JSONObject getRateDetails() {
		return rateDetails;
	}

	public void setRateDetails(JSONObject rateDetails) {
		this.rateDetails = rateDetails;
	}

	public double getUsdRate() {
		return usdRate;
	}

	public void setUsdRate(double usdRate) {
		this.usdRate = usdRate;
	}

	public double getTransferRate() {
		return transferRate;
	}

	public void setTransferRate(double transferRate) {
		this.transferRate = transferRate;
	}

	public String getMultiplyOrDivide() {
		return multiplyOrDivide;
	}

	public void setMultiplyOrDivide(String multiplyOrDivide) {
		this.multiplyOrDivide = multiplyOrDivide;
	}

	public String getRateSource() {
		return rateSource;
	}

	public void setRateSource(String rateSource) {
		this.rateSource = rateSource;
	}	

	public double getCash_buy() {
		return cash_buy;
	}

	public void setCash_buy(double cash_buy) {
		this.cash_buy = cash_buy;
	}

	public double getCash_sell() {
		return cash_sell;
	}

	public void setCash_sell(double cash_sell) {
		this.cash_sell = cash_sell;
	}

	@Override
	public String toString() {
		return "TreasuryRateCalculationDTO [rateDetails=" + rateDetails + ", usdRate=" + usdRate + ", transferRate=" + transferRate + ", multiplyOrDivide=" + multiplyOrDivide + ", rateSource=" + rateSource + ", cash_sell= " + cash_sell + ", cash_buy= " + cash_buy + "]";
	}

}

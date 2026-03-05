package com.api.remitGuru.webapi.entity;

public class ViAmericaCalculateCostResponseDTO extends RemitAPIResponseDTO{
	
	private String exchangeRate;
	private String fees;
	private String totalToPay;
	private String amount;
	private String totalToBePay;
	private String isoCurrency;
	private String taxes;
	private String pricing_rule_id;
	private String limitedAmount;
	private String riskLevel;
	private String availabilityDate;
	private String pre_receipt;
	private String checkBank;
	private String checkPromo;
	private String checkLimit;
	private String checkLimitExceed;
	private String calculateCostId;
	private String appliedPromo;
	private String conversionRate;
	
	public String getExchangeRate() {
		return exchangeRate;
	}
	public void setExchangeRate(String exchangeRate) {
		this.exchangeRate = exchangeRate;
	}
	public String getFees() {
		return fees;
	}
	public void setFees(String fees) {
		this.fees = fees;
	}
	public String getTotalToPay() {
		return totalToPay;
	}
	public void setTotalToPay(String totalToPay) {
		this.totalToPay = totalToPay;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getTotalToBePay() {
		return totalToBePay;
	}
	public void setTotalToBePay(String totalToBePay) {
		this.totalToBePay = totalToBePay;
	}
	public String getIsoCurrency() {
		return isoCurrency;
	}
	public void setIsoCurrency(String isoCurrency) {
		this.isoCurrency = isoCurrency;
	}
	public String getTaxes() {
		return taxes;
	}
	public void setTaxes(String taxes) {
		this.taxes = taxes;
	}
	public String getPricing_rule_id() {
		return pricing_rule_id;
	}
	public void setPricing_rule_id(String pricing_rule_id) {
		this.pricing_rule_id = pricing_rule_id;
	}
	
	public String getLimitedAmount() {
		return limitedAmount;
	}
	public void setLimitedAmount(String limitedAmount) {
		this.limitedAmount = limitedAmount;
	}
	public String getRiskLevel() {
		return riskLevel;
	}
	public void setRiskLevel(String riskLevel) {
		this.riskLevel = riskLevel;
	}
	public String getAvailabilityDate() {
		return availabilityDate;
	}
	public void setAvailabilityDate(String availabilityDate) {
		this.availabilityDate = availabilityDate;
	}
	public String getPre_receipt() {
		return pre_receipt;
	}
	public void setPre_receipt(String pre_receipt) {
		this.pre_receipt = pre_receipt;
	}
	
	public String getCheckBank() {
		return checkBank;
	}
	public void setCheckBank(String checkBank) {
		this.checkBank = checkBank;
	}
	public String getCheckPromo() {
		return checkPromo;
	}
	public void setCheckPromo(String checkPromo) {
		this.checkPromo = checkPromo;
	}
	public String getCheckLimit() {
		return checkLimit;
	}
	public void setCheckLimit(String checkLimit) {
		this.checkLimit = checkLimit;
	}
	
	public String getCheckLimitExceed() {
		return checkLimitExceed;
	}
	public void setCheckLimitExceed(String checkLimitExceed) {
		this.checkLimitExceed = checkLimitExceed;
	}
	
	public String getCalculateCostId() {
		return calculateCostId;
	}
	public void setCalculateCostId(String calculateCostId) {
		this.calculateCostId = calculateCostId;
	}
	
	public String getAppliedPromo() {
		return appliedPromo;
	}
	public void setAppliedPromo(String appliedPromo) {
		this.appliedPromo = appliedPromo;
	}
	
	public String getConversionRate() {
		return conversionRate;
	}
	public void setConversionRate(String conversionRate) {
		this.conversionRate = conversionRate;
	}
	@Override
	public String toString() {
		return "VerifyResponseDTO [exchangeRate=" + exchangeRate + ", fees=" + fees + ", totalToPay=" + totalToPay + ", amount=" + amount + ", totalToBePay=" + totalToBePay + ", isoCurrency = " + isoCurrency + ", taxes=" + taxes + ", pricing_rule_id=" + pricing_rule_id + ", limitedAmount=" + limitedAmount + ",riskLevel=" + riskLevel + ", availabilityDate=" + availabilityDate + ", pre_receipt=" + pre_receipt + ",checkBank=" + checkBank + ",checkPromo=" + checkPromo + ",checkLimit=" + checkLimit + ",checkLimitExceed=" + checkLimitExceed + ", calculateCostId=" + calculateCostId + ", appliedPromo=" + appliedPromo +  "]";
	}
}

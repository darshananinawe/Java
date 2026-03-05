package com.api.remitGuru.webapi.entity;

public class SingxApiResponseDTO extends RemitAPIResponseDTO
{
	private String customerId;
	private String existingCustomer;
	private String corridorName;
	private String exchangeRate;
	private String singxFee;
	private String totalPayable;
	private String receiversingxFee;
	private String quoteId;
	private String baseRate;
	private String sendAmount;
	private String receiveAmount;
	private String validUntil;
	private String totalReceiveAmount;
	
	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getExistingCustomer() {
		return existingCustomer;
	}

	public void setExistingCustomer(String existingCustomer) {
		this.existingCustomer = existingCustomer;
	}
	
	public String getCorridorName() {
		return corridorName;
	}

	public void setCorridorName(String corridorName) {
		this.corridorName = corridorName;
	}

	public String getExchangeRate() {
		return exchangeRate;
	}

	public void setExchangeRate(String exchangeRate) {
		this.exchangeRate = exchangeRate;
	}

	public String getSingxFee() {
		return singxFee;
	}

	public void setSingxFee(String singxFee) {
		this.singxFee = singxFee;
	}

	public String getTotalPayable() {
		return totalPayable;
	}

	public void setTotalPayable(String totalPayable) {
		this.totalPayable = totalPayable;
	}

	public String getReceiversingxFee() {
		return receiversingxFee;
	}

	public void setReceiversingxFee(String receiversingxFee) {
		this.receiversingxFee = receiversingxFee;
	}

	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}

	public String getBaseRate() {
		return baseRate;
	}

	public void setBaseRate(String baseRate) {
		this.baseRate = baseRate;
	}

	public String getSendAmount() {
		return sendAmount;
	}

	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}

	public String getReceiveAmount() {
		return receiveAmount;
	}

	public void setReceiveAmount(String receiveAmount) {
		this.receiveAmount = receiveAmount;
	}

	public String getValidUntil() {
		return validUntil;
	}

	public void setValidUntil(String validUntil) {
		this.validUntil = validUntil;
	}
	
	public String getTotalReceiveAmount() {
		return totalReceiveAmount;
	}

	public void setTotalReceiveAmount(String totalReceiveAmount) {
		this.totalReceiveAmount = totalReceiveAmount;
	}

	@Override
	public String toString() {
		return "SingxApiResponseDTO [customerId=" + customerId + ", existingCustomer=" + existingCustomer + ", corridorName=" + corridorName + ", exchangeRate=" + exchangeRate + ", singxFee=" + singxFee + ", totalPayable=" + totalPayable + ", receiversingxFee=" + receiversingxFee + ", quoteId=" + quoteId + ", baseRate=" + baseRate + ", sendAmount=" + sendAmount + ", receiveAmount=" + receiveAmount + ", validUntil=" + validUntil + ", totalReceiveAmount=" + totalReceiveAmount +"]";
	}
}

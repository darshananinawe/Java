package com.api.remitGuru.webapi.entity;

public class LuluCreateQuoteRequestDTO extends RemitAPIRequestDTO {

	private String accessToken;

	private String sendingCountryCode;

	private String sendingCurrencyCode;

	private String receivingCountryCode;

	private String receivingCurrencyCode;

	private String sendingAmount;

	private String receivingMode;

	private String paymentMode;

	private String quoteType;

	private String instrument;

	private String isReverse;

	public String getIsReverse() {
		return isReverse;
	}

	public void setIsReverse(String isReverse) {
		this.isReverse = isReverse;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getSendingCountryCode() {
		return sendingCountryCode;
	}

	public void setSendingCountryCode(String sendingCountryCode) {
		this.sendingCountryCode = sendingCountryCode;
	}

	public String getSendingCurrencyCode() {
		return sendingCurrencyCode;
	}

	public void setSendingCurrencyCode(String sendingCurrencyCode) {
		this.sendingCurrencyCode = sendingCurrencyCode;
	}

	public String getReceivingCountryCode() {
		return receivingCountryCode;
	}

	public void setReceivingCountryCode(String receivingCountryCode) {
		this.receivingCountryCode = receivingCountryCode;
	}

	public String getReceivingCurrencyCode() {
		return receivingCurrencyCode;
	}

	public void setReceivingCurrencyCode(String receivingCurrencyCode) {
		this.receivingCurrencyCode = receivingCurrencyCode;
	}

	public String getSendingAmount() {
		return sendingAmount;
	}

	public void setSendingAmount(String sendingAmount) {
		this.sendingAmount = sendingAmount;
	}

	public String getReceivingMode() {
		return receivingMode;
	}

	public void setReceivingMode(String receivingMode) {
		this.receivingMode = receivingMode;
	}

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getQuoteType() {
		return quoteType;
	}

	public void setQuoteType(String quoteType) {
		this.quoteType = quoteType;
	}

	public String getInstrument() {
		return instrument;
	}

	public void setInstrument(String instrument) {
		this.instrument = instrument;
	}

	@Override
	public String toString() {
		return "LuluCreateQuoteRequestDTO [accessToken=" + accessToken + ", sendingCountryCode=" + sendingCountryCode + ", sendingCurrencyCode=" + sendingCurrencyCode + ", receivingCountryCode=" + receivingCountryCode + ", receivingCurrencyCode=" + receivingCurrencyCode + ", sendingAmount=" + sendingAmount + ", receivingMode=" + receivingMode
				+ ", paymentMode=" + paymentMode + ", quoteType=" + quoteType + ", instrument=" + instrument + ", isReverse=" + isReverse + "]";
	}

}

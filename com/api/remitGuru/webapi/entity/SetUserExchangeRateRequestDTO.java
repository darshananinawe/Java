package com.api.remitGuru.webapi.entity;

public class SetUserExchangeRateRequestDTO extends RemitAPIRequestDTO {
	
	private String exchangeRate;
	private String sendModeCode;
	private String programCode;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String expiryDate;
	private String sendAmount;
	private String currentExchangeRate;
	private String rateAlertType;
	
	public String getSendAmount() {
		return sendAmount;
	}

	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}

	public String getCurrentExchangeRate() {
		return currentExchangeRate;
	}

	public void setCurrentExchangeRate(String currentExchangeRate) {
		this.currentExchangeRate = currentExchangeRate;
	}

	public String getExchangeRate() {
		return exchangeRate;
	}

	public void setExchangeRate(String exchangeRate) {
		this.exchangeRate = exchangeRate;
	}


	public String getSendModeCode() {
		return sendModeCode;
	}


	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}


	public String getProgramCode() {
		return programCode;
	}


	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}


	public String getSendCountryCode() {
		return sendCountryCode;
	}


	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}


	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}


	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}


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
	
	public String getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(String expiryDate) {
		this.expiryDate = expiryDate;
	}

	public String getRateAlertType() {
		return rateAlertType;
	}

	public void setRateAlertType(String rateAlertType) {
		this.rateAlertType = rateAlertType;
	}

	@Override
	public String toString() {
		return "SetUserExchangeRateRequestDTO [exchangeRate=" + exchangeRate + ", sendModeCode=" + sendModeCode
				+ ", programCode=" + programCode + ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode="
				+ sendCurrencyCode + ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode
				+ ", expiryDate=" + expiryDate + ", sendAmount=" + sendAmount + ", currentExchangeRate="
				+ currentExchangeRate + ", rateAlertType=" + rateAlertType + "]";
	}

}

package com.api.remitGuru.webapi.entity;

public class LuluConfirmTransactionReqDTO extends RemitAPIRequestDTO {

	private String transactionRefNumber;
	private String bankRefNumber;
	private String accessToken;

	public String getTransactionRefNumber() {
		return transactionRefNumber;
	}

	public void setTransactionRefNumber(String transactionRefNumber) {
		this.transactionRefNumber = transactionRefNumber;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getBankRefNumber() {
		return bankRefNumber;
	}

	public void setBankRefNumber(String bankRefNumber) {
		this.bankRefNumber = bankRefNumber;
	}

	@Override
	public String toString() {
		return "LuluConfirmTransactionReqDTO [transactionRefNumber=" + transactionRefNumber + ", accessToken=" + accessToken + ", bankRefNumber=" + bankRefNumber + "]";
	}
}

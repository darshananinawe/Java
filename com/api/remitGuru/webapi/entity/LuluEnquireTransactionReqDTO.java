package com.api.remitGuru.webapi.entity;

public class LuluEnquireTransactionReqDTO extends RemitAPIRequestDTO  {

	private String accessToken;
	private String transactionRefNumber;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	
	public String getTransactionRefNumber() {
		return transactionRefNumber;
	}

	public void setTransactionRefNumber(String transactionRefNumber) {
		this.transactionRefNumber = transactionRefNumber;
	}

	@Override
	public String toString() {
		return "LuluEnquireTransactionReqDTO [accessToken=" + accessToken + ", transactionRefNumber="
				+ transactionRefNumber + "]";
	}

}

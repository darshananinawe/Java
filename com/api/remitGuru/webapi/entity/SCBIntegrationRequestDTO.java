package com.api.remitGuru.webapi.entity;

public class SCBIntegrationRequestDTO extends RemitAPIRequestDTO{
	private String txnRefNo;
	private String accessToken;
	private String TransactionBranch;
	private String ssoData;
	
	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getTransactionBranch() {
		return TransactionBranch;
	}

	public void setTransactionBranch(String transactionBranch) {
		TransactionBranch = transactionBranch;
	}

	public String getSsoData() {
		return ssoData;
	}

	public void setSsoData(String ssoData) {
		this.ssoData = ssoData;
	}

	@Override
	public String toString() {
		return "SCBIntegrationRequestDTO [txnRefNo=" + txnRefNo + ", accessToken=" + accessToken + ", TransactionBranch=" + TransactionBranch + ", ssoData=" + ssoData + "]";
	}
}

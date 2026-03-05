package com.api.remitGuru.webapi.entity;

public class CheckTxnIntiateRequestDTO extends RemitAPIRequestDTO {
	
	private String sendCountryCode;
	private String recvCountryCode;
	private String sendAmount;
	private String recvNickName;
	private String txnPurposeId;
	private String sourceOfFunds;
	
	public String getTxnPurposeId() {
		return txnPurposeId;
	}
	public void setTxnPurposeId(String txnPurposeId) {
		this.txnPurposeId = txnPurposeId;
	}
	public String getSourceOfFunds() {
		return sourceOfFunds;
	}
	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getRecvCountryCode() {
		return recvCountryCode;
	}
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	
	@Override
	public String toString() {
		return "CheckTxnIntiateRequestDTO [sendCountryCode=" + sendCountryCode + ", recvCountryCode=" + recvCountryCode
				+ ", sendAmount=" + sendAmount + ", recvNickName=" + recvNickName + ", txnPurposeId=" + txnPurposeId
				+ ", sourceOfFunds=" + sourceOfFunds + "]";
	}

	
}

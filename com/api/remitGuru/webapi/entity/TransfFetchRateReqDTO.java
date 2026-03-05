package com.api.remitGuru.webapi.entity;

public class TransfFetchRateReqDTO  extends RemitAPIRequestDTO {
	
	private String recvCountry;
	private String recvCurrency;
	private String sendCurrency;
	private String sendCountry;
	private String recvModeCode;
	private String sendAmount;
	private String sendCustType; 
	
	public String getRecvCountry() {
		return recvCountry;
	}
	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}
	public String getRecvCurrency() {
		return recvCurrency;
	}
	public void setRecvCurrency(String recvCurrency) {
		this.recvCurrency = recvCurrency;
	}
	public String getSendCurrency() {
		return sendCurrency;
	}
	public void setSendCurrency(String sendCurrency) {
		this.sendCurrency = sendCurrency;
	}
	public String getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}
	public String getRecvModeCode() {
		return recvModeCode;
	}
	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}
	
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	public String getSendCustType() {
		return sendCustType;
	}
	public void setSendCustType(String sendCustType) {
		this.sendCustType = sendCustType;
	}
	@Override
	public String toString() {
		return "TransfFetchRateReqDTO [recvCountry=" + recvCountry + ", recvCurrency=" + recvCurrency
				+ ", sendCurrency=" + sendCurrency + ", sendCountry=" + sendCountry + ", recvModeCode=" + recvModeCode
				+ ", sendAmount=" + sendAmount + ", sendCustType=" + sendCustType + "]";
	}
	
}

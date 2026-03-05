package com.api.remitGuru.webapi.entity;

public class TransfastCatalogRequestDTO extends RemitAPIRequestDTO {

	private String sendCountryCode;
	private String recvCountryCode;
	private String paymentModeId;
	private String recvCurrencyCode;
	private String payerId;
	private String extRefNo;
	private String cancelReasonId;
	private String custType;
	private String recvType;
	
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
	public String getPaymentModeId() {
		return paymentModeId;
	}
	public void setPaymentModeId(String paymentModeId) {
		this.paymentModeId = paymentModeId;
	}
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	public String getPayerId() {
		return payerId;
	}
	public void setPayerId(String payerId) {
		this.payerId = payerId;
	}
	public String getExtRefNo() {
		return extRefNo;
	}
	public void setExtRefNo(String extRefNo) {
		this.extRefNo = extRefNo;
	}
	public String getCancelReasonId() {
		return cancelReasonId;
	}
	public void setCancelReasonId(String cancelReasonId) {
		this.cancelReasonId = cancelReasonId;
	}
	
	public String getCustType() {
		return custType;
	}
	public void setCustType(String custType) {
		this.custType = custType;
	}
	
	public String getRecvType() {
		return recvType;
	}
	public void setRecvType(String recvType) {
		this.recvType = recvType;
	}
	
	@Override
	public String toString() {
		return "TransfastCatalogRequestDTO [sendCountryCode=" + sendCountryCode + ", recvCountryCode=" + recvCountryCode
				+ ", paymentModeId=" + paymentModeId + ", recvCurrencyCode=" + recvCurrencyCode + ", payerId=" + payerId
				+ ", extRefNo=" + extRefNo + ", cancelReasonId=" + cancelReasonId + ", custType=" + custType + ", recvType=" + recvType + "]";
	}
}

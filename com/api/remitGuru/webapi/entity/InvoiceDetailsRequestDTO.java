package com.api.remitGuru.webapi.entity;

public class InvoiceDetailsRequestDTO extends RemitAPIRequestDTO {
	
	private String companyId;
	private String userId;	
	private String invoiceNo;
	private String sendAmount;
	private String recvAmount;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendMode;
	private String programCode;
	private String deliveryOption;
	private String firPurpose;
	private String invoiceDesc;
	
	public String getCompanyId() {
		return companyId;
	}
	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getInvoiceNo() {
		return invoiceNo;
	}
	public void setInvoiceNo(String invoiceNo) {
		this.invoiceNo = invoiceNo;
	}
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	public String getRecvAmount() {
		return recvAmount;
	}
	public void setRecvAmount(String recvAmount) {
		this.recvAmount = recvAmount;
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
	public String getSendMode() {
		return sendMode;
	}
	public void setSendMode(String sendMode) {
		this.sendMode = sendMode;
	}
	public String getProgramCode() {
		return programCode;
	}
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	public String getDeliveryOption() {
		return deliveryOption;
	}
	public void setDeliveryOption(String deliveryOption) {
		this.deliveryOption = deliveryOption;
	}
	public String getFirPurpose() {
		return firPurpose;
	}
	public void setFirPurpose(String firPurpose) {
		this.firPurpose = firPurpose;
	}
	public String getInvoiceDesc() {
		return invoiceDesc;
	}
	public void setInvoiceDesc(String invoiceDesc) {
		this.invoiceDesc = invoiceDesc;
	}
	
	@Override
	public String toString() {
		return "InvoiceDetailsRequestDTO [companyId=" + companyId + ", userId=" + userId + ", invoiceNo=" + invoiceNo
				+ ", sendAmount=" + sendAmount + ", recvAmount=" + recvAmount + ", sendCountryCode=" + sendCountryCode
				+ ", sendCurrencyCode=" + sendCurrencyCode + ", recvCountryCode=" + recvCountryCode
				+ ", recvCurrencyCode=" + recvCurrencyCode + ", sendMode=" + sendMode + ", programCode=" + programCode
				+ ", deliveryOption=" + deliveryOption + ", firPurpose=" + firPurpose + ", invoiceDesc=" + invoiceDesc
				+ "]";
	}
	
	
}

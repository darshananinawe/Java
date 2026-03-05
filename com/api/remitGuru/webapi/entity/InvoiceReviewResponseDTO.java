package com.api.remitGuru.webapi.entity;

public class InvoiceReviewResponseDTO extends RemitAPIResponseDTO {
	
	private String invNumber;
	private String invSendCurrency;
	private String invRecvCurrency;
	private String invAmount;
	private String invFircPurpose;
	private String invDesc;
	private String invSendCountry;
	private String invRecvCountry;
	private String invSendModeCode;
	private String invProgramCode;
	public String getInvNumber() {
		return invNumber;
	}
	public void setInvNumber(String invNumber) {
		this.invNumber = invNumber;
	}
	public String getInvSendCurrency() {
		return invSendCurrency;
	}
	public void setInvSendCurrency(String invSendCurrency) {
		this.invSendCurrency = invSendCurrency;
	}
	public String getInvRecvCurrency() {
		return invRecvCurrency;
	}
	public void setInvRecvCurrency(String invRecvCurrency) {
		this.invRecvCurrency = invRecvCurrency;
	}
	public String getInvAmount() {
		return invAmount;
	}
	public void setInvAmount(String invAmount) {
		this.invAmount = invAmount;
	}
	public String getInvFircPurpose() {
		return invFircPurpose;
	}
	public void setInvFircPurpose(String invFircPurpose) {
		this.invFircPurpose = invFircPurpose;
	}
	public String getInvDesc() {
		return invDesc;
	}
	public void setInvDesc(String invDesc) {
		this.invDesc = invDesc;
	}
	public String getInvSendCountry() {
		return invSendCountry;
	}
	public void setInvSendCountry(String invSendCountry) {
		this.invSendCountry = invSendCountry;
	}
	public String getInvRecvCountry() {
		return invRecvCountry;
	}
	public void setInvRecvCountry(String invRecvCountry) {
		this.invRecvCountry = invRecvCountry;
	}
	public String getInvSendModeCode() {
		return invSendModeCode;
	}
	public void setInvSendModeCode(String invSendModeCode) {
		this.invSendModeCode = invSendModeCode;
	}
	public String getInvProgramCode() {
		return invProgramCode;
	}
	public void setInvProgramCode(String invProgramCode) {
		this.invProgramCode = invProgramCode;
	}
	@Override
	public String toString() {
		return "InvoiceReviewResponseDTO [invNumber=" + invNumber + ", invSendCurrency=" + invSendCurrency
				+ ", invRecvCurrency=" + invRecvCurrency + ", invAmount=" + invAmount + ", invFircPurpose="
				+ invFircPurpose + ", invDesc=" + invDesc + ", invSendCountry=" + invSendCountry + ", invRecvCountry="
				+ invRecvCountry + ", invSendModeCode=" + invSendModeCode + ", invProgramCode=" + invProgramCode + "]";
	}
}

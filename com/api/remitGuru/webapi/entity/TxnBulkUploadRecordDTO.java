package com.api.remitGuru.webapi.entity;

public class TxnBulkUploadRecordDTO {

	private String sendCountryCode;
	private String sendCurrencyCode;

	private String recvCountryCode;
	private String recvCurrencyCode;

	private String sendAmount;
	private String recvAmount;

	private String recvUserId;

	private String programCode;
	private String receiveModeCode;

	private String purpose; // User will input purpose code system to map the purpose Name
	private String sourceOfFunds;// Name/ID - Include in File - User to input SOF ID
	private String personalMsg;

	private String processingPartner;

	private String backendChargeAppliedTo; // New Field to capture "Sender" or "Receiver"

	private String payModeType1;
	private String payModeTypeAmount1;

	private String payModeType2;
	private String payModeTypeAmount2;

	private String payModeType3;
	private String payModeTypeAmount3;

	private String payModeType4;
	private String payModeTypeAmount4;

	private String payModeType5;
	private String payModeTypeAmount5;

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

	public String getRecvUserId() {
		return recvUserId;
	}

	public void setRecvUserId(String recvUserId) {
		this.recvUserId = recvUserId;
	}

	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}

	public String getReceiveModeCode() {
		return receiveModeCode;
	}

	public void setReceiveModeCode(String receiveModeCode) {
		this.receiveModeCode = receiveModeCode;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getSourceOfFunds() {
		return sourceOfFunds;
	}

	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}

	public String getPersonalMsg() {
		return personalMsg;
	}

	public void setPersonalMsg(String personalMsg) {
		this.personalMsg = personalMsg;
	}

	public String getBackendChargeAppliedTo() {
		return backendChargeAppliedTo;
	}

	public void setBackendChargeAppliedTo(String backendChargeAppliedTo) {
		this.backendChargeAppliedTo = backendChargeAppliedTo;
	}

	public String getPayModeType1() {
		return payModeType1;
	}

	public void setPayModeType1(String payModeType1) {
		this.payModeType1 = payModeType1;
	}

	public String getPayModeTypeAmount1() {
		return payModeTypeAmount1;
	}

	public void setPayModeTypeAmount1(String payModeTypeAmount1) {
		this.payModeTypeAmount1 = payModeTypeAmount1;
	}

	public String getPayModeType2() {
		return payModeType2;
	}

	public void setPayModeType2(String payModeType2) {
		this.payModeType2 = payModeType2;
	}

	public String getPayModeTypeAmount2() {
		return payModeTypeAmount2;
	}

	public void setPayModeTypeAmount2(String payModeTypeAmount2) {
		this.payModeTypeAmount2 = payModeTypeAmount2;
	}

	public String getPayModeType3() {
		return payModeType3;
	}

	public void setPayModeType3(String payModeType3) {
		this.payModeType3 = payModeType3;
	}

	public String getPayModeTypeAmount3() {
		return payModeTypeAmount3;
	}

	public void setPayModeTypeAmount3(String payModeTypeAmount3) {
		this.payModeTypeAmount3 = payModeTypeAmount3;
	}

	public String getPayModeType4() {
		return payModeType4;
	}

	public void setPayModeType4(String payModeType4) {
		this.payModeType4 = payModeType4;
	}

	public String getPayModeTypeAmount4() {
		return payModeTypeAmount4;
	}

	public void setPayModeTypeAmount4(String payModeTypeAmount4) {
		this.payModeTypeAmount4 = payModeTypeAmount4;
	}

	public String getPayModeType5() {
		return payModeType5;
	}

	public void setPayModeType5(String payModeType5) {
		this.payModeType5 = payModeType5;
	}

	public String getPayModeTypeAmount5() {
		return payModeTypeAmount5;
	}

	public void setPayModeTypeAmount5(String payModeTypeAmount5) {
		this.payModeTypeAmount5 = payModeTypeAmount5;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}

	@Override
	public String toString() {
		return "TxnBulkUploadRecordDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode + ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", sendAmount=" + sendAmount + ", recvAmount=" + recvAmount + ", recvUserId=" + recvUserId + ", programCode=" + programCode
				+ ", receiveModeCode=" + receiveModeCode + ", purpose=" + purpose + ", sourceOfFunds=" + sourceOfFunds + ", personalMsg=" + personalMsg + ", backendChargeAppliedTo=" + backendChargeAppliedTo + ", payModeType1=" + payModeType1 + ", payModeTypeAmount1=" + payModeTypeAmount1 + ", payModeType2=" + payModeType2 + ", payModeTypeAmount2="
				+ payModeTypeAmount2 + ", payModeType3=" + payModeType3 + ", payModeTypeAmount3=" + payModeTypeAmount3 + ", payModeType4=" + payModeType4 + ", payModeTypeAmount4=" + payModeTypeAmount4 + ", payModeType5=" + payModeType5 + ", payModeTypeAmount5=" + payModeTypeAmount5 + ", processingPartner=" + processingPartner + "]";
	}

}

package com.api.remitGuru.webapi.entity;

public class UserTransactionLimitDTO extends RemitAPIResponseDTO {

	private String txnAmtDailyLimit;
	private String pendingAmt;
	private String availableAmt;
	private boolean powerTranferApplicable;
	private String sendMode;
	private String programCode;
	private String isExpressEnabled;
	private String isPowerEnabled;
	
	public String getTxnAmtDailyLimit() {
		return txnAmtDailyLimit;
	}
	public void setTxnAmtDailyLimit(String txnAmtDailyLimit) {
		this.txnAmtDailyLimit = txnAmtDailyLimit;
	}
	public String getPendingAmt() {
		return pendingAmt;
	}
	public void setPendingAmt(String pendingAmt) {
		this.pendingAmt = pendingAmt;
	}
	
	public String getAvailableAmt() {
		return availableAmt;
	}
	public void setAvailableAmt(String availableAmt) {
		this.availableAmt = availableAmt;
	}
	
	public boolean isPowerTranferApplicable() {
		return powerTranferApplicable;
	}
	public void setPowerTranferApplicable(boolean powerTranferApplicable) {
		this.powerTranferApplicable = powerTranferApplicable;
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

	public String getIsExpressEnabled() {
		return isExpressEnabled;
	}
	public void setIsExpressEnabled(String isExpressEnabled) {
		this.isExpressEnabled = isExpressEnabled;
	}
	public String getIsPowerEnabled() {
		return isPowerEnabled;
	}
	public void setIsPowerEnabled(String isPowerEnabled) {
		this.isPowerEnabled = isPowerEnabled;
	}
	
	@Override
	public String toString() {
		return "UserTransactionLimitDTO [txnAmtDailyLimit=" + txnAmtDailyLimit + ", pendingAmt=" + pendingAmt
				+ ", availableAmt=" + availableAmt + ", powerTranferApplicable=" + powerTranferApplicable
				+ ", sendMode=" + sendMode + ", programCode=" + programCode + ", isExpressEnabled=" + isExpressEnabled
				+ ", isPowerEnabled=" + isPowerEnabled + "]";
	}
}

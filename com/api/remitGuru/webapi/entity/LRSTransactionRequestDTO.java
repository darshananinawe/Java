package com.api.remitGuru.webapi.entity;

public class LRSTransactionRequestDTO extends RemitAPIRequestDTO {
	
	private String userId;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String preTxnDate;
	private String preTxnAmt;
	private String preTxnRemark;
	private String lrsTxnNo;
	private String rgtn;
	private String purposeDesc;
	private String purposeCode;
	private String fcyCurrencyCode;
	private String fcyCountryCode;
	private String fcyAmount;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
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
	
	public String getPreTxnDate() {
		return preTxnDate;
	}
	public void setPreTxnDate(String preTxnDate) {
		this.preTxnDate = preTxnDate;
	}
	
	public String getPreTxnAmt() {
		return preTxnAmt;
	}
	public void setPreTxnAmt(String preTxnAmt) {
		this.preTxnAmt = preTxnAmt;
	}
	
	public String getPreTxnRemark() {
		return preTxnRemark;
	}
	public void setPreTxnRemark(String preTxnRemark) {
		this.preTxnRemark = preTxnRemark;
	}
	
	public String getLrsTxnNo() {
		return lrsTxnNo;
	}
	public void setLrsTxnNo(String lrsTxnNo) {
		this.lrsTxnNo = lrsTxnNo;
	}
	
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
	public String getPurposeDesc() {
		return purposeDesc;
	}
	public void setPurposeDesc(String purposeDesc) {
		this.purposeDesc = purposeDesc;
	}
	
	public String getPurposeCode() {
		return purposeCode;
	}
	public void setPurposeCode(String purposeCode) {
		this.purposeCode = purposeCode;
	}
	
	public String getFcyCurrencyCode() {
		return fcyCurrencyCode;
	}
	public void setFcyCurrencyCode(String fcyCurrencyCode) {
		this.fcyCurrencyCode = fcyCurrencyCode;
	}
	public String getFcyCountryCode() {
		return fcyCountryCode;
	}
	public void setFcyCountryCode(String fcyCountryCode) {
		this.fcyCountryCode = fcyCountryCode;
	}
	public String getFcyAmount() {
		return fcyAmount;
	}
	public void setFcyAmount(String fcyAmount) {
		this.fcyAmount = fcyAmount;
	}
	@Override
	public String toString() {
		return "LRSTransactionRequestDTO [userId=" + userId + ", sendCountryCode=" + sendCountryCode + ","
				+ ", sendCurrencyCode=" + sendCurrencyCode + "," + ", recvCountryCode=" + recvCountryCode +","
				+ " preTxnDate=" + preTxnDate + ", preTxnAmt=" + preTxnAmt + ", preTxnRemark=" + preTxnRemark
				+ ", lrsTxnNo="+ lrsTxnNo + ", rgtn="+rgtn+", purposeDesc="+purposeDesc+", purposeCode="+purposeCode+", fcyCurrencyCode="+fcyCurrencyCode+",fcyAmount="+fcyAmount+",fcyCountryCode="+fcyCountryCode+"]";
	}
}

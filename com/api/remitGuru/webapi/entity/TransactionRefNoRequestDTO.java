package com.api.remitGuru.webapi.entity;

public class TransactionRefNoRequestDTO extends RemitAPIRequestDTO {

	private String rgtn;
	private String txnRefNo;
	
	private String recordToken;
	private String reason;
	 
	private String wiseTransactionId;
	private String isLuluTransactionId;
	private String needAD;
	private String cashPickupPin;
	
	public String getCashPickupPin() {
		return cashPickupPin;
	}
	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}
	public String getIsLuluTransactionId() {
		return isLuluTransactionId;
	}
	public void setIsLuluTransactionId(String isLuluTransactionId) {
		this.isLuluTransactionId = isLuluTransactionId;
	}
	public String getWiseTransactionId() {
		return wiseTransactionId;
	}
	public void setWiseTransactionId(String wiseTransactionId) {
		this.wiseTransactionId = wiseTransactionId;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getTxnRefNo() {
		return txnRefNo;
	}
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}	
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	public String getReason() {
		return reason;
	}
	public void setReason(String reason) {
		this.reason = reason;
	}
	 
	public String getNeedAD() {
		return needAD;
	}
	public void setNeedAD(String needAD) {
		this.needAD = needAD;
	}
	
	@Override
	public String toString() {
		return "TransactionRefNoRequestDTO [rgtn=" + rgtn + ", txnRefNo=" + txnRefNo + ", recordToken=" + recordToken
				+ ", reason=" + reason + ", wiseTransactionId=" + wiseTransactionId + ", isLuluTransactionId="
				+ isLuluTransactionId + ", needAD=" + needAD + ", cashPickupPin=" + cashPickupPin +"]";
	}	
}

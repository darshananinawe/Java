package com.api.remitGuru.webapi.entity;

public class TransactionResponseDTO extends RemitAPIResponseDTO {
	
	private String txnId;
	private String txnRefno;
	private String rgtn;
	private String wiseTxnId;
	private String luluTxnId;
	private String partnerTransactionId;
	private String cashPickupPin;
	
	public String getCashPickupPin() {
		return cashPickupPin;
	}
	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}
	public String getLuluTxnId() {
		return luluTxnId;
	}
	public void setLuluTxnId(String luluTxnId) {
		this.luluTxnId = luluTxnId;
	}
	public String getWiseTxnId() {
		return wiseTxnId;
	}
	public void setWiseTxnId(String wiseTxnId) {
		this.wiseTxnId = wiseTxnId;
	}
	public String getTxnId() {
		return txnId;
	}
	public void setTxnId(String txnId) {
		this.txnId = txnId;
	}
	public String getTxnRefno() {
		return txnRefno;
	}
	public void setTxnRefno(String txnRefno) {
		this.txnRefno = txnRefno;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getPartnerTransactionId() {
		return partnerTransactionId;
	}
	public void setPartnerTransactionId(String partnerTransactionId) {
		this.partnerTransactionId = partnerTransactionId;
	}
	@Override
	public String toString() {
		return "TransactionResponseDTO [txnId=" + txnId + ", txnRefno=" + txnRefno + ", rgtn=" + rgtn + ", wiseTxnId="
				+ wiseTxnId + ", luluTxnId=" + luluTxnId + ", partnerTransactionId=" + partnerTransactionId  
				+ ", cashPickupPin=" + cashPickupPin +"]";
	}
}

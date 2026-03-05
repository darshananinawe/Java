package com.api.remitGuru.webapi.entity;

public class TransfastTxnRequestDTO extends RemitAPIRequestDTO {

	private String txnRefNo;
	private String paymentStatus;
	
	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	
	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}
	
	

	@Override
	public String toString() {
		return "TransfastTxnRequestDTO [txnRefNo=" + txnRefNo + ", paymentStatus=" + paymentStatus + "]";
	}
}

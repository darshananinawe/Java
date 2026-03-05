package com.api.oneRemit.benefit.entity;

public class TransactionListDTO {

	private String txnRefNo;

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	@Override
	public String toString() {
		return "TransactionListDTO [txnRefNo=" + txnRefNo + "]";
	}
}


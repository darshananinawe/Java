package com.api.remitGuru.webapi.entity;

public class TransfastStatusResponseDTO extends RemitAPIResponseDTO{
	
	private String txnStatus;
	private String txnStatusDesc;
	
	public String getTxnStatus() {
		return txnStatus;
	}
	public void setTxnStatus(String txnStatus) {
		this.txnStatus = txnStatus;
	}
	public String getTxnStatusDesc() {
		return txnStatusDesc;
	}
	public void setTxnStatusDesc(String txnStatusDesc) {
		this.txnStatusDesc = txnStatusDesc;
	}
	@Override
	public String toString() {
		return "TransfastStatusResponseDTO [txnStatus=" + txnStatus + ", txnStatusDesc=" + txnStatusDesc + "]";
	}
}

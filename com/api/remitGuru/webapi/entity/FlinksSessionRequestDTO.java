package com.api.remitGuru.webapi.entity;

public class FlinksSessionRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;
	private String txnRefNo;
	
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
	
	@Override
	public String toString() {
		return "FlinksSessionRequestDTO [rgtn=" + rgtn + ", txnRefNo=" + txnRefNo + "]";
	}
	
}

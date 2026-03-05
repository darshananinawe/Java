package com.api.remitGuru.webapi.entity;

public class FlinksSessionResponseRequestDTO extends RemitAPIRequestDTO {

	
	private String rgtn;
	private String txnRefNo;
	private String flinksResponse;
	private String flId;
	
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
	public String getFlinksResponse() {
		return flinksResponse;
	}
	public void setFlinksResponse(String flinksResponse) {
		this.flinksResponse = flinksResponse;
	}
	public String getFlId() {
		return flId;
	}
	public void setFlId(String flId) {
		this.flId = flId;
	}
	@Override
	public String toString() {
		return "FlinksSessionResponseRequestDTO [rgtn=" + rgtn + ", txnRefNo=" + txnRefNo + ", flinksResponse="
				+ flinksResponse + ", flId=" + flId + "]";
	}
	
}

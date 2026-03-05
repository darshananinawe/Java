package com.api.remitGuru.webapi.entity;

public class StaleRefundStopPaymentRequestDTO extends RemitAPIRequestDTO{
	
	private String txnRefNo;
	private String reason;
	private String loginId;
	private String statusRemark;

	public String getStatusRemark() {
		return statusRemark;
	}

	public void setStatusRemark(String statusRemark) {
		this.statusRemark = statusRemark;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	
	@Override
	public String toString() {
		return "StopPaymentRequestDTO [ txnRefNo=" + txnRefNo + ", getTxnRefNo()="
				+ getTxnRefNo()+"]";
	}

}

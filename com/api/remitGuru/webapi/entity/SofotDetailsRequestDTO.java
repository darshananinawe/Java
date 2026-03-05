package com.api.remitGuru.webapi.entity;

public class SofotDetailsRequestDTO extends RemitAPIRequestDTO {
	
	private String tranStatus;
	private String reason;
	private String transactionId;
	
	public String getTranStatus() {
		return tranStatus;
	}
	public void setTranStatus(String tranStatus) {
		this.tranStatus  = tranStatus;
	}
	
	public String getReason() {
		return reason;
	}
	public void setReason(String reason ) {
		this.reason  = reason;
	}
	
	public String getTransactionId() {
		return transactionId;
	}
	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}
	
	@Override
	public String toString() {
		return "SofotTransactionRequestDTO [tranStatus =" + tranStatus +",reason =" + reason +",transactionId ="+transactionId+"]";
	}

}

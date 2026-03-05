package com.api.oneRemit.benefit.entity;

public class AcknowledgeTransactionDTO {

	private String type;
	private String txnRefNo;
	private String gatewayName;
	private String gatewayRefNumber;
	private String action;
	private String settlementMode;
	
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getTxnRefNo() {
		return txnRefNo;
	}
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	public String getGatewayName() {
		return gatewayName;
	}
	public void setGatewayName(String gatewayName) {
		this.gatewayName = gatewayName;
	}
	public String getGatewayRefNumber() {
		return gatewayRefNumber;
	}
	public void setGatewayRefNumber(String gatewayRefNumber) {
		this.gatewayRefNumber = gatewayRefNumber;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
		
	public String getSettlementMode() {
		return settlementMode;
	}
	public void setSettlementMode(String settlementMode) {
		this.settlementMode = settlementMode;
	}
	
	@Override
	public String toString() {
		return "AcknowledgeTransactionDTO [type=" + type + ", txnRefNo=" + txnRefNo + ", gatewayName=" + gatewayName
				+ ", gatewayRefNumber=" + gatewayRefNumber + ", action=" + action + ", settlementMode=" + settlementMode
				+ "]";
	} 
}

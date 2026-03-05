package com.api.remitGuru.webapi.entity;

public class RedeemCheckResDTO extends RemitAPIResponseDTO {
	private String minTxnAmount;
	private String redeemValue;
	private String redeemflatPercFlag;
	public String getMinTxnAmount() {
		return minTxnAmount;
	}
	public void setMinTxnAmount(String minTxnAmount) {
		this.minTxnAmount = minTxnAmount;
	}
	public String getRedeemValue() {
		return redeemValue;
	}
	public void setRedeemValue(String redeemValue) {
		this.redeemValue = redeemValue;
	}
	public String getRedeemflatPercFlag() {
		return redeemflatPercFlag;
	}
	public void setRedeemflatPercFlag(String redeemflatPercFlag) {
		this.redeemflatPercFlag = redeemflatPercFlag;
	}
	@Override
	public String toString() {
		return "RedeemCheckResDTO [minTxnAmount=" + minTxnAmount + ", redeemValue=" + redeemValue
				+ ", redeemflatPercFlag=" + redeemflatPercFlag + "]";
	}
	

}

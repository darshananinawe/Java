package com.api.remitGuru.webapi.entity;

public class OneTransactionResponseDTO extends RemitAPIResponseDTO {
	
	private String txnId;
	private String txnRefno;
	private String rgtn;
	private String userId;
	private String totalFee;
	private String exRate;
	private String sendAmount;
	private String amountPayable;
	private String netRecvAmount;
	private String viaTxnId;
	private String recvNickName;
	private String senderLoginId;
	private String recvNationality;
	private String cashPickupPin;	
	
	public String getRecvNationality() {
		return recvNationality;
	}
	public void setRecvNationality(String recvNationality) {
		this.recvNationality = recvNationality;
	}
	public String getCashPickupPin() {
		return cashPickupPin;
	}
	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}
	public String getSenderLoginId() {
		return senderLoginId;
	}
	public void setSenderLoginId(String senderLoginId) {
		this.senderLoginId = senderLoginId;
	}
	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	public String getViaTxnId() {
		return viaTxnId;
	}
	public void setViaTxnId(String viaTxnId) {
		this.viaTxnId = viaTxnId;
	}
	public String getTotalFee() {
		return totalFee;
	}
	public void setTotalFee(String totalFee) {
		this.totalFee = totalFee;
	}
	public String getExRate() {
		return exRate;
	}
	public void setExRate(String exRate) {
		this.exRate = exRate;
	}
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	public String getAmountPayable() {
		return amountPayable;
	}
	public void setAmountPayable(String amountPayable) {
		this.amountPayable = amountPayable;
	}
	public String getNetRecvAmount() {
		return netRecvAmount;
	}
	public void setNetRecvAmount(String netRecvAmount) {
		this.netRecvAmount = netRecvAmount;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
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
	
	@Override
	public String toString() {
		return "OneTransactionResponseDTO [txnId=" + txnId + ", txnRefno=" + txnRefno + ", rgtn=" + rgtn + ", userId="
				+ userId + ", totalFee=" + totalFee + ", exRate=" + exRate + ", sendAmount=" + sendAmount
				+ ", amountPayable=" + amountPayable + ", netRecvAmount=" + netRecvAmount + ", viaTxnId=" + viaTxnId
				+ ", recvNickName=" + recvNickName + ",senderLoginId="+senderLoginId+ ",cashPickupPin="+cashPickupPin
				+ ",recvNationality="+recvNationality+"]";
	}
	
}

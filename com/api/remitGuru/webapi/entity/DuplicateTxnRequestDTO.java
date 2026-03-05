package com.api.remitGuru.webapi.entity;

public class DuplicateTxnRequestDTO extends RemitAPIRequestDTO {
	
	private String recvNickName;
	private String sendAmount;
	private String sendAccNo;
	private String recvAccNo;
	private String purpose;

	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	
	public String getSendAccNo() {
		return sendAccNo;
	}
	public void setSendAccNo(String sendAccNo) {
		this.sendAccNo = sendAccNo;
	}
	
	public String getRecvAccNo() {
		return recvAccNo;
	}
	public void setRecvAccNo(String recvAccNo) {
		this.recvAccNo = recvAccNo;
	}
	
	public String getPurpose() {
		return purpose;
	}
	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}
	
	@Override
	public String toString() {
		return "DuplicateTxnRequestDTO [recvNickName=" + recvNickName + ", sendAmount=" + sendAmount + ", sendAccNo=" + sendAccNo + ", recvAccNo=" + recvAccNo + ", purpose="+ purpose +",]";
	}
}

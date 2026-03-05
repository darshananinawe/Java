package com.api.remitGuru.webapi.entity;

public class SendProgramCodeRequestDTO extends RemitAPIRequestDTO {

	private String amount;
	private String recvNickName;
	private String sendAccId;
	private String achAccId;

	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}

	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}

	public String getAchAccId() {
		return achAccId;
	}

	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}
	
	@Override
	public String toString() {
		return "SendProgramCodeRequestDTO [amount=" + amount + ", recvNickName=" + recvNickName + ", sendAccId="
				+ sendAccId + ", achAccId=" + achAccId + "]";
	}
}

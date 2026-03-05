package com.api.remitGuru.webapi.entity;

public class RoutingEngineRuleRequestDTO extends RemitAPIRequestDTO {
	
	private String sendCountry;
	private String sendCurrency;
	private String recvCountry;
	private String recvCurrency;
	private String recvMode;
	private String programCode;
	private String sendModeCode;
	private String branch;
	private String entityId;
	private String senderType;
	private String receiverType;
	private String bankId;
	public String getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}
	public String getSendCurrency() {
		return sendCurrency;
	}
	public void setSendCurrency(String sendCurrency) {
		this.sendCurrency = sendCurrency;
	}
	public String getRecvCountry() {
		return recvCountry;
	}
	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}
	public String getRecvCurrency() {
		return recvCurrency;
	}
	public void setRecvCurrency(String recvCurrency) {
		this.recvCurrency = recvCurrency;
	}
	public String getRecvMode() {
		return recvMode;
	}
	public void setRecvMode(String recvMode) {
		this.recvMode = recvMode;
	}
	public String getProgramCode() {
		return programCode;
	}
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	public String getSendModeCode() {
		return sendModeCode;
	}
	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}
	public String getBranch() {
		return branch;
	}
	public void setBranch(String branch) {
		this.branch = branch;
	}
	public String getEntityId() {
		return entityId;
	}
	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}
	public String getSenderType() {
		return senderType;
	}
	public void setSenderType(String senderType) {
		this.senderType = senderType;
	}
	public String getReceiverType() {
		return receiverType;
	}
	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}
	
	public String getBankId() {
		return bankId;
	}
	public void setBankId(String bankId) {
		this.bankId = bankId;
	}
 
	@Override
	public String toString() {
		return "RoutingEngineRuleRequestDTO [sendCountry=" + sendCountry + ", sendCurrency=" + sendCurrency
				+ ", recvCountry=" + recvCountry + ", recvCurrency=" + recvCurrency + ", recvMode=" + recvMode
				+ ", programCode=" + programCode + ", sendModeCode=" + sendModeCode + ", branch=" + branch
				+ ", entityId=" + entityId + ", senderType=" + senderType + ", receiverType=" + receiverType
				+ ", bankId=" + bankId + "]";
	}
	
	
}

package com.api.remitGuru.webapi.entity;

public class RecvCurrRequestDTO extends RemitAPIRequestDTO
{
	private String sendCountry;
	private String sendCurrency;
	private String roleId;
	private String gCifId;
	private String cifId;
	private String recvCountry; 
	private String recvModeCode;
	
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
	public String getRoleId() {
		return roleId;
	}
	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}
	public String getgCifId() {
		return gCifId;
	}
	public void setgCifId(String gCifId) {
		this.gCifId = gCifId;
	}
	public String getCifId() {
		return cifId;
	}
	public void setCifId(String cifId) {
		this.cifId = cifId;
	}
	public String getRecvCountry() {
		return recvCountry;
	}
	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}
	public String getRecvModeCode() {
		return recvModeCode;
	}
	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}
	@Override
	public String toString() {
		return "RecvCurrenyRequestDTO [sendCountry=" + sendCountry + ", sendCurrency=" + sendCurrency + ", roleId="
				+ roleId + ", gCifId=" + gCifId + ", cifId=" + cifId + ", recvCountry=" + recvCountry
				+ ", recvModeCode=" + recvModeCode + "]";
	}
	
}

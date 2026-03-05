package com.api.remitGuru.webapi.entity;

public class RecvCountryRequestDTO extends RemitAPIRequestDTO {

	private String sendCountry;
	private String sendCurrency;
	private String roleId;
	private String gCifId;
	private String cifId;
	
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
	public String getRoleId() {
		return roleId;
	}
	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}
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
	
	@Override
	public String toString() {
		return "RecvCountryRequestDTO [sendCountry=" + sendCountry + ", sendCurrency=" + sendCurrency + ", roleId="
				+ roleId + "]";
	}
	
}

package com.api.remitGuru.webapi.entity;

public class RoutingRulesReqDTO extends RemitAPIRequestDTO {

	private String agencyId;
	private String branchId;
	private String sendCountry;
	private String sendCurrency;
	private String recvCountry;
	private String recvCurrency;
	private String recvMode;
	private String state;
	private String city;
	
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	public String getBranchId() {
		return branchId;
	}
	public void setBranchId(String branchId) {
		this.branchId = branchId;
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
	
	@Override
	public String toString() {
		return "RoutingRulesReqDTO [agencyId=" + agencyId + ", branchId=" + branchId + ", sendCountry=" + sendCountry
				+ ", sendCurrency=" + sendCurrency + ", recvCountry=" + recvCountry + ", recvCurrency=" + recvCurrency
				+ ", recvMode=" + recvMode + ", state=" + state + ", city=" + city + "]";
	}
}

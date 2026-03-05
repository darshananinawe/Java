package com.api.remitGuru.webapi.entity;

public class AgentAllowedRecvModesReqDTO extends RemitAPIRequestDTO {
	
	private String agencyId;
	private String recvModeCode;
	private String countryCode;
	private String currencyCode;
	private String customerType;
	
	
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	public String getRecvModeCode() {
		return recvModeCode;
	}
	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getCurrencyCode() {
		return currencyCode;
	}
	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	
	
	public String getCustomerType() {
		return customerType;
	}
	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}
	@Override
	public String toString() {
		return "AgentAllowedRecvModesReqDTO [agencyId=" + agencyId + ", recvModeCode=" + recvModeCode + ", countryCode="
				+ countryCode + ", currencyCode=" + currencyCode + ", customerType=" + customerType + "]";
	}
	 
	
	
}

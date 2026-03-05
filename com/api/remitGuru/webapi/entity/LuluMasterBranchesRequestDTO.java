package com.api.remitGuru.webapi.entity;

public class LuluMasterBranchesRequestDTO extends RemitAPIRequestDTO  {

	private String accessToken;
	private String bankId;
	private String receivingCountryCode;
	
	public String getAccessToken() {
		return accessToken;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	public String getBankId() {
		return bankId;
	}
	public void setBankId(String bankId) {
		this.bankId = bankId;
	}
	public String getReceivingCountryCode() {
		return receivingCountryCode;
	}
	public void setReceivingCountryCode(String receivingCountryCode) {
		this.receivingCountryCode = receivingCountryCode;
	}
	@Override
	public String toString() {
		return "LuluMasterBranchesRequestDTO [accessToken=" + accessToken + ", bankId=" + bankId
				+ ", receivingCountryCode=" + receivingCountryCode + "]";
	}
	

	
}

package com.api.remitGuru.webapi.entity;

public class PlaidAccountRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String plaidResponse;
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getPlaidResponse() {
		return plaidResponse;
	}
	public void setPlaidResponse(String plaidResponse) {
		this.plaidResponse = plaidResponse;
	}
	
	@Override
	public String toString() {
		return "PlaidAccountRequestDTO [loginId=" + loginId + ", plaidResponse=" + plaidResponse + "]";
	}
	
	
	

}

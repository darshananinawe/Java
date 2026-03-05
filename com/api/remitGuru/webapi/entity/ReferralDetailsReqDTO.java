package com.api.remitGuru.webapi.entity;

public class ReferralDetailsReqDTO extends RemitAPIRequestDTO{
	
	private String refToken;

	public String getRefToken() {
		return refToken;
	}

	public void setRefToken(String refToken) {
		this.refToken = refToken;
	}

	@Override
	public String toString() {
		return "ReferralDetailsReqDTO [refToken=" + refToken + "]";
	}
	
	
	

}

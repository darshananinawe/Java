package com.api.remitGuru.webapi.entity;

public class NetVerifyRequestDTO extends RemitAPIRequestDTO {

	private String netverifyResponse;

	public String getNetverifyResponse() {
		return netverifyResponse;
	}

	public void setNetverifyResponse(String netverifyResponse) {
		this.netverifyResponse = netverifyResponse;
	}

	@Override
	public String toString() {
		return "NetVerifyRequestDTO [netverifyResponse=" + netverifyResponse + "]";
	}	
}

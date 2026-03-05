package com.api.remitGuru.webapi.entity;

public class GlobalPayDataRequestDTO  extends RemitAPIRequestDTO {

	private String rgtn;
	private String globalPayResponse;
	private String globalPayId;
	
	public String getGlobalPayId() {
		return globalPayId;
	}

	public void setGlobalPayId(String globalPayId) {
		this.globalPayId = globalPayId;
	}

	public String getGlobalPayResponse() {
		return globalPayResponse;
	}

	public void setGlobalPayResponse(String globalPayResponse) {
		this.globalPayResponse = globalPayResponse;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	@Override
	public String toString() {
		return "GlobalPayDataRequestDTO [rgtn=" + rgtn + ", globalPayResponse=" + globalPayResponse + ", globalPayId="
				+ globalPayId + "]";
	}

	
}

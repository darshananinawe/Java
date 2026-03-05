package com.api.remitGuru.webapi.entity;

public class OpenBankingRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	@Override
	public String toString() {
		return "OpenBankingRequestDTO [rgtn=" + rgtn + "]";
	}

}

package com.api.remitGuru.webapi.entity;

public class TransactionAdditionalDtlsRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	@Override
	public String toString() {
		return "TransactionAdditionalDtlsRequestDTO [rgtn=" + rgtn + "]";
	}
	
}

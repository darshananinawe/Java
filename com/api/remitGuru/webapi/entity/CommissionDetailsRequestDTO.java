package com.api.remitGuru.webapi.entity;

import javax.validation.Valid;

public class CommissionDetailsRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;
	private String statusCode;
	private String remitType;
	
	@Valid  //child class validation kicks in
	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public String getRemitType() {
		return remitType;
	}

	public void setRemitType(String remitType) {
		this.remitType = remitType;
	}

	@Override
	public String toString() {
		return "PaymentDetailsRequestDTO [rgtn=" + rgtn + ", statusCode=" + statusCode + ", remitType="
				+ remitType + "]";
	}

	

}

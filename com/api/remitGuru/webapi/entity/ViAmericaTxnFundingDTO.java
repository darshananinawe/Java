package com.api.remitGuru.webapi.entity;

public class ViAmericaTxnFundingDTO extends RemitAPIRequestDTO {

	private String idPayment;
	private String name;
	private String type;

	public String getIdPayment() {
		return idPayment;
	}

	public void setIdPayment(String idPayment) {
		this.idPayment = idPayment;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return "Funding [idPayment=" + idPayment + ", name=" + name + ", type=" + type + "]";
	}

}

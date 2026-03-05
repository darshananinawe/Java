package com.api.remitGuru.webapi.entity;

public class RoutingNumberRequestDTO extends RemitAPIRequestDTO {

	private String routingNumber;
	private String countryCode;
	private String keyword;

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}	

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	@Override
	public String toString() {
		return "RoutingNumberRequestDTO [routingNumber=" + routingNumber + ", countryCode=" + countryCode + ", keyword=" + keyword + "]";
	}
	
}

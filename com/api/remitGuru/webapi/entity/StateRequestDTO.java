package com.api.remitGuru.webapi.entity;

public class StateRequestDTO extends RemitAPIRequestDTO {	

	private String countryCode;
	private String keyword;
	private String transferType;
	private String custType;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getKeyword() {
		return keyword;
	}
	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
	public String getTransferType() {
		return transferType;
	}
	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}
	
	public String getCustType() {
		return custType;
	}
	public void setCustType(String custType) {
		this.custType = custType;
	}
	
	@Override
	public String toString() {
		return "StateRequestDTO [countryCode=" + countryCode + ", keyword=" + keyword + ", transferType=" + transferType
				+ ", custType=" + custType + "]";
	}
}

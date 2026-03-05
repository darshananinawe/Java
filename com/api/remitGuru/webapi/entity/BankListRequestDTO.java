package com.api.remitGuru.webapi.entity;

public class BankListRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String state;
	private String bankName;
	private String search;
	private String keyword;
	private String bankType;
	private String sendCountryCode;
	private String custType;

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	public String getCustType() {
		return custType;
	}

	public void setCustType(String custType) {
		this.custType = custType;
	}

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public String getSearch() {
		return search;
	}

	public void setSearch(String search) {
		this.search = search;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getBankType() {
		return bankType;
	}

	public void setBankType(String bankType) {
		this.bankType = bankType;
	}

	@Override
	public String toString() {
		return "BankListRequestDTO [countryCode=" + countryCode + ", state=" + state + ", bankName=" + bankName
				+ ", search=" + search + ", keyword=" + keyword + ",bankType=" + bankType + "]";
	}
	
}

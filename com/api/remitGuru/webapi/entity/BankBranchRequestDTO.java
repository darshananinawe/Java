package com.api.remitGuru.webapi.entity;

public class BankBranchRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String branchCode;
	
	private String bankCode;
	private String bankName;
	private String stateCode;
	private String cityCode;
	private String keyword;
	private String city;
	private String bankType;
	
	private String currencyCode;
	
	public String getCurrencyCode() {
		return currencyCode;
	}
	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getBranchCode() {
		return branchCode;
	}
	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}	
	public String getBankCode() {
		return bankCode;
	}
	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public final String getCityCode() {
		return cityCode;
	}
	public final void setCityCode(String cityCode) {
		this.cityCode = cityCode;
	}
	public String getStateCode() {
		return stateCode;
	}
	public void setStateCode(String stateCode) {
		this.stateCode = stateCode;
	}

	public String getKeyword() {
		return keyword;
	}
	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
	
	public String getBankType() {
		return bankType;
	}
	public void setBankType(String bankType) {
		this.bankType = bankType;
	}
	@Override
	public String toString() {
		return "BankBranchRequestDTO [countryCode=" + countryCode + ", branchCode=" + branchCode + ", bankCode="
				+ bankCode + ", bankName=" + bankName + ", stateCode=" + stateCode + ", cityCode=" + cityCode
				+ ", keyword=" + keyword + ", city=" + city + ", bankType=" + bankType + "]";
	}
	
}

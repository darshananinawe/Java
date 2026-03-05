package com.api.remitGuru.webapi.entity;

public class CityRequestDTO extends RemitAPIRequestDTO{

	private String countryCode;
	private String stateCode;
	private String cityCode;
	private String keyword;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getStateCode() {
		return stateCode;
	}
	public void setStateCode(String stateCode) {
		this.stateCode = stateCode;
	}
	public String getCityCode() {
		return cityCode;
	}
	public void setCityCode(String cityCode) {
		this.cityCode = cityCode;
	}
	public String getKeyword() {
		return keyword;
	}
	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
	
	@Override
	public String toString() {
		return "CityRequestDTO [countryCode=" + countryCode + ", stateCode=" + stateCode + ", cityCode=" + cityCode
				+ ", keyword=" + keyword + "]";
	}
}

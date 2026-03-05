package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class GetCountryStateListDTO {

	@Mandatory(message = "countryCode is mandatory field")
    String countryCode;
    String keyword;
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
	@Override
	public String toString() {
		return "GetCountryStateListDTO [countryCode=" + countryCode + ", keyword=" + keyword + "]";
	}
	
	
	
}

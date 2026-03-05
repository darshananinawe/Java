package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class GetStateCityListDTO {

	@Mandatory(message = "countryCode is mandatory field")
    String countryCode;
	@Mandatory(message = "stateCode is mandatory field")
    String stateCode;
    String keyword;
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
	public String getKeyword() {
		return keyword;
	}
	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
	@Override
	public String toString() {
		return "GetStateCityListDTO [countryCode=" + countryCode + ", stateCode=" + stateCode + ", keyword=" + keyword
				+ "]";
	}
    
    
	
}

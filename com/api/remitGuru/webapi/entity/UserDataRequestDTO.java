package com.api.remitGuru.webapi.entity;

import java.util.Arrays;

public class UserDataRequestDTO extends RemitAPIRequestDTO {
	
	private String[] countryData;
	private String queryName;
	
	public String[] getCountryData() {
		return countryData;
	}


	public void setCountryData(String[] countryData) {
		this.countryData = countryData;
	}


	public String getQueryName() {
		return queryName;
	}


	public void setQueryName(String queryName) {
		this.queryName = queryName;
	}


	@Override
	public String toString() {
		return "CountryDataRequestDTO [countryData=" + Arrays.toString(countryData) + ", queryName=" + queryName + "]";
	}
	
 
}

package com.api.remitGuru.webapi.entity;

public class HolidayListsReqDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String holidayDate;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getHolidayDate() {
		return holidayDate;
	}
	public void setHolidayDate(String holidayDate) {
		this.holidayDate = holidayDate;
	}
	@Override
	public String toString() {
		return "HolidayListsReqDTO [countryCode=" + countryCode + ", holidayDate=" + holidayDate + "]";
	}
	
	
}

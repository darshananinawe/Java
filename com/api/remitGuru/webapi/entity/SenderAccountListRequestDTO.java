package com.api.remitGuru.webapi.entity;

public class SenderAccountListRequestDTO extends RemitAPIRequestDTO {	
	
	private String countryCode;
	private String favouriteFlag;
	private String startIndex;
	private String recordsPerRequest;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getFavouriteFlag() {
		return favouriteFlag;
	}
	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}
	public String getStartIndex() {
		return startIndex;
	}
	public void setStartIndex(String startIndex) {
		this.startIndex = startIndex;
	}
	public String getRecordsPerRequest() {
		return recordsPerRequest;
	}
	public void setRecordsPerRequest(String recordsPerRequest) {
		this.recordsPerRequest = recordsPerRequest;
	}
	
	@Override
	public String toString() {
		return "SenderAccountListRequestDTO [countryCode=" + countryCode + ", favouriteFlag=" + favouriteFlag
				+ ", startIndex=" + startIndex + ", recordsPerRequest=" + recordsPerRequest + "]";
	}
}

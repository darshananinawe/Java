package com.api.remitGuru.webapi.entity;

public class RRSTypeResponseDTO extends RemitAPIResponseDTO{
	private String rrsType;
	private String expectedDeliveryDate;
	private String expectedDeliveryDate_tz;
		
	public String getRrsType() {
		return rrsType;
	}
	public void setRrsType(String rrsType) {
		this.rrsType = rrsType;
	}
	public String getExpectedDeliveryDate() {
		return expectedDeliveryDate;
	}
	public void setExpectedDeliveryDate(String expectedDeliveryDate) {
		this.expectedDeliveryDate = expectedDeliveryDate;
	}
	public String getExpectedDeliveryDate_tz() {
		return expectedDeliveryDate_tz;
	}
	public void setExpectedDeliveryDate_tz(String expectedDeliveryDate_tz) {
		this.expectedDeliveryDate_tz = expectedDeliveryDate_tz;
	}	
}

package com.api.remitGuru.webapi.entity;

public class TxnCountRequestDTO extends RemitAPIRequestDTO {

	private String dateFrom;
	private String dateTo;
	
	public String getDateFrom() {
		return dateFrom;
	}
	public void setDateFrom(String dateFrom) {
		this.dateFrom = dateFrom;
	}
	public String getDateTo() {
		return dateTo;
	}
	public void setDateTo(String dateTo) {
		this.dateTo = dateTo;
	}
	
	@Override
	public String toString() {
		return "BannerRequestDTO [dateFrom=" + dateFrom + ", dateTo=" + dateTo +"]";
	}		
}

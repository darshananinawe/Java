
package com.api.remitGuru.webapi.entity;

public class RateFetchResponseDTO extends RemitAPIResponseDTO {

	private String competitor;
	private String date;
	private String forex;
	private String buy;
	private String sell;
	
	public String getCompetitor() {
		return competitor;
	}
	public void setCompetitor(String competitor) {
		this.competitor = competitor;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}

	public String getForex() {
		return forex;
	}
	public void setForex(String forex) {
		this.forex = forex;
	}
	public String getBuy() {
		return buy;
	}
	public void setBuy(String buy) {
		this.buy = buy;
	}
	public String getSell() {
		return sell;
	}
	public void setSell(String sell) {
		this.sell = sell;
	}
	
	@Override
	public String toString() {
		return "RateFetchResponseDTO [competitor=" + competitor + ", date=" + date + ", forex=" + forex + ", buy=" + buy + ", sell=" + sell + "]";
	}	
}

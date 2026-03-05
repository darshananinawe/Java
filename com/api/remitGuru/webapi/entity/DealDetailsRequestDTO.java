package com.api.remitGuru.webapi.entity;

public class DealDetailsRequestDTO extends RemitAPIRequestDTO {

	private String recvcountrycode;
	private String recvcurrencycode;
	private String dealmode;
	private String procpartner;
	private String dealtype;
	private String agencyId  ;
	
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	public String getRecvcountrycode() {
		return recvcountrycode;
	}
	public void setRecvcountrycode(String recvcountrycode) {
		this.recvcountrycode = recvcountrycode;
	}
	public String getRecvcurrencycode() {
		return recvcurrencycode;
	}
	public void setRecvcurrencycode(String recvcurrencycode) {
		this.recvcurrencycode = recvcurrencycode;
	}
	public String getDealmode() {
		return dealmode;
	}
	public void setDealmode(String dealmode) {
		this.dealmode = dealmode;
	}
	public String getProcpartner() {
		return procpartner;
	}
	public void setProcpartner(String procpartner) {
		this.procpartner = procpartner;
	}
	public String getDealtype() {
		return dealtype;
	}
	public void setDealtype(String dealtype) {
		this.dealtype = dealtype;
	}
	@Override
	public String toString() {
		return "DealDetailsRequestDTO [recvcountrycode=" + recvcountrycode + ", recvcurrencycode=" + recvcurrencycode
				+ ", dealmode=" + dealmode + ", procpartner=" + procpartner + ", dealtype=" + dealtype + ", agencyId="
				+ agencyId + "]";
	}
	
	
	

}

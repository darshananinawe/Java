package com.api.remitGuru.webapi.entity;

public class CustSessionEndReqDTO extends RemitAPIRequestDTO{
	
	private String logoutDateTime;	
	private String lastVisitedPage;


	public String getLogoutDateTime() {
		return logoutDateTime;
	}

	public void setLogoutDateTime(String logoutDateTime) {
		this.logoutDateTime = logoutDateTime;
	}

	public String getLastVisitedPage() {
		return lastVisitedPage;
	}

	public void setLastVisitedPage(String lastVisitedPage) {
		this.lastVisitedPage = lastVisitedPage;
	}

	@Override
	public String toString() {
		return "CustSessionEndReqDTO [logoutDateTime=" + logoutDateTime + ", lastVisitedPage=" + lastVisitedPage + "]";
	}

	
	
}

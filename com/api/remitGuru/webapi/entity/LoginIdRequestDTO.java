package com.api.remitGuru.webapi.entity;

public class LoginIdRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId ;
	
	private String searchFor = null;
	
	private String agencyId = null;

	public String getSearchFor() {
		return searchFor;
	}

	public void setSearchFor(String searchFor) {
		this.searchFor = searchFor;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	

	public String getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}

	@Override
	public String toString() {
		return "LoginIdRequestDTO [loginId=" + loginId + ", searchFor="+searchFor + ", agencyId="+agencyId+"]";
	}
	
}

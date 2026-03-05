package com.api.remitGuru.webapi.entity;

public class IndustryListRequestDTO extends UserDataListRequestDTO{
	
	private String professionId;
	
	public String getProfessionId() {
		return professionId;
	}
	public void setProfessionId(String professionId) {
		this.professionId = professionId;
	}

	@Override
	public String toString() {
		return "IndustryListRequestDTO [professionId=" + professionId + "]";
	}

}

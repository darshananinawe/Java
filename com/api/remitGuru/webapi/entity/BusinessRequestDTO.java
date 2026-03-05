package com.api.remitGuru.webapi.entity;

public class BusinessRequestDTO extends RemitAPIRequestDTO {

	private String industryId;

	public String getIndustryId() {
		return industryId;
	}

	public void setIndustryId(String industryId) {
		this.industryId = industryId;
	}

	@Override
	public String toString() {
		return "BusinessRequestDTO [industryId=" + industryId + "]";
	}
	
	
}

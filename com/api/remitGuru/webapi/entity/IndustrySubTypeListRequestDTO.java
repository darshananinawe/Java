package com.api.remitGuru.webapi.entity;

public class IndustrySubTypeListRequestDTO extends UserDataListRequestDTO{
	
	private String industryTypeId;

	public String getIndustryTypeId() {
		return industryTypeId;
	}

	public void setIndustryTypeId(String industryTypeId) {
		this.industryTypeId = industryTypeId;
	}

	@Override
	public String toString() {
		return "IndustrySubTypeListRequestDTO [industryTypeId=" + industryTypeId + "]";
	}

}

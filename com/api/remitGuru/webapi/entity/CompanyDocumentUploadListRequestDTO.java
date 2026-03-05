package com.api.remitGuru.webapi.entity;

public class CompanyDocumentUploadListRequestDTO extends UserDataListRequestDTO{
	
	private String companyTypeId;

	public String getCompanyTypeId() {
		return companyTypeId;
	}

	public void setCompanyTypeId(String companyTypeId) {
		this.companyTypeId = companyTypeId;
	}

	@Override
	public String toString() {
		return "CompanyDocumentUploadListRequestDTO [companyTypeId=" + companyTypeId + "]";
	}
	
}

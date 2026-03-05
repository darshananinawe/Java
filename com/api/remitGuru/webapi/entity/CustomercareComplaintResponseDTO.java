package com.api.remitGuru.webapi.entity;

public class CustomercareComplaintResponseDTO  extends RemitAPIResponseDTO{

	private String complaintAgencyId;

	public String getComplaintAgencyId() {
		return complaintAgencyId;
	}

	public void setComplaintAgencyId(String complaintAgencyId) {
		this.complaintAgencyId = complaintAgencyId;
	}

	@Override
	public String toString() {
		return "CustomercareComplaintResponseDTO [complaintAgencyId=" + complaintAgencyId + "]";
	}
	
	
}

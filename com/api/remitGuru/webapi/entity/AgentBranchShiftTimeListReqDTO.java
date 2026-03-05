package com.api.remitGuru.webapi.entity;

public class AgentBranchShiftTimeListReqDTO  extends RemitAPIRequestDTO {
	
	private String agencyId;
	private String branchId;
	
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	public String getBranchId() {
		return branchId;
	}
	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}
	
	@Override
	public String toString() {
		return "AgentBranchShiftTimeListReqDTO [agencyId=" + agencyId + ", branchId=" + branchId + "]";
	}
	
}

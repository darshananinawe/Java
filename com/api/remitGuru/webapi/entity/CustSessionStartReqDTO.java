package com.api.remitGuru.webapi.entity;

public class CustSessionStartReqDTO extends RemitAPIRequestDTO{
	
	private String custId;
    private String fullName;
    private String system;
    private String custType;
    private String branchSolId;
    private String loginDateTime;
    
	public String getCustId() {
		return custId;
	}
	public void setCustId(String custId) {
		this.custId = custId;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getSystem() {
		return system;
	}
	public void setSystem(String system) {
		this.system = system;
	}
	public String getCustType() {
		return custType;
	}
	public void setCustType(String custType) {
		this.custType = custType;
	}
	
	public String getBranchSolId() {
		return branchSolId;
	}
	public void setBranchSolId(String branchSolId) {
		this.branchSolId = branchSolId;
	}
	public String getLoginDateTime() {
		return loginDateTime;
	}
	public void setLoginDateTime(String loginDateTime) {
		this.loginDateTime = loginDateTime;
	}
	@Override
	public String toString() {
		return "CustSessionStartReqDTO [custId=" + custId + ", fullName=" + fullName + ", system=" + system
				+ ", custType=" + custType + ", branchSolId=" + branchSolId + ", loginDateTime=" + loginDateTime + "]";
	}
	
		
}

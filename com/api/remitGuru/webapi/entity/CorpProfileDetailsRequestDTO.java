package com.api.remitGuru.webapi.entity;

public class CorpProfileDetailsRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String roleName;
	private String companyId;
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getRoleName() {
		return roleName;
	}
	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}
	public String getCompanyId() {
		return companyId;
	}
	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}
	@Override
	public String toString() {
		return "CorpProfileDetailsRequestDTO [loginId=" + loginId + ", roleName=" + roleName + ", companyId="
				+ companyId + "]";
	}
	

}

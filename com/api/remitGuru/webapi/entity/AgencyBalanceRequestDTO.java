package com.api.remitGuru.webapi.entity;

public class AgencyBalanceRequestDTO  extends RemitAPIRequestDTO{
	
	private String agencyId;
	private String countryCode;
	private String currencyCode;
	private String claimtype;
	private String branchId;
	private String deductedFlag;
	
	public AgencyBalanceRequestDTO(String agencyId, String countryCode, String currencyCode, String claimtype,
			String branchId,String deductedFlag) {
		super();
		this.agencyId = agencyId;
		this.countryCode = countryCode;
		this.currencyCode = currencyCode;
		this.claimtype = claimtype;
		this.branchId = branchId;
		this.deductedFlag = deductedFlag;
	}
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getCurrencyCode() {
		return currencyCode;
	}
	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	public String getClaimtype() {
		return claimtype;
	}
	public void setClaimtype(String claimtype) {
		this.claimtype = claimtype;
	}
	public String getBranchId() {
		return branchId;
	}
	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}
	
	public String getDeductedFlag() {
		return deductedFlag;
	}
	public void setDeductedFlag(String deductedFlag) {
		this.deductedFlag = deductedFlag;
	}
	public AgencyBalanceRequestDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "AgencyBalanceRequestDTO [agencyId=" + agencyId + ", countryCode=" + countryCode + ", currencyCode="
				+ currencyCode + ", claimtype=" + claimtype + ", branchId=" + branchId 
				+ ", deductedFlag=" + deductedFlag + "]";
	
	
	}
	
}

package com.api.remitGuru.webapi.entity;

public class ReferralDetailsResDTO extends RemitAPIResponseDTO{
	
	private String referralFirstName;
	private String referralLastName;
	private String referralCountryCode;
	private String referralEmailId;
	private String refMobileCountryCode;
	private String refMobileNo;
	private String refStatus;
	public String getReferralFirstName() {
		return referralFirstName;
	}
	public void setReferralFirstName(String referralFirstName) {
		this.referralFirstName = referralFirstName;
	}
	public String getReferralLastName() {
		return referralLastName;
	}
	public void setReferralLastName(String referralLastName) {
		this.referralLastName = referralLastName;
	}
	public String getReferralCountryCode() {
		return referralCountryCode;
	}
	public void setReferralCountryCode(String referralCountryCode) {
		this.referralCountryCode = referralCountryCode;
	}
	public String getReferralEmailId() {
		return referralEmailId;
	}
	public void setReferralEmailId(String referralEmailId) {
		this.referralEmailId = referralEmailId;
	}
	public String getRefMobileCountryCode() {
		return refMobileCountryCode;
	}
	public void setRefMobileCountryCode(String refMobileCountryCode) {
		this.refMobileCountryCode = refMobileCountryCode;
	}
	public String getRefMobileNo() {
		return refMobileNo;
	}
	public void setRefMobileNo(String refMobileNo) {
		this.refMobileNo = refMobileNo;
	}
	public String getRefStatus() {
		return refStatus;
	}
	public void setRefStatus(String refStatus) {
		this.refStatus = refStatus;
	}
	@Override
	public String toString() {
		return "ReferralDetailsResDTO [referralFirstName=" + referralFirstName + ", referralLastName="
				+ referralLastName + ", referralCountryCode=" + referralCountryCode + ", referralEmailId="
				+ referralEmailId + ", refMobileCountryCode=" + refMobileCountryCode + ", refMobileNo=" + refMobileNo
				+ ", refStatus=" + refStatus + "]";
	}
	
	
	
	
	
	
	

}

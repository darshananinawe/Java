package com.api.remitGuru.webapi.entity;

public class FatcaAcceptFlagRequestDTO extends RemitAPIRequestDTO {

	private String isFatcaAcceptedFlag;
	private String isResidentCA;
	private String isResidentUS;
	private String tinUSA;
	private String isTaxResident;
	private String jurisdiction;
	private String taxIdNo;
	private String reason;

	public String getIsFatcaAcceptedFlag() {
		return isFatcaAcceptedFlag;
	}

	public void setIsFatcaAcceptedFlag(String isFatcaAcceptedFlag) {
		this.isFatcaAcceptedFlag = isFatcaAcceptedFlag;
	}

	public String getIsResidentCA() {
		return isResidentCA;
	}

	public void setIsResidentCA(String isResidentCA) {
		this.isResidentCA = isResidentCA;
	}

	public String getIsResidentUS() {
		return isResidentUS;
	}

	public void setIsResidentUS(String isResidentUS) {
		this.isResidentUS = isResidentUS;
	}

	public String getTinUSA() {
		return tinUSA;
	}

	public void setTinUSA(String tinUSA) {
		this.tinUSA = tinUSA;
	}

	public String getIsTaxResident() {
		return isTaxResident;
	}

	public void setIsTaxResident(String isTaxResident) {
		this.isTaxResident = isTaxResident;
	}

	public String getJurisdiction() {
		return jurisdiction;
	}

	public void setJurisdiction(String jurisdiction) {
		this.jurisdiction = jurisdiction;
	}

	public String getTaxIdNo() {
		return taxIdNo;
	}

	public void setTaxIdNo(String taxIdNo) {
		this.taxIdNo = taxIdNo;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	@Override
	public String toString() {
		return "FatcaAcceptFlagRequestDTO [isFatcaAcceptedFlag=" + isFatcaAcceptedFlag + ", isResidentCA="
				+ isResidentCA + ", isResidentUS=" + isResidentUS + ", tinUSA=" + tinUSA + ", isTaxResident="
				+ isTaxResident + ", jurisdiction=" + jurisdiction + ", taxIdNo=" + taxIdNo + ", reason=" + reason
				+ "]";
	}

}

package com.api.remitGuru.webapi.entity;

public class RoutingNumberResponseDTO extends RemitAPIResponseDTO {

	private String bankName;
	private String branchName;
	private String isYodleeSupported;
	
	public String getIsYodleeSupported() {
		return isYodleeSupported;
	}
	public void setIsYodleeSupported(String isYodleeSupported) {
		this.isYodleeSupported = isYodleeSupported;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getBranchName() {
		return branchName;
	}
	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}
	@Override
	public String toString() {
		return "RoutingNumberResponseDTO [bankName=" + bankName + ", branchName=" + branchName + ", isYodleeSupported="
				+ isYodleeSupported + "]";
	}
	
	
}

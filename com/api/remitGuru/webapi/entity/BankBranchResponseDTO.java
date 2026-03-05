package com.api.remitGuru.webapi.entity;

public class BankBranchResponseDTO extends RemitAPIResponseDTO {

	private String bankId;
	private String bankName;
	private String branchName;
	private String branchCode;
	
	private String bankCountry;
	private String bankState;
	private String bankCity;
	private String bankAddress;
	private String minAccNoLength;
	private String maxAccNoLength;
	private String bankCode;
	private String branchAddress;
	
	
	public String getBankId() {
		return bankId;
	}
	public void setBankId(String bankId) {
		this.bankId = bankId;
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
	public String getBranchCode() {
		return branchCode;
	}
	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}
	public String getBankCountry() {
		return bankCountry;
	}
	public void setBankCountry(String bankCountry) {
		this.bankCountry = bankCountry;
	}
	public String getBankState() {
		return bankState;
	}
	public void setBankState(String bankState) {
		this.bankState = bankState;
	}
	public String getBankCity() {
		return bankCity;
	}
	public void setBankCity(String bankCity) {
		this.bankCity = bankCity;
	}
	public String getBankAddress() {
		return bankAddress;
	}
	public void setBankAddress(String bankAddress) {
		this.bankAddress = bankAddress;
	}
	
	public String getMinAccNoLength() {
		return minAccNoLength;
	}
	public void setMinAccNoLength(String minAccNoLength) {
		this.minAccNoLength = minAccNoLength;
	}
	public String getMaxAccNoLength() {
		return maxAccNoLength;
	}
	public void setMaxAccNoLength(String maxAccNoLength) {
		this.maxAccNoLength = maxAccNoLength;
	}
	
	public String getBankCode() {
		return bankCode;
	}
	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}
	
	public String getBranchAddress() {
		return branchAddress;
	}
	public void setBranchAddress(String branchAddress) {
		this.branchAddress = branchAddress;
	}
	@Override
	public String toString() {
		return "BankBranchResponseDTO [bankId=" + bankId + ", bankName=" + bankName + ", branchName=" + branchName
				+ ", branchCode=" + branchCode + ", bankCountry=" + bankCountry + ", bankState=" + bankState
				+ ", bankCity=" + bankCity + ", bankAddress=" + bankAddress + ",minAccNoLength =" + minAccNoLength + ",minAccNoLength =" + maxAccNoLength + ", bankCode=" + bankCode + ", branchAddress=" + branchAddress + "]";
	}
	
}

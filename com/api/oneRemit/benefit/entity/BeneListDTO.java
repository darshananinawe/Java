package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class BeneListDTO {

	@Mandatory(message = "beneficiaryId is mandatory field")
    String beneficiaryId;
	@Mandatory(message = "beneficiaryName is mandatory field")
    String beneficiaryName;
	@Mandatory(message = "beneficiaryType is mandatory field")
    String beneficiaryType;
	@Mandatory(message = "currencyCode is mandatory field")
    String currencyCode;
	@Mandatory(message = "telephoneNumber is mandatory field")
    String telephoneNumber;
	@Mandatory(message = "address is mandatory field")
    String address;
	@Mandatory(message = "idType is mandatory field")
    String idType;
	@Mandatory(message = "idNumber is mandatory field")
    String idNumber;
	@Mandatory(message = "beneficiaryRelation is mandatory field")
    String beneficiaryRelation;
    String branchCode;
    String branchName;
    String bankName;
    String accountNumber;
    String bbranchCode;
	public String getBeneficiaryId() {
		return beneficiaryId;
	}
	public void setBeneficiaryId(String beneficiaryId) {
		this.beneficiaryId = beneficiaryId;
	}
	public String getBeneficiaryName() {
		return beneficiaryName;
	}
	public void setBeneficiaryName(String beneficiaryName) {
		this.beneficiaryName = beneficiaryName;
	}
	public String getBeneficiaryType() {
		return beneficiaryType;
	}
	public void setBeneficiaryType(String beneficiaryType) {
		this.beneficiaryType = beneficiaryType;
	}
	public String getCurrencyCode() {
		return currencyCode;
	}
	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	public String getTelephoneNumber() {
		return telephoneNumber;
	}
	public void setTelephoneNumber(String telephoneNumber) {
		this.telephoneNumber = telephoneNumber;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getIdType() {
		return idType;
	}
	public void setIdType(String idType) {
		this.idType = idType;
	}
	public String getIdNumber() {
		return idNumber;
	}
	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}
	public String getBeneficiaryRelation() {
		return beneficiaryRelation;
	}
	public void setBeneficiaryRelation(String beneficiaryRelation) {
		this.beneficiaryRelation = beneficiaryRelation;
	}
	public String getBranchCode() {
		return branchCode;
	}
	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}
	public String getBranchName() {
		return branchName;
	}
	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	public String getBbranchCode() {
		return bbranchCode;
	}
	public void setBbranchCode(String bbranchCode) {
		this.bbranchCode = bbranchCode;
	}
	@Override
	public String toString() {
		return "BeneListDTO [beneficiaryId=" + beneficiaryId + ", beneficiaryName=" + beneficiaryName
				+ ", beneficiaryType=" + beneficiaryType + ", currencyCode=" + currencyCode + ", telephoneNumber="
				+ telephoneNumber + ", address=" + address + ", idType=" + idType + ", idNumber=" + idNumber
				+ ", beneficiaryRelation=" + beneficiaryRelation + ", branchCode=" + branchCode + ", branchName="
				+ branchName + ", bankName=" + bankName + ", accountNumber=" + accountNumber + ", bbranchCode="
				+ bbranchCode + "]";
	}
	
	
	
	
}

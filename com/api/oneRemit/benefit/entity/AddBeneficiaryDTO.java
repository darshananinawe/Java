package com.api.oneRemit.benefit.entity;

public class AddBeneficiaryDTO {
	

	String tranCode;
    String countryCode;
	
    String firstName;

	String lastName;

	String middleName;
	
	String nationality;
	
    String address;

    String mobile;
	
	String accountNumber;
	
    String accountCurrency;

    String corrBankCode;
	
	String corrBankBranchCode;

	String partnerBankName;

	String branchName;
	
    String branchCode;
	
    String swiftCode;
	
    String beneficiaryAddressCountry;

	String benType;
	
    String relation;
	public String getTranCode() {
		return tranCode;
	}
	public void setTranCode(String tranCode) {
		this.tranCode = tranCode;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getMiddleName() {
		return middleName;
	}
	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}
	public String getNationality() {
		return nationality;
	}
	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	public String getAccountCurrency() {
		return accountCurrency;
	}
	public void setAccountCurrency(String accountCurrency) {
		this.accountCurrency = accountCurrency;
	}
	public String getCorrBankCode() {
		return corrBankCode;
	}
	public void setCorrBankCode(String corrBankCode) {
		this.corrBankCode = corrBankCode;
	}
	public String getCorrBankBranchCode() {
		return corrBankBranchCode;
	}
	public void setCorrBankBranchCode(String corrBankBranchCode) {
		this.corrBankBranchCode = corrBankBranchCode;
	}
	public String getPartnerBankName() {
		return partnerBankName;
	}
	public void setPartnerBankName(String partnerBankName) {
		this.partnerBankName = partnerBankName;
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
	public String getSwiftCode() {
		return swiftCode;
	}
	public void setSwiftCode(String swiftCode) {
		this.swiftCode = swiftCode;
	}
	public String getBeneficiaryAddressCountry() {
		return beneficiaryAddressCountry;
	}
	public void setBeneficiaryAddressCountry(String beneficiaryAddressCountry) {
		this.beneficiaryAddressCountry = beneficiaryAddressCountry;
	}
	public String getBenType() {
		return benType;
	}
	public void setBenType(String benType) {
		this.benType = benType;
	}
	public String getRelation() {
		return relation;
	}
	public void setRelation(String relation) {
		this.relation = relation;
	}
	@Override
	public String toString() {
		return "AddBeneficiaryDTO [tranCode=" + tranCode + ", countryCode=" + countryCode + ", firstName=" + firstName
				+ ", lastName=" + lastName + ", middleName=" + middleName + ", nationality=" + nationality
				+ ", address=" + address + ", mobile=" + mobile + ", accountNumber=" + accountNumber
				+ ", accountCurrency=" + accountCurrency + ", corrBankCode=" + corrBankCode + ", corrBankBranchCode="
				+ corrBankBranchCode + ", partnerBankName=" + partnerBankName + ", branchName=" + branchName
				+ ", branchCode=" + branchCode + ", swiftCode=" + swiftCode + ", beneficiaryAddressCountry="
				+ beneficiaryAddressCountry + ", benType=" + benType + ", relation=" + relation + "]";
	}
	
	
	
	

}

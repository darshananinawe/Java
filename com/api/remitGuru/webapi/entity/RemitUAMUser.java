package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

public class RemitUAMUser extends RemitAPIRequestDTO {

	
	@NotNull
	@NotEmpty
	private String emailId;
	@NotNull
	@NotEmpty
	private String roleType = "";

	@NotNull
	@NotEmpty
	private String roleId;

	@NotNull
	@NotEmpty
	private String loginId;
	private String password;
	private String altEmailId;
	@NotNull
	@NotEmpty
	private String firstName;
	private String middleName;
	private String lastName;
	private String countryCode = "IN";
	private String gender;
	@NotNull
	@NotEmpty
	private String dateOfBirth;
	private String telephoneNumber;
	private String fax;
	@NotNull
	@NotEmpty
	private String mobileNumber;
	private String uIDType;
	private String uIDNumber;

	private String branchCode;
	private String branchName;
	private String department;
	private String costCode;
	private String corporateId;
	private String userRefNo;
	private String operation;

	public RemitUAMUser() {
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getRoleType() {
		return roleType;
	}

	public void setRoleType(String roleType) {
		this.roleType = roleType;
	}

	public String getRoleId() {
		return roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getAltEmailId() {
		return altEmailId;
	}

	public void setAltEmailId(String altEmailId) {
		this.altEmailId = altEmailId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getMiddleName() {
		return middleName == null ? "" : middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}

	public String getLastName() {
		return lastName == null ? "" : lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getTelephoneNumber() {
		return telephoneNumber;
	}

	public void setTelephoneNumber(String telephoneNumber) {
		this.telephoneNumber = telephoneNumber;
	}

	public String getFax() {
		return fax;
	}

	public void setFax(String fax) {
		this.fax = fax;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getuIDType() {
		return uIDType;
	}

	public void setuIDType(String uIDType) {
		this.uIDType = uIDType;
	}

	public String getuIDNumber() {
		return uIDNumber;
	}

	public void setuIDNumber(String uIDNumber) {
		this.uIDNumber = uIDNumber;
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

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getCostCode() {
		return costCode;
	}

	public void setCostCode(String costCode) {
		this.costCode = costCode;
	}

	public String getCorporateId() {
		return corporateId;
	}

	public void setCorporateId(String corporateId) {
		this.corporateId = corporateId;
	}

	public String getUserRefNo() {
		return userRefNo;
	}

	public void setUserRefNo(String userRefNo) {
		this.userRefNo = userRefNo;
	}
	
	public String getOperation() {
		return null == operation ? "" : operation;
	}
	
	public void setOperation(String operation) {
		this.operation = operation;		
	}

	@Override
	public String toString() {
		return "RemitUAMUser [emailId=" + emailId + ", roleType=" + roleType + ", roleId=" + roleId + ", loginId="
				+ loginId + ", alternateEmailId=" + altEmailId + ", firstName=" + firstName
				+ ", middleName=" + middleName + ", lastName=" + lastName + ", countryCode=" + countryCode + ", gender="
				+ gender + ", dateOfBirth=" + dateOfBirth + ", telephoneNumber=" + telephoneNumber + ", fax=" + fax
				+ ", mobileNumber=" + mobileNumber + ", uIDType=" + uIDType + ", uIDNumber=" + uIDNumber
				+ ", branchCode=" + branchCode + ", branchName=" + branchName + ", department=" + department
				+ ", costCode=" + costCode + ", corporateId=" + corporateId + ", userRefNo=" + userRefNo + ", operation=" + operation + "]";
	}

}

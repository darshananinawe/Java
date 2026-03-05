package com.api.remitGuru.webapi.entity;

public class CrmLeadsRequestDTO extends RemitAPIRequestDTO{
	private String processModeValue;
	private String uniqueRefNo;
	private String customerName;
	private String customerMobileNo;
	private String otherMobileNo;
	private String mobileCountryCode;
	private String customerEmailId;
	private String countryName;
	private String Remark_Lead;
	private String Lastname;
	
	public String getProcessModeValue() {
		return processModeValue;
	}
	
	public void setProcessModeValue(String processModeValue) {
		this.processModeValue = processModeValue;
	}
	
	public String getUniqueRefNo() {
		return uniqueRefNo;
	}
	
	public void setUniqueRefNo(String uniqueRefNo) {
		
		this.uniqueRefNo = uniqueRefNo;
	}
	
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}
	
	public String getCustomerMobileNo() {
		return customerMobileNo;
	}
	
	public void setCustomerMobileNo(String customerMobileNo) {
		this.customerMobileNo = customerMobileNo;
	}
		
	public String getMobileCountryCode() {
		return mobileCountryCode;
	}
	
	public void setMobileCountryCode(String mobileCountryCode) {		
		this.mobileCountryCode = mobileCountryCode;
	}
	
	public String getCustomerEmailId() {
		return customerEmailId;
	}
	
	public void setCustomerEmailId(String customerEmailId) {
		this.customerEmailId = customerEmailId;
	}
	
	public String getCountryName() {
		return countryName;
	}
	
	public void setCountryName(String countryName) {
		this.countryName = countryName;
	}
	
	public String getRemark_Lead() {
		return Remark_Lead;
	}

	public void setRemark_Lead(String remark_Lead) {
		Remark_Lead = remark_Lead;
	}

	public String getOtherMobileNo() {
		return otherMobileNo;
	}

	public void setOtherMobileNo(String otherMobileNo) {
		this.otherMobileNo = otherMobileNo;
	}

	public String getLastname() {
		return Lastname;
	}

	public void setLastname(String lastname) {
		Lastname = lastname;
	}
	
	@Override
	public String toString() {
		return "CrmLeadsRequestDTO [processModeValue=" + processModeValue + ", uniqueRefNo=" + uniqueRefNo + ", customerName=" + customerName + ", customerMobileNo=" + customerMobileNo + ", otherMobileNo=" + otherMobileNo + ", mobileCountryCode=" + mobileCountryCode + ", customerEmailId=" + customerEmailId + ", countryName=" + countryName + ", Remark_Lead=" + Remark_Lead +  ", Lastname=" + Lastname + "]";
	}
}

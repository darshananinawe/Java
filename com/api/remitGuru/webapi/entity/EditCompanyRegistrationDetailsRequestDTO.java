package com.api.remitGuru.webapi.entity;

public class EditCompanyRegistrationDetailsRequestDTO extends RemitAPIRequestDTO {
	
	private String userId;
	private String companyDesc;
	private String companyType;
	private String paymentPurpose;
	private String paymentPurposeOther;
	private String countryOfCompRegistration;
	private String stateOfCompRegistration;
	private String cityOfCompRegistration;
	private String registerBusinessName;
	private String tradingName;
	private String dateOfIncorporation;
	private String companyRegistrationNo;
	private String landLineNumber;
	private String annualTurnOver;
	private String industryType;
	private String industrySubType;	
	private String frequencyOfPayments;
	private String sourceOfWealth;
	private String sourceOfWealthOther;
	private String sourceOfFunds;
	private String sourceOfFundsOther;
	private String website;
	private String sourceOfCustomers;
	private String physicalOffice;
	private String businessAddress;
	private String businessState;
	private String businessCity;
	private String businessZipCode;
	private String isTradingAddressSame;
	private String tradingAddress;
	private String tradingState;
	private String tradingCity;
	private String tradingZipCode;
	private String companyPANNo;
	private String companyVATNo;
	private String companyName;
	private String businessAddress1;
	private String sendCountry;
	private String mobilePhoneCode;
	private String mobileNo;
	
	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}
	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getBusinessAddress1() {
		return businessAddress1;
	}
	public void setBusinessAddress1(String businessAddress1) {
		this.businessAddress1 = businessAddress1;
	}
	public String getCountryCode() {
		return sendCountry;
	}
	public void setCountryCode(String sendCountry) {
		this.sendCountry = sendCountry;
	}
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getCompanyDesc() {
		return companyDesc;
	}
	public void setCompanyDesc(String companyDesc) {
		this.companyDesc = companyDesc;
	}
	public String getCompanyType() {
		return companyType;
	}
	public void setCompanyType(String companyType) {
		this.companyType = companyType;
	}
	public String getPaymentPurpose() {
		return paymentPurpose;
	}
	public void setPaymentPurpose(String paymentPurpose) {
		this.paymentPurpose = paymentPurpose;
	}
	public String getPaymentPurposeOther() {
		return paymentPurposeOther;
	}
	public void setPaymentPurposeOther(String paymentPurposeOther) {
		this.paymentPurposeOther = paymentPurposeOther;
	}
	public String getCountryOfCompRegistration() {
		return countryOfCompRegistration;
	}
	public void setCountryOfCompRegistration(String countryOfCompRegistration) {
		this.countryOfCompRegistration = countryOfCompRegistration;
	}
	public String getStateOfCompRegistration() {
		return stateOfCompRegistration;
	}
	public void setStateOfCompRegistration(String stateOfCompRegistration) {
		this.stateOfCompRegistration = stateOfCompRegistration;
	}
	public String getCityOfCompRegistration() {
		return cityOfCompRegistration;
	}
	public void setCityOfCompRegistration(String cityOfCompRegistration) {
		this.cityOfCompRegistration = cityOfCompRegistration;
	}
	public String getRegisterBusinessName() {
		return registerBusinessName;
	}
	public void setRegisterBusinessName(String registerBusinessName) {
		this.registerBusinessName = registerBusinessName;
	}
	public String getTradingName() {
		return tradingName;
	}
	public void setTradingName(String tradingName) {
		this.tradingName = tradingName;
	}
	public String getDateOfIncorporation() {
		return dateOfIncorporation;
	}
	public void setDateOfIncorporation(String dateOfIncorporation) {
		this.dateOfIncorporation = dateOfIncorporation;
	}
	public String getCompanyRegistrationNo() {
		return companyRegistrationNo;
	}
	public void setCompanyRegistrationNo(String companyRegistrationNo) {
		this.companyRegistrationNo = companyRegistrationNo;
	}
	public String getLandLineNumber() {
		return landLineNumber;
	}
	public void setLandLineNumber(String landLineNumber) {
		this.landLineNumber = landLineNumber;
	}
	public String getAnnualTurnOver() {
		return annualTurnOver;
	}
	public void setAnnualTurnOver(String annualTurnOver) {
		this.annualTurnOver = annualTurnOver;
	}
	public String getIndustryType() {
		return industryType;
	}
	public void setIndustryType(String industryType) {
		this.industryType = industryType;
	}
	public String getIndustrySubType() {
		return industrySubType;
	}
	public void setIndustrySubType(String industrySubType) {
		this.industrySubType = industrySubType;
	}
	public String getFrequencyOfPayments() {
		return frequencyOfPayments;
	}
	public void setFrequencyOfPayments(String frequencyOfPayments) {
		this.frequencyOfPayments = frequencyOfPayments;
	}
	public String getSourceOfWealth() {
		return sourceOfWealth;
	}
	public void setSourceOfWealth(String sourceOfWealth) {
		this.sourceOfWealth = sourceOfWealth;
	}
	public String getSourceOfWealthOther() {
		return sourceOfWealthOther;
	}
	public void setSourceOfWealthOther(String sourceOfWealthOther) {
		this.sourceOfWealthOther = sourceOfWealthOther;
	}
	public String getSourceOfFunds() {
		return sourceOfFunds;
	}
	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}
	public String getSourceOfFundsOther() {
		return sourceOfFundsOther;
	}
	public void setSourceOfFundsOther(String sourceOfFundsOther) {
		this.sourceOfFundsOther = sourceOfFundsOther;
	}
	public String getWebsite() {
		return website;
	}
	public void setWebsite(String website) {
		this.website = website;
	}
	public String getSourceOfCustomers() {
		return sourceOfCustomers;
	}
	public void setSourceOfCustomers(String sourceOfCustomers) {
		this.sourceOfCustomers = sourceOfCustomers;
	}
	public String getPhysicalOffice() {
		return physicalOffice;
	}
	public void setPhysicalOffice(String physicalOffice) {
		this.physicalOffice = physicalOffice;
	}
	public String getBusinessAddress() {
		return businessAddress;
	}
	public void setBusinessAddress(String businessAddress) {
		this.businessAddress = businessAddress;
	}
	public String getBusinessState() {
		return businessState;
	}
	public void setBusinessState(String businessState) {
		this.businessState = businessState;
	}
	public String getBusinessCity() {
		return businessCity;
	}
	public void setBusinessCity(String businessCity) {
		this.businessCity = businessCity;
	}
	public String getBusinessZipCode() {
		return businessZipCode;
	}
	public void setBusinessZipCode(String businessZipCode) {
		this.businessZipCode = businessZipCode;
	}
	public String getIsTradingAddressSame() {
		return isTradingAddressSame;
	}
	public void setIsTradingAddressSame(String isTradingAddressSame) {
		this.isTradingAddressSame = isTradingAddressSame;
	}
	public String getTradingAddress() {
		return tradingAddress;
	}
	public void setTradingAddress(String tradingAddress) {
		this.tradingAddress = tradingAddress;
	}
	public String getTradingState() {
		return tradingState;
	}
	public void setTradingState(String tradingState) {
		this.tradingState = tradingState;
	}
	public String getTradingCity() {
		return tradingCity;
	}
	public void setTradingCity(String tradingCity) {
		this.tradingCity = tradingCity;
	}
	public String getTradingZipCode() {
		return tradingZipCode;
	}
	public void setTradingZipCode(String tradingZipCode) {
		this.tradingZipCode = tradingZipCode;
	}
	public String getCompanyPANNo() {
		return companyPANNo;
	}
	public void setCompanyPANNo(String companyPANNo) {
		this.companyPANNo = companyPANNo;
	}
	public String getCompanyVATNo() {
		return companyVATNo;
	}
	public void setCompanyVATNo(String companyVATNo) {
		this.companyVATNo = companyVATNo;
	}
	
	@Override
	public String toString() {
		return "EditCompanyRegistrationDetailsRequestDTO [userId=" + userId + ", companyDesc=" + companyDesc
				+ ", companyType=" + companyType + ", paymentPurpose=" + paymentPurpose + ", paymentPurposeOther="
				+ paymentPurposeOther + ", countryOfCompRegistration=" + countryOfCompRegistration
				+ ", stateOfCompRegistration=" + stateOfCompRegistration + ", cityOfCompRegistration="
				+ cityOfCompRegistration + ", registerBusinessName=" + registerBusinessName + ", tradingName="
				+ tradingName + ", dateOfIncorporation=" + dateOfIncorporation + ", companyRegistrationNo="
				+ companyRegistrationNo + ", landLineNumber=" + landLineNumber + ", annualTurnOver=" + annualTurnOver
				+ ", industryType=" + industryType + ", industrySubType=" + industrySubType + ", frequencyOfPayments="
				+ frequencyOfPayments + ", sourceOfWealth=" + sourceOfWealth + ", sourceOfWealthOther="
				+ sourceOfWealthOther + ", sourceOfFunds=" + sourceOfFunds + ", sourceOfFundsOther="
				+ sourceOfFundsOther + ", website=" + website + ", sourceOfCustomers=" + sourceOfCustomers
				+ ", physicalOffice=" + physicalOffice + ", businessAddress=" + businessAddress + ", businessState="
				+ businessState + ", businessCity=" + businessCity + ", businessZipCode=" + businessZipCode
				+ ", isTradingAddressSame=" + isTradingAddressSame + ", tradingAddress=" + tradingAddress
				+ ", tradingState=" + tradingState + ", tradingCity=" + tradingCity + ", tradingZipCode="
				+ tradingZipCode + ", companyPANNo=" + companyPANNo + ", companyVATNo=" + companyVATNo + "]";
	}	
}

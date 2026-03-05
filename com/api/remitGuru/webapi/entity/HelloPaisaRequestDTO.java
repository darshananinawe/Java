package com.api.remitGuru.webapi.entity;

public class HelloPaisaRequestDTO extends RemitAPIRequestDTO{
	
    private String payoutType;
    private String apiType;
    private String referenceNo;
    private String foreignCurrency;
    private String foreignAmount;
    private String remitPurpose;

    private String beneficiaryFirstName;
    private String beneficiaryLastName;
    private String beneficiaryMSISDN;
    private String beneficiaryNationalityCountryISOCode;
    private String beneficiaryAccountNo;
    private String beneficiaryBranchCode;
    private String branchCode;
    private String beneficiaryBranchName;
    private String beneficiaryAddress;

    private String senderFirstName;
    private String senderLastName;
    private String senderMSISDN;
    private String senderAddress;
    private String senderAddressStreet;
    private String senderCountryCode;
    private String senderAddressCity;
    private String senderNationalityCountryISOCode;
    private String senderAddressCountry;
    private String senderCurrency;
    private String senderCountry;
    private String senderCity;
    private String senderAddressZIP;
    private String senderGender;
    private String senderProvinceState;
    private String suburb;
    private String streetNo;
    private String buildingNo;
    private String senderIdCountryISOCode;
    private String senderId;

    private String customerDateOfBirth;
    private String customerIdExpiryDate;
    private String customerNationalityCode;
    private String customerIdIssueDate;
    private String customerIDType;
    private String customerAddressCity;
    private String customerIdIssuedAt;
    private String customerAddressCountryCode;

    private String idType;
    private String payoutCountry;
    private String branchName;
    private String accountTtile; 
    private String routingCode;
    private String bankRoute;
    private String subAgent;
    private String userId;
    private String secondaryAction;
    private String dcCode;
    
    public String getDcCode() {
		return dcCode;
	}
	public void setDcCode(String dcCode) {
		this.dcCode = dcCode;
	}
	public String getSecondaryAction() {
		return secondaryAction;
	}
	public void setSecondaryAction(String secondaryAction) {
		this.secondaryAction = secondaryAction;
	}
	private String accessToken;
    
	public String getAccessToken() {
		return accessToken;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	public String getPayoutType() {
		return payoutType;
	}
	public String getApiType() {
		return apiType;
	}
	public String getReferenceNo() {
		return referenceNo;
	}
	public String getForeignCurrency() {
		return foreignCurrency;
	}
	public String getForeignAmount() {
		return foreignAmount;
	}
	public String getRemitPurpose() {
		return remitPurpose;
	}
	public String getBeneficiaryFirstName() {
		return beneficiaryFirstName;
	}
	public String getBeneficiaryLastName() {
		return beneficiaryLastName;
	}
	public String getBeneficiaryMSISDN() {
		return beneficiaryMSISDN;
	}
	public String getBeneficiaryNationalityCountryISOCode() {
		return beneficiaryNationalityCountryISOCode;
	}
	public String getBeneficiaryAccountNo() {
		return beneficiaryAccountNo;
	}
	public String getBeneficiaryBranchCode() {
		return beneficiaryBranchCode;
	}
	public String getBranchCode() {
		return branchCode;
	}
	public String getBeneficiaryBranchName() {
		return beneficiaryBranchName;
	}
	public String getBeneficiaryAddress() {
		return beneficiaryAddress;
	}
	public String getSenderFirstName() {
		return senderFirstName;
	}
	public String getSenderLastName() {
		return senderLastName;
	}
	public String getSenderMSISDN() {
		return senderMSISDN;
	}
	public String getSenderAddress() {
		return senderAddress;
	}
	public String getSenderAddressStreet() {
		return senderAddressStreet;
	}
	public String getSenderCountryCode() {
		return senderCountryCode;
	}
	public String getSenderAddressCity() {
		return senderAddressCity;
	}
	public String getSenderNationalityCountryISOCode() {
		return senderNationalityCountryISOCode;
	}
	public String getSenderAddressCountry() {
		return senderAddressCountry;
	}
	public String getSenderCurrency() {
		return senderCurrency;
	}
	public String getSenderCountry() {
		return senderCountry;
	}
	public String getSenderCity() {
		return senderCity;
	}
	public String getSenderAddressZIP() {
		return senderAddressZIP;
	}
	public String getSenderGender() {
		return senderGender;
	}
	public String getSenderProvinceState() {
		return senderProvinceState;
	}
	public String getSuburb() {
		return suburb;
	}
	public String getStreetNo() {
		return streetNo;
	}
	public String getBuildingNo() {
		return buildingNo;
	}
	public String getSenderIdCountryISOCode() {
		return senderIdCountryISOCode;
	}
	public String getSenderId() {
		return senderId;
	}
	public String getCustomerDateOfBirth() {
		return customerDateOfBirth;
	}
	public String getCustomerIdExpiryDate() {
		return customerIdExpiryDate;
	}
	public String getCustomerNationalityCode() {
		return customerNationalityCode;
	}
	public String getCustomerIdIssueDate() {
		return customerIdIssueDate;
	}
	public String getCustomerIDType() {
		return customerIDType;
	}
	public String getCustomerAddressCity() {
		return customerAddressCity;
	}
	public String getCustomerIdIssuedAt() {
		return customerIdIssuedAt;
	}
	public String getCustomerAddressCountryCode() {
		return customerAddressCountryCode;
	}
	public String getIdType() {
		return idType;
	}
	public String getPayoutCountry() {
		return payoutCountry;
	}
	public String getBranchName() {
		return branchName;
	}
	public String getAccountTtile() {
		return accountTtile;
	}
	public String getRoutingCode() {
		return routingCode;
	}
	public String getBankRoute() {
		return bankRoute;
	}
	public String getSubAgent() {
		return subAgent;
	}
	public String getUserId() {
		return userId;
	}
	public void setPayoutType(String payoutType) {
		this.payoutType = payoutType;
	}
	public void setApiType(String apiType) {
		this.apiType = apiType;
	}
	public void setReferenceNo(String referenceNo) {
		this.referenceNo = referenceNo;
	}
	public void setForeignCurrency(String foreignCurrency) {
		this.foreignCurrency = foreignCurrency;
	}
	public void setForeignAmount(String foreignAmount) {
		this.foreignAmount = foreignAmount;
	}
	public void setRemitPurpose(String remitPurpose) {
		this.remitPurpose = remitPurpose;
	}
	public void setBeneficiaryFirstName(String beneficiaryFirstName) {
		this.beneficiaryFirstName = beneficiaryFirstName;
	}
	public void setBeneficiaryLastName(String beneficiaryLastName) {
		this.beneficiaryLastName = beneficiaryLastName;
	}
	public void setBeneficiaryMSISDN(String beneficiaryMSISDN) {
		this.beneficiaryMSISDN = beneficiaryMSISDN;
	}
	public void setBeneficiaryNationalityCountryISOCode(String beneficiaryNationalityCountryISOCode) {
		this.beneficiaryNationalityCountryISOCode = beneficiaryNationalityCountryISOCode;
	}
	public void setBeneficiaryAccountNo(String beneficiaryAccountNo) {
		this.beneficiaryAccountNo = beneficiaryAccountNo;
	}
	public void setBeneficiaryBranchCode(String beneficiaryBranchCode) {
		this.beneficiaryBranchCode = beneficiaryBranchCode;
	}
	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}
	public void setBeneficiaryBranchName(String beneficiaryBranchName) {
		this.beneficiaryBranchName = beneficiaryBranchName;
	}
	public void setBeneficiaryAddress(String beneficiaryAddress) {
		this.beneficiaryAddress = beneficiaryAddress;
	}
	public void setSenderFirstName(String senderFirstName) {
		this.senderFirstName = senderFirstName;
	}
	public void setSenderLastName(String senderLastName) {
		this.senderLastName = senderLastName;
	}
	public void setSenderMSISDN(String senderMSISDN) {
		this.senderMSISDN = senderMSISDN;
	}
	public void setSenderAddress(String senderAddress) {
		this.senderAddress = senderAddress;
	}
	public void setSenderAddressStreet(String senderAddressStreet) {
		this.senderAddressStreet = senderAddressStreet;
	}
	public void setSenderCountryCode(String senderCountryCode) {
		this.senderCountryCode = senderCountryCode;
	}
	public void setSenderAddressCity(String senderAddressCity) {
		this.senderAddressCity = senderAddressCity;
	}
	public void setSenderNationalityCountryISOCode(String senderNationalityCountryISOCode) {
		this.senderNationalityCountryISOCode = senderNationalityCountryISOCode;
	}
	public void setSenderAddressCountry(String senderAddressCountry) {
		this.senderAddressCountry = senderAddressCountry;
	}
	public void setSenderCurrency(String senderCurrency) {
		this.senderCurrency = senderCurrency;
	}
	public void setSenderCountry(String senderCountry) {
		this.senderCountry = senderCountry;
	}
	public void setSenderCity(String senderCity) {
		this.senderCity = senderCity;
	}
	public void setSenderAddressZIP(String senderAddressZIP) {
		this.senderAddressZIP = senderAddressZIP;
	}
	public void setSenderGender(String senderGender) {
		this.senderGender = senderGender;
	}
	public void setSenderProvinceState(String senderProvinceState) {
		this.senderProvinceState = senderProvinceState;
	}
	public void setSuburb(String suburb) {
		this.suburb = suburb;
	}
	public void setStreetNo(String streetNo) {
		this.streetNo = streetNo;
	}
	public void setBuildingNo(String buildingNo) {
		this.buildingNo = buildingNo;
	}
	public void setSenderIdCountryISOCode(String senderIdCountryISOCode) {
		this.senderIdCountryISOCode = senderIdCountryISOCode;
	}
	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}
	public void setCustomerDateOfBirth(String customerDateOfBirth) {
		this.customerDateOfBirth = customerDateOfBirth;
	}
	public void setCustomerIdExpiryDate(String customerIdExpiryDate) {
		this.customerIdExpiryDate = customerIdExpiryDate;
	}
	public void setCustomerNationalityCode(String customerNationalityCode) {
		this.customerNationalityCode = customerNationalityCode;
	}
	public void setCustomerIdIssueDate(String customerIdIssueDate) {
		this.customerIdIssueDate = customerIdIssueDate;
	}
	public void setCustomerIDType(String customerIDType) {
		this.customerIDType = customerIDType;
	}
	public void setCustomerAddressCity(String customerAddressCity) {
		this.customerAddressCity = customerAddressCity;
	}
	public void setCustomerIdIssuedAt(String customerIdIssuedAt) {
		this.customerIdIssuedAt = customerIdIssuedAt;
	}
	public void setCustomerAddressCountryCode(String customerAddressCountryCode) {
		this.customerAddressCountryCode = customerAddressCountryCode;
	}
	public void setIdType(String idType) {
		this.idType = idType;
	}
	public void setPayoutCountry(String payoutCountry) {
		this.payoutCountry = payoutCountry;
	}
	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}
	public void setAccountTtile(String accountTtile) {
		this.accountTtile = accountTtile;
	}
	public void setRoutingCode(String routingCode) {
		this.routingCode = routingCode;
	}
	public void setBankRoute(String bankRoute) {
		this.bankRoute = bankRoute;
	}
	public void setSubAgent(String subAgent) {
		this.subAgent = subAgent;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
    
}

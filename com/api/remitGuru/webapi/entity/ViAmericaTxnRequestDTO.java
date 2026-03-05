package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class ViAmericaTxnRequestDTO extends RemitAPIRequestDTO {

	private String viaIdToken;
	private String loginId;
	private String idSenderGlobal;
	private String appVersion = "1.0.0";
	private String stateOrigin;
	private String netAmount;
	private String totalAmount;
	private ViAmericaTxnCostDTO costs;
	private RequiredDocumentInfo requiredDocumentInfo;
	private ViAmericaTxnRecipientDTO recipient;
	private ArrayList<String> additionalFields;
	private ViAmericaTxnFundingDTO funding;
	private ViAmericaTxnPayerDTO payer;
	private Kyc kyc;
	private String rgtn;
	private String transactionUUID;

	private String employerName;
	private String employerPhone;
	private String occupation;
	private String intendedUseFounds;
	private String relationship;
	private String birthDate;
	private String countryIssuerId;
	private String documentNumber;
	private String documentType;
	private String expirationDate;
	private String hasSSN;
	private String ssnNumber;
	private String stateIssuerId;
	private String termsAndConditions;
	private String phone1;
	private String industry;
	private String job;
	private String originFounds;
	private String kycRequire;
	private String customerType;
	private String transactionNumber;
	private String statusCode;
	private String statusDesc;
	private String typeOperation;
	private String extension;
	private String recvBankName;
	private String recvCountryCode;
	
	public class RequiredDocumentInfo {
		// TODO fill it later , not required for now
	}

	class Kyc {
		// TODO pass the object from jumio
	}

	public String getViaIdToken() {
		return viaIdToken;
	}

	public void setViaIdToken(String viaIdToken) {
		this.viaIdToken = viaIdToken;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}

	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}

	public String getAppVersion() {
		return appVersion;
	}

	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}

	public String getStateOrigin() {
		return stateOrigin;
	}

	public void setStateOrigin(String stateOrigin) {
		this.stateOrigin = stateOrigin;
	}

	public String getNetAmount() {
		return netAmount;
	}

	public void setNetAmount(String netAmount) {
		this.netAmount = netAmount;
	}

	public String getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(String totalAmount) {
		this.totalAmount = totalAmount;
	}

	public ViAmericaTxnCostDTO getCosts() {
		return costs;
	}

	public void setCosts(ViAmericaTxnCostDTO costs) {
		this.costs = costs;
	}

	public RequiredDocumentInfo getRequiredDocumentInfo() {
		return requiredDocumentInfo;
	}

	public void setRequiredDocumentInfo(RequiredDocumentInfo requiredDocumentInfo) {
		this.requiredDocumentInfo = requiredDocumentInfo;
	}

	public ViAmericaTxnRecipientDTO getRecipient() {
		return recipient;
	}

	public void setRecipient(ViAmericaTxnRecipientDTO recipient) {
		this.recipient = recipient;
	}

	public ArrayList<String> getAdditionalFields() {
		return additionalFields;
	}

	public void setAdditionalFields(ArrayList<String> additionalFields) {
		this.additionalFields = additionalFields;
	}

	public ViAmericaTxnFundingDTO getFunding() {
		return funding;
	}

	public void setFunding(ViAmericaTxnFundingDTO funding) {
		this.funding = funding;
	}

	public ViAmericaTxnPayerDTO getPayer() {
		return payer;
	}

	public void setPayer(ViAmericaTxnPayerDTO payer) {
		this.payer = payer;
	}

	public Kyc getKyc() {
		return kyc;
	}

	public void setKyc(Kyc kyc) {
		this.kyc = kyc;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getTransactionUUID() {
		return transactionUUID;
	}

	public void setTransactionUUID(String transactionUUID) {
		this.transactionUUID = transactionUUID;
	}

	public String getEmployerName() {
		return employerName;
	}

	public void setEmployerName(String employerName) {
		this.employerName = employerName;
	}

	public String getEmployerPhone() {
		return employerPhone;
	}

	public void setEmployerPhone(String employerPhone) {
		this.employerPhone = employerPhone;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getIntendedUseFounds() {
		return intendedUseFounds;
	}

	public void setIntendedUseFounds(String intendedUseFounds) {
		this.intendedUseFounds = intendedUseFounds;
	}

	public String getRelationship() {
		return relationship;
	}

	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}

	public String getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(String birthDate) {
		this.birthDate = birthDate;
	}

	public String getCountryIssuerId() {
		return countryIssuerId;
	}

	public void setCountryIssuerId(String countryIssuerId) {
		this.countryIssuerId = countryIssuerId;
	}

	public String getDocumentNumber() {
		return documentNumber;
	}

	public void setDocumentNumber(String documentNumber) {
		this.documentNumber = documentNumber;
	}

	public String getDocumentType() {
		return documentType;
	}

	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}

	public String getExpirationDate() {
		return expirationDate;
	}

	public void setExpirationDate(String expirationDate) {
		this.expirationDate = expirationDate;
	}

	public String getHasSSN() {
		return hasSSN;
	}

	public void setHasSSN(String hasSSN) {
		this.hasSSN = hasSSN;
	}

	public String getSsnNumber() {
		return ssnNumber;
	}

	public void setSsnNumber(String ssnNumber) {
		this.ssnNumber = ssnNumber;
	}

	public String getStateIssuerId() {
		return stateIssuerId;
	}

	public void setStateIssuerId(String stateIssuerId) {
		this.stateIssuerId = stateIssuerId;
	}

	public String getTermsAndConditions() {
		return termsAndConditions;
	}

	public void setTermsAndConditions(String termsAndConditions) {
		this.termsAndConditions = termsAndConditions;
	}

	public String getPhone1() {
		return phone1;
	}

	public void setPhone1(String phone1) {
		this.phone1 = phone1;
	}

	public String getIndustry() {
		return industry;
	}

	public void setIndustry(String industry) {
		this.industry = industry;
	}

	public String getJob() {
		return job;
	}

	public void setJob(String job) {
		this.job = job;
	}

	public String getOriginFounds() {
		return originFounds;
	}

	public void setOriginFounds(String originFounds) {
		this.originFounds = originFounds;
	}

	public String getKycRequire() {
		return kycRequire;
	}

	public void setKycRequire(String kycRequire) {
		this.kycRequire = kycRequire;
	}

	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

	public String getTransactionNumber() {
		return transactionNumber;
	}

	public void setTransactionNumber(String transactionNumber) {
		this.transactionNumber = transactionNumber;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public String getStatusDesc() {
		return statusDesc;
	}

	public void setStatusDesc(String statusDesc) {
		this.statusDesc = statusDesc;
	}

	public String getTypeOperation() {
		return typeOperation;
	}

	public void setTypeOperation(String typeOperation) {
		this.typeOperation = typeOperation;
	}

	public String getExtension() {
		return extension;
	}

	public void setExtension(String extension) {
		this.extension = extension;
	}

	public String getRecvBankName() {
		return recvBankName;
	}

	public void setRecvBankName(String recvBankName) {
		this.recvBankName = recvBankName;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
}

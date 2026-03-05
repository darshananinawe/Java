package com.api.remitGuru.webapi.entity;

public class PutInvoiceTxnRequestDTO extends RemitAPIRequestDTO{

	private String tfpin;						
	private String idNumber;				
	private String idType;						
	private String IdTypeStringReplacement;	
	private String idExpirationDate;			
	private String idDateOfIssue;				
	private String idIssuedBy;					
	private String idPlaceofIssue;				
	private String receiverAddress;				
	private String receiverOccupationId	;		
	private String remittanceReasonId;			
	private String receiverCountryIsoCode;		
	private String receiverStateId;				
	private String receiverCityId;				
	private String receiverPhoneMobile;			
	private String receiverDoB;					
	private String receiverNationalityIsoCode;	
	private String receiverGender;				
	private String receiverRelationToSender	;	
	private String formOfPaymentId;				
	private String proofOfAddressCollected;		
	private String kycVerified;	
	private String receiverCurrencyIsoCode;
	
	public String getTfpin() {
		return tfpin;
	}
	public void setTfpin(String tfpin) {
		this.tfpin = tfpin;
	}
	public String getIdNumber() {
		return idNumber;
	}
	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}
	public String getIdType() {
		return idType;
	}
	public void setIdType(String idType) {
		this.idType = idType;
	}
	public String getIdTypeStringReplacement() {
		return IdTypeStringReplacement;
	}
	public void setIdTypeStringReplacement(String idTypeStringReplacement) {
		IdTypeStringReplacement = idTypeStringReplacement;
	}
	public String getIdExpirationDate() {
		return idExpirationDate;
	}
	public void setIdExpirationDate(String idExpirationDate) {
		this.idExpirationDate = idExpirationDate;
	}
	public String getIdDateOfIssue() {
		return idDateOfIssue;
	}
	public void setIdDateOfIssue(String idDateOfIssue) {
		this.idDateOfIssue = idDateOfIssue;
	}
	public String getIdIssuedBy() {
		return idIssuedBy;
	}
	public void setIdIssuedBy(String idIssuedBy) {
		this.idIssuedBy = idIssuedBy;
	}
	public String getIdPlaceofIssue() {
		return idPlaceofIssue;
	}
	public void setIdPlaceofIssue(String idPlaceofIssue) {
		this.idPlaceofIssue = idPlaceofIssue;
	}
	public String getReceiverAddress() {
		return receiverAddress;
	}
	public void setReceiverAddress(String receiverAddress) {
		this.receiverAddress = receiverAddress;
	}
	public String getReceiverOccupationId() {
		return receiverOccupationId;
	}
	public void setReceiverOccupationId(String receiverOccupationId) {
		this.receiverOccupationId = receiverOccupationId;
	}
	public String getRemittanceReasonId() {
		return remittanceReasonId;
	}
	public void setRemittanceReasonId(String remittanceReasonId) {
		this.remittanceReasonId = remittanceReasonId;
	}
	public String getReceiverCountryIsoCode() {
		return receiverCountryIsoCode;
	}
	public void setReceiverCountryIsoCode(String receiverCountryIsoCode) {
		this.receiverCountryIsoCode = receiverCountryIsoCode;
	}
	public String getReceiverStateId() {
		return receiverStateId;
	}
	public void setReceiverStateId(String receiverStateId) {
		this.receiverStateId = receiverStateId;
	}
	public String getReceiverCityId() {
		return receiverCityId;
	}
	public void setReceiverCityId(String receiverCityId) {
		this.receiverCityId = receiverCityId;
	}
	public String getReceiverPhoneMobile() {
		return receiverPhoneMobile;
	}
	public void setReceiverPhoneMobile(String receiverPhoneMobile) {
		this.receiverPhoneMobile = receiverPhoneMobile;
	}
	public String getReceiverDoB() {
		return receiverDoB;
	}
	public void setReceiverDoB(String receiverDoB) {
		this.receiverDoB = receiverDoB;
	}
	public String getReceiverNationalityIsoCode() {
		return receiverNationalityIsoCode;
	}
	public void setReceiverNationalityIsoCode(String receiverNationalityIsoCode) {
		this.receiverNationalityIsoCode = receiverNationalityIsoCode;
	}
	public String getReceiverGender() {
		return receiverGender;
	}
	public void setReceiverGender(String receiverGender) {
		this.receiverGender = receiverGender;
	}
	public String getReceiverRelationToSender() {
		return receiverRelationToSender;
	}
	public void setReceiverRelationToSender(String receiverRelationToSender) {
		this.receiverRelationToSender = receiverRelationToSender;
	}
	public String getFormOfPaymentId() {
		return formOfPaymentId;
	}
	public void setFormOfPaymentId(String formOfPaymentId) {
		this.formOfPaymentId = formOfPaymentId;
	}
	public String getProofOfAddressCollected() {
		return proofOfAddressCollected;
	}
	public void setProofOfAddressCollected(String proofOfAddressCollected) {
		this.proofOfAddressCollected = proofOfAddressCollected;
	}
	public String getKycVerified() {
		return kycVerified;
	}
	public void setKycVerified(String kycVerified) {
		this.kycVerified = kycVerified;
	}
	public String getReceiverCurrencyIsoCode() {
		return receiverCurrencyIsoCode;
	}
	public void setReceiverCurrencyIsoCode(String receiverCurrencyIsoCode) {
		this.receiverCurrencyIsoCode = receiverCurrencyIsoCode;
	}
	@Override
	public String toString() {
		return "PutInvoiceTxnRequestDTO [tfpin=" + tfpin + ", idNumber=" + idNumber + ", idType=" + idType
				+ ", IdTypeStringReplacement=" + IdTypeStringReplacement + ", idExpirationDate=" + idExpirationDate
				+ ", idDateOfIssue=" + idDateOfIssue + ", idIssuedBy=" + idIssuedBy + ", idPlaceofIssue="
				+ idPlaceofIssue + ", receiverAddress=" + receiverAddress + ", receiverOccupationId="
				+ receiverOccupationId + ", remittanceReasonId=" + remittanceReasonId + ", receiverCountryIsoCode="
				+ receiverCountryIsoCode + ", receiverStateId=" + receiverStateId + ", receiverCityId=" + receiverCityId
				+ ", receiverPhoneMobile=" + receiverPhoneMobile + ", receiverDoB=" + receiverDoB
				+ ", receiverNationalityIsoCode=" + receiverNationalityIsoCode + ", receiverGender=" + receiverGender
				+ ", receiverRelationToSender=" + receiverRelationToSender + ", formOfPaymentId=" + formOfPaymentId
				+ ", proofOfAddressCollected=" + proofOfAddressCollected + ", kycVerified=" + kycVerified
				+ ", receiverCurrencyIsoCode=" + receiverCurrencyIsoCode + "]";
	}
}

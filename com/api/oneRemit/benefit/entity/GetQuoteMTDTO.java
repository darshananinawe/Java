package com.api.oneRemit.benefit.entity;

import javax.validation.Valid;

import com.api.oneRemit.benefit.validations.Mandatory;

public class GetQuoteMTDTO {
	
	//@Mandatory(message = "corrBankCode is mandatory field")
	String corrBankCode;
	@Mandatory(message = "deliveryType is mandatory field")
    String deliveryType;
	//@Mandatory(message = "disbursmentMode is mandatory field")
    String disbursmentMode;
	@Mandatory(message = "amount is mandatory field")
	String amount;
	@Valid
    BranchSenderCountryDTO sendCountry;
	@Valid
    BranchReceiverCountryDTO recvCountry;
	@Mandatory(message = "typeOfQuote is mandatory field")
    String typeOfQuote;
	@Mandatory(message = "typeOfService is mandatory field")
    String typeOfService;
	//@Mandatory(message = "beneficiaryId is mandatory field")
	String beneficiaryId;
	public String getCorrBankCode() {
		return corrBankCode;
	}
	public void setCorrBankCode(String corrBankCode) {
		this.corrBankCode = corrBankCode;
	}
	public String getDeliveryType() {
		return deliveryType;
	}
	public void setDeliveryType(String deliveryType) {
		this.deliveryType = deliveryType;
	}
	public String getDisbursmentMode() {
		return disbursmentMode;
	}
	public void setDisbursmentMode(String disbursmentMode) {
		this.disbursmentMode = disbursmentMode;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public BranchSenderCountryDTO getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(BranchSenderCountryDTO sendCountry) {
		this.sendCountry = sendCountry;
	}
	public BranchReceiverCountryDTO getRecvCountry() {
		return recvCountry;
	}
	public void setRecvCountry(BranchReceiverCountryDTO recvCountry) {
		this.recvCountry = recvCountry;
	}
	public String getTypeOfQuote() {
		return typeOfQuote;
	}
	public void setTypeOfQuote(String typeOfQuote) {
		this.typeOfQuote = typeOfQuote;
	}
	public String getTypeOfService() {
		return typeOfService;
	}
	public void setTypeOfService(String typeOfService) {
		this.typeOfService = typeOfService;
	}
	public String getBeneficiaryId() {
		return beneficiaryId;
	}
	public void setBeneficiaryId(String beneficiaryId) {
		this.beneficiaryId = beneficiaryId;
	}
	@Override
	public String toString() {
		return "GetQuoteMTDTO [corrBankCode=" + corrBankCode + ", deliveryType=" + deliveryType + ", disbursmentMode="
				+ disbursmentMode + ", amount=" + amount + ", sendCountry=" + sendCountry + ", recvCountry="
				+ recvCountry + ", typeOfQuote=" + typeOfQuote + ", typeOfService=" + typeOfService + ", beneficiaryId="
				+ beneficiaryId + "]";
	}
	
}

package com.api.remitGuru.webapi.entity;

public class ViAmericaTxnPayerDTO extends RemitAPIRequestDTO {

	private String countryId;
	private String subDivisionCode;
	private String cityId;
	private String deliveryMode;
	private String deliveryName;
	private String currencyMode;
	private String currencyISO;
	private String id;
	private String paymentLocationCode;
	private String paymentLocationName;
	private String payerName;
	private String processedByCode;
	private String accountType;
	private String accountNumber;
	private String location;
	private String networkPayment;
	private String addressBranch;

	public String getCountryId() {
		return countryId;
	}

	public void setCountryId(String countryId) {
		this.countryId = countryId;
	}

	public String getSubDivisionCode() {
		return subDivisionCode;
	}

	public void setSubDivisionCode(String subDivisionCode) {
		this.subDivisionCode = subDivisionCode;
	}

	public String getCityId() {
		return cityId;
	}

	public void setCityId(String cityId) {
		this.cityId = cityId;
	}

	public String getDeliveryMode() {
		return deliveryMode;
	}

	public void setDeliveryMode(String deliveryMode) {
		this.deliveryMode = deliveryMode;
	}

	public String getDeliveryName() {
		return deliveryName;
	}

	public void setDeliveryName(String deliveryName) {
		this.deliveryName = deliveryName;
	}

	public String getCurrencyMode() {
		return currencyMode;
	}

	public void setCurrencyMode(String currencyMode) {
		this.currencyMode = currencyMode;
	}

	public String getCurrencyISO() {
		return currencyISO;
	}

	public void setCurrencyISO(String currencyISO) {
		this.currencyISO = currencyISO;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPaymentLocationCode() {
		return paymentLocationCode;
	}

	public void setPaymentLocationCode(String paymentLocationCode) {
		this.paymentLocationCode = paymentLocationCode;
	}

	public String getPaymentLocationName() {
		return paymentLocationName;
	}

	public void setPaymentLocationName(String paymentLocationName) {
		this.paymentLocationName = paymentLocationName;
	}

	public String getPayerName() {
		return payerName;
	}

	public void setPayerName(String payerName) {
		this.payerName = payerName;
	}

	public String getProcessedByCode() {
		return processedByCode;
	}

	public void setProcessedByCode(String processedByCode) {
		this.processedByCode = processedByCode;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getNetworkPayment() {
		return networkPayment;
	}

	public void setNetworkPayment(String networkPayment) {
		this.networkPayment = networkPayment;
	}

	public String getAddressBranch() {
		return addressBranch;
	}

	public void setAddressBranch(String addressBranch) {
		this.addressBranch = addressBranch;
	}

	@Override
	public String toString() {
		return "Payer [countryId=" + countryId + ", subDivisionCode=" + subDivisionCode + ", cityId=" + cityId + ", deliveryMode=" + deliveryMode + ", deliveryName=" + deliveryName + ", currencyMode=" + currencyMode + ", currencyISO=" + currencyISO + ", id=" + id + ", paymentLocationCode=" + paymentLocationCode + ", paymentLocationName="
				+ paymentLocationName + ", payerName=" + payerName + ", processedByCode=" + processedByCode + ", accountType=" + accountType + ", accountNumber=" + accountNumber + ", location=" + location + ", networkPayment=" + networkPayment + ", addressBranch=" + addressBranch + "]";
	}

}

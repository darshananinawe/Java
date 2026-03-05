package com.api.remitGuru.webapi.entity;

public class ViapagosRequestDTO extends RemitAPIRequestDTO
{
	private String transactionNumber;
	private String payerInternalTransactionNumber;
	private String cashierProcessPayment;
	private String identificationType;
	private String identificationDesc;
	private String identificationNumber;
	private String phone;
	private String paymentDate;
	private String locationCity;
	private String locationStateISO;
	private String locationCode;
	private String locationLongitude;
	private String locationLatitude;
	private String settlementAmount;
	private String settlementRate;
	private String settlementCurrencyIso;
	private String viaIdToken;
	private String rgtn;
	
	public String getTransactionNumber() {
		return transactionNumber;
	}
	public void setTransactionNumber(String transactionNumber) {
		this.transactionNumber = transactionNumber;
	}
	public String getPayerInternalTransactionNumber() {
		return payerInternalTransactionNumber;
	}
	public void setPayerInternalTransactionNumber(String payerInternalTransactionNumber) {
		this.payerInternalTransactionNumber = payerInternalTransactionNumber;
	}
	public String getCashierProcessPayment() {
		return cashierProcessPayment;
	}
	public void setCashierProcessPayment(String cashierProcessPayment) {
		this.cashierProcessPayment = cashierProcessPayment;
	}
	public String getIdentificationType() {
		return identificationType;
	}
	public void setIdentificationType(String identificationType) {
		this.identificationType = identificationType;
	}
	public String getIdentificationDesc() {
		return identificationDesc;
	}
	public void setIdentificationDesc(String identificationDesc) {
		this.identificationDesc = identificationDesc;
	}
	public String getIdentificationNumber() {
		return identificationNumber;
	}
	public void setIdentificationNumber(String identificationNumber) {
		this.identificationNumber = identificationNumber;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getPaymentDate() {
		return paymentDate;
	}
	public void setPaymentDate(String paymentDate) {
		this.paymentDate = paymentDate;
	}
	public String getLocationCity() {
		return locationCity;
	}
	public void setLocationCity(String locationCity) {
		this.locationCity = locationCity;
	}
	public String getLocationStateISO() {
		return locationStateISO;
	}
	public void setLocationStateISO(String locationStateISO) {
		this.locationStateISO = locationStateISO;
	}
	public String getLocationCode() {
		return locationCode;
	}
	public void setLocationCode(String locationCode) {
		this.locationCode = locationCode;
	}
	public String getLocationLongitude() {
		return locationLongitude;
	}
	public void setLocationLongitude(String locationLongitude) {
		this.locationLongitude = locationLongitude;
	}
	public String getLocationLatitude() {
		return locationLatitude;
	}
	public void setLocationLatitude(String locationLatitude) {
		this.locationLatitude = locationLatitude;
	}
	public String getSettlementAmount() {
		return settlementAmount;
	}
	public void setSettlementAmount(String settlementAmount) {
		this.settlementAmount = settlementAmount;
	}
	public String getSettlementRate() {
		return settlementRate;
	}
	public void setSettlementRate(String settlementRate) {
		this.settlementRate = settlementRate;
	}
	public String getSettlementCurrencyIso() {
		return settlementCurrencyIso;
	}
	public void setSettlementCurrencyIso(String settlementCurrencyIso) {
		this.settlementCurrencyIso = settlementCurrencyIso;
	}
	public String getViaIdToken() {
		return viaIdToken;
	}
	public void setViaIdToken(String viaIdToken) {
		this.viaIdToken = viaIdToken;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
}

package com.api.remitGuru.webapi.entity;

public class BookExtTransactionRequestDTO extends RemitAPIRequestDTO {

	private String cardNo;
	private String cardHolderName;
	private String serviceCode;
	private String expirationDate;
	private String rgtn;
	private String txnRefNo;
	private String cardType;
	private String currency;
	private String amount;
	
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getCurrency() {
		return currency;
	}
	public void setCurrency(String currency) {
		this.currency = currency;
	}
	public String getCardType() {
		return cardType;
	}
	public void setCardType(String cardType) {
		this.cardType = cardType;
	}	
	public String getTxnRefNo() {
		return txnRefNo;
	}
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	public String getCardNo() {
		return cardNo;
	}
	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
	public String getCardHolderName() {
		return cardHolderName;
	}
	public void setCardHolderName(String cardHolderName) {
		this.cardHolderName = cardHolderName;
	}
	public String getServiceCode() {
		return serviceCode;
	}
	public void setServiceCode(String serviceCode) {
		this.serviceCode = serviceCode;
	}
	public String getExpirationDate() {
		return expirationDate;
	}
	public void setExpirationDate(String expirationDate) {
		this.expirationDate = expirationDate;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
	
	@Override
	public String toString() {
		return "BookPCITransactionRequestDTO [ cardHolderName=" + cardHolderName + ", serviceCode="
				+ serviceCode + ", expirationDate=" + expirationDate + ", rgtn=" + rgtn + "]";
	}
	
	
	
}

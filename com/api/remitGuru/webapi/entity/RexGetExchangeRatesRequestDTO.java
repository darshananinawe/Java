package com.api.remitGuru.webapi.entity;

public class RexGetExchangeRatesRequestDTO extends RemitAPIRequestDTO {

	private String destinationCurrency;
	private String sourceCurrency;
	private String productID;

	public String getDestinationCurrency() {
		return destinationCurrency;
	}

	public void setDestinationCurrency(String destinationCurrency) {
		this.destinationCurrency = destinationCurrency;
	}

	public String getSourceCurrency() {
		return sourceCurrency;
	}

	public void setSourceCurrency(String sourceCurrency) {
		this.sourceCurrency = sourceCurrency;
	}

	public String getProductID() {
		return productID;
	}

	public void setProductID(String productID) {
		this.productID = productID;
	}

	@Override
	public String toString() {
		return "RexGetExchangeRatesRequestDTO [destinationCurrency=" + destinationCurrency + ", sourceCurrency=" + sourceCurrency + ", productID=" + productID + "]";
	}

}

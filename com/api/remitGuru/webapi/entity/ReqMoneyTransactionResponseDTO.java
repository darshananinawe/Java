package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class ReqMoneyTransactionResponseDTO extends RemitAPIResponseDTO {

	private ArrayList<?> responseData;
	private ArrayList<?> currencyWiseData;
	private String hasNext;
	
	public ArrayList<?> getCurrencyWiseData() {
		return currencyWiseData;
	}
	public void setCurrencyWiseData(ArrayList<?> currencyWiseData) {
		this.currencyWiseData = currencyWiseData;
	}
	public ArrayList<?> getResponseData() {
		return responseData;
	}
	public void setResponseData(ArrayList<?> responseData) {
		this.responseData = responseData;
	}
	public String getHasNext() {
		return hasNext;
	}
	public void setHasNext(String hasNext) {
		this.hasNext = hasNext;
	}
	@Override
	public String toString() {
		return "ReqMoneyTransactionResponseDTO [responseData=" + responseData + ", currencyWiseData=" + currencyWiseData
				+ ", hasNext=" + hasNext + "]";
	}
	
	


	
	
	
}

package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class WiseBankDepositeDetailsResponseDTO extends RemitAPIResponseDTO {
	
	private String wiseTransactionId;
	private ArrayList<?> responseData;
	private String hasNext;
	
	
	public String getWiseTransactionId() {
		return wiseTransactionId;
	}
	public void setWiseTransactionId(String wiseTransactionId) {
		this.wiseTransactionId = wiseTransactionId;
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
		return "WiseBankDepositeDetailsResponseDTO [wiseTransactionId=" + wiseTransactionId + ", responseData="
				+ responseData + ", hasNext=" + hasNext + "]";
	}

	
}

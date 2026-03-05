package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class WiseReceiverResponseDTO extends RemitAPIResponseDTO {
	
	private String id;
	private String accountStatus;
	private ArrayList<?> responseData;
	private String hasNext;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAccountStatus() {
		return accountStatus;
	}
	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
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
		return "WiseReceiverResponseDTO [id=" + id + ", accountStatus=" + accountStatus + ", responseData="
				+ responseData + ", hasNext=" + hasNext + "]";
	}
	
	
	
	
	

}

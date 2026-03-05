package com.api.remitGuru.webapi.entity;

public class WiseTransactionStatusResponseDTO extends RemitAPIResponseDTO {
	
	
	private String wiseTransactionId;
	private String wiseTransactionStatus;
	private String accessToken;
	private String wiseTransactionResponse;
	private String estimatedDeliveryDate;
	private String wiseTransactionUserData;
	private String wiseProfileData;
	
	public String getEstimatedDeliveryDate() {
		return estimatedDeliveryDate;
	}
	public void setEstimatedDeliveryDate(String estimatedDeliveryDate) {
		this.estimatedDeliveryDate = estimatedDeliveryDate;
	}
	public String getWiseTransactionId() {
		return wiseTransactionId;
	}
	public void setWiseTransactionId(String wiseTransactionId) {
		this.wiseTransactionId = wiseTransactionId;
	}
	public String getWiseTransactionStatus() {
		return wiseTransactionStatus;
	}
	public void setWiseTransactionStatus(String wiseTransactionStatus) {
		this.wiseTransactionStatus = wiseTransactionStatus;
	}
	public String getAccessToken() {
		return accessToken;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	public String getWiseTransactionResponse() {
		return wiseTransactionResponse;
	}
	public void setWiseTransactionResponse(String wiseTransactionResponse) {
		this.wiseTransactionResponse = wiseTransactionResponse;
	}
	
	public String getWiseTransactionUserData() {
		return wiseTransactionUserData;
	}
	public void setWiseTransactionUserData(String wiseTransactionUserData) {
		this.wiseTransactionUserData = wiseTransactionUserData;
	}
	
	public String getWiseProfileData() {
		return wiseProfileData;
	}
	public void setWiseProfileData(String wiseProfileData) {
		this.wiseProfileData = wiseProfileData;
	}
	@Override
	public String toString() {
		return "WiseTransactionStatusResponseDTO [wiseTransactionId=" + wiseTransactionId + ", wiseTransactionStatus=" + wiseTransactionStatus + ", accessToken=" + accessToken
				+ ", wiseTransactionResponse=" + wiseTransactionResponse + ", estimatedDeliveryDate=" + estimatedDeliveryDate 
				+ ", wiseTransactionUserData=" + wiseTransactionUserData + ", wiseProfileData=" + wiseProfileData + "]";
	}
	

}

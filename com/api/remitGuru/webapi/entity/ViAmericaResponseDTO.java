package com.api.remitGuru.webapi.entity;

public class ViAmericaResponseDTO extends RemitAPIResponseDTO{
	private String conversionRate;
	private String Fee;
	private String minAmount;
	private String maxAmount;
	private String loginTokenId;
	private String idSenderGlobal;
	private String linkToken;
	private String accessToken;
	private String itemId;
	private String bankResponse;
	private String eventId;
	private String tokenExpiredTime;
	
	public String getFee() {
		return Fee;
	}

	public void setFee(String fee) {
		Fee = fee;
	}

	public String getConversionRate() {
		return conversionRate;
	}
	
	public void setConversionRate(String conversionRate) {
		this.conversionRate = conversionRate;
	}
		
	public String getMinAmount() {
		return minAmount;
	}
	
	public void setMinAmount(String minAmount) {
		this.minAmount = minAmount;
	}
	
	public String getMaxAmount() {
		return maxAmount;
	}
	
	public void setMaxAmount(String maxAmount) {
		this.maxAmount = maxAmount;
	}
		
	
	public String getLoginTokenId() {
		return loginTokenId;
	}

	public void setLoginTokenId(String loginTokenId) {
		this.loginTokenId = loginTokenId;
	}

	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}

	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}
	
	public String getLinkToken() {
		return linkToken;
	}

	public void setLinkToken(String linkToken) {
		this.linkToken = linkToken;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}
	
	public String getBankResponse() {
		return bankResponse;
	}

	public void setBankResponse(String bankResponse) {
		this.bankResponse = bankResponse;
	}

	public String getEventId() {
		return eventId;
	}

	public void setEventId(String eventId) {
		this.eventId = eventId;
	}

	public String getTokenExpiredTime() {
		return tokenExpiredTime;
	}

	public void setTokenExpiredTime(String tokenExpiredTime) {
		this.tokenExpiredTime = tokenExpiredTime;
	}

	@Override
	public String toString() {
		return "ViAmericaResponseDTO [conversionRate=" + conversionRate + ", Fee=" + Fee + ", minAmount=" + minAmount
				+ ", maxAmount=" + maxAmount + ", loginTokenId=" + loginTokenId + ", idSenderGlobal=" + idSenderGlobal
				+ ", linkToken=" + linkToken + ", accessToken=" + accessToken + ", itemId=" + itemId + ", bankResponse="
				+ bankResponse + ", eventId=" + eventId + ", tokenExpiredTime=" + tokenExpiredTime + "]";
	}

}

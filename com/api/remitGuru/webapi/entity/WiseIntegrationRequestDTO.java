package com.api.remitGuru.webapi.entity;

public class WiseIntegrationRequestDTO extends RemitAPIRequestDTO{
	private String sourceCurrency;
	private String targetCurrency;
	private String sourceAmount;
	private String profile;
	private String quoteType;
	private String loginId;
	private String accessToken;
	private String isReverse;
	private String payOut;
	private String quoteId;
	private String wiseReceiverId;
		
	public String getSourceCurrency() {
		return sourceCurrency;
	}

	public void setSourceCurrency(String sourceCurrency) {
		this.sourceCurrency = sourceCurrency;
	}

	public String getTargetCurrency() {
		return targetCurrency;
	}

	public void setTargetCurrency(String targetCurrency) {
		this.targetCurrency = targetCurrency;
	}

	public String getSourceAmount() {
		return sourceAmount;
	}

	public void setSourceAmount(String sourceAmount) {
		this.sourceAmount = sourceAmount;
	}

	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}
	
	public String getQuoteType() {
		return quoteType;
	}

	public void setQuoteType(String quoteType) {
		this.quoteType = quoteType;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	
	public String getIsReverse() {
		return isReverse;
	}

	public void setIsReverse(String isReverse) {
		this.isReverse = isReverse;
	}

	public String getPayOut() {
		return payOut;
	}

	public void setPayOut(String payOut) {
		this.payOut = payOut;
	}

	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}

	public String getWiseReceiverId() {
		return wiseReceiverId;
	}

	public void setWiseReceiverId(String wiseReceiverId) {
		this.wiseReceiverId = wiseReceiverId;
	}

	@Override
	public String toString() {
		return "viAmericaRequestDTO [sourceCurrency=" + sourceCurrency +" ,targetCurrency="+targetCurrency+" ,sourceAmount="+sourceAmount+" ,profile="+profile+" ,quoteType="+quoteType+" ,loginId="+loginId+" ,accessToken="+accessToken+" ,isReverse="+isReverse+ ", payOut=" + payOut + "]";
	}
}

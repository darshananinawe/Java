package com.api.remitGuru.webapi.entity;

public class YodleeResponseDTO extends RemitAPIResponseDTO {
	
	private String yodleeUrl;
	private String itemAccountId;
	private String rsession;
	private String iav_token;
	private String baseUrl;
	private String app;
	private String extraParams;
	private String yodleeId;
	private String attemptCount;
	private String callbackUrl;
	private String accessToken;
	private String providerId;
	private String configName;
	
	public String getProviderId() {
		return providerId;
	}
	public void setProviderId(String providerId) {
		this.providerId = providerId;
	}
	
	public String getAccessToken() {
		return accessToken;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	
	public String getCallbackUrl() {
		return callbackUrl;
	}
	public void setCallbackUrl(String callbackUrl) {
		this.callbackUrl = callbackUrl;
	}
	public String getYodleeId() {
		return yodleeId;
	}
	public void setYodleeId(String yodleeId) {
		this.yodleeId = yodleeId;
	}
	public String getYodleeUrl() {
		return yodleeUrl;
	}
	public void setYodleeUrl(String yodleeUrl) {
		this.yodleeUrl = yodleeUrl;
	}
	public String getItemAccountId() {
		return itemAccountId;
	}
	public void setItemAccountId(String itemAccountId) {
		this.itemAccountId = itemAccountId;
	}
	public String getRsession() {
		return rsession;
	}
	public void setRsession(String rsession) {
		this.rsession = rsession;
	}
	
	public String getIav_token() {
		return iav_token;
	}
	public void setIav_token(String iav_token) {
		this.iav_token = iav_token;
	}
	public String getBaseUrl() {
		return baseUrl;
	}
	public void setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
	}
	public String getApp() {
		return app;
	}
	public void setApp(String app) {
		this.app = app;
	}
	public String getExtraParams() {
		return extraParams;
	}
	public void setExtraParams(String extraParams) {
		this.extraParams = extraParams;
	}	
	public String getAttemptCount() {
		return attemptCount;
	}
	public void setAttemptCount(String attemptCount) {
		this.attemptCount = attemptCount;
	}
	
	public String getConfigName() {
		return configName;
	}
	public void setConfigName(String configName) {
		this.configName = configName;
	}
	
	@Override
	public String toString() {
		return "YodleeResponseDTO [yodleeUrl=" + yodleeUrl + ", itemAccountId=" + itemAccountId + ", rsession="
				+ rsession + ", iav_token=" + iav_token + ", baseUrl=" + baseUrl + ", app=" + app + ", extraParams="
				+ extraParams + ", yodleeId=" + yodleeId + ", attemptCount=" + attemptCount + ", callbackUrl="
				+ callbackUrl + ", accessToken=" + accessToken + ", providerId=" + providerId + ", configName="
				+ configName + "]";
	}
	
}

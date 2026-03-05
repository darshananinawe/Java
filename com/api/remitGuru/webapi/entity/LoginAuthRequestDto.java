package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

public class LoginAuthRequestDto extends RemitAPIRequestDTO {

	@NotNull
	private String loginId;
	private String authType;

	private String uid;
	private String password;
	private String noofAttempts;
	private String custType;
	private String webName;
	private String userAgent;
	private String accept;
	private String acceptLanguage;
	private String acceptCharSet;
	private String acceptEncoding;
	private String connection;
	private String host;
	private String referer;
	
	private String utm_source;
	private String utm_campaign;
	private String utm_medium;
	private String utm_content;
	private String utm_term;
	private String utm_adgroup;
	private String deviceId;
	private String deviceModel;
	private String osType;
	private String osVersion;
	private String appVersion;
	
	//used when branch teller is login in on behalf of sender
	private String brToken;
	private String merchantData;
	private String reqType;
	private String keyVersion;
	private String iosversion;
	
	public String getIosversion() {
		return iosversion;
	}
	public void setIosversion(String iosversion) {
		this.iosversion = iosversion;
	}
	public String getKeyVersion() {
		return keyVersion;
	}
	public void setKeyVersion(String keyVersion) {
		this.keyVersion = keyVersion;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}	
	public String getAuthType() {
		return authType;
	}
	public void setAuthType(String authType) {
		this.authType = authType;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getNoofAttempts() {
		return noofAttempts;
	}
	public void setNoofAttempts(String noofAttempts) {
		this.noofAttempts = noofAttempts;
	}
	public String getCustType() {
		return custType;
	}
	public void setCustType(String custType) {
		this.custType = custType;
	}
	public String getWebName() {
		return webName;
	}
	public void setWebName(String webName) {
		this.webName = webName;
	}
	public String getUserAgent() {
		return userAgent;
	}
	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}
	public String getAccept() {
		return accept;
	}
	public void setAccept(String accept) {
		this.accept = accept;
	}
	public String getAcceptLanguage() {
		return acceptLanguage;
	}
	public void setAcceptLanguage(String acceptLanguage) {
		this.acceptLanguage = acceptLanguage;
	}
	public String getAcceptCharSet() {
		return acceptCharSet;
	}
	public void setAcceptCharSet(String acceptCharSet) {
		this.acceptCharSet = acceptCharSet;
	}
	public String getAcceptEncoding() {
		return acceptEncoding;
	}
	public void setAcceptEncoding(String acceptEncoding) {
		this.acceptEncoding = acceptEncoding;
	}
	public String getConnection() {
		return connection;
	}
	public void setConnection(String connection) {
		this.connection = connection;
	}
	public String getHost() {
		return host;
	}
	public void setHost(String host) {
		this.host = host;
	}
	public String getReferer() {
		return referer;
	}
	public void setReferer(String referer) {
		this.referer = referer;
	}
	public String getUtm_source() {
		return utm_source;
	}
	public void setUtm_source(String utm_source) {
		this.utm_source = utm_source;
	}
	public String getUtm_campaign() {
		return utm_campaign;
	}
	public void setUtm_campaign(String utm_campaign) {
		this.utm_campaign = utm_campaign;
	}
	public String getUtm_medium() {
		return utm_medium;
	}
	public void setUtm_medium(String utm_medium) {
		this.utm_medium = utm_medium;
	}
	public String getUtm_content() {
		return utm_content;
	}
	public void setUtm_content(String utm_content) {
		this.utm_content = utm_content;
	}
	public String getUtm_term() {
		return utm_term;
	}
	public void setUtm_term(String utm_term) {
		this.utm_term = utm_term;
	}
	public String getUtm_adgroup() {
		return utm_adgroup;
	}
	public void setUtm_adgroup(String utm_adgroup) {
		this.utm_adgroup = utm_adgroup;
	}
	public String getDeviceId() {
		return deviceId;
	}
	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}
	public String getDeviceModel() {
		return deviceModel;
	}
	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}
	public String getOsType() {
		return osType;
	}
	public void setOsType(String osType) {
		this.osType = osType;
	}
	public String getOsVersion() {
		return osVersion;
	}
	public void setOsVersion(String osVersion) {
		this.osVersion = osVersion;
	}
	public String getAppVersion() {
		return appVersion;
	}
	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}
	
	public String getBrToken() {
		return brToken;
	}
	public void setBrToken(String brToken) {
		this.brToken = brToken;
	}
	
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getMerchantData() {
		return merchantData;
	}
	public void setMerchantData(String merchantData) {
		this.merchantData = merchantData;
	}
	
	public String getReqType() {
		return reqType;
	}
	public void setReqType(String reqType) {
		this.reqType = reqType;
	}
	
	@Override
	public String toString() {
		return "LoginAuthRequestDto [loginId=" + loginId + ", authType=" + authType + ", uid=" + uid + ", noofAttempts="
				+ noofAttempts + ", custType=" + custType + ", webName=" + webName + ", userAgent=" + userAgent
				+ ", accept=" + accept + ", acceptLanguage=" + acceptLanguage + ", acceptCharSet=" + acceptCharSet
				+ ", acceptEncoding=" + acceptEncoding + ", connection=" + connection + ", host=" + host + ", referer="
				+ referer + ", utm_source=" + utm_source + ", utm_campaign=" + utm_campaign + ", utm_medium="
				+ utm_medium + ", utm_content=" + utm_content + ", utm_term=" + utm_term + ", utm_adgroup="
				+ utm_adgroup + ", deviceId=" + deviceId + ", deviceModel=" + deviceModel + ", osType=" + osType
				+ ", osVersion=" + osVersion + ", appVersion=" + appVersion + ", brToken=" + brToken + ", merchantData="
				+ merchantData + ", reqType=" + reqType + ", keyVersion=" + keyVersion + ", iosversion=" + iosversion
				+ "]";
	}
	
	
}

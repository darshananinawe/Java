package com.api.remitGuru.webapi.entity;

public class PageFlowTrackerRequestDTO extends RemitAPIRequestDTO{

	private String url;
	private String uri;
	private String previousPgUrl;
	private String queryString;
	private String userAgent;
	private String accept;
	private String acceptLanguage;
	private String acceptCharSet;
	private String acceptEncoding;
	private String connection;
	private String host;
	private String pragma;
	private String cacheControl;
	private String servletName;
	private String Method;
	private String sessionCreatedDate;
	private String sessionLastAccDate;
	private String maxAvgSessionTime;
	private String isSessionAssign;
	private String serverIp;
	private String recvServerName;
	private String reqServerName;
	private String reqPortNo;
	private String recvPortNo;
	private String currentPgUrl;
	private String ipCountry;
	private String hostAddress;
	private String loginUlid;
	
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public String getUri() {
		return uri;
	}
	public void setUri(String uri) {
		this.uri = uri;
	}
	public String getPreviousPgUrl() {
		return previousPgUrl;
	}
	public void setPreviousPgUrl(String previousPgUrl) {
		this.previousPgUrl = previousPgUrl;
	}
	public String getQueryString() {
		return queryString;
	}
	public void setQueryString(String queryString) {
		this.queryString = queryString;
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
	public String getPragma() {
		return pragma;
	}
	public void setPragma(String pragma) {
		this.pragma = pragma;
	}
	public String getCacheControl() {
		return cacheControl;
	}
	public void setCacheControl(String cacheControl) {
		this.cacheControl = cacheControl;
	}
	public String getServletName() {
		return servletName;
	}
	public void setServletName(String servletName) {
		this.servletName = servletName;
	}
	public String getMethod() {
		return Method;
	}
	public void setMethod(String method) {
		Method = method;
	}
	public String getSessionCreatedDate() {
		return sessionCreatedDate;
	}
	public void setSessionCreatedDate(String sessionCreatedDate) {
		this.sessionCreatedDate = sessionCreatedDate;
	}
	public String getSessionLastAccDate() {
		return sessionLastAccDate;
	}
	public void setSessionLastAccDate(String sessionLastAccDate) {
		this.sessionLastAccDate = sessionLastAccDate;
	}
	public String getMaxAvgSessionTime() {
		return maxAvgSessionTime;
	}
	public void setMaxAvgSessionTime(String maxAvgSessionTime) {
		this.maxAvgSessionTime = maxAvgSessionTime;
	}
	public String getIsSessionAssign() {
		return isSessionAssign;
	}
	public void setIsSessionAssign(String isSessionAssign) {
		this.isSessionAssign = isSessionAssign;
	}
	public String getServerIp() {
		return serverIp;
	}
	public void setServerIp(String serverIp) {
		this.serverIp = serverIp;
	}
	public String getRecvServerName() {
		return recvServerName;
	}
	public void setRecvServerName(String recvServerName) {
		this.recvServerName = recvServerName;
	}
	public String getReqServerName() {
		return reqServerName;
	}
	public void setReqServerName(String reqServerName) {
		this.reqServerName = reqServerName;
	}
	public String getReqPortNo() {
		return reqPortNo;
	}
	public void setReqPortNo(String reqPortNo) {
		this.reqPortNo = reqPortNo;
	}
	public String getRecvPortNo() {
		return recvPortNo;
	}
	public void setRecvPortNo(String recvPortNo) {
		this.recvPortNo = recvPortNo;
	}
	public String getCurrentPgUrl() {
		return currentPgUrl;
	}
	public void setCurrentPgUrl(String currentPgUrl) {
		this.currentPgUrl = currentPgUrl;
	}
	public String getIpCountry() {
		return ipCountry;
	}
	public void setIpCountry(String ipCountry) {
		this.ipCountry = ipCountry;
	}
	public String getHostAddress() {
		return hostAddress;
	}
	public void setHostAddress(String hostAddress) {
		this.hostAddress = hostAddress;
	}
	public String getLoginUlid() {
		return loginUlid;
	}
	public void setLoginUlid(String loginUlid) {
		this.loginUlid = loginUlid;
	}		
}

package com.api.remitGuru.webapi.entity;

public class YodleeCallbackRequestDTO extends RemitAPIRequestDTO {

	private String callBackResponse;
	private String queryString;
	private String achAccId;
	private String requestURL;
	private String yodleeId;
	
	
	
	public String getYodleeId() {
		return yodleeId;
	}


	public void setYodleeId(String yodleeId) {
		this.yodleeId = yodleeId;
	}


	public String getRequestURL() {
		return requestURL;
	}


	public void setRequestURL(String requestURL) {
		this.requestURL = requestURL;
	}


	public String getCallBackResponse() {
		return callBackResponse;
	}


	public void setCallBackResponse(String callBackResponse) {
		this.callBackResponse = callBackResponse;
	}


	public String getQueryString() {
		return queryString;
	}


	public void setQueryString(String queryString) {
		this.queryString = queryString;
	}


	public String getAchAccId() {
		return achAccId;
	}


	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}


	@Override
	public String toString() {
		return "YodleeCallbackRequestDTO [callBackResponse=" + callBackResponse + ", queryString=" + queryString
				+ ", achAccId=" + achAccId + ", requestURL=" + requestURL + ", yodleeId=" + yodleeId + "]";
	}
	
	
}

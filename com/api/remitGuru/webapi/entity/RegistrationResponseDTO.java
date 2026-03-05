package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class RegistrationResponseDTO extends RemitAPIResponseDTO {

	private String userId;
	private String systemLoginId;
	private String loginId;
	private ArrayList<?> responseData;
	  


	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getSystemLoginId() {
		return systemLoginId;
	}

	public void setSystemLoginId(String systemLoginId) {
		this.systemLoginId = systemLoginId;
	}
	
	public ArrayList<?> getResponseData() {
		return responseData;
	}

	public void setResponseData(ArrayList<?> responseData) {
		this.responseData = responseData;
	}	
	

	@Override
	public String toString() {
		return "RegistrationResponseDTO [userId=" + userId + ", systemLoginId=" + systemLoginId + ", loginId=" + loginId
		        + ", responseData=" + responseData 
				+ "]";
	}
	
	 
}

package com.api.remitGuru.webapi.entity;

import java.util.Map;

public class MasterCardPaymentResponseDTO extends RemitAPIResponseDTO {

	private Map<String, String> resultData;	
	
	public Map<String, String> getResultData() {
		return resultData;
	}

	public void setResultData(Map<String, String> resultData) {
		this.resultData = resultData;
	}

	@Override
	public String toString() {
		return "MasterCardPaymentResponseDTO [resultData=" + resultData + ", getResultData()=" + getResultData() + ", getResponseId()=" + getResponseId() + ", getRequestId()=" + getRequestId() + ", getResponseType()=" + getResponseType() + ", getGroupId()=" + getGroupId() + ", getToken()=" + getToken() + ", getStatus()=" + getStatus() + ", getMessage()="
				+ getMessage() + ", getErrorCode()=" + getErrorCode() + ", getErrorMessage()=" + getErrorMessage() + ", getErrorList()=" + getErrorList() + ", getStatusFlag()=" + getStatusFlag() + ", toString()=" + super.toString() + ", getClass()=" + getClass() + ", hashCode()=" + hashCode() + "]";
	}

}

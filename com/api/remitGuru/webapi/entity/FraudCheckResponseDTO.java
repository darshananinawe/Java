package com.api.remitGuru.webapi.entity;

import java.util.Map;

public class FraudCheckResponseDTO extends RemitAPIResponseDTO {

	private Map<String, Object> resultData;

	public Map<String, Object> getResultData() {
		return resultData;
	}

	public void setResultData(Map<String, Object> resultData) {
		this.resultData = resultData;
	}

	@Override
	public String toString() {
		return "FraudCheckResponseDTO [resultData=" + resultData + ", getResultData()=" + getResultData() + ", getResponseId()=" + getResponseId() + ", getRequestId()=" + getRequestId() + ", getResponseType()=" + getResponseType() + ", getGroupId()=" + getGroupId() + ", getToken()=" + getToken() + ", getStatus()=" + getStatus() + ", getMessage()="
				+ getMessage() + ", getErrorCode()=" + getErrorCode() + ", getErrorMessage()=" + getErrorMessage() + ", getErrorList()=" + getErrorList() + ", getStatusFlag()=" + getStatusFlag() + ", toString()=" + super.toString() + ", getClass()=" + getClass() + ", hashCode()=" + hashCode() + "]";
	}

}

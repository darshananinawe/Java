package com.api.remitGuru.webapi.entity;

import java.util.Map;

public class WiseProfileVerifyResponseDTO extends RemitAPIResponseDTO {

	private String requestId;
	private String currentStatus;
	private Map<String, String> resultData;

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getCurrentStatus() {
		return currentStatus;
	}

	public void setCurrentStatus(String currentStatus) {
		this.currentStatus = currentStatus;
	}

	public Map<String, String> getResultData() {
		return resultData;
	}

	public void setResultData(Map<String, String> resultData) {
		this.resultData = resultData;
	}

	@Override
	public String toString() {
		return "WiseProfileVerifyResponseDTO [requestId=" + requestId + ", currentStatus=" + currentStatus + ", resultData=" + resultData + "]";
	}

}

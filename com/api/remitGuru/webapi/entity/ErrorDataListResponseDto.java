package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class ErrorDataListResponseDto extends RemitAPIResponseDTO {
	
	private String requestId;
	
	private String responseId;
	
	private String responseType;
	
	private String groupId;
	
	
	private String hasNext;
	
	private ArrayList<?> responseData;

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getResponseId() {
		return responseId;
	}

	public void setResponseId(String responseId) {
		this.responseId = responseId;
	}

	public String getResponseType() {
		return responseType;
	}

	public void setResponseType(String responseType) {
		this.responseType = responseType;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public ArrayList<?> getResponseData() {
		return responseData;
	}

	public void setResponseData(ArrayList<?> responseData) {
		this.responseData = responseData;
	}
	 
	public String getHasNext() {
		return hasNext;
	}

	public void setHasNext(String hasNext) {
		this.hasNext = hasNext;
	}
	
	@Override
	public String toString() {
		return "ErrorDataListResponseDto [requestId=" + requestId + ", responseId=" + responseId + ", responseType="
				+ responseType + ", groupId=" + groupId + ", hasNext=" + hasNext + ", responseData=" + responseData
				+ "]";
	}

	
	
	
	

}

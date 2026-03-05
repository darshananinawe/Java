package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class UserDocumentResponseDTO extends RemitAPIResponseDTO {

	private ArrayList<?> responseData;
	private String hasNext;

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
		return "UserDataListResponseDTO [responseData=" + responseData + ", hasNext=" + hasNext + ", getResponseData()="
				+ getResponseData() + ", getHasNext()=" + getHasNext() + ", getResponseId()=" + getResponseId()
				+ ", getRequestId()=" + getRequestId() + ", getResponseType()=" + getResponseType() + ", getGroupId()="
				+ getGroupId() + ", getToken()=" + getToken() + ", getStatus()=" + getStatus() + ", getMessage()="
				+ getMessage() + ", getErrorCode()=" + getErrorCode() + ", getErrorMessage()=" + getErrorMessage()
				+ ", getErrorList()=" + getErrorList() + ", getStatusFlag()=" + getStatusFlag() + ", toString()="
				+ super.toString() + ", getClass()=" + getClass() + ", hashCode()=" + hashCode() + "]";
	}		
	
}

package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class GetCompanyClietListResponseDTO  extends RemitAPIResponseDTO{

	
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
		return "GetCompanyClietListResponseDTO [responseData=" + responseData + ", hasNext=" + hasNext + "]";
	}
	
	
	
	
}

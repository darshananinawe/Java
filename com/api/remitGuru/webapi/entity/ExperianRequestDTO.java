package com.api.remitGuru.webapi.entity;

public class ExperianRequestDTO extends RemitAPIRequestDTO {

	private String responseType;
	private String experianRequest;
	private String experianResponse;	
	
	public String getResponseType() {
		return responseType;
	}
	public void setResponseType(String responseType) {
		this.responseType = responseType;
	}
	public String getExperianRequest() {
		return experianRequest;
	}
	public void setExperianRequest(String experianRequest) {
		this.experianRequest = experianRequest;
	}
	public String getExperianResponse() {
		return experianResponse;
	}
	public void setExperianResponse(String experianResponse) {
		this.experianResponse = experianResponse;
	}
	
	@Override
	public String toString() {
		return "ExperianRequestDTO [responseType=" + responseType + ", experianRequest=" + experianRequest
				+ ", experianResponse=" + experianResponse + "]";
	}
}

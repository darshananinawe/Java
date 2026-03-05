package com.api.remitGuru.webapi.entity;

public class TransUnionRequestDTO extends RemitAPIRequestXSSByPassDTO {
	
	private String tuResponseType = "";
	private String transunionRequest = "";
	private String transunionResponse = "";
	private String transunionRequestId = "";
	private String verificationToken;
	private String answerData;
	private String tuId;
	private String applicationId;
	
	public String getTuResponseType() {
		return tuResponseType;
	}
	public void setTuResponseType(String tuResponseType) {
		this.tuResponseType = tuResponseType;
	}
	public String getTransunionRequest() {
		return transunionRequest;
	}
	public void setTransunionRequest(String transunionRequest) {
		this.transunionRequest = transunionRequest;
	}
	public String getTransunionResponse() {
		return transunionResponse;
	}
	public void setTransunionResponse(String transunionResponse) {
		this.transunionResponse = transunionResponse;
	}
	public String getTransunionRequestId() {
		return transunionRequestId;
	}
	public void setTransunionRequestId(String transunionRequestId) {
		this.transunionRequestId = transunionRequestId;
	}
	
	public String getVerificationToken() {
		return verificationToken;
	}
	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}
	public String getAnswerData() {
		return answerData;
	}
	public void setAnswerData(String answerData) {
		this.answerData = answerData;
	}
	public String getTuId() {
		return tuId;
	}
	public void setTuId(String tuId) {
		this.tuId = tuId;
	}
	public String getApplicationId() {
		return applicationId;
	}
	public void setApplicationId(String applicationId) {
		this.applicationId = applicationId;
	}
	@Override
	public String toString() {
		return "TransUnionRequestDTO [tuResponseType=" + tuResponseType + ", transunionRequest=" + transunionRequest
				+ ", transunionResponse=" + transunionResponse + ", transunionRequestId=" + transunionRequestId
				+ ", verificationToken=" + verificationToken + ", answerData=" + answerData + ", tuId=" + tuId
				+ ", applicationId=" + applicationId + "]";
	}		

}

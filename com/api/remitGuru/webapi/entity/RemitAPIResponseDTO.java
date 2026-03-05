package com.api.remitGuru.webapi.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

public class RemitAPIResponseDTO {

	private String responseId;
	private String requestId;	
	private String responseType;
	private String groupId;
	private String token;
	private String status;
	private String message;	 
	private String errorCode;
	private String errorMessage;
	private List<?> errorList;
	private String userRefIdInfo;

	public String getUserRefIdInfo() {
		return userRefIdInfo;
	}
	public void setUserRefIdInfo(String userRefIdInfo) {
		this.userRefIdInfo = userRefIdInfo;
	}
	@JsonInclude(value = Include.NON_EMPTY)
	private String statusFlag;

	public String getResponseId() {
		return responseId;
	}
	public void setResponseId(String responseId) {
		this.responseId = responseId;
	}
	public String getRequestId() {
		return requestId;
	}
	public void setRequestId(String requestId) {
		this.requestId = requestId;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	public String getErrorMessage() {
		return errorMessage;
	}
	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}	
	public List<?> getErrorList() {
		return errorList;
	}
	public void setErrorList(List<?> errorList) {
		this.errorList = errorList;
	}
	
	public String getStatusFlag() {
		return statusFlag;
	}
	public void setStatusFlag(String statusFlag) {
		this.statusFlag = statusFlag;
	}
	@Override
	public String toString() {
		return "RemitAPIResponseDTO [responseId=" + responseId + ", requestId=" + requestId + ", responseType="
				+ responseType + ", groupId=" + groupId + ", token=" + token + ", status=" + status + ", message="
				+ message + ", errorCode=" + errorCode + ", errorMessage=" + errorMessage + ", errorList=" + errorList
				+ ", userRefIdInfo=" + userRefIdInfo + ", statusFlag=" + statusFlag + "]";
	}
	
}

package com.api.oneRemit.webapi.entity;

import java.util.ArrayList;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class RemitAPIResponseDTO {
	@XmlElement
	private String responseId;
	@XmlElement
	private String requestId;
	@XmlElement
	private String responseType;
	@XmlElement
	private String groupId;
	@XmlElement
	private String token;
	@XmlElement
	private String status;
	@XmlElement
	private String message;
	@XmlElement
	private String errorCode;
	@XmlElement
	private String errorMessage;
	@XmlElementWrapper(name = "errors")
	@XmlElement(name = "error")
	private ArrayList<ErrorDetail> errorList;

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

	public ArrayList<ErrorDetail> getErrorList() {
		return errorList;
	}

	public void setErrorList(ArrayList<ErrorDetail> errorList) {
		this.errorList = errorList;
	}

	@Override
	public String toString() {
		return "RemitAPIResponseDTO [responseId=" + responseId + ", requestId=" + requestId + ", responseType="
				+ responseType + ", groupId=" + groupId + ", token=" + token + ", status=" + status + ", message="
				+ message + ", errorCode=" + errorCode + ", errorMessage=" + errorMessage + "]";
	}

}

package com.api.oneRemit.webapi.entity;

import java.util.ArrayList;
import java.util.Map;

public class RateRequestDTO {
	private String sendCurrency;
	private String recvCurrency;
	private String program;
	private String pubDate;
	private String pubDateTZ;
	private String rate;
	private ArrayList<Map<String, String>> details;
	private String message;
	private String errorMessage;
	private String errorCode;

	public String getMessage() {
		return message;
	}

	public String getSendCurrency() {
		return sendCurrency;
	}

	public String getRecvCurrency() {
		return recvCurrency;
	}

	public String getProgram() {
		return program;
	}

	public void setSendCurrency(String sendCurrency) {
		this.sendCurrency = sendCurrency;
	}

	public void setRecvCurrency(String recvCurrency) {
		this.recvCurrency = recvCurrency;
	}

	public void setProgram(String program) {
		this.program = program;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public void setPubDate(String pubDate) {
		this.pubDate = pubDate;
	}

	public void setDetails(ArrayList<Map<String, String>> details) {
		this.details = details;
	}

	public void setRate(String rate) {
		this.rate = rate;
	}

	public String getPubDate() {
		return pubDate;
	}

	public String getRate() {
		return rate;
	}

	
	public ArrayList<Map<String, String>> getDetails() {
		return details;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getPubDateTZ() {
		return pubDateTZ;
	}

	public void setPubDateTZ(String pubDateTZ) {
		this.pubDateTZ = pubDateTZ;
	}

	@Override
	public String toString() {
		return "RateRequestDTO [sendCurrency=" + sendCurrency + ", recvCurrency=" + recvCurrency + ", program="
				+ program + ", pubDate=" + pubDate + ", pubDateTZ=" + pubDateTZ + ", rate=" + rate + ", details="
				+ details + ", message=" + message + ", errorMessage=" + errorMessage + ", errorCode=" + errorCode
				+ "]";
	}
}
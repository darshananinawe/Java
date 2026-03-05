package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Feature;

public class DWHDataResponse extends RemitAPIResponseDTO{
	private int count = 0;
	private ArrayList<Map<String, String>> responseData = new ArrayList<>();
	
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	private String MessageType;
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	private String ProcCode;
	
	public DWHDataResponse() {
	}
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	public ArrayList<Map<String, String>> getResponseData() {
		return responseData;
	}
	public void setResponseData(ArrayList<Map<String, String>> responseData) {
		this.responseData = responseData;
	}
	
	public String getMessageType() {
		return MessageType;
	}
	public String getProcCode() {
		return ProcCode;
	}
	public void setMessageType(String messageType) {
		MessageType = messageType;
	}
	public void setProcCode(String procCode) {
		ProcCode = procCode;
	}
	@Override
	public String toString() {
		return "DWHDataResponse [count=" + count + ", responseData=" + responseData + ", messageType=" + MessageType
				+ ", procCode=" + ProcCode + "]";
	}
}
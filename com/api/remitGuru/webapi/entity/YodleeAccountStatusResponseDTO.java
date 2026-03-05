package com.api.remitGuru.webapi.entity;

public class YodleeAccountStatusResponseDTO extends RemitAPIResponseDTO{

	private String recordStatus;

	public String getRecordStatus() {
		return recordStatus;
	}

	public void setRecordStatus(String recordStatus) {
		this.recordStatus = recordStatus;
	}

	@Override
	public String toString() {
		return "YodleeAccountStatusResponseDTO [recordStatus=" + recordStatus + "]";
	}
}

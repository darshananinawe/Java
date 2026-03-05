package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.hibernate.validator.constraints.NotEmpty;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class DWHDataQuery extends RemitAPIRequestDTO {
	
	@NotNull
	@NotEmpty
	@UpperCase
	@Size(max=50)
	@Pattern(regexp = "[A-Za-z0-9_]+", message="must be valid string")
	private String queryName;
	
	/*@NotNull
	@NotEmpty
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	private String MessageType;

	@NotNull
	@NotEmpty
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	private String ProcCode;*/
	
	private String fromDate;
	private String toDate;
	
	public DWHDataQuery() {
	}

	public String getQueryName() {
		return queryName;
	}

	public void setQueryName(String queryName) {
		this.queryName = queryName;
	}
	
/*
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
	}*/

	public String getFromDate() {
		return fromDate;
	}

	public String getToDate() {
		return toDate;
	}

	public void setFromDate(String fromDate) {
		this.fromDate = fromDate;
	}

	public void setToDate(String toDate) {
		this.toDate = toDate;
	}

	@Override
	public String toString() {
		return "DWHDataQuery [queryName=" + queryName + ", fromDate=" + fromDate + ", toDate=" + toDate + "]";
	}

}
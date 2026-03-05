package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

public class RemitUAMRequest {

	@NotNull
	QueryRequest queryrequest;

	public RemitUAMRequest() {
	}

	public QueryRequest getQueryrequest() {
		return queryrequest;
	}

	public void setQueryrequest(QueryRequest queryrequest) {
		this.queryrequest = queryrequest;
	}

	@Override
	public String toString() {
		return "RemitUAMRequest [queryrequest=" + queryrequest + "]";
	}

}
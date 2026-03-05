package com.api.remitGuru.webapi.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Feature;

public class RemitUAMResponse {


	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	String Output;
	
	public RemitUAMResponse(String output) {
		Output = output;
	}

	@Override
	public String toString() {
		return "RemitUAMResponse [Output=" + Output + "]";
	}

}

package com.api.oneRemit.msad.auth;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ErrorResponse implements ADResponse {

	@JsonProperty("error")
	private String error;
	@JsonProperty("error_description")
	private String error_description;
	@JsonProperty("error_uri")
	private String error_uri;
	@JsonProperty("error_codes")
	private List<String> error_codes;
	@JsonProperty("timestamp")
	private String timestamp;
	@JsonProperty("trace_id")
	private String trace_id;
	@JsonProperty("correlation_id")
	private String correlation_id;
	@JsonProperty("suberror")
	private String suberror;

	public ErrorResponse() {
	}

	public String getSuberror() {
		return suberror;
	}

	public void setSuberror(String suberror) {
		this.suberror = suberror;
	}

	public String getError() {
		return error;
	}

	public String getError_description() {
		return error_description;
	}

	public String getError_uri() {
		return error_uri;
	}

	public void setError(String error) {
		this.error = error;
	}

	public void setError_description(String error_description) {
		this.error_description = error_description;
	}

	public void setError_uri(String error_uri) {
		this.error_uri = error_uri;
	}

	public List<String> getError_codes() {
		return error_codes;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public String getTrace_id() {
		return trace_id;
	}

	public String getCorrelation_id() {
		return correlation_id;
	}

	public void setError_codes(List<String> error_codes) {
		this.error_codes = error_codes;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public void setTrace_id(String trace_id) {
		this.trace_id = trace_id;
	}

	public void setCorrelation_id(String correlation_id) {
		this.correlation_id = correlation_id;
	}

	@Override
	public String toString() {
		return "ErrorResponse [error=" + error + ", error_description=" + error_description + ", error_uri=" + error_uri
				+ ", error_codes=" + error_codes + ", timestamp=" + timestamp + ", trace_id=" + trace_id
				+ ", correlation_id=" + correlation_id + ", suberror=" + suberror + "]";
	}

	@Override
	public int code() {
		return 400;
	}

}

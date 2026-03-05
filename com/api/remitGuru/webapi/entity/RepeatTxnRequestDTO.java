package com.api.remitGuru.webapi.entity;

import org.hibernate.validator.constraints.NotEmpty;

public class RepeatTxnRequestDTO extends RemitAPIRequestDTO {

	@NotEmpty
	private String rgtn;
	private String recordToken;
	
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	
	@Override
	public String toString() {
		return "RepeatTxnRequestDTO [rgtn=" + rgtn + ", recordToken=" + recordToken + "]";
	}

}

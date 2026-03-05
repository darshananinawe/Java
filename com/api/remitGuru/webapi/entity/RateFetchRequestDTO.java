package com.api.remitGuru.webapi.entity;

public class RateFetchRequestDTO extends RemitAPIRequestDTO {
	
	private String date;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendModeCode;
	private String programCode;
	
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}
	public String getRecvCountryCode() {
		return recvCountryCode;
	}
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	public String getSendModeCode() {
		return sendModeCode;
	}
	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}
	public String getProgramCode() {
		return programCode;
	}
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}

	@Override
	public String toString() {
		return "RateFetchRequestDTO [date=" + date + ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode="
				+ sendCurrencyCode + ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode
				+ ", sendModeCode=" + sendModeCode + ", programCode=" + programCode + "]";
	}
	
}

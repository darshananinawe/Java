package com.api.remitGuru.webapi.entity;

public class RRSTypeRequestDTO extends RemitAPIRequestDTO {
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String rgtn;
	private String sendModeCode;
	private String programCode;
	private String pageName;
	private String sendAmount;
	private String recvNickName;
	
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
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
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
	public String getPageName() {
		return pageName;
	}
	public void setPageName(String pageName) {
		this.pageName = pageName;
	}
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}	
}

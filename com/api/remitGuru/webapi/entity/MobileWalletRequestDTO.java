package com.api.remitGuru.webapi.entity;

public class MobileWalletRequestDTO extends RemitAPIRequestDTO{

	private String recvCountryCode;
	private String recvCurrencyCode;
	private String recvMode;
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
	public String getRecvMode() {
		return recvMode;
	}
	public void setRecvMode(String recvMode) {
		this.recvMode = recvMode;
	}
	@Override
	public String toString() {
		return "MobileWalletRequestDTO [recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode
				+ ", recvMode=" + recvMode + "]";
	}
	
}

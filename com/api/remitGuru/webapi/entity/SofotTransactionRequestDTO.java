package com.api.remitGuru.webapi.entity;

public class SofotTransactionRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;
	private String loginId;
	
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	
	@Override
	public String toString() {
		return "SofotTransactionRequestDTO [rgtn=" + rgtn +",loginId=" + loginId +"]";
	}

}

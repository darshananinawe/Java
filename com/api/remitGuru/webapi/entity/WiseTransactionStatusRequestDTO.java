package com.api.remitGuru.webapi.entity;

public class WiseTransactionStatusRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;
	private String loginId;
	private String wiseTransactionId;
	private String isProd;
	private String needUserData;
	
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
	
	public String getWiseTransactionId() {
		return wiseTransactionId;
	}

	public void setWiseTransactionId(String wiseTransactionId) {
		this.wiseTransactionId = wiseTransactionId;
	}
	
	public String getIsProd() {
		return isProd;
	}

	public void setIsProd(String isProd) {
		this.isProd = isProd;
	}
	
	public String getNeedUserData() {
		return needUserData;
	}

	public void setNeedUserData(String needUserData) {
		this.needUserData = needUserData;
	}

	@Override
	public String toString() {
		return "WiseTransactionStatusRequestDTO [rgtn=" + rgtn +",loginId=" + loginId +",wiseTransactionId=" + wiseTransactionId +",isProd=" + isProd +",needUserData=" + needUserData +" ]";
	}

}

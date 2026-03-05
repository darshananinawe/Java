package com.api.remitGuru.webapi.entity;

public class WiseBankDepositeDetailsRequestDTO extends RemitAPIRequestDTO  {
	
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
		return "WiseBankDepositeDetailsDTO [rgtn=" + rgtn +",loginId=" + loginId +" ]";
	}

}

package com.api.remitGuru.webapi.entity;

public class EditSenderRequestDTO extends RemitAPIRequestDTO {
	
	private String mobilePhoneCode;
	private String mobileNo;
	private String verifiedToken;
	
	
	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	@Override
	public String toString() {
		return "EditSenderRequestDTO [mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo
				+ ", verifiedToken=" + verifiedToken + "]";
	}


}

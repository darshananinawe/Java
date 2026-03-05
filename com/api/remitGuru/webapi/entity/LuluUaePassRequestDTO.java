package com.api.remitGuru.webapi.entity;

public class LuluUaePassRequestDTO extends RemitAPIRequestDTO {

	private String accessToken;
	private String mobileNumber;
	private String mobilePhoneCode;
	private String luluCustomerNumber;
	private String email;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getLuluCustomerNumber() {
		return luluCustomerNumber;
	}

	public void setLuluCustomerNumber(String luluCustomerNumber) {
		this.luluCustomerNumber = luluCustomerNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Override
	public String toString() {
		return "LuluUaePassRequestDTO [accessToken=" + accessToken + ", mobileNumber=" + mobileNumber + ", mobilePhoneCode=" + mobilePhoneCode + ", luluCustomerNumber=" + luluCustomerNumber + ", email=" + email + "]";
	}

}

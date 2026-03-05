package com.api.remitGuru.webapi.entity;

public class LuluLookupRequestDTO extends RemitAPIRequestDTO {

	private String accessToken;
	private String mobileNumber;
	private String mobilePhoneCode;
	private String idCode;
	private String id;

	// for V2
	private String idNumber;
	private String idType;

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

	public String getIdCode() {
		return idCode;
	}

	public void setIdCode(String idCode) {
		this.idCode = idCode;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getIdNumber() {
		return idNumber;
	}

	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}

	public String getIdType() {
		return idType;
	}

	public void setIdType(String idType) {
		this.idType = idType;
	}

	@Override
	public String toString() {
		return "LuluLookupRequestDTO [accessToken=" + accessToken + ", mobileNumber=" + mobileNumber + ", mobilePhoneCode=" + mobilePhoneCode + ", idCode=" + idCode + ", id=" + id + ", idNumber=" + idNumber + ", idType=" + idType + "]";
	}
}

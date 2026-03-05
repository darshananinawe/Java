package com.api.remitGuru.webapi.entity;

public class EditWhatsAppTransactionRequestDTO extends RemitAPIRequestDTO {

	private String userId;
	private String mobilePhoneCode;
	private String mobileNo;
	private String status;
	private String achAccId;

	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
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
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	@Override
	public String toString() {
		return "EditWhatsAppTransactionRequestDTO [userId=" + userId + ", mobilePhoneCode=" + mobilePhoneCode
				+ ", mobileNo=" + mobileNo + ", status=" + status + ", achAccId=" + achAccId + "]";
	}
	
}

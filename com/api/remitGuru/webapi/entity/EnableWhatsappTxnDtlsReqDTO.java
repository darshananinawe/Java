package com.api.remitGuru.webapi.entity;

public class EnableWhatsappTxnDtlsReqDTO extends RemitAPIRequestDTO {
	
	private String mobileNo;
	private String Status;
	private String achAccId;
	private String smsId;
	private String sendCountryCode;
	private String MobilePhoneCode;

	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getStatus() {
		return Status;
	}
	public void setStatus(String status) {
		Status = status;
	}
	public String getAchAccId() {
		return achAccId;
	}
	public String getSmsId() {
		return smsId;
	}
	public void setSmsId(String smsId) {
		this.smsId = smsId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	
	public String getMobilePhoneCode() {
		return MobilePhoneCode;
	}
	public void setMobilePhoneCode(String mobilePhoneCode) {
		MobilePhoneCode = mobilePhoneCode;
	}
	@Override
	public String toString() {
		return "EnableWhatsappTxnDtlsReqDTO [mobileNo=" + mobileNo + ", Status=" + Status + ", achAccId=" + achAccId
				+ ", smsId=" + smsId + ", sendCountryCode=" + sendCountryCode + ", MobilePhoneCode=" + MobilePhoneCode
				+ "]";
	}
	
	
}

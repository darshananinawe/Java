package com.api.remitGuru.webapi.entity;

public class ViewWhatsappTxnDtlsRespDTO extends RemitAPIResponseDTO  {
	
	private String smsRemitUsrId;
	private String userId;
	private String mobile;
	private String status;
	private String achAccId;
	private String channelId;
	private String smsId;
	private String sendCountryCode;
	
	public String getSmsRemitUsrId() {
		return smsRemitUsrId;
	}
	public void setSmsRemitUsrId(String smsRemitUsrId) {
		this.smsRemitUsrId = smsRemitUsrId;
	}
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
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
	public String getChannelId() {
		return channelId;
	}
	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	public String getSmsId() {
		return smsId;
	}
	public void setSmsId(String smsId) {
		this.smsId = smsId;
	}
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	@Override
	public String toString() {
		return "ViewWhatsappTxnDtlsRespDTO [smsRemitUsrId=" + smsRemitUsrId + ", userId=" + userId + ", mobile="
				+ mobile + ", status=" + status + ", achAccId=" + achAccId + ", channelId=" + channelId + ", smsId="
				+ smsId + ", sendCountryCode=" + sendCountryCode + "]";
	}
	
	
}

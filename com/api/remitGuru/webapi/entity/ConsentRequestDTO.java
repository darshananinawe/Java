package com.api.remitGuru.webapi.entity;

public class ConsentRequestDTO extends RemitAPIRequestDTO {
	
	private String source;
	private String userId;
	private String consent;
	private String verbiageRemark;
	
	public String getSource() {
		return source;
	}
	public void setSource(String source) {
		this.source = source;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getConsent() {
		return consent;
	}
	public void setConsent(String consent) {
		this.consent = consent;
	}
	public String getVerbiageRemark() {
		return verbiageRemark;
	}
	public void setVerbiageRemark(String verbiageRemark) {
		this.verbiageRemark = verbiageRemark;
	}
	
	@Override
	public String toString() {
		return "ConsentRequestDTO [source=" + source + ", userId=" + userId + ", consent=" + consent
				+ ", verbiageRemark=" + verbiageRemark + "]";
	}
	
}

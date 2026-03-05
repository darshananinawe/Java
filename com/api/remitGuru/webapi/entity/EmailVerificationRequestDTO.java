package com.api.remitGuru.webapi.entity;

public class EmailVerificationRequestDTO extends RemitAPIRequestDTO{
	
	private String loginId;
	private String senderName;
	private String emailId;
	private String emailVeriFlag;
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getSenderName() {
		return senderName;
	}

	public void setSenderName(String senderName) {
		this.senderName = senderName;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getEmailVeriFlag() {
		return emailVeriFlag;
	}
	public void setEmailVeriFlag(String emailVeriFlag) {
		this.emailVeriFlag = emailVeriFlag;
	}
	
	@Override
	public String toString() {
		return "EmailVerificationRequestDTO [loginId=" + loginId + ", senderName=" + senderName
				+ ", emailId=" + emailId + ", emailVeriFlag=" + emailVeriFlag + "]";
	}
}

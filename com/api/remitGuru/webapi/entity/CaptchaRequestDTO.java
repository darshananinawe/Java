package com.api.remitGuru.webapi.entity;

public class CaptchaRequestDTO extends RemitAPIRequestDTO {

	private String id;
	private String emailId;
	private String captchaResponse;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getCaptchaResponse() {
		return captchaResponse;
	}

	public void setCaptchaResponse(String captchaResponse) {
		this.captchaResponse = captchaResponse;
	}

	@Override
	public String toString() {
		return "CaptchaResponseDTO [id=" + id + ", emailId=" + emailId + ",captchaResponse=" + captchaResponse + "]";
	}

}

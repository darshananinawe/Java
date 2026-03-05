package com.api.remitGuru.webapi.entity;

public class CaptchaResponseDTO extends RemitAPIResponseDTO {

	private String id;
	private String captchaImage;
	private String verificationToken;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getVerificationToken() {
		return verificationToken;
	}

	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}

	public String getCaptchaImage() {
		return captchaImage;
	}

	public void setCaptchaImage(String captchaImage) {
		this.captchaImage = captchaImage;
	}

	@Override
	public String toString() {
		return "CaptchaResponseDTO [id=" + id + ", verificationToken=" + verificationToken + ", captchaImage=" + captchaImage + "]";
	}

}

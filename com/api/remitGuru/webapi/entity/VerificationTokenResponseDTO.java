package com.api.remitGuru.webapi.entity;

public class VerificationTokenResponseDTO extends RemitAPIResponseDTO {

	private String verificationToken;
	private String otpExpiryTime;
	private String noofAttempt;
	private String leadId;
	private String nickName;
	private String requirementResponse;

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public String getVerificationToken() {
		return verificationToken;
	}

	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}

	public String getOtpExpiryTime() {
		return otpExpiryTime;
	}

	public void setOtpExpiryTime(String otpExpiryTime) {
		this.otpExpiryTime = otpExpiryTime;
	}

	public String getNoofAttempt() {
		return noofAttempt;
	}

	public void setNoofAttempt(String noofAttempt) {
		this.noofAttempt = noofAttempt;
	}

	public String getLeadId() {
		return leadId;
	}

	public void setLeadId(String leadId) {
		this.leadId = leadId;
	}
	
	public String getRequirementResponse() {
		return requirementResponse;
	}

	public void setRequirementResponse(String requirementResponse) {
		this.requirementResponse = requirementResponse;
	}

	@Override
	public String toString() {
		return "VerificationTokenResponseDTO [verificationToken=" + verificationToken + ", otpExpiryTime="
				+ otpExpiryTime + ", noofAttempt=" + noofAttempt + ", leadId=" + leadId + ", nickName=" + nickName
				+ ", requirementResponse=" + requirementResponse + "]";
	}
	
}

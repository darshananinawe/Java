package com.api.remitGuru.webapi.entity;

public class TUVerificationResponseDTO extends RemitAPIResponseDTO {

	private String tuStatus;
	private String tuNextAction;
	private String tuReason;
	private String examData;
	private String verificationToken;
	private String examPage;
	
	public String getTuStatus() {
		return tuStatus;
	}
	public void setTuStatus(String tuStatus) {
		this.tuStatus = tuStatus;
	}
	public String getTuNextAction() {
		return tuNextAction;
	}
	public void setTuNextAction(String tuNextAction) {
		this.tuNextAction = tuNextAction;
	}
	public String getTuReason() {
		return tuReason;
	}
	public void setTuReason(String tuReason) {
		this.tuReason = tuReason;
	}
	
	public String getExamData() {
		return examData;
	}
	public void setExamData(String examData) {
		this.examData = examData;
	}
	public String getVerificationToken() {
		return verificationToken;
	}
	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}
	public String getExamPage() {
		return examPage;
	}
	public void setExamPage(String examPage) {
		this.examPage = examPage;
	}
	
	@Override
	public String toString() {
		return "TUVerificationResponseDTO [tuStatus=" + tuStatus + ", tuNextAction=" + tuNextAction + ", tuReason="
				+ tuReason + ", examData=" + examData + ", verificationToken=" + verificationToken + ", examPage="
				+ examPage + "]";
	}	
}

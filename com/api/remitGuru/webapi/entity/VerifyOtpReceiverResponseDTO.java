package com.api.remitGuru.webapi.entity;

public class VerifyOtpReceiverResponseDTO extends RemitAPIResponseDTO {

	private String loginId;
	private String firstName;
	private String lastName;
	private String verifiedToken;
	private String cdciStatus;
	private String impsStatus;
	private String fiStatus;
	private String ageStatus;
	private String fercoStatus;
	private String keywordStatus;
	
	public String getKeywordStatus() {
		return keywordStatus;
	}
	public void setKeywordStatus(String keywordStatus) {
		this.keywordStatus = keywordStatus;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getVerifiedToken() {
		return verifiedToken;
	}
	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}
	
	public String getCdciStatus() {
		return cdciStatus;
	}
	public void setCdciStatus(String cdciStatus) {
		this.cdciStatus = cdciStatus;
	}
	public String getImpsStatus() {
		return impsStatus;
	}
	public void setImpsStatus(String impsStatus) {
		this.impsStatus = impsStatus;
	}
	public String getFiStatus() {
		return fiStatus;
	}
	public void setFiStatus(String fiStatus) {
		this.fiStatus = fiStatus;
	}
	public String getAgeStatus() {
		return ageStatus;
	}
	public void setAgeStatus(String ageStatus) {
		this.ageStatus = ageStatus;
	}
	public String getFercoStatus() {
		return fercoStatus;
	}
	public void setFercoStatus(String fercoStatus) {
		this.fercoStatus = fercoStatus;
	}
	
	@Override
	public String toString() {
		return "VerifyOtpReceiverResponseDTO [loginId=" + loginId + ", firstName=" + firstName + ", lastName="
				+ lastName + ", verifiedToken=" + verifiedToken + ", cdciStatus=" + cdciStatus + ", impsStatus="
				+ impsStatus + ", fiStatus=" + fiStatus + ", ageStatus=" + ageStatus + ", fercoStatus=" + fercoStatus
				+ ", keywordStatus=" + keywordStatus + "]";
	}
}

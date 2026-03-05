package com.api.remitGuru.webapi.entity;

public class ExperianVerificationResponseDTO extends RemitAPIResponseDTO {

	private String experianStatus;
	private String experianNextAction;
	private String experianReason;
	
	public String getExperianStatus() {
		return experianStatus;
	}
	public void setExperianStatus(String experianStatus) {
		this.experianStatus = experianStatus;
	}
	public String getExperianNextAction() {
		return experianNextAction;
	}
	public void setExperianNextAction(String experianNextAction) {
		this.experianNextAction = experianNextAction;
	}
	public String getExperianReason() {
		return experianReason;
	}
	public void setExperianReason(String experianReason) {
		this.experianReason = experianReason;
	}
	
	@Override
	public String toString() {
		return "ExperianVerificationResponseDTO [experianStatus=" + experianStatus + ", experianNextAction="
				+ experianNextAction + ", experianReason=" + experianReason + "]";
	}
	
}

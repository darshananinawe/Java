package com.api.remitGuru.webapi.entity;

public class ViAmericaTxnVerifyResponseDTO extends RemitAPIResponseDTO {
	
	private String needID;
	private String needKYC;
	private String needImage;
	private String requiredDocumentInfo;
	private String complianceEngine;
	private String validationMessage;
	
	public String getNeedID() {
		return needID;
	}
	public void setNeedID(String needID) {
		this.needID = needID;
	}
	public String getNeedKYC() {
		return needKYC;
	}
	public void setNeedKYC(String needKYC) {
		this.needKYC = needKYC;
	}
	public String getNeedImage() {
		return needImage;
	}
	public void setNeedImage(String needImage) {
		this.needImage = needImage;
	}
	public String getRequiredDocumentInfo() {
		return requiredDocumentInfo;
	}
	public void setRequiredDocumentInfo(String requiredDocumentInfo) {
		this.requiredDocumentInfo = requiredDocumentInfo;
	}
	public String getComplianceEngine() {
		return complianceEngine;
	}
	public void setComplianceEngine(String complianceEngine) {
		this.complianceEngine = complianceEngine;
	}
	public String getValidationMessage() {
		return validationMessage;
	}
	public void setValidationMessage(String validationMessage) {
		this.validationMessage = validationMessage;
	}
	
	@Override
	public String toString() {
		return "ViAmericaTxnVerifyResponseDTO [needID=" + needID + ", needKYC=" + needKYC + ", needImage=" + needImage
				+ ", requiredDocumentInfo=" + requiredDocumentInfo + ", complianceEngine=" + complianceEngine
				+ ", validationMessage=" + validationMessage + "]";
	}
	
	
	
	

}

package com.api.remitGuru.webapi.entity;

public class TxnBulkUploadDTO extends RemitAPIRequestXSSByPassDTO {

	private String docType;
	private String docExtension;
	private String docName;
	private String docSize;
	private String document;

	private String countryCode;
	private String agentId;
	private String branchId;
	private String corporateId;

	public String getDocType() {
		return docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getDocExtension() {
		return docExtension;
	}

	public void setDocExtension(String docExtension) {
		this.docExtension = docExtension;
	}

	public String getDocName() {
		return docName;
	}

	public void setDocName(String docName) {
		this.docName = docName;
	}

	public String getDocSize() {
		return docSize;
	}

	public void setDocSize(String docSize) {
		this.docSize = docSize;
	}

	public String getDocument() {
		return document;
	}

	public void setDocument(String document) {
		this.document = document;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getBranchId() {
		return branchId;
	}

	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}

	public String getCorporateId() {
		return corporateId;
	}

	public void setCorporateId(String corporateId) {
		this.corporateId = corporateId;
	}

	@Override
	public String toString() {
		return "TxnBulkUploadDTO [docType=" + docType + ", docExtension=" + docExtension + ", docName=" + docName + ", docSize=" + docSize + ", document=" + document + ", countryCode=" + countryCode + ", agentId=" + agentId + ", branchId=" + branchId + ", corporateId=" + corporateId + "]";
	}

}

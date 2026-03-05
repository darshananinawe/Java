package com.api.remitGuru.webapi.entity;

public class UserDocUploadResponseDTO extends RemitAPIResponseDTO {

	private String srduId;
	private String docName;

	public String getSrduId() {
		return srduId;
	}

	public void setSrduId(String srduId) {
		this.srduId = srduId;
	}	

	public String getDocName() {
		return docName;
	}

	public void setDocName(String docName) {
		this.docName = docName;
	}

	@Override
	public String toString() {
		return "UserDocUploadResponseDTO [srduId=" + srduId + ", docName=" + docName + "]";
	}

}

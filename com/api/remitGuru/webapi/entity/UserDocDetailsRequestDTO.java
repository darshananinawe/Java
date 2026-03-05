package com.api.remitGuru.webapi.entity;

public class UserDocDetailsRequestDTO extends RemitAPIRequestDTO {

	private String fileId;
	private String fileName;
	private String docType;
	
	public String getFileId() {
		return fileId;
	}
	public void setFileId(String fileId) {
		this.fileId = fileId;
	}
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public String getDocType() {
		return docType;
	}
	public void setDocType(String docType) {
		this.docType = docType;
	}
	@Override
	public String toString() {
		return "UserDocDetailsRequestDTO [fileId=" + fileId + ", fileName=" + fileName + ", docType=" + docType + "]";
	}
}

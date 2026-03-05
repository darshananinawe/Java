package com.api.remitGuru.webapi.entity;

public class UserDocDetailsResponseDTO extends RemitAPIResponseDTO{

	private String fileName;
	private String document;
	private String docType;
	private String originalFileName;
	
	public String getOriginalFileName() {
		return originalFileName;
	}
	public void setOriginalFileName(String originalFileName) {
		this.originalFileName = originalFileName;
	}
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public String getDocument() {
		return document;
	}
	public void setDocument(String document) {
		this.document = document;
	}
	public String getDocType() {
		return docType;
	}
	public void setDocType(String docType) {
		this.docType = docType;
	}
	@Override
	public String toString() {
		return "UserDocDetailsResponseDTO [fileName=" + fileName + ", document=" + document + ", docType=" + docType
				 + ", originalFileName=" + originalFileName + "]";
	}
}

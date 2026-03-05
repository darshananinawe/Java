package com.api.remitGuru.webapi.entity;

public class DocUploadFileResDTO extends RemitAPIResponseDTO{
	
	private String fileName;
	
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	
	@Override
	public String toString() {
		return "DocUploadFileResDTO [fileName=" + fileName + "]";
	}
	
}

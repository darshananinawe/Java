package com.api.remitGuru.webapi.entity;

public class CustomercareComplaintRequestDTO extends RemitAPIRequestDTO {
	private String tfpin; 
	private String complaintCode ;
	private String complaintName ;
	private String transferType;
	
	public String getTfpin() {
		return tfpin;
	}
	public void setTfpin(String tfpin) {
		this.tfpin = tfpin;
	}
	public String getComplaintCode() {
		return complaintCode;
	}
	public void setComplaintCode(String complaintCode) {
		this.complaintCode = complaintCode;
	}
	public String getComplaintName() {
		return complaintName;
	}
	public void setComplaintName(String complaintName) {
		this.complaintName = complaintName;
	}
	
	public String getTransferType() {
		return transferType;
	}
	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}
	
	@Override
	public String toString() {
		return "CustomercareComplaintRequestDTO [tfpin=" + tfpin + ", complaintCode=" + complaintCode
				+ ", complaintName=" + complaintName + ", transferType=" + transferType + "]";
	}
	
	
}

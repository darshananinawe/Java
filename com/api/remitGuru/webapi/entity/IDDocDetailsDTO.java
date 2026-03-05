package com.api.remitGuru.webapi.entity;

public class IDDocDetailsDTO {
	
	 private String idDocType;
	 private String idDocValue;
	 private String idDocIssueBy;
	 private String idDocIssueDate;
	 private String idDocExpiryDate;
	 
	public String getIdDocType() {
		return idDocType;
	}
	public void setIdDocType(String idDocType) {
		this.idDocType = idDocType;
	}
	public String getIdDocValue() {
		return idDocValue;
	}
	public void setIdDocValue(String idDocValue) {
		this.idDocValue = idDocValue;
	}
	public String getIdDocIssueBy() {
		return idDocIssueBy;
	}
	public void setIdDocIssueBy(String idDocIssueBy) {
		this.idDocIssueBy = idDocIssueBy;
	}
	public String getIdDocIssueDate() {
		return idDocIssueDate;
	}
	public void setIdDocIssueDate(String idDocIssueDate) {
		this.idDocIssueDate = idDocIssueDate;
	}
	public String getIdDocExpiryDate() {
		return idDocExpiryDate;
	}
	public void setIdDocExpiryDate(String idDocExpiryDate) {
		this.idDocExpiryDate = idDocExpiryDate;
	}
	@Override
	public String toString() {
		return "IDDocDetailsDTO [idDocType=" + idDocType + ", idDocValue=" + idDocValue + ", idDocIssueBy="
				+ idDocIssueBy + ", idDocIssueDate=" + idDocIssueDate + ", idDocExpiryDate=" + idDocExpiryDate + "]";
	}
	
}

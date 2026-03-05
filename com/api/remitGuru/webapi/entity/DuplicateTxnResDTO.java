package com.api.remitGuru.webapi.entity;

public class DuplicateTxnResDTO extends RemitAPIResponseDTO {
	
	private String isDuplicate;
	
	public String getIsDuplicate() {
		return isDuplicate;
	}
	
	public void setIsDuplicate(String isDuplicate) {
		this.isDuplicate = isDuplicate;
	}
	
	@Override
	public String toString() {
		return "DuplicateTxnResDTO [isDuplicate=" + isDuplicate + "]";
	}
}

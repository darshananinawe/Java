package com.api.remitGuru.webapi.entity;

public class RecvIbanResponseDTO extends RemitAPIResponseDTO {
	
	private String identifercode ;
	private String identifername ;
	private String validationtype ; 
	private String minsize ;
	private String maxsize ;
	public String getIdentifercode() {
		return identifercode;
	}
	public void setIdentifercode(String identifercode) {
		this.identifercode = identifercode;
	}
	public String getIdentifername() {
		return identifername;
	}
	public void setIdentifername(String identifername) {
		this.identifername = identifername;
	}
	public String getValidationtype() {
		return validationtype;
	}
	public void setValidationtype(String validationtype) {
		this.validationtype = validationtype;
	}
	public String getMinsize() {
		return minsize;
	}
	public void setMinsize(String minsize) {
		this.minsize = minsize;
	}
	public String getMaxsize() {
		return maxsize;
	}
	public void setMaxsize(String maxsize) {
		this.maxsize = maxsize;
	}
	@Override
	public String toString() {
		return "RecvIbanResponseDTO [identifercode=" + identifercode + ", identifername=" + identifername
				+ ", validationtype=" + validationtype + ", minsize=" + minsize + ", maxsize=" + maxsize + "]";
	}

	
	
	
}

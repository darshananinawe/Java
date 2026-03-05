package com.api.remitGuru.webapi.entity;

public class TransfastStatusRequestDTO extends RemitAPIRequestDTO{

	private String extRefNo;
	private String tfpin;
	
	public String getExtRefNo() {
		return extRefNo;
	}
	public void setExtRefNo(String extRefNo) {
		this.extRefNo = extRefNo;
	}
	public String getTfpin() {
		return tfpin;
	}
	public void setTfpin(String tfpin) {
		this.tfpin = tfpin;
	}
	@Override
	public String toString() {
		return "TransfastStatusRequestDTO [extRefNo=" + extRefNo + ", tfpin=" + tfpin + "]";
	}
	
}

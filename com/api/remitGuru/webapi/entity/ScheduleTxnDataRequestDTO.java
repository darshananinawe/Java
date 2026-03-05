package com.api.remitGuru.webapi.entity;

public class ScheduleTxnDataRequestDTO extends RemitAPIRequestDTO {
	
	private String rpId;
	private String rptRefNo;
	private String recordToken;
	
	public String getRptRefNo() {
		return rptRefNo;
	}
	public void setRptRefNo(String rptRefNo) {
		this.rptRefNo = rptRefNo;
	}
	public String getRpId() {
		return rpId;
	}
	public void setRpId(String rpId) {
		this.rpId = rpId;
	}
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	
	@Override
	public String toString() {
		return "ScheduleTxnDataRequestDTO [rpId=" + rpId + ", rptRefNo=" + rptRefNo + ", recordToken=" + recordToken
				+ "]";
	}
}

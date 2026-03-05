package com.api.remitGuru.webapi.entity;

public class ScheduleTransactionCancelRequestDTO extends RemitAPIRequestDTO{
	
	private String rpId;
	private String rptRefNo;
	private String rgtn;
	private String strId;
	private String recordToken;
	private String uniqueRefNo;
	
	public String getUniqueRefNo() {
		return uniqueRefNo;
	}
	public void setUniqueRefNo(String uniqueRefNo) {
		this.uniqueRefNo = uniqueRefNo;
	}
	public String getRptRefNo() {
		return rptRefNo;
	}
	public void setRptRefNo(String rptRefNo) {
		this.rptRefNo = rptRefNo;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	public String getRpId() {
		return rpId;
	}
	public void setRpId(String rpId) {
		this.rpId = rpId;
	}
	public String getStrId() {
		return strId;
	}
	public void setStrId(String strId) {
		this.strId = strId;
	}
	
	@Override
	public String toString() {
		return "ScheduleTransactionCancelRequestDTO [rpId=" + rpId + ", rptRefNo=" + rptRefNo + ", rgtn=" + rgtn
				+ ", strId=" + strId + ", recordToken=" + recordToken + "]";
	}

}

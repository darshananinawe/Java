package com.api.remitGuru.webapi.entity;

public class ScheduleTxnAddResponseDTO extends RemitAPIResponseDTO{

	private String rpId;
	private String rptRefNo;
	private String uniqueRefNo;
	
	public String getUniqueRefNo() {
		return uniqueRefNo;
	}

	public void setUniqueRefNo(String uniqueRefNo) {
		this.uniqueRefNo = uniqueRefNo;
	}

	public String getRpId() {
		return rpId;
	}
	
	public void setRpId(String rpId) {
		this.rpId = rpId;
	}
	
	public String getRptRefNo() {
		return rptRefNo;
	}
	
	public void setRptRefNo(String rptRefNo) {
		this.rptRefNo = rptRefNo;
	}
	
	@Override
	public String toString() {
		return "ScheduleTxnAddResponseDTO [rpId=" + rpId + ", rptRefNo=" + rptRefNo + ", uniqueRefNo=" + uniqueRefNo
				+ "]";
	}
}

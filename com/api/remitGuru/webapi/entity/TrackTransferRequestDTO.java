package com.api.remitGuru.webapi.entity;

public class TrackTransferRequestDTO extends RemitAPIRequestDTO {

	private String rgtn;
	private String loginId;
	private String agencyToken;	
	
	private String super_admin_id;
	private String super_admin_password;
	private String transaction_reference;
	private String extRefId;
	private String extRefNo;
	
	public String getExtRefNo() {
		return extRefNo;
	}

	public void setExtRefNo(String extRefNo) {
		this.extRefNo = extRefNo;
	}

	public String getTransaction_reference() {
		return transaction_reference;
	}

	public void setTransaction_reference(String transaction_reference) {
		this.transaction_reference = transaction_reference;
	}

	public String getSuper_admin_id() {
		return super_admin_id;
	}

	public void setSuper_admin_id(String super_admin_id) {
		this.super_admin_id = super_admin_id;
	}

	public String getSuper_admin_password() {
		return super_admin_password;
	}

	public void setSuper_admin_password(String super_admin_password) {
		this.super_admin_password = super_admin_password;
	}

	public String getAgencyToken() {
		return agencyToken;
	}

	public void setAgencyToken(String agencyToken) {
		this.agencyToken = agencyToken;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
	public String getExtRefId() {
		return extRefId;
	}

	public void setExtRefId(String extRefId) {
		this.extRefId = extRefId;
	}

	@Override
	public String toString() {
		return "TrackTransferRequestDTO [rgtn=" + rgtn + ", loginId=" + loginId + ", agencyToken=" + agencyToken+ ", extRefNo=" + extRefNo + "]";
	}

}

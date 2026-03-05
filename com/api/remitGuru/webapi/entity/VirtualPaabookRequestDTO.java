package com.api.remitGuru.webapi.entity;

public class VirtualPaabookRequestDTO extends RemitAPIRequestDTO {

	String vaId;
	String status;
	String pbId;
	String fieldValue2;
	String fieldValue3;
	String verifiedToken;
	
	public String getPbId() {
		return pbId;
	}

	public void setPbId(String pbId) {
		this.pbId = pbId;
	}

	public String getVaId() {
		return vaId;
	}

	public void setVaId(String vaId) {
		this.vaId = vaId;
	}
	
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFieldValue2() {
		return fieldValue2;
	}

	public void setFieldValue2(String fieldValue2) {
		this.fieldValue2 = fieldValue2;
	}

	public String getFieldValue3() {
		return fieldValue3;
	}

	public void setFieldValue3(String fieldValue3) {
		this.fieldValue3 = fieldValue3;
	}
	
	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}
	
	@Override
	public String toString() {
		return "VirtualPaabookRequestDTO [vaId=" + vaId + ", status=" + status + ", pbId=" + pbId + ", fieldValue2="
				+ fieldValue2 + ", fieldValue3=" + fieldValue3 + ", verifiedToken=" + verifiedToken + "]";
	}
}

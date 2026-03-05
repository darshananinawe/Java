package com.api.remitGuru.webapi.entity;

public class RexAuthorizeTransactionRequestDTO extends RemitAPIRequestDTO {

	private String partnerTransactionNo;

	public String getPartnerTransactionNo() {
		return partnerTransactionNo;
	}

	public void setPartnerTransactionNo(String partnerTransactionNo) {
		this.partnerTransactionNo = partnerTransactionNo;
	}

	@Override
	public String toString() {
		return "RexStatusCheckRequestDTO [partnerTransactionNo=" + partnerTransactionNo + "]";
	}

}

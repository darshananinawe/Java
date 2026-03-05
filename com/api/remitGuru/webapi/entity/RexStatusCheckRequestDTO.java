package com.api.remitGuru.webapi.entity;

public class RexStatusCheckRequestDTO extends RemitAPIRequestDTO {

	private String partnerTransactionNo;
	private String productID;

	public String getPartnerTransactionNo() {
		return partnerTransactionNo;
	}

	public void setPartnerTransactionNo(String partnerTransactionNo) {
		this.partnerTransactionNo = partnerTransactionNo;
	}

	public String getProductID() {
		return productID;
	}

	public void setProductID(String productID) {
		this.productID = productID;
	}

	@Override
	public String toString() {
		return "RexStatusCheckRequestDTO [partnerTransactionNo=" + partnerTransactionNo + ", productID=" + productID + "]";
	}

}

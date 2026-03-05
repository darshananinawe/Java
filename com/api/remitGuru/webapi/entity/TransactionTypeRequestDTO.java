package com.api.remitGuru.webapi.entity;

public class TransactionTypeRequestDTO  extends RemitAPIRequestDTO{
	private String transactionType ;
	
	private String agencyId  ;
	public String getTransactionType() {
		return transactionType;
	}
	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}
	
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	@Override
	public String toString() {
		return "TransactionTypeRequestDTO [transactionType=" + transactionType + ", agencyId=" + agencyId + "]";
	}
	 
 
	
}

package com.api.remitGuru.webapi.entity;

public class UniqueIdentiferRequestDTO extends RemitAPIRequestDTO {

	private String  idFor;
	private String countryCode;
	private String txnProof;
	

	@Override
	public String toString() {
		return "UniqueIdentiferRequestDTO [idFor=" + idFor + ", countryCode=" + countryCode + ", txnProof=" + txnProof
				+ "]";
	}



	public String getTxnProof() {
		return txnProof;
	}



	public void setTxnProof(String txnProof) {
		this.txnProof = txnProof;
	}



	public String getIdFor() {
		return idFor;
	}

	public void setIdFor(String idFor) {
		this.idFor = idFor;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

}

package com.api.remitGuru.webapi.entity;

public class WiseTransRequirementResponseDTO extends RemitAPIResponseDTO {
	
	private String transferReference;
	private String transferPurpose;
	private String transferSubPurpose;
	private String sourceOfFunds;
	private String transferResponse;
	
	public String getTransferReference() {
		return transferReference;
	}

	public void setTransferReference(String transferReference) {
		this.transferReference = transferReference;
	}

	public String getTransferPurpose() {
		return transferPurpose;
	}

	public void setTransferPurpose(String transferPurpose) {
		this.transferPurpose = transferPurpose;
	}

	public String getTransferSubPurpose() {
		return transferSubPurpose;
	}

	public void setTransferSubPurpose(String transferSubPurpose) {
		this.transferSubPurpose = transferSubPurpose;
	}

	public String getSourceOfFunds() {
		return sourceOfFunds;
	}

	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}
	
	public String getTransferResponse() {
		return transferResponse;
	}

	public void setTransferResponse(String transferResponse) {
		this.transferResponse = transferResponse;
	}

	@Override
	public String toString() {
		return "WiseTransRequirementResponseDTO [transferReference=" + transferReference + ", transferPurpose="
				+ transferPurpose + ", transferSubPurpose=" + transferSubPurpose + ", sourceOfFunds=" + sourceOfFunds
				+ ", transferResponse=" + transferResponse + "]";
	}

}

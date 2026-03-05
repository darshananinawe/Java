package com.api.remitGuru.webapi.entity;

public class ShuftiProOffSiteRequestDTO extends RemitAPIRequestDTO {

	private String documentProof;
	private String additionalProof;
	private String addressProof;
	private String reference;

	public String getDocumentProof() {
		return documentProof;
	}

	public void setDocumentProof(String documentProof) {
		this.documentProof = documentProof;
	}

	public String getAdditionalProof() {
		return additionalProof;
	}

	public void setAdditionalProof(String additionalProof) {
		this.additionalProof = additionalProof;
	}

	public String getAddressProof() {
		return addressProof;
	}

	public void setAddressProof(String addressProof) {
		this.addressProof = addressProof;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	@Override
	public String toString() {
		return "ShuftiProOffSiteRequestDTO [documentProof=" + documentProof + ", additionalProof=" + additionalProof
				+ ", addressProof=" + addressProof + ", reference=" + reference + "]";
	}

}

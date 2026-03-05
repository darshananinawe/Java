package com.api.remitGuru.webapi.entity;

public class ShiuftiProOnSiteRequestDTO extends RemitAPIRequestXSSByPassDTO {

	private String reference;
	private String redirectUrl;
	private String callBackUrl;
	private String callBackResponse;
	private String onsiteRequest;
	private String onsiteResponse;
	private String verifyType;
	private String docType1;
	private String docCountryCode1;
	private String docProvince1;
	private String docType2;
	private String docCountryCode2;
	private String docProvince2;
	private String proofImage;
	
	public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	public String getCallBackUrl() {
		return callBackUrl;
	}

	public void setCallBackUrl(String callBackUrl) {
		this.callBackUrl = callBackUrl;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public String getCallBackResponse() {
		return callBackResponse;
	}

	public void setCallBackResponse(String callBackResponse) {
		this.callBackResponse = callBackResponse;
	}

	public String getOnsiteRequest() {
		return onsiteRequest;
	}

	public void setOnsiteRequest(String onsiteRequest) {
		this.onsiteRequest = onsiteRequest;
	}

	public String getOnsiteResponse() {
		return onsiteResponse;
	}

	public void setOnsiteResponse(String onsiteResponse) {
		this.onsiteResponse = onsiteResponse;
	}
	
	public String getVerifyType() {
		return verifyType;
	}

	public void setVerifyType(String verifyType) {
		this.verifyType = verifyType;
	}
	
	public String getDocType1() {
		return docType1;
	}

	public void setDocType1(String docType1) {
		this.docType1 = docType1;
	}

	public String getDocCountryCode1() {
		return docCountryCode1;
	}

	public void setDocCountryCode1(String docCountryCode1) {
		this.docCountryCode1 = docCountryCode1;
	}

	public String getDocProvince1() {
		return docProvince1;
	}

	public void setDocProvince1(String docProvince1) {
		this.docProvince1 = docProvince1;
	}

	public String getDocType2() {
		return docType2;
	}

	public void setDocType2(String docType2) {
		this.docType2 = docType2;
	}

	public String getDocCountryCode2() {
		return docCountryCode2;
	}

	public void setDocCountryCode2(String docCountryCode2) {
		this.docCountryCode2 = docCountryCode2;
	}

	public String getDocProvince2() {
		return docProvince2;
	}

	public void setDocProvince2(String docProvince2) {
		this.docProvince2 = docProvince2;
	}
	
	public String getProofImage() {
		return proofImage;
	}

	public void setProofImage(String proofImage) {
		this.proofImage = proofImage;
	}
	
	@Override
	public String toString() {
		return "ShiuftiProOnSiteRequestDTO [reference=" + reference + ", redirectUrl=" + redirectUrl + ", callBackUrl="
				+ callBackUrl + ", callBackResponse=" + callBackResponse + ", onsiteRequest=" + onsiteRequest
				+ ", onsiteResponse=" + onsiteResponse + ", verifyType=" + verifyType + ", docType1=" + docType1
				+ ", docCountryCode1=" + docCountryCode1 + ", docProvince1=" + docProvince1 + ", docType2=" + docType2
				+ ", docCountryCode2=" + docCountryCode2 + ", docProvince2=" + docProvince2 + ", proofImage="
				+ proofImage + "]";
	}

}

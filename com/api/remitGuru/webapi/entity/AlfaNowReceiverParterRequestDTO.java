package com.api.remitGuru.webapi.entity;

public class AlfaNowReceiverParterRequestDTO extends RemitAPIRequestDTO {

	private String txnRefNo;

	private String statusCode;

	private String statusRemarks;
	private String agencyToken;
	
	private String payoutLocation;
	private String docType;
	private String docIdNumber;
	private String docIssueDate;
	private String docExpiryDate;
	private String dob;
	private String address;
	private String mobileCountryCode;
	private String mobileNo;
	private String gender;
	
	
	public String getPayoutLocation() {
		return payoutLocation;
	}

	public void setPayoutLocation(String payoutLocation) {
		this.payoutLocation = payoutLocation;
	}

	public String getDocType() {
		return docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getDocIdNumber() {
		return docIdNumber;
	}

	public void setDocIdNumber(String docIdNumber) {
		this.docIdNumber = docIdNumber;
	}

	public String getDocIssueDate() {
		return docIssueDate;
	}

	public void setDocIssueDate(String docIssueDate) {
		this.docIssueDate = docIssueDate;
	}

	public String getDocExpiryDate() {
		return docExpiryDate;
	}

	public void setDocExpiryDate(String docExpiryDate) {
		this.docExpiryDate = docExpiryDate;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getMobileCountryCode() {
		return mobileCountryCode;
	}

	public void setMobileCountryCode(String mobileCountryCode) {
		this.mobileCountryCode = mobileCountryCode;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getAgencyToken() {
		return agencyToken;
	}

	public void setAgencyToken(String agencyToken) {
		this.agencyToken = agencyToken;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public String getStatusRemarks() {
		return statusRemarks;
	}

	public void setStatusRemarks(String statusRemarks) {
		this.statusRemarks = statusRemarks;
	}
	
	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	@Override
	public String toString() {
		return "AlfaNowReceiverParterRequestDTO [txnRefNo=" + txnRefNo + ", statusCode=" + statusCode
				+ ", statusRemarks=" + statusRemarks + ", agencyToken=" + agencyToken 
				+ ", payoutLocation=" + payoutLocation + ", docType=" + docType 
				+ ", docIdNumber=" + docIdNumber + ", docIssueDate=" + docIssueDate 
				+ ", docExpiryDate=" + docExpiryDate + ", dob=" + dob 
				+ ", address=" + address + ", mobileCountryCode=" + mobileCountryCode 
				+ ", mobileNo=" + mobileNo + ", gender=" + gender 
				+ "]";
	}
 

}

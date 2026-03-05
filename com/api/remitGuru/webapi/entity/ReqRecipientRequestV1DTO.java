package com.api.remitGuru.webapi.entity;

import java.util.HashMap;

public class ReqRecipientRequestV1DTO extends RemitAPIRequestDTO {

	private String reqType;
    private HashMap<String, Object> senderDetails;
    private HashMap<String, Object> senderContactDetails;
    private HashMap<String, Object> senderAddressDetails;
    private HashMap<String, Object> receiverDetails;
    private HashMap<String, Object> receiverContactDetails;
    private HashMap<String, Object> receiverAddressDetails;
    private HashMap<String, Object> receiverAccountDetails;
    private HashMap<String, Object> transactionDetails;
   
    public String getReqType() {
		return reqType;
	}

	public void setReqType(String reqType) {
		this.reqType = reqType;
	}
	
	public HashMap<String, Object> getSenderDetails() {
		return senderDetails;
	}
	public void setSenderDetails(HashMap<String, Object> senderDetails) {
		this.senderDetails = senderDetails;
	}
	public HashMap<String, Object> getSenderContactDetails() {
		return senderContactDetails;
	}
	public void setSenderContactDetails(HashMap<String, Object> senderContactDetails) {
		this.senderContactDetails = senderContactDetails;
	}
	public HashMap<String, Object> getSenderAddressDetails() {
		return senderAddressDetails;
	}
	public void setSenderAddressDetails(HashMap<String, Object> senderAddressDetails) {
		this.senderAddressDetails = senderAddressDetails;
	}
	public HashMap<String, Object> getReceiverDetails() {
		return receiverDetails;
	}
	public void setReceiverDetails(HashMap<String, Object> receiverDetails) {
		this.receiverDetails = receiverDetails;
	}
	public HashMap<String, Object> getReceiverContactDetails() {
		return receiverContactDetails;
	}
	public void setReceiverContactDetails(HashMap<String, Object> receiverContactDetails) {
		this.receiverContactDetails = receiverContactDetails;
	}
	public HashMap<String, Object> getReceiverAddressDetails() {
		return receiverAddressDetails;
	}
	public void setReceiverAddressDetails(HashMap<String, Object> receiverAddressDetails) {
		this.receiverAddressDetails = receiverAddressDetails;
	}
	public HashMap<String, Object> getReceiverAccountDetails() {
		return receiverAccountDetails;
	}
	public void setReceiverAccountDetails(HashMap<String, Object> receiverAccountDetails) {
		this.receiverAccountDetails = receiverAccountDetails;
	}
	public HashMap<String, Object> getTransactionDetails() {
		return transactionDetails;
	}
	public void setTransactionDetails(HashMap<String, Object> transactionDetails) {
		this.transactionDetails = transactionDetails;
	}
	@Override
	public String toString() {
		return "ReqRecipientRequestV1DTO [ senderDetails=" + senderDetails
				+ ", senderContactDetails=" + senderContactDetails + ", senderAddressDetails=" + senderAddressDetails
				+ ", receiverDetails=" + receiverDetails + ", receiverContactDetails=" + receiverContactDetails
				+ ", receiverAddressDetails=" + receiverAddressDetails + ", receiverAccountDetails="
				+ receiverAccountDetails + ", transactionDetails=" + transactionDetails + "]";
	}
}

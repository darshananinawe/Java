package com.api.remitGuru.webapi.entity;

public class TransactionStatusTrackerResponseDTO extends RemitAPIResponseDTO
{
	private String txnRefNumber;
	private String bookingDate;
	private String bookingDateTz;
	private String statusCode;
	private String statusDesc;
	private String statusUpdateDate;
	private String subStatus;
	private String folio;
	private String transactionUUID;
	private String transactionID;
	
	public String getTxnRefNumber() {
		return txnRefNumber;
	}
	public void setTxnRefNumber(String txnRefNumber) {
		this.txnRefNumber = txnRefNumber;
	}
	
	public String getBookingDate() {
		return bookingDate;
	}
	public void setBookingDate(String bookingDate) {
		this.bookingDate = bookingDate;
	}
	public String getStatusCode() {
		return statusCode;
	}
	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}
	public String getStatusDesc() {
		return statusDesc;
	}
	public void setStatusDesc(String statusDesc) {
		this.statusDesc = statusDesc;
	}
	public String getStatusUpdateDate() {
		return statusUpdateDate;
	}
	public void setStatusUpdateDate(String statusUpdateDate) {
		this.statusUpdateDate = statusUpdateDate;
	}
	public String getBookingDateTz() {
		return bookingDateTz;
	}
	public void setBookingDateTz(String bookingDateTz) {
		this.bookingDateTz = bookingDateTz;
	}
	public String getSubStatus() {
		return subStatus;
	}
	public void setSubStatus(String subStatus) {
		this.subStatus = subStatus;
	}
	public String getFolio() {
		return folio;
	}
	public void setFolio(String folio) {
		this.folio = folio;
	}
	public String getTransactionUUID() {
		return transactionUUID;
	}
	public void setTransactionUUID(String transactionUUID) {
		this.transactionUUID = transactionUUID;
	}
	public String getTransactionID() {
		return transactionID;
	}
	public void setTransactionID(String transactionID) {
		this.transactionID = transactionID;
	}		
}

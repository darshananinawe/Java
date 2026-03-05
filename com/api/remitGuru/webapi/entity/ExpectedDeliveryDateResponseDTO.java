package com.api.remitGuru.webapi.entity;

public class ExpectedDeliveryDateResponseDTO extends RemitAPIResponseDTO {

	private String txnExpDeliveryDate;
	private String txnExpDeliveryDate_tz;
	private String bookingDate;
	
	public String getTxnExpDeliveryDate() {
		return txnExpDeliveryDate;
	}
	
	public void setTxnExpDeliveryDate(String txnExpDeliveryDate) {
		this.txnExpDeliveryDate = txnExpDeliveryDate;
	}
	
	public String getTxnExpDeliveryDate_tz() {
		return txnExpDeliveryDate_tz;
	}
	
	public void setTxnExpDeliveryDate_tz(String txnExpDeliveryDate_tz) {
		this.txnExpDeliveryDate_tz = txnExpDeliveryDate_tz;
	}
		
	public String getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(String bookingDate) {
		this.bookingDate = bookingDate;
	}

	@Override
	public String toString() {
		return "ExpectedDeliveryDateResponseDTO [txnExpDeliveryDate=" + txnExpDeliveryDate + ", txnExpDeliveryDate_tz="
				+ txnExpDeliveryDate_tz + ", bookingDate=" + bookingDate + "]";
	}	
}

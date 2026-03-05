package com.api.remitGuru.webapi.entity;

public class ScheduleTransactionListRequestDTO extends UserDataListRequestDTO {

	private String rptRefNo;
	private String bookingDateFrom;
	private String bookingDateTo;
	private String favouriteFlag;
	private String txnRefNo;
	
	public String getTxnRefNo() {
		return txnRefNo;
	}
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}
	public String getRptRefNo() {
		return rptRefNo;
	}
	public void setRptRefNo(String rptRefNo) {
		this.rptRefNo = rptRefNo;
	}
	public String getBookingDateFrom() {
		return bookingDateFrom;
	}
	public void setBookingDateFrom(String bookingDateFrom) {
		this.bookingDateFrom = bookingDateFrom;
	}
	public String getBookingDateTo() {
		return bookingDateTo;
	}
	public void setBookingDateTo(String bookingDateTo) {
		this.bookingDateTo = bookingDateTo;
	}
	public String getFavouriteFlag() {
		return favouriteFlag;
	}
	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}
	

	@Override
	public String toString() {
		return "ScheduleTransactionListRequestDTO [rptRefNo=" + rptRefNo + ", bookingDateFrom=" + bookingDateFrom
				+ ", bookingDateTo=" + bookingDateTo + ", favouriteFlag=" + favouriteFlag + ", txnRefNo=" + txnRefNo
				+ "]";
	}
}

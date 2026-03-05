package com.api.remitGuru.webapi.entity;

public class TransactionStatementRequestDTO extends RemitAPIRequestDTO {
	
	private String txnRefNo;
	private String status;
	private String bookingDateFrom;
	private String bookingDateTo;
	private String recvNickName;
	private String favouriteFlag;
	
	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}

	public String getFavouriteFlag() {
		return favouriteFlag;
	}

	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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

	@Override
	public String toString() {
		return "TransactionStatementRequestDTO [txnRefNo=" + txnRefNo + ", status=" + status + ", bookingDateFrom="
				+ bookingDateFrom + ", bookingDateTo=" + bookingDateTo + ", recvNickName=" + recvNickName
				+ ", favouriteFlag=" + favouriteFlag + "]";
	}

}

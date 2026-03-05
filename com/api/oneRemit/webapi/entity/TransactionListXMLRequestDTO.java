package com.api.oneRemit.webapi.entity;

import com.api.remitGuru.webapi.entity.TransactionListRequestDTO;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "transactionsQuery")
@XmlAccessorType(XmlAccessType.FIELD)
public class TransactionListXMLRequestDTO extends UserDataListRequestDTO {

	@XmlElement(nillable = true)
	private String txnRefNo= "";
	@XmlElement(nillable = true)
	private String recvNickName= "";
	@XmlElement(nillable = true)
	private String status= "";
	@XmlElement(nillable = true)
	private String bookingDateFrom= "";
	@XmlElement(nillable = true)
	private String bookingDateTo= "";
	@XmlElement(nillable = true)
	private String sendCountryCode= "";
	@XmlElement(nillable = true)
	private String sendCurrencyCode= "";
	@XmlElement(nillable = true)
	private String recvCountryCode= "";
	@XmlElement(nillable = true)
	private String recvCurrencyCode= "";

	@XmlElement(nillable = true)
	private String sendModeCode= "";
	@XmlElement(nillable = true)
	private String programCode= "";

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public String getRecvNickName() {
		return (recvNickName == null ? "" : recvNickName);
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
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

	public String getSendCountryCode() {
		return (sendCountryCode == null ? "" : sendCountryCode);
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	public String getSendCurrencyCode() {
		return (sendCurrencyCode == null ? "" : sendCurrencyCode);
	}

	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}

	public String getRecvCountryCode() {
		return (recvCountryCode == null ? "" : recvCountryCode);
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvCurrencyCode() {
		return (recvCurrencyCode == null ? "" : recvCurrencyCode);
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	public String getSendModeCode() {
		return sendModeCode;
	}

	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}

	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}

	@Override
	public String toString() {
		return "TransactionListRequestDTO [txnRefNo=" + txnRefNo + ", recvNickName=" + recvNickName + ", status="
				+ status + ", bookingDateFrom=" + bookingDateFrom + ", bookingDateTo=" + bookingDateTo
				+ ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", sendModeCode="
				+ sendModeCode + ", programCode=" + programCode + "]";
	}

	public TransactionListRequestDTO convert() {
		TransactionListRequestDTO t = new TransactionListRequestDTO();
		t.setBookingDateFrom(this.getBookingDateFrom());
		t.setBookingDateTo(this.getBookingDateTo());
		t.setChannelId(this.getChannelId());
		t.setClientId(this.getClientId());
		t.setDataFormat(this.getDataFormat());
		t.setFavouriteFlag(this.getFavouriteFlag());
		t.setGroupId(this.getGroupId());
		t.setIpAddress(this.getGroupId());
		t.setKeyword(this.getKeyword());
		t.setProgramCode(this.getProgramCode());
		t.setRecordsPerRequest(this.getRecordsPerRequest());
		t.setRecvCountryCode(this.getRecvCountryCode());
		t.setRecvCurrencyCode(this.getRecvCurrencyCode());
		t.setRecvNickName(this.getRecvNickName());
		t.setRemitRequestId(this.getRemitRequestId());
		t.setRequestId(this.getRequestId());
		t.setRequestType(this.getRequestType());
		t.setSearch(this.getSearch());
		t.setSendCountryCode(this.getSendCountryCode());
		t.setSendCurrencyCode(this.getSendCurrencyCode());
		t.setSendModeCode(this.getSendModeCode());
		t.setSessionId(this.getSessionId());
		t.setStartIndex(this.getStartIndex());
		t.setStatus(this.getStatus());
		t.setStatusFlag(this.getStatusFlag());
		t.setTxnRefNo(this.getTxnRefNo());
		t.setUserId(this.getUserId());
		t.setWebName(this.getWebName());
		return t;
	}

}

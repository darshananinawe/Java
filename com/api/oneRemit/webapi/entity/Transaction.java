package com.api.oneRemit.webapi.entity;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class Transaction {

	@XmlElement(nillable = true)
	private String rgtn;
	@XmlElement(nillable = true)
	private String txnRefNo;
	@XmlElement(nillable = true)
	private String sendModeCode;
	@XmlElement(nillable = true)
	private String programCode;
	@XmlElement(nillable = true)
	private String programName;
	@XmlElement(nillable = true)
	private String sendCountryCode;
	@XmlElement(nillable = true)
	private String sendCurrencyCode;
	@XmlElement(nillable = true)
	private String amount;
	@XmlElement(nillable = true)
	private String recvCountryCode;
	@XmlElement(nillable = true)
	private String recvCurrencyCode;
	@XmlElement(nillable = true)
	private String recvAmount;
	@XmlElement(nillable = true)
	private String receiverNickName;
	@XmlElement(nillable = true)
	private String receiverName;
	@XmlElement(nillable = true)
	private String bookingDate;
	@XmlElement(nillable = true)
	private String bookingDateTZ;
	@XmlElement(nillable = true)
	private String txnStatusCode;
	@XmlElement(nillable = true)
	private String txnStatus;
	@XmlElement(nillable = true)
	private String txnSubStatus;
	@XmlElement(nillable = true)
	private String txnCompletedDate;
	@XmlElement(nillable = true)
	private String expDeliveryDate;
	@XmlElement(nillable = true)
	private String expDeliveryDateTZ;
	@XmlElement(nillable = true)
	 String recordToken;

	public String getRecordToken() {
		return recordToken;
	}

	public String getExpDeliveryDate() {
		return expDeliveryDate;
	}
	
	public String getExpDeliveryDateTZ() {
		return expDeliveryDateTZ;
	}

	public String getTxnCompletedDate() {
		return txnCompletedDate;
	}

	public String getTxnSubStatus() {
		return txnSubStatus;
	}

	public String getTxnStatus() {
		return txnStatus;
	}

	public String getTxnStatusCode() {
		return txnStatusCode;
	}

	public String getBookingDate() {
		return bookingDate;
	}
	
	public String getBookingDateTZ() {
		return bookingDateTZ;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public String getReceiverNickName() {
		return receiverNickName;
	}

	public String getRecvAmount() {
		return recvAmount;
	}

	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public String getAmount() {
		return amount;
	}

	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public String getProgramName() {
		return programName;
	}

	public String getProgramCode() {
		return programCode;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public String getSendModeCode() {
		return sendModeCode;
	}

	public Transaction() {
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}

	public void setAmount(String amount) {
		this.amount = amount;

	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	public void setRecvAmount(String recvAmount) {
		this.recvAmount = recvAmount;
	}

	public void setReceiverNickName(String receiverNickName) {
		this.receiverNickName = receiverNickName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public void setBookingDate(String bookingDate) {
		this.bookingDate = bookingDate;
	}
	
	public void setBookingDateTZ(String bookingDateTZ) {
		this.bookingDateTZ = bookingDateTZ;
	}

	public void setTxnStatusCode(String txnStatusCode) {
		this.txnStatusCode = txnStatusCode;
	}

	public void setTxnStatus(String txnStatus) {
		this.txnStatus = txnStatus;
	}

	public void setTxnSubStatus(String txnSubStatus) {
		this.txnSubStatus = txnSubStatus;
	}

	public void setTxnCompletedDate(String txnCompletedDate) {
		this.txnCompletedDate = txnCompletedDate;
	}

	public void setExpDeliveryDate(String expDeliveryDate) {
		this.expDeliveryDate = expDeliveryDate;
	}
	
	public void setExpDeliveryDateTZ(String expDeliveryDateTZ) {
		this.expDeliveryDateTZ = expDeliveryDateTZ;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	@Override
	public String toString() {
		return "Transaction [rgtn=" + rgtn + ", txnRefNo=" + txnRefNo + ", sendModeCode=" + sendModeCode
				+ ", programCode=" + programCode + ", programName=" + programName + ", sendCountryCode="
				+ sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode + ", amount=" + amount
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", recvAmount="
				+ recvAmount + ", receiverNickName=" + receiverNickName + ", receiverName=" + receiverName
				+ ", bookingDate=" + bookingDate + ", bookingDateTZ=" + bookingDateTZ + ", txnStatusCode=" + txnStatusCode + ", txnStatus=" + txnStatus
				+ ", txnSubStatus=" + txnSubStatus + ", txnCompletedDate=" + txnCompletedDate + ", expDeliveryDate="
				+ expDeliveryDate + "expDeliveryDateTZ=" + expDeliveryDateTZ + ", recordToken=" + recordToken + "]";
	}
}

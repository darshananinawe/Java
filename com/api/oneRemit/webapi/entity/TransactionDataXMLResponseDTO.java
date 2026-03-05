package com.api.oneRemit.webapi.entity;

import com.api.remitGuru.webapi.entity.TransactionDataResponseDTO;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "transactionDetails")
@XmlAccessorType(XmlAccessType.FIELD)
public class TransactionDataXMLResponseDTO extends RemitAPIResponseDTO {

	@XmlElement(nillable = true)
	private String txnRefNumber = "" ;
	@XmlElement(nillable = true)
	private String rgtn = "" ;
	@XmlElement(nillable = true)
	private String sendModeCode = "" ;
	@XmlElement(nillable = true)
	private String sendCountry = "" ;
	@XmlElement(nillable = true)
	private String sendAmount = "" ;
	@XmlElement(nillable = true)
	private String sendAmountText = "" ;

	@XmlElement(nillable = true)
	private String exRateWithoutPromo = "" ;
	@XmlElement(nillable = true)
	private String exRate = "" ;
	@XmlElement(nillable = true)
	private String promoBenefit = "" ;

	@XmlElement(nillable = true)
	private String recvCountry = "" ;
	@XmlElement(nillable = true)
	private String recvAmount = "" ;
	@XmlElement(nillable = true)
	private String receiveAmountText = "" ;
	@XmlElement(nillable = true)
	private String receiverNickName = "" ;
	@XmlElement(nillable = true)
	private String receiverName = "" ;
	@XmlElement(nillable = true)
	private String recvBankName = "" ;
	@XmlElement(nillable = true)
	private String recvAccNumber = "" ;

	@XmlElement(nillable = true)
	private String bookingDate = "" ;
	@XmlElement(nillable = true)
	private String bookingDateTZ = "" ;
	@XmlElement(nillable = true)
	private String payDate = "" ;

	@XmlElement(nillable = true)
	private String transactionStatusCode = "" ;
	@XmlElement(nillable = true)
	private String transactionStatus = "" ;
	@XmlElement(nillable = true)
	private String transactionSubStatus = "" ;

	@XmlElement(nillable = true)
	private String senderBankName = "" ;
	@XmlElement(nillable = true)
	private String routingNumber = "" ;
	@XmlElement(nillable = true)
	private String senderAccountNo = "" ;

	@XmlElement(nillable = true)
	private String expDeliveryDate = "" ;
	@XmlElement(nillable = true)
	private String expDeliveryDateTZ = "" ;
	@XmlElement(nillable = true)
	private String showCancelButton = "" ;

	@XmlElement(nillable = true)
	private String pointEarnValue = "" ;
	@XmlElement(nillable = true)
	private String pointsEarn = "" ;

	@XmlElement(nillable = true)
	private String purpose = "" ;
	@XmlElement(nillable = true)
	private String traceNo = "" ;

	@XmlElement(nillable = true)
	private String recordToken = "" ;

	@XmlElement(nillable = true)
	private String bankAcc_labelCode = "" ;
	@XmlElement(nillable = true)
	private String bankAcc_captionCode = "" ;
	@XmlElement(nillable = true)
	private String bankAcc_valueCode = "" ;

	public String getTxnRefNumber() {
		return txnRefNumber;
	}

	public void setTxnRefNumber(String txnRefNumber) {
		this.txnRefNumber = txnRefNumber;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getSendModeCode() {
		return sendModeCode;
	}

	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}

	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}

	public String getSendAmount() {
		return sendAmount;
	}

	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}

	public String getSendAmountText() {
		return sendAmountText;
	}

	public void setSendAmountText(String sendAmountText) {
		this.sendAmountText = sendAmountText;
	}

	public String getExRateWithoutPromo() {
		return exRateWithoutPromo;
	}

	public void setExRateWithoutPromo(String exRateWithoutPromo) {
		this.exRateWithoutPromo = exRateWithoutPromo;
	}

	public String getExRate() {
		return exRate;
	}

	public void setExRate(String exRate) {
		this.exRate = exRate;
	}

	public String getPromoBenefit() {
		return promoBenefit;
	}

	public void setPromoBenefit(String promoBenefit) {
		this.promoBenefit = promoBenefit;
	}

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	public String getRecvAmount() {
		return recvAmount;
	}

	public void setRecvAmount(String recvAmount) {
		this.recvAmount = recvAmount;
	}

	public String getReceiveAmountText() {
		return receiveAmountText;
	}

	public void setReceiveAmountText(String receiveAmountText) {
		this.receiveAmountText = receiveAmountText;
	}

	public String getReceiverNickName() {
		return receiverNickName;
	}

	public void setReceiverNickName(String receiverNickName) {
		this.receiverNickName = receiverNickName;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getRecvBankName() {
		return recvBankName;
	}

	public void setRecvBankName(String recvBankName) {
		this.recvBankName = recvBankName;
	}

	public String getRecvAccNumber() {
		return recvAccNumber;
	}

	public void setRecvAccNumber(String recvAccNumber) {
		this.recvAccNumber = recvAccNumber;
	}

	public String getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(String bookingDate) {
		this.bookingDate = bookingDate;
	}	

	public String getBookingDateTZ() {
		return bookingDateTZ;
	}

	public void setBookingDateTZ(String bookingDateTZ) {
		this.bookingDateTZ = bookingDateTZ;
	}

	public String getPayDate() {
		return payDate;
	}

	public void setPayDate(String payDate) {
		this.payDate = payDate;
	}

	public String getTransactionStatusCode() {
		return transactionStatusCode;
	}

	public void setTransactionStatusCode(String transactionStatusCode) {
		this.transactionStatusCode = transactionStatusCode;
	}

	public String getTransactionStatus() {
		return transactionStatus;
	}

	public void setTransactionStatus(String transactionStatus) {
		this.transactionStatus = transactionStatus;
	}

	public String getTransactionSubStatus() {
		return transactionSubStatus;
	}

	public void setTransactionSubStatus(String transactionSubStatus) {
		this.transactionSubStatus = transactionSubStatus;
	}

	public String getSenderBankName() {
		return senderBankName;
	}

	public void setSenderBankName(String senderBankName) {
		this.senderBankName = senderBankName;
	}

	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}

	public String getSenderAccountNo() {
		return senderAccountNo;
	}

	public void setSenderAccountNo(String senderAccountNo) {
		this.senderAccountNo = senderAccountNo;
	}

	public String getExpDeliveryDate() {
		return expDeliveryDate;
	}

	public void setExpDeliveryDate(String expDeliveryDate) {
		this.expDeliveryDate = expDeliveryDate;
	}

	public String getExpDeliveryDateTZ() {
		return expDeliveryDateTZ;
	}

	public void setExpDeliveryDateTZ(String expDeliveryDateTZ) {
		this.expDeliveryDateTZ = expDeliveryDateTZ;
	}

	public String getShowCancelButton() {
		return showCancelButton;
	}

	public void setShowCancelButton(String showCancelButton) {
		this.showCancelButton = showCancelButton;
	}

	public String getPointEarnValue() {
		return pointEarnValue;
	}

	public void setPointEarnValue(String pointEarnValue) {
		this.pointEarnValue = pointEarnValue;
	}

	public String getPointsEarn() {
		return pointsEarn;
	}

	public void setPointsEarn(String pointsEarn) {
		this.pointsEarn = pointsEarn;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	public String getTraceNo() {
		return traceNo;
	}

	public void setTraceNo(String traceNo) {
		this.traceNo = traceNo;
	}

	public String getBankAcc_labelCode() {
		return bankAcc_labelCode;
	}

	public void setBankAcc_labelCode(String bankAcc_labelCode) {
		this.bankAcc_labelCode = bankAcc_labelCode;
	}

	public String getBankAcc_captionCode() {
		return bankAcc_captionCode;
	}

	public void setBankAcc_captionCode(String bankAcc_captionCode) {
		this.bankAcc_captionCode = bankAcc_captionCode;
	}

	public String getBankAcc_valueCode() {
		return bankAcc_valueCode;
	}

	public void setBankAcc_valueCode(String bankAcc_valueCode) {
		this.bankAcc_valueCode = bankAcc_valueCode;
	}

	@Override
	public String toString() {
		return "TransactionDataResponseDTO [txnRefNumber=" + txnRefNumber + ", rgtn=" + rgtn + ", sendModeCode="
				+ sendModeCode + ", sendCountry=" + sendCountry + ", sendAmount=" + sendAmount + ", sendAmountText="
				+ sendAmountText + ", exRateWithoutPromo=" + exRateWithoutPromo + ", exRate=" + exRate
				+ ", promoBenefit=" + promoBenefit + ", recvCountry=" + recvCountry + ", recvAmount=" + recvAmount
				+ ", receiveAmountText=" + receiveAmountText + ", receiverNickName=" + receiverNickName
				+ ", receiverName=" + receiverName + ", recvBankName=" + recvBankName + ", recvAccNumber="
				+ recvAccNumber + ", bookingDate=" + bookingDate + ", bookingDateTZ=" + bookingDateTZ + ", payDate=" + payDate + ", transactionStatusCode="
				+ transactionStatusCode + ", transactionStatus=" + transactionStatus + ", transactionSubStatus="
				+ transactionSubStatus + ", senderBankName=" + senderBankName + ", routingNumber=" + routingNumber
				+ ", senderAccountNo=" + senderAccountNo + ", expDeliveryDate=" + expDeliveryDate
				+ ", expDeliveryDateTZ=" + expDeliveryDateTZ + ", showCancelButton=" + showCancelButton + ", pointEarnValue=" + pointEarnValue + ", pointsEarn="
				+ pointsEarn + ", purpose=" + purpose + ", traceNo=" + traceNo + ", recordToken=" + recordToken
				+ ", bankAcc_labelCode=" + bankAcc_labelCode + ", bankAcc_captionCode=" + bankAcc_captionCode
				+ ", bankAcc_valueCode=" + bankAcc_valueCode + "]";
	}

	public TransactionDataXMLResponseDTO convert(TransactionDataResponseDTO txnDataResp) {
		this.setBankAcc_captionCode(getValue(txnDataResp.getBankAcc_captionCode()));
		this.setBankAcc_labelCode(getValue(txnDataResp.getBankAcc_labelCode()));
		this.setBankAcc_valueCode(getValue(txnDataResp.getBankAcc_valueCode()));
		this.setBookingDate(getValue(txnDataResp.getBookingDate()));
		this.setBookingDateTZ(getValue(txnDataResp.getBookingDateTZ()));
		this.setErrorCode(getValue(txnDataResp.getErrorCode()));
		this.setErrorMessage(getValue(txnDataResp.getErrorMessage()));
		this.setExpDeliveryDate(getValue(txnDataResp.getExpDeliveryDate()));
		this.setExpDeliveryDateTZ(getValue(txnDataResp.getExpDeliveryDateTZ()));
		this.setExRate(getValue(txnDataResp.getExRate()));
		this.setExRateWithoutPromo(getValue(txnDataResp.getExRateWithoutPromo()));
		this.setGroupId(getValue(txnDataResp.getGroupId()));
		this.setMessage(getValue(txnDataResp.getMessage()));
		this.setPayDate(getValue(txnDataResp.getPayDate()));
		this.setPointEarnValue(getValue(txnDataResp.getPointEarnValue()));
		this.setPointsEarn(getValue(txnDataResp.getPointsEarn()));
		this.setPromoBenefit(getValue(txnDataResp.getPromoBenefit()));
		this.setPurpose(getValue(txnDataResp.getPurpose()));
		this.setReceiveAmountText(getValue(txnDataResp.getReceiveAmountText()));
		this.setReceiverName(getValue(txnDataResp.getReceiverName()));
		this.setReceiverNickName(getValue(txnDataResp.getReceiverNickName()));
		this.setReceiverName(getValue(txnDataResp.getReceiverName()));
		this.setRecordToken(getValue(txnDataResp.getRecordToken()));
		this.setRecvAccNumber(getValue(txnDataResp.getRecvAccNumber()));
		this.setRecvAmount(getValue(txnDataResp.getRecvAmount()));
		this.setRecvBankName(getValue(txnDataResp.getRecvBankName()));
		this.setRecvCountry(getValue(txnDataResp.getRecvCountry()));
		this.setRequestId(getValue(txnDataResp.getRequestId()));
		this.setResponseId(getValue(txnDataResp.getResponseId()));
		this.setResponseType(getValue(txnDataResp.getResponseType()));
		this.setRgtn(getValue(txnDataResp.getRgtn()));
		this.setRoutingNumber(getValue(txnDataResp.getRoutingNumber()));
		this.setSendAmount(getValue(txnDataResp.getSendAmount()));
		this.setSendAmountText(getValue(txnDataResp.getSendAmountText()));
		this.setSendCountry(getValue(txnDataResp.getSendCountry()));
		this.setSenderAccountNo(getValue(txnDataResp.getSenderAccountNo()));
		this.setSenderBankName(getValue(txnDataResp.getSenderBankName()));
		this.setSendModeCode(getValue(txnDataResp.getSendModeCode()));
		this.setShowCancelButton(getValue(txnDataResp.getShowCancelButton()));
		this.setStatus(getValue(txnDataResp.getStatus()));
		this.setToken(getValue(txnDataResp.getToken()));
		this.setTraceNo(getValue(txnDataResp.getTraceNo()));
		this.setTransactionStatus(getValue(txnDataResp.getTransactionStatus()));
		this.setTransactionStatusCode(getValue(txnDataResp.getTransactionStatusCode()));
		this.setTransactionSubStatus(getValue(txnDataResp.getTransactionSubStatus()));
		this.setTxnRefNumber(getValue(txnDataResp.getTxnRefNumber()));

		return this;
	}

	private String getValue(String value) {
		return null == value ? "" : value;
	}
}

package com.api.oneRemit.webapi.entity;

import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "transactionDetails")
@XmlAccessorType(XmlAccessType.FIELD)
public class TransactionDetails extends RemitAPIRequestDTO {

	@XmlElement
	private String rgtn;
	@XmlElement
	private String txnRefNo;

	@XmlElement
	private String recordToken;
	@XmlElement
	private String reason;

	public TransactionDetails() {
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	@Override
	public String toString() {
		return "TransactionRefNoRequestDTO [rgtn=" + rgtn + ", txnRefNo=" + txnRefNo + ", recordToken=" + recordToken
				+ ", reason=" + reason + "]";
	}

	public TransactionRefNoRequestDTO convert() {
		TransactionRefNoRequestDTO t = new TransactionRefNoRequestDTO();
		t.setChannelId(this.getChannelId());
		t.setClientId(this.getClientId());
		t.setGroupId(this.getGroupId());
		t.setIpAddress(this.getIpAddress());
		t.setReason(this.getReason());
		t.setRemitRequestId(this.getRemitRequestId());
		t.setRequestId(this.getRequestId());
		t.setRequestType(this.getRequestType());
		t.setRecordToken(this.getRecordToken());
		t.setRgtn(this.getRgtn());
		t.setSessionId(this.getSessionId());
		t.setTxnRefNo(this.getTxnRefNo());
		t.setUserId(this.getUserId());
		t.setWebName(this.getWebName());
		
		return t;
	}
}

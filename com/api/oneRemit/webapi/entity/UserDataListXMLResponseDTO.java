package com.api.oneRemit.webapi.entity;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "transactionsResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class UserDataListXMLResponseDTO extends RemitAPIResponseDTO {

	@XmlElementWrapper(name = "transactions")
	@XmlElement(name = "transaction")
	private ArrayList<Transaction> transactions;
	@XmlElement(name = "hasNest")
	private String hasNext;

	public ArrayList<Transaction> getTransactions() {
		return transactions;
	}

	public void setTransactions(ArrayList<Transaction> transactions) {
		this.transactions = transactions;
	}

	public String getHasNext() {
		return hasNext;
	}

	public void setHasNext(String hasNext) {
		this.hasNext = hasNext;
	}

	@Override
	public String toString() {
		return "UserDataListResponseDTO [responseData=" + transactions + ", hasNext=" + hasNext + "]";
	}

	public UserDataListXMLResponseDTO convert(UserDataListResponseDTO t) {
		this.setErrorCode(getValue(t.getErrorCode()));
//		this.setErrorList(getValue(t.getErrorList())); //Ignore Error scenarios already handled
		this.setErrorMessage(getValue(t.getErrorMessage()));
		this.setGroupId(getValue(t.getGroupId()));
		this.setHasNext(getValue(t.getHasNext()));
		this.setMessage(getValue(t.getMessage()));
		this.setRequestId(getValue(t.getRequestId()));
		this.setResponseId(getValue(t.getResponseId()));
		this.setResponseType(getValue(t.getResponseType()));
		this.setTransactions(extractTransaction(t.getResponseData()));
		this.setStatus(getValue(t.getStatus()));
		this.setToken(getValue(t.getToken()));
		
		return this;
	}

	private String getValue(String value) {
		return null == value ? "" : value;
	}
	
	private ArrayList<Transaction> extractTransaction(ArrayList<?> responseData) {

		ArrayList<Transaction> transactions = new ArrayList<>();
		
		Logger.log("responseData.size() : " + responseData.size(), "UserDataListXMLResponseDTO.java", "UserDataListXMLResponseDTO", null, Logger.INFO);

		for(int i=0; i< responseData.size(); i++) {
			Transaction aTransaction = new Transaction();
			@SuppressWarnings("unchecked")
			Map<String, String> t = (Map<String, String>) responseData.get(i);
			aTransaction.setRgtn(t.get("rgtn"));
			aTransaction.setTxnRefNo(t.get("txnRefNo"));
			aTransaction.setSendModeCode(t.get("sendModeCode"));
			aTransaction.setProgramCode(t.get("programCode"));
			aTransaction.setProgramName(t.get("programName"));
			aTransaction.setSendCountryCode(t.get("sendCountryCode"));
			aTransaction.setSendCurrencyCode(t.get("sendCurrencyCode"));
			aTransaction.setAmount(t.get("amount"));
			aTransaction.setRecvCountryCode(t.get("recvCountryCode"));
			aTransaction.setRecvCurrencyCode(t.get("recvCurrencyCode"));
			aTransaction.setRecvAmount(t.get("recvAmount"));
			aTransaction.setReceiverNickName(t.get("receiverNickName"));
			aTransaction.setReceiverName(t.get("receiverName"));
			aTransaction.setBookingDate(t.get("bookingDate"));
			aTransaction.setBookingDateTZ(t.get("bookingDateTZ") == null ? "" : t.get("bookingDateTZ"));
			aTransaction.setTxnStatusCode(t.get("txnStatusCode"));
			aTransaction.setTxnStatus(t.get("txnStatus"));
			aTransaction.setTxnSubStatus(t.get("txnSubStatus") == null ? "" : t.get("txnSubStatus"));
			aTransaction.setTxnCompletedDate(t.get("txnCompletedDate") == null ? "" : t.get("txnCompletedDate"));
			aTransaction.setExpDeliveryDate(t.get("expDeliveryDate") == null ? "" : t.get("expDeliveryDate"));
			aTransaction.setExpDeliveryDateTZ(t.get("expDeliveryDateTZ") == null ? "" : t.get("expDeliveryDateTZ"));
			aTransaction.setRecordToken(t.get("recordToken") == null ? "" : t.get("recordToken"));
			
			transactions.add(aTransaction);
		}
		
		
		return transactions;
	}
}
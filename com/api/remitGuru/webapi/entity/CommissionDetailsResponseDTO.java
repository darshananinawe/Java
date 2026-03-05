package com.api.remitGuru.webapi.entity;

import javax.validation.Valid;


public class CommissionDetailsResponseDTO extends RemitAPIResponseDTO {
	
	private String rgtn;
	private String statusCode;
	private String remitType;
	private String successMsgForPerTxn;
	private String successMsgForWeelyTxnAmt;
	private String successMsgForMonthlyTxnAmt;
	private String successMsgForWeeklyCountTxn;
	private String successMsgForMonthlyCountTxn;
	
	@Valid  //child class validation kicks in
	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public String getRemitType() {
		return remitType;
	}

	public void setRemitType(String remitType) {
		this.remitType = remitType;
	}

	public String getSuccessMsgForPerTxn() {
		return successMsgForPerTxn;
	}

	public void setSuccessMsgForPerTxn(String successMsgForPerTxn) {
		this.successMsgForPerTxn = successMsgForPerTxn;
	}

	public String getSuccessMsgForWeelyTxnAmt() {
		return successMsgForWeelyTxnAmt;
	}

	public void setSuccessMsgForWeelyTxnAmt(String successMsgForWeelyTxnAmt) {
		this.successMsgForWeelyTxnAmt = successMsgForWeelyTxnAmt;
	}

	public String getSuccessMsgForMonthlyTxnAmt() {
		return successMsgForMonthlyTxnAmt;
	}

	public void setSuccessMsgForMonthlyTxnAmt(String successMsgForMonthlyTxnAmt) {
		this.successMsgForMonthlyTxnAmt = successMsgForMonthlyTxnAmt;
	}

	public String getSuccessMsgForWeeklyCountTxn() {
		return successMsgForWeeklyCountTxn;
	}

	public void setSuccessMsgForWeeklyCountTxn(String successMsgForWeeklyCountTxn) {
		this.successMsgForWeeklyCountTxn = successMsgForWeeklyCountTxn;
	}

	public String getSuccessMsgForMonthlyCountTxn() {
		return successMsgForMonthlyCountTxn;
	}

	public void setSuccessMsgForMonthlyCountTxn(String successMsgForMonthlyCountTxn) {
		this.successMsgForMonthlyCountTxn = successMsgForMonthlyCountTxn;
	}

	@Override
	public String toString() {
		return "PaymentDetailsRequestDTO [rgtn=" + rgtn + ", statusCode=" + statusCode + ", remitType="
				+ remitType + ", successMsgForPerTxn=" + successMsgForPerTxn +  ", successMsgForWeelyTxnAmt=" + successMsgForWeelyTxnAmt +  ", successMsgForMonthlyTxnAmt=" + successMsgForMonthlyTxnAmt +  ", successMsgForWeeklyCountTxn=" + successMsgForWeeklyCountTxn +  ", successMsgForMonthlyCountTxn=" + successMsgForMonthlyCountTxn + "]";
	}

	

}

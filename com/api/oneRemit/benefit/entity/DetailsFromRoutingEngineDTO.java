package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class DetailsFromRoutingEngineDTO {
	
	
	
	@Mandatory(message = "recvCountryCode is mandatory field")
	String recvCountryCode;
	@Mandatory(message = "bankName is mandatory field")
    String bankName;
	@Mandatory(message = "sendCountryCode is mandatory field")
    String sendCountryCode;
	@Mandatory(message = "sendCurrencyCode is mandatory field")
	String sendCurrencyCode;
	@Mandatory(message = "recvCurrencyCode is mandatory field")
    String recvCurrencyCode;
	@Mandatory(message = "tranType is mandatory field")
    String tranType;
	public String getRecvCountryCode() {
		return recvCountryCode;
	}
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	public String getTranType() {
		return tranType;
	}
	public void setTranType(String tranType) {
		this.tranType = tranType;
	}
	@Override
	public String toString() {
		return "DetailsFromRoutingEngineDTO [recvCountryCode=" + recvCountryCode + ", bankName=" + bankName
				+ ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", recvCurrencyCode=" + recvCurrencyCode + ", tranType=" + tranType + "]";
	}

}

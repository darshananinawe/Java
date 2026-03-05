package com.api.remitGuru.webapi.entity;

public class NotificationRequestDTO extends RemitAPIRequestDTO {

	private String recvCountryCode;
	private String sendCountryCode;
	private String customerType;

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	
	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

	@Override
	public String toString() {
		return "NotificationRequestDTO [recvCountryCode=" + recvCountryCode + ", sendCountryCode=" + sendCountryCode +", customerType=" + customerType
				+ "]";
	}

}

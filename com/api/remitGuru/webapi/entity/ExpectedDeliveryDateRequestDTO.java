package com.api.remitGuru.webapi.entity;

public class ExpectedDeliveryDateRequestDTO extends RemitAPIRequestDTO{
 
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String sendModeCode;
	private String programCode;
	
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String bookingDate;
	private String cutOffTime;
	
	private String accountVerified;
	private String pageName;
	
	private String mandateType;
	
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

	public String getSendModeCode() {
		return sendModeCode;
	}

	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	
	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	
	public String getPageName() {
		return pageName;
	}

	public void setPageName(String pageName) {
		this.pageName = pageName;
	}	

	public String getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(String bookingDate) {
		this.bookingDate = bookingDate;
	}

	public String getCutOffTime() {
		return cutOffTime;
	}

	public void setCutOffTime(String cutOffTime) {
		this.cutOffTime = cutOffTime;
	}

	public String getAccountVerified() {
		return accountVerified;
	}

	public void setAccountVerified(String accountVerified) {
		this.accountVerified = accountVerified;
	}
	
	public String getMandateType() {
		return mandateType;
	}

	public void setMandateType(String mandateType) {
		this.mandateType = mandateType;
	}

	@Override
	public String toString() {
		return "ExpectedDeliveryDateRequestDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode="
				+ sendCurrencyCode + ", sendModeCode=" + sendModeCode + ", programCode=" + programCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", bookingDate="
				+ bookingDate + ", cutOffTime=" + cutOffTime + ", accountVerified=" + accountVerified + ", pageName="
				+ pageName + ", mandateType=" + mandateType + "]";
	}
}
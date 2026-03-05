package com.api.remitGuru.webapi.entity;

public class DigitalFootprintRequestDTO extends RemitAPIRequestDTO{
	
	private String emailId;
	private String custName;
	private String mobile;
	private String isMigCustomer;
	private String sendCountryCode;
	private String nrAccount;
	private String txnType;
	private String pageName;
	private String pageLocation;
	private String event;
	private String action;
	private String reason;
	private String partner;
	private String utmSource;
	private String field1;
	private String field2;
	private String field3;
	private String field4;
	private String field5;
	private String delData;
		
	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getIsMigCustomer() {
		return isMigCustomer;
	}

	public void setIsMigCustomer(String isMigCustomer) {
		this.isMigCustomer = isMigCustomer;
	}

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	public String getNrAccount() {
		return nrAccount;
	}

	public void setNrAccount(String nrAccount) {
		this.nrAccount = nrAccount;
	}

	public String getTxnType() {
		return txnType;
	}

	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}

	public String getPageName() {
		return pageName;
	}

	public void setPageName(String pageName) {
		this.pageName = pageName;
	}

	public String getPageLocation() {
		return pageLocation;
	}

	public void setPageLocation(String pageLocation) {
		this.pageLocation = pageLocation;
	}

	public String getEvent() {
		return event;
	}

	public void setEvent(String event) {
		this.event = event;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getUtmSource() {
		return utmSource;
	}

	public void setUtmSource(String utmSource) {
		this.utmSource = utmSource;
	}

	public String getField1() {
		return field1;
	}

	public void setField1(String field1) {
		this.field1 = field1;
	}

	public String getField2() {
		return field2;
	}

	public void setField2(String field2) {
		this.field2 = field2;
	}

	public String getField3() {
		return field3;
	}

	public void setField3(String field3) {
		this.field3 = field3;
	}

	public String getField4() {
		return field4;
	}

	public void setField4(String field4) {
		this.field4 = field4;
	}

	public String getField5() {
		return field5;
	}

	public void setField5(String field5) {
		this.field5 = field5;
	}

	public String getPartner() {
		return partner;
	}

	public void setPartner(String partner) {
		this.partner = partner;
	}

	public String getDelData() {
		return delData;
	}

	public void setDelData(String delData) {
		this.delData = delData;
	}

	@Override
	public String toString() {
		return "DigitalFootprintRequestDTO [emailId=" + emailId + ", custName=" + custName + ", mobile=" + mobile + ", isMigCustomer=" + isMigCustomer + ", sendCountryCode=" + sendCountryCode + ", nrAccount=" + nrAccount + ", txnType=" + txnType + ", pageName=" + pageName + ", pageLocation=" + pageLocation + ", event=" + event + ", action=" + action + ", reason=" + reason + ", partner=" + partner + ", utmSource=" + utmSource + ", field1=" + field1 + ", field2=" + field2 + ", field3=" + field3 + ", field4=" + field4 + ", field5=" + field5 + ", delData=" + delData + "]";
	}
}

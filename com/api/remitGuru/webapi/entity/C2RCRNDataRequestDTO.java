package com.api.remitGuru.webapi.entity;

public class C2RCRNDataRequestDTO extends RemitAPIRequestDTO {
	
	private String crnNumber;
	private String client_id;
	private String client_secret;
	private String enc_key;
	private String accountNo;
	private String bankAcctStatusCode;
	private String apiType;
	private String firstName;
	private String middleName;
	private String lastName;
	private String applyNameMatch;
	private String recordToken;
	private String loginId;

	public String getCrnNumber() {
		return crnNumber;
	}

	public void setCrnNumber(String crnNumber) {
		this.crnNumber = crnNumber;
	}	
	
	public String getClient_id() {
		return client_id;
	}

	public void setClient_id(String client_id) {
		this.client_id = client_id;
	}

	public String getClient_secret() {
		return client_secret;
	}

	public void setClient_secret(String client_secret) {
		this.client_secret = client_secret;
	}

	public String getEnc_key() {
		return enc_key;
	}

	public void setEnc_key(String enc_key) {
		this.enc_key = enc_key;
	}

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}

	public String getBankAcctStatusCode() {
		return bankAcctStatusCode;
	}

	public void setBankAcctStatusCode(String bankAcctStatusCode) {
		this.bankAcctStatusCode = bankAcctStatusCode;
	}

	public String getApiType() {
		return apiType;
	}

	public void setApiType(String apiType) {
		this.apiType = apiType;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getMiddleName() {
		return middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getApplyNameMatch() {
		return applyNameMatch;
	}

	public void setApplyNameMatch(String applyNameMatch) {
		this.applyNameMatch = applyNameMatch;
	}

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	@Override
	public String toString() {
		return "C2RCRNDataRequestDTO [crnNumber=" + crnNumber + ",enc_key=" + enc_key + ", client_secret=" + client_secret + ", client_id=" + client_id + ", accountNo=" + accountNo + ",bankAcctStatusCode=" + bankAcctStatusCode + ",apiType=" + apiType + ",firstName=" + firstName + ",middleName=" + middleName + ",lastName=" + lastName + ",applyNameMatch=" + applyNameMatch + ",recordToken=" + recordToken + ",loginId=" + loginId + "]";
	}
}

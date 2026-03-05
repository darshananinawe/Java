package com.api.remitGuru.webapi.entity;

public class YodleeRequestDTO extends RemitAPIRequestDTO {

	private String achAccId;
	private String bankName;
	private String providerId;
	private String accountNo;
	private String countryCode;
	private String currencyCode;

	public String getAchAccId() {
		return achAccId;
	}

	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getProviderId() {
		return providerId;
	}

	public void setProviderId(String providerId) {
		this.providerId = providerId;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	@Override
	public String toString() {
		return "YodleeRequestDTO [achAccId=" + achAccId + ", bankName=" + bankName + ", providerId=" + providerId
				+ ", accountNo=" + accountNo + ", countryCode=" + countryCode + ", currencyCode=" + currencyCode + "]";
	}

}

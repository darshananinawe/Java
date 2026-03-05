package com.api.remitGuru.webapi.entity;

public class AccountUsageRequestDTO extends RemitAPIRequestDTO {

	private String accountPurpose;	
	private String avgAmount;
	private String payPerMonth;
	private String toSendFunds;
	private String toRecvFunds;
	
	public String getAccountPurpose() {
		return accountPurpose;
	}
	public void setAccountPurpose(String accountPurpose) {
		this.accountPurpose = accountPurpose;
	}
	public String getAvgAmount() {
		return avgAmount;
	}
	public void setAvgAmount(String avgAmount) {
		this.avgAmount = avgAmount;
	}
	public String getPayPerMonth() {
		return payPerMonth;
	}
	public void setPayPerMonth(String payPerMonth) {
		this.payPerMonth = payPerMonth;
	}
	public String getToSendFunds() {
		return toSendFunds;
	}
	public void setToSendFunds(String toSendFunds) {
		this.toSendFunds = toSendFunds;
	}
	public String getToRecvFunds() {
		return toRecvFunds;
	}
	public void setToRecvFunds(String toRecvFunds) {
		this.toRecvFunds = toRecvFunds;
	}
	
	@Override
	public String toString() {
		return "AccountUsageRequestDTO [accountPurpose=" + accountPurpose + ", avgAmount=" + avgAmount
				+ ", payPerMonth=" + payPerMonth + ", toSendFunds=" + toSendFunds + ", toRecvFunds=" + toRecvFunds
				+ "]";
	}
}

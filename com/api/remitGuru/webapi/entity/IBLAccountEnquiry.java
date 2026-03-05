package com.api.remitGuru.webapi.entity;

public class IBLAccountEnquiry extends RemitAPIRequestDTO {
	
	private String accountNo;

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}

	@Override
	public String toString() {
		return "IBLAccountEnquiry [accountNo=" + accountNo + "]";
	}
	
}

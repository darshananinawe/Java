package com.api.remitGuru.webapi.entity;

public class CheckDuplicateRemitterRequestDTO extends RemitAPIRequestDTO{
	
	private String bankName;
	private String accountNo;
	private String nickName;
	private String routingNumber;
	private String processType;
	
	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}

	public String getProcessType() {
		return processType;
	}

	public void setProcessType(String processType) {
		this.processType = processType;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
		
	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	@Override
	public String toString() {
		return "CheckDuplicateRemitterRequestDTO [bankName=" + bankName + ", accountNo=" + accountNo + ", nickName="
				+ nickName + ", routingNumber=" + routingNumber + ", processType=" + processType + "]";
	}

}

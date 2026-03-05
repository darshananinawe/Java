package com.api.remitGuru.webapi.entity;

public class ReceiverDuplicateRequestDTO extends RemitAPIRequestDTO {

	private String bankName;
	private String accountNo;
	private String recvCountry;
	private String isSameBank = "N";
	private String nickName;

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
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

	public String getIsSameBank() {
		return isSameBank;
	}

	public void setIsSameBank(String isSameBank) {
		this.isSameBank = isSameBank;
	}
	
	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	@Override
	public String toString() {
		return "ReceiverDuplicateRequestDTO [bankName=" + bankName + ", accountNo=" + accountNo + ", recvCountry="
				+ recvCountry + ", isSameBank=" + isSameBank + ", nickName=" + nickName + "]";
	}
}

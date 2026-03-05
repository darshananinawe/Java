package com.api.remitGuru.webapi.entity;

public class CompanyReceiverReviewResponseDTO extends RemitAPIResponseDTO {
	
	private String recvFirstName;
	private String recvLastName;
	private String recvNickName;
	private String address;
	private String state;
	private String city;
	private String pincode;
	private String bankName;
	private String accountNumber;
	private String micr;
	
	public String getRecvFirstName() {
		return recvFirstName;
	}
	public void setRecvFirstName(String recvFirstName) {
		this.recvFirstName = recvFirstName;
	}
	public String getRecvLastName() {
		return recvLastName;
	}
	public void setRecvLastName(String recvLastName) {
		this.recvLastName = recvLastName;
	}
	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getPincode() {
		return pincode;
	}
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	public String getMicr() {
		return micr;
	}
	public void setMicr(String micr) {
		this.micr = micr;
	}
	
	@Override
	public String toString() {
		return "CompanyReceiverReviewResponseDTO [recvFirstName=" + recvFirstName + ", recvLastName=" + recvLastName
				+ ", recvNickName=" + recvNickName + ", address=" + address + ", state=" + state + ", city=" + city
				+ ", pincode=" + pincode + ", bankName=" + bankName + ", accountNumber=" + accountNumber + ", micr="
				+ micr + "]";
	}
}

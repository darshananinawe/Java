package com.api.remitGuru.webapi.entity;

public class EditAuthorizeDetailsRequestDTO extends RemitAPIRequestDTO {

	private String salutation;
	private String ownerFirstName;
	private String ownerLastName;
	private String nickName;
	private String sharePercent;
	private String gender;
	private String dob;
	private String companyPosition;
	private String mobileNo;
	private String emailId;
	private String address1;
	private String address2;
	private String state;
	private String city;
	private String postCode;
	
	public String getSalutation() {
		return salutation;
	}
	public void setSalutation(String salutation) {
		this.salutation = salutation;
	}
	public String getOwnerFirstName() {
		return ownerFirstName;
	}
	public void setOwnerFirstName(String ownerFirstName) {
		this.ownerFirstName = ownerFirstName;
	}
	public String getOwnerLastName() {
		return ownerLastName;
	}
	public void setOwnerLastName(String ownerLastName) {
		this.ownerLastName = ownerLastName;
	}
	public String getNickName() {
		return nickName;
	}
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	public String getSharePercent() {
		return sharePercent;
	}
	public void setSharePercent(String sharePercent) {
		this.sharePercent = sharePercent;
	}
	public String getGender() {
		return gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
	public String getDob() {
		return dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
	}
	public String getCompanyPosition() {
		return companyPosition;
	}
	public void setCompanyPosition(String companyPosition) {
		this.companyPosition = companyPosition;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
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
	public String getPostCode() {
		return postCode;
	}
	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}
	
	@Override
	public String toString() {
		return "EditAuthorizeDetailsRequestDTO [salutation=" + salutation + ", ownerFirstName=" + ownerFirstName
				+ ", ownerLastName=" + ownerLastName + ", nickName=" + nickName + ", sharePercent=" + sharePercent
				+ ", gender=" + gender + ", dob=" + dob + ", companyPosition=" + companyPosition + ", mobileNo=" + mobileNo + ", emailId=" + emailId + ", address1=" + address1 + ", address2=" + address2 + ", state="
				+ state + ", city=" + city + ", postCode=" + postCode + "]";
	}
}

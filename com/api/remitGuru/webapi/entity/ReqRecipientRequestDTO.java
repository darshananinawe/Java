package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class ReqRecipientRequestDTO extends RemitAPIRequestDTO {

	private String recvFirstName;
	private String recvMiddleName;
	private String recvLastName;
	
	@UpperCase
	private String nickName;
	private String relationship;
	private String gender;
	private String dob;

	private String address1;
	private String address2;
	private String state;
	private String stateOther;
	private String city;
	private String cityOther;
	private String zipcode;
	private String emailId;

	private String mobileCountryCode;
	private String mobileNo;
	private String altPhone;
	private String fax;

	private String receiverType;
	private String recvModeCode;
	private String accountHolderName;
	private String bankCode;
	private String bankName;
	private String accountNo;
	private String accountType;

	private String nearestLogisticCity;
	private String sendAmount;
	private String sendCountryCode;
	private String sendCurrencyCode;
	
	private String sendFirstName;
	private String sendLastName;
	private String sendMobileNo;
	private String uniqueIdentifierType;
	private String uniqueIdentifierValue;
	private String remark;
	private String isSameBank;
	private String purpose;
	private String purposeCode;
	private String senderLoginid;
	private String recvLoginid;
	private String bankBranch;
	private String bankCity;
	private String bankState;
	private String sendMobilePhoneCode;	
	private String countryCode;
	private String currencyCode;
	private String docUploadId;
		
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getCurrencyCode() {
		return currencyCode;
	}
	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	public String getSendMobilePhoneCode() {
		return sendMobilePhoneCode;
	}
	public void setSendMobilePhoneCode(String sendMobilePhoneCode) {
		this.sendMobilePhoneCode = sendMobilePhoneCode;
	}
	public String getBankBranch() {
		return bankBranch;
	}
	public void setBankBranch(String bankBranch) {
		this.bankBranch = bankBranch;
	}
	public String getBankCity() {
		return bankCity;
	}
	public void setBankCity(String bankCity) {
		this.bankCity = bankCity;
	}
	public String getBankState() {
		return bankState;
	}
	public void setBankState(String bankState) {
		this.bankState = bankState;
	}
	public String getSenderLoginid() {
		return senderLoginid;
	}
	public void setSenderLoginid(String senderLoginid) {
		this.senderLoginid = senderLoginid;
	}
	public String getRecvLoginid() {
		return recvLoginid;
	}
	public void setRecvLoginid(String recvLoginid) {
		this.recvLoginid = recvLoginid;
	}
	public String getPurpose() {
		return purpose;
	}
	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}
	public String getPurposeCode() {
		return purposeCode;
	}
	public void setPurposeCode(String purposeCode) {
		this.purposeCode = purposeCode;
	}
	public String getRecvFirstName() {
		return recvFirstName;
	}
	public void setRecvFirstName(String recvFirstName) {
		this.recvFirstName = recvFirstName;
	}
	public String getRecvMiddleName() {
		return recvMiddleName;
	}
	public void setRecvMiddleName(String recvMiddleName) {
		this.recvMiddleName = recvMiddleName;
	}
	public String getRecvLastName() {
		return recvLastName;
	}
	public void setRecvLastName(String recvLastName) {
		this.recvLastName = recvLastName;
	}
	public String getNickName() {
		return nickName;
	}
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	public String getRelationship() {
		return relationship;
	}
	public void setRelationship(String relationship) {
		this.relationship = relationship;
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
	public String getStateOther() {
		return stateOther;
	}
	public void setStateOther(String stateOther) {
		this.stateOther = stateOther;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getCityOther() {
		return cityOther;
	}
	public void setCityOther(String cityOther) {
		this.cityOther = cityOther;
	}
	public String getZipcode() {
		return zipcode;
	}
	public void setZipcode(String zipcode) {
		this.zipcode = zipcode;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getMobileCountryCode() {
		return mobileCountryCode;
	}
	public void setMobileCountryCode(String mobileCountryCode) {
		this.mobileCountryCode = mobileCountryCode;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getAltPhone() {
		return altPhone;
	}
	public void setAltPhone(String altPhone) {
		this.altPhone = altPhone;
	}
	public String getFax() {
		return fax;
	}
	public void setFax(String fax) {
		this.fax = fax;
	}
	public String getReceiverType() {
		return receiverType;
	}
	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}
	public String getRecvModeCode() {
		return recvModeCode;
	}
	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}
	public String getAccountHolderName() {
		return accountHolderName;
	}
	public void setAccountHolderName(String accountHolderName) {
		this.accountHolderName = accountHolderName;
	}
	public String getBankCode() {
		return bankCode;
	}
	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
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
	public String getAccountType() {
		return accountType;
	}
	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}
	public String getNearestLogisticCity() {
		return nearestLogisticCity;
	}
	public void setNearestLogisticCity(String nearestLogisticCity) {
		this.nearestLogisticCity = nearestLogisticCity;
	}
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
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
	public String getSendFirstName() {
		return sendFirstName;
	}
	public void setSendFirstName(String sendFirstName) {
		this.sendFirstName = sendFirstName;
	}
	public String getSendLastName() {
		return sendLastName;
	}
	public void setSendLastName(String sendLastName) {
		this.sendLastName = sendLastName;
	}
	public String getSendMobileNo() {
		return sendMobileNo;
	}
	public void setSendMobileNo(String sendMobileNo) {
		this.sendMobileNo = sendMobileNo;
	}
	public String getUniqueIdentifierType() {
		return uniqueIdentifierType;
	}
	public void setUniqueIdentifierType(String uniqueIdentifierType) {
		this.uniqueIdentifierType = uniqueIdentifierType;
	}
	public String getUniqueIdentifierValue() {
		return uniqueIdentifierValue;
	}
	public void setUniqueIdentifierValue(String uniqueIdentifierValue) {
		this.uniqueIdentifierValue = uniqueIdentifierValue;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public String getIsSameBank() {
		return isSameBank;
	}
	public void setIsSameBank(String isSameBank) {
		this.isSameBank = isSameBank;
	}
	
	public String getDocUploadId() {
		return docUploadId;
	}
	public void setDocUploadId(String docUploadId) {
		this.docUploadId = docUploadId;
	}
	
	
	@Override
	public String toString() {
		return "ReqRecipientRequestDTO [recvFirstName=" + recvFirstName + ", recvMiddleName=" + recvMiddleName
				+ ", recvLastName=" + recvLastName + ", nickName=" + nickName + ", relationship=" + relationship
				+ ", gender=" + gender + ", dob=" + dob + ", address1=" + address1 + ", address2=" + address2
				+ ", state=" + state + ", stateOther=" + stateOther + ", city=" + city + ", cityOther=" + cityOther
				+ ", zipcode=" + zipcode + ", emailId=" + emailId + ", mobileCountryCode=" + mobileCountryCode
				+ ", mobileNo=" + mobileNo + ", altPhone=" + altPhone + ", fax=" + fax + ", receiverType="
				+ receiverType + ", recvModeCode=" + recvModeCode + ", accountHolderName=" + accountHolderName
				+ ", bankCode=" + bankCode + ", bankName=" + bankName + ", accountNo=" + accountNo + ", accountType="
				+ accountType + ", nearestLogisticCity=" + nearestLogisticCity + ", sendAmount=" + sendAmount
				+ ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode + ", sendFirstName="
				+ sendFirstName + ", sendLastName=" + sendLastName + ", sendMobileNo=" + sendMobileNo
				+ ", uniqueIdentifierType=" + uniqueIdentifierType + ", uniqueIdentifierValue=" + uniqueIdentifierValue
				+ ", remark=" + remark + ", isSameBank=" + isSameBank + ", purpose=" + purpose + ", purposeCode="
				+ purposeCode + ", senderLoginid=" + senderLoginid + ", recvLoginid=" + recvLoginid + ", bankBranch="
				+ bankBranch + ", bankCity=" + bankCity + ", bankState=" + bankState + ", sendMobilePhoneCode="
				+ sendMobilePhoneCode + ", countryCode=" + countryCode + ", currencyCode=" + currencyCode
				+ ", docUploadId=" + docUploadId + "]";
	}
	
}

package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class ReceiverRequestDTO extends RemitAPIRequestDTO {

	private String recordToken;
	private String receiverType;
	private String firstName;
	private String middleName;
	private String lastName;
	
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

	private String recvMode;
	private String accountHolderName;
	private String bankCode;
	private String bankName;
	private String accountNo;
	private String accountType;
	private String branchCode;
	private String bankBranch;
	private String bankAddress;
	private String bankState;
	private String bankCity;

	private String nearestBranchCode;
	private String nearestBranch;
	private String recvUniqueIdType;
	private String recvUniqueIdValue;

	private String interBankCode;
	private String interBank;
	private String interAccountNo;
	private String interAccountType;
	private String interBranchCode;
	private String interBankBranch;
	private String interBankAddress;
	private String interBankCountry;

	private String recvCountry;
	private String recvCurrency;
	private String purpose;
	private String purposeCode;

	private String remark;
	private String isSameBank;

	private String verifiedToken;
	private String gst;

	private String twofa = "Y";
	
	private String recvAddressCountryCode;
	private String occupation;
	private String otpOption;

	private String recvRefNo;
	
	private String favouriteFlag;
	
	private String nationality;
	private String swiftCode;
	
	private String dynamicFormData;
	
	private String vpaId;
	private String vpaName;
	private String wiseReceiverId;
	private String wiseUpdateRequired;
	private String oldReceiverType;
	private String oldFirstName;
	private String oldMiddleName;
	private String oldLastName;
	private String oldRelationship;
	private String oldRecvCountry;
	private String procPartner;
	private String agentId;
	private String viamfa;
	private String otpStatus;
	private String otpService;
	private String impsStatus;
	private String fercoStatus;
	private String mobileCountry;
	
	private String corrBankSwift;
	private String corrBank;
	private String corrBankAddress;
	private String corrBankCountry;
	private String corrBankAccount;
	private String bankId;
	private String ieCode;
	private String entityName;
	private String cardNo;
	private String cardType;
	private String cardExpiry;
			
	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getCardType() {
		return cardType;
	}

	public void setCardType(String cardType) {
		this.cardType = cardType;
	}

	public String getCardExpiry() {
		return cardExpiry;
	}

	public void setCardExpiry(String cardExpiry) {
		this.cardExpiry = cardExpiry;
	}

	public String getBankId() {
		return bankId;
	}

	public void setBankId(String bankId) {
		this.bankId = bankId;  
	}

	public String getWiseUpdateRequired() {
		return wiseUpdateRequired;
	}

	public void setWiseUpdateRequired(String wiseUpdateRequired) {
		this.wiseUpdateRequired = wiseUpdateRequired;
	}

	public String getWiseReceiverId() {
		return wiseReceiverId;
	}

	public void setWiseReceiverId(String wiseReceiverId) {
		this.wiseReceiverId = wiseReceiverId;
	}

	public String getVpaName() {
		return vpaName;
	}

	public void setVpaName(String vpaName) {
		this.vpaName = vpaName;
	}

	public String getVpaId() {
		return vpaId;
	}

	public void setVpaId(String vpaId) {
		this.vpaId = vpaId;
	}

	public String getDynamicFormData() {
		return dynamicFormData;
	}

	public void setDynamicFormData(String dynamicFormData) {
		this.dynamicFormData = dynamicFormData;
	}

	public String getFavouriteFlag() {
		return favouriteFlag;
	}

	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}

	public String getRecvRefNo() {
		return recvRefNo;
	}

	public void setRecvRefNo(String recvRefNo) {
		this.recvRefNo = recvRefNo;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getRecvAddressCountryCode() {
		return recvAddressCountryCode;
	}

	public void setRecvAddressCountryCode(String recvAddressCountryCode) {
		this.recvAddressCountryCode = recvAddressCountryCode;
	}

	public String getGst() {
		return gst;
	}

	public void setGst(String gst) {
		this.gst = gst;
	}

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	public String getReceiverType() {
		return receiverType;
	}

	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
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

	public String getRecvMode() {
		return recvMode;
	}

	public void setRecvMode(String recvMode) {
		this.recvMode = recvMode;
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

	public String getBranchCode() {
		return branchCode;
	}

	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}

	public String getBankBranch() {
		return bankBranch;
	}

	public void setBankBranch(String bankBranch) {
		this.bankBranch = bankBranch;
	}

	public String getBankAddress() {
		return bankAddress;
	}

	public void setBankAddress(String bankAddress) {
		this.bankAddress = bankAddress;
	}

	public String getBankState() {
		return bankState;
	}

	public void setBankState(String bankState) {
		this.bankState = bankState;
	}

	public String getBankCity() {
		return bankCity;
	}

	public void setBankCity(String bankCity) {
		this.bankCity = bankCity;
	}

	public String getNearestBranchCode() {
		return nearestBranchCode;
	}

	public void setNearestBranchCode(String nearestBranchCode) {
		this.nearestBranchCode = nearestBranchCode;
	}

	public String getNearestBranch() {
		return nearestBranch;
	}

	public void setNearestBranch(String nearestBranch) {
		this.nearestBranch = nearestBranch;
	}

	public String getRecvUniqueIdType() {
		return recvUniqueIdType;
	}

	public void setRecvUniqueIdType(String recvUniqueIdType) {
		this.recvUniqueIdType = recvUniqueIdType;
	}

	public String getRecvUniqueIdValue() {
		return recvUniqueIdValue;
	}

	public void setRecvUniqueIdValue(String recvUniqueIdValue) {
		this.recvUniqueIdValue = recvUniqueIdValue;
	}

	public String getInterBankCode() {
		return interBankCode;
	}

	public void setInterBankCode(String interBankCode) {
		this.interBankCode = interBankCode;
	}

	public String getInterBank() {
		return interBank;
	}

	public void setInterBank(String interBank) {
		this.interBank = interBank;
	}

	public String getInterAccountNo() {
		return interAccountNo;
	}

	public void setInterAccountNo(String interAccountNo) {
		this.interAccountNo = interAccountNo;
	}

	public String getInterAccountType() {
		return interAccountType;
	}

	public void setInterAccountType(String interAccountType) {
		this.interAccountType = interAccountType;
	}

	public String getInterBranchCode() {
		return interBranchCode;
	}

	public void setInterBranchCode(String interBranchCode) {
		this.interBranchCode = interBranchCode;
	}

	public String getInterBankBranch() {
		return interBankBranch;
	}

	public void setInterBankBranch(String interBankBranch) {
		this.interBankBranch = interBankBranch;
	}

	public String getInterBankAddress() {
		return interBankAddress;
	}

	public void setInterBankAddress(String interBankAddress) {
		this.interBankAddress = interBankAddress;
	}

	public String getInterBankCountry() {
		return interBankCountry;
	}

	public void setInterBankCountry(String interBankCountry) {
		this.interBankCountry = interBankCountry;
	}

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	public String getRecvCurrency() {
		return recvCurrency;
	}

	public void setRecvCurrency(String recvCurrency) {
		this.recvCurrency = recvCurrency;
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

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	public String getIsSameBank() {
		return isSameBank;
	}

	public void setIsSameBank(String isSameBank) {
		this.isSameBank = isSameBank;
	}

	public String getTwofa() {
		return twofa;
	}

	public void setTwofa(String twofa) {
		this.twofa = twofa;
	}
	
	public String getOtpOption() {
		return otpOption;
	}

	public void setOtpOption(String otpOption) {
		this.otpOption = otpOption;
	}
	
	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	
	public String getSwiftCode() {
		return swiftCode;
	}

	public void setSwiftCode(String swiftCode) {
		this.swiftCode = swiftCode;
	}
	
	public String getOldReceiverType() {
		return oldReceiverType;
	}

	public void setOldReceiverType(String oldReceiverType) {
		this.oldReceiverType = oldReceiverType;
	}

	public String getOldFirstName() {
		return oldFirstName;
	}

	public void setOldFirstName(String oldFirstName) {
		this.oldFirstName = oldFirstName;
	}

	public String getOldMiddleName() {
		return oldMiddleName;
	}

	public void setOldMiddleName(String oldMiddleName) {
		this.oldMiddleName = oldMiddleName;
	}

	public String getOldLastName() {
		return oldLastName;
	}

	public void setOldLastName(String oldLastName) {
		this.oldLastName = oldLastName;
	}

	public String getOldRelationship() {
		return oldRelationship;
	}

	public void setOldRelationship(String oldRelationship) {
		this.oldRelationship = oldRelationship;
	}

	public String getOldRecvCountry() {
		return oldRecvCountry;
	}

	public void setOldRecvCountry(String oldRecvCountry) {
		this.oldRecvCountry = oldRecvCountry;
	}
	public String getProcPartner() {
		return procPartner;
	}

	public void setProcPartner(String procPartner) {
		this.procPartner = procPartner;
	}
	
	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getViamfa() {
		return viamfa;
	}

	public void setViamfa(String viamfa) {
		this.viamfa = viamfa;
	}

	public String getOtpStatus() {
		return otpStatus;
	}

	public void setOtpStatus(String otpStatus) {
		this.otpStatus = otpStatus;
	}

	public String getOtpService() {
		return otpService;
	}

	public void setOtpService(String otpService) {
		this.otpService = otpService;
	}

	public String getImpsStatus() {
		return impsStatus;
	}

	public void setImpsStatus(String impsStatus) {
		this.impsStatus = impsStatus;
	}

	public String getFercoStatus() {
		return fercoStatus;
	}

	public void setFercoStatus(String fercoStatus) {
		this.fercoStatus = fercoStatus;
	}

	public String getMobileCountry() {
		return mobileCountry;
	}

	public void setMobileCountry(String mobileCountry) {
		this.mobileCountry = mobileCountry;
	}

	public String getCorrBankSwift() {
		return corrBankSwift;
	}

	public void setCorrBankSwift(String corrBankSwift) {
		this.corrBankSwift = corrBankSwift;
	}

	public String getCorrBank() {
		return corrBank;
	}

	public void setCorrBank(String corrBank) {
		this.corrBank = corrBank;
	}

	public String getCorrBankAddress() {
		return corrBankAddress;
	}

	public void setCorrBankAddress(String corrBankAddress) {
		this.corrBankAddress = corrBankAddress;
	}

	public String getCorrBankCountry() {
		return corrBankCountry;
	}

	public void setCorrBankCountry(String corrBankCountry) {
		this.corrBankCountry = corrBankCountry;
	}

	public String getCorrBankAccount() {
		return corrBankAccount;
	}

	public void setCorrBankAccount(String corrBankAccount) {
		this.corrBankAccount = corrBankAccount;
	}

	public String getIeCode() {
		return ieCode;
	}

	public void setIeCode(String ieCode) {
		this.ieCode = ieCode;
	}

	public String getEntityName() {
		return entityName;
	}

	public void setEntityName(String entityName) {
		this.entityName = entityName;
	}

	@Override
	public String toString() {
		return "ReceiverRequestDTO [recordToken=" + recordToken + ", receiverType=" + receiverType + ", firstName="
				+ firstName + ", middleName=" + middleName + ", lastName=" + lastName + ", nickName=" + nickName
				+ ", relationship=" + relationship + ", gender=" + gender + ", dob=" + dob + ", address1=" + address1
				+ ", address2=" + address2 + ", state=" + state + ", stateOther=" + stateOther + ", city=" + city
				+ ", cityOther=" + cityOther + ", zipcode=" + zipcode + ", emailId=" + emailId + ", mobileCountryCode="
				+ mobileCountryCode + ", mobileNo=" + mobileNo + ", altPhone=" + altPhone + ", fax=" + fax
				+ ", recvMode=" + recvMode + ", accountHolderName=" + accountHolderName + ", bankCode=" + bankCode
				+ ", bankName=" + bankName + ", accountNo=" + accountNo + ", accountType=" + accountType
				+ ", branchCode=" + branchCode + ", bankBranch=" + bankBranch + ", bankAddress=" + bankAddress
				+ ", bankState=" + bankState + ", bankCity=" + bankCity + ", nearestBranchCode=" + nearestBranchCode
				+ ", nearestBranch=" + nearestBranch + ", recvUniqueIdType=" + recvUniqueIdType + ", recvUniqueIdValue="
				+ recvUniqueIdValue + ", interBankCode=" + interBankCode + ", interBank=" + interBank
				+ ", interAccountNo=" + interAccountNo + ", interAccountType=" + interAccountType + ", interBranchCode="
				+ interBranchCode + ", interBankBranch=" + interBankBranch + ", interBankAddress=" + interBankAddress
				+ ", interBankCountry=" + interBankCountry + ", recvCountry=" + recvCountry + ", recvCurrency="
				+ recvCurrency + ", purpose=" + purpose + ", purposeCode=" + purposeCode + ", remark=" + remark
				+ ", isSameBank=" + isSameBank + ", verifiedToken=" + verifiedToken + ", gst=" + gst + ", twofa="
				+ twofa + ", recvAddressCountryCode=" + recvAddressCountryCode + ", occupation=" + occupation
				+ ", otpOption=" + otpOption + ", recvRefNo=" + recvRefNo + ", favouriteFlag=" + favouriteFlag
				+ ", nationality=" + nationality + ", swiftCode=" + swiftCode + ", dynamicFormData=" + dynamicFormData
				+ ", vpaId=" + vpaId + ", vpaName=" + vpaName + ", wiseReceiverId=" + wiseReceiverId
				+ ", wiseUpdateRequired=" + wiseUpdateRequired + ", oldReceiverType=" + oldReceiverType
				+ ", oldFirstName=" + oldFirstName + ", oldMiddleName=" + oldMiddleName + ", oldLastName=" + oldLastName
				+ ", oldRelationship=" + oldRelationship + ", oldRecvCountry=" + oldRecvCountry + ", procPartner="
				+ procPartner + ", agentId=" + agentId + ", viamfa=" + viamfa + ", otpStatus=" + otpStatus
				+ ", otpService=" + otpService + ", impsStatus=" + impsStatus + ", fercoStatus=" + fercoStatus
				+ ", mobileCountry=" + mobileCountry + ", corrBankSwift=" + corrBankSwift + ", corrBank=" + corrBank
				+ ", corrBankAddress=" + corrBankAddress + ", corrBankCountry=" + corrBankCountry + ", corrBankAccount="
				+ corrBankAccount + ", bankId=" + bankId + ", ieCode=" + ieCode + ", entityName=" + entityName 
				+ ", cardNo=" + cardNo + ", cardType=" + cardType + ", cardExpiry=" + cardExpiry 
				+ "]";
	}

	 
}

package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.Encrypted;
import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class ReceiverDataResponseDTO extends RemitAPIResponseDTO {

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
	private String isSameBank;
	
	@Encrypted
	private String emailId;

	private String mobileCountryCode;
	
	@Encrypted
	private String mobileNo;

	private String offPhone;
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
	private String recvCountryName;
	private String purpose;
	private String purposeCode;

	private String remark;

	private String recordToken;
	private String recvAddressCountryCode;
	private String occupation;
	private String recvUniqueIdTypeDesc;
	private String occupationDesc;
	
	private String recvRefNo;
	
	private String stateCode;
	private String cityCode;
	private String relationshipValue;
	private String maskedAccountNo;
	
	private String favouriteFlag;
	
	private String nationality;
	private String swiftCode;
	
	private String wiseReceiverId;
	private String wiseUpdateRequired;
	private String IsBlocked;
	private String nearestLogisticCity;
	
	private String displayLastName;
	private String displayfirstName;
	private String displayMiddleName;
	private String displayEmailId;
	private String corrBankSwift;
	private String corrBank;
	private String corrBankAddress;
	private String corrBankCountry;
	private String corrBankAccount;
	private String viAmericaReceiverId;
	private String recvDeliveryAddress;
	private String recvDeliveryState;
	private String recvDeliveryCity;
	private String recvDeliveryZipCode;
	private String recvWalletMobNo;
	private String mobileWalletName;
	private String corrBankCountryName;
	private String ieCode;
	private String entityName;
	
	private String cardNo;
	private String cardType;
	private String cardExpiry;
	private String bankId;
	
	
	public String getBankId() {
		return bankId;
	}

	public void setBankId(String bankId) {
		this.bankId = bankId;
	}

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

	public String getCorrBankCountryName() {
		return corrBankCountryName;
	}

	public void setCorrBankCountryName(String corrBankCountryName) {
		this.corrBankCountryName = corrBankCountryName;
	}

	public String getRecvWalletMobNo() {
		return recvWalletMobNo;
	}

	public void setRecvWalletMobNo(String recvWalletMobNo) {
		this.recvWalletMobNo = recvWalletMobNo;
	}

	public String getMobileWalletName() {
		return mobileWalletName;
	}

	public void setMobileWalletName(String mobileWalletName) {
		this.mobileWalletName = mobileWalletName;
	}

	public String getRecvDeliveryAddress() {
		return recvDeliveryAddress;
	}

	public void setRecvDeliveryAddress(String recvDeliveryAddress) {
		this.recvDeliveryAddress = recvDeliveryAddress;
	}

	public String getRecvDeliveryState() {
		return recvDeliveryState;
	}

	public void setRecvDeliveryState(String recvDeliveryState) {
		this.recvDeliveryState = recvDeliveryState;
	}

	public String getRecvDeliveryCity() {
		return recvDeliveryCity;
	}

	public void setRecvDeliveryCity(String recvDeliveryCity) {
		this.recvDeliveryCity = recvDeliveryCity;
	}

	public String getRecvDeliveryZipCode() {
		return recvDeliveryZipCode;
	}

	public void setRecvDeliveryZipCode(String recvDeliveryZipCode) {
		this.recvDeliveryZipCode = recvDeliveryZipCode;
	}

	public String getDisplayLastName() {
		return displayLastName;
	}

	public void setDisplayLastName(String displayLastName) {
		this.displayLastName = displayLastName;
	}

	public String getDisplayfirstName() {
		return displayfirstName;
	}

	public void setDisplayfirstName(String displayfirstName) {
		this.displayfirstName = displayfirstName;
	}

	public String getDisplayMiddleName() {
		return displayMiddleName;
	}

	public void setDisplayMiddleName(String displayMiddleName) {
		this.displayMiddleName = displayMiddleName;
	}

	public String getDisplayEmailId() {
		return displayEmailId;
	}

	public void setDisplayEmailId(String displayEmailId) {
		this.displayEmailId = displayEmailId;
	}

	public String getNearestLogisticCity() {
		return nearestLogisticCity;
	}

	public void setNearestLogisticCity(String nearestLogisticCity) {
		this.nearestLogisticCity = nearestLogisticCity;
	}

	public String getIsBlocked() {
		return IsBlocked;
	}

	public void setIsBlocked(String isBlocked) {
		IsBlocked = isBlocked;
	}

	public String getWiseReceiverId() {
		return wiseReceiverId;
	}

	public void setWiseReceiverId(String wiseReceiverId) {
		this.wiseReceiverId = wiseReceiverId;
	}

	public String getWiseUpdateRequired() {
		return wiseUpdateRequired;
	}

	public void setWiseUpdateRequired(String wiseUpdateRequired) {
		this.wiseUpdateRequired = wiseUpdateRequired;
	}

	public String getFavouriteFlag() {
		return favouriteFlag;
	}

	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}

	public String getMaskedAccountNo() {
		return maskedAccountNo;
	}

	public void setMaskedAccountNo(String maskedAccountNo) {
		this.maskedAccountNo = maskedAccountNo;
	}

	public String getRecvRefNo() {
		return recvRefNo;
	}

	public void setRecvRefNo(String recvRefNo) {
		this.recvRefNo = recvRefNo;
	}

	public String getOccupationDesc() {
		return occupationDesc;
	}

	public void setOccupationDesc(String occupationDesc) {
		this.occupationDesc = occupationDesc;
	}

	public String getRecvUniqueIdTypeDesc() {
		return recvUniqueIdTypeDesc;
	}

	public void setRecvUniqueIdTypeDesc(String recvUniqueIdTypeDesc) {
		this.recvUniqueIdTypeDesc = recvUniqueIdTypeDesc;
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

	public String getOffPhone() {
		return offPhone;
	}

	public void setOffPhone(String offPhone) {
		this.offPhone = offPhone;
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

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	
	public String getRecvCountryName() {
		return recvCountryName;
	}

	public void setRecvCountryName(String recvCountryName) {
		this.recvCountryName = recvCountryName;
	}

	public String getStateCode() {
		return stateCode;
	}

	public void setStateCode(String stateCode) {
		this.stateCode = stateCode;
	}

	public String getCityCode() {
		return cityCode;
	}

	public void setCityCode(String cityCode) {
		this.cityCode = cityCode;
	}

	public String getRelationshipValue() {
		return relationshipValue;
	}

	public void setRelationshipValue(String relationshipValue) {
		this.relationshipValue = relationshipValue;
	}
	
	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	
	public String getIsSameBank() {
		return isSameBank;
	}

	public void setIsSameBank(String isSameBank) {
		this.isSameBank = isSameBank;
	}
	
	public String getSwiftCode() {
		return swiftCode;
	}

	public void setSwiftCode(String swiftCode) {
		this.swiftCode = swiftCode;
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

	public String getViAmericaReceiverId() {
		return viAmericaReceiverId;
	}

	public void setViAmericaReceiverId(String viAmericaReceiverId) {
		this.viAmericaReceiverId = viAmericaReceiverId;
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
		return "ReceiverDataResponseDTO [receiverType=" + receiverType + ", firstName=" + firstName + ", middleName="
				+ middleName + ", lastName=" + lastName + ", nickName=" + nickName + ", relationship=" + relationship
				+ ", gender=" + gender + ", dob=" + dob + ", address1=" + address1 + ", address2=" + address2
				+ ", state=" + state + ", stateOther=" + stateOther + ", city=" + city + ", cityOther=" + cityOther
				+ ", zipcode=" + zipcode + ", isSameBank=" + isSameBank + ", emailId=" + emailId
				+ ", mobileCountryCode=" + mobileCountryCode + ", mobileNo=" + mobileNo + ", offPhone=" + offPhone
				+ ", fax=" + fax + ", recvMode=" + recvMode + ", accountHolderName=" + accountHolderName + ", bankCode="
				+ bankCode + ", bankName=" + bankName + ", accountNo=" + accountNo + ", accountType=" + accountType
				+ ", branchCode=" + branchCode + ", bankBranch=" + bankBranch + ", bankAddress=" + bankAddress
				+ ", bankState=" + bankState + ", bankCity=" + bankCity + ", nearestBranchCode=" + nearestBranchCode
				+ ", nearestBranch=" + nearestBranch + ", recvUniqueIdType=" + recvUniqueIdType + ", recvUniqueIdValue="
				+ recvUniqueIdValue + ", interBankCode=" + interBankCode + ", interBank=" + interBank
				+ ", interAccountNo=" + interAccountNo + ", interAccountType=" + interAccountType + ", interBranchCode="
				+ interBranchCode + ", interBankBranch=" + interBankBranch + ", interBankAddress=" + interBankAddress
				+ ", interBankCountry=" + interBankCountry + ", recvCountry=" + recvCountry + ", recvCurrency="
				+ recvCurrency + ", recvCountryName=" + recvCountryName + ", purpose=" + purpose + ", purposeCode="
				+ purposeCode + ", remark=" + remark + ", recordToken=" + recordToken + ", recvAddressCountryCode="
				+ recvAddressCountryCode + ", occupation=" + occupation + ", recvUniqueIdTypeDesc="
				+ recvUniqueIdTypeDesc + ", occupationDesc=" + occupationDesc + ", recvRefNo=" + recvRefNo
				+ ", stateCode=" + stateCode + ", cityCode=" + cityCode + ", relationshipValue=" + relationshipValue
				+ ", maskedAccountNo=" + maskedAccountNo + ", favouriteFlag=" + favouriteFlag + ", nationality="
				+ nationality + ", swiftCode=" + swiftCode + ", wiseReceiverId=" + wiseReceiverId
				+ ", wiseUpdateRequired=" + wiseUpdateRequired + ", IsBlocked=" + IsBlocked + ", nearestLogisticCity="
				+ nearestLogisticCity + ", displayLastName=" + displayLastName + ", displayfirstName="
				+ displayfirstName + ", displayMiddleName=" + displayMiddleName + ", displayEmailId=" + displayEmailId
				+ ", corrBankSwift=" + corrBankSwift + ", corrBank=" + corrBank + ", corrBankAddress=" + corrBankAddress
				+ ", corrBankCountry=" + corrBankCountry + ", corrBankAccount=" + corrBankAccount
				+ ", viAmericaReceiverId=" + viAmericaReceiverId + ", recvDeliveryAddress=" + recvDeliveryAddress
				+ ", recvDeliveryState=" + recvDeliveryState + ", recvDeliveryCity=" + recvDeliveryCity
				+ ", recvDeliveryZipCode=" + recvDeliveryZipCode + ", recvWalletMobNo=" + recvWalletMobNo
				+ ", mobileWalletName=" + mobileWalletName + ", corrBankCountryName=" + corrBankCountryName
				+ ", ieCode=" + ieCode + ", entityName=" + entityName 
				+ ", cardNo=" + cardNo + ", cardType=" + cardType + ", cardExpiry=" + cardExpiry 
				+ ", bankId=" + bankId 
				+ "]";
	}	
	
}

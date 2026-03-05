package com.api.remitGuru.webapi.entity;

public class OneTransactionRequestDTO extends RemitAPIRequestDTO {

	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String firstName;
	private String middleName;
	private String lastName;
	private String loginId;
	private String emailId;
	private String dob;
	private String gender;
	private String mobilePhoneCode;
	private String mobileNo;
	private String marketingRef;
	private String password;
	private String telNo;
	private String passwordType;
	private String altMobilePhoneCode;
	private String altMobileNo;
	private String address1;
	private String address2;
	private String state;
	private String city;
	private String zip;
	private String euroCountry;
	private String pageReferer;
	private String lpId;
	private String custType;
	private String sameBankCust;
	private String bankCustID;
	private String nationality;
	private String uniqueIdentifierType;
	private String uniqueIdentifierValue;
	private String tnc;
	private String periodicUpdate;
	private String marketingCommunication;
	private String verifiedToken;
	private String otpFlag;
	private String utm_source;
	private String utm_campaign;
	private String utm_medium;
	private String utm_content;
	private String utm_term;
	private String utm_adgroup;
	private String deviceId;
	private String deviceModel;
	private String osType;
	private String osVersion;
	private String appVersion;
	private String designation;
	private String business;
	private String occupation;
	private String profession;
	private String companyName;
	private String passportNo;
	private String passportExpiryDt;
	private String drivingLicenseNo;
	private String placeOfBirth;
	private String countryOfBirth;
	private String corporateLoginId;
	private String isMinor;
	private String salutation;
	private String emailVeriFlag;
	private String companyID;
	private String isVip;
	private String parentName;
	private String parentIdType;
	private String parentIdNumber;
	private String glNo;
	// sign up
	
	//Receiver
	private String recvFirstName;
	private String recvMiddleName;
	private String recvLastName;
	private String receiverType;
	private String recvNickName;
	private String recvRelationship;
	private String recvNationality;
	private String recvGender;
	private String recvDob;
	private String recvMode;
	private String recvAccountType;
	private String recvBankCode;
	private String recvBankName;
	private String recvAccountNo;
	private String recvAddressCountryCode; 
	private String recvMobileCountryCode;
	private String recvMobileNo;
	private String recvAddress1; 
	private String recvAddress2; 
	private String recvState; 
	private String recvCity; 
	private String recvZipcode; 
	private String recvBankState;
	private String recvBankCity;
	private String recvBankBranch; 
	private String recvBranchCode;
	private String nearestBranch; //DTD Field
	private String vpaId; //WL field
	private String vpaName; //WL field
	private String paymentDetails; //WL field
	//sender account
	private String sendBankName;
	private String sendBankAccountNo;
	private String sendAccountType;
	private String sendProcessType;
	private String sendNickName;
	private String sendBankCode;
	private String achAccId;
	private String sendAccId;
	
	//Transaction
	private String txnBranchId;
	private String txnPurposeId;
	private String txnPurposeDesc;
	private String txnSubPurposeId;
	private String txnSubPurposeDesc;
	private String txnType;
	private String sourceOfFunds;
	private String sendModeCode;
	private String programCode;
	private String amount;
	private String enteredAmtCurrency;
	private String promoCode;
	private String outwardFlag;
	private String pageName;
	private String deviceDetails;
	private String loyaltyPoints;
	private String fee;
	private String exRate;
	private String processingPartner;
	private String corrBankId;
	private String extTxnId;
	private String agentId;
	private String senderDocId;
	private String receiverDocId;
	private String authSignId;
	private String exRateToken;
	
	private String paymentMode1;
	private String payModeTypeCharges1;
	private String paymentMode2;
	private String payModeTypeCharges2;
	private String paymentMode3;
	private String payModeTypeCharges3;
	private String paymentMode4;
	private String payModeTypeCharges4;
	private String paymentMode5;
	private String payModeTypeCharges5;
	private String payModeTypeAmount1;
	private String payModeTypeAmount2;
	private String payModeTypeAmount3;
	private String payModeTypeAmount4;
	private String payModeTypeAmount5;
	private String payModeTypeFee1;
	private String payModeTypeFee2;
	private String payModeTypeFee3;
	private String payModeTypeFee4;
	private String payModeTypeFee5;
	private String backendChargesOn; 
	private String corpLocation;
	private String extRefNo;
	
	private String idType = null;
	private String idNumber = null;
	private String idIssueDate = null;
	private String idExpiryDate = null;	
	private String cashPickupPin;	
	
	private String recvIdTypeCode;
	private String recvIdNo;
	private String recvIdIssueDate;
	private String recvIdExpiryDate;
	private String recvIdIssueCountryCode;
	
	private String field1Value;
	private String bankSubCode;
	private String schemeCode;
	private String branchCode;
	private String recvOccupation;
	private String loyaltyNo;
	private String ownerUserPEPStatus;
	private String remitterPEPorHIO;
	private String recvEmailId;
	private String processingPartnerBranch;
	private String residentialStatus;
	private String placeOfIssue;
	private String recvDocType;
	private String recvDocIdNumber;
	private String ibanNumber;
	private String txnFrom;
	private String merchantId;
				
	public String getTxnFrom() {
		return txnFrom;
	}
	public void setTxnFrom(String txnFrom) {
		this.txnFrom = txnFrom;
	}
	public String getIbanNumber() {
		return ibanNumber;
	}
	public void setIbanNumber(String ibanNumber) {
		this.ibanNumber = ibanNumber;
	}
	public String getRecvDocType() {
		return recvDocType;
	}
	public void setRecvDocType(String recvDocType) {
		this.recvDocType = recvDocType;
	}
	public String getRecvDocIdNumber() {
		return recvDocIdNumber;
	}
	public void setRecvDocIdNumber(String recvDocIdNumber) {
		this.recvDocIdNumber = recvDocIdNumber;
	}
	public String getPlaceOfIssue() {
		return placeOfIssue;
	}
	public void setPlaceOfIssue(String placeOfIssue) {
		this.placeOfIssue = placeOfIssue;
	}
	public String getResidentialStatus() {
		return residentialStatus;
	}
	public void setResidentialStatus(String residentialStatus) {
		this.residentialStatus = residentialStatus;
	}
	public String getProcessingPartnerBranch() {
		return processingPartnerBranch;
	}
	public void setProcessingPartnerBranch(String processingPartnerBranch) {
		this.processingPartnerBranch = processingPartnerBranch;
	}
	public String getRecvEmailId() {
		return recvEmailId;
	}
	public void setRecvEmailId(String recvEmailId) {
		this.recvEmailId = recvEmailId;
	}
	public String getOwnerUserPEPStatus() {
		return ownerUserPEPStatus;
	}
	public void setOwnerUserPEPStatus(String ownerUserPEPStatus) {
		this.ownerUserPEPStatus = ownerUserPEPStatus;
	}
	public String getRemitterPEPorHIO() {
		return remitterPEPorHIO;
	}
	public void setRemitterPEPorHIO(String remitterPEPorHIO) {
		this.remitterPEPorHIO = remitterPEPorHIO;
	}
	public String getLoyaltyNo() {
		return loyaltyNo;
	}
	public void setLoyaltyNo(String loyaltyNo) {
		this.loyaltyNo = loyaltyNo;
	}
	public String getRecvOccupation() {
		return recvOccupation;
	}
	public void setRecvOccupation(String recvOccupation) {
		this.recvOccupation = recvOccupation;
	}
	public String getBranchCode() {
		return branchCode;
	}
	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}
	public String getField1Value() {
		return field1Value;
	}
	public void setField1Value(String field1Value) {
		this.field1Value = field1Value;
	}
	public String getBankSubCode() {
		return bankSubCode;
	}
	public void setBankSubCode(String bankSubCode) {
		this.bankSubCode = bankSubCode;
	}
	public String getSchemeCode() {
		return schemeCode;
	}
	public void setSchemeCode(String schemeCode) {
		this.schemeCode = schemeCode;
	}
	public String getRecvIdTypeCode() {
		return recvIdTypeCode;
	}
	public void setRecvIdTypeCode(String recvIdTypeCode) {
		this.recvIdTypeCode = recvIdTypeCode;
	}
	public String getRecvIdNo() {
		return recvIdNo;
	}
	public void setRecvIdNo(String recvIdNo) {
		this.recvIdNo = recvIdNo;
	}
	public String getRecvIdIssueDate() {
		return recvIdIssueDate;
	}
	public void setRecvIdIssueDate(String recvIdIssueDate) {
		this.recvIdIssueDate = recvIdIssueDate;
	}
	public String getRecvIdExpiryDate() {
		return recvIdExpiryDate;
	}
	public void setRecvIdExpiryDate(String recvIdExpiryDate) {
		this.recvIdExpiryDate = recvIdExpiryDate;
	}
	public String getRecvIdIssueCountryCode() {
		return recvIdIssueCountryCode;
	}
	public void setRecvIdIssueCountryCode(String recvIdIssueCountryCode) {
		this.recvIdIssueCountryCode = recvIdIssueCountryCode;
	}	
	public String getRecvNationality() {
		return recvNationality;
	}
	public void setRecvNationality(String recvNationality) {
		this.recvNationality = recvNationality;
	}
	public String getCashPickupPin() {
		return cashPickupPin;
	}
	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}
	//Getter and Setter for IdType
	public String getIdType() {
		return idType;
	}
	public void setIdType(String idType) {
		this.idType = idType;
	}
	
	//Getter and Setter for IdNumber
	public String getIdNumber() {
		return idNumber;
	}
	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}
	
	//Getter and Setter for IdIssueDate
	public String getIdIssueDate() {
		return idIssueDate;
	}
	public void setIdIssueDate(String idIssueDate) {
		this.idIssueDate = idIssueDate;
	}
	
	//Getter and Setter for IdIssueDate
	public String getIdExpiryDate() {
		return idExpiryDate;
	}
	public void setIdExpiryDate(String idExpiryDate) {
		this.idExpiryDate = idExpiryDate;
	}

	
	public String getTxnBranchId() {
		return txnBranchId;
	}

	public void setTxnBranchId(String txnBranchId) {
		this.txnBranchId = txnBranchId;
	}

	public String getRecvMobileNo() {
		return recvMobileNo;
	}

	public void setRecvMobileNo(String recvMobileNo) {
		this.recvMobileNo = recvMobileNo;
	}

	public String getPaymentDetails() {
		return paymentDetails;
	}

	public void setPaymentDetails(String paymentDetails) {
		this.paymentDetails = paymentDetails;
	}

	public String getVpaId() {
		return vpaId;
	}

	public void setVpaId(String vpaId) {
		this.vpaId = vpaId;
	}

	public String getVpaName() {
		return vpaName;
	}

	public void setVpaName(String vpaName) {
		this.vpaName = vpaName;
	}

	public String getNearestBranch() {
		return nearestBranch;
	}

	public void setNearestBranch(String nearestBranch) {
		this.nearestBranch = nearestBranch;
	}

	public String getRecvAddress1() {
		return recvAddress1;
	}

	public void setRecvAddress1(String recvAddress1) {
		this.recvAddress1 = recvAddress1;
	}

	public String getRecvAddress2() {
		return recvAddress2;
	}

	public void setRecvAddress2(String recvAddress2) {
		this.recvAddress2 = recvAddress2;
	}

	public String getRecvState() {
		return recvState;
	}

	public void setRecvState(String recvState) {
		this.recvState = recvState;
	}

	public String getRecvCity() {
		return recvCity;
	}

	public void setRecvCity(String recvCity) {
		this.recvCity = recvCity;
	}

	public String getExtRefNo() {
		return extRefNo;
	}

	public void setExtRefNo(String extRefNo) {
		this.extRefNo = extRefNo;
	}

	public String getRecvBranchCode() {
		return recvBranchCode;
	}

	public void setRecvBranchCode(String recvBranchCode) {
		this.recvBranchCode = recvBranchCode;
	}

	public String getRecvBankState() {
		return recvBankState;
	}

	public void setRecvBankState(String recvBankState) {
		this.recvBankState = recvBankState;
	}

	public String getRecvBankCity() {
		return recvBankCity;
	}

	public void setRecvBankCity(String recvBankCity) {
		this.recvBankCity = recvBankCity;
	}

	public String getRecvBankBranch() {
		return recvBankBranch;
	}

	public void setRecvBankBranch(String recvBankBranch) {
		this.recvBankBranch = recvBankBranch;
	}

	public String getRecvZipcode() {
		return recvZipcode;
	}

	public void setRecvZipcode(String recvZipcode) {
		this.recvZipcode = recvZipcode;
	}

	public String getRecvMobileCountryCode() {
		return recvMobileCountryCode;
	}

	public void setRecvMobileCountryCode(String recvMobileCountryCode) {
		this.recvMobileCountryCode = recvMobileCountryCode;
	}

	public String getRecvAddressCountryCode() {
		return recvAddressCountryCode;
	}

	public void setRecvAddressCountryCode(String recvAddressCountryCode) {
		this.recvAddressCountryCode = recvAddressCountryCode;
	}

	public String getIsVip() {
		return isVip;
	}

	public void setIsVip(String isVip) {
		this.isVip = isVip;
	}

	public String getParentName() {
		return parentName;
	}

	public void setParentName(String parentName) {
		this.parentName = parentName;
	}

	public String getParentIdType() {
		return parentIdType;
	}

	public void setParentIdType(String parentIdType) {
		this.parentIdType = parentIdType;
	}

	public String getParentIdNumber() {
		return parentIdNumber;
	}

	public void setParentIdNumber(String parentIdNumber) {
		this.parentIdNumber = parentIdNumber;
	}

	public String getGlNo() {
		return glNo;
	}

	public void setGlNo(String glNo) {
		this.glNo = glNo;
	}

	public String getCorpLocation() {
		return corpLocation;
	}

	public void setCorpLocation(String corpLocation) {
		this.corpLocation = corpLocation;
	}

	public String getCompanyID() {
		return companyID;
	}

	public void setCompanyID(String companyID) {
		this.companyID = companyID;
	}

	public String getBackendChargesOn() {
		return backendChargesOn;
	}

	public void setBackendChargesOn(String backendChargesOn) {
		this.backendChargesOn = backendChargesOn;
	}

	public String getPaymentMode1() {
		return paymentMode1;
	}

	public void setPaymentMode1(String paymentMode1) {
		this.paymentMode1 = paymentMode1;
	}

	public String getPayModeTypeCharges1() {
		return payModeTypeCharges1;
	}

	public void setPayModeTypeCharges1(String payModeTypeCharges1) {
		this.payModeTypeCharges1 = payModeTypeCharges1;
	}

	public String getPaymentMode2() {
		return paymentMode2;
	}

	public void setPaymentMode2(String paymentMode2) {
		this.paymentMode2 = paymentMode2;
	}

	public String getPayModeTypeCharges2() {
		return payModeTypeCharges2;
	}

	public void setPayModeTypeCharges2(String payModeTypeCharges2) {
		this.payModeTypeCharges2 = payModeTypeCharges2;
	}

	public String getPaymentMode3() {
		return paymentMode3;
	}

	public void setPaymentMode3(String paymentMode3) {
		this.paymentMode3 = paymentMode3;
	}

	public String getPayModeTypeCharges3() {
		return payModeTypeCharges3;
	}

	public void setPayModeTypeCharges3(String payModeTypeCharges3) {
		this.payModeTypeCharges3 = payModeTypeCharges3;
	}

	public String getPaymentMode4() {
		return paymentMode4;
	}

	public void setPaymentMode4(String paymentMode4) {
		this.paymentMode4 = paymentMode4;
	}

	public String getPayModeTypeCharges4() {
		return payModeTypeCharges4;
	}

	public void setPayModeTypeCharges4(String payModeTypeCharges4) {
		this.payModeTypeCharges4 = payModeTypeCharges4;
	}

	public String getPaymentMode5() {
		return paymentMode5;
	}

	public void setPaymentMode5(String paymentMode5) {
		this.paymentMode5 = paymentMode5;
	}

	public String getPayModeTypeCharges5() {
		return payModeTypeCharges5;
	}

	public void setPayModeTypeCharges5(String payModeTypeCharges5) {
		this.payModeTypeCharges5 = payModeTypeCharges5;
	}

	public String getPayModeTypeAmount1() {
		return payModeTypeAmount1;
	}

	public void setPayModeTypeAmount1(String payModeTypeAmount1) {
		this.payModeTypeAmount1 = payModeTypeAmount1;
	}

	public String getPayModeTypeAmount2() {
		return payModeTypeAmount2;
	}

	public void setPayModeTypeAmount2(String payModeTypeAmount2) {
		this.payModeTypeAmount2 = payModeTypeAmount2;
	}

	public String getPayModeTypeAmount3() {
		return payModeTypeAmount3;
	}

	public void setPayModeTypeAmount3(String payModeTypeAmount3) {
		this.payModeTypeAmount3 = payModeTypeAmount3;
	}

	public String getPayModeTypeAmount4() {
		return payModeTypeAmount4;
	}

	public void setPayModeTypeAmount4(String payModeTypeAmount4) {
		this.payModeTypeAmount4 = payModeTypeAmount4;
	}

	public String getPayModeTypeAmount5() {
		return payModeTypeAmount5;
	}

	public void setPayModeTypeAmount5(String payModeTypeAmount5) {
		this.payModeTypeAmount5 = payModeTypeAmount5;
	}

	public String getPayModeTypeFee1() {
		return payModeTypeFee1;
	}

	public void setPayModeTypeFee1(String payModeTypeFee1) {
		this.payModeTypeFee1 = payModeTypeFee1;
	}

	public String getPayModeTypeFee2() {
		return payModeTypeFee2;
	}

	public void setPayModeTypeFee2(String payModeTypeFee2) {
		this.payModeTypeFee2 = payModeTypeFee2;
	}

	public String getPayModeTypeFee3() {
		return payModeTypeFee3;
	}

	public void setPayModeTypeFee3(String payModeTypeFee3) {
		this.payModeTypeFee3 = payModeTypeFee3;
	}

	public String getPayModeTypeFee4() {
		return payModeTypeFee4;
	}

	public void setPayModeTypeFee4(String payModeTypeFee4) {
		this.payModeTypeFee4 = payModeTypeFee4;
	}

	public String getPayModeTypeFee5() {
		return payModeTypeFee5;
	}

	public void setPayModeTypeFee5(String payModeTypeFee5) {
		this.payModeTypeFee5 = payModeTypeFee5;
	}

	public String getExRateToken() {
		return exRateToken;
	}

	public void setExRateToken(String exRateToken) {
		this.exRateToken = exRateToken;
	}

	public String getSenderDocId() {
		return senderDocId;
	}

	public void setSenderDocId(String senderDocId) {
		this.senderDocId = senderDocId;
	}

	public String getReceiverDocId() {
		return receiverDocId;
	}

	public void setReceiverDocId(String receiverDocId) {
		this.receiverDocId = receiverDocId;
	}

	public String getAuthSignId() {
		return authSignId;
	}

	public void setAuthSignId(String authSignId) {
		this.authSignId = authSignId;
	}

	public String getExtTxnId() {
		return extTxnId;
	}

	public void setExtTxnId(String extTxnId) {
		this.extTxnId = extTxnId;
	}

	public String getLoyaltyPoints() {
		return loyaltyPoints;
	}

	public void setLoyaltyPoints(String loyaltyPoints) {
		this.loyaltyPoints = loyaltyPoints;
	}

	public String getFee() {
		return fee;
	}

	public void setFee(String fee) {
		this.fee = fee;
	}

	public String getExRate() {
		return exRate;
	}

	public void setExRate(String exRate) {
		this.exRate = exRate;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}

	public String getCorrBankId() {
		return corrBankId;
	}

	public void setCorrBankId(String corrBankId) {
		this.corrBankId = corrBankId;
	}

	public String getAchAccId() {
		return achAccId;
	}

	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}

	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}

	public String getDeviceDetails() {
		return deviceDetails;
	}

	public void setDeviceDetails(String deviceDetails) {
		this.deviceDetails = deviceDetails;
	}
	
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}

	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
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

	public String getReceiverType() {
		return receiverType;
	}

	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}

	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}

	public String getRecvRelationship() {
		return recvRelationship;
	}

	public void setRecvRelationship(String recvRelationship) {
		this.recvRelationship = recvRelationship;
	}

	public String getRecvGender() {
		return recvGender;
	}

	public void setRecvGender(String recvGender) {
		this.recvGender = recvGender;
	}

	public String getRecvDob() {
		return recvDob;
	}

	public void setRecvDob(String recvDob) {
		this.recvDob = recvDob;
	}

	public String getRecvMode() {
		return recvMode;
	}

	public void setRecvMode(String recvMode) {
		this.recvMode = recvMode;
	}

	public String getRecvAccountType() {
		return recvAccountType;
	}

	public void setRecvAccountType(String recvAccountType) {
		this.recvAccountType = recvAccountType;
	}

	public String getRecvBankCode() {
		return recvBankCode;
	}

	public void setRecvBankCode(String recvBankCode) {
		this.recvBankCode = recvBankCode;
	}

	public String getRecvBankName() {
		return recvBankName;
	}

	public void setRecvBankName(String recvBankName) {
		this.recvBankName = recvBankName;
	}

	public String getRecvAccountNo() {
		return recvAccountNo;
	}

	public void setRecvAccountNo(String recvAccountNo) {
		this.recvAccountNo = recvAccountNo;
	}

	public String getSendBankName() {
		return sendBankName;
	}

	public void setSendBankName(String sendBankName) {
		this.sendBankName = sendBankName;
	}

	public String getSendBankAccountNo() {
		return sendBankAccountNo;
	}

	public void setSendBankAccountNo(String sendBankAccountNo) {
		this.sendBankAccountNo = sendBankAccountNo;
	}

	public String getSendAccountType() {
		return sendAccountType;
	}

	public void setSendAccountType(String sendAccountType) {
		this.sendAccountType = sendAccountType;
	}

	public String getSendProcessType() {
		return sendProcessType;
	}

	public void setSendProcessType(String sendProcessType) {
		this.sendProcessType = sendProcessType;
	}

	public String getSendNickName() {
		return sendNickName;
	}

	public void setSendNickName(String sendNickName) {
		this.sendNickName = sendNickName;
	}

	public String getSendBankCode() {
		return sendBankCode;
	}

	public void setSendBankCode(String sendBankCode) {
		this.sendBankCode = sendBankCode;
	}

	public String getTxnPurposeId() {
		return txnPurposeId;
	}

	public void setTxnPurposeId(String txnPurposeId) {
		this.txnPurposeId = txnPurposeId;
	}

	public String getTxnPurposeDesc() {
		return txnPurposeDesc;
	}

	public void setTxnPurposeDesc(String txnPurposeDesc) {
		this.txnPurposeDesc = txnPurposeDesc;
	}

	public String getTxnSubPurposeId() {
		return txnSubPurposeId;
	}

	public void setTxnSubPurposeId(String txnSubPurposeId) {
		this.txnSubPurposeId = txnSubPurposeId;
	}

	public String getTxnSubPurposeDesc() {
		return txnSubPurposeDesc;
	}

	public void setTxnSubPurposeDesc(String txnSubPurposeDesc) {
		this.txnSubPurposeDesc = txnSubPurposeDesc;
	}

	public String getTxnType() {
		return txnType;
	}

	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}

	public String getSourceOfFunds() {
		return sourceOfFunds;
	}

	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}

	public String getSendModeCode() {
		return sendModeCode;
	}

	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}

	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}

	public String getCorpLoginId() {
		return corporateLoginId;
	}	

	public void setCorpLoginId(String corporateLoginId) {
		this.corporateLoginId = corporateLoginId;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getEnteredAmtCurrency() {
		return enteredAmtCurrency;
	}

	public void setEnteredAmtCurrency(String enteredAmtCurrency) {
		this.enteredAmtCurrency = enteredAmtCurrency;
	}

	public String getPromoCode() {
		return promoCode;
	}

	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}

	public String getOutwardFlag() {
		return outwardFlag;
	}

	public void setOutwardFlag(String outwardFlag) {
		this.outwardFlag = outwardFlag;
	}

	public String getPageName() {
		return pageName;
	}

	public void setPageName(String pageName) {
		this.pageName = pageName;
	}
	
	public String getSalutation() {
		return salutation;
	}

	public void setSalutation(String salutation) {
		this.salutation = salutation;
	}
	
	public String getPlaceOfBirth() {
		return placeOfBirth;
	}

	public void setPlaceOfBirth(String placeOfBirth) {
		this.placeOfBirth = placeOfBirth;
	}

	public String getCountryOfBirth() {
		return countryOfBirth;
	}

	public void setCountryOfBirth(String countryOfBirth) {
		this.countryOfBirth = countryOfBirth;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getBusiness() {
		return business;
	}

	public void setBusiness(String business) {
		this.business = business;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	} 
	
	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getProfession() {
		return profession;
	}

	public void setProfession(String profession) {
		this.profession = profession;
	}

	public String getPassportNo() {
		return passportNo;
	}

	public void setPassportNo(String passportNo) {
		this.passportNo = passportNo;
	}

	public String getPassportExpiryDt() {
		return passportExpiryDt;
	}

	public void setPassportExpiryDt(String passportExpiryDt) {
		this.passportExpiryDt = passportExpiryDt;
	}

	public String getDrivingLicenseNo() {
		return drivingLicenseNo;
	}

	public void setDrivingLicenseNo(String drivingLicenseNo) {
		this.drivingLicenseNo = drivingLicenseNo;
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

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getSendCountryCode() {
		return sendCountryCode;
	}

	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getMarketingRef() {
		return marketingRef;
	}

	public void setMarketingRef(String marketingRef) {
		this.marketingRef = marketingRef;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPasswordType() {
		return passwordType;
	}

	public void setPasswordType(String passwordType) {
		this.passwordType = passwordType;
	}

	public String getAltMobilePhoneCode() {
		return (altMobilePhoneCode == null ? "" : altMobilePhoneCode);
	}

	public void setAltMobilePhoneCode(String altMobilePhoneCode) {
		this.altMobilePhoneCode = altMobilePhoneCode;
	}

	public String getAltMobileNo() {
		return (altMobileNo == null ? "" : altMobileNo);
	}

	public void setAltMobileNo(String altMobileNo) {
		this.altMobileNo = altMobileNo;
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

	public String getZip() {
		return zip;
	}

	public void setZip(String zip) {
		this.zip = zip;
	}

	public String getEuroCountry() {
		return euroCountry;
	}

	public void setEuroCountry(String euroCountry) {
		this.euroCountry = euroCountry;
	}

	public String getPageReferer() {
		return pageReferer;
	}

	public void setPageReferer(String pageReferer) {
		this.pageReferer = pageReferer;
	}

	public String getLpId() {
		return lpId;
	}

	public void setLpId(String lpId) {
		this.lpId = lpId;
	}

	public String getCustType() {
		return custType;
	}

	public void setCustType(String custType) {
		this.custType = custType;
	}

	public String getSameBankCust() {
		return sameBankCust;
	}

	public void setSameBankCust(String sameBankCust) {
		this.sameBankCust = sameBankCust;
	}

	public String getBankCustID() {
		return bankCustID;
	}

	public void setBankCustID(String bankCustID) {
		this.bankCustID = bankCustID;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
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

	public String getTnc() {
		return tnc;
	}

	public void setTnc(String tnc) {
		this.tnc = tnc;
	}

	public String getPeriodicUpdate() {
		return periodicUpdate;
	}

	public void setPeriodicUpdate(String periodicUpdate) {
		this.periodicUpdate = periodicUpdate;
	}

	public String getVerifiedToken() {
		return verifiedToken;
	}

	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}

	public String getMarketingCommunication() {
		return marketingCommunication;
	}

	public void setMarketingCommunication(String marketingCommunication) {
		this.marketingCommunication = marketingCommunication;
	}

	public String getOtpFlag() {
		return otpFlag;
	}

	public void setOtpFlag(String otpFlag) {
		this.otpFlag = otpFlag;
	}

	public String getTelNo() {
		return telNo;
	}

	public void setTelNo(String telNo) {
		this.telNo = telNo;
	}
	
	public String getUtm_source() {
		return utm_source;
	}

	public void setUtm_source(String utm_source) {
		this.utm_source = utm_source;
	}

	public String getUtm_campaign() {
		return utm_campaign;
	}

	public void setUtm_campaign(String utm_campaign) {
		this.utm_campaign = utm_campaign;
	}

	public String getUtm_medium() {
		return utm_medium;
	}

	public void setUtm_medium(String utm_medium) {
		this.utm_medium = utm_medium;
	}

	public String getUtm_content() {
		return utm_content;
	}

	public void setUtm_content(String utm_content) {
		this.utm_content = utm_content;
	}

	public String getUtm_term() {
		return utm_term;
	}

	public void setUtm_term(String utm_term) {
		this.utm_term = utm_term;
	}

	public String getUtm_adgroup() {
		return utm_adgroup;
	}

	public void setUtm_adgroup(String utm_adgroup) {
		this.utm_adgroup = utm_adgroup;
	}
		
	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getDeviceModel() {
		return deviceModel;
	}

	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}

	public String getOsType() {
		return osType;
	}

	public void setOsType(String osType) {
		this.osType = osType;
	}

	public String getOsVersion() {
		return osVersion;
	}

	public void setOsVersion(String osVersion) {
		this.osVersion = osVersion;
	}

	public String getAppVersion() {
		return appVersion;
	}

	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}
	
	public String getIsMinor() {
		return isMinor;
	}

	public void setIsMinor(String isMinor) {
		this.isMinor = isMinor;
	}

	public String getEmailVeriFlag() {
		return emailVeriFlag;
	}

	public void setEmailVeriFlag(String emailVeriFlag) {
		this.emailVeriFlag = emailVeriFlag;
	}
	
	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}
	
	public String getMerchantId() {
		return merchantId;
	}
	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}
	
	@Override
	public String toString() {
		return "OneTransactionRequestDTO [recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode
				+ ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode + ", firstName="
				+ firstName + ", middleName=" + middleName + ", lastName=" + lastName + ", loginId=" + loginId
				+ ", emailId=" + emailId + ", dob=" + dob + ", gender=" + gender + ", mobilePhoneCode="
				+ mobilePhoneCode + ", mobileNo=" + mobileNo + ", marketingRef=" + marketingRef + ", password="
				+ password + ", telNo=" + telNo + ", passwordType=" + passwordType + ", altMobilePhoneCode="
				+ altMobilePhoneCode + ", altMobileNo=" + altMobileNo + ", address1=" + address1 + ", address2="
				+ address2 + ", state=" + state + ", city=" + city + ", zip=" + zip + ", euroCountry=" + euroCountry
				+ ", pageReferer=" + pageReferer + ", lpId=" + lpId + ", custType=" + custType + ", sameBankCust="
				+ sameBankCust + ", bankCustID=" + bankCustID + ", nationality=" + nationality
				+ ", uniqueIdentifierType=" + uniqueIdentifierType + ", uniqueIdentifierValue=" + uniqueIdentifierValue
				+ ", tnc=" + tnc + ", periodicUpdate=" + periodicUpdate + ", marketingCommunication="
				+ marketingCommunication + ", verifiedToken=" + verifiedToken + ", otpFlag=" + otpFlag + ", utm_source="
				+ utm_source + ", utm_campaign=" + utm_campaign + ", utm_medium=" + utm_medium + ", utm_content="
				+ utm_content + ", utm_term=" + utm_term + ", utm_adgroup=" + utm_adgroup + ", deviceId=" + deviceId
				+ ", deviceModel=" + deviceModel + ", osType=" + osType + ", osVersion=" + osVersion + ", appVersion="
				+ appVersion + ", designation=" + designation + ", business=" + business + ", occupation=" + occupation
				+ ", profession=" + profession + ", companyName=" + companyName + ", passportNo=" + passportNo
				+ ", passportExpiryDt=" + passportExpiryDt + ", drivingLicenseNo=" + drivingLicenseNo
				+ ", placeOfBirth=" + placeOfBirth + ", countryOfBirth=" + countryOfBirth + ", isMinor=" + isMinor
				+ ", salutation=" + salutation + ", emailVeriFlag=" + emailVeriFlag + ", companyID=" + companyID
				+ ", isVip=" + isVip + ", parentName=" + parentName + ", parentIdType=" + parentIdType
				+ ", parentIdNumber=" + parentIdNumber + ", glNo=" + glNo + ", recvFirstName=" + recvFirstName
				+ ", recvMiddleName=" + recvMiddleName + ", recvLastName=" + recvLastName + ", receiverType="
				+ receiverType + ", recvNickName=" + recvNickName + ", recvRelationship=" + recvRelationship
				+ ", recvNationality=" + recvNationality + ", recvGender=" + recvGender + ", recvDob=" + recvDob
				+ ", recvMode=" + recvMode + ", recvAccountType=" + recvAccountType + ", recvBankCode=" + recvBankCode
				+ ", recvBankName=" + recvBankName + ", recvAccountNo=" + recvAccountNo + ", recvAddressCountryCode="
				+ recvAddressCountryCode + ", recvMobileCountryCode=" + recvMobileCountryCode + ", recvMobileNo="
				+ recvMobileNo + ", recvAddress1=" + recvAddress1 + ", recvAddress2=" + recvAddress2 + ", recvState="
				+ recvState + ", recvCity=" + recvCity + ", recvZipcode=" + recvZipcode + ", recvBankState="
				+ recvBankState + ", recvBankCity=" + recvBankCity + ", recvBankBranch=" + recvBankBranch
				+ ", recvBranchCode=" + recvBranchCode + ", nearestBranch=" + nearestBranch + ", vpaId=" + vpaId
				+ ", vpaName=" + vpaName + ", paymentDetails=" + paymentDetails + ", sendBankName=" + sendBankName
				+ ", sendBankAccountNo=" + sendBankAccountNo + ", sendAccountType=" + sendAccountType
				+ ", sendProcessType=" + sendProcessType + ", sendNickName=" + sendNickName + ", sendBankCode="
				+ sendBankCode + ", achAccId=" + achAccId + ", sendAccId=" + sendAccId + ", txnBranchId=" + txnBranchId
				+ ", txnPurposeId=" + txnPurposeId + ", txnPurposeDesc=" + txnPurposeDesc + ", txnSubPurposeId="
				+ txnSubPurposeId + ", txnSubPurposeDesc=" + txnSubPurposeDesc + ", txnType=" + txnType
				+ ", sourceOfFunds=" + sourceOfFunds + ", sendModeCode=" + sendModeCode + ", programCode=" + programCode
				+ ", amount=" + amount + ", enteredAmtCurrency=" + enteredAmtCurrency + ", promoCode=" + promoCode
				+ ", outwardFlag=" + outwardFlag + ", pageName=" + pageName + ", deviceDetails=" + deviceDetails
				+ ", loyaltyPoints=" + loyaltyPoints + ", fee=" + fee + ", exRate=" + exRate + ", processingPartner="
				+ processingPartner + ", corrBankId=" + corrBankId + ", extTxnId=" + extTxnId + ", agentId=" + agentId
				+ ", senderDocId=" + senderDocId + ", receiverDocId=" + receiverDocId + ", authSignId=" + authSignId
				+ ", exRateToken=" + exRateToken + ", paymentMode1=" + paymentMode1 + ", payModeTypeCharges1="
				+ payModeTypeCharges1 + ", paymentMode2=" + paymentMode2 + ", payModeTypeCharges2="
				+ payModeTypeCharges2 + ", paymentMode3=" + paymentMode3 + ", payModeTypeCharges3="
				+ payModeTypeCharges3 + ", paymentMode4=" + paymentMode4 + ", payModeTypeCharges4="
				+ payModeTypeCharges4 + ", paymentMode5=" + paymentMode5 + ", payModeTypeCharges5="
				+ payModeTypeCharges5 + ", payModeTypeAmount1=" + payModeTypeAmount1 + ", payModeTypeAmount2="
				+ payModeTypeAmount2 + ", payModeTypeAmount3=" + payModeTypeAmount3 + ", payModeTypeAmount4="
				+ payModeTypeAmount4 + ", payModeTypeAmount5=" + payModeTypeAmount5 + ", payModeTypeFee1="
				+ payModeTypeFee1 + ", payModeTypeFee2=" + payModeTypeFee2 + ", payModeTypeFee3=" + payModeTypeFee3
				+ ", payModeTypeFee4=" + payModeTypeFee4 + ", payModeTypeFee5=" + payModeTypeFee5
				+ ", backendChargesOn=" + backendChargesOn + ", corpLocation=" + corpLocation + ", extRefNo=" + extRefNo
				+ ", idType=" + idType + ", idNumber=" + idNumber + ", idIssueDate=" + idIssueDate + ", idExpiryDate="
				+ idExpiryDate + ", cashPickupPin=" + cashPickupPin + ", recvIdTypeCode=" + recvIdTypeCode
				+ ", recvIdNo=" + recvIdNo + ", recvIdIssueDate=" + recvIdIssueDate + ", recvIdExpiryDate="
				+ recvIdExpiryDate + ", recvIdIssueCountryCode=" + recvIdIssueCountryCode + ", field1Value="
				+ field1Value + ", bankSubCode=" + bankSubCode + ", schemeCode=" + schemeCode + ", branchCode="
				+ branchCode + ", recvOccupation=" + recvOccupation + ", loyaltyNo=" + loyaltyNo
				+ ", ownerUserPEPStatus=" + ownerUserPEPStatus + ", remitterPEPorHIO=" + remitterPEPorHIO
				+ ", recvEmailId=" + recvEmailId + ", processingPartnerBranch=" + processingPartnerBranch
				+ ", residentialStatus=" + residentialStatus + ", placeOfIssue=" + placeOfIssue + ", recvDocType="
				+ recvDocType + ", recvDocIdNumber=" + recvDocIdNumber + ", ibanNumber=" + ibanNumber + ", merchantId=" + merchantId + ", txnFrom="
				+ txnFrom + "]";
	}
  
}

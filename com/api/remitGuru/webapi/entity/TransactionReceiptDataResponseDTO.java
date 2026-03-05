package com.api.remitGuru.webapi.entity;

public class TransactionReceiptDataResponseDTO extends RemitAPIResponseDTO {

	private String txnRefNumber;
	private String rgtn;
	private String sendModeCode;
	private String programCode;
	private String paymodeType;
	private String sendCountry;
	private String sendAmount;
	private String sendAmountText;
	private String amountPayable;

	private String exRateWithoutPromo;
	private String exRate;
	private String promoBenefit;

	private String recvCountry;
	private String recvAmount;
	private String receiveAmountText;
	private String receiverNickName;
	private String receiverName;
	private String receiverNameDisplay;
	private String recvBankName;
	private String recvAccNumber;
	private String recvAddress;
	private String recvMobileNo;	
	private String recvBankBranchName;
	private String recvModeCodeDesc;
	private String recvModeCode;
	private String recvBranchifscCode;

	private String bookingDate;
	private String bookingDateTZ;
	private String validityDate;
	private String payDate;
	private String payDateTZ;
	
	private String transactionStatusCode;
	private String transactionStatus;
	private String transactionSubStatus;

	private String senderBankName;
	private String routingNumber;
	private String senderAccountNo;
	private String senderAccountName;
	//private String senderAddress;
	//private String senderMobileNo;

	private String expDeliveryDate;
	private String expDeliveryDateTZ;
	private String showCancelButton;

	private String pointEarnValue;		
	private String pointsEarn;

	private String purpose;
	private String purposeDesc;
	private String traceNo;

	private String recordToken;	
	
	private String bankAcc_labelCode;
	private String bankAcc_captionCode;
	private String bankAcc_valueCode;	
	
	private String customerName;	
	private String customerAddress1;	
	private String customerAddress2;	
	private String customerState;	
	private String customerCity;	
	private String customerZipCode;	
	private String customerMobileNo;	
	private String recvAddress2;	
	private String recvState;	
	private String recvCity;	
	private String recvZipCode;	
	private String transaferFee;	
	private String fee;
	private String totalFee;
	private String feeTaxPercentage;
	private String convertedAmount;	
	private String gst;
	private String programName;
	private String transferMessage;		
	private String isCategoryPromo;	
	private String feeTax;
	private String promoCode;
	private String promoValueCurrency;
	private String bankCode;
	private String mobileWalletName;
	private String paymentCutOffTimeTZ;
	private String commission;
	
	private String payModeTypeFee1;
	private String payModeTypeFee2;
	private String payModeTypeFee3;
	private String payModeTypeFee4;
	private String payModeTypeFee5;
	private String grpTxnFee;
	private String custTxnFee;
	private String feeFlatPercFlag;
	private String viaFolio;
	private String refCode;
	private String personalMessage;
	
	private String recvNationality;
	private String senderNationality;
	private String senderDob;
	private String recvDocType;
	private String recvDocNum;
	private String recvRelationship;
 
	
	private String senderDocType;
 	private String senderDocNumber;
	private String senderDocIssueDate;
	private String senderDocExpDate;
	private String senderDocOrigin;

	private String backendChargesCalculated;
	private String backendChargesOn;
	
	private String recvBanckCode;
	private String senderCountry;
	private String senderMobileNo;
	private String sourceOfFund;
	private String recvBankBranch;
	private String enteredAmount;
	
	private String recvBranchName;
	private String recvBranchAdd;
	private String recvBranchCity;
	private String recvBranchMob;
	private String recvBranchEmail;
	private String recvBranchAgencyName;
	private String recvBranchZip;
	private String recvBranchCountry;
	private String recvBranchRemark;
	private String recvAgencyAddress1;
	private String recvAgencyCountry;
	private String recvAgencyMobile;
	private String recvAgencyUniqueIdentifierType;
	private String recvAgencyUniqueIdentifierValue;
	private String recvAgencyEmailId;
	
	private String payModeTypeCharges1;
	private String payModeType2;
	private String payModeTypeCharges2;	
	private String payModeType3;
	private String payModeTypeCharges3;
	private String payModeType4;
	private String payModeTypeCharges4;
	private String payModeType5;
	private String payModeTypeCharges5;
	private String payModeTypeAmount1;
	private String payModeTypeAmount2;
	private String payModeTypeAmount3;
	private String payModeTypeAmount4;
	private String payModeTypeAmount5;
	
	private String senderCountryName;
	private String senderCitizenshipDesc;
	private String senderSalutation;
	private String senderFirstName;
	private String senderLastName;
	private String senderCif;
	private String senderEmailId;
	private String senderProfessionDesc;
	private String senderProfession;
	private String senderIndustry;
	private String senderIndustryDesc;
	private String senderTitle;
	private String senderTitleDesc;
	private String serviceCharge;
	private String otherCharge;
	private String recvIFSCCode;
	private String sendAgencyName;
	private String sendBranchName;
	private String sendTellerName;
	private String agentIdName;
	private String convSendAmount;
	private String receiverType;
	private String luluTransactionId;
	private String luluCustomerNumber;
	private String recvBranchCode;
	private String sendBranchAddress;
	private String sendBranchCountryPhoneCode;
	private String sendBranchMobNo;
	private String sendBranchEmailId;
	private String recvAgentDBAName;
	private String recvBranchCountryPhoneCode;
	private String gstAmount;
	private String tcsAmount;
	private String fixedAmountFlag;
	private String sendAmtBenefit;
	private String recvAmtBenefit;
	private String convSendAmtWithPromo;
	private String receiverCountryName;
	
	private String receiverBranchCode;
	private String sendBranchCity;
	private String sendBranchCityName;
	private String recvDeliveryAddress;
	private String recvDeliveryState;
	private String recvDeliveryCity;
	private String recvDeliveryZipCode;
	private String recvWalletMobNo;
	private String paymentDetails;
	
	private String branchName;
	private String tellerName;
	private String partnerTxnId;
	private String processingPartner;
	private String partnerRefData;
	private String recvRelationshipFrmTxn;
	private String recvCountryNameFrmTxn;
	private String cashPickupPin;
	private String sendAccId;
	private String partnerReqRefNo;
	private String wiseTxnId;	
	private String sourceOfFundId;
	private String cashOnCardCardNO;
	private String cashOnCardBankName;
	private String cashOnCardBankCode;
	private String vkycStatus;
	private String achAccId;
	private String achAccountNo;
	private String achAccountName;
		
	public String getAchAccountNo() {
		return achAccountNo;
	}

	public void setAchAccountNo(String achAccountNo) {
		this.achAccountNo = achAccountNo;
	}

	public String getAchAccountName() {
		return achAccountName;
	}

	public void setAchAccountName(String achAccountName) {
		this.achAccountName = achAccountName;
	}

	public String getAchAccId() {
		return achAccId;
	}

	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}

	public String getCashOnCardBankCode() {
		return cashOnCardBankCode;
	}

	public void setCashOnCardBankCode(String cashOnCardBankCode) {
		this.cashOnCardBankCode = cashOnCardBankCode;
	}

	public String getCashOnCardCardNO() {
		return cashOnCardCardNO;
	}

	public void setCashOnCardCardNO(String cashOnCardCardNO) {
		this.cashOnCardCardNO = cashOnCardCardNO;
	}

	public String getCashOnCardBankName() {
		return cashOnCardBankName;
	}

	public void setCashOnCardBankName(String cashOnCardBankName) {
		this.cashOnCardBankName = cashOnCardBankName;
	}

	public String getPartnerReqRefNo() {
		return partnerReqRefNo;
	}

	public void setPartnerReqRefNo(String partnerReqRefNo) {
		this.partnerReqRefNo = partnerReqRefNo;
	}

	public String getCashPickupPin() {
		return cashPickupPin;
	}

	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}

	public String getRecvRelationshipFrmTxn() {
		return recvRelationshipFrmTxn;
	}

	public void setRecvRelationshipFrmTxn(String recvRelationshipFrmTxn) {
		this.recvRelationshipFrmTxn = recvRelationshipFrmTxn;
	}

	public String getRecvCountryNameFrmTxn() {
		return recvCountryNameFrmTxn;
	}

	public void setRecvCountryNameFrmTxn(String recvCountryNameFrmTxn) {
		this.recvCountryNameFrmTxn = recvCountryNameFrmTxn;
	}

	public String getReceiverNameDisplay() {
		return receiverNameDisplay;
	}

	public void setReceiverNameDisplay(String receiverNameDisplay) {
		this.receiverNameDisplay = receiverNameDisplay;
	}

	public String getAgentIdName() {
		return agentIdName;
	}

	public void setAgentIdName(String agentIdName) {
		this.agentIdName = agentIdName;
	}

	public String getRecvWalletMobNo() {
		return recvWalletMobNo;
	}

	public void setRecvWalletMobNo(String recvWalletMobNo) {
		this.recvWalletMobNo = recvWalletMobNo;
	}

	public String getSendBranchCityName() {
		return sendBranchCityName;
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

	public void setSendBranchCityName(String sendBranchCityName) {
		this.sendBranchCityName = sendBranchCityName;
	}

	public String getRecvBranchifscCode() {
		return recvBranchifscCode;
	}

	public void setRecvBranchifscCode(String recvBranchifscCode) {
		this.recvBranchifscCode = recvBranchifscCode;
	}

	public String getSendBranchCity() {
		return sendBranchCity;
	}

	public void setSendBranchCity(String sendBranchCity) {
		this.sendBranchCity = sendBranchCity;
	}

	public String getReceiverCountryName() {
		return receiverCountryName;
	}

	public void setReceiverCountryName(String receiverCountryName) {
		this.receiverCountryName = receiverCountryName;
	}

	public String getRecvBranchRemark() {
		return recvBranchRemark;
	}

	public void setRecvBranchRemark(String recvBranchRemark) {
		this.recvBranchRemark = recvBranchRemark;
	}

	public String getSendBranchAddress() {
		return sendBranchAddress;
	}

	public void setSendBranchAddress(String sendBranchAddress) {
		this.sendBranchAddress = sendBranchAddress;
	}

	public String getSendBranchCountryPhoneCode() {
		return sendBranchCountryPhoneCode;
	}

	public void setSendBranchCountryPhoneCode(String sendBranchCountryPhoneCode) {
		this.sendBranchCountryPhoneCode = sendBranchCountryPhoneCode;
	}

	public String getSendBranchMobNo() {
		return sendBranchMobNo;
	}

	public void setSendBranchMobNo(String sendBranchMobNo) {
		this.sendBranchMobNo = sendBranchMobNo;
	}

	public String getSendBranchEmailId() {
		return sendBranchEmailId;
	}

	public void setSendBranchEmailId(String sendBranchEmailId) {
		this.sendBranchEmailId = sendBranchEmailId;
	}

	public String getRecvAgentDBAName() {
		return recvAgentDBAName;
	}

	public void setRecvAgentDBAName(String recvAgentDBAName) {
		this.recvAgentDBAName = recvAgentDBAName;
	}

	public String getRecvBranchCountryPhoneCode() {
		return recvBranchCountryPhoneCode;
	}

	public void setRecvBranchCountryPhoneCode(String recvBranchCountryPhoneCode) {
		this.recvBranchCountryPhoneCode = recvBranchCountryPhoneCode;
	}

	public String getRecvBranchCode() {
		return recvBranchCode;
	}

	public void setRecvBranchCode(String recvBranchCode) {
		this.recvBranchCode = recvBranchCode;
	}

	public String getLuluTransactionId() {
		return luluTransactionId;
	}

	public void setLuluTransactionId(String luluTransactionId) {
		this.luluTransactionId = luluTransactionId;
	}

	public String getCommission() {
		return commission;
	}

	public void setCommission(String commission) {
		this.commission = commission;
	}

	public String getLuluCustomerNumber() {
		return luluCustomerNumber;
	}

	public void setLuluCustomerNumber(String luluCustomerNumber) {
		this.luluCustomerNumber = luluCustomerNumber;
	}

	public String getReceiverType() {
		return receiverType;
	}

	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}

	public String getConvSendAmount() {
		return convSendAmount;
	}

	public void setConvSendAmount(String convSendAmount) {
		this.convSendAmount = convSendAmount;
	}

	public String getSendAgencyName() {
		return sendAgencyName;
	}

	public void setSendAgencyName(String sendAgencyName) {
		this.sendAgencyName = sendAgencyName;
	}

	public String getSendBranchName() {
		return sendBranchName;
	}

	public void setSendBranchName(String sendBranchName) {
		this.sendBranchName = sendBranchName;
	}

	public String getSendTellerName() {
		return sendTellerName;
	}

	public void setSendTellerName(String sendTellerName) {
		this.sendTellerName = sendTellerName;
	}

	public String getRecvIFSCCode() {
		return recvIFSCCode;
	}

	public void setRecvIFSCCode(String recvIFSCCode) {
		this.recvIFSCCode = recvIFSCCode;
	}

	public String getServiceCharge() {
		return serviceCharge;
	}

	public void setServiceCharge(String serviceCharge) {
		this.serviceCharge = serviceCharge;
	}

	public String getOtherCharge() {
		return otherCharge;
	}

	public void setOtherCharge(String otherCharge) {
		this.otherCharge = otherCharge;
	}

	public String getSenderCountryName() {
		return senderCountryName;
	}

	public void setSenderCountryName(String senderCountryName) {
		this.senderCountryName = senderCountryName;
	}

	public String getSenderCitizenshipDesc() {
		return senderCitizenshipDesc;
	}

	public void setSenderCitizenshipDesc(String senderCitizenshipDesc) {
		this.senderCitizenshipDesc = senderCitizenshipDesc;
	}

	public String getSenderSalutation() {
		return senderSalutation;
	}

	public void setSenderSalutation(String senderSalutation) {
		this.senderSalutation = senderSalutation;
	}

	public String getSenderFirstName() {
		return senderFirstName;
	}

	public void setSenderFirstName(String senderFirstName) {
		this.senderFirstName = senderFirstName;
	}

	public String getSenderLastName() {
		return senderLastName;
	}

	public void setSenderLastName(String senderLastName) {
		this.senderLastName = senderLastName;
	}

	public String getSenderCif() {
		return senderCif;
	}

	public void setSenderCif(String senderCif) {
		this.senderCif = senderCif;
	}

	public String getSenderEmailId() {
		return senderEmailId;
	}

	public void setSenderEmailId(String senderEmailId) {
		this.senderEmailId = senderEmailId;
	}

	public String getSenderProfessionDesc() {
		return senderProfessionDesc;
	}

	public void setSenderProfessionDesc(String senderProfessionDesc) {
		this.senderProfessionDesc = senderProfessionDesc;
	}

	public String getSenderProfession() {
		return senderProfession;
	}

	public void setSenderProfession(String senderProfession) {
		this.senderProfession = senderProfession;
	}

	public String getSenderIndustry() {
		return senderIndustry;
	}

	public void setSenderIndustry(String senderIndustry) {
		this.senderIndustry = senderIndustry;
	}

	public String getSenderIndustryDesc() {
		return senderIndustryDesc;
	}

	public void setSenderIndustryDesc(String senderIndustryDesc) {
		this.senderIndustryDesc = senderIndustryDesc;
	}

	public String getSenderTitle() {
		return senderTitle;
	}

	public void setSenderTitle(String senderTitle) {
		this.senderTitle = senderTitle;
	}

	public String getSenderTitleDesc() {
		return senderTitleDesc;
	}

	public void setSenderTitleDesc(String senderTitleDesc) {
		this.senderTitleDesc = senderTitleDesc;
	}

	public String getPayModeTypeCharges1() {
		return payModeTypeCharges1;
	}

	public void setPayModeTypeCharges1(String payModeTypeCharges1) {
		this.payModeTypeCharges1 = payModeTypeCharges1;
	}

	public String getPayModeType2() {
		return payModeType2;
	}

	public void setPayModeType2(String payModeType2) {
		this.payModeType2 = payModeType2;
	}

	public String getPayModeTypeCharges2() {
		return payModeTypeCharges2;
	}

	public void setPayModeTypeCharges2(String payModeTypeCharges2) {
		this.payModeTypeCharges2 = payModeTypeCharges2;
	}

	public String getPayModeType3() {
		return payModeType3;
	}

	public void setPayModeType3(String payModeType3) {
		this.payModeType3 = payModeType3;
	}

	public String getPayModeTypeCharges3() {
		return payModeTypeCharges3;
	}

	public void setPayModeTypeCharges3(String payModeTypeCharges3) {
		this.payModeTypeCharges3 = payModeTypeCharges3;
	}

	public String getPayModeType4() {
		return payModeType4;
	}

	public void setPayModeType4(String payModeType4) {
		this.payModeType4 = payModeType4;
	}

	public String getPayModeTypeCharges4() {
		return payModeTypeCharges4;
	}

	public void setPayModeTypeCharges4(String payModeTypeCharges4) {
		this.payModeTypeCharges4 = payModeTypeCharges4;
	}

	public String getPayModeType5() {
		return payModeType5;
	}

	public void setPayModeType5(String payModeType5) {
		this.payModeType5 = payModeType5;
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

	public String getFeeFlatPercFlag() {
		return feeFlatPercFlag;
	}

	public void setFeeFlatPercFlag(String feeFlatPercFlag) {
		this.feeFlatPercFlag = feeFlatPercFlag;
	}

	public String getBackendChargesOn() {
		return backendChargesOn;
	}

	public void setBackendChargesOn(String backendChargesOn) {
		this.backendChargesOn = backendChargesOn;
	}

	public String getRecvBankBranch() {
		return recvBankBranch;
	}

	public void setRecvBankBranch(String recvBankBranch) {
		this.recvBankBranch = recvBankBranch;
	}

	public String getRecvBanckCode() {
		return recvBanckCode;
	}

	public void setRecvBanckCode(String recvBanckCode) {
		this.recvBanckCode = recvBanckCode;
	}

	public String getSenderCountry() {
		return senderCountry;
	}

	public void setSenderCountry(String senderCountry) {
		this.senderCountry = senderCountry;
	}

	public String getSenderMobileNo() {
		return senderMobileNo;
	}

	public void setSenderMobileNo(String senderMobileNo) {
		this.senderMobileNo = senderMobileNo;
	}

	public String getSourceOfFund() {
		return sourceOfFund;
	}

	public void setSourceOfFund(String sourceOfFund) {
		this.sourceOfFund = sourceOfFund;
	}

	public String getBackendChargesCalculated() {
		return backendChargesCalculated;
	}

	public void setBackendChargesCalculated(String backendChargesCalculated) {
		this.backendChargesCalculated = backendChargesCalculated;
	}

	public String getSenderDocOrigin() {
		return senderDocOrigin;
	}

	public void setSenderDocOrigin(String senderDocOrigin) {
		this.senderDocOrigin = senderDocOrigin;
	}

	public String getSenderDocType() {
		return senderDocType;
	}

	public void setSenderDocType(String senderDocType) {
		this.senderDocType = senderDocType;
	}

	public String getSenderDocNumber() {
		return senderDocNumber;
	}

	public void setSenderDocNumber(String senderDocNumber) {
		this.senderDocNumber = senderDocNumber;
	}

	public String getSenderDocIssueDate() {
		return senderDocIssueDate;
	}

	public void setSenderDocIssueDate(String senderDocIssueDate) {
		this.senderDocIssueDate = senderDocIssueDate;
	}

	public String getSenderDocExpDate() {
		return senderDocExpDate;
	}

	public void setSenderDocExpDate(String senderDocExpDate) {
		this.senderDocExpDate = senderDocExpDate;
	}
 

	public String getRecvRelationship() {
		return recvRelationship;
	}

	public void setRecvRelationship(String recvRelationship) {
		this.recvRelationship = recvRelationship;
	}

	public String getRecvDocType() {
		return recvDocType;
	}

	public void setRecvDocType(String recvDocType) {
		this.recvDocType = recvDocType;
	}

	public String getRecvDocNum() {
		return recvDocNum;
	}

	public void setRecvDocNum(String recvDocNum) {
		this.recvDocNum = recvDocNum;
	}

	public String getSenderDob() {
		return senderDob;
	}

	public void setSenderDob(String senderDob) {
		this.senderDob = senderDob;
	}

	public String getRecvNationality() {
		return recvNationality;
	}

	public void setRecvNationality(String recvNationality) {
		this.recvNationality = recvNationality;
	}

	public String getSenderNationality() {
		return senderNationality;
	}

	public void setSenderNationality(String senderNationality) {
		this.senderNationality = senderNationality;
	}

	public String getPersonalMessage() {
		return personalMessage;
	}

	public void setPersonalMessage(String personalMessage) {
		this.personalMessage = personalMessage;
	}

	public String getRefCode() {
		return refCode;
	}

	public void setRefCode(String refCode) {
		this.refCode = refCode;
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
	
	public String getGrpTxnFee() {
		return grpTxnFee;
	}

	public void setGrpTxnFee(String grpTxnFee) {
		this.grpTxnFee = grpTxnFee;
	}

	public String getCustTxnFee() {
		return custTxnFee;
	}

	public String getEnteredAmount() {
		return enteredAmount;
	}

	public void setEnteredAmount(String enteredAmount) {
		this.enteredAmount = enteredAmount;
	}

	public void setCustTxnFee(String custTxnFee) {
		this.custTxnFee = custTxnFee;
	}
	public String getPromoValueCurrency() {
		return promoValueCurrency;
	}

	public void setPromoValueCurrency(String promoValueCurrency) {
		this.promoValueCurrency = promoValueCurrency;
	}	

	public String getPaymentCutOffTimeTZ() {
		return paymentCutOffTimeTZ;
	}

	public void setPaymentCutOffTimeTZ(String paymentCutOffTimeTZ) {
		this.paymentCutOffTimeTZ = paymentCutOffTimeTZ;
	}

	public String getMobileWalletName() {
		return mobileWalletName;
	}

	public void setMobileWalletName(String mobileWalletName) {
		this.mobileWalletName = mobileWalletName;
	}

	public String getRecvModeCode() {
		return recvModeCode;
	}

	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getPromoCode() {
		return promoCode;
	}

	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}

	public String getIsCategoryPromo() {
		return isCategoryPromo;
	}

	public void setIsCategoryPromo(String isCategoryPromo) {
		this.isCategoryPromo = isCategoryPromo;
	}

	public String getTransferMessage() {
		return transferMessage;
	}

	public void setTransferMessage(String transferMessage) {
		this.transferMessage = transferMessage;
	}

	public String getProgramName() {
		return programName;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCustomerAddress1() {
		return customerAddress1;
	}

	public void setCustomerAddress1(String customerAddress1) {
		this.customerAddress1 = customerAddress1;
	}

	public String getCustomerAddress2() {
		return customerAddress2;
	}

	public void setCustomerAddress2(String customerAddress2) {
		this.customerAddress2 = customerAddress2;
	}

	public String getCustomerState() {
		return customerState;
	}

	public void setCustomerState(String customerState) {
		this.customerState = customerState;
	}

	public String getCustomerCity() {
		return customerCity;
	}

	public void setCustomerCity(String customerCity) {
		this.customerCity = customerCity;
	}

	public String getCustomerZipCode() {
		return customerZipCode;
	}

	public void setCustomerZipCode(String customerZipCode) {
		this.customerZipCode = customerZipCode;
	}

	public String getCustomerMobileNo() {
		return customerMobileNo;
	}

	public void setCustomerMobileNo(String customerMobileNo) {
		this.customerMobileNo = customerMobileNo;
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

	public String getRecvZipCode() {
		return recvZipCode;
	}

	public void setRecvZipCode(String recvZipCode) {
		this.recvZipCode = recvZipCode;
	}

	public String getTransaferFee() {
		return transaferFee;
	}

	public void setTransaferFee(String transaferFee) {
		this.transaferFee = transaferFee;
	}

	public String getConvertedAmount() {
		return convertedAmount;
	}

	public void setConvertedAmount(String convertedAmount) {
		this.convertedAmount = convertedAmount;
	}

	public String getGst() {
		return gst;
	}

	public void setGst(String gst) {
		this.gst = gst;
	}

	public String getPurposeDesc() {
		return purposeDesc;
	}

	public void setPurposeDesc(String purposeDesc) {
		this.purposeDesc = purposeDesc;
	}

	public String getTxnRefNumber() {
		return txnRefNumber;
	}

	public void setTxnRefNumber(String txnRefNumber) {
		this.txnRefNumber = txnRefNumber;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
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
	
	public String getPaymodeType() {
		return paymodeType;
	}

	public void setPaymodeType(String paymodeType) {
		this.paymodeType = paymodeType;
	}

	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}

	public String getSendAmount() {
		return sendAmount;
	}

	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}

	public String getSendAmountText() {
		return sendAmountText;
	}

	public void setSendAmountText(String sendAmountText) {
		this.sendAmountText = sendAmountText;
	}

	public String getExRateWithoutPromo() {
		return exRateWithoutPromo;
	}

	public void setExRateWithoutPromo(String exRateWithoutPromo) {
		this.exRateWithoutPromo = exRateWithoutPromo;
	}

	public String getExRate() {
		return exRate;
	}

	public void setExRate(String exRate) {
		this.exRate = exRate;
	}

	public String getPromoBenefit() {
		return promoBenefit;
	}

	public void setPromoBenefit(String promoBenefit) {
		this.promoBenefit = promoBenefit;
	}

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	public String getRecvAmount() {
		return recvAmount;
	}

	public void setRecvAmount(String recvAmount) {
		this.recvAmount = recvAmount;
	}

	public String getReceiveAmountText() {
		return receiveAmountText;
	}

	public void setReceiveAmountText(String receiveAmountText) {
		this.receiveAmountText = receiveAmountText;
	}

	public String getReceiverNickName() {
		return receiverNickName;
	}

	public void setReceiverNickName(String receiverNickName) {
		this.receiverNickName = receiverNickName;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getRecvBankName() {
		return recvBankName;
	}

	public void setRecvBankName(String recvBankName) {
		this.recvBankName = recvBankName;
	}

	public String getRecvAccNumber() {
		return recvAccNumber;
	}

	public void setRecvAccNumber(String recvAccNumber) {
		this.recvAccNumber = recvAccNumber;
	}

	public String getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(String bookingDate) {
		this.bookingDate = bookingDate;
	}	
	
	public String getBookingDateTZ() {
		return bookingDateTZ;
	}

	public void setBookingDateTZ(String bookingDateTZ) {
		this.bookingDateTZ = bookingDateTZ;
	}

	public String getPayDate() {
		return payDate;
	}
	
	public String getPayDateTZ() {
		return payDateTZ;
	}

	public void setPayDateTZ(String payDateTZ) {
		this.payDateTZ = payDateTZ;
	}

	public void setPayDate(String payDate) {
		this.payDate = payDate;
	}

	public String getTransactionStatusCode() {
		return transactionStatusCode;
	}

	public void setTransactionStatusCode(String transactionStatusCode) {
		this.transactionStatusCode = transactionStatusCode;
	}

	public String getTransactionStatus() {
		return transactionStatus;
	}

	public void setTransactionStatus(String transactionStatus) {
		this.transactionStatus = transactionStatus;
	}

	public String getTransactionSubStatus() {
		return transactionSubStatus;
	}

	public void setTransactionSubStatus(String transactionSubStatus) {
		this.transactionSubStatus = transactionSubStatus;
	}

	public String getSenderBankName() {
		return senderBankName;
	}

	public void setSenderBankName(String senderBankName) {
		this.senderBankName = senderBankName;
	}

	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}

	public String getSenderAccountNo() {
		return senderAccountNo;
	}

	public void setSenderAccountNo(String senderAccountNo) {
		this.senderAccountNo = senderAccountNo;
	}

	public String getRecvAddress() {
		return recvAddress;
	}

	public void setRecvAddress(String recvAddress) {
		this.recvAddress = recvAddress;
	}

	public String getRecvMobileNo() {
		return recvMobileNo;
	}

	public void setRecvMobileNo(String recvMobileNo) {
		this.recvMobileNo = recvMobileNo;
	}

	public String getExpDeliveryDate() {
		return expDeliveryDate;
	}

	public void setExpDeliveryDate(String expDeliveryDate) {
		this.expDeliveryDate = expDeliveryDate;
	}
	
	public String getExpDeliveryDateTZ() {
		return expDeliveryDateTZ;
	}

	public void setExpDeliveryDateTZ(String expDeliveryDateTZ) {
		this.expDeliveryDateTZ = expDeliveryDateTZ;
	}

	public String getShowCancelButton() {
		return showCancelButton;
	}

	public void setShowCancelButton(String showCancelButton) {
		this.showCancelButton = showCancelButton;
	}

	public String getPointEarnValue() {
		return pointEarnValue;
	}

	public void setPointEarnValue(String pointEarnValue) {
		this.pointEarnValue = pointEarnValue;
	}

	public String getPointsEarn() {
		return pointsEarn;
	}

	public void setPointsEarn(String pointsEarn) {
		this.pointsEarn = pointsEarn;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}	
	
	public String getTraceNo() {
		return traceNo;
	}

	public void setTraceNo(String traceNo) {
		this.traceNo = traceNo;
	}

	public String getBankAcc_labelCode() {
		return bankAcc_labelCode;
	}

	public void setBankAcc_labelCode(String bankAcc_labelCode) {
		this.bankAcc_labelCode = bankAcc_labelCode;
	}

	public String getBankAcc_captionCode() {
		return bankAcc_captionCode;
	}

	public void setBankAcc_captionCode(String bankAcc_captionCode) {
		this.bankAcc_captionCode = bankAcc_captionCode;
	}

	public String getBankAcc_valueCode() {
		return bankAcc_valueCode;
	}

	public void setBankAcc_valueCode(String bankAcc_valueCode) {
		this.bankAcc_valueCode = bankAcc_valueCode;
	}

	public String getValidityDate() {
		return validityDate;
	}

	public void setValidityDate(String validityDate) {
		this.validityDate = validityDate;
	}
	
	public String getAmountPayable() {
		return amountPayable;
	}

	public void setAmountPayable(String amountPayable) {
		this.amountPayable = amountPayable;
	}
	
	public String getRecvBankBranchName() {
		return recvBankBranchName;
	}

	public void setRecvBankBranchName(String recvBankBranchName) {
		this.recvBankBranchName = recvBankBranchName;
	}
	
	public String getRecvModeCodeDesc() {
		return recvModeCodeDesc;
	}

	public void setRecvModeCodeDesc(String recvModeCodeDesc) {
		this.recvModeCodeDesc = recvModeCodeDesc;
	}
	
	public String getFeeTax() {
		return feeTax;
	}

	public void setFeeTax(String feeTax) {
		this.feeTax = feeTax;
	}

	public String getFee() {
		return fee;
	}

	public void setFee(String fee) {
		this.fee = fee;
	}

	public String getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(String totalFee) {
		this.totalFee = totalFee;
	}

	public String getFeeTaxPercentage() {
		return feeTaxPercentage;
	}

	public void setFeeTaxPercentage(String feeTaxPercentage) {
		this.feeTaxPercentage = feeTaxPercentage;
	}
		
	public String getViaFolio() {
		return viaFolio;
	}

	public void setViaFolio(String viaFolio) {
		this.viaFolio = viaFolio;
	}

	public String getRecvBranchName() {
		return recvBranchName;
	}

	public void setRecvBranchName(String recvBranchName) {
		this.recvBranchName = recvBranchName;
	}

	public String getRecvBranchAdd() {
		return recvBranchAdd;
	}

	public void setRecvBranchAdd(String recvBranchAdd) {
		this.recvBranchAdd = recvBranchAdd;
	}

	public String getRecvBranchCity() {
		return recvBranchCity;
	}

	public void setRecvBranchCity(String recvBranchCity) {
		this.recvBranchCity = recvBranchCity;
	}

	public String getRecvBranchMob() {
		return recvBranchMob;
	}

	public void setRecvBranchMob(String recvBranchMob) {
		this.recvBranchMob = recvBranchMob;
	}

	public String getRecvBranchEmail() {
		return recvBranchEmail;
	}

	public void setRecvBranchEmail(String recvBranchEmail) {
		this.recvBranchEmail = recvBranchEmail;
	}

	public String getRecvBranchAgencyName() {
		return recvBranchAgencyName;
	}

	public void setRecvBranchAgencyName(String recvBranchAgencyName) {
		this.recvBranchAgencyName = recvBranchAgencyName;
	}

	public String getRecvBranchZip() {
		return recvBranchZip;
	}

	public void setRecvBranchZip(String recvBranchZip) {
		this.recvBranchZip = recvBranchZip;
	}

	public String getRecvBranchCountry() {
		return recvBranchCountry;
	}

	public void setRecvBranchCountry(String recvBranchCountry) {
		this.recvBranchCountry = recvBranchCountry;
	}
	

	public String getRecvAgencyAddress1() {
		return recvAgencyAddress1;
	}

	public void setRecvAgencyAddress1(String recvAgencyAddress1) {
		this.recvAgencyAddress1 = recvAgencyAddress1;
	}

	public String getRecvAgencyCountry() {
		return recvAgencyCountry;
	}

	public void setRecvAgencyCountry(String recvAgencyCountry) {
		this.recvAgencyCountry = recvAgencyCountry;
	}

	public String getRecvAgencyMobile() {
		return recvAgencyMobile;
	}

	public void setRecvAgencyMobile(String recvAgencyMobile) {
		this.recvAgencyMobile = recvAgencyMobile;
	}

	public String getRecvAgencyUniqueIdentifierType() {
		return recvAgencyUniqueIdentifierType;
	}

	public void setRecvAgencyUniqueIdentifierType(String recvAgencyUniqueIdentifierType) {
		this.recvAgencyUniqueIdentifierType = recvAgencyUniqueIdentifierType;
	}

	public String getRecvAgencyUniqueIdentifierValue() {
		return recvAgencyUniqueIdentifierValue;
	}

	public void setRecvAgencyUniqueIdentifierValue(String recvAgencyUniqueIdentifierValue) {
		this.recvAgencyUniqueIdentifierValue = recvAgencyUniqueIdentifierValue;
	}
	

	public String getRecvAgencyEmailId() {
		return recvAgencyEmailId;
	}

	public void setRecvAgencyEmailId(String recvAgencyEmailId) {
		this.recvAgencyEmailId = recvAgencyEmailId;
	}
	
	public String getGstAmount() {
		return gstAmount;
	}

	public void setGstAmount(String gstAmount) {
		this.gstAmount = gstAmount;
	}

	public String getTcsAmount() {
		return tcsAmount;
	}

	public void setTcsAmount(String tcsAmount) {
		this.tcsAmount = tcsAmount;
	}

	public String getFixedAmountFlag() {
		return fixedAmountFlag;
	}

	public void setFixedAmountFlag(String fixedAmountFlag) {
		this.fixedAmountFlag = fixedAmountFlag;
	}

	public String getSendAmtBenefit() {
		return sendAmtBenefit;
	}

	public void setSendAmtBenefit(String sendAmtBenefit) {
		this.sendAmtBenefit = sendAmtBenefit;
	}

	public String getRecvAmtBenefit() {
		return recvAmtBenefit;
	}

	public void setRecvAmtBenefit(String recvAmtBenefit) {
		this.recvAmtBenefit = recvAmtBenefit;
	}

	public String getConvSendAmtWithPromo() {
		return convSendAmtWithPromo;
	}

	public void setConvSendAmtWithPromo(String convSendAmtWithPromo) {
		this.convSendAmtWithPromo = convSendAmtWithPromo;
	}
	
	public String getReceiverBranchCode() {
		return receiverBranchCode;
	}

	public void setReceiverBranchCode(String receiverBranchCode) {
		this.receiverBranchCode = receiverBranchCode;
	}
	
	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	public String getTellerName() {
		return tellerName;
	}

	public void setTellerName(String tellerName) {
		this.tellerName = tellerName;
	}

	public String getPaymentDetails() {
		return paymentDetails;
	}

	public void setPaymentDetails(String paymentDetails) {
		this.paymentDetails = paymentDetails;
	}

	public String getPartnerTxnId() {
		return partnerTxnId;
	}

	public void setPartnerTxnId(String partnerTxnId) {
		this.partnerTxnId = partnerTxnId;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}

	public String getPartnerRefData() {
		return partnerRefData;
	}

	public void setPartnerRefData(String partnerRefData) {
		this.partnerRefData = partnerRefData;
	}

	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}

	public String getWiseTxnId() {
		return wiseTxnId;
	}

	public void setWiseTxnId(String wiseTxnId) {
		this.wiseTxnId = wiseTxnId;
	}

	public String getSourceOfFundId() {
		return sourceOfFundId;
	}

	public void setSourceOfFundId(String sourceOfFundId) {
		this.sourceOfFundId = sourceOfFundId;
	}

	public String getVkycStatus() {
		return vkycStatus;
	}

	public void setVkycStatus(String vkycStatus) {
		this.vkycStatus = vkycStatus;
	}

	@Override
	public String toString() {
		return "TransactionReceiptDataResponseDTO [txnRefNumber=" + txnRefNumber + ", rgtn=" + rgtn + ", sendModeCode="
				+ sendModeCode + ", programCode=" + programCode + ", paymodeType=" + paymodeType + ", sendCountry="
				+ sendCountry + ", sendAmount=" + sendAmount + ", sendAmountText=" + sendAmountText + ", amountPayable="
				+ amountPayable + ", exRateWithoutPromo=" + exRateWithoutPromo + ", exRate=" + exRate
				+ ", promoBenefit=" + promoBenefit + ", recvCountry=" + recvCountry + ", recvAmount=" + recvAmount
				+ ", receiveAmountText=" + receiveAmountText + ", receiverNickName=" + receiverNickName
				+ ", receiverName=" + receiverName + ", receiverNameDisplay=" + receiverNameDisplay + ", recvBankName="
				+ recvBankName + ", recvAccNumber=" + recvAccNumber + ", recvAddress=" + recvAddress + ", recvMobileNo="
				+ recvMobileNo + ", recvBankBranchName=" + recvBankBranchName + ", recvModeCodeDesc=" + recvModeCodeDesc
				+ ", recvModeCode=" + recvModeCode + ", recvBranchifscCode=" + recvBranchifscCode + ", bookingDate="
				+ bookingDate + ", bookingDateTZ=" + bookingDateTZ + ", validityDate=" + validityDate + ", payDate="
				+ payDate + ", payDateTZ=" + payDateTZ + ", transactionStatusCode=" + transactionStatusCode
				+ ", transactionStatus=" + transactionStatus + ", transactionSubStatus=" + transactionSubStatus
				+ ", senderBankName=" + senderBankName + ", routingNumber=" + routingNumber + ", senderAccountNo="
				+ senderAccountNo + ", senderAccountName=" + senderAccountName + ", expDeliveryDate=" + expDeliveryDate
				+ ", expDeliveryDateTZ=" + expDeliveryDateTZ + ", showCancelButton=" + showCancelButton
				+ ", pointEarnValue=" + pointEarnValue + ", pointsEarn=" + pointsEarn + ", purpose=" + purpose
				+ ", purposeDesc=" + purposeDesc + ", traceNo=" + traceNo + ", recordToken=" + recordToken
				+ ", bankAcc_labelCode=" + bankAcc_labelCode + ", bankAcc_captionCode=" + bankAcc_captionCode
				+ ", bankAcc_valueCode=" + bankAcc_valueCode + ", customerName=" + customerName + ", customerAddress1="
				+ customerAddress1 + ", customerAddress2=" + customerAddress2 + ", customerState=" + customerState
				+ ", customerCity=" + customerCity + ", customerZipCode=" + customerZipCode + ", customerMobileNo="
				+ customerMobileNo + ", recvAddress2=" + recvAddress2 + ", recvState=" + recvState + ", recvCity="
				+ recvCity + ", recvZipCode=" + recvZipCode + ", transaferFee=" + transaferFee + ", fee=" + fee
				+ ", totalFee=" + totalFee + ", feeTaxPercentage=" + feeTaxPercentage + ", convertedAmount="
				+ convertedAmount + ", gst=" + gst + ", programName=" + programName + ", transferMessage="
				+ transferMessage + ", isCategoryPromo=" + isCategoryPromo + ", feeTax=" + feeTax + ", promoCode="
				+ promoCode + ", promoValueCurrency=" + promoValueCurrency + ", bankCode=" + bankCode
				+ ", mobileWalletName=" + mobileWalletName + ", paymentCutOffTimeTZ=" + paymentCutOffTimeTZ
				+ ", commission=" + commission + ", payModeTypeFee1=" + payModeTypeFee1 + ", payModeTypeFee2="
				+ payModeTypeFee2 + ", payModeTypeFee3=" + payModeTypeFee3 + ", payModeTypeFee4=" + payModeTypeFee4
				+ ", payModeTypeFee5=" + payModeTypeFee5 + ", grpTxnFee=" + grpTxnFee + ", custTxnFee=" + custTxnFee
				+ ", feeFlatPercFlag=" + feeFlatPercFlag + ", viaFolio=" + viaFolio + ", refCode=" + refCode
				+ ", personalMessage=" + personalMessage + ", recvNationality=" + recvNationality
				+ ", senderNationality=" + senderNationality + ", senderDob=" + senderDob + ", recvDocType="
				+ recvDocType + ", recvDocNum=" + recvDocNum + ", recvRelationship=" + recvRelationship
				+ ", senderDocType=" + senderDocType + ", senderDocNumber=" + senderDocNumber + ", senderDocIssueDate="
				+ senderDocIssueDate + ", senderDocExpDate=" + senderDocExpDate + ", senderDocOrigin=" + senderDocOrigin
				+ ", backendChargesCalculated=" + backendChargesCalculated + ", backendChargesOn=" + backendChargesOn
				+ ", recvBanckCode=" + recvBanckCode + ", senderCountry=" + senderCountry + ", senderMobileNo="
				+ senderMobileNo + ", sourceOfFund=" + sourceOfFund + ", recvBankBranch=" + recvBankBranch
				+ ", enteredAmount=" + enteredAmount + ", recvBranchName=" + recvBranchName + ", recvBranchAdd="
				+ recvBranchAdd + ", recvBranchCity=" + recvBranchCity + ", recvBranchMob=" + recvBranchMob
				+ ", recvBranchEmail=" + recvBranchEmail + ", recvBranchAgencyName=" + recvBranchAgencyName
				+ ", recvBranchZip=" + recvBranchZip + ", recvBranchCountry=" + recvBranchCountry
				+ ", recvBranchRemark=" + recvBranchRemark + ", recvAgencyAddress1=" + recvAgencyAddress1
				+ ", recvAgencyCountry=" + recvAgencyCountry + ", recvAgencyMobile=" + recvAgencyMobile
				+ ", recvAgencyUniqueIdentifierType=" + recvAgencyUniqueIdentifierType
				+ ", recvAgencyUniqueIdentifierValue=" + recvAgencyUniqueIdentifierValue + ", recvAgencyEmailId="
				+ recvAgencyEmailId + ", payModeTypeCharges1=" + payModeTypeCharges1 + ", payModeType2=" + payModeType2
				+ ", payModeTypeCharges2=" + payModeTypeCharges2 + ", payModeType3=" + payModeType3
				+ ", payModeTypeCharges3=" + payModeTypeCharges3 + ", payModeType4=" + payModeType4
				+ ", payModeTypeCharges4=" + payModeTypeCharges4 + ", payModeType5=" + payModeType5
				+ ", payModeTypeCharges5=" + payModeTypeCharges5 + ", payModeTypeAmount1=" + payModeTypeAmount1
				+ ", payModeTypeAmount2=" + payModeTypeAmount2 + ", payModeTypeAmount3=" + payModeTypeAmount3
				+ ", payModeTypeAmount4=" + payModeTypeAmount4 + ", payModeTypeAmount5=" + payModeTypeAmount5
				+ ", senderCountryName=" + senderCountryName + ", senderCitizenshipDesc=" + senderCitizenshipDesc
				+ ", senderSalutation=" + senderSalutation + ", senderFirstName=" + senderFirstName
				+ ", senderLastName=" + senderLastName + ", senderCif=" + senderCif + ", senderEmailId=" + senderEmailId
				+ ", senderProfessionDesc=" + senderProfessionDesc + ", senderProfession=" + senderProfession
				+ ", senderIndustry=" + senderIndustry + ", senderIndustryDesc=" + senderIndustryDesc + ", senderTitle="
				+ senderTitle + ", senderTitleDesc=" + senderTitleDesc + ", serviceCharge=" + serviceCharge
				+ ", otherCharge=" + otherCharge + ", recvIFSCCode=" + recvIFSCCode + ", sendAgencyName="
				+ sendAgencyName + ", sendBranchName=" + sendBranchName + ", sendTellerName=" + sendTellerName
				+ ", agentIdName=" + agentIdName + ", convSendAmount=" + convSendAmount + ", receiverType="
				+ receiverType + ", luluTransactionId=" + luluTransactionId + ", luluCustomerNumber="
				+ luluCustomerNumber + ", recvBranchCode=" + recvBranchCode + ", sendBranchAddress=" + sendBranchAddress
				+ ", sendBranchCountryPhoneCode=" + sendBranchCountryPhoneCode + ", sendBranchMobNo=" + sendBranchMobNo
				+ ", sendBranchEmailId=" + sendBranchEmailId + ", recvAgentDBAName=" + recvAgentDBAName
				+ ", recvBranchCountryPhoneCode=" + recvBranchCountryPhoneCode + ", gstAmount=" + gstAmount
				+ ", tcsAmount=" + tcsAmount + ", fixedAmountFlag=" + fixedAmountFlag + ", sendAmtBenefit="
				+ sendAmtBenefit + ", recvAmtBenefit=" + recvAmtBenefit + ", convSendAmtWithPromo="
				+ convSendAmtWithPromo + ", receiverCountryName=" + receiverCountryName + ", receiverBranchCode="
				+ receiverBranchCode + ", sendBranchCity=" + sendBranchCity + ", sendBranchCityName="
				+ sendBranchCityName + ", recvDeliveryAddress=" + recvDeliveryAddress + ", recvDeliveryState="
				+ recvDeliveryState + ", recvDeliveryCity=" + recvDeliveryCity + ", recvDeliveryZipCode="
				+ recvDeliveryZipCode + ", recvWalletMobNo=" + recvWalletMobNo + ", paymentDetails=" + paymentDetails
				+ ", branchName=" + branchName + ", tellerName=" + tellerName + ", partnerTxnId=" + partnerTxnId
				+ ", processingPartner=" + processingPartner + ", partnerRefData=" + partnerRefData
				+ ", recvRelationshipFrmTxn=" + recvRelationshipFrmTxn + ", recvCountryNameFrmTxn="
				+ recvCountryNameFrmTxn + ", cashPickupPin=" + cashPickupPin + ", sendAccId=" + sendAccId
				+ ", partnerReqRefNo=" + partnerReqRefNo + ", wiseTxnId=" + wiseTxnId + ", sourceOfFundId="
				+ sourceOfFundId + ", cashOnCardCardNO=" + cashOnCardCardNO + ", cashOnCardBankName="
				+ cashOnCardBankName + ", cashOnCardBankCode=" + cashOnCardBankCode + ", vkycStatus=" + vkycStatus
				+ ", achAccId=" + achAccId + ", achAccountNo=" + achAccountNo + ", achAccountName=" + achAccountName
				+ "]";
	}

	public String getSenderAccountName() {
		return senderAccountName;
	}

	public void setSenderAccountName(String senderAccountName) {
		this.senderAccountName = senderAccountName;
	}	
}

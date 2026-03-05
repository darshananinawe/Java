package com.api.remitGuru.webapi.entity;

public class TransactionRequestDTO extends ExchangeRateRequestDTO {

	private String rateContractNo;
	private String personalMessage;
	
	private String sendAccId;
	private String achAccId;
	private String corrBankId;
	private String expecteddelivery;
	private String txnPurposeId;
	private String txnPurposeDesc;
	private String txnSubPurposeId;
	private String txnSubPurposeDesc;
	
	//Accounts related
	/*private String bankName;
	private String accNo;
	private String bankBranch;
	private String traceNo;
	private String swiftCode;
	private String bsbCode;*/	
	
	private String txnType;
	private String exRateToken;
	private String sourceOfFunds;
	private String verifiedToken;
	private String twofa = "Y";
	private String transactionType;
	private String rrsType;
	
	private String dynamicFormData;
	private String deviceDetails;
	private String displayDestAmt;
	private String extTxnId;
	private String expecteddeliveryTZ;
	private String recvAgencyId ;
	private String recvBranchId ;	
	private String invoiceId;
	private String senderDocId="";
	private String receiverDocId="";
	private String finalRecvAmount;
	private String rateExpirationTime;
	private String custTxnFee;
	private String groupTxnFee;
	private String calculateCostId;
	private String refCode;
	private String backendChargesOn;
	private String txnRblPurpose;
	private String usdEquvSendAmt;
	private String interimConversionRate;
	private String authSignId="";
	private String branchId;
	private String swiftChargeType;
	private String paymentDetails;
	private String senderRoleId;
	private String isItrReturnFile;
	private String panAadharStatus;
	private String isViaKycRequired;
	private String recvCustomerType ;
	private String deviceModel;
	private String companyID;
	private String cashPickupPin;
	private String cashOnCard_CardNo;
	private String rmId;
	
	public String getCashOnCard_CardNo() {
		return cashOnCard_CardNo;
	}
	public void setCashOnCard_CardNo(String cashOnCard_CardNo) {
		this.cashOnCard_CardNo = cashOnCard_CardNo;
	}
	public String getCashPickupPin() {
		return cashPickupPin;
	}
	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}
	public String getCompanyID() {
		return companyID;
	}
	public void setCompanyID(String companyID) {
		this.companyID = companyID;
	}
	public String getDeviceModel() {
		return deviceModel;
	}
	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}
	public String getRecvCustomerType() {
		return recvCustomerType;
	}
	public void setRecvCustomerType(String recvCustomerType) {
		this.recvCustomerType = recvCustomerType;
	}
	public String getUsdEquvSendAmt() {
		return usdEquvSendAmt;
	}
	public String getInterimConversionRate() {
		return interimConversionRate;
	}
	public void setInterimConversionRate(String interimConversionRate) {
		this.interimConversionRate = interimConversionRate;
	}
	public void setUsdEquvSendAmt(String usdEquvSendAmt) {
		this.usdEquvSendAmt = usdEquvSendAmt;
	}
	public String getBackendChargesOn() {
		return backendChargesOn;
	}
	public void setBackendChargesOn(String backendChargesOn) {
		this.backendChargesOn = backendChargesOn;
	}
	public String getRefCode() {
		return refCode;
	}
	public void setRefCode(String refCode) {
		this.refCode = refCode;
	}
	public String getRecvBranchId() {
		return recvBranchId;
	}
	public void setRecvBranchId(String recvBranchId) {
		this.recvBranchId = recvBranchId;
	}
	public String getRecvAgencyId() {
		return recvAgencyId;
	}
	public void setRecvAgencyId(String recvAgencyId) {
		this.recvAgencyId = recvAgencyId;
	}
	public String getExtTxnId() {
		return extTxnId;
	}
	public void setExtTxnId(String extTxnId) {
		this.extTxnId = extTxnId;
	}
	public String getDisplayDestAmt() {
		return displayDestAmt;
	}
	public void setDisplayDestAmt(String displayDestAmt) {
		this.displayDestAmt = displayDestAmt;
	}
	public String getDeviceDetails() {
		return deviceDetails;
	}
	public void setDeviceDetails(String deviceDetails) {
		this.deviceDetails = deviceDetails;
	}
	public String getDynamicFormData() {
		return dynamicFormData;
	}
	public void setDynamicFormData(String dynamicFormData) {
		this.dynamicFormData = dynamicFormData;
	}
	public String getRateContractNo() {
		return rateContractNo;
	}
	public void setRateContractNo(String rateContractNo) {
		this.rateContractNo = rateContractNo;
	}
	public String getPersonalMessage() {
		return personalMessage;
	}
	public void setPersonalMessage(String personalMessage) {
		this.personalMessage = personalMessage;
	}
	public String getSendAccId() {
		return sendAccId;
	}
	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}
	public String getExpecteddelivery() {
		return expecteddelivery;
	}
	public void setExpecteddelivery(String expecteddelivery) {
		this.expecteddelivery = expecteddelivery;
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
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}		
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	
	public String getCorrBankId() {
		return corrBankId;
	}
	public void setCorrBankId(String corrBankId) {
		this.corrBankId = corrBankId;
	}
	
	public String getExRateToken() {
		return exRateToken;
	}
	public void setExRateToken(String exRateToken) {
		this.exRateToken = exRateToken;
	}
	public String getSourceOfFunds() {
		return sourceOfFunds;
	}
	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}
	public String getVerifiedToken() {
		return verifiedToken;
	}
	public void setVerifiedToken(String verifiedToken) {
		this.verifiedToken = verifiedToken;
	}
	public String getTwofa() {
		return twofa;
	}
	public void setTwofa(String twofa) {
		this.twofa = twofa;
	}
	
	public String getTransactionType() {
		return transactionType;
	}
	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}
	
	public String getRrsType() {
		return rrsType;
	}
	public void setRrsType(String rrsType) {
		this.rrsType = rrsType;
	}
	
	public String getExpecteddeliveryTZ() {
		return expecteddeliveryTZ;
	}
	public void setExpecteddeliveryTZ(String expecteddeliveryTZ) {
		this.expecteddeliveryTZ = expecteddeliveryTZ;
	}
	
	public String getInvoiceId() {
		return invoiceId;
	}
	
	public void setInvoiceId(String invoiceId) {
		this.invoiceId = invoiceId;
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
	
	public String getFinalRecvAmount() {
		return finalRecvAmount;
	}
	public void setFinalRecvAmount(String finalRecvAmount) {
		this.finalRecvAmount = finalRecvAmount;
	}
		
	public String getRateExpirationTime() {
		return rateExpirationTime;
	}
	public void setRateExpirationTime(String rateExpirationTime) {
		this.rateExpirationTime = rateExpirationTime;
	}
	
	public String getCustTxnFee() {
		return custTxnFee;
	}
	public void setCustTxnFee(String custTxnFee) {
		this.custTxnFee = custTxnFee;
	}
	public String getGroupTxnFee() {
		return groupTxnFee;
	}
	public void setGroupTxnFee(String groupTxnFee) {
		this.groupTxnFee = groupTxnFee;
	}
	
	public String getCalculateCostId() {
		return calculateCostId;
	}
	public void setCalculateCostId(String calculateCostId) {
		this.calculateCostId = calculateCostId;
	}
	
	public String getTxnRblPurpose() {
		return txnRblPurpose;
	}
	public void setTxnRblPurpose(String txnRblPurpose) {
		this.txnRblPurpose = txnRblPurpose;
	}
	
	
	public String getAuthSignId() {
		return authSignId;
	} 
	public void setAuthSignId(String authSignId) {
		this.authSignId = authSignId;
	}
	
	public String getBranchId() {
		return branchId;
	}
	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}
	
	public String getSwiftChargeType() {
		return swiftChargeType;
	}
	public void setSwiftChargeType(String swiftChargeType) {
		this.swiftChargeType = swiftChargeType;
	}
	public String getPaymentDetails() {
		return paymentDetails;
	}
	public void setPaymentDetails(String paymentDetails) {
		this.paymentDetails = paymentDetails;
	}
	
	public String getSenderRoleId() {
		return senderRoleId;
	}
	public void setSenderRoleId(String senderRoleId) {
		this.senderRoleId = senderRoleId;
	}
	
	public String getIsItrReturnFile() {
		return isItrReturnFile;
	}
	public void setIsItrReturnFile(String isItrReturnFile) {
		this.isItrReturnFile = isItrReturnFile;
	}
	public String getPanAadharStatus() {
		return panAadharStatus;
	}
	public void setPanAadharStatus(String panAadharStatus) {
		this.panAadharStatus = panAadharStatus;
	}
	
	public String getIsViaKycRequired() {
		return isViaKycRequired;
	}
	public void setIsViaKycRequired(String isViaKycRequired) {
		this.isViaKycRequired = isViaKycRequired;
	}
	
	public String getRmId() {
		return rmId;
	}
	public void setRmId(String rmId) {
		this.rmId = rmId;
	}
	
	@Override
	public String toString() {
		return "TransactionRequestDTO [rateContractNo=" + rateContractNo + ", personalMessage=" + personalMessage
				+ ", sendAccId=" + sendAccId + ", achAccId=" + achAccId + ", corrBankId=" + corrBankId
				+ ", expecteddelivery=" + expecteddelivery + ", txnPurposeId=" + txnPurposeId + ", txnPurposeDesc="
				+ txnPurposeDesc + ", txnSubPurposeId=" + txnSubPurposeId + ", txnSubPurposeDesc=" + txnSubPurposeDesc
				+ ", txnType=" + txnType + ", exRateToken=" + exRateToken + ", sourceOfFunds=" + sourceOfFunds
				+ ", verifiedToken=" + verifiedToken + ", twofa=" + twofa + ", transactionType=" + transactionType
				+ ", rrsType=" + rrsType + ", dynamicFormData=" + dynamicFormData + ", deviceDetails=" + deviceDetails
				+ ", displayDestAmt=" + displayDestAmt + ", extTxnId=" + extTxnId + ", expecteddeliveryTZ="
				+ expecteddeliveryTZ + ", recvAgencyId=" + recvAgencyId + ", recvBranchId=" + recvBranchId
				+ ", invoiceId=" + invoiceId + ", senderDocId=" + senderDocId + ", receiverDocId=" + receiverDocId
				+ ", finalRecvAmount=" + finalRecvAmount + ", rateExpirationTime=" + rateExpirationTime
				+ ", custTxnFee=" + custTxnFee + ", groupTxnFee=" + groupTxnFee + ", calculateCostId=" + calculateCostId
				+ ", refCode=" + refCode + ", backendChargesOn=" + backendChargesOn + ", txnRblPurpose=" + txnRblPurpose
				+ ", usdEquvSendAmt=" + usdEquvSendAmt + ", interimConversionRate=" + interimConversionRate
				+ ", authSignId=" + authSignId + ", branchId=" + branchId + ", swiftChargeType=" + swiftChargeType
				+ ", paymentDetails=" + paymentDetails + ", senderRoleId=" + senderRoleId + ", isItrReturnFile="
				+ isItrReturnFile + ", panAadharStatus=" + panAadharStatus + ", isViaKycRequired=" + isViaKycRequired
				+ ", recvCustomerType=" + recvCustomerType + ", deviceModel=" + deviceModel + ", companyID=" + companyID
				+ ", cashPickupPin=" + cashPickupPin + ", cashOnCard_CardNo=" + cashOnCard_CardNo + ", rmId=" + rmId
				+ "]";
	} 
	
	
}

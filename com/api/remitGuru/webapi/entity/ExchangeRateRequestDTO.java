package com.api.remitGuru.webapi.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ExchangeRateRequestDTO extends RemitAPIRequestDTO{

	private String sendCountryCode;
	private String sendCurrencyCode;
	private String sendModeCode;
	private String programCode;
	
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String recvModeCode;
	private String recvNickName;
	private String achAccId;
	
	private String amount;
	private String enteredAmtCurrency;
	
	private String promoCode;
	private String outwardFlag;
	private String pageName;
	private String loyaltyPoints;
	
	private String exRate;
	private String currentExRate;
	private String fee;
	private String extraPaisa;
	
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
	private String quoteId;
	private String processingPartner;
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
	
	private String entityId = null;
	private String branchId = null;
	private String agentId = null;
	
	private String backendChargesOn; 
	
	@JsonProperty("BackendChargeApplicable")
	private String backendChargeApplicable;
	private String backendChargesFlag;
	private String backendChargesCharge;
	
	private String txnPurposeId;
	private String txnPurposeDesc;
	private String txnSubPurposeId;
	private String txnSubPurposeDesc;
	
	private String sourceOfFunds;
	
	private String senderType;
	private String receiverType;
	
	private String isItrReturnFile;
	private String panAadharStatus;
	private String checkLRSLimit;
	
	private String swiftChargeType;
	private String recvCustomerType ;
	private String sendAgentCommDefFlag ;
	private String exRateMdIdentifier;
	
	@JsonProperty("AgencyUniqueIdenitierValue")
    private String agencyUniqueIdenitierValue;
	
	private String receiverBankID;
	 
	 
	public String getReceiverBankID() {
		return receiverBankID;
	}

	public void setReceiverBankID(String receiverBankID) {
		this.receiverBankID = receiverBankID;
	}

	public String getAgencyUniqueIdenitierValue() {
        return agencyUniqueIdenitierValue;
    }

    public void setAgencyUniqueIdenitierValue(String agencyUniqueIdenitierValue) {
        this.agencyUniqueIdenitierValue = agencyUniqueIdenitierValue;
    }

	public String getExRateMdIdentifier() {
		return exRateMdIdentifier;
	}

	public void setExRateMdIdentifier(String exRateMdIdentifier) {
		this.exRateMdIdentifier = exRateMdIdentifier;
	}

	public String getBackendChargeApplicable() {
		return backendChargeApplicable;
	}

	public void setBackendChargeApplicable(String backendChargeApplicable) {
		this.backendChargeApplicable = backendChargeApplicable;
	}

	public String getReceiverType() {
		return receiverType;
	}

	public void setReceiverType(String receiverType) {
		this.receiverType = receiverType;
	}

	public String getSendAgentCommDefFlag() {
		return sendAgentCommDefFlag;
	}

	public void setSendAgentCommDefFlag(String sendAgentCommDefFlag) {
		this.sendAgentCommDefFlag = sendAgentCommDefFlag;
	}

	public String getTxnPurposeId() {
		return txnPurposeId;
	}

	public void setTxnPurposeId(String txnPurposeId) {
		this.txnPurposeId = txnPurposeId;
	}

	public String getSourceOfFunds() {
		return sourceOfFunds;
	}

	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}

	public String getBackendChargesCharge() {
		return backendChargesCharge;
	}

	public void setBackendChargesCharge(String backendChargesCharge) {
		this.backendChargesCharge = backendChargesCharge;
	}

	public String getBackendChargesFlag() {
		return backendChargesFlag;
	}

	public void setBackendChargesFlag(String backendChargesFlag) {
		this.backendChargesFlag = backendChargesFlag;
	}

	public String getBackendChargesOn() {
		return backendChargesOn;
	}

	public void setBackendChargesOn(String backendChargesOn) {
		this.backendChargesOn = backendChargesOn;
	}

	public String getEntityId() {
		return entityId;
	}

	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}

	public String getBranchId() {
		return branchId;
	}

	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}

	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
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

	public String getSendModeCode() {
		return sendModeCode;
	}

	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	public String getRecvModeCode() {
		return recvModeCode;
	}

	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}

	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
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

	public String getPaymentMode1() {
		return paymentMode1;
	}

	public void setPaymentMode1(String paymentMode1) {
		this.paymentMode1 = paymentMode1;
	}

	public String getPaymentMode2() {
		return paymentMode2;
	}

	public void setPaymentMode2(String paymentMode2) {
		this.paymentMode2 = paymentMode2;
	}
	
	public String getPayModeTypeCharges1() {
		return payModeTypeCharges1;
	}

	public void setPayModeTypeCharges1(String payModeTypeCharges1) {
		this.payModeTypeCharges1 = payModeTypeCharges1;
	}

	public String getPayModeTypeCharges2() {
		return payModeTypeCharges2;
	}

	public void setPayModeTypeCharges2(String payModeTypeCharges2) {
		this.payModeTypeCharges2 = payModeTypeCharges2;
	}

	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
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
	
	public String getLoyaltyPoints() {
		return loyaltyPoints;
	}

	public void setLoyaltyPoints(String loyaltyPoints) {
		this.loyaltyPoints = loyaltyPoints;
	}

	public String getAchAccId() {
		return achAccId;
	}

	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	
	public String getExRate() {
		return exRate;
	}

	public void setExRate(String exRate) {
		this.exRate = exRate;
	}

	public String getFee() {
		return fee;
	}

	public void setFee(String fee) {
		this.fee = fee;
	}

	public String getExtraPaisa() {
		return extraPaisa;
	}

	public void setExtraPaisa(String extraPaisa) {
		this.extraPaisa = extraPaisa;
	}
	
	public String getCurrentExRate() {
		return currentExRate;
	}

	public void setCurrentExRate(String currentExRate) {
		this.currentExRate = currentExRate;
	}
	
	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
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

	public String getSenderType() {
		return senderType;
	}

	public void setSenderType(String senderType) {
		this.senderType = senderType;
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

	public String getCheckLRSLimit() {
		return checkLRSLimit;
	}

	public void setCheckLRSLimit(String checkLRSLimit) {
		this.checkLRSLimit = checkLRSLimit;
	}
	
	public String getSwiftChargeType() {
		return swiftChargeType;
	}

	public void setSwiftChargeType(String swiftChargeType) {
		this.swiftChargeType = swiftChargeType;
	}

	public String getRecvCustomerType() {
		return recvCustomerType;
	}

	public void setRecvCustomerType(String recvCustomerType) {
		this.recvCustomerType = recvCustomerType;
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

	@Override
	public String toString() {
		return "ExchangeRateRequestDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", sendModeCode=" + sendModeCode + ", programCode=" + programCode + ", recvCountryCode="
				+ recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", recvModeCode=" + recvModeCode
				+ ", recvNickName=" + recvNickName + ", achAccId=" + achAccId + ", amount=" + amount
				+ ", enteredAmtCurrency=" + enteredAmtCurrency + ", promoCode=" + promoCode + ", outwardFlag="
				+ outwardFlag + ", pageName=" + pageName + ", loyaltyPoints=" + loyaltyPoints + ", exRate=" + exRate
				+ ", currentExRate=" + currentExRate + ", fee=" + fee + ", extraPaisa=" + extraPaisa + ", paymentMode1="
				+ paymentMode1 + ", payModeTypeCharges1=" + payModeTypeCharges1 + ", paymentMode2=" + paymentMode2
				+ ", payModeTypeCharges2=" + payModeTypeCharges2 + ", paymentMode3=" + paymentMode3
				+ ", payModeTypeCharges3=" + payModeTypeCharges3 + ", paymentMode4=" + paymentMode4
				+ ", payModeTypeCharges4=" + payModeTypeCharges4 + ", paymentMode5=" + paymentMode5
				+ ", payModeTypeCharges5=" + payModeTypeCharges5 + ", quoteId=" + quoteId + ", processingPartner="
				+ processingPartner + ", payModeTypeAmount1=" + payModeTypeAmount1 + ", payModeTypeAmount2="
				+ payModeTypeAmount2 + ", payModeTypeAmount3=" + payModeTypeAmount3 + ", payModeTypeAmount4="
				+ payModeTypeAmount4 + ", payModeTypeAmount5=" + payModeTypeAmount5 + ", payModeTypeFee1="
				+ payModeTypeFee1 + ", payModeTypeFee2=" + payModeTypeFee2 + ", payModeTypeFee3=" + payModeTypeFee3
				+ ", payModeTypeFee4=" + payModeTypeFee4 + ", payModeTypeFee5=" + payModeTypeFee5 + ", entityId="
				+ entityId + ", branchId=" + branchId + ", agentId=" + agentId + ", backendChargesOn="
				+ backendChargesOn + ", BackendChargeApplicable=" + backendChargeApplicable + ", backendChargesFlag="
				+ backendChargesFlag + ", backendChargesCharge=" + backendChargesCharge + ", txnPurposeId="
				+ txnPurposeId + ", txnPurposeDesc=" + txnPurposeDesc + ", txnSubPurposeId=" + txnSubPurposeId
				+ ", txnSubPurposeDesc=" + txnSubPurposeDesc + ", sourceOfFunds=" + sourceOfFunds + ", senderType="
				+ senderType + ", receiverType=" + receiverType + ", isItrReturnFile=" + isItrReturnFile
				+ ", panAadharStatus=" + panAadharStatus + ", checkLRSLimit=" + checkLRSLimit + ", swiftChargeType="
				+ swiftChargeType + ", recvCustomerType=" + recvCustomerType + ", sendAgentCommDefFlag="
				+ sendAgentCommDefFlag + ", exRateMdIdentifier=" + exRateMdIdentifier + ", AgencyUniqueIdenitierValue="
				+ agencyUniqueIdenitierValue  + ", receiverBankID=" + receiverBankID
				+ "]";
	}
 
	 
}

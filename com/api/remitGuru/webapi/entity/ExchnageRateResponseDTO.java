package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class ExchnageRateResponseDTO extends RemitAPIResponseDTO {

	private String sendCountryCode;
	private String sendCurrencyCode;
	private String sendModeCode;
	
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String programCode;
	
	private String sendAmount;
	private String sendAmountText;
	private String sendAmountOnFinalRate;

	private String exRate;
	private String exRateWithPromo;
	private String displayExRate;
	private String prefExRate;
	
	private String fee;
	private String feeWithPromo;
	private String custTxnFee;
	private String groupTxnFee;
	
	private String feeTax;
	private String feeTaxWithoutPromo;
	private String feeTaxPercentage;
	private String feeType;
	private String serviceTax;
	private String serviceCharge;
	private String receiveFee="0";
	private String receiveFeeTax="0";
	
	private String disclosureText;
	
	private String extraCharges;
	private String extraChargesType;
	
	private String eduCessfeeTax = "0";
	private String eduCessfeeTaxPercentage = "";
	
	private String hiEduCessfeeTax = "0";
	private String hiEduCessfeeTaxPercentage = "";
	
	private String paymodeFee1;
	private String paymodeFee2;

	private String promoCode;
	private String promoExtraAmount;
	private String benefitValue;
	private String promoValue;
	private String prefExValue;
	private String promoValueWithDesc;

	private String recvAmount;
	private String promoRecvAmount;
	private String recvAmountText;

	private String expectedDelivery;
	private String expectedDeliveryDate;
	private String expectedDeliveryDateTZ;
	private String paymentCutOffTimeTZ;

	private String loyaltyCategory;
	private String loyaltyRank;
	private String totalEarnPoints;
	private String totalPointsBalance;
	private String loyaltyCurrencyWorth;
	
	private String totalFee;
	private String riskLimitCompatible;
	private String outwardTxnFlag;
	private String enteredAmount;
	private String netRecvAmount;
	private String benefit;
	private String sendAmtbenefit;
	private String feeBenefit;
	private String amountPayable;
	private String enteredAmtCurrency;
	private String initiateDate;
	private String initiateDateTz;

	private ArrayList<?> backendCharges;
	private String hasNext;
	private String isComplianceApplicable;
	
	private String backendChargesOn;
	private String backendChargesFlag;
	private String backendChargesCharge;
	private String backendChargescal;
	private String enteredAmtInUsd;
	private String interimConversionRate;
	private String feeTaxApplicableOn;
	private String feeTaxFlat;
	private String tcsAmount;
	private String gstAmount;
	private String isDocumentRequired;
	private String displayCapping;
	private String maxSendAmountPromo;
	private String totalCapping;
	private String totalFeeCapping;
	private String cappingCurrency;
	private String finalCalcExRate;
	private String cashPickupPin;
	private String exRateToken;
	private String exchangeRateQuoteExpiryTime;
	
	//for OEQ
	private String tcsUtilisedAmountINR;
	private String tcsAmountINR;
	private String tcsUtilisedAmountUSD;
	private String lrsUtilisedAmountUSD;
	private String tcsRate;
	private String processingPartner;
	
	public String getTcsRate() {
		return tcsRate;
	}
	public void setTcsRate(String tcsRate) {
		this.tcsRate = tcsRate;
	}
	public String getTcsUtilisedAmountINR() {
		return tcsUtilisedAmountINR;
	}
	public void setTcsUtilisedAmountINR(String tcsUtilisedAmountINR) {
		this.tcsUtilisedAmountINR = tcsUtilisedAmountINR;
	}
	public String getTcsAmountINR() {
		return tcsAmountINR;
	}
	public void setTcsAmountINR(String tcsAmountINR) {
		this.tcsAmountINR = tcsAmountINR;
	}
	public String getTcsUtilisedAmountUSD() {
		return tcsUtilisedAmountUSD;
	}
	public void setTcsUtilisedAmountUSD(String tcsUtilisedAmountUSD) {
		this.tcsUtilisedAmountUSD = tcsUtilisedAmountUSD;
	}
	public String getLrsUtilisedAmountUSD() {
		return lrsUtilisedAmountUSD;
	}
	public void setLrsUtilisedAmountUSD(String lrsUtilisedAmountUSD) {
		this.lrsUtilisedAmountUSD = lrsUtilisedAmountUSD;
	}
	public String getExchangeRateQuoteExpiryTime() {
		return exchangeRateQuoteExpiryTime;
	}
	public void setExchangeRateQuoteExpiryTime(String exchangeRateQuoteExpiryTime) {
		this.exchangeRateQuoteExpiryTime = exchangeRateQuoteExpiryTime;
	}
	public String getCashPickupPin() {
		return cashPickupPin;
	}
	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}
	public String getFeeTaxFlat() {
		return feeTaxFlat;
	}
	public void setFeeTaxFlat(String feeTaxFlat) {
		this.feeTaxFlat = feeTaxFlat;
	}
	public String getFeeTaxApplicableOn() {
		return feeTaxApplicableOn;
	}
	public void setFeeTaxApplicableOn(String feeTaxApplicableOn) {
		this.feeTaxApplicableOn = feeTaxApplicableOn;
	}
	public String getInterimConversionRate() {
		return interimConversionRate;
	}
	public void setInterimConversionRate(String interimConversionRate) {
		this.interimConversionRate = interimConversionRate;
	}
	public String getEnteredAmtInUsd() {
		return enteredAmtInUsd;
	}
	public void setEnteredAmtInUsd(String enteredAmtInUsd) {
		this.enteredAmtInUsd = enteredAmtInUsd;
	}
	public String getBackendChargescal() {
		return backendChargescal;
	}
	public void setBackendChargescal(String backendChargescal) {
		this.backendChargescal = backendChargescal;
	}
	public String getBackendChargesOn() {
		return backendChargesOn;
	}
	public void setBackendChargesOn(String backendChargesOn) {
		this.backendChargesOn = backendChargesOn;
	}
	public String getBackendChargesFlag() {
		return backendChargesFlag;
	}
	public void setBackendChargesFlag(String backendChargesFlag) {
		this.backendChargesFlag = backendChargesFlag;
	}
	public String getBackendChargesCharge() {
		return backendChargesCharge;
	}
	public void setBackendChargesCharge(String backendChargesCharge) {
		this.backendChargesCharge = backendChargesCharge;
	}
	//for REX apis 
	private String rexExchangeRate;
	
	public String getRexExchangeRate() {
		return rexExchangeRate;
	}
	public void setRexExchangeRate(String rexExchangeRate) {
		this.rexExchangeRate = rexExchangeRate;
	}

	public String getIsComplianceApplicable() {
		return isComplianceApplicable;
	}
	public void setIsComplianceApplicable(String isComplianceApplicable) {
		this.isComplianceApplicable = isComplianceApplicable;
	}
	public ArrayList<?> getBackendCharges() {
		return backendCharges;
	}
	public void setBackendCharges(ArrayList<?> backendCharges) {
		this.backendCharges = backendCharges;
	}
	public String getHasNext() {
		return hasNext;
	}
	public void setHasNext(String hasNext) {
		this.hasNext = hasNext;
	}
	public String getInitiateDate() {
		return initiateDate;
	}
	public void setInitiateDate(String initiateDate) {
		this.initiateDate = initiateDate;
	}	
	public String getInitiateDateTz() {
		return initiateDateTz;
	}
	public void setInitiateDateTz(String initiateDateTz) {
		this.initiateDateTz = initiateDateTz;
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
	public String getProgramCode() {
		return programCode;
	}
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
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
	public String getExRate() {
		return exRate;
	}
	public void setExRate(String exRate) {
		this.exRate = exRate;
	}
	public String getExRateWithPromo() {
		return exRateWithPromo;
	}
	public void setExRateWithPromo(String exRateWithPromo) {
		this.exRateWithPromo = exRateWithPromo;
	}
	public String getDisplayExRate() {
		return displayExRate;
	}
	public void setDisplayExRate(String displayExRate) {
		this.displayExRate = displayExRate;
	}
	public String getFee() {
		return fee;
	}
	public void setFee(String fee) {
		this.fee = fee;
	}
	public String getFeeWithPromo() {
		return feeWithPromo;
	}
	public void setFeeWithPromo(String feeWithPromo) {
		this.feeWithPromo = feeWithPromo;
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
	public String getFeeTax() {
		return feeTax;
	}
	public void setFeeTax(String feeTax) {
		this.feeTax = feeTax;
	}
	public String getServiceTax() {
		return serviceTax;
	}
	public void setServiceTax(String serviceTax) {
		this.serviceTax = serviceTax;
	}
	public String getServiceCharge() {
		return serviceCharge;
	}
	public void setServiceCharge(String serviceCharge) {
		this.serviceCharge = serviceCharge;
	}
	public String getExtraCharges() {
		return extraCharges;
	}
	public void setExtraCharges(String extraCharges) {
		this.extraCharges = extraCharges;
	}
	public String getExtraChargesType() {
		return extraChargesType;
	}
	public void setExtraChargesType(String extraChargesType) {
		this.extraChargesType = extraChargesType;
	}
	public String getPaymodeFee1() {
		return paymodeFee1;
	}
	public void setPaymodeFee1(String paymodeFee1) {
		this.paymodeFee1 = paymodeFee1;
	}
	public String getPaymodeFee2() {
		return paymodeFee2;
	}
	public void setPaymodeFee2(String paymodeFee2) {
		this.paymodeFee2 = paymodeFee2;
	}
	public String getPromoCode() {
		return promoCode;
	}
	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}
	public String getPromoExtraAmount() {
		return promoExtraAmount;
	}
	public void setPromoExtraAmount(String promoExtraAmount) {
		this.promoExtraAmount = promoExtraAmount;
	}
	public String getBenefitValue() {
		return benefitValue;
	}
	public void setBenefitValue(String benefitValue) {
		this.benefitValue = benefitValue;
	}
	public String getPromoValue() {
		return promoValue;
	}
	public void setPromoValue(String promoValue) {
		this.promoValue = promoValue;
	}
	public String getPromoValueWithDesc() {
		return promoValueWithDesc;
	}
	
	public String getPrefExValue() {
		return prefExValue;
	}
	public void setPrefExValue(String prefExValue) {
		this.prefExValue = prefExValue;
	}
	public void setPromoValueWithDesc(String promoValueWithDesc) {
		this.promoValueWithDesc = promoValueWithDesc;
	}
	public String getRecvAmount() {
		return recvAmount;
	}
	public void setRecvAmount(String recvAmount) {
		this.recvAmount = recvAmount;
	}
	public String getPromoRecvAmount() {
		return promoRecvAmount;
	}
	public void setPromoRecvAmount(String promoRecvAmount) {
		this.promoRecvAmount = promoRecvAmount;
	}
	public String getRecvAmountText() {
		return recvAmountText;
	}
	public void setRecvAmountText(String recvAmountText) {
		this.recvAmountText = recvAmountText;
	}
	public String getExpectedDelivery() {
		return expectedDelivery;
	}
	public void setExpectedDelivery(String expectedDelivery) {
		this.expectedDelivery = expectedDelivery;
	}
	public String getExpectedDeliveryDate() {
		return expectedDeliveryDate;
	}
	public void setExpectedDeliveryDate(String expectedDeliveryDate) {
		this.expectedDeliveryDate = expectedDeliveryDate;
	}	
	public String getExpectedDeliveryDateTZ() {
		return expectedDeliveryDateTZ;
	}
	public void setExpectedDeliveryDateTZ(String expectedDeliveryDateTZ) {
		this.expectedDeliveryDateTZ = expectedDeliveryDateTZ;
	}	
	public String getPaymentCutOffTimeTZ() {
		return paymentCutOffTimeTZ;
	}
	public void setPaymentCutOffTimeTZ(String paymentCutOffTimeTZ) {
		this.paymentCutOffTimeTZ = paymentCutOffTimeTZ;
	}
	public String getLoyaltyCategory() {
		return loyaltyCategory;
	}
	public void setLoyaltyCategory(String loyaltyCategory) {
		this.loyaltyCategory = loyaltyCategory;
	}
	public String getLoyaltyRank() {
		return loyaltyRank;
	}
	public void setLoyaltyRank(String loyaltyRank) {
		this.loyaltyRank = loyaltyRank;
	}
	public String getTotalEarnPoints() {
		return totalEarnPoints;
	}
	public void setTotalEarnPoints(String totalEarnPoints) {
		this.totalEarnPoints = totalEarnPoints;
	}
	public String getTotalPointsBalance() {
		return totalPointsBalance;
	}
	public void setTotalPointsBalance(String totalPointsBalance) {
		this.totalPointsBalance = totalPointsBalance;
	}
	public String getLoyaltyCurrencyWorth() {
		return loyaltyCurrencyWorth;
	}
	public void setLoyaltyCurrencyWorth(String loyaltyCurrencyWorth) {
		this.loyaltyCurrencyWorth = loyaltyCurrencyWorth;
	}
	public String getTotalFee() {
		return totalFee;
	}
	public void setTotalFee(String totalFee) {
		this.totalFee = totalFee;
	}
	public String getRiskLimitCompatible() {
		return riskLimitCompatible;
	}
	public void setRiskLimitCompatible(String riskLimitCompatible) {
		this.riskLimitCompatible = riskLimitCompatible;
	}
	public String getOutwardTxnFlag() {
		return outwardTxnFlag;
	}
	public void setOutwardTxnFlag(String outwardTxnFlag) {
		this.outwardTxnFlag = outwardTxnFlag;
	}
	public String getEnteredAmount() {
		return enteredAmount;
	}
	public void setEnteredAmount(String enteredAmount) {
		this.enteredAmount = enteredAmount;
	}
	
	public String getExRateToken() {
		return exRateToken;
	}
	public void setExRateToken(String exRateToken) {
		this.exRateToken = exRateToken;
	}
	public String getNetRecvAmount() {
		return netRecvAmount;
	}
	public void setNetRecvAmount(String netRecvAmount) {
		this.netRecvAmount = netRecvAmount;
	}
	public String getBenefit() {
		return benefit;
	}
	public void setBenefit(String benefit) {
		this.benefit = benefit;
	}
	public String getAmountPayable() {
		return amountPayable;
	}
	public void setAmountPayable(String amountPayable) {
		this.amountPayable = amountPayable;
	}
	public String getFeeType() {
		return feeType;
	}
	public void setFeeType(String feeType) {
		this.feeType = feeType;
	}
	public String getFeeBenefit() {
		return feeBenefit;
	}
	public void setFeeBenefit(String feeBenefit) {
		this.feeBenefit = feeBenefit;
	}
	public String getEnteredAmtCurrency() {
		return enteredAmtCurrency;
	}
	public void setEnteredAmtCurrency(String enteredAmtCurrency) {
		this.enteredAmtCurrency = enteredAmtCurrency;
	}
	public String getPrefExRate() {
		return prefExRate;
	}
	public void setPrefExRate(String prefExRate) {
		this.prefExRate = prefExRate;
	}
	public String getSendAmountOnFinalRate() {
		return sendAmountOnFinalRate;
	}
	public void setSendAmountOnFinalRate(String sendAmountOnFinalRate) {
		this.sendAmountOnFinalRate = sendAmountOnFinalRate;
	}
	public String getFeeTaxPercentage() {
		return feeTaxPercentage;
	}
	public void setFeeTaxPercentage(String feeTaxPercentage) {
		this.feeTaxPercentage = feeTaxPercentage;
	}
	
	public String getSendAmtbenefit() {
		return sendAmtbenefit;
	}
	public void setSendAmtbenefit(String sendAmtbenefit) {
		this.sendAmtbenefit = sendAmtbenefit;
	}
	
		
	public String getEduCessfeeTax() {
		return eduCessfeeTax;
	}
	public void setEduCessfeeTax(String eduCessfeeTax) {
		this.eduCessfeeTax = eduCessfeeTax;
	}
	public String getEduCessfeeTaxPercentage() {
		return eduCessfeeTaxPercentage;
	}
	public void setEduCessfeeTaxPercentage(String eduCessfeeTaxPercentage) {
		this.eduCessfeeTaxPercentage = eduCessfeeTaxPercentage;
	}
	public String getHiEduCessfeeTax() {
		return hiEduCessfeeTax;
	}
	public void setHiEduCessfeeTax(String hiEduCessfeeTax) {
		this.hiEduCessfeeTax = hiEduCessfeeTax;
	}
	public String getHiEduCessfeeTaxPercentage() {
		return hiEduCessfeeTaxPercentage;
	}
	public void setHiEduCessfeeTaxPercentage(String hiEduCessfeeTaxPercentage) {
		this.hiEduCessfeeTaxPercentage = hiEduCessfeeTaxPercentage;
	}
	public String getTcsAmount() {
		return tcsAmount;
	}
	public void setTcsAmount(String tcsAmount) {
		this.tcsAmount = tcsAmount;
	}
	public String getGstAmount() {
		return gstAmount;
	}
	public void setGstAmount(String gstAmount) {
		this.gstAmount = gstAmount;
	}
	
	public String getReceiveFee() {
		return receiveFee;
	}
	public void setReceiveFee(String receiveFee) {
		this.receiveFee = receiveFee;
	}
	public String getReceiveFeeTax() {
		return receiveFeeTax;
	}
	public void setReceiveFeeTax(String receiveFeeTax) {
		this.receiveFeeTax = receiveFeeTax;
	}
	
	public String getDisclosureText() {
		return disclosureText;
	}
	public void setDisclosureText(String disclosureText) {
		this.disclosureText = disclosureText;
	}
	
	public String getIsDocumentRequired() {
		return isDocumentRequired;
	}
	public void setIsDocumentRequired(String isDocumentRequired) {
		this.isDocumentRequired = isDocumentRequired;
	}
	public String getDisplayCapping() {
		return displayCapping;
	}
	public void setDisplayCapping(String displayCapping) {
		this.displayCapping = displayCapping;
	}
	public String getMaxSendAmountPromo() {
		return maxSendAmountPromo;
	}
	public void setMaxSendAmountPromo(String maxSendAmountPromo) {
		this.maxSendAmountPromo = maxSendAmountPromo;
	}
	public String getTotalCapping() {
		return totalCapping;
	}
	public void setTotalCapping(String totalCapping) {
		this.totalCapping = totalCapping;
	}
	public String getCappingCurrency() {
		return cappingCurrency;
	}
	public void setCappingCurrency(String cappingCurrency) {
		this.cappingCurrency = cappingCurrency;
	}
	public String getFinalCalcExRate() {
		return finalCalcExRate;
	}
	public void setFinalCalcExRate(String finalCalcExRate) {
		this.finalCalcExRate = finalCalcExRate;
	}
	public String getTotalFeeCapping() {
		return totalFeeCapping;
	}
	public void setTotalFeeCapping(String totalFeeCapping) {
		this.totalFeeCapping = totalFeeCapping;
	}
	public String getFeeTaxWithoutPromo() {
		return feeTaxWithoutPromo;
	}
	public void setFeeTaxWithoutPromo(String feeTaxWithoutPromo) {
		this.feeTaxWithoutPromo = feeTaxWithoutPromo;
	}
	public String getProcessingPartner() {
		return processingPartner;
	}
	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}
	
	@Override
	public String toString() {
		return "ExchnageRateResponseDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", sendModeCode=" + sendModeCode + ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode="
				+ recvCurrencyCode + ", programCode=" + programCode + ", sendAmount=" + sendAmount + ", sendAmountText="
				+ sendAmountText + ", sendAmountOnFinalRate=" + sendAmountOnFinalRate + ", exRate=" + exRate
				+ ", exRateWithPromo=" + exRateWithPromo + ", displayExRate=" + displayExRate + ", prefExRate="
				+ prefExRate + ", fee=" + fee + ", feeWithPromo=" + feeWithPromo + ", custTxnFee=" + custTxnFee
				+ ", groupTxnFee=" + groupTxnFee + ", feeTax=" + feeTax + ", feeTaxWithoutPromo=" + feeTaxWithoutPromo
				+ ", feeTaxPercentage=" + feeTaxPercentage + ", feeType=" + feeType + ", serviceTax=" + serviceTax
				+ ", serviceCharge=" + serviceCharge + ", receiveFee=" + receiveFee + ", receiveFeeTax=" + receiveFeeTax
				+ ", disclosureText=" + disclosureText + ", extraCharges=" + extraCharges + ", extraChargesType="
				+ extraChargesType + ", eduCessfeeTax=" + eduCessfeeTax + ", eduCessfeeTaxPercentage="
				+ eduCessfeeTaxPercentage + ", hiEduCessfeeTax=" + hiEduCessfeeTax + ", hiEduCessfeeTaxPercentage="
				+ hiEduCessfeeTaxPercentage + ", paymodeFee1=" + paymodeFee1 + ", paymodeFee2=" + paymodeFee2
				+ ", promoCode=" + promoCode + ", promoExtraAmount=" + promoExtraAmount + ", benefitValue="
				+ benefitValue + ", promoValue=" + promoValue + ", prefExValue=" + prefExValue + ", promoValueWithDesc="
				+ promoValueWithDesc + ", recvAmount=" + recvAmount + ", promoRecvAmount=" + promoRecvAmount
				+ ", recvAmountText=" + recvAmountText + ", expectedDelivery=" + expectedDelivery
				+ ", expectedDeliveryDate=" + expectedDeliveryDate + ", expectedDeliveryDateTZ="
				+ expectedDeliveryDateTZ + ", paymentCutOffTimeTZ=" + paymentCutOffTimeTZ + ", loyaltyCategory="
				+ loyaltyCategory + ", loyaltyRank=" + loyaltyRank + ", totalEarnPoints=" + totalEarnPoints
				+ ", totalPointsBalance=" + totalPointsBalance + ", loyaltyCurrencyWorth=" + loyaltyCurrencyWorth
				+ ", totalFee=" + totalFee + ", riskLimitCompatible=" + riskLimitCompatible + ", outwardTxnFlag="
				+ outwardTxnFlag + ", enteredAmount=" + enteredAmount + ", netRecvAmount=" + netRecvAmount
				+ ", benefit=" + benefit + ", sendAmtbenefit=" + sendAmtbenefit + ", feeBenefit=" + feeBenefit
				+ ", amountPayable=" + amountPayable + ", enteredAmtCurrency=" + enteredAmtCurrency + ", initiateDate="
				+ initiateDate + ", initiateDateTz=" + initiateDateTz + ", backendCharges=" + backendCharges
				+ ", hasNext=" + hasNext + ", isComplianceApplicable=" + isComplianceApplicable + ", backendChargesOn="
				+ backendChargesOn + ", backendChargesFlag=" + backendChargesFlag + ", backendChargesCharge="
				+ backendChargesCharge + ", backendChargescal=" + backendChargescal + ", enteredAmtInUsd="
				+ enteredAmtInUsd + ", interimConversionRate=" + interimConversionRate + ", feeTaxApplicableOn="
				+ feeTaxApplicableOn + ", feeTaxFlat=" + feeTaxFlat + ", tcsAmount=" + tcsAmount + ", gstAmount="
				+ gstAmount + ", isDocumentRequired=" + isDocumentRequired + ", displayCapping=" + displayCapping
				+ ", maxSendAmountPromo=" + maxSendAmountPromo + ", totalCapping=" + totalCapping + ", totalFeeCapping="
				+ totalFeeCapping + ", cappingCurrency=" + cappingCurrency + ", finalCalcExRate=" + finalCalcExRate
				+ ", cashPickupPin=" + cashPickupPin + ", exRateToken=" + exRateToken + ", exchangeRateQuoteExpiryTime="
				+ exchangeRateQuoteExpiryTime + ", tcsUtilisedAmountINR=" + tcsUtilisedAmountINR + ", tcsAmountINR="
				+ tcsAmountINR + ", tcsUtilisedAmountUSD=" + tcsUtilisedAmountUSD + ", lrsUtilisedAmountUSD="
				+ lrsUtilisedAmountUSD + ", tcsRate=" + tcsRate + ", processingPartner=" + processingPartner
				+ ", rexExchangeRate=" + rexExchangeRate + "]";
	}
}

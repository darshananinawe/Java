package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class SaveMTTransactionDTO {
	
	@Mandatory(message = "localAmount is mandatory field")
    String localAmount;
	//@Mandatory(message = "remittance is mandatory field")
    String remittance;
	@Mandatory(message = "deliveryType is mandatory field")
    String deliveryType;
	@Mandatory(message = "isPartnerBank is mandatory field")
    String isPartnerBank;
	
    String disbursementMode;
	@Mandatory(message = "tranType is mandatory field")
    String tranType;
	@Mandatory(message = "rate is mandatory field")
    String rate;
	@Mandatory(message = "commission is mandatory field")
    String commission;
	@Mandatory(message = "fxAmount is mandatory field")
    String fxAmount;
	@Mandatory(message = "totalSettlementAmount is mandatory field")
    String totalSettlementAmount;
	@Mandatory(message = "amountAfterVAT is mandatory field")
    String amountAfterVAT;
	@Mandatory(message = "amountBeforeVAT is mandatory field")
    String amountBeforeVAT;
	@Mandatory(message = "otherFees is mandatory field")
    String otherFees;
	@Mandatory(message = "serviceTax is mandatory field")
    String serviceTax;
	@Mandatory(message = "subsidyAmount is mandatory field")
    String subsidyAmount;
	@Mandatory(message = "vatAmount is mandatory field")
    String vatAmount;
	@Mandatory(message = "vatPercentage is mandatory field")
	String vatPercentage;
	String applyReferralPoints;
    String referralDiscountValue;
	String redeemPoint;
    String corrBankCode;
    String corrBankName;
    String corrBankBranchCode;
    String corrBankBranchName;
	
	@Mandatory(message = "exRateToken is mandatory field")
	String exRateToken;
	
	String typeOfQuote;
	
    BeneListDTO beneList;
	
    purposeDTO purpose;
    
    SourceFundDTO fundSource;
	
    BranchSenderCountryDTO sendCountry;
	
    BenefitRecvCountryDTO recvCountry;
	
    AgentDTO agent;
	
    AgentLocationDTO agentLocation;
    
	public String getLocalAmount() {
		return localAmount;
	}
	public void setLocalAmount(String localAmount) {
		this.localAmount = localAmount;
	}
	public String getRemittance() {
		return remittance;
	}
	public void setRemittance(String remittance) {
		this.remittance = remittance;
	}
	public String getDeliveryType() {
		return deliveryType;
	}
	public void setDeliveryType(String deliveryType) {
		this.deliveryType = deliveryType;
	}
	public String getIsPartnerBank() {
		return isPartnerBank;
	}
	public void setIsPartnerBank(String isPartnerBank) {
		this.isPartnerBank = isPartnerBank;
	}
	public String getDisbursementMode() {
		return disbursementMode;
	}
	public void setDisbursementMode(String disbursementMode) {
		this.disbursementMode = disbursementMode;
	}
	public String getTranType() {
		return tranType;
	}
	public void setTranType(String tranType) {
		this.tranType = tranType;
	}
	public String getRate() {
		return rate;
	}
	public void setRate(String rate) {
		this.rate = rate;
	}
	public String getCommission() {
		return commission;
	}
	public void setCommission(String commission) {
		this.commission = commission;
	}
	public String getFxAmount() {
		return fxAmount;
	}
	public void setFxAmount(String fxAmount) {
		this.fxAmount = fxAmount;
	}
	public String getTotalSettlementAmount() {
		return totalSettlementAmount;
	}
	public void setTotalSettlementAmount(String totalSettlementAmount) {
		this.totalSettlementAmount = totalSettlementAmount;
	}
	public String getAmountAfterVAT() {
		return amountAfterVAT;
	}
	public void setAmountAfterVAT(String amountAfterVAT) {
		this.amountAfterVAT = amountAfterVAT;
	}
	public String getAmountBeforeVAT() {
		return amountBeforeVAT;
	}
	public void setAmountBeforeVAT(String amountBeforeVAT) {
		this.amountBeforeVAT = amountBeforeVAT;
	}
	public String getOtherFees() {
		return otherFees;
	}
	public void setOtherFees(String otherFees) {
		this.otherFees = otherFees;
	}
	public String getServiceTax() {
		return serviceTax;
	}
	public void setServiceTax(String serviceTax) {
		this.serviceTax = serviceTax;
	}
	public String getSubsidyAmount() {
		return subsidyAmount;
	}
	public void setSubsidyAmount(String subsidyAmount) {
		this.subsidyAmount = subsidyAmount;
	}
	public String getVatAmount() {
		return vatAmount;
	}
	public void setVatAmount(String vatAmount) {
		this.vatAmount = vatAmount;
	}
	public String getVatPercentage() {
		return vatPercentage;
	}
	public void setVatPercentage(String vatPercentage) {
		this.vatPercentage = vatPercentage;
	}
	public String getApplyReferralPoints() {
		return applyReferralPoints;
	}
	public void setApplyReferralPoints(String applyReferralPoints) {
		this.applyReferralPoints = applyReferralPoints;
	}
	public String getReferralDiscountValue() {
		return referralDiscountValue;
	}
	public void setReferralDiscountValue(String referralDiscountValue) {
		this.referralDiscountValue = referralDiscountValue;
	}
	public String getRedeemPoint() {
		return redeemPoint;
	}
	public void setRedeemPoint(String redeemPoint) {
		this.redeemPoint = redeemPoint;
	}
	public String getCorrBankCode() {
		return corrBankCode;
	}
	public void setCorrBankCode(String corrBankCode) {
		this.corrBankCode = corrBankCode;
	}
	public String getCorrBankName() {
		return corrBankName;
	}
	public void setCorrBankName(String corrBankName) {
		this.corrBankName = corrBankName;
	}
	public String getCorrBankBranchCode() {
		return corrBankBranchCode;
	}
	public void setCorrBankBranchCode(String corrBankBranchCode) {
		this.corrBankBranchCode = corrBankBranchCode;
	}
	public String getCorrBankBranchName() {
		return corrBankBranchName;
	}
	public void setCorrBankBranchName(String corrBankBranchName) {
		this.corrBankBranchName = corrBankBranchName;
	}
	public BeneListDTO getBeneList() {
		return beneList;
	}
	public void setBeneList(BeneListDTO beneList) {
		this.beneList = beneList;
	}
	public purposeDTO getPurpose() {
		return purpose;
	}
	public void setPurpose(purposeDTO purpose) {
		this.purpose = purpose;
	}
	public SourceFundDTO getFundSource() {
		return fundSource;
	}
	public void setFundSource(SourceFundDTO fundSource) {
		this.fundSource = fundSource;
	}
	public BranchSenderCountryDTO getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(BranchSenderCountryDTO sendCountry) {
		this.sendCountry = sendCountry;
	}
	public BenefitRecvCountryDTO getRecvCountry() {
		return recvCountry;
	}
	public void setRecvCountry(BenefitRecvCountryDTO recvCountry) {
		this.recvCountry = recvCountry;
	}
	public AgentDTO getAgent() {
		return agent;
	}
	public void setAgent(AgentDTO agent) {
		this.agent = agent;
	}
	public AgentLocationDTO getAgentLocation() {
		return agentLocation;
	}
	public void setAgentLocation(AgentLocationDTO agentLocation) {
		this.agentLocation = agentLocation;
	}
	public String getExRateToken() {
		return exRateToken;
	}
	public void setExRateToken(String exRateToken) {
		this.exRateToken = exRateToken;
	}
	public String getTypeOfQuote() {
		return typeOfQuote;
	}
	public void setTypeOfQuote(String typeOfQuote) {
		this.typeOfQuote = typeOfQuote;
	}
	
	@Override
	public String toString() {
		return "SaveMTTransactionDTO [localAmount=" + localAmount + ", remittance=" + remittance + ", deliveryType="
				+ deliveryType + ", isPartnerBank=" + isPartnerBank + ", disbursementMode=" + disbursementMode
				+ ", tranType=" + tranType + ", rate=" + rate + ", commission=" + commission + ", fxAmount=" + fxAmount
				+ ", totalSettlementAmount=" + totalSettlementAmount + ", amountAfterVAT=" + amountAfterVAT
				+ ", amountBeforeVAT=" + amountBeforeVAT + ", otherFees=" + otherFees + ", serviceTax=" + serviceTax
				+ ", subsidyAmount=" + subsidyAmount + ", vatAmount=" + vatAmount + ", vatPercentage=" + vatPercentage
				+ ", applyReferralPoints=" + applyReferralPoints + ", referralDiscountValue=" + referralDiscountValue
				+ ", redeemPoint=" + redeemPoint + ", corrBankCode=" + corrBankCode + ", corrBankName=" + corrBankName
				+ ", corrBankBranchCode=" + corrBankBranchCode + ", corrBankBranchName=" + corrBankBranchName
				+ ", exRateToken=" + exRateToken + ", typeOfQuote=" + typeOfQuote + ", beneList=" + beneList
				+ ", purpose=" + purpose + ", fundSource=" + fundSource + ", sendCountry=" + sendCountry
				+ ", recvCountry=" + recvCountry + ", agent=" + agent + ", agentLocation=" + agentLocation + "]";
	}
	
	
	

}

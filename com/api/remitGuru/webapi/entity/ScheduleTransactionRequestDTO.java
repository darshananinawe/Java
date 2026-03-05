package com.api.remitGuru.webapi.entity;

public class ScheduleTransactionRequestDTO extends RemitAPIRequestDTO {
	
	private String frequency;
	private String recvNickName;
	private String sendAccId;
	private String amount;
	private String startDate;
	private String endDate;
	private String noOfTransactions;
	private String methodType;
	private String transferType;
	private String personalMsg;
	private String sendCountryCode;
	private String sendCountryCurrency;
	private String recvCountryCode;
	private String recvCountryCurrency;
	private String achAccId;
	private String promoCode;
	private String exchangeRate;
	private String premiumCharge;
	private String sendModeCode;
	private String programCode;
	private String recvModeCode;
	private String enteredAmtCurrency;
	private String paymentMode1;
	private String paymentMode2;
	private String txnPurposeId;
	private String txnPurposeDesc;
	private String txnSubPurposeId;
	private String txnSubPurposeDesc;
	private String txnType;
	private String outwardFlag;
	private String corrBankId;
	private String rateBlockFlag;
	private String exRateToken;
	private String sourceOfFunds;
	
	public String getSourceOfFunds() {
		return sourceOfFunds;
	}
	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}
	public String getRecvModeCode() {
		return recvModeCode;
	}
	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}
	public String getEnteredAmtCurrency() {
		return enteredAmtCurrency;
	}
	public void setEnteredAmtCurrency(String enteredAmtCurrency) {
		this.enteredAmtCurrency = enteredAmtCurrency;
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
	public String getOutwardFlag() {
		return outwardFlag;
	}
	public void setOutwardFlag(String outwardFlag) {
		this.outwardFlag = outwardFlag;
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
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	public String getPromoCode() {
		return promoCode;
	}
	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}
	public String getExchangeRate() {
		return exchangeRate;
	}
	public void setExchangeRate(String exchangeRate) {
		this.exchangeRate = exchangeRate;
	}
	public String getPremiumCharge() {
		return premiumCharge;
	}
	public void setPremiumCharge(String premiumCharge) {
		this.premiumCharge = premiumCharge;
	}
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getSendCountryCurrency() {
		return sendCountryCurrency;
	}
	public void setSendCountryCurrency(String sendCountryCurrency) {
		this.sendCountryCurrency = sendCountryCurrency;
	}
	public String getRecvCountryCode() {
		return recvCountryCode;
	}
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	public String getRecvCountryCurrency() {
		return recvCountryCurrency;
	}
	public void setRecvCountryCurrency(String recvCountryCurrency) {
		this.recvCountryCurrency = recvCountryCurrency;
	}
	public String getSendAccId() {
		return sendAccId;
	}
	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}
	public String getFrequency() {
		return frequency;
	}
	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}
	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getStartDate() {
		return startDate;
	}
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}
	public String getPersonalMsg() {
		return personalMsg;
	}
	public void setPersonalMsg(String personalMsg) {
		this.personalMsg = personalMsg;
	}
	
	public String getRateBlockFlag() {
		return rateBlockFlag;
	}
	public void setRateBlockFlag(String rateBlockFlag) {
		this.rateBlockFlag = rateBlockFlag;
	}
	
	public String getEndDate() {
		return endDate;
	}
	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}
	public String getNoOfTransactions() {
		return noOfTransactions;
	}
	public void setNoOfTransactions(String noOfTransactions) {
		this.noOfTransactions = noOfTransactions;
	}
	public String getMethodType() {
		return methodType;
	}
	public void setMethodType(String methodType) {
		this.methodType = methodType;
	}
	public String getTransferType() {
		return transferType;
	}
	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}
	@Override
	public String toString() {
		return "ScheduleTransactionRequestDTO [frequency=" + frequency + ", recvNickName=" + recvNickName
				+ ", sendAccId=" + sendAccId + ", amount=" + amount + ", startDate=" + startDate + ", endDate="
				+ endDate + ", noOfTransactions=" + noOfTransactions + ", methodType=" + methodType + ", transferType="
				+ transferType + ", personalMsg=" + personalMsg + ", sendCountryCode=" + sendCountryCode
				+ ", sendCountryCurrency=" + sendCountryCurrency + ", recvCountryCode=" + recvCountryCode
				+ ", recvCountryCurrency=" + recvCountryCurrency + ", achAccId=" + achAccId + ", promoCode=" + promoCode
				+ ", exchangeRate=" + exchangeRate + ", premiumCharge=" + premiumCharge + ", sendModeCode="
				+ sendModeCode + ", programCode=" + programCode + ", recvModeCode=" + recvModeCode
				+ ", enteredAmtCurrency=" + enteredAmtCurrency + ", paymentMode1=" + paymentMode1 + ", paymentMode2="
				+ paymentMode2 + ", txnPurposeId=" + txnPurposeId + ", txnPurposeDesc=" + txnPurposeDesc
				+ ", txnSubPurposeId=" + txnSubPurposeId + ", txnSubPurposeDesc=" + txnSubPurposeDesc + ", txnType="
				+ txnType + ", outwardFlag=" + outwardFlag + ", corrBankId=" + corrBankId + ", rateBlockFlag="
				+ rateBlockFlag + ", exRateToken=" + exRateToken + ", sourceOfFunds=" + sourceOfFunds + "]";
	}
	
	

}

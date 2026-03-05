package com.api.remitGuru.webapi.entity;

public class ScheduleTxnDataResponseDTO extends RemitAPIResponseDTO {
	
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendModeCode;
	private String programCode;
	private String amount;
	private String accountNo;
	private String accountType;
	private String bankName;
	private String accountHolder;
	private String noOfTransactions;
	private String nextDueDate;
	private String startDate;
	private String status;
	private String rpBookingDate;
	private String promoCode;
	private String exchangeRate;
	private String frequency;
	private String receiveModeCode;
	private String outwardTransactionFlag;
	private String corrBankId;
	private String purpose;
	private String purposeDesc;
	private String subPurpose;
	private String subPurposeDesc;
	private String enteredAmtCurrency;
	private String rateBlockFlag;
	private String recvNickName;
	private String favoriteFlag;
	private String category_promoCodeRate;
	private String cancelTransactionFlag;
	private String programName;
	private String recvAmount;
	private String expDeliveryDate;
	private String uniqueRefNo;
	
	public String getUniqueRefNo() {
		return uniqueRefNo;
	}

	public void setUniqueRefNo(String uniqueRefNo) {
		this.uniqueRefNo = uniqueRefNo;
	}

	public String getFavoriteFlag() {
		return favoriteFlag;
	}

	public void setFavoriteFlag(String favoriteFlag) {
		this.favoriteFlag = favoriteFlag;
	}

	public String getCategory_promoCodeRate() {
		return category_promoCodeRate;
	}

	public void setCategory_promoCodeRate(String category_promoCodeRate) {
		this.category_promoCodeRate = category_promoCodeRate;
	}

	public String getCancelTransactionFlag() {
		return cancelTransactionFlag;
	}

	public void setCancelTransactionFlag(String cancelTransactionFlag) {
		this.cancelTransactionFlag = cancelTransactionFlag;
	}

	public String getProgramName() {
		return programName;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
	}

	public String getRecvAmount() {
		return recvAmount;
	}

	public void setRecvAmount(String recvAmount) {
		this.recvAmount = recvAmount;
	}

	public String getExpDeliveryDate() {
		return expDeliveryDate;
	}

	public void setExpDeliveryDate(String expDeliveryDate) {
		this.expDeliveryDate = expDeliveryDate;
	}

	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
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

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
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

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getAccountHolder() {
		return accountHolder;
	}

	public void setAccountHolder(String accountHolder) {
		this.accountHolder = accountHolder;
	}

	public String getNoOfTransactions() {
		return noOfTransactions;
	}

	public void setNoOfTransactions(String noOfTransactions) {
		this.noOfTransactions = noOfTransactions;
	}

	public String getNextDueDate() {
		return nextDueDate;
	}

	public void setNextDueDate(String nextDueDate) {
		this.nextDueDate = nextDueDate;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRpBookingDate() {
		return rpBookingDate;
	}

	public void setRpBookingDate(String rpBookingDate) {
		this.rpBookingDate = rpBookingDate;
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

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public String getReceiveModeCode() {
		return receiveModeCode;
	}

	public void setReceiveModeCode(String receiveModeCode) {
		this.receiveModeCode = receiveModeCode;
	}

	public String getOutwardTransactionFlag() {
		return outwardTransactionFlag;
	}

	public void setOutwardTransactionFlag(String outwardTransactionFlag) {
		this.outwardTransactionFlag = outwardTransactionFlag;
	}

	public String getCorrBankId() {
		return corrBankId;
	}

	public void setCorrBankId(String corrBankId) {
		this.corrBankId = corrBankId;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getPurposeDesc() {
		return purposeDesc;
	}

	public void setPurposeDesc(String purposeDesc) {
		this.purposeDesc = purposeDesc;
	}

	public String getSubPurpose() {
		return subPurpose;
	}

	public void setSubPurpose(String subPurpose) {
		this.subPurpose = subPurpose;
	}

	public String getSubPurposeDesc() {
		return subPurposeDesc;
	}

	public void setSubPurposeDesc(String subPurposeDesc) {
		this.subPurposeDesc = subPurposeDesc;
	}

	public String getEnteredAmtCurrency() {
		return enteredAmtCurrency;
	}

	public void setEnteredAmtCurrency(String enteredAmtCurrency) {
		this.enteredAmtCurrency = enteredAmtCurrency;
	}

	public String getRateBlockFlag() {
		return rateBlockFlag;
	}

	public void setRateBlockFlag(String rateBlockFlag) {
		this.rateBlockFlag = rateBlockFlag;
	}

	@Override
	public String toString() {
		return "ScheduleTxnDataResponseDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode="
				+ sendCurrencyCode + ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode
				+ ", sendModeCode=" + sendModeCode + ", programCode=" + programCode + ", amount=" + amount
				+ ", accountNo=" + accountNo + ", accountType=" + accountType + ", bankName=" + bankName
				+ ", accountHolder=" + accountHolder + ", noOfTransactions=" + noOfTransactions + ", nextDueDate="
				+ nextDueDate + ", startDate=" + startDate + ", status=" + status + ", rpBookingDate=" + rpBookingDate
				+ ", promoCode=" + promoCode + ", exchangeRate=" + exchangeRate + ", frequency=" + frequency
				+ ", receiveModeCode=" + receiveModeCode + ", outwardTransactionFlag=" + outwardTransactionFlag
				+ ", corrBankId=" + corrBankId + ", purpose=" + purpose + ", purposeDesc=" + purposeDesc
				+ ", subPurpose=" + subPurpose + ", subPurposeDesc=" + subPurposeDesc + ", enteredAmtCurrency="
				+ enteredAmtCurrency + ", rateBlockFlag=" + rateBlockFlag + ", recvNickName=" + recvNickName
				+ ", favoriteFlag=" + favoriteFlag + ", category_promoCodeRate=" + category_promoCodeRate
				+ ", cancelTransactionFlag=" + cancelTransactionFlag + ", programName=" + programName + ", recvAmount="
				+ recvAmount + ", expDeliveryDate=" + expDeliveryDate + "]";
	}
	
}

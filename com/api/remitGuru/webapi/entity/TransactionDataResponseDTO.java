package com.api.remitGuru.webapi.entity;

public class TransactionDataResponseDTO extends RemitAPIResponseDTO {

	private String txnRefNumber;
	private String rgtn;
	private String sendModeCode;
	private String programCode;
	private String sendCountry;
	private String sendAmount;
	private String sendAmountText;

	private String exRateWithoutPromo;
	private String exRate;
	private String promoBenefit;

	private String recvCountry;
	private String recvAmount;
	private String receiveAmountText;
	private String receiverNickName;
	private String receiverName;
	private String recvBankName;
	private String recvAccNumber;
	private String recvMobileNo;
	private String recvAddress;
	private String recvZipCode;

	private String bookingDate;
	private String bookingDateTZ;
	private String validityDate;
	private String payDate;
	private String payDateTZ;
	
	private String amtArrivedDate;
	private String dealUtilzeDate;
	private String riskClearDate;

	private String transactionStatusCode;
	private String transactionStatus;
	private String transactionSubStatus;

	private String senderBankName;
	private String routingNumber;
	private String senderAccountNo;

	private String expDeliveryDate;
	private String expDeliveryDateTZ;
	private String formattedEstimatedDelivery;
	private String showCancelButton;

	private String pointEarnValue;		
	private String pointsEarn;

	private String purpose;
	private String purposeDesc;
	private String subPurpose;
	private String subPurposeDesc;
	private String achAccId;
	private String sendAccId;
	private String enteredAmtCurrency;
	private String traceNo;

	private String recordToken;	
	
	private String bankAcc_labelCode;
	private String bankAcc_captionCode;
	private String bankAcc_valueCode;
	private String sourceOfFund;
	private String sourceOfFundId;
	private String receiveModeCode;
	private String promoName;
	private String isCategoryPromo;	
	private String payModeType;	
	private String transferMessage;
	private String txnType;	
	private String frequency;	
	private String rateBlockFlag;
	private String transferFee;
	private String fee;
	private String totalFee;
	private String feeTax;
	private String feeTaxPercentage;
	private String programName;
	private String mobileWalletName;
	private String recvModeCodeDesc;
	private String recvModeCode;
	private String wisetransactiondid;
	private String recvIFSCCode;
	private String personalMessage;
	private String payModeType1;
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
	private String payModeTypeFee1;
	private String payModeTypeAmount2;
	private String payModeTypeFee2;
	private String payModeTypeAmount3;
	private String payModeTypeFee3;
	private String payModeTypeAmount4;
	private String payModeTypeFee4;
	private String payModeTypeAmount5;
	private String payModeTypeFee5;
	private String quoteId;
	private String rateExpirationTime;
	private String receiverFirstName;
	private String receiverLastName;
	
	private String luluTransactionId;
	private String bankRefNo;
	private String extTxnId;
	
	// for WISE
	private String fundsAvailableDate;  
	private String feePayin ;
	private String feeConversion; 
	private String transferAmount; 	 // used for ALN - txnAmtPayable
	private String recvState;
	private String recvCity;
	private String recvAddress2;

	private String groupTxnFee;
	private String custTxnFee;
	private String processingPartner;
	
	private String limitCurrencyCode;
	private String limitSendAmount;
	private String limitConversionRate;
	private String convSendAmount;
	private String backendChargesOn;
	private String backendChargesCalculated;
	private String relationship;
	private String tcsAmount;
	private String gstAmount;
	private String fixedAmountFlag;
	private String sendAmtBenefit;
	private String recvAmtBenefit;
	private String convSendAmtWithPromo;
	
	private String sendCountryName;
	private String recvCountryName;
	
	private String branchName;
	private String tellerName;
	private String paymentDetails;
	
	private String recvCountryCode;
	private String recvBankBranchName;
	
	public String getExtTxnId() {
		return extTxnId;
	}

	public void setExtTxnId(String extTxnId) {
		this.extTxnId = extTxnId;
	}

	public String getBackendChargesOn() {
		return backendChargesOn;
	}

	public void setBackendChargesOn(String backendChargesOn) {
		this.backendChargesOn = backendChargesOn;
	}

	public String getBackendChargesCalculated() {
		return backendChargesCalculated;
	}

	public void setBackendChargesCalculated(String backendChargesCalculated) {
		this.backendChargesCalculated = backendChargesCalculated;
	}

	public String getLimitCurrencyCode() {
		return limitCurrencyCode;
	}

	public void setLimitCurrencyCode(String limitCurrencyCode) {
		this.limitCurrencyCode = limitCurrencyCode;
	}

	public String getLimitSendAmount() {
		return limitSendAmount;
	}

	public void setLimitSendAmount(String limitSendAmount) {
		this.limitSendAmount = limitSendAmount;
	}

	public String getLimitConversionRate() {
		return limitConversionRate;
	}

	public void setLimitConversionRate(String limitConversionRate) {
		this.limitConversionRate = limitConversionRate;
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

	public String getFundsAvailableDate() {
		return fundsAvailableDate;
	}

	public void setFundsAvailableDate(String fundsAvailableDate) {
		this.fundsAvailableDate = fundsAvailableDate;
	}

	public String getFeePayin() {
		return feePayin;
	}

	public void setFeePayin(String feePayin) {
		this.feePayin = feePayin;
	}

	public String getFeeConversion() {
		return feeConversion;
	}

	public void setFeeConversion(String feeConversion) {
		this.feeConversion = feeConversion;
	}

	public String getTransferAmount() {
		return transferAmount;
	}

	public void setTransferAmount(String transferAmount) {
		this.transferAmount = transferAmount;
	}

	 

	public String getLuluTransactionId() {
		return luluTransactionId;
	}

	public void setLuluTransactionId(String luluTransactionId) {
		this.luluTransactionId = luluTransactionId;
	}

	public String getBankRefNo() {
		return bankRefNo;
	}

	public void setBankRefNo(String bankRefNo) {
		this.bankRefNo = bankRefNo;
	}

	public String getReceiverFirstName() {
		return receiverFirstName;
	}

	public void setReceiverFirstName(String receiverFirstName) {
		this.receiverFirstName = receiverFirstName;
	}

	public String getReceiverLastName() {
		return receiverLastName;
	}

	public void setReceiverLastName(String receiverLastName) {
		this.receiverLastName = receiverLastName;
	}

	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}

	public String getRateExpirationTime() {
		return rateExpirationTime;
	}

	public void setRateExpirationTime(String rateExpirationTime) {
		this.rateExpirationTime = rateExpirationTime;
	}

	public String getRecvIFSCCode() {
		return recvIFSCCode;
	}

	public void setRecvIFSCCode(String recvIFSCCode) {
		this.recvIFSCCode = recvIFSCCode;
	}

	public String getPersonalMessage() {
		return personalMessage;
	}

	public void setPersonalMessage(String personalMessage) {
		this.personalMessage = personalMessage;
	}

	public String getWisetransactiondid() {
		return wisetransactiondid;
	}

	public void setWisetransactiondid(String wisetransactiondid) {
		this.wisetransactiondid = wisetransactiondid;
	}

	public String getRecvModeCodeDesc() {
		return recvModeCodeDesc;
	}

	public void setRecvModeCodeDesc(String recvModeCodeDesc) {
		this.recvModeCodeDesc = recvModeCodeDesc;
	}

	public String getRecvModeCode() {
		return recvModeCode;
	}

	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}

	public String getMobileWalletName() {
		return mobileWalletName;
	}

	public void setMobileWalletName(String mobileWalletName) {
		this.mobileWalletName = mobileWalletName;
	}

	public String getRecvZipCode() {
		return recvZipCode;
	}

	public void setRecvZipCode(String recvZipCode) {
		this.recvZipCode = recvZipCode;
	}

	public String getTxnType() {
		return txnType;
	}

	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public String getRateBlockFlag() {
		return rateBlockFlag;
	}

	public void setRateBlockFlag(String rateBlockFlag) {
		this.rateBlockFlag = rateBlockFlag;
	}

	public String getTransferMessage() {
		return transferMessage;
	}

	public void setTransferMessage(String transferMessage) {
		this.transferMessage = transferMessage;
	}

	public String getPayModeType() {
		return payModeType;
	}

	public void setPayModeType(String payModeType) {
		this.payModeType = payModeType;
	}

	public String getPromoName() {
		return promoName;
	}

	public void setPromoName(String promoName) {
		this.promoName = promoName;
	}

	public String getReceiveModeCode() {
		return receiveModeCode;
	}

	public void setReceiveModeCode(String receiveModeCode) {
		this.receiveModeCode = receiveModeCode;
	}

	public String getSourceOfFundId() {
		return sourceOfFundId;
	}

	public void setSourceOfFundId(String sourceOfFundId) {
		this.sourceOfFundId = sourceOfFundId;
	}

	public String getSourceOfFund() {
		return sourceOfFund;
	}

	public void setSourceOfFund(String sourceOfFund) {
		this.sourceOfFund = sourceOfFund;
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

	public void setPayDate(String payDate) {
		this.payDate = payDate;
	}
	
	public String getPayDateTZ() {
		return payDateTZ;
	}

	public void setPayDateTZ(String payDateTZ) {
		this.payDateTZ = payDateTZ;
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

	public String getEnteredAmtCurrency() {
		return enteredAmtCurrency;
	}

	public void setEnteredAmtCurrency(String enteredAmtCurrency) {
		this.enteredAmtCurrency = enteredAmtCurrency;
	}
	
	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	
	public String getIsCategoryPromo() {
		return isCategoryPromo;
	}

	public void setIsCategoryPromo(String isCategoryPromo) {
		this.isCategoryPromo = isCategoryPromo;
	}
	
	public String getTransferFee() {
		return transferFee;
	}

	public void setTransferFee(String transferFee) {
		this.transferFee = transferFee;
	}
	
	public String getRecvMobileNo() {
		return recvMobileNo;
	}

	public void setRecvMobileNo(String recvMobileNo) {
		this.recvMobileNo = recvMobileNo;
	}

	public String getRecvAddress() {
		return recvAddress;
	}

	public void setRecvAddress(String recvAddress) {
		this.recvAddress = recvAddress;
	}
	
	public String getProgramName() {
		return programName;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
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

	public String getFeeTax() {
		return feeTax;
	}

	public void setFeeTax(String feeTax) {
		this.feeTax = feeTax;
	}

	public String getFeeTaxPercentage() {
		return feeTaxPercentage;
	}

	public void setFeeTaxPercentage(String feeTaxPercentage) {
		this.feeTaxPercentage = feeTaxPercentage;
	}
	
	public String getPayModeType1() {
		return payModeType1;
	}

	public void setPayModeType1(String payModeType1) {
		this.payModeType1 = payModeType1;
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

	public String getPayModeTypeFee1() {
		return payModeTypeFee1;
	}

	public void setPayModeTypeFee1(String payModeTypeFee1) {
		this.payModeTypeFee1 = payModeTypeFee1;
	}

	public String getPayModeTypeAmount2() {
		return payModeTypeAmount2;
	}

	public void setPayModeTypeAmount2(String payModeTypeAmount2) {
		this.payModeTypeAmount2 = payModeTypeAmount2;
	}

	public String getPayModeTypeFee2() {
		return payModeTypeFee2;
	}

	public void setPayModeTypeFee2(String payModeTypeFee2) {
		this.payModeTypeFee2 = payModeTypeFee2;
	}

	public String getPayModeTypeAmount3() {
		return payModeTypeAmount3;
	}

	public void setPayModeTypeAmount3(String payModeTypeAmount3) {
		this.payModeTypeAmount3 = payModeTypeAmount3;
	}

	public String getPayModeTypeFee3() {
		return payModeTypeFee3;
	}

	public void setPayModeTypeFee3(String payModeTypeFee3) {
		this.payModeTypeFee3 = payModeTypeFee3;
	}

	public String getPayModeTypeAmount4() {
		return payModeTypeAmount4;
	}

	public void setPayModeTypeAmount4(String payModeTypeAmount4) {
		this.payModeTypeAmount4 = payModeTypeAmount4;
	}

	public String getPayModeTypeFee4() {
		return payModeTypeFee4;
	}

	public void setPayModeTypeFee4(String payModeTypeFee4) {
		this.payModeTypeFee4 = payModeTypeFee4;
	}

	public String getPayModeTypeAmount5() {
		return payModeTypeAmount5;
	}

	public void setPayModeTypeAmount5(String payModeTypeAmount5) {
		this.payModeTypeAmount5 = payModeTypeAmount5;
	}

	public String getPayModeTypeFee5() {
		return payModeTypeFee5;
	}

	public void setPayModeTypeFee5(String payModeTypeFee5) {
		this.payModeTypeFee5 = payModeTypeFee5;
	}

	public String getAmtArrivedDate() {
		return amtArrivedDate;
	}

	public void setAmtArrivedDate(String amtArrivedDate) {
		this.amtArrivedDate = amtArrivedDate;
	}

	public String getDealUtilzeDate() {
		return dealUtilzeDate;
	}

	public void setDealUtilzeDate(String dealUtilzeDate) {
		this.dealUtilzeDate = dealUtilzeDate;
	}

	public String getRiskClearDate() {
		return riskClearDate;
	}

	public void setRiskClearDate(String riskClearDate) {
		this.riskClearDate = riskClearDate;
	}

	public String getGroupTxnFee() {
		return groupTxnFee;
	}

	public void setGroupTxnFee(String groupTxnFee) {
		this.groupTxnFee = groupTxnFee;
	}

	public String getCustTxnFee() {
		return custTxnFee;
	}

	public void setCustTxnFee(String custTxnFee) {
		this.custTxnFee = custTxnFee;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}

	public String getFormattedEstimatedDelivery() {
		return formattedEstimatedDelivery;
	}

	public void setFormattedEstimatedDelivery(String formattedEstimatedDelivery) {
		this.formattedEstimatedDelivery = formattedEstimatedDelivery;
	}
	
	public String getConvSendAmount() {
		return convSendAmount;
	}

	public void setConvSendAmount(String convSendAmount) {
		this.convSendAmount = convSendAmount;
	}

	public String getRelationship() {
		return relationship;
	}

	public void setRelationship(String relationship) {
		this.relationship = relationship;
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
	
	public String getSendCountryName() {
		return sendCountryName;
	}

	public void setSendCountryName(String sendCountryName) {
		this.sendCountryName = sendCountryName;
	}
	
	public String getRecvCountryName() {
		return recvCountryName;
	}

	public void setRecvCountryName(String recvCountryName) {
		this.recvCountryName = recvCountryName;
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

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvBankBranchName() {
		return recvBankBranchName;
	}

	public void setRecvBankBranchName(String recvBankBranchName) {
		this.recvBankBranchName = recvBankBranchName;
	}

	@Override
	public String toString() {
		return "TransactionDataResponseDTO [txnRefNumber=" + txnRefNumber + ", rgtn=" + rgtn + ", sendModeCode="
				+ sendModeCode + ", programCode=" + programCode + ", sendCountry=" + sendCountry + ", sendAmount="
				+ sendAmount + ", sendAmountText=" + sendAmountText + ", exRateWithoutPromo=" + exRateWithoutPromo
				+ ", exRate=" + exRate + ", promoBenefit=" + promoBenefit + ", recvCountry=" + recvCountry
				+ ", recvAmount=" + recvAmount + ", receiveAmountText=" + receiveAmountText + ", receiverNickName="
				+ receiverNickName + ", receiverName=" + receiverName + ", recvBankName=" + recvBankName
				+ ", recvAccNumber=" + recvAccNumber + ", recvMobileNo=" + recvMobileNo + ", recvAddress=" + recvAddress
				+ ", recvZipCode=" + recvZipCode + ", bookingDate=" + bookingDate + ", bookingDateTZ=" + bookingDateTZ
				+ ", validityDate=" + validityDate + ", payDate=" + payDate + ", payDateTZ=" + payDateTZ
				+ ", amtArrivedDate=" + amtArrivedDate + ", dealUtilzeDate=" + dealUtilzeDate + ", riskClearDate="
				+ riskClearDate + ", transactionStatusCode=" + transactionStatusCode + ", transactionStatus="
				+ transactionStatus + ", transactionSubStatus=" + transactionSubStatus + ", senderBankName="
				+ senderBankName + ", routingNumber=" + routingNumber + ", senderAccountNo=" + senderAccountNo
				+ ", expDeliveryDate=" + expDeliveryDate + ", expDeliveryDateTZ=" + expDeliveryDateTZ
				+ ", formattedEstimatedDelivery=" + formattedEstimatedDelivery + ", showCancelButton="
				+ showCancelButton + ", pointEarnValue=" + pointEarnValue + ", pointsEarn=" + pointsEarn + ", purpose="
				+ purpose + ", purposeDesc=" + purposeDesc + ", subPurpose=" + subPurpose + ", subPurposeDesc="
				+ subPurposeDesc + ", achAccId=" + achAccId + ", sendAccId=" + sendAccId + ", enteredAmtCurrency="
				+ enteredAmtCurrency + ", traceNo=" + traceNo + ", recordToken=" + recordToken + ", bankAcc_labelCode="
				+ bankAcc_labelCode + ", bankAcc_captionCode=" + bankAcc_captionCode + ", bankAcc_valueCode="
				+ bankAcc_valueCode + ", sourceOfFund=" + sourceOfFund + ", sourceOfFundId=" + sourceOfFundId
				+ ", receiveModeCode=" + receiveModeCode + ", promoName=" + promoName + ", isCategoryPromo="
				+ isCategoryPromo + ", payModeType=" + payModeType + ", transferMessage=" + transferMessage
				+ ", txnType=" + txnType + ", frequency=" + frequency + ", rateBlockFlag=" + rateBlockFlag
				+ ", transferFee=" + transferFee + ", fee=" + fee + ", totalFee=" + totalFee + ", feeTax=" + feeTax
				+ ", feeTaxPercentage=" + feeTaxPercentage + ", programName=" + programName + ", mobileWalletName="
				+ mobileWalletName + ", recvModeCodeDesc=" + recvModeCodeDesc + ", recvModeCode=" + recvModeCode
				+ ", wisetransactiondid=" + wisetransactiondid + ", recvIFSCCode=" + recvIFSCCode + ", personalMessage="
				+ personalMessage + ", payModeType1=" + payModeType1 + ", payModeTypeCharges1=" + payModeTypeCharges1
				+ ", payModeType2=" + payModeType2 + ", payModeTypeCharges2=" + payModeTypeCharges2 + ", payModeType3="
				+ payModeType3 + ", payModeTypeCharges3=" + payModeTypeCharges3 + ", payModeType4=" + payModeType4
				+ ", payModeTypeCharges4=" + payModeTypeCharges4 + ", payModeType5=" + payModeType5
				+ ", payModeTypeCharges5=" + payModeTypeCharges5 + ", payModeTypeAmount1=" + payModeTypeAmount1
				+ ", payModeTypeFee1=" + payModeTypeFee1 + ", payModeTypeAmount2=" + payModeTypeAmount2
				+ ", payModeTypeFee2=" + payModeTypeFee2 + ", payModeTypeAmount3=" + payModeTypeAmount3
				+ ", payModeTypeFee3=" + payModeTypeFee3 + ", payModeTypeAmount4=" + payModeTypeAmount4
				+ ", payModeTypeFee4=" + payModeTypeFee4 + ", payModeTypeAmount5=" + payModeTypeAmount5
				+ ", payModeTypeFee5=" + payModeTypeFee5 + ", quoteId=" + quoteId + ", rateExpirationTime="
				+ rateExpirationTime + ", receiverFirstName=" + receiverFirstName + ", receiverLastName="
				+ receiverLastName + ", luluTransactionId=" + luluTransactionId + ", bankRefNo=" + bankRefNo
				+ ", fundsAvailableDate=" + fundsAvailableDate + ", feePayin=" + feePayin + ", feeConversion="
				+ feeConversion + ", transferAmount=" + transferAmount + ", recvState=" + recvState + ", recvCity="
				+ recvCity + ", recvAddress2=" + recvAddress2 + ", groupTxnFee=" + groupTxnFee + ", custTxnFee="
				+ custTxnFee + ", processingPartner=" + processingPartner + ", limitCurrencyCode=" + limitCurrencyCode
				+ ", limitSendAmount=" + limitSendAmount + ", limitConversionRate=" + limitConversionRate
				+ ", convSendAmount=" + convSendAmount + ", backendChargesOn=" + backendChargesOn
				+ ", backendChargesCalculated=" + backendChargesCalculated + ", relationship=" + relationship
				+ ", tcsAmount=" + tcsAmount + ", gstAmount=" + gstAmount + ", fixedAmountFlag=" + fixedAmountFlag
				+ ", sendAmtBenefit=" + sendAmtBenefit + ", recvAmtBenefit=" + recvAmtBenefit + ", extTxnId=" + extTxnId
				+ ", convSendAmtWithPromo=" + convSendAmtWithPromo + ", sendCountryName=" + sendCountryName
				+ ", recvCountryName=" + recvCountryName + ", branchName=" + branchName + ", tellerName=" + tellerName + ", paymentDetails=" + paymentDetails
				+ "]";
	}
	
}
package com.api.remitGuru.webapi.entity;

public class PayInvoiceTxnResponseDTO extends RemitAPIResponseDTO{
	
	 private String	agentBranchId ;
	 private String status 		;	
	 private String txnStatus 	;	
	 private String statusName 	;			
	 private String transactionDate ;
	 private String receiveCurrencyIsoCode ;
	 private String receiveAmount	;
	 private String sendAmount;
	 private String payoutBranchId;
	 private String exchangeRate;
	 private String paymentModeId ;
	 private String paymentModeName ;
	 private String accountNumber ;
	 private String bankName 	;			 
	 private String bankBranch 	;			 
	 private String senderFullName ;
	 private String senderId  	;			
	 private String senderIDNumber ;
	 private String senderIDType ;
	 private String senderAddress ;
	 private String senderIDDateExpiry 	;	
	 private String senderDateofBirth ;		 
	 private String senderCityId ;
	 private String senderCityName ;
	 private String senderStateId ;
	 private String tfPSenderStateNamein ;	 
	 private String senderCountryIsoCode; 	
	 private String senderCountryName ;		  
	 private String senderPhoneMobile ;		 
	 private String receiverFullName ;
	 private String receiverCountryIsoCode 	 ;
	 private String receiverCountryName 	;	
	 private String receiverStateId; 
	 private String receiverStateName 	;	
	 private String receiverCityId ;
	 private String receiverCityName ;		
	 private String receiverAddress; 
	 private String receiverPhoneMobile ;	
	 private String receiverPhoneHome 	;	  
	 private String purposeOfRemittanceId ;	
	 private String purposeOfRemittanceDesc;  
	 private String sourceOfFunds  ;
	 private String tfPin;
	 private String senderStateName;
	 private String isAcknowledged;
	 private String credentialMode;
	 private String isAddPayment;
	 private String isAComplaintRaised;
	 private String payeeBankId;
	 private String clientRefNo;
	 private String clientStatus;
	 private String isDeleteApplicable;
	 private String branchName;
	 private String tellerName;
	 private String receiverNationalityIsoCode;
	 private String commAmountLocal;
	
	 
	 public String getTxnStatus() {
			return txnStatus;
		}
		public void setTxnStatus(String txnStatus) {
			this.txnStatus = txnStatus;
		}
	public String getAgentBranchId() {
		return agentBranchId;
	}
	public void setAgentBranchId(String agentBranchId) {
		this.agentBranchId = agentBranchId;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getStatusName() {
		return statusName;
	}
	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}
	public String getTransactionDate() {
		return transactionDate;
	}
	public void setTransactionDate(String transactionDate) {
		this.transactionDate = transactionDate;
	}
	public String getReceiveCurrencyIsoCode() {
		return receiveCurrencyIsoCode;
	}
	public void setReceiveCurrencyIsoCode(String receiveCurrencyIsoCode) {
		this.receiveCurrencyIsoCode = receiveCurrencyIsoCode;
	}
	public String getReceiveAmount() {
		return receiveAmount;
	}
	public void setReceiveAmount(String receiveAmount) {
		this.receiveAmount = receiveAmount;
	}
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	public String getPayoutBranchId() {
		return payoutBranchId;
	}
	public void setPayoutBranchId(String payoutBranchId) {
		this.payoutBranchId = payoutBranchId;
	}
	public String getExchangeRate() {
		return exchangeRate;
	}
	public void setExchangeRate(String exchangeRate) {
		this.exchangeRate = exchangeRate;
	}
	public String getPaymentModeId() {
		return paymentModeId;
	}
	public void setPaymentModeId(String paymentModeId) {
		this.paymentModeId = paymentModeId;
	}
	public String getPaymentModeName() {
		return paymentModeName;
	}
	public void setPaymentModeName(String paymentModeName) {
		this.paymentModeName = paymentModeName;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getBankBranch() {
		return bankBranch;
	}
	public void setBankBranch(String bankBranch) {
		this.bankBranch = bankBranch;
	}
	public String getSenderFullName() {
		return senderFullName;
	}
	public void setSenderFullName(String senderFullName) {
		this.senderFullName = senderFullName;
	}
	public String getSenderId() {
		return senderId;
	}
	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}
	public String getSenderIDNumber() {
		return senderIDNumber;
	}
	public void setSenderIDNumber(String senderIDNumber) {
		this.senderIDNumber = senderIDNumber;
	}
	public String getSenderIDType() {
		return senderIDType;
	}
	public void setSenderIDType(String senderIDType) {
		this.senderIDType = senderIDType;
	}
	public String getSenderAddress() {
		return senderAddress;
	}
	public void setSenderAddress(String senderAddress) {
		this.senderAddress = senderAddress;
	}
	public String getSenderIDDateExpiry() {
		return senderIDDateExpiry;
	}
	public void setSenderIDDateExpiry(String senderIDDateExpiry) {
		this.senderIDDateExpiry = senderIDDateExpiry;
	}
	public String getSenderDateofBirth() {
		return senderDateofBirth;
	}
	public void setSenderDateofBirth(String senderDateofBirth) {
		this.senderDateofBirth = senderDateofBirth;
	}
	public String getSenderCityId() {
		return senderCityId;
	}
	public void setSenderCityId(String senderCityId) {
		this.senderCityId = senderCityId;
	}
	public String getSenderCityName() {
		return senderCityName;
	}
	public void setSenderCityName(String senderCityName) {
		this.senderCityName = senderCityName;
	}
	public String getSenderStateId() {
		return senderStateId;
	}
	public void setSenderStateId(String senderStateId) {
		this.senderStateId = senderStateId;
	}
	public String getTfPSenderStateNamein() {
		return tfPSenderStateNamein;
	}
	public void setTfPSenderStateNamein(String tfPSenderStateNamein) {
		this.tfPSenderStateNamein = tfPSenderStateNamein;
	}
	public String getSenderCountryIsoCode() {
		return senderCountryIsoCode;
	}
	public void setSenderCountryIsoCode(String senderCountryIsoCode) {
		this.senderCountryIsoCode = senderCountryIsoCode;
	}
	public String getSenderCountryName() {
		return senderCountryName;
	}
	public void setSenderCountryName(String senderCountryName) {
		this.senderCountryName = senderCountryName;
	}
	public String getSenderPhoneMobile() {
		return senderPhoneMobile;
	}
	public void setSenderPhoneMobile(String senderPhoneMobile) {
		this.senderPhoneMobile = senderPhoneMobile;
	}
	public String getReceiverFullName() {
		return receiverFullName;
	}
	public void setReceiverFullName(String receiverFullName) {
		this.receiverFullName = receiverFullName;
	}
	public String getReceiverCountryIsoCode() {
		return receiverCountryIsoCode;
	}
	public void setReceiverCountryIsoCode(String receiverCountryIsoCode) {
		this.receiverCountryIsoCode = receiverCountryIsoCode;
	}
	public String getReceiverCountryName() {
		return receiverCountryName;
	}
	public void setReceiverCountryName(String receiverCountryName) {
		this.receiverCountryName = receiverCountryName;
	}
	public String getReceiverStateId() {
		return receiverStateId;
	}
	public void setReceiverStateId(String receiverStateId) {
		this.receiverStateId = receiverStateId;
	}
	public String getReceiverStateName() {
		return receiverStateName;
	}
	public void setReceiverStateName(String receiverStateName) {
		this.receiverStateName = receiverStateName;
	}
	public String getReceiverCityId() {
		return receiverCityId;
	}
	public void setReceiverCityId(String receiverCityId) {
		this.receiverCityId = receiverCityId;
	}
	public String getReceiverCityName() {
		return receiverCityName;
	}
	public void setReceiverCityName(String receiverCityName) {
		this.receiverCityName = receiverCityName;
	}
	public String getReceiverAddress() {
		return receiverAddress;
	}
	public void setReceiverAddress(String receiverAddress) {
		this.receiverAddress = receiverAddress;
	}
	public String getReceiverPhoneMobile() {
		return receiverPhoneMobile;
	}
	public void setReceiverPhoneMobile(String receiverPhoneMobile) {
		this.receiverPhoneMobile = receiverPhoneMobile;
	}
	public String getReceiverPhoneHome() {
		return receiverPhoneHome;
	}
	public void setReceiverPhoneHome(String receiverPhoneHome) {
		this.receiverPhoneHome = receiverPhoneHome;
	}
	public String getPurposeOfRemittanceId() {
		return purposeOfRemittanceId;
	}
	public void setPurposeOfRemittanceId(String purposeOfRemittanceId) {
		this.purposeOfRemittanceId = purposeOfRemittanceId;
	}
	public String getPurposeOfRemittanceDesc() {
		return purposeOfRemittanceDesc;
	}
	public void setPurposeOfRemittanceDesc(String purposeOfRemittanceDesc) {
		this.purposeOfRemittanceDesc = purposeOfRemittanceDesc;
	}
	public String getSourceOfFunds() {
		return sourceOfFunds;
	}
	public void setSourceOfFunds(String sourceOfFunds) {
		this.sourceOfFunds = sourceOfFunds;
	}

	public String getTfPin() {
	    return tfPin;
	}
	public void setTfPin(String tfPin) {  
	    this.tfPin = tfPin;
	}

	public String getSenderStateName() {
	    return senderStateName;
	}
	public void setSenderStateName(String senderStateName) {
	    this.senderStateName = senderStateName;
	}

	public String getIsAcknowledged() {
	    return isAcknowledged;
	}
	public void setIsAcknowledged(String isAcknowledged) {
	    this.isAcknowledged = isAcknowledged;
	}

	public String getCredentialMode() {
	    return credentialMode;
	}
	public void setCredentialMode(String credentialMode) {
	    this.credentialMode = credentialMode;
	}

	public String getIsAddPayment() {
	    return isAddPayment;
	}
	public void setIsAddPayment(String isAddPayment) {
	    this.isAddPayment = isAddPayment;
	}

	public String getIsAComplaintRaised() {
	    return isAComplaintRaised;
	}
	public void setIsAComplaintRaised(String isAComplaintRaised) {
	    this.isAComplaintRaised = isAComplaintRaised;
	}

	public String getPayeeBankId() {
	    return payeeBankId;
	}
	public void setPayeeBankId(String payeeBankId) {
	    this.payeeBankId = payeeBankId;
	}
	
	public String getClientRefNo() {
	    return clientRefNo;
	}
	public void setClientRefNo(String clientRefNo) {
	    this.clientRefNo = clientRefNo;
	}

	public String getClientStatus() {
	    return clientStatus;
	}
	public void setClientStatus(String clientStatus) {
	    this.clientStatus = clientStatus;
	}
	
	public String getIsDeleteApplicable() {
	    return isDeleteApplicable;
	}

	public void setIsDeleteApplicable(String isDeleteApplicable) {
	    this.isDeleteApplicable = isDeleteApplicable;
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
	
	public String getReceiverNationalityIsoCode() {
	    return receiverNationalityIsoCode;
	}

	public void setReceiverNationalityIsoCode(String receiverNationalityIsoCode) {
	    this.receiverNationalityIsoCode = receiverNationalityIsoCode;
	}
	
	public String getCommAmountLocal() {
		return commAmountLocal;
	}
	public void setCommAmountLocal(String commAmountLocal) {
		this.commAmountLocal = commAmountLocal;
	}
	@Override
	public String toString() {
		return "PayInvoiceTxnResponseDTO [agentBranchId=" + agentBranchId + ", status=" + status + ", txnStatus="
				+ txnStatus + ", statusName=" + statusName + ", transactionDate=" + transactionDate
				+ ", receiveCurrencyIsoCode=" + receiveCurrencyIsoCode + ", receiveAmount=" + receiveAmount
				+ ", sendAmount=" + sendAmount + ", payoutBranchId=" + payoutBranchId + ", exchangeRate=" + exchangeRate
				+ ", paymentModeId=" + paymentModeId + ", paymentModeName=" + paymentModeName + ", accountNumber="
				+ accountNumber + ", bankName=" + bankName + ", bankBranch=" + bankBranch + ", senderFullName="
				+ senderFullName + ", senderId=" + senderId + ", senderIDNumber=" + senderIDNumber + ", senderIDType="
				+ senderIDType + ", senderAddress=" + senderAddress + ", senderIDDateExpiry=" + senderIDDateExpiry
				+ ", senderDateofBirth=" + senderDateofBirth + ", senderCityId=" + senderCityId + ", senderCityName="
				+ senderCityName + ", senderStateId=" + senderStateId + ", tfPSenderStateNamein=" + tfPSenderStateNamein
				+ ", senderCountryIsoCode=" + senderCountryIsoCode + ", senderCountryName=" + senderCountryName
				+ ", senderPhoneMobile=" + senderPhoneMobile + ", receiverFullName=" + receiverFullName
				+ ", receiverCountryIsoCode=" + receiverCountryIsoCode + ", receiverCountryName=" + receiverCountryName
				+ ", receiverStateId=" + receiverStateId + ", receiverStateName=" + receiverStateName
				+ ", receiverCityId=" + receiverCityId + ", receiverCityName=" + receiverCityName + ", receiverAddress="
				+ receiverAddress + ", receiverPhoneMobile=" + receiverPhoneMobile + ", receiverPhoneHome="
				+ receiverPhoneHome + ", purposeOfRemittanceId=" + purposeOfRemittanceId + ", purposeOfRemittanceDesc="
				+ purposeOfRemittanceDesc + ", sourceOfFunds=" + sourceOfFunds + ", tfPin=" + tfPin
				+ ", senderStateName=" + senderStateName + ", isAcknowledged=" + isAcknowledged + ", credentialMode="
				+ credentialMode + ", isAddPayment=" + isAddPayment + ", isAComplaintRaised=" + isAComplaintRaised
				+ ", payeeBankId=" + payeeBankId + ", clientRefNo=" + clientRefNo + ", clientStatus=" + clientStatus
				+ ", isDeleteApplicable=" + isDeleteApplicable + ", branchName=" + branchName + ", tellerName=" + tellerName 
				+ ", receiverNationalityIsoCode=" + receiverNationalityIsoCode
				+ ", commAmountLocal=" + commAmountLocal
				+ "]";
	}	 
}

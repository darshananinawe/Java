package com.api.remitGuru.webapi.entity;

public class PromoInternalRequestDTO extends ExchangeRateRequestDTO {

	private String rateContractNo;
	private String personalMessage;
	
	private String sendAccId;
	private String achAccId;
	private String corrBankId;
	private String expecteddelivery;
	private String txnPurpose;
	private String purposeDesc;
	private String recvBankName;
	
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
	public String getPurposeDesc() {
		return purposeDesc;
	}
	public void setPurposeDesc(String purposeDesc) {
		this.purposeDesc = purposeDesc;
	}
	public String getTxnPurpose() {
		return txnPurpose;
	}
	public void setTxnPurpose(String txnPurpose) {
		this.txnPurpose = txnPurpose;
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
	public String getRecvBankName() {
		return recvBankName;
	}
	public void setRecvBankName(String recvBankName) {
		this.recvBankName = recvBankName;
	}
	@Override
	public String toString() {
		return "PromoInternalRequestDTO [rateContractNo=" + rateContractNo + ", personalMessage=" + personalMessage
				+ ", sendAccId=" + sendAccId + ", achAccId=" + achAccId + ", corrBankId=" + corrBankId
				+ ", expecteddelivery=" + expecteddelivery + ", txnPurpose=" + txnPurpose + ", purposeDesc="
				+ purposeDesc + ", recvBankName=" + recvBankName + ", txnType=" + txnType + ", exRateToken="
				+ exRateToken + ", sourceOfFunds=" + sourceOfFunds + "]";
	}
	
}

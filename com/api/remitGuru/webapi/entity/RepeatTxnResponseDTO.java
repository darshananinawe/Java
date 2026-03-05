package com.api.remitGuru.webapi.entity;

public class RepeatTxnResponseDTO extends RemitAPIResponseDTO {

	private String sendCountryCode = "";
	private String sendCurrencyCode = "";
	private String sendMode = "";
	private String programCode = "";
	private String recvCountryCode = "";
	private String recvCurrencyCode = "";
	private String recvModeCode = "";
	private String amount = "";
	private String recvNickName = "";
	private String accNo = "";
	private String bankName = "";
	private String bankBranch = "";
	private String swiftCode = "";
	private String bsbCode = "";
	private String achAccId = "";
	private String txnPurpose = "";
	private String personalMessage = "";
	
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
	public String getSendMode() {
		return sendMode;
	}
	public void setSendMode(String sendMode) {
		this.sendMode = sendMode;
	}
	public String getProgramCode() {
		return programCode;
	}
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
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
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	public String getAccNo() {
		return accNo;
	}
	public void setAccNo(String accNo) {
		this.accNo = accNo;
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
	public String getSwiftCode() {
		return swiftCode;
	}
	public void setSwiftCode(String swiftCode) {
		this.swiftCode = swiftCode;
	}
	public String getBsbCode() {
		return bsbCode;
	}
	public void setBsbCode(String bsbCode) {
		this.bsbCode = bsbCode;
	}
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	public String getTxnPurpose() {
		return txnPurpose;
	}
	public void setTxnPurpose(String txnPurpose) {
		this.txnPurpose = txnPurpose;
	}
	public String getPersonalMessage() {
		return personalMessage;
	}
	public void setPersonalMessage(String personalMessage) {
		this.personalMessage = personalMessage;
	}
	
	@Override
	public String toString() {
		return "RepeatTxnResponseDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", sendMode=" + sendMode + ", programCode=" + programCode + ", recvCountryCode=" + recvCountryCode
				+ ", recvCurrencyCode=" + recvCurrencyCode + ", recvModeCode=" + recvModeCode + ", amount=" + amount
				+ ", recvNickName=" + recvNickName + ", accNo=" + accNo + ", bankName=" + bankName + ", bankBranch="
				+ bankBranch + ", swiftCode=" + swiftCode + ", bsbCode=" + bsbCode + ", achAccId=" + achAccId
				+ ", txnPurpose=" + txnPurpose + ", personalMessage=" + personalMessage + "]";
	}
	
}

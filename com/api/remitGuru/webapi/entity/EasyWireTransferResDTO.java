package com.api.remitGuru.webapi.entity;

public class EasyWireTransferResDTO extends RemitAPIResponseDTO{
	
	private String wireTxnRefNo;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendModeCode;
	private String programCode;
	private String sendAmount;
	private String emailId;
	private String loginId;
	private String sendName;
	private String fees;
	private String purpose;
	private String purposeCode;
	private String recvAmount;
	private String recvAccnumber;
	private String recvBankName;
	private String recvBankBranch;
	private String recvBankIFSC;
	private String recvName;
	private String recvAddress;
	private String recvFundAs;
	private String corrBankId;
	private String corrBankLabelCode;
	private String corrBankValueCode;
	private String wireID;
	private String wireConsent;
	
	public String getWireTxnRefNo() {
		return wireTxnRefNo;
	}
	public void setWireTxnRefNo(String wireTxnRefNo) {
		this.wireTxnRefNo = wireTxnRefNo;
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
	
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	
	public String getSendName() {
		return sendName;
	}
	public void setSendName(String sendName) {
		this.sendName = sendName;
	}
	
	public String getFees() {
		return fees;
	}
	public void setFees(String fees) {
		this.fees = fees;
	}
	
	public String getPurpose() {
		return purpose;
	}
	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}
	
	public String getPurposeCode() {
		return purposeCode;
	}
	public void setPurposeCode(String purposeCode) {
		this.purposeCode = purposeCode;
	}
	
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}

	public String getRecvAmount() {
		return recvAmount;
	}
	public void setRecvAmount(String recvAmount) {
		this.recvAmount = recvAmount;
	}
	
	public String getRecvAccnumber() {
		return recvAccnumber;
	}
	public void setRecvAccnumber(String recvAccnumber) {
		this.recvAccnumber = recvAccnumber;
	}
	
	public String getRecvBankName() {
		return recvBankName;
	}
	public void setRecvBankName(String recvBankName) {
		this.recvBankName = recvBankName;
	}
	
	public String getRecvBankBranch() {
		return recvBankBranch;
	}
	public void setRecvBankBranch(String recvBankBranch) {
		this.recvBankBranch = recvBankBranch;
	}
	
	public String getRecvBankIFSC() {
		return recvBankIFSC;
	}
	public void setRecvBankIFSC(String recvBankIFSC) {
		this.recvBankIFSC = recvBankIFSC;
	}
	
	public String getRecvName() {
		return recvName;
	}
	public void setRecvName(String recvName) {
		this.recvName = recvName;
	}
	
	public String getRecvAddress() {
		return recvAddress;
	}
	public void setRecvAddress(String recvAddress) {
		this.recvAddress = recvAddress;
	}
	
	public String getRecvFundAs() {
		return recvFundAs;
	}
	public void setRecvFundAs(String recvFundAs) {
		this.recvFundAs = recvFundAs;
	}
	
	public String getCorrBankId() {
		return corrBankId;
	}
	public void setCorrBankId(String corrBankId) {
		this.corrBankId = corrBankId;
	}
	
	public String getCorrBankLabelCode() {
		return corrBankLabelCode;
	}
	public void setCorrBankLabelCode(String corrBankLabelCode) {
		this.corrBankLabelCode = corrBankLabelCode;
	}
	
	public String getCorrBankValueCode() {
		return corrBankValueCode;
	}
	public void setCorrBankValueCoder(String corrBankValueCode) {
		this.corrBankValueCode = corrBankValueCode;
	}
	
	public String getWireID() {
		return wireID;
	}
	public void setWireID(String wireID) {
		this.wireID = wireID;
	}
	
	public String getWireConsent() {
		return wireConsent;
	}
	public void setWireConsent(String wireConsent) {
		this.wireConsent = wireConsent;
	}
	
	@Override
	public String toString() {
		return "EasyWireTransferResDTO [wireRefNo=" + wireTxnRefNo + ",sendCountryCode="+ sendCountryCode +",sendCurrencyCode="+ sendCurrencyCode +","
				+ ", recvCountryCode="+recvCountryCode+",recvCurrencyCode="+ recvCurrencyCode +",sendModeCode="+ sendModeCode +","
				+ ", programCode="+ programCode +", sendAmount="+sendAmount+",emailId="+emailId+", loginId="+ loginId +","
				+ ", sendName="+sendName+",fees="+fees+",purpose="+ purpose +",purposeCode="+ purposeCode +",recvAmount="+recvAmount+","
				+ ", recvAccnumber="+ recvAccnumber +",recvBankName="+ recvBankName +",recvBankBranch="+ recvBankBranch +","
				+ ", recvBankIFSC="+recvBankIFSC+",recvName="+recvName+",recvAddress="+recvAddress+",recvFundAs="+recvFundAs+","
				+ ",corrBankId="+corrBankId+",corrBankLabelCode="+corrBankLabelCode+",corrBankValueCode="+corrBankValueCode+", wireID="+wireID+","
				+ ",wireConsent="+ wireConsent +"]";
	}
}

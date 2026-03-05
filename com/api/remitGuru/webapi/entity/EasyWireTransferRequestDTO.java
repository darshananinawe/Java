package com.api.remitGuru.webapi.entity;

public class EasyWireTransferRequestDTO extends RemitAPIRequestDTO {

	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendModeCode;
	private String programCode;
	private String sendAmount;
	private String txnRefNo;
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
	private String status;
	private String consent;
	private String personalMsg;
	private String pageTracker;
	private String mainPage;
	private String actionPage;
	private String confirmPage;
	private String submitButton;
	private String emailSent;
	private String print_;
	private String userIpAddress;
	private String marketCommu;
	private String utmKey1;
	private String utmValue1;
	private String utmKey2;
	private String utmValue2;
	private String utmKey3;
	private String utmValue3;
	private String wireID;
	private String wireConsent;
	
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

	public String getTxnRefNo() {
		return txnRefNo;
	}
	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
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
	
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
	public String getConsent() {
		return consent;
	}
	public void setConsent(String consent) {
		this.consent = consent;
	}
	
	public String getPersonalMsg() {
		return personalMsg;
	}
	public void setPersonalMsg(String personalMsg) {
		this.personalMsg = personalMsg;
	}
	
	public String getPageTracker() {
		return pageTracker;
	}
	public void setPageTracker(String pageTracker) {
		this.pageTracker = pageTracker;
	}
	
	public String getMainPage() {
		return mainPage;
	}
	public void setMainPage(String mainPage) {
		this.mainPage = mainPage;
	}
	
	public String getActionPage() {
		return actionPage;
	}
	public void setActionPage(String actionPage) {
		this.actionPage = actionPage;
	}
	
	public String getConfirmPage() {
		return confirmPage;
	}
	public void setConfirmPage(String confirmPage) {
		this.confirmPage = confirmPage;
	}
	
	public String getSubmitButton() {
		return submitButton;
	}
	public void setSubmitButton(String submitButton) {
		this.submitButton = submitButton;
	}
	
	public String getEmailSent() {
		return emailSent;
	}
	public void setEmailSent(String emailSent) {
		this.emailSent = emailSent;
	}
	
	public String getPrint_() {
		return print_;
	}
	public void setPrint_(String print_) {
		this.print_ = print_;
	}
	
	public String getUserIpAddress() {
		return userIpAddress;
	}
	public void setUserIpAddress(String userIpAddress) {
		this.userIpAddress = userIpAddress;
	}
	
	public String getMarketCommu() {
		return marketCommu;
	}
	public void setMarketCommu(String marketCommu) {
		this.marketCommu = marketCommu;
	}
	
	public String getUtmKey1() {
		return utmKey1;
	}
	public void setUtmKey1(String utmKey1) {
		this.utmKey1 = utmKey1;
	}
	
	public String getUtmValue1() {
		return utmValue1;
	}
	public void setUtmValue1(String utmValue1) {
		this.utmValue1 = utmValue1;
	}
	
	public String getUtmKey2() {
		return utmKey2;
	}
	public void setUtmKey2(String utmKey2) {
		this.utmKey2 = utmKey2;
	}
	
	public String getUtmValue2() {
		return utmValue2;
	}
	public void setUtmValue2(String utmValue2) {
		this.utmValue2 = utmValue2;
	}
	
	public String getUtmKey3() {
		return utmKey3;
	}
	public void setUtmKey3(String utmKey3) {
		this.utmKey3 = utmKey3;
	}
	
	public String getUtmValue3() {
		return utmValue3;
	}
	public void setUtmValue3(String utmValue3) {
		this.utmValue3 = utmValue3;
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
		return "WireRequestDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode + ","
				+ ", recvCountryCode=" + recvCountryCode + "," + ", recvCurrencyCode=" + recvCurrencyCode +","
				+ " sendModeCode=" + sendModeCode + ", programCode=" + programCode + ", sendAmount=" + sendAmount
				+ ", txnRefNo=" + txnRefNo + ", emailId=" + emailId + ", loginId="+ loginId +", sendName=" + sendName + ", "
				+ "fees=" + fees + ", purpose=" + purpose + ", purposeCode=" + purposeCode +", recvAmount = "
				+ recvAmount+", recvAccnumber="+ recvAccnumber +", recvBankName="+ recvBankName +",recvBankBranch"
				+ recvBankBranch +", recvBankIFSC="+ recvBankIFSC +",recvName="+ recvName +",recvAddress="+ recvAddress +","
				+ ",recvFundAs="+recvFundAs+",corrBankId="+corrBankId+",corrBankLabelCode="+corrBankLabelCode+","
				+ ",corrBankValueCode="+corrBankValueCode+",status="+status+",consent="+consent+","
				+ ", personalMsg=" +personalMsg+ ", pageTracker= "+ pageTracker +", mainPage=" +mainPage+ ","
				+ ", actionPage="+ actionPage +", confirmPage="+ confirmPage +", submitButton="+ submitButton +", emailSent="+ emailSent +","
				+ ", print_ = "+ print_ +", userIpAddress="+ userIpAddress +", marketCommu="+ marketCommu +", utmKey1="+ utmKey1 +","
				+ ", utmValue1="+utmValue1+", utmKey2= "+utmKey2+", utmValue2="+utmValue2+", utmKey3="+ utmKey3 +","
				+ ", utmValue3="+ utmValue3 +", wireID="+wireID+", wireConsent="+ wireConsent +"]";
		
	}
}

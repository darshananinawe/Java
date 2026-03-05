package com.api.remitGuru.webapi.entity;

public class TrackTransferResponseDTO extends RemitAPIResponseDTO {

	private String statusCode;
	private String statusDescription;
	private String userStatusDescription;
	private String userActionRequired;
	private String userDisplayStatus;
	private String actionRequired;
	private String displayStatus;
	private String expectedDeliveryDate;
	private String expectedDeliveryDate_tz;
	private String rgtn;
	private String txnRefNo;
	private String sendModeCode;
	private String programCode;
	private String programName;
	private String pictograph;
	
	private String picto1Text;
	private String picto2Text;
	private String picto3Text;
	private String picto4Text;
	private String payDate;
	private String payDateTZ;
	private String bookingDate;
	private String sendCountry;
	private String recvCountry;
	private String viaTransactionId;
	private String wiseTransactionId;
	private String vkycStatus;
	private String subStatusCode;
	private String paymentId;
	private String userId;
	private String sendUserId;
	private String extRefNo;
	private String senderLoginId;
	private String recvNickName;
	
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getSendUserId() {
		return sendUserId;
	}

	public void setSendUserId(String sendUserId) {
		this.sendUserId = sendUserId;
	}

	public String getExtRefNo() {
		return extRefNo;
	}

	public void setExtRefNo(String extRefNo) {
		this.extRefNo = extRefNo;
	}

	public String getSenderLoginId() {
		return senderLoginId;
	}

	public void setSenderLoginId(String senderLoginId) {
		this.senderLoginId = senderLoginId;
	}

	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}

	public String getPayDateTZ() {
		return payDateTZ;
	}

	public void setPayDateTZ(String payDateTZ) {
		this.payDateTZ = payDateTZ;
	}

	public String getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(String bookingDate) {
		this.bookingDate = bookingDate;
	}

	public String getSendCountry() {
		return sendCountry;
	}

	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	public String getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(String statusCode) {
		this.statusCode = statusCode;
	}

	public String getStatusDescription() {
		return statusDescription;
	}

	public void setStatusDescription(String statusDescription) {
		this.statusDescription = statusDescription;
	}

	public String getUserStatusDescription() {
		return userStatusDescription;
	}

	public void setUserStatusDescription(String userStatusDescription) {
		this.userStatusDescription = userStatusDescription;
	}

	public String getActionRequired() {
		return actionRequired;
	}

	public void setActionRequired(String actionRequired) {
		this.actionRequired = actionRequired;
	}

	public String getDisplayStatus() {
		return displayStatus;
	}

	public void setDisplayStatus(String displayStatus) {
		this.displayStatus = displayStatus;
	}

	public String getExpectedDeliveryDate() {
		return expectedDeliveryDate;
	}

	public void setExpectedDeliveryDate(String expectedDeliveryDate) {
		this.expectedDeliveryDate = expectedDeliveryDate;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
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

	public String getProgramName() {
		return programName;
	}

	public void setProgramName(String programName) {
		this.programName = programName;
	}

	public String getPictograph() {
		return pictograph;
	}

	public void setPictograph(String pictograph) {
		this.pictograph = pictograph;
	}	

	public String getPicto1Text() {
		return picto1Text;
	}

	public void setPicto1Text(String picto1Text) {
		this.picto1Text = picto1Text;
	}

	public String getPicto2Text() {
		return picto2Text;
	}

	public void setPicto2Text(String picto2Text) {
		this.picto2Text = picto2Text;
	}

	public String getPicto3Text() {
		return picto3Text;
	}

	public void setPicto3Text(String picto3Text) {
		this.picto3Text = picto3Text;
	}

	public String getPicto4Text() {
		return picto4Text;
	}

	public void setPicto4Text(String picto4Text) {
		this.picto4Text = picto4Text;
	}

	public String getPayDate() {
		return payDate;
	}

	public void setPayDate(String payDate) {
		this.payDate = payDate;
	}

	public String getExpectedDeliveryDate_tz() {
		return expectedDeliveryDate_tz;
	}

	public void setExpectedDeliveryDate_tz(String expectedDeliveryDate_tz) {
		this.expectedDeliveryDate_tz = expectedDeliveryDate_tz;
	}
	
	public String getUserActionRequired() {
		return userActionRequired;
	}

	public void setUserActionRequired(String userActionRequired) {
		this.userActionRequired = userActionRequired;
	}

	public String getUserDisplayStatus() {
		return userDisplayStatus;
	}

	public void setUserDisplayStatus(String userDisplayStatus) {
		this.userDisplayStatus = userDisplayStatus;
	}

	public String getViaTransactionId() {
		return viaTransactionId;
	}

	public void setViaTransactionId(String viaTransactionId) {
		this.viaTransactionId = viaTransactionId;
	}

	public String getWiseTransactionId() {
		return wiseTransactionId;
	}

	public void setWiseTransactionId(String wiseTransactionId) {
		this.wiseTransactionId = wiseTransactionId;
	}

	public String getVkycStatus() {
		return vkycStatus;
	}

	public void setVkycStatus(String vkycStatus) {
		this.vkycStatus = vkycStatus;
	}
	
	public String getSubStatusCode() {
		return subStatusCode;
	}

	public void setSubStatusCode(String subStatusCode) {
		this.subStatusCode = subStatusCode;
	}

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	@Override
	public String toString() {
		return "TrackTransferResponseDTO [statusCode=" + statusCode + ", statusDescription=" + statusDescription
				+ ", userStatusDescription=" + userStatusDescription + ", userActionRequired=" + userActionRequired
				+ ", userDisplayStatus=" + userDisplayStatus + ", actionRequired=" + actionRequired + ", displayStatus="
				+ displayStatus + ", expectedDeliveryDate=" + expectedDeliveryDate + ", expectedDeliveryDate_tz="
				+ expectedDeliveryDate_tz + ", rgtn=" + rgtn + ", txnRefNo=" + txnRefNo + ", sendModeCode="
				+ sendModeCode + ", programCode=" + programCode + ", programName=" + programName + ", pictograph="
				+ pictograph + ", picto1Text=" + picto1Text + ", picto2Text=" + picto2Text + ", picto3Text="
				+ picto3Text + ", picto4Text=" + picto4Text + ", payDate=" + payDate + ", payDateTZ=" + payDateTZ
				+ ", bookingDate=" + bookingDate + ", sendCountry=" + sendCountry + ", recvCountry=" + recvCountry
				+ ", viaTransactionId=" + viaTransactionId + ", wiseTransactionId=" + wiseTransactionId + ", vkycStatus=" + vkycStatus + ", subStatusCode = "+ subStatusCode + ", paymentId=" + paymentId 
				 + ", userId=" + userId  + ", sendUserId=" + sendUserId  + ", extRefNo=" + extRefNo  + ", senderLoginId=" + senderLoginId  + ", recvNickName=" + recvNickName 
				+"]";
	}
}

package com.api.remitGuru.webapi.entity;

public class ViAmericaCountryRequestDTO extends RemitAPIRequestDTO {

	private String viaIdToken;
	private String loginId;

	private String idCountry;
	private String stateOrigin;
	private String amountToSend;
	private String idDelivery;

	private String idpayout;
	private String currencyMode;

	private String recipientuuid;// idRecipient;
	private String idSenderGlobal;// sender id;

	private String recipientName;
	private String couponCode;
	private String state;
	private String customerType;
	private String senderuuid;
	private String idPayment;	
	private String checkLimitExceed;
	private String idState;
	private String city;
	private String checkAvailCoupon;
	private String sendCurrency;
	private String recvCurrency;
	private String checkMinLimit;
	private String recvCountry;

	public String getViaIdToken() {
		return viaIdToken;
	}

	public void setViaIdToken(String viaIdToken) {
		this.viaIdToken = viaIdToken;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getStateOrigin() {
		return stateOrigin;
	}

	public void setStateOrigin(String stateOrigin) {
		this.stateOrigin = stateOrigin;
	}

	public String getAmountToSend() {
		return amountToSend;
	}

	public void setAmountToSend(String amountToSend) {
		this.amountToSend = amountToSend;
	}

	public String getRecipientuuid() {
		return recipientuuid;
	}

	public void setRecipientuuid(String recipientuuid) {
		this.recipientuuid = recipientuuid;
	}

	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}

	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}

	public String getIdCountry() {
		return idCountry;
	}

	public void setIdCountry(String idCountry) {
		this.idCountry = idCountry;
	}

	public String getIdDelivery() {
		return idDelivery;
	}

	public void setIdDelivery(String idDelivery) {
		this.idDelivery = idDelivery;
	}

	public String getIdpayout() {
		return idpayout;
	}

	public void setIdpayout(String idpayout) {
		this.idpayout = idpayout;
	}

	public String getCurrencyMode() {
		return currencyMode;
	}

	public void setCurrencyMode(String currencyMode) {
		this.currencyMode = currencyMode;
	}

	public String getRecipientName() {
		return recipientName;
	}

	public void setRecipientName(String recipientName) {
		this.recipientName = recipientName;
	}

	public String getCouponCode() {
		return couponCode;
	}

	public void setCouponCode(String couponCode) {
		this.couponCode = couponCode;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}
	
	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

	public String getSenderuuid() {
		return senderuuid;
	}

	public void setSenderuuid(String senderuuid) {
		this.senderuuid = senderuuid;
	}

	public String getIdPayment() {
		return idPayment;
	}

	public void setIdPayment(String idPayment) {
		this.idPayment = idPayment;
	}

	public String getCheckLimitExceed() {
		return checkLimitExceed;
	}

	public void setCheckLimitExceed(String checkLimitExceed) {
		this.checkLimitExceed = checkLimitExceed;
	}

	public String getIdState() {
		return idState;
	}

	public void setIdState(String idState) {
		this.idState = idState;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
	
	public String getCheckAvailCoupon() {
		return checkAvailCoupon;
	}

	public void setCheckAvailCoupon(String checkAvailCoupon) {
		this.checkAvailCoupon = checkAvailCoupon;
	}

	public String getSendCurrency() {
		return sendCurrency;
	}

	public void setSendCurrency(String sendCurrency) {
		this.sendCurrency = sendCurrency;
	}

	public String getRecvCurrency() {
		return recvCurrency;
	}

	public void setRecvCurrency(String recvCurrency) {
		this.recvCurrency = recvCurrency;
	}

	public String getCheckMinLimit() {
		return checkMinLimit;
	}

	public void setCheckMinLimit(String checkMinLimit) {
		this.checkMinLimit = checkMinLimit;
	}

	public String getRecvCountry() {
		return recvCountry;
	}

	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}

	@Override
	public String toString() {
		return "ViAmericaCountryRequestDTO [viaIdToken=" + viaIdToken + ", loginId=" + loginId + ", idCountry=" + idCountry + ", stateOrigin=" + stateOrigin + ", amountToSend=" + amountToSend + ", idDelivery=" + idDelivery + ", idpayout=" + idpayout + ", currencyMode=" + currencyMode + ", recipientuuid=" + recipientuuid + ", idSenderGlobal="
				+ idSenderGlobal + ", recipientName=" + recipientName + ", couponCode=" + couponCode + ",state=" + state + ", customerType=" + customerType + ", senderuuid=" + senderuuid + ", idPayment=" + idPayment + ",checkLimitExceed=" + checkLimitExceed + ", idState=" + idState + ", city=" + city + ", checkAvailCoupon=" + checkAvailCoupon + ", checkMinLimit=" + checkMinLimit + ", recvCountry=" + recvCountry + "]";
	}
}

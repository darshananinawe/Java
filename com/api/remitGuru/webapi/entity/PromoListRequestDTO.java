package com.api.remitGuru.webapi.entity;

public class PromoListRequestDTO extends RemitAPIRequestDTO {

	private String loginId;
	private String promoEvent;
	private String rgtn;
	private String promoAmount;
	private String promoCode;
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String sendModeCode;
	private String recvModeCode;
	private String programCode;
	private String sendRoleId;
	private String recvNickName;

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getPromoEvent() {
		return promoEvent;
	}

	public void setPromoEvent(String promoEvent) {
		this.promoEvent = promoEvent;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getPromoAmount() {
		return promoAmount;
	}

	public void setPromoAmount(String promoAmount) {
		this.promoAmount = promoAmount;
	}

	public String getPromoCode() {
		return promoCode;
	}

	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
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

	public String getRecvModeCode() {
		return recvModeCode;
	}

	public void setRecvModeCode(String recvModeCode) {
		this.recvModeCode = recvModeCode;
	}

	public String getProgramCode() {
		return programCode;
	}

	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}

	public String getSendRoleId() {
		return sendRoleId;
	}

	public void setSendRoleId(String sendRoleId) {
		this.sendRoleId = sendRoleId;
	}

	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}

	@Override
	public String toString() {
		return "PromoListRequestDTO [loginId=" + loginId + ", promoEvent=" + promoEvent + ", rgtn=" + rgtn
				+ ", promoAmount=" + promoAmount + ", promoCode=" + promoCode + ", sendCountryCode=" + sendCountryCode
				+ ", sendCurrencyCode=" + sendCurrencyCode + ", recvCountryCode=" + recvCountryCode
				+ ", recvCurrencyCode=" + recvCurrencyCode + ", sendModeCode=" + sendModeCode + ", recvModeCode="
				+ recvModeCode + ", programCode=" + programCode + ", sendRoleId=" + sendRoleId + ", recvNickName="
				+ recvNickName + "]";
	}
	
}

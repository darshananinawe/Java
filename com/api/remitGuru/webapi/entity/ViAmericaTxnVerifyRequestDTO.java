package com.api.remitGuru.webapi.entity;

public class ViAmericaTxnVerifyRequestDTO extends RemitAPIRequestDTO {

	private String viaIdToken;
	private String loginId;

	// for txn verification
	private String idSenderGlobal;
	private String countryReceiver;
	private String amount;
	private String payer;
	private String state;
	private String nickName;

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

	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}

	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}

	public String getCountryReceiver() {
		return countryReceiver;
	}

	public void setCountryReceiver(String countryReceiver) {
		this.countryReceiver = countryReceiver;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getPayer() {
		return payer;
	}

	public void setPayer(String payer) {
		this.payer = payer;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}
	
	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	@Override
	public String toString() {
		return "ViAmericaTxnVerifyRequestDTO [viaIdToken=" + viaIdToken + ", loginId=" + loginId + ", idSenderGlobal=" + idSenderGlobal + ", countryReceiver=" + countryReceiver + ", amount=" + amount + ", payer=" + payer + ", state=" + state + ", nickName=" + nickName + "]";
	}

}

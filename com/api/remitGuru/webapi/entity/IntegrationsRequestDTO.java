package com.api.remitGuru.webapi.entity;

public class IntegrationsRequestDTO extends RemitAPIRequestDTO {
	
	private String webhookName;
	private String redirectUrl;
	private String triggerOn;
	private String accessToken;
	private String profileId;
	private String kycReviewId;
	private String loginId;
	private String registrationCode;
	private String rgtn;
	private String transferId;
	private String subscription_id;
	private String state;
	private String decision;
	private String txnCount;
	
	public String getWebhookName() {
		return webhookName;
	}

	public void setWebhookName(String webhookName) {
		this.webhookName = webhookName;
	}

	public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	public String getTriggerOn() {
		return triggerOn;
	}

	public void setTriggerOn(String triggerOn) {
		this.triggerOn = triggerOn;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getProfileId() {
		return profileId;
	}

	public void setProfileId(String profileId) {
		this.profileId = profileId;
	}

	public String getKycReviewId() {
		return kycReviewId;
	}

	public void setKycReviewId(String kycReviewId) {
		this.kycReviewId = kycReviewId;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getRegistrationCode() {
		return registrationCode;
	}

	public void setRegistrationCode(String registrationCode) {
		this.registrationCode = registrationCode;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getTransferId() {
		return transferId;
	}

	public void setTransferId(String transferId) {
		this.transferId = transferId;
	}

	public String getSubscription_id() {
		return subscription_id;
	}

	public void setSubscription_id(String subscription_id) {
		this.subscription_id = subscription_id;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getDecision() {
		return decision;
	}

	public void setDecision(String decision) {
		this.decision = decision;
	}

	public String getTxnCount() {
		return txnCount;
	}

	public void setTxnCount(String txnCount) {
		this.txnCount = txnCount;
	}

	@Override
	public String toString() {
		return "IntegrationsRequestDTO [webhookName=" + webhookName + ", redirectUrl=" + redirectUrl + ", triggerOn=" + triggerOn + ", accessToken=" + accessToken + ", profileId=" + profileId + ", kycReviewId=" + kycReviewId + ", loginId=" +  loginId + ", registrationCode=" + registrationCode + ", rgtn=" + rgtn + ", transferId=" + transferId + ", subscription_id=" + subscription_id + ", state=" + state + ", decision=" + decision + ", txnCount" + txnCount + "]";
	}
}

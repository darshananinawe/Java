package com.api.remitGuru.webapi.entity;

public class RIBLoginRequestDTO extends RemitAPIRequestDTO {

	private String ribToken;
	private String ribUserId;
	private String ribChannelId;
	private String mtiuserid;
	private String leadId;
	private String homeUrl;
	private String verifyUrl;
	private String custId;

	public String getRibToken() {
		return ribToken;
	}

	public void setRibToken(String ribToken) {
		this.ribToken = ribToken;
	}

	public String getRibUserId() {
		return ribUserId;
	}

	public void setRibUserId(String ribUserId) {
		this.ribUserId = ribUserId;
	}

	public String getRibChannelId() {
		return ribChannelId;
	}

	public void setRibChannelId(String ribChannelId) {
		this.ribChannelId = ribChannelId;
	}

	public String getMtiuserid() {
		return mtiuserid;
	}

	public void setMtiuserid(String mtiuserid) {
		this.mtiuserid = mtiuserid;
	}

	public String getLeadId() {
		return leadId;
	}

	public void setLeadId(String leadId) {
		this.leadId = leadId;
	}

	public String getHomeUrl() {
		return homeUrl;
	}

	public void setHomeUrl(String homeUrl) {
		this.homeUrl = homeUrl;
	}

	public String getVerifyUrl() {
		return verifyUrl;
	}

	public void setVerifyUrl(String verifyUrl) {
		this.verifyUrl = verifyUrl;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}
	
	@Override
	public String toString() {
		return "RIBLoginRequestDTO [ribToken=" + ribToken + ", ribUserId=" + ribUserId + ", ribChannelId="
				+ ribChannelId + ", mtiuserid=" + mtiuserid + ", leadId=" + leadId + ", homeUrl=" + homeUrl
				+ ", verifyUrl=" + verifyUrl + ", custId=" + custId + "]";
	}

}

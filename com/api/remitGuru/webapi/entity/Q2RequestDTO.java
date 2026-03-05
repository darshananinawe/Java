package com.api.remitGuru.webapi.entity;

public class Q2RequestDTO extends RemitAPIRequestDTO {

	private String accessToken;

	private String userName; // userName == loginName

	// for transaction
	private String loginName;
	private String toAccount;
	private String fromAccount;
	private String amount;
	private String authorize;
	private String desc;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getLoginName() {
		return loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}

	public String getToAccount() {
		return toAccount;
	}

	public void setToAccount(String toAccount) {
		this.toAccount = toAccount;
	}

	public String getFromAccount() {
		return fromAccount;
	}

	public void setFromAccount(String fromAccount) {
		this.fromAccount = fromAccount;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getAuthorize() {
		return authorize;
	}

	public void setAuthorize(String authorize) {
		this.authorize = authorize;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	@Override
	public String toString() {
		return "Q2RequestDTO [accessToken=" + accessToken + ", userName=" + userName + ", loginName=" + loginName + ", toAccount=" + toAccount + ", fromAccount=" + fromAccount + ", amount=" + amount + ", authorize=" + authorize + ", description=" + desc + "]";
	}

}

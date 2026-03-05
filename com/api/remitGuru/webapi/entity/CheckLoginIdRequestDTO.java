package com.api.remitGuru.webapi.entity;

public class CheckLoginIdRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String accountNo;
	private String existingUserId;
	private String checkEmailId;

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	
	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	
	public String getExistingUserId() {
		return existingUserId;
	}
	
	public void setExistingUserId(String existingUserId) {
		this.existingUserId = existingUserId;
	}

	public String getCheckEmailId() {
		return checkEmailId;
	}

	public void setCheckEmailId(String checkEmailId) {
		this.checkEmailId = checkEmailId;
	}

	@Override
	public String toString() {
		return "CheckLoginIdRequestDTO [loginId=" + loginId + ", accountNo=" + accountNo + ", "
				+ "existingUserId=" + existingUserId + ", checkEmailId=" + checkEmailId + "]";
	}	
}

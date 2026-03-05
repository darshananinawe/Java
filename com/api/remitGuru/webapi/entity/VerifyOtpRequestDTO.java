package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class VerifyOtpRequestDTO extends RemitAPIRequestDTO {

	private String verificationToken;
	private String otpType;
	private String otp;
	private String accountNo;
	private String amount;
	private String mobileNo;
	private String mobilePhoneCode;

	@UpperCase
	private String nickName;
	
	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getOtpType() {
		return otpType;
	}

	public void setOtpType(String otpType) {
		this.otpType = otpType;
	}

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public String getVerificationToken() {
		return verificationToken;
	}

	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}
	
	@Override
	public String toString() {
		return "VerifyOtpRequestDTO [verificationToken=" + verificationToken + ", otpType=" + otpType + ", otp=" + otp
				+ ", accountNo=" + accountNo + ", amount=" + amount + ", mobileNo=" + mobileNo + ", mobilePhoneCode="
				+ mobilePhoneCode + ", nickName=" + nickName + "]";
	}

}

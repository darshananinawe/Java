package com.api.remitGuru.webapi.entity;

public class VerifyRequestDTO extends RemitAPIRequestDTO {

	private String verificationToken;
	private String otpOption;
	private String otpService;
	private String emailVeriFlag;
	private String param1;
	private String param2;
	
	public String getOtpOption() {
		return otpOption;
	}

	public void setOtpOption(String otpOption) {
		this.otpOption = otpOption;
	}

	public String getVerificationToken() {
		return verificationToken;
	}

	public void setVerificationToken(String verificationToken) {
		this.verificationToken = verificationToken;
	}
	
	public String getOtpService() {
		return otpService;
	}

	public void setOtpService(String otpService) {
		this.otpService = otpService;
	}
	
	public String getEmailVeriFlag() {
		return emailVeriFlag;
	}

	public void setEmailVeriFlag(String emailVeriFlag) {
		this.emailVeriFlag = emailVeriFlag;
	}	

	public String getParam1() {
		return param1;
	}

	public void setParam1(String param1) {
		this.param1 = param1;
	}

	public String getParam2() {
		return param2;
	}

	public void setParam2(String param2) {
		this.param2 = param2;
	}

	@Override
	public String toString() {
		return "VerifyRequestDTO [verificationToken=" + verificationToken + ", otpOption=" + otpOption + ", otpService="
				+ otpService + ", emailVeriFlag=" + emailVeriFlag + "]";
	}

}

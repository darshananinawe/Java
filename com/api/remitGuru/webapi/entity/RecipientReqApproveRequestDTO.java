package com.api.remitGuru.webapi.entity;

public class RecipientReqApproveRequestDTO extends RemitAPIRequestDTO{
	
	private String rmId;
	private String recordToken;
	private String aprroveFlag;
	private String nickName;
	private String otpOption;
	
	public String getNickName() {
		return nickName;
	}
	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	public String getRmId() {
		return rmId;
	}
	public void setRmId(String rmId) {
		this.rmId = rmId;
	}
	public String getRecordToken() {
		return recordToken;
	}
	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}
	public String getAprroveFlag() {
		return aprroveFlag;
	}
	public void setAprroveFlag(String aprroveFlag) {
		this.aprroveFlag = aprroveFlag;
	}
	public String getOtpOption() {
		return otpOption;
	}
	public void setOtpOption(String otpOption) {
		this.otpOption = otpOption;
	}
	
	@Override
	public String toString() {
		return "RecipientReqApproveRequestDTO [rmId=" + rmId + ", recordToken=" + recordToken + ", aprroveFlag="
				+ aprroveFlag + ", nickName=" + nickName + ", otpOption=" + otpOption + "]";
	}

}

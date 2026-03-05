package com.api.remitGuru.webapi.entity;

public class GetCallBackRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId;
	private String callDate;
	private String callTime;
	private String remark;
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getCallDate() {
		return callDate;
	}
	public void setCallDate(String callDate) {
		this.callDate = callDate;
	}
	public String getCallTime() {
		return callTime;
	}
	public void setCallTime(String callTime) {
		this.callTime = callTime;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	@Override
	public String toString() {
		return "GetCallBackRequestDTO [loginId=" + loginId + ", callDate=" + callDate + ", callTime=" + callTime
				+ ", remark=" + remark + "]";
	}
}

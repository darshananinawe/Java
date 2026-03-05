package com.api.remitGuru.webapi.entity;

public class RegulatoryPurposeRequestDTO extends RemitAPIRequestDTO {

	private String recvCountryCode;
	private String purposeCode;
	private String nickName;
	private String purposeId;
	private String keyword;

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public String getPurposeId() {
		return purposeId;
	}

	public void setPurposeId(String purposeId) {
		this.purposeId = purposeId;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	
	public String getPurposeCode() {
		return purposeCode;
	}

	public void setPurposeCode(String purposeCode) {
		this.purposeCode = purposeCode;
	}

	@Override
	public String toString() {
		return "PurposeListRequestDTO [recvCountryCode=" + recvCountryCode + ", purposeCode=" + purposeCode
				+ ", nickName=" + nickName + ", purposeId=" + purposeId + ", keyword=" + keyword + "]";
	}
	
}

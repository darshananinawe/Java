package com.api.remitGuru.webapi.entity;

public class PurposeListRequestDTO extends RemitAPIRequestDTO {

	private String recvCountryCode;
	private String purposeCode;
	private String nickName;
	private String purposeId;
	private String keyword;
	private String customerType;
	private String recvType;
	private String accType;

	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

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

	public String getRecvType() {
		return recvType;
	}

	public void setRecvType(String recvType) {
		this.recvType = recvType;
	}

	public String getAccType() {
		return accType;
	}

	public void setAccType(String accType) {
		this.accType = accType;
	}

	@Override
	public String toString() {
		return "PurposeListRequestDTO [recvCountryCode=" + recvCountryCode + ", purposeCode=" + purposeCode
				+ ", nickName=" + nickName + ", purposeId=" + purposeId + ", keyword=" + keyword + ", customerType="
				+ customerType + ", recvType=" + recvType + ",accType=" + accType + "]";
	}
}

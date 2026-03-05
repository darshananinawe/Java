package com.api.remitGuru.webapi.entity;

public class ACHAccountListRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String favouriteFlag;
	private String startIndex;
	private String recordsPerRequest;
	private String recvNickName;
	private String statusFlag;
	private String isSameBank;

	public String getIsSameBank() {
		return isSameBank;
	}
	public void setIsSameBank(String isSameBank) {
		this.isSameBank = isSameBank;
	}
	public String getStatusFlag() {
		return statusFlag;
	}
	public void setStatusFlag(String statusFlag) {
		this.statusFlag = statusFlag;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getRecvNickName() {
		return recvNickName;
	}
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	public String getFavouriteFlag() {
		return favouriteFlag;
	}
	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}
	public String getStartIndex() {
		return startIndex;
	}
	public void setStartIndex(String startIndex) {
		this.startIndex = startIndex;
	}
	public String getRecordsPerRequest() {
		return recordsPerRequest;
	}
	public void setRecordsPerRequest(String recordsPerRequest) {
		this.recordsPerRequest = recordsPerRequest;
	}
	@Override
	public String toString() {
		return "ACHAccountListRequestDTO [countryCode=" + countryCode + ", favouriteFlag=" + favouriteFlag
				+ ", startIndex=" + startIndex + ", recordsPerRequest=" + recordsPerRequest + ", recvNickName="
				+ recvNickName + ", statusFlag=" + statusFlag + ", isSameBank=" + isSameBank + "]";
	}
	
}

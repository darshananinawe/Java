package com.api.remitGuru.webapi.entity;

public class UserDocUploadTxnRequestDTO extends RemitAPIRequestDTO {

	private String srduId;
	private String rgtn;
	private String userRefIdInfo;
	
	public String getUserRefIdInfo() {
		return userRefIdInfo;
	}

	public void setUserRefIdInfo(String userRefIdInfo) {
		this.userRefIdInfo = userRefIdInfo;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getSrduId() {
		return srduId;
	}

	public void setSrduId(String srduId) {
		this.srduId = srduId;
	}

	@Override
	public String toString() {
		return "UserDocUploadTxnRequestDTO [srduId=" + srduId + ", rgtn=" + rgtn + ", userRefIdInfo=" + userRefIdInfo
				+ "]";
	}

}

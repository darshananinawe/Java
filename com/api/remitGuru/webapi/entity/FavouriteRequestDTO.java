package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class FavouriteRequestDTO extends RemitAPIRequestDTO {

	private String favouriteFlag;

	@UpperCase
	private String nickName;
	private String rgtn;
	private String rptRefNo;

	public String getRptRefNo() {
		return rptRefNo;
	}

	public void setRptRefNo(String rptRefNo) {
		this.rptRefNo = rptRefNo;
	}

	private String recordToken;

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getFavouriteFlag() {
		return favouriteFlag;
	}

	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public String getRecordToken() {
		return recordToken;
	}

	public void setRecordToken(String recordToken) {
		this.recordToken = recordToken;
	}

	@Override
	public String toString() {
		return "FavouriteRequestDTO [favouriteFlag=" + favouriteFlag + ", nickName=" + nickName + ", rgtn=" + rgtn
				+ ", rptRefNo=" + rptRefNo + ", recordToken=" + recordToken + "]";
	}

}

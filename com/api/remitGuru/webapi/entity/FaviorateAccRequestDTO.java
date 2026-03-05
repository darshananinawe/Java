package com.api.remitGuru.webapi.entity;

public class FaviorateAccRequestDTO extends RemitAPIRequestDTO {
	
	private String favouriteFlag;
	private String sendAccId;
	
	public String getFavouriteFlag() {
		return favouriteFlag;
	}
	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}
	public String getSendAccId() {
		return sendAccId;
	}
	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}
	
	@Override
	public String toString() {
		return "FaviorateAccRequestDTO [favouriteFlag=" + favouriteFlag + ", sendAccId=" + sendAccId + "]";
	}
	
}

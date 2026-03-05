package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class ReceiverNickNameRequestDTO extends RemitAPIRequestDTO {

	@UpperCase
	private String nickName;
	private String search;
	private String recordToken;

	public String getSearch() {
		return search;
	}

	public void setSearch(String search) {
		this.search = search;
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
		return "ReceiverNickNameRequestDTO [nickName=" + nickName + ", search=" + search + ", recordToken="
				+ recordToken + "]";
	}

}

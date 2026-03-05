package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class SenderBankAccNickNameRequestDTO extends RemitAPIRequestDTO{
	@UpperCase
	private String nickName;

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
	
	@Override
	public String toString() {
		return "CheckSenderAccNicknameRequestDTO [nickName=" + nickName + "]";
	}	
}

package com.api.remitGuru.webapi.entity;

public class LoginCountResponseDTO {
	
	String count;

	public String getCount() {
		return count;
	}

	public void setCount(String count) {
		this.count = count;
	}

	@Override
	public String toString() {
		return "LoginCountResponseDTO [count=" + count + "]";
	}
}

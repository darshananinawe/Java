package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

public class RefreshTokenRequestDTO  extends RemitAPIRequestXSSByPassDTO {
	
	@NotNull
	@NotEmpty
	private String token;

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	@Override
	public String toString() {
		return "RefreshTokenRequestDTO [token=" + token + "]";
	}
}

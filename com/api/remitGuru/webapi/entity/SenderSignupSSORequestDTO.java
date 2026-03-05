package com.api.remitGuru.webapi.entity;

public class SenderSignupSSORequestDTO extends RemitAPIRequestDTO {

	private String requestData;
	private String username;
	private String password;
	private String origin;
	private String token;

	public String getRequestData() {
		return requestData;
	}

	public void setRequestData(String requestData) {
		this.requestData = requestData;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getOrigin() {
		return origin;
	}

	public void setOrigin(String origin) {
		this.origin = origin;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	@Override
	public String toString() {
		return "SenderSignupSSORequestDTO [requestData=" + requestData + ", username=" + username + ", password=" + password + ", origin=" + origin + ", token=" + token + "]";
	}

}

package com.api.oneRemit.msad.auth;

public class Auth {

	String username;
	String password;
	String secret;
	String clientId;
	String grantType = "password";
	String scope;
	String tenant;
	String host;
	String port;
	String groupId;

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public String getPort() {
		return port;
	}

	public void setPort(String port) {
		this.port = port;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public String getSecret() {
		return secret;
	}

	public String getClientId() {
		return clientId;
	}

	public String getGrantType() {
		return grantType;
	}

	public String getScope() {
		return scope;
	}

	public String getTenant() {
		return tenant;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	@Override
	public String toString() {
		return "Auth [username=" + username + ", clientId=" + clientId
				+ ", grantType=" + grantType + ", scope=" + scope + ", tenant=" + tenant + ", host=" + host + ",port=" + port + ", groupId="
				+ groupId + "]";
	}

}
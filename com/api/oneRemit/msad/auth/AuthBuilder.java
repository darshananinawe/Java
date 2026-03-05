package com.api.oneRemit.msad.auth;

public class AuthBuilder {

	Auth auth = null;

	public AuthBuilder() {
		this.auth = new Auth();
	}

	public Auth build() {
		return this.auth;
	}

	public AuthBuilder username(String username) {
		this.auth.username = username;
		return this;
	}

	public AuthBuilder tenant(String tenant) {
		this.auth.tenant = tenant;
		return this;
	}

	public AuthBuilder scope(String scope) {
		this.auth.scope = scope;
		return this;
	}

	public AuthBuilder clientId(String clientId) {
		this.auth.clientId = clientId;
		return this;
	}

	public AuthBuilder clientSecret(String clientSecret) {
		this.auth.secret = clientSecret;
		return this;
	}

	public AuthBuilder password(String password) {
		this.auth.password = password;
		return this;
	}
	
	
	public AuthBuilder host(String host) {
		this.auth.host = host;
		return this;
	}
	
	public AuthBuilder port(String port) {
		this.auth.port = port;
		return this;
	}

	public AuthBuilder groupId(String groupId) {
		this.auth.port = groupId;
		return this;
	}
}
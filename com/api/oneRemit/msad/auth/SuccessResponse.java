package com.api.oneRemit.msad.auth;

public class SuccessResponse implements ADResponse {
	private String token_type;
	private String scope;
	private String expires_in;
	private String ext_expires_in;
	private String access_token;
	private String id_token;

	public SuccessResponse() {
	}

	public String getToken_type() {
		return token_type;
	}

	public String getScope() {
		return scope;
	}

	public String getExpires_in() {
		return expires_in;
	}

	public String getExt_expires_in() {
		return ext_expires_in;
	}

	public String getAccess_token() {
		return access_token;
	}

	public void setToken_type(String token_type) {
		this.token_type = token_type;
	}

	public void setScope(String scope) {
		this.scope = scope;
	}

	public void setExpires_in(String expires_in) {
		this.expires_in = expires_in;
	}

	public void setExt_expires_in(String ext_expires_in) {
		this.ext_expires_in = ext_expires_in;
	}

	public void setAccess_token(String access_token) {
		this.access_token = access_token;
	}	

	public String getId_token() {
		return id_token;
	}

	public void setId_token(String id_token) {
		this.id_token = id_token;
	}
	
	@Override
	public String toString() {
		return "SuccessResponse [token_type=" + token_type + ", scope=" + scope + ", expires_in=" + expires_in
				+ ", ext_expires_in=" + ext_expires_in + ", access_token=" + access_token + ", id_token=" + id_token
				+ "]";
	}

	@Override
	public int code() {
		return 200;
	}

}
package com.api.remitGuru.webapi.entity;

public class YodleeAccountStatusRequestDTO extends RemitAPIRequestDTO {
	
	private String achAccId;

	public String getAchAccId() {
		return achAccId;
	}
	
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}

	@Override
	public String toString() {
		return "YodleeAccountStatusRequestDTO [achAccId=" + achAccId + "]";
	}

}

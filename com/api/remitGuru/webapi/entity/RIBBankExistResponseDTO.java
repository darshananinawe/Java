package com.api.remitGuru.webapi.entity;

public class RIBBankExistResponseDTO extends RemitAPIResponseDTO {
	
	String isBankExist;
	private String isUserConsentSubmitted;

	public String getIsBankExist() {
		return isBankExist;
	}

	public void setIsBankExist(String isBankExist) {
		this.isBankExist = isBankExist;
	}

	public String getIsUserConsentSubmitted() {
		return isUserConsentSubmitted;
	}

	public void setIsUserConsentSubmitted(String isUserConsentSubmitted) {
		this.isUserConsentSubmitted = isUserConsentSubmitted;
	}

	@Override
	public String toString() {
		return "RIBBankExistResponseDTO [isBankExist=" + isBankExist + ", isUserConsentSubmitted="
				+ isUserConsentSubmitted + "]";
	}
}

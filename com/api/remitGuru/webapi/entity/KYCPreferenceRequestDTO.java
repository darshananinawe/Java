package com.api.remitGuru.webapi.entity;

public class KYCPreferenceRequestDTO extends RemitAPIRequestDTO {

	private String kycPreference;

	public String getKycPreference() {
		return kycPreference;
	}

	public void setKycPreference(String kycPreference) {
		this.kycPreference = kycPreference;
	}

	@Override
	public String toString() {
		return "KYCPreferenceRequestDTO [kycPreference=" + kycPreference + "]";
	}

	
}

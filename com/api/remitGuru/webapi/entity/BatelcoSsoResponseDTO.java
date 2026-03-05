package com.api.remitGuru.webapi.entity;

public class BatelcoSsoResponseDTO  extends RemitAPIResponseDTO{

	private String uid;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	@Override
	public String toString() {
		return "BatelcoSsoResponseDTO [uid=" + uid + "]";
	}
}

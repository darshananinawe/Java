package com.api.remitGuru.webapi.entity;

public class AddCompanySsoResponseDTO  extends RemitAPIResponseDTO{

	private int clientId;

	public int getClientId() {
		return clientId;
	}

	public void setClientId(int clientId) {
		this.clientId = clientId;
	}

	@Override
	public String toString() {
		return "OmneySsoResponseDTO [clientId=" + clientId + "]";
	}

}

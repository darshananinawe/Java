package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class AUBankIntegrationResponseDTO extends RemitAPIResponseDTO{
	private String CustomerResponse;
	private String AccountDetails;
	private ArrayList<?> responseData;

	public String getCustomerResponse() {
		return CustomerResponse;
	}

	public void setCustomerResponse(String customerResponse) {
		CustomerResponse = customerResponse;
	}
	
	public String getAccountDetails() {
		return AccountDetails;
	}

	public void setAccountDetails(String accountDetails) {
		AccountDetails = accountDetails;
	}

	public ArrayList<?> getResponseData() {
		return responseData;
	}

	public void setResponseData(ArrayList<?> responseData) {
		this.responseData = responseData;
	}

	@Override
	public String toString() {
		return "AUBankIntegrationResponseDTO [CustomerResponse=" + CustomerResponse + ", AccountDetails=" + AccountDetails + ", responseData=" + responseData + "]";
	}
}

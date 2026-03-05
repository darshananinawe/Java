package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;

public class PaymentModeRequestDTO extends RemitAPIRequestDTO{
	
	private String paymentMode;

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}	
	
}

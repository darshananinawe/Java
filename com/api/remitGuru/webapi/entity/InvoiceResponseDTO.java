package com.api.remitGuru.webapi.entity;

public class InvoiceResponseDTO extends RemitAPIResponseDTO {
	
	private String invoiceId;

	public String getInvoiceId() {
		return invoiceId;
	}

	public void setInvoiceId(String invoiceId) {
		this.invoiceId = invoiceId;
	}

	@Override
	public String toString() {
		return "InvoiceResponseDTO [invoiceId=" + invoiceId + "]";
	}
	
	

}

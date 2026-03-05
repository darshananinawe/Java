package com.api.remitGuru.webapi.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(value=Include.NON_NULL)
public class BenefitPaymentRequestDTO {
	public String id;
    public String trandata;
    public String status;
    

    public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
    
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTrandata() {
		return trandata;
	}

	public void setTrandata(String trandata) {
		this.trandata = trandata;
	}

	@Override
	public String toString() {
		return "BenefitPaymentRequestDTO [id=" + id + ", trandata=" + trandata + ", status=" + status + "]";
	}
}
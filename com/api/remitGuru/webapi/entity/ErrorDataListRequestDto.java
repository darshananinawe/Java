package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.validation.constraints.XSS;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@XSS
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorDataListRequestDto   extends RemitAPIRequestDTO{

	
	private String groupId;
	
	private String procPartner;
	
	private String errorCode;
	
	private String errorDesc;
	
	public String getProcPartner() {
		return procPartner;
	}

	public void setProcPartner(String procPartner) {
		this.procPartner = procPartner;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorDesc() {
		return errorDesc;
	}

	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}

	@Override
	public String toString() {
		return "ErrorDataListRequestDto [procPartner=" + procPartner
				+ ", errorCode=" + errorCode + ", errorDesc=" + errorDesc + "]";
	}

	
	
	
	
}

package com.api.remitGuru.webapi.validation.validator;

import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;

public class SiteValidationException extends Throwable {

	private static final long serialVersionUID = 1L;
	private RemitAPIResponseDTO data;
	
	public SiteValidationException(RemitAPIResponseDTO remitAPIRespDTO) {
		this.data=remitAPIRespDTO;
	}
	
	@Override
	public String getMessage() {
		return null;
	}
	
	public RemitAPIResponseDTO getData() {return this.data;}

}

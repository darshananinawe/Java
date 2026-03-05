package com.api.remitGuru.webapi.validation.validator;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;

public class SiteValidationExceptionMapper implements ExceptionMapper<SiteValidationException> {

	@Override
	public Response toResponse(SiteValidationException exception) {
		RemitAPIResponseDTO siteValidationResponse = exception.getData();
		return Response.status(200).entity(siteValidationResponse).build();
	}

}

package com.api.oneRemit.webapi;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.api.oneRemit.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.component.util.Logger;

public class XMLJAXBExceptionMapper implements ExceptionMapper<XMLJAXBException> {

	@Override
	public Response toResponse(XMLJAXBException exception) {

		Logger.log(exception.getMessage(), "Encrypt.java", "Encrypt", exception, Logger.CRITICAL);
		
		RemitAPIResponseDTO response = new RemitAPIResponseDTO();

		response.setErrorCode("400");
		response.setErrorMessage(exception.getMessage());
		response.setStatus("F");

		return Response.status(500).entity(response).build();

	}
}
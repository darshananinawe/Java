package com.api.remitGuru.webapi.validation.constraints;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;

public class ResourceNotFoundExceptionMapper implements ExceptionMapper<NotFoundException>{

	
	@Override
	public Response toResponse(NotFoundException exception) {
	
		exception.printStackTrace();
		RemitAPIResponseDTO response = new RemitAPIResponseDTO();
		response.setErrorCode("400");
		response.setErrorMessage(exception.getMessage().replaceAll("^(.*?: )(.*$)", "$2"));
		response.setStatus("F");
		return Response.status(400).entity(response).build();
	}

}



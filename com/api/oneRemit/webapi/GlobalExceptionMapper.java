package com.api.oneRemit.webapi;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.api.oneRemit.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.component.util.Logger;


public class GlobalExceptionMapper implements ExceptionMapper<Exception>{

	@Override
	public Response toResponse(Exception exception) {

		Logger.log(exception.getMessage(), "Encrypt.java", "Encrypt", exception, Logger.CRITICAL);
	
		RemitAPIResponseDTO response = new RemitAPIResponseDTO();	
		
		if(exception instanceof NotFoundException)
		{
			response.setErrorCode("404");
			response.setErrorMessage("Resource not found");
			response.setStatus("F");
		
			return Response.status(404).entity(response).build();
		}
		else
		{
			response.setErrorCode("500");
			response.setErrorMessage("Internal server error");
			response.setStatus("F");
			
			return Response.status(500).entity(response).build();
		}		
	}
}

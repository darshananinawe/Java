package com.api.remitGuru.webapi.validation.constraints;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;

public class GlobalExceptionMapper implements ExceptionMapper<Exception>{

	@Override
	public Response toResponse(Exception arg0) {

		Logger.log("Exception is : ", "GlobalExceptionMapper.java", "apiErrorTracker", arg0, Logger.ERROR);
		//arg0.printStackTrace();
	
		RemitAPIResponseDTO response = new RemitAPIResponseDTO();	
		
		if(arg0 instanceof NotFoundException)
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

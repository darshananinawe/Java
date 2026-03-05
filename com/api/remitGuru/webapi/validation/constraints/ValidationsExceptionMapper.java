package com.api.remitGuru.webapi.validation.constraints;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import com.api.oneRemit.benefit.ResponseObject;
import com.api.oneRemit.webapi.entity.ErrorDetail;
import com.api.oneRemit.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.filter.Benefit;

@Provider
public class ValidationsExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

	@Context
	HttpHeaders headers;

	@Context
	ResourceInfo resource;
	
	@Override
	public Response toResponse(ConstraintViolationException exception) {
		if(resource.getResourceMethod().isAnnotationPresent(Benefit.class)) {
			return Response.status(Response.Status.BAD_REQUEST).entity(prepareBenefitViolations(exception)).build();
		} else if (headers.getMediaType().isCompatible(MediaType.APPLICATION_XML_TYPE)) {
			return Response.status(Response.Status.BAD_REQUEST).entity(prepareXMLViolations(exception)).build();
		} else {
			return Response.status(Response.Status.BAD_REQUEST).entity(prepareViolations(exception)).build();
		}
	}
	
	private ResponseObject prepareBenefitViolations(ConstraintViolationException exception) {
		ResponseObject er = new ResponseObject();
		List<String >msg=new ArrayList<String>();
		int i = 0;
		for(ConstraintViolation<?> cv :  exception.getConstraintViolations())
		{
			i++;
			msg.add(i+": "+cv.getMessage()+".");
		}
		er.setStatus("ERROR-"+Response.Status.BAD_REQUEST.getStatusCode());
		er.setMessages(msg);
		er.setData("{}");
		return er;
	}

	public List<?> prepareViolations(ConstraintViolationException exception) {

		ArrayList<Map<String, String>> msg = new ArrayList<>();

		for (ConstraintViolation<?> cv : exception.getConstraintViolations()) {

			Map<String, String> errorData = new HashMap<String, String>();
			errorData.put("field", (StreamSupport.stream(cv.getPropertyPath().spliterator(), false)
					.reduce((first, second) -> second).orElse(null) + ""));
			errorData.put("error", (StreamSupport.stream(cv.getPropertyPath().spliterator(), false)
					.reduce((first, second) -> second).orElse(null) + " " + cv.getMessage())); // (String)pairs.getValue());

			msg.add(errorData);
		}

		return msg;
	}

	public RemitAPIResponseDTO prepareXMLViolations(ConstraintViolationException exception) {

		ArrayList<ErrorDetail> msg = new ArrayList<ErrorDetail>();

		for (ConstraintViolation<?> cv : exception.getConstraintViolations()) {

			String field = StreamSupport.stream(cv.getPropertyPath().spliterator(), false)
					.reduce((first, second) -> second).orElse(null) + "";

			String message = StreamSupport.stream(cv.getPropertyPath().spliterator(), false)
					.reduce((first, second) -> second).orElse(null) + " " + cv.getMessage();

			ErrorDetail errorData = new ErrorDetail(field, message);
			msg.add(errorData);
		}
		RemitAPIResponseDTO response = new RemitAPIResponseDTO();
		response.setErrorList(msg);
		return response;
	}
}

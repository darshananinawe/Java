package com.api.remitGuru.webapi.controller;

import static javax.ws.rs.core.Response.ok;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import javax.ejb.Stateless;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.api.remitGuru.webapi.entity.CSRFRequest;
import com.api.remitGuru.webapi.filter.CsrfRequired;
import com.api.remitGuru.webapi.service.CSRFTokenGenerator;

@Stateless
@Path("/")
public class CSRFTokenController {

	Logger log = Logger.getLogger(CSRFTokenController.class.getName());

	@POST
	@Path("/csrf-test")
	@CsrfRequired
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response test(CSRFRequest request) {

		return ok().entity(request).build();
	}

	@POST
	@Path("/csrf-token")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateCSRFToken( CSRFRequest request) {
		String csrfToken = new CSRFTokenGenerator().generateCSRFToken(request);
		Map<String, String> csrfResponse = new HashMap<>();
		csrfResponse.put("csrf-token", csrfToken);
		return ok().entity(csrfResponse).build();
	}
}

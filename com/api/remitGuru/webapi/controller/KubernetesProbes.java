package com.api.remitGuru.webapi.controller;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

import com.api.remitGuru.webapi.filter.PermitAll;

@Path("/health")
public class KubernetesProbes {

	@GET
	@Path("/readiness")
	@PermitAll
	public Response readiness() {
		return Response.ok().build();
	}
	
	@GET
	@PermitAll
	@Path("/liveliness")
	public Response liveliness() {
		return Response.ok().build();
	}
}

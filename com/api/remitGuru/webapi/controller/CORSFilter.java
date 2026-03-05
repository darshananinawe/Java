package com.api.remitGuru.webapi.controller;

import java.io.IOException;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;

import com.api.remitGuru.component.util.EnvProperties;

@Provider
public class CORSFilter implements ContainerResponseFilter {

   @Override
   public void filter(final ContainerRequestContext requestContext,
                      final ContainerResponseContext cres) throws IOException {
	   
      cres.getHeaders().add("Access-Control-Allow-Origin", EnvProperties.getPropertyValue("allowedOrigins")); //"*");  //String allowedOrigins = EnvProperties.getPropertyValue("allowedOrigins");
      cres.getHeaders().add("Access-Control-Allow-Headers", "origin, content-type, accept, authorization");
      cres.getHeaders().add("Access-Control-Allow-Credentials", "true");
      cres.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, HEAD"); //OPTIONS,
      cres.getHeaders().add("Access-Control-Max-Age", "1209600");
   }

}
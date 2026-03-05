package com.api.remitGuru.webapi.filter;

import java.io.IOException;
import java.lang.reflect.Method;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import org.jboss.resteasy.core.ResourceMethodInvoker;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.security.AuthenticationProvider;
import com.api.remitGuru.webapi.security.BenefitJWTAuthenticationProvider;
import com.api.remitGuru.webapi.security.JWTAuthenticationProvider;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class SecurityJWTTokenFilter implements ContainerRequestFilter {

	static String authenticationDisabled = EnvProperties.getValue("AUTHENTICATION-DISABLED");

	private AuthenticationProvider authenticationProvider;
	
	@Context
    private ResourceInfo resourceInfo; // set by JAX-RS implementation

	public SecurityJWTTokenFilter() {
	}

	@Override
	public void filter(ContainerRequestContext context) throws IOException {

		Method method = null;
		try {
			// Exclude authentication for public endpoints
			ResourceMethodInvoker methodInvoker = (ResourceMethodInvoker) context.getProperty("org.jboss.resteasy.core.ResourceMethodInvoker");
			method = methodInvoker.getMethod();
		} catch (Exception e) {
			method = resourceInfo.getResourceMethod(); // try to get method object the JAX-RS way
		}

		boolean authenticate = true; // Always Authenticate request Except for following

		authenticationDisabled = authenticationDisabled == null ? "FALSE" : authenticationDisabled;

		if ((method != null && method.isAnnotationPresent(PermitAll.class)) || authenticationDisabled.equals("TRUE")) {
			authenticate = false;
		}
		
		// Swagger
		// if (context.getUriInfo().getPath().endsWith("swagger.json")) {
		//	authenticate = false;
		// }
		
		if (authenticate) {

			if (method != null && method.isAnnotationPresent(Benefit.class)) {
				this.authenticationProvider = new BenefitJWTAuthenticationProvider();
				this.authenticationProvider.authenticate(context, method);
			} else {

				this.authenticationProvider = new JWTAuthenticationProvider();
				this.authenticationProvider.authenticate(context, method);
			}
		} else {
			if (context.getUriInfo().getPath().contains("/isac/")) {
				try {
					String disableISAC = EnvProperties.getValue("DISABLE_ISAC");
					if ("YES".equals(disableISAC)) {
						Logger.log("errCode : 1015\nerrMsg : ISAC DISABLED requestData : ", "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR);
						context.abortWith(Response.status(403).entity("Forbidden").build());
						// return;
					}
				} catch (Exception e) {
				}
			}
		}
	}

}

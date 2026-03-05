package com.api.remitGuru.webapi.security;

import java.lang.reflect.Method;

import javax.ws.rs.container.ContainerRequestContext;

public interface AuthenticationProvider {

	public void authenticate(ContainerRequestContext context, Method method);
}

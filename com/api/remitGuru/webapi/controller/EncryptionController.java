package com.api.remitGuru.webapi.controller;

import static javax.ws.rs.core.Response.ok;

import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.ejb.Stateless;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import com.api.remitGuru.component.util.AsymmetricEncryptionDecryption;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;

@Stateless
@Path("/")
public class EncryptionController {

	AsymmetricEncryptionDecryption security;

	public EncryptionController() {
		security = new AsymmetricEncryptionDecryption();
	}

	@GET
	@Path("/key")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response getPublicKey(@HeaderParam("Authorization") String authorization) {
		
		if (authorization == null || authorization.isEmpty()) {
			return Response.status(Status.UNAUTHORIZED).build();
		}

		try {
			String encodedUserPassword = authorization.replaceFirst("Basic ", "");

			if (authorization.startsWith("Custom")) {
				encodedUserPassword = authorization.replaceFirst("Custom ", "");
			}
			
			String usernameAndPassword = new String(Base64.getDecoder().decode(encodedUserPassword.getBytes()));

			// final StringTokenizer tokenizer = new StringTokenizer(usernameAndPassword, ":");
			// final String username = tokenizer.nextToken();
			// final String password = tokenizer.nextToken();

			// check validity
			String basicAuthCreds = EnvProperties.getPropertyValue("BASIC_AUTH_CREDS_FOR_KEY") == null ? "" : EnvProperties.getPropertyValue("BASIC_AUTH_CREDS_FOR_KEY");

			if (basicAuthCreds != null && !basicAuthCreds.isEmpty()) {
				List<String> credsFromFile = Arrays.asList(basicAuthCreds.split(","));
				if (!credsFromFile.contains(usernameAndPassword)) {
					return Response.status(Status.UNAUTHORIZED).build();
				}
			} else {
				return Response.status(Status.INTERNAL_SERVER_ERROR).build();
			}
		} catch (Exception e) {
			Logger.log("Exception in getting key : " + e,"EncryptionController.java", "getPublicKey", e, Logger.CRITICAL);
			return Response.status(Status.UNAUTHORIZED).tag("Invalid Authorization").build();
		}
		
		Map<String, String> response = new HashMap<>();

		response.put("key", security.getSharedPublicKey());

		//response.put("enc_key", RandomStringUtils.randomAlphanumeric(16));
		response.put("enc_key", UUID.randomUUID().toString().replace("-","").substring(0, 16));
		

		return ok().entity(response).build();
	}

	@GET
	@Path("/getEData")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response getEData(@HeaderParam("Authorization") String authorization) {
		
		Logger.log("in mehod : " + authorization ,"EncryptionController.java", "getPublicKey", null, Logger.INFO, "RG");
		
		if (authorization == null || authorization.isEmpty()) {
			return Response.status(Status.UNAUTHORIZED).build();
		}

		try {
			String encodedUserPassword = authorization.replaceFirst("Basic ", "");

			if (authorization.startsWith("Custom")) {
				encodedUserPassword = authorization.replaceFirst("Custom ", "");
			}
			
			String usernameAndPassword = new String(Base64.getDecoder().decode(encodedUserPassword.getBytes()));

			// final StringTokenizer tokenizer = new StringTokenizer(usernameAndPassword, ":");
			// final String username = tokenizer.nextToken();
			// final String password = tokenizer.nextToken();

			// check validity
			String basicAuthCreds = EnvProperties.getPropertyValue("BASIC_AUTH_CREDS_FOR_KEY") == null ? "" : EnvProperties.getPropertyValue("BASIC_AUTH_CREDS_FOR_KEY");

			//Logger.log("basicAuthCreds : " + basicAuthCreds + "\n usernameAndPassword : " + usernameAndPassword,"EncryptionController.java", "getPublicKey", null, Logger.INFO, "RG");
			
			if (basicAuthCreds != null && !basicAuthCreds.isEmpty()) {
				List<String> credsFromFile = Arrays.asList(basicAuthCreds.split(","));
				if (!credsFromFile.contains(usernameAndPassword)) {
					Logger.log("in if condition : " ,"EncryptionController.java", "getPublicKey", null, Logger.INFO, "RG");
					return Response.status(Status.UNAUTHORIZED).build();
				}
			} else {
				Logger.log("in else condition : " ,"EncryptionController.java", "getPublicKey", null, Logger.INFO, "RG");
				return Response.status(Status.INTERNAL_SERVER_ERROR).build();
			}
		} catch (Exception e) {
			Logger.log("Exception in getting getEData key : " + e,"EncryptionController.java", "getPublicKey", e, Logger.CRITICAL, "RG");
			return Response.status(Status.UNAUTHORIZED).tag("Invalid Authorization").build();
		}
		
		Map<String, String> response = new HashMap<>();

		response.put("key", security.getSharedPublicKey());

		//response.put("enc_key", RandomStringUtils.randomAlphanumeric(16));
		response.put("enc_key", UUID.randomUUID().toString().replace("-","").substring(0, 16));
		
		//Logger.log("response : " + response,"EncryptionController.java", "getPublicKey", null, Logger.INFO, "RG");

		//return ok().entity(response).build();
		return Response.status(200).entity(response).build();
	}
	
	@POST
	@Path("/enc-test")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response encryptedBody(EncReq request) {
		return ok().entity(request).build();
	}

	/**
	 * @param request Annotation NoEncryption at method parameter indicates, Not to
	 *                decrypt Request
	 * @return Annotation NoEncryption at method indicates, Not to encrypt Response
	 */
	@POST
	@Path("/no-enc")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response notEncryptedBody(EncReq request) {

		return ok().entity(request).build();
	}
	
	@GET
	@Path("/get-sec-key")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	@NoEncryption
	public Response getFunctionPublicKey(@HeaderParam("function-param") String authorization) {
		
		if (authorization == null || authorization.isEmpty()) {
			return Response.status(Status.UNAUTHORIZED).build();
		}

		try {
			String encodedUserPassword = authorization.replaceFirst("Base ", "");

			if (authorization.startsWith("Custom")) {
				encodedUserPassword = authorization.replaceFirst("Custom ", "");
			}
			
			String usernameAndPassword = new String(Base64.getDecoder().decode(encodedUserPassword.getBytes()));

			// final StringTokenizer tokenizer = new StringTokenizer(usernameAndPassword, ":");
			// final String username = tokenizer.nextToken();
			// final String password = tokenizer.nextToken();

			// check validity
			String basicAuthCreds = EnvProperties.getPropertyValue("BASIC_AUTH_CREDS_FOR_KEY") == null ? "" : EnvProperties.getPropertyValue("BASIC_AUTH_CREDS_FOR_KEY");

			if (basicAuthCreds != null && !basicAuthCreds.isEmpty()) {
				List<String> credsFromFile = Arrays.asList(basicAuthCreds.split(","));
				if (!credsFromFile.contains(usernameAndPassword)) {
					return Response.status(Status.UNAUTHORIZED).build();
				}
			} else {
				return Response.status(Status.INTERNAL_SERVER_ERROR).build();
			}
		} catch (Exception e) {
			Logger.log("Exception in getting key : " + e,"EncryptionController.java", "getPublicKey", e, Logger.CRITICAL);
			return Response.status(Status.UNAUTHORIZED).tag("Invalid Authorization").build();
		}
		
		Map<String, String> response = new HashMap<>();

		response.put("key", security.getSharedPublicKey());

		//response.put("enc_key", RandomStringUtils.randomAlphanumeric(16));
		response.put("enc_key", UUID.randomUUID().toString().replace("-","").substring(0, 16));
		

		return ok().entity(response).build();
	}

	static class EncReq extends RemitAPIRequestDTO{
		String userId;

		protected EncReq() {
		}

		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
		}

		@Override
		public String toString() {
			return "EncReq [userId=" + userId + "]";
		}
	}
}

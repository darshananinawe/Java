package com.api.remitGuru.webapi.security;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ResourceInfo;

import org.jboss.resteasy.core.ResourceMethodInvoker;

import com.api.remitGuru.component.util.AsymmetricEncryptionDecryption;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.SymmetricEncryptionDecryption;
import com.api.remitGuru.webapi.entity.EncryptedRequest;
import com.api.remitGuru.webapi.entity.EncryptedResponse;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class EncryptDecryptEntity {

	static String encryptionDisabled = EnvProperties.getValue("ENCRYPTION-DISABLED");
	//static String encryptionDisabled = "false";

	public static String decrypt(String requestEntity, ContainerRequestContext context, ResourceInfo resourceInfo) throws Exception {

		if (context.getMethod().equals("POST")) {

			if (encryptionDisabled != null && encryptionDisabled.equals("TRUE")) {
				return requestEntity;
			} else {
				Method method=null;
				try {
					ResourceMethodInvoker methodInvoker = (ResourceMethodInvoker) context
							.getProperty("org.jboss.resteasy.core.ResourceMethodInvoker");
					method = methodInvoker.getMethod();
				} catch (Exception e) {
					method = resourceInfo.getResourceMethod(); // try to get method object the JAX-RS way
				}

				if (method != null) {
					boolean doNotEncrypt = method.isAnnotationPresent(NoEncryption.class);
					if (doNotEncrypt)
						return requestEntity;
				}
			}
			ObjectMapper mapper = new ObjectMapper();
			EncryptedRequest encRequest = mapper.readValue(requestEntity, EncryptedRequest.class);

			// 2. Decrypt request body -> will give actual domain entity
			String identifier = encRequest.getIdentifier();
			String body = encRequest.getBody();
			
			if (body == null || identifier == null) {
				throw new RuntimeException("malformed request body. Please provide encrypted body");
			}

			String decryptedBody = decryptBody(body, identifier);

			// 3. store client key for response body encryption
			CurrentThreadRequest.set(request -> {
				request.put(RequestAttributeTypes.CLIENT_KEY, identifier);
			});
			return decryptedBody;
		}

		return requestEntity;
	}

	public static String encrypt(String responseEntity, ContainerRequestContext context, ResourceInfo resourceInfo) {

		if (encryptionDisabled != null && encryptionDisabled.equals("TRUE")) {
			return responseEntity;
		} else {
			Method method = null;
			try {
				ResourceMethodInvoker methodInvoker = (ResourceMethodInvoker) context.getProperty("org.jboss.resteasy.core.ResourceMethodInvoker");
				method = methodInvoker.getMethod();
			} catch (Exception e) {
				method = resourceInfo.getResourceMethod(); // try to get method object the JAX-RS way
			}
			if (method != null) {
				boolean doNotEncrypt = method.isAnnotationPresent(NoEncryption.class);
				if (doNotEncrypt) return responseEntity;
			}
		}
		ObjectMapper mapper = new ObjectMapper();

		String identifier = CurrentThreadRequest.get().get(RequestAttributeTypes.CLIENT_KEY);
		String body = encryptBody(responseEntity, identifier);
		try {
			return mapper.writeValueAsString(new EncryptedResponse(body));
		} catch (JsonProcessingException e) {
			return "";
		}
	}

	private static String encryptBody(String body, String identifier) {

		// Decrypt key using private RSA key of server to get AES key of client
		AsymmetricEncryptionDecryption security = new AsymmetricEncryptionDecryption();
		String key = security.decrypt(identifier);
		SymmetricEncryptionDecryption aes = new SymmetricEncryptionDecryption();

		// Encrypt fields using client shared AES key
		//String encrypted = aes.encrypt(body.getBytes(), key.substring(16).getBytes(), key.substring(0, 16).getBytes());
		String encrypted = aes.encrypt(body.getBytes(StandardCharsets.UTF_8), key.substring(16).getBytes(), key.substring(0, 16).getBytes());
		
		return encrypted;
	}

	private static String decryptBody(String body, String identifier) {

		// Decrypt key using private RSA key of server to get AES key of client
		AsymmetricEncryptionDecryption security = new AsymmetricEncryptionDecryption();
		String key = security.decrypt(identifier);
		SymmetricEncryptionDecryption aes = new SymmetricEncryptionDecryption();

		// Decrypt encrypted body using AES key

		//String decrypted = aes.decrypt(body.getBytes(), key.substring(16).getBytes(), key.substring(0, 16).getBytes());
		String decrypted = aes.decrypt(body.getBytes(StandardCharsets.UTF_8), key.substring(16).getBytes(), key.substring(0, 16).getBytes());
		
		return decrypted;
	}

}

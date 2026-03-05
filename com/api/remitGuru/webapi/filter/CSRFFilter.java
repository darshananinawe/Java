package com.api.remitGuru.webapi.filter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import com.api.remitGuru.component.util.CryptoUtils;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@Provider
@CsrfRequired
public class CSRFFilter implements ContainerRequestFilter {

	SQLRepositoryController repository = new SQLRepositoryController();

	@Override
	public void filter(ContainerRequestContext ctx) throws IOException {

		String csrfToken = ctx.getHeaderString("X-CSRF-TOKEN");
		//Logger.log("csrf token : " + csrfToken,"CSRFFilter.java","CSRFFilter",null,Logger.CONF);  //--> use for debug

		try {

			String decryptedToken = CryptoUtils.decrypt(csrfToken);
			String[] values = decryptedToken.split("~");
			LocalDateTime expirationTime = LocalDateTime.parse(values[2]);
			if (isExired(expirationTime)) {
				Logger.log("csrf token Expired: ","CSRFFilter.java","CSRFFilter",null,Logger.INFO);
				throw new RuntimeException("Token Expired");
			}

			Logger.log("csrf token Readig request : ","CSRFFilter.java","CSRFFilter",null,Logger.INFO);

			InputStream reqData = ctx.getEntityStream();
			StringBuilder requestData = new StringBuilder();

			BufferedReader in = new BufferedReader(new InputStreamReader(reqData));
			String line = null;
			while ((line = in.readLine()) != null) {
				requestData.append(line);
			}
			ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
					false);
			RemitAPIRequestDTO request = objectMapper.readValue(requestData.toString(), RemitAPIRequestDTO.class);

			Logger.log("csrf token : " + requestData.toString(),"CSRFFilter.java","CSRFFilter",null,Logger.INFO);

			if (invalidCSRFFor(request, decryptedToken)) {
				throw new RuntimeException("Invalid Token");
			}
			// Database call
			if (notFound(values[0], values[1], csrfToken, request.getSessionId())) {
				throw new RuntimeException("Token not found");
			}

			ctx.setEntityStream(new ByteArrayInputStream(requestData.toString().getBytes()));

		} catch (Exception e) {
			unAuthorizeRequest(ctx);
		}
	}

	private boolean invalidCSRFFor(RemitAPIRequestDTO request, String csrfToken) {
		String[] values = csrfToken.split("~");

		String sessionId = values[3];
		String paramName = values[4];
		String paramValue = new String(Base64.getDecoder().decode(values[5]));

		Logger.log("csrf token : sessionId check " + sessionId + "  " + request.getSessionId(),"CSRFFilter.java","CSRFFilter",null,Logger.INFO);
		Logger.log("csrf token : sessionId check " + sessionId.equals(request.getSessionId()),"CSRFFilter.java","CSRFFilter",null,Logger.INFO);
        
		Logger.log("csrf token : paramName  " + paramName,"CSRFFilter.java","CSRFFilter",null,Logger.INFO);
		Logger.log("csrf token : paramValue  " + paramValue,"CSRFFilter.java","CSRFFilter",null,Logger.INFO);
		Logger.log("csrf token : userId  " + request.getUserId() + " ? " + request.getUserId().equals(paramValue),"CSRFFilter.java","CSRFFilter",null,Logger.INFO);

		if (!sessionId.equals(request.getSessionId())) {
			return true;
		}
		if ("U".equals(paramName)) {// User Id
			return !request.getUserId().equals(paramValue);
		}

		if ("S".equals(paramName)) {// Secure Id
			// Propagate to down-stream service
			CurrentThreadRequest.set(reqAttr -> reqAttr.put(RequestAttributeTypes.CSRF_SESSIONID, paramValue));
			return false;
		}
		if ("T".equals(paramName)) {// Tracking number
			// Propagate to down-stream service
			CurrentThreadRequest.set(reqAttr -> reqAttr.put(RequestAttributeTypes.CSRF_TRACKING_NUMBER, paramValue));
			return false;
		}
		if ("L".equals(paramName)) {// Lead Id
			// Propagate to down-stream service
			CurrentThreadRequest.set(reqAttr -> reqAttr.put(RequestAttributeTypes.CSRF_LEAD_ID, paramValue));
			return false;
		}
		if ("M".equals(paramName)) {// Mobile number
			// Propagate to down-stream service
			CurrentThreadRequest.set(reqAttr -> reqAttr.put(RequestAttributeTypes.CSRF_MOBILE_NUMBER, paramValue));
			return false;
		}
		if ("E".equals(paramName)) {// Email Id
			// Propagate to down-stream service
			CurrentThreadRequest.set(reqAttr -> reqAttr.put(RequestAttributeTypes.CSRF_EMAIL_ID, paramValue));
			return false;
		}

		return true;
	}

	private boolean notFound(String groupId, String id, String token, String sessionId) {
		StringBuffer sql = new StringBuffer(
				"DELETE from CSRF_TOKEN_STORE WHERE id = ? AND token = ? AND sessionId = ?");
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<>();

		params.add(id);
		paramTypes.add(0);

		params.add(token);
		paramTypes.add(0);

		params.add(sessionId);
		paramTypes.add(0);

		try {

			int result = repository.executeQuery(sql, params, paramTypes, groupId);
			return result < 1;

		} catch (Throwable e) {
			return true;
		}
	}

	private boolean isExired(LocalDateTime expirationTime) {
		Logger.log("Espiry check ::" + expirationTime,"CSRFFilter.java","CSRFFilter",null,Logger.INFO);
		Logger.log("Espiry is before now ::" + expirationTime.isBefore(LocalDateTime.now()),"CSRFFilter.java","CSRFFilter",null,Logger.INFO);
		return expirationTime.isBefore(LocalDateTime.now());
	}

	private void unAuthorizeRequest(ContainerRequestContext ctx) {
		RemitAPIResponseDTO response = new RemitAPIResponseDTO();
		response.setStatus("F");
		response.setErrorCode("1004");
		//response.setErrorMessage("Unauthorized");
		response.setErrorMessage("Your session has expired. Please login again to continue.");
		ctx.abortWith(Response.status(401).entity(response).build());
	}

//	private String decrypt(String strToDecrypt) throws Exception {
//
//		CSRFTokenGenerator tokenGenerator = new CSRFTokenGenerator();
//		byte[] key = tokenGenerator.getSecret().getBytes("UTF-8");
//		MessageDigest sha = MessageDigest.getInstance("SHA-1");
//		key = sha.digest(key);
//		key = Arrays.copyOf(key, 16);
//		SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
//		Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5PADDING");
//		cipher.init(Cipher.DECRYPT_MODE, secretKey);
//		return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)));
//
//	}

}

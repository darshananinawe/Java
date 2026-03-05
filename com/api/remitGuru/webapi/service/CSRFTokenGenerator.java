package com.api.remitGuru.webapi.service;

import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import com.api.remitGuru.component.util.CryptoUtils;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.webapi.entity.CSRFRequest;

public class CSRFTokenGenerator {

	private SQLRepositoryController repository = new SQLRepositoryController();
	// TODO: ENV Properties
	private final String secret = "ABC1342342";

	public String generateCSRFToken(CSRFRequest request) {

		StringBuffer sql = new StringBuffer("INSERT INTO CSRF_TOKEN_STORE VALUES(?,?,?,?,?,?,?)");
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<>();

		try {

			String id = UUID.randomUUID().toString();
			LocalDateTime expirationTime = LocalDateTime.now().plus(Duration.ofSeconds(30));// Duration.ofMinutes(1)
			String sessionId = request.getSessionId();
			String paramName = request.getParamName();
			String paramValue = request.getParamValue();
			String token = CryptoUtils.encrypt(request.getGroupId(), request.getGroupId() + "~" + id + "~" + expirationTime + "~" + sessionId + "~"
					+ paramName + "~" + paramValue.trim(), getSecret());

			params.add(request.getGroupId());
			paramTypes.add(0);
			params.add(id);
			paramTypes.add(0);
			params.add(token);
			paramTypes.add(0);
			params.add(expirationTime.toString());
			paramTypes.add(0);

			params.add(sessionId);
			paramTypes.add(0);
			params.add(paramName);
			paramTypes.add(0);
			params.add(paramValue);
			paramTypes.add(0);

			int result = repository.executeQuery(sql, params, paramTypes, request.getGroupId());
			if (result > 0) {
				return token;
			} else {
				throw new RuntimeException("Unable to generate CSRF token");
			}
		} catch (Throwable e) {
			throw new RuntimeException("Unable to generate CSRF token");
		}
	}

//	String encrypt(String strToEncrypt) {
//
//		try {
//			byte[] key = getSecret().getBytes("UTF-8");
//			MessageDigest sha = MessageDigest.getInstance("SHA-1");
//			key = sha.digest(key);
//			key = Arrays.copyOf(key, 16);
//			SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
//			Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
//			cipher.init(Cipher.ENCRYPT_MODE, secretKey);
//			return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes("UTF-8")));
//		} catch (Exception e) {
//			return null;
//		}
//	}

	public String getSecret() {
		return secret;
	}

	public void setRepository(SQLRepositoryController repository) {
		this.repository = repository;
	}
}
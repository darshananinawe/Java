package com.api.remitGuru.web.controller;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.LoginResponseDTO;
import com.api.remitGuru.webapi.entity.SenderSignupSSORequestDTO;
import com.api.remitGuru.webapi.service.User;

//@WebServlet(value = "/q2/user-sso")
public class Q2SSOController extends HttpServlet {

	private static final String groupId = "Q2";
	private static final String siteOrigin = "https://stack.q2developer.com"; // get this from config file later
	private static final String expectedReferer = "https://stack.q2developer.com"; // get this from config file later

	private static final String redirectTo = "https://qaoneq2.remit.in/q2response"; // get this from config file later

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		doPost(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		Map<String, String> requestData = new HashMap<>();

		if (req.getHeaderNames() == null || req.getParameterNames() == null) {
			resp.sendRedirect(redirectTo + "?msg=INVALID_REQUEST"); // send to error page
			return;
		}

		for (Enumeration<String> headerNames = req.getHeaderNames(); headerNames.hasMoreElements();) {
			String headerName = (String) headerNames.nextElement();
			String headerValues = req.getHeader(headerName).toLowerCase();

			requestData.put(headerName, headerValues);
		}
		Logger.log("Q2SSOController headers : " + requestData, "Q2Redirection", "Q2SSOController", null, Logger.INFO, groupId);

		for (Enumeration<String> paramNames = req.getParameterNames(); paramNames.hasMoreElements();) {
			String paramName = (String) paramNames.nextElement();
			String paramValues = req.getParameter(paramName).toLowerCase();

			requestData.put(paramName, paramValues);

		}
		Logger.log("Q2SSOController headers + params : " + requestData, "Q2Redirection", "Q2SSOController", null, Logger.INFO, groupId);

		if (requestData.isEmpty()) {
			Logger.log("Q2SSOController request data empty : " + requestData, "Q2Redirection", "Q2SSOController", null, Logger.INFO, groupId);

			resp.sendRedirect(redirectTo + "?msg=INVALID_REQUEST"); // send to error page
			return;
		}

		// check if required params are present or not
		if (!requestData.containsKey("Username") || !requestData.containsKey("Password") || !requestData.containsKey("Token") || !requestData.containsKey("SAMLResponse") || !requestData.containsKey("AccountDetails") || !requestData.containsKey("Origin") || !requestData.containsKey("Referer")) {
			Logger.log("Q2SSOController required data not present : " + requestData, "Q2Redirection", "Q2SSOController", null, Logger.INFO, groupId);

			resp.sendRedirect(redirectTo + "?msg=INCOMPLETE_REQUEST"); // send to error page
			return;
		}

		String origin = requestData.get("Origin");
		if (origin == null || origin.isEmpty() || !origin.startsWith(siteOrigin)) {
			Logger.log("Q2SSOController request not coming from : " + siteOrigin + "| origin : " + origin, "Q2Redirection", "Q2SSOController", null, Logger.INFO, groupId);

			resp.sendRedirect(redirectTo + "?msg=INVALID_SERVICE_REQUESTER"); // send to error page
			return;
		}

		String referer = requestData.get("Referer");
		if (referer == null || referer.isEmpty() || !referer.startsWith(expectedReferer)) {
			Logger.log("Q2SSOController request not coming from referer : " + expectedReferer + "| referer : " + referer, "Q2Redirection", "Q2SSOController", null, Logger.INFO, groupId);

			resp.sendRedirect(redirectTo + "?msg=INVALID_SERVICE_REQUESTER"); // send to error page
			return;
		}

		SenderSignupSSORequestDTO requestDto = new SenderSignupSSORequestDTO();
		LoginResponseDTO senderSignupSSO = null;
		try {
			requestDto.setGroupId(groupId);
			requestDto.setClientId(groupId);
			requestDto.setChannelId("WEB");
			requestDto.setRequestId(generateRandomAlphanumericString(10));
			requestDto.setSessionId(generateRandomAlphanumericString(50));
			requestDto.setIpAddress(getIpAddr(req));
			requestDto.setRequestType("SENDERSSOSIGNUP");
			requestDto.setRequestData(new com.api.remitGuru.component.util.Base64Coder().encodeString(requestData.get("AccountDetails")));
			requestDto.setUserId(requestData.get("Username"));
			requestDto.setPassword(requestData.get("Password"));
			requestDto.setOrigin(requestData.get("Origin"));
			requestDto.setToken(requestData.get("Token"));

			senderSignupSSO = new User().senderSignupSSO(requestDto);
		} catch (Throwable e) {
			Logger.log("Q2SSOController senderSignupSSO : " + requestDto, "Q2Redirection", "Q2SSOController", e, Logger.INFO, groupId);
		}

		if (senderSignupSSO != null && senderSignupSSO.getStatus().equals("S") && senderSignupSSO.getUserId() != null && !senderSignupSSO.getUserId().isEmpty()) {

			StringBuilder builder = new StringBuilder(redirectTo);
			builder.append("?").append("regCountryCode=").append(senderSignupSSO.getRegCountryCode());
			builder.append("&").append("userId=").append(senderSignupSSO.getUserId());
			builder.append("&").append("token=").append(senderSignupSSO.getToken());

			resp.sendRedirect(builder.toString());
			return;
		} else {
			Logger.log("Q2SSOController singup failed : " + requestDto, "Q2Redirection", "Q2SSOController", null, Logger.INFO, groupId);

			resp.sendRedirect(redirectTo + "?msg=REGISTRATION_FAILED"); // send to error page
			return;
		}
	}

	public String getIpAddr(HttpServletRequest request) {

		String ip = request.getHeader("x-forwarded-for");
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("Proxy-Client-IP");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("WL-Proxy-Client-IP");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getRemoteAddr();
		}

		ip = (ip == null ? "" : ip);

		return ip;
	}

	public String generateRandomAlphanumericString(int targetStringLength) {
		int leftLimit = 48; // numeral '0'
		int rightLimit = 122; // letter 'z'
		SecureRandom random = new SecureRandom();
		String generatedString = random.ints(leftLimit, rightLimit + 1).filter(i -> (i <= 57 || i >= 65) && (i <= 90 || i >= 97)).limit(targetStringLength).collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
		return generatedString;
	}

}

package com.api.remitGuru.webapi.controller;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.ext.Provider;

import com.api.oneRemit.webapi.service.ISACIntegrationService;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.webapi.entity.RemitUAMRequest;
import com.api.remitGuru.webapi.entity.RemitUAMResponse;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.RemitUAMUserService;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;

@Provider
@Path("/users/uam")
public class RemitUAMUserController {

	private final RemitUAMUserService userService;

	public RemitUAMUserController() {
		this.userService = new RemitUAMUserService();
	}

	@POST
	@Path("/{groupId}")
	@PermitAll
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public RemitUAMResponse lamOperations(RemitUAMRequest request, @PathParam("groupId") String groupId) {

		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});

		Logger.log("request:" + request + " :::: groupId : " + groupId, "RemitUAMUserController.java", "RemitUAMUserService", null, Logger.INFO, groupId);
		RemitUAMResponse response = userService.lamUserOperations(request, groupId);

		// Audit table: update Response
		String lamId = request.getQueryrequest().getAccessRequest().get("lam_id");
		String emailId = request.getQueryrequest().getAccessRequest().get("user_id");
		String activity = request.getQueryrequest().getActivity();

		userService.saveResponse(response, lamId, emailId, activity, groupId);

		Logger.log("response:" + response + " :::: groupId : " + groupId, "RemitUAMUserController.java", "RemitUAMUserService", null, Logger.INFO, groupId);

		return response;

	}

	@POST
	@Path("/isac/{serviceName}")
	@PermitAll
	@NoEncryption
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public String isacServices(@PathParam("serviceName") String serviceName, @Context HttpServletRequest servletRequest, String request) {

		final String groupId = "HDFC";
		ISACIntegrationService service = new ISACIntegrationService();
		String response = "";
		String ipAddress = "";
		int logInsertResult = -1;

		try {
			if (!service.isValidRequest(request)) {
				return "Invalid Request";
			}

			ipAddress = getIpAddr(servletRequest);
			
//			String isacAllowedIPs = EnvProperties.getValue("ISAC_ALLOWED_IPS", groupId);
//			String propertyVal = new RGUtil().getPropertyValueFromDBIfAvailable(groupId, "ISAC_ALLOWED_IPS", isacAllowedIPs);
//			if (propertyVal != null) isacAllowedIPs = propertyVal;
//
//			if (isacAllowedIPs == null || isacAllowedIPs.isEmpty() || !Arrays.asList(isacAllowedIPs.split(",")).contains(ipAddress)) {
//				Logger.log("Unauthorized : ISAC_ALLOWED_IPS - " + isacAllowedIPs + "\n incoming ipAddress : " + ipAddress, "ISACService", "ISACIntegrationService", null, Logger.INFO, groupId);
//				return "Unauthorized";
//			}			

			//JSONObject duplicate = service.checkDuplicate(request);
			
			String duplicate = service.checkGetDuplicateDetails(request);
			if (duplicate != null) {
				Logger.log("Duplicate iSACTicketNo :" + serviceName + "\n request : " + request + "\n Response : " + duplicate, "ISACService", "ISACIntegrationService", null, Logger.INFO, groupId);
				return duplicate;
			}

			logInsertResult = service.logUAMRequest(serviceName, request, ipAddress);

			switch (serviceName) {
			case "createuser":
				response = service.createUser(request, ipAddress);
				break;
			case "modifyuser":
				ipAddress = getIpAddr(servletRequest);
				response = service.modifyUserDetails(request, ipAddress);
				break;
			case "resetpassword": // unused
				response = service.reset(request, "API");
				break;
			case "getinfo":
				response = service.showUserDetails(request, "getinfo").toString();
				break;
			case "enableuser":
				response = service.lockUnlockUser(request, "enable");
				break;
			case "disableuser":
				response = service.lockUnlockUser(request, "disable");
				break;
			case "deleteuser":
				response = service.lockUnlockUser(request, "delete");
				break;
			case "reopenuser": // undo delete
				response = service.lockUnlockUser(request, "reopen");
				break;
			case "unlockuser":
				response = service.lockUnlockUser(request, "unlock");
				break;
			case "lockuser":
				response = service.lockUnlockUser(request, "lock");
				break;
			case "revoke": // TODO : revoke role activity from the user
				break;
			}

			Logger.log("Inside UserInfo.....serviceName :" + serviceName + "\n request : " + request + "\n Response : " + response, "AvUtility.java", "AvUtility", null, Logger.INFO, groupId);

		} catch (Exception e) {
			Logger.log("Error in " + serviceName, "RemitUAMUserController.java", "RemitUAMUserController", e, Logger.CRITICAL, groupId);
		}

		if (response == null || response.equals(""))
			response = "Invalid Request/EndPoint";

		service.logUAMResponse(logInsertResult, response);

		return response;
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

		ip = (ip == null ? "127.0.0.1" : ip);
		return ip;
	}

}

package com.api.oneRemit.webapi.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.Provider;

import org.json.JSONObject;

import com.api.oneRemit.webapi.entity.RateRequestDTO;
import com.api.oneRemit.webapi.service.GroupExchangeRateUtil;
import com.api.remitGuru.component.util.CryptoUtils;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.HealthDaemonUtil;
import com.api.remitGuru.component.util.Integrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.LuluWebhookStatusUtil;
import com.api.remitGuru.component.util.MoneygramIntegration;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RGWhatsApp;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.AlfanowWebHookStatusUtil;
import com.api.remitGuru.web.controller.HealthDaemonController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.CustomerRiskLimitRequest;
import com.api.remitGuru.webapi.entity.DWHDataQuery;
import com.api.remitGuru.webapi.entity.IncomingWhatsAppMsg;
import com.api.remitGuru.webapi.entity.RIBIntLeadRequest;
import com.api.remitGuru.webapi.entity.RIBLeadRequest;
import com.api.remitGuru.webapi.entity.RIBLoginResponseDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.security.SignatureAuthentication;
import com.api.remitGuru.webapi.service.DWHDataService;
import com.api.remitGuru.webapi.service.Verifications;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Path("/intg")
@Provider
public class CallbackAPIController {

	public CallbackAPIController() {
	}
	
	@POST
	@Path("/{groupId}/sso")
	@PermitAll
	//@Produces(MediaType.TEXT_PLAIN) //Remove this. test only
	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response ribSSO( @PathParam("groupId") String  groupId,@QueryParam("test") String test, String request ) {
	
		// QueryParam (comma separated)  ?test=123
		// request is request body in string
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		ObjectMapper mapper = new ObjectMapper();
		
		RIBLeadRequest obj = new RIBLeadRequest();
		try 
		{
			obj = mapper.readValue(request, RIBLeadRequest.class);
		} 
		catch (IOException e) 
		{
			Logger.log(e.getMessage(), "Encrypt.java", "Encrypt", e, Logger.CRITICAL);
		}
		
		Integrations intg = new Integrations();
		
		RIBLoginResponseDTO response = intg.createRIBLeadData(obj,groupId);
		
		return Response.ok(response).build();

	}
	
	@POST
	@Path("/{groupId}/sso-int")
	@PermitAll
	//@Produces(MediaType.TEXT_PLAIN) //Remove this. test only
	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response ribSSOInternational( @PathParam("groupId") String  groupId,@QueryParam("test") String test, String request ) {
	
		// QueryParam (comma separated)  ?test=123
		// request is request body in string
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		ObjectMapper mapper = new ObjectMapper();
		
		RIBIntLeadRequest obj = new RIBIntLeadRequest();
		
		Logger.log("before parsing :" + request, "API_Integrations.java", "RIBINTERLEAD_Integrations", null, Logger.INFO,groupId);

		try 
		{
			obj = mapper.readValue(request, RIBIntLeadRequest.class);
		} 
		catch (IOException e) 
		{
			Logger.log(e.getMessage(), "Encrypt.java", "Encrypt", e, Logger.CRITICAL);
		}
		
		Logger.log("after parsing :" + obj, "API_Integrations.java", "RIBINTERLEAD_Integrations", null, Logger.INFO,groupId);

		
		Integrations intg = new Integrations();
		
		RIBLoginResponseDTO response = intg.createRIBInterLeadData(obj,groupId);
		
		//Map<String, String> ribMap = new HashMap<>();
		
		//ribMap = intg.createRIBInterLeadData(obj,groupId);
		
		return Response.ok(response).build();

	}
	
	@GET
	@Path("/{groupId}/ex-rate")
	@PermitAll
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.WILDCARD)
	public Response exchangeRate(@PathParam("groupId") String groupId) {
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		GroupExchangeRateUtil groupExchangeRateUtil = new GroupExchangeRateUtil();
		RateRequestDTO computeExRate = groupExchangeRateUtil.computeExRate(groupId);

		return Response.ok(computeExRate).build();

	}

	@POST
	@Path("{groupId}/dwh/get-data")
	@PermitAll
	@Produces(MediaType.TEXT_PLAIN) 
	@Consumes(MediaType.WILDCARD)
	public Response getDWHData(@PathParam("groupId") String groupId, String encryptedRequest ) {
	
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		DWHDataService dataService = new DWHDataService();
		DWHDataQuery request = null;

		try {
			String decrypted = CryptoUtils.decryptRequest(groupId, encryptedRequest);
			ObjectMapper mapper  = new ObjectMapper();
			request = mapper.readValue(decrypted, DWHDataQuery.class);
		}catch(Exception e) {
			return Response.status(Status.BAD_REQUEST).entity("Invalid request body. Please provide encrypted body.").build();
		}

		
		
		String response = "{";
		
		//response += "\"MessageType\": \"1210\",";
		//response += "\"ProcCode\": \""+request.getProcCode()+"\",";
		response += "\"groupId\": \""+request.getGroupId()+"\",";
		response += "\"requestId\": \""+request.getRequestId()+"\",";
		response += "\"responseId\": \""+request.getRequestId()+"\",";
		response += "\"responseType\": \""+request.getRequestType()+"\",";		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<DWHDataQuery>> violations = validator.validate(request);
		
		if(!violations.isEmpty())
		{
			String errorMessage = "";
			for (ConstraintViolation<DWHDataQuery> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
//			response.setStatus("F");
//			response.setErrorCode("2073");
//			response.setErrorMessage(errorMessage);
			response += "\"status\": \"F\",";
			response += "\"errorCode\": \"2073\",";
			response += "\"errorMessage\": \""+errorMessage+"\",";
			
			Logger.log("2073 Error in Reports Server Side Validation  : " + request + "\n errorMessage : " + errorMessage, "Reports.java", "Reports", null, Logger.CRITICAL, request.getGroupId());
			
			return Response.status(Status.BAD_REQUEST).entity(CryptoUtils.encryptResponse(groupId, response)).build();
		}
		
		
		response += "\"status\": \"S\",";
		
		int records = 0;
		
		SimpleDateFormat sdf  = new SimpleDateFormat("dd-MM-yyyy");
		long dateDiff = 0;
		
		String fromDate = request.getFromDate();
		if(null == fromDate || "".equals(fromDate)) {
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, -1);
			
			fromDate = sdf.format(cal.getTime());
		}
		
		String toDate = request.getToDate();
		if(null == toDate || "".equals(toDate)) {
			toDate = fromDate; // by default t-1 day (same day)
		}
		
		try {
			Date parsedFromDate = sdf.parse(fromDate);
			Date parsedToDate = sdf.parse(toDate);
			
			long diffInMillis = Math.abs(parsedFromDate.getTime() - parsedToDate.getTime());
			dateDiff = TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS);
			
			if(dateDiff + 1 > 7){   // Add 1 for inclusive dates
				response += "\"message\": \"Invalid range. Maximum 7 days difference allowed.\",";
			}
			
		}catch (Exception e) {
			response += "\"message\": \"Invalid date format. Use DD-MM-YYYY.\",";
		}
		

		if(dateDiff + 1 <= 7){
			ArrayList<String[]> results = dataService.executeQuery(request.getQueryName(), toDate, fromDate, request.getGroupId());
			
			if(results.size() > 1) {  // excluding column headers.
			
				ArrayList<Map<String,String>> data = dataService.mapRowsToObject(results, request.getGroupId());
				
				ObjectMapper mapper = new ObjectMapper();
				String dataStr = "[]";
				try {
					dataStr = mapper.writeValueAsString(data);
				} catch (JsonProcessingException e) {
					dataStr = "[]";
					response += "\"message\": \"Error getting records.\",";
				}
				
				response += "\"message\": \"Success.\",";
				response += "\"responseData\": " +dataStr +",";
				records = data.size();
				
			} else {
				response += "\"message\": \"No records found.\",";
				
			}
		}
		
		response += "\"count\": \""+records+"\"}";
		
		//Logger.log("DWH queryname :" + request.getQueryName() + ": response : " + (response.length() > 5000 ? response.substring(0,5000) : response), "DWHDataService.java", "DWHDataService", null, Logger.DEBUG, request.getGroupId());
		
		return Response.ok().entity(CryptoUtils.encryptResponse(groupId, response)).build();

	}
	
	/*@POST
	@Path("/firco-trust-callback-response1")
	@PermitAll
	@Produces(MediaType.APPLICATION_XML)
	@Consumes(MediaType.APPLICATION_XML)
	public Response updateFircoTrustResponse1(@Valid FircoCallbackRequestDTO fircoReqDto) {
		
		String groupId = "" ;
		
		try
		{
		   groupId = fircoReqDto.getTrn().split("~")[0];
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in splitting groupid ", "API_Verifications.java", "Verifications", t, Logger.CRITICAL);
		}
		
		Logger.log("inside /firco-trust-callback-response  : "+fircoReqDto.toString() + " groupId : "+groupId, "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<FircoCallbackRequestDTO>> violations = validator.validate(fircoReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<FircoCallbackRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			Logger.log("inside violations.isEmpty()  : ", "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
			
			return null;
		}
		
		boolean result = new Verifications().updateFircoTrustCallBackResponse(fircoReqDto, groupId);
		
		Logger.log("result : "+result, "API_Verifications.java", "Verifications", null, Logger.INFO,groupId);
		
		if(result) {
			return  Response.ok().build();
		}else {
			return Response.status(Status.INTERNAL_SERVER_ERROR).build();
		}
		
		
	}*/
	
	@POST
	@Path("/{groupId}/firco-trust-callback-response")
	@PermitAll
	@Produces(MediaType.APPLICATION_XML)
	@Consumes("application/xml")
	public Response updateGroupFircoTrustResponse(@PathParam("groupId") String  groupId, String fircoReqString) {
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		Logger.log("inside groupId/firco-trust-callback-response  : "+groupId , "API_Verifications.java", "Verifications", null, Logger.INFO);
				
		return updateFircoTrustResponse(fircoReqString);		
	}
	
	@POST
	@Path("/firco-trust-callback-response")
	@PermitAll
	@Produces(MediaType.APPLICATION_XML)
	@Consumes("application/xml")
	public Response updateFircoTrustResponse(String fircoReqString) {
		
		Logger.log("inside /firco-trust-callback-response  : "+fircoReqString , "API_Verifications.java", "Verifications", null, Logger.INFO);
		
		
		boolean result = new Verifications().updateFircoTrustCallBackResponse(fircoReqString);
		
		Logger.log("result : "+result, "API_Verifications.java", "Verifications", null, Logger.INFO);
		
		if(result) {
			return  Response.ok().build();
		}else {
			return Response.status(Status.BAD_REQUEST).build();
		}
		
	}
	
	@POST
	@Path("/{groupId}/globalpay-callback-response")
	@PermitAll
	@Produces(MediaType.TEXT_PLAIN) //Remove this. test only
//	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response getGlobalPayCallback( @PathParam("groupId") String  groupId,@Context UriInfo uriInfo, String request ) {
	
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		MultivaluedMap<String,String> queryParameters = uriInfo.getQueryParameters();
		
		Logger.log("request query parameter : "+queryParameters, "API_CallBack.java", "GlobalPayCallBack", null, Logger.INFO,groupId);

		
		/*queryParameters.forEach((key, value) -> {
			// TODO Auto-generated method stub
			
			Logger.log("key : "+key +" value :"+value.get(0), "API_CallBack.java", "GlobalPayCallBack", null, Logger.INFO,groupId);
			
		});*/
		
        
		// QueryParam (comma separated)  ?test=123
		// request is request body in string
		
		//ObjectMapper mapper = new ObjectMapper();
//		MyObject obj = mapper.readValue(request, MyObject.class);
		
		Logger.log("request : "+request, "API_CallBack.java", "GlobalPayCallBack", null, Logger.INFO,groupId);
		
		return Response.ok("Found param with body\n"+request).build();

	}
	
	@POST
	@Path("/batelco/moneygram/webhook_status_events")
	@PermitAll
	@Produces(MediaType.TEXT_PLAIN) 
	@Consumes(MediaType.WILDCARD)
	public Response webhookStatusEvents(String apiRequest,@HeaderParam(value = "Signature") String signature) {
		
		Logger.log("Signature : "+signature+" apiRequest : "+apiRequest, "API_CallBack.java", "webhook", null, Logger.INFO,"BT");
		SignatureAuthentication sa = new SignatureAuthentication();
		MoneygramIntegration mgIntegration = new MoneygramIntegration();
		long unixTime = System.currentTimeMillis() / 1000L;
		
		String webhookSignatureEnabled = EnvProperties.getPropertyValue("WEBHOOK_SIGNATURE_ENABLED") == null ? "TRUE" : EnvProperties.getPropertyValue("WEBHOOK_SIGNATURE_ENABLED");
		
		int updateResult=-1;
		
	    if ("TRUE".equalsIgnoreCase(webhookSignatureEnabled))
	    {
	    	String destinationHost = EnvProperties.getPropertyValue("destinationhost") == null ? "" : EnvProperties.getPropertyValue("destinationhost");
	    	
	    	destinationHost = destinationHost.replaceAll("https://", "");
	    	
	    	String finalSignature= "";
			if(signature.indexOf(",") > -1)
			{
				String t= signature.split(",")[0];
				String s = signature.split(",")[1];
				
				if(t.indexOf("=") > -1)
				{
					unixTime = Long.parseLong(t.substring(t.indexOf("=")+1,t.length()));
				}
				
				if(s.indexOf("=") > -1)
				{
					finalSignature = s.substring(s.indexOf("=")+1,s.length());
				}
			}
			
			Logger.log("destinationHost : "+destinationHost+ " unixTime :"+unixTime, "API_CallBack.java", "webhook", null, Logger.INFO,"BT");
			
	    	boolean verifySignature = sa.moneygramSignatureVerify(finalSignature, unixTime, destinationHost, apiRequest,"BT");
		    
			Logger.log("verifySignature : "+verifySignature, "API_CallBack.java", "webhook", null, Logger.INFO,"BT");

		    if(verifySignature)
		    {
		    	try
		    	{
		    		updateResult=mgIntegration.updateMoneygramWebHookStatus("BT",apiRequest);
		    	}
		    	catch(Throwable t)
		    	{
		    		Logger.log("Error- updateMoneygramWebHookStatus " + updateResult, "API_CallBack.java", "webhook", t, Logger.CRITICAL, "BT");
		    	}
		    }
	    }
	    else
	    {
	    	try
	    	{
	    		updateResult=mgIntegration.updateMoneygramWebHookStatus("BT",apiRequest);
	    	}
	    	catch(Throwable t)
	    	{
	    		Logger.log("Error- updateMoneygramWebHookStatus " + updateResult, "API_CallBack.java", "webhook", t, Logger.CRITICAL, "BT");
	    	}
	    }
	    
		Logger.log("updateMoneygramWebHookStatus " + updateResult+",webhookSignatureEnabled:"+webhookSignatureEnabled, "API_CallBack.java", "webhook", null, Logger.INFO, "BT");
		
		if (updateResult>0)
		{
			return Response.ok().build();
		}
		else
		{
			return Response.status(500).entity("Internal Server Error").build();
		}

	}
	
	@POST
	@Path("/{groupId}/lulu/webhook-status-update")
	@PermitAll
	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response luluWebhookStatusUpdate(String apiRequest,@PathParam("groupId") String groupId,@HeaderParam(value = "hash") String hash) {
		
		Logger.log("groupId : "+groupId+" apiRequest : "+apiRequest+" hash : "+hash, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO,groupId);
		
		String hashsecret = EnvProperties.getPropertyValue("HASHSECRET") == null ? "" : EnvProperties.getPropertyValue("HASHSECRET");
		
		String jsonString = apiRequest+""+hashsecret;
		
		Logger.log("jsonString : "+jsonString, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO,groupId);
		
		String strSHAValue =  RGUtil.generateSHA512HashValue(jsonString);
		
		Logger.log("strSHAValue :"+strSHAValue, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO,groupId);
		
		if(hash == null || "null".equals(hash) || "".equals(hash))
		{
			Logger.log("Processing request with blank hash :"+hash, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO,groupId);
			
			LuluWebhookStatusUtil luluWebhook = new LuluWebhookStatusUtil();
			
			String statusResponse = luluWebhook.luluWebhookStatusUpdate(apiRequest, groupId);
			
			Logger.log("00 statusResponse " + statusResponse, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
			
			if("SUCCESS".equals(statusResponse))
			{
				String state = "{"+"\"state\": \"ACKNOWLEDGED\"}";
				
				return  Response.ok(state).build();
			}
			else
			{
				String state = "{"+"\"state\": \"NOT ACKNOWLEDGED\"}";
				return  Response.ok(state).build();
			}
		}
		else
		{
			Logger.log("hash is not null ", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
		
			if(strSHAValue.equals(hash)) 
			{
				LuluWebhookStatusUtil luluWebhook = new LuluWebhookStatusUtil();
				
				String statusResponse = luluWebhook.luluWebhookStatusUpdate(apiRequest, groupId);
				
				Logger.log("11 statusResponse " + statusResponse, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
				
				if("SUCCESS".equals(statusResponse))
				{
					String state = "{"+"\"state\": \"ACKNOWLEDGED\"}";
					
					return  Response.ok(state).build();
				}
				else
				{
					String state = "{"+"\"state\": \"NOT ACKNOWLEDGED\"}";
					return  Response.ok(state).build();
				}
			}
			else
			{
				return Response.status(404).entity("Invalid hash").build();
			}
		}

	}
	
	@POST
	@Path("/{groupId}/{partner}/webhook-status-update")
	@PermitAll
	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response partnerProcessingWebhookStatusUpdate(String apiRequest,@PathParam("groupId") String groupId,@PathParam("partner") String partner,@HeaderParam(value = "hash") String hash) {
		
			Logger.log("groupId : "+groupId+" apiRequest : "+apiRequest+" hash : "+hash, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO,groupId);	
			
			String jsonString = apiRequest;
			
			Logger.log("jsonString : "+jsonString, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO,groupId);
			
			String strSHAValue =  RGUtil.generateSHA512HashValue(jsonString);
			
			Logger.log("strSHAValue :"+strSHAValue, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO,groupId);
								
			AlfanowWebHookStatusUtil alfanowWebhook = new AlfanowWebHookStatusUtil();
			
			String statusResponse = "";
			if("ALN".equals(groupId) && "Fawry".equalsIgnoreCase(partner)) {
				 statusResponse = alfanowWebhook.alfanowWebhookStatusUpdateFawry(apiRequest, groupId, partner);
			}
			else if("ALN".equals(groupId) && "RemitPro".equalsIgnoreCase(partner)) {
				statusResponse = alfanowWebhook.alfanowWebhookStatusUpdateRemitPro(apiRequest, groupId, partner);
			}
			else if("ALN".equals(groupId) && "RBL".equalsIgnoreCase(partner)) {
				statusResponse = alfanowWebhook.alfanowWebhookStatusUpdateRBL(apiRequest, groupId, partner);
			}
			else if("OB".equals(groupId) && "eficyent".equalsIgnoreCase(partner)) {
				statusResponse = alfanowWebhook.efficyentWebhookStatusUpdate(apiRequest, groupId, partner);
			}
			else {
				 statusResponse = alfanowWebhook.alfanowWebhookStatusUpdate(apiRequest, groupId, partner);
			}
			
			Logger.log("00 statusResponse " + statusResponse, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			 String serverDt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);	
			 
			if(!"RBL".equalsIgnoreCase(partner)) {
				if ("SUCCESS".equals(statusResponse)) {
	
				    String state = "{"
				            + "\"status\": {"
				                + "\"statusCode\": \"200\","
				                + "\"description\": \"Success\""
				            + "},"
				            + "\"serverDt\": \"" + serverDt + "\""
				        + "}";
	
				    return Response.ok(state).build();
				} 
				else if("INVALID SIGNATURE".equals(statusResponse)) {
					String state = "{"
				            + "\"status\": {"
			                + "\"statusCode\": \"31\","
			                + "\"description\": \"Invalid Signature\""
			            + "},"
			            + "\"serverDt\": \"" + serverDt + "\""
			        + "}";
	
				    return Response.ok(state).build();
				}
				else if("NOT EXIST".equals(statusResponse)) {
					String state = "{"
				            + "\"status\": {"
				            + "\"statusCode\":\"201\","
				            + "\"description\": \"TRANSACTION DOES NOT EXIST\""
				            + "}"
							+ "}";
					return Response.ok(state).build();
				}
				else {
				    String state = "{"
				            + "\"status\": {"
			                + "\"statusCode\": \"201\","
			                + "\"description\": \"Failed\""
			            + "},"
			            + "\"serverDt\": \"" + serverDt + "\""
			        + "}";
	
				    return Response.ok(state).build();
				}
			}
			else if("ALN".equals(groupId) && "RBL".equalsIgnoreCase(partner)) {

				String msgId = "";
				String endToEndId = "";
				String partnerRefNo = "";
				String responseDateTime = "";

				try {

				    JSONObject requestJson = new JSONObject(apiRequest);

				    msgId = requestJson.getJSONObject("header").getString("msgId");

				    endToEndId = requestJson.getJSONObject("paymentInfo")
				                    .getJSONObject("identification")
				                    .getString("endToEndId");

				    partnerRefNo = requestJson.getJSONObject("paymentInfo")
				                    .getJSONObject("identification")
				                    .getString("partnerReferenceNumber");

				    responseDateTime = LocalDateTime.now()
				            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

				} catch (Exception e) {
				    Logger.log("RBL JSON Extraction Error : ",
				            "AlfanowWebHookStatusUtil.java",
				            "AlfanowWebHookStatusUtil",
				            null,
				            Logger.CRITICAL,
				            groupId);

				    return Response.ok("{"
				            + "\"status\": {"
				            + "\"code\": \"500\","
				            + "\"subCode\": \"9998\","
				            + "\"msg\": \"Technical Error\""
				            + "}"
				            + "}").build();
				}

			    if("SUCCESS".equals(statusResponse)) {

			        String state = "{"
			            + "\"header\": {"
			                + "\"msgId\": \"" + msgId + "\","
			                + "\"creationDateTime\": \"" + responseDateTime + "\""
			            + "},"
			            + "\"paymentInfo\": {"
			                + "\"identification\": {"
			                    + "\"endToEndId\": \"" + endToEndId + "\","
			                    + "\"partnerReferenceNumber\": \"" + partnerRefNo + "\""
			                + "}"
			            + "},"
			            + "\"status\": {"
			                + "\"code\": \"200\","
			                + "\"subCode\": \"0000\","
			                + "\"msg\": \"Successful\""
			            + "}"
			        + "}";

			        return Response.ok(state).build();
			    }
			    else if("INVALID AUTH".equals(statusResponse)) {
			        String state = "{"
			            + "\"header\": {"
			                + "\"msgId\": \"" + msgId + "\","
			                + "\"creationDateTime\": \"" + responseDateTime + "\""
			            + "},"
			            + "\"paymentInfo\": {"
			                + "\"identification\": {"
			                    + "\"endToEndId\": \"" + endToEndId + "\","
			                    + "\"partnerReferenceNumber\": \"" + partnerRefNo + "\""
			                + "}"
			            + "},"
			            + "\"status\": {"
			                + "\"code\": \"401\","
			                + "\"subCode\": \"1001\","
			                + "\"msg\": \"Invalid Authentication\""
			            + "}"
			        + "}";

			        return Response.ok(state).build();
			    }
			    else if("NOT EXIST".equals(statusResponse)) {
			        String state = "{"
			            + "\"header\": {"
			                + "\"msgId\": \"" + msgId + "\","
			                + "\"creationDateTime\": \"" + responseDateTime + "\""
			            + "},"
			            + "\"paymentInfo\": {"
			                + "\"identification\": {"
			                    + "\"endToEndId\": \"" + endToEndId + "\","
			                    + "\"partnerReferenceNumber\": \"" + partnerRefNo + "\""
			                + "}"
			            + "},"
			            + "\"status\": {"
			                + "\"code\": \"301\","
			                + "\"subCode\": \"9090\","
			                + "\"msg\": \"Transaction does not exist\""
			            + "}"
			        + "}";

			        return Response.ok(state).build();
			    }
			    else {
			        String state = "{"
			            + "\"header\": {"
			                + "\"msgId\": \"" + msgId + "\","
			                + "\"creationDateTime\": \"" + responseDateTime + "\""
			            + "},"
			            + "\"paymentInfo\": {"
			                + "\"identification\": {"
			                    + "\"endToEndId\": \"" + endToEndId + "\","
			                    + "\"partnerReferenceNumber\": \"" + partnerRefNo + "\""
			                + "}"
			            + "},"
			            + "\"status\": {"
			                + "\"code\": \"500\","
			                + "\"subCode\": \"9999\","
			                + "\"msg\": \"Failed\""
			            + "}"
			        + "}";

			        return Response.ok(state).build();
			    }
			}
			else {
				return Response.ok("Error").build();
			}
	}
	
	@POST
	@Path("/{groupId}/open-banking-status")
	@PermitAll
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes("text/xml")
	public Response updateOpenBankingStatus(@PathParam("groupId") String  groupId, String resString) {
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		Logger.log("inside open-banking-status :"+groupId+": resString :"+resString , "API_OpenBanking .java", "OpenBankingStatus", null, Logger.INFO);
				
		return Response.ok().build();		
	}
	
	@POST
	@Path("/individual-customer-risk-rating")
	@PermitAll
	//@Produces(MediaType.TEXT_PLAIN) //Remove this. test only
	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response individualCustomerRiskRatingV1(String request ) {
	
		// QueryParam (comma separated)  ?test=123
		// request is request body in string
		
		ObjectMapper mapper = new ObjectMapper();
		
		CustomerRiskLimitRequest obj = new CustomerRiskLimitRequest();
		
		try 
		{
			obj = mapper.readValue(request, CustomerRiskLimitRequest.class);
		} 
		catch (IOException e) 
		{
			Logger.log(e.getMessage(), "Encrypt.java", "Encrypt", e, Logger.CRITICAL);
		}
		
		Logger.log("After parsing :" + obj, "API_Integrations.java", "CustomerRiskRating", null, Logger.INFO,obj.getGroupId());
		
		Integrations intg = new Integrations();
		
		HashMap<String, String> riskDataResponse = new HashMap<String, String>();
		
		riskDataResponse = getCustomerRiskRating(obj,obj.getGroupId());
		
		String requestId="",requestType="",customerRiskScore="",totalRiskScore = "";
		
		if(null != riskDataResponse && riskDataResponse.size() > 0)
		{	
			requestId 			= riskDataResponse.get("requestId") == null ? "" : riskDataResponse.get("requestId") ;
			requestType 		= riskDataResponse.get("requestType") == null ? "" : riskDataResponse.get("requestType").trim() ;
			customerRiskScore 	= riskDataResponse.get("customerRiskScore") == null ? "High" : riskDataResponse.get("customerRiskScore") ;
			totalRiskScore 		= riskDataResponse.get("totalRiskScore") == null ? "1" : riskDataResponse.get("totalRiskScore") ;

		}

		Logger.log("Log 4 final -" + requestId+",customerRiskScore-"+customerRiskScore, "API_Integrations.java", "CustomerRiskRating", null, Logger.INFO,obj.getGroupId());


		String state="";
		
		if(!"".equalsIgnoreCase(customerRiskScore))
		{
			 state = "{"+"\"requestType\": \""+requestType+"\",";
			 state += "\"requestId\": \""+requestId+"\",";
			 state += "\"riskScore\": \""+totalRiskScore+"\",";
			 state += "\"customeRiskScore\": \""+customerRiskScore+"\"}";
			
			return  Response.ok(state).build();
		}
		else
		{
			state = "{"+"\"message\": \"RISK NOT ACKNOWLEDGED\"}";
			return  Response.ok(state).build();
		}
	}
	
	public HashMap<String, String> getCustomerRiskRating(CustomerRiskLimitRequest request, String groupId) 
	{
		HashMap<String, String> riskDataResponse = new HashMap<String, String>();

	    String PEP = "", customerType = "", productType = "", deliveryChannel = "",  jurisdiction = "", 
	           atleastOneICICIBene = "", atleastOneNonICICIBene = "",  occupation = "",channelId="",clientId="",sessionId="",ipAddress="";;

	    int customerTenure = 0, txnCount=0;
	    double txnVolume = 0.00, income=0.00 ;
	    String finalRisk = "", requestId = "", requestType = "";
	    
	    if (null != groupId && !"".equals(groupId)) 
	    {
	        requestId              = request.getRequestId() == null ? "" : request.getRequestId();
	        requestType            = request.getRequestType() == null ? "" : request.getRequestType();
	        channelId              = request.getRequestId() == null ? "" : request.getRequestId();
	        clientId             	= request.getRequestType() == null ? "" : request.getRequestType();
	        groupId              	= request.getRequestId() == null ? "" : request.getRequestId();
	        sessionId            	= request.getRequestType() == null ? "" : request.getRequestType();
	        ipAddress            	= request.getRequestType() == null ? "" : request.getRequestType();
	        PEP                  	= request.getPep() == null ? "" : request.getPep();
	        customerType         	= request.getCustomerisNewOrExisting() == null ? "New" : request.getCustomerisNewOrExisting();
	        productType          	= request.getProductType() == null ? "" : request.getProductType();
	        deliveryChannel      	= request.getDeliveryChannel() == null ? "" : request.getDeliveryChannel();
	        jurisdiction         	= request.getJurisdiction() == null ? "" : request.getJurisdiction();
	        customerTenure       	= request.getCustomerTenure() == null ? 0 : Integer.parseInt(request.getCustomerTenure());
	        atleastOneICICIBene  	= request.getAtleastOneICICIBene() == null ? "" : request.getAtleastOneICICIBene();
	        atleastOneNonICICIBene 	= request.getAtleastOneNonICICIBene() == null ? "" : request.getAtleastOneNonICICIBene();
	        occupation           	= request.getOccupation() == null ? "" : request.getOccupation();
	        txnVolume            	= request.getTxnVolume() == null ? 0.00 : Double.parseDouble(request.getTxnVolume());
	        txnCount             	= request.getTxnCount() == null ? 0 : Integer.parseInt(request.getTxnCount());
	        income               	= request.getIncome() == null ? 0.00 : Double.parseDouble(request.getIncome());
	        
	        Logger.log("Log 1 GetCustomerRiskRating Request Details: requestId- " + requestId +",requestType-"+requestType +",channelId-"+channelId+",clientId-"+clientId+",groupId-"+groupId+",sessionId-"+sessionId+",ipAddress-"+ipAddress, "CustomerRiskRating.java", "CustomerRiskRating", null, Logger.INFO,groupId);

	        riskDataResponse.put("requestId", requestId);
	        riskDataResponse.put("requestType", requestType);
	        riskDataResponse.put("groupId", groupId);

	        if ("True".equalsIgnoreCase(PEP)) 
	        {
		        riskDataResponse.put("customerRiskScore", "High");
		        return riskDataResponse;
	        } 
	        else 
	        {
	            double productTypeScore = 0, deliveryChannelScore = 0, jurisdictionScore = 0, customerTenureScore = 0,
	                   atleastOneICICIBeneScore = 0, atleastOneNonICICIBeneScore = 0, occupationScore = 0, txnVolumeScore = 0,
	                   txnCountScore = 0, incomeScore = 0;

	            //1. productType
	            if (productType.contains("M2I")) 
	            {
	                productTypeScore = 3;
	            } 
	            else 
	            {
	                productTypeScore = 1;
	            }

	            //2.deliveryChannel
	            if ("NonFace2Face".equalsIgnoreCase(deliveryChannel)) 
	            {
	                deliveryChannelScore = 3;
	            } 
	            else 
	            {
	                deliveryChannelScore = 1;
	            }

	            //3.jurisdiction
	            if ("US".equalsIgnoreCase(jurisdiction) || "united states of america".equalsIgnoreCase(jurisdiction)) 
	            {
	                jurisdictionScore = 1;
	            } 
	            else if ("India".equalsIgnoreCase(jurisdiction) ||  "IN".equalsIgnoreCase(jurisdiction)) 
	            {
	                jurisdictionScore = 2;
	            } 
	            else 
	            {
	                jurisdictionScore = 3;
	            }

	            //4.customerTenure
	            
	            if ("New".equalsIgnoreCase(customerType))
	            {
	            	customerTenureScore = 3;
	            }
	            else
	            {
	            	if (customerTenure > 5) 
	            	{
		                customerTenureScore = 1;
		            } 
	            	else if (customerTenure >= 2) 
	            	{
		                customerTenureScore = 2;
		            } 
	            	else 
	            	{
		                customerTenureScore = 3;
		            }
	            }

	            //5. ICICIBene
	            if ("Y".equalsIgnoreCase(atleastOneICICIBene)) 
	            {
	                atleastOneICICIBeneScore = 1;
	            }
	            else
	            {
	            	atleastOneICICIBeneScore = 2;
	            }

	            //6. occupation
	            if ("1".equalsIgnoreCase(occupation)) 
	            {
	                occupationScore = 1;
	            } 
	            else if ("2".equalsIgnoreCase(occupation)) 
	            {
	                occupationScore = 2;
	            } 
	            else 
	            {
	                occupationScore = 3;
	            }

	            //7. txnVolume
	            if ("New".equalsIgnoreCase(customerType))
	            {
	            	txnVolumeScore = 2;
	            }
	            else
	            {
	            	if (txnVolume > 50000) 
	            	{
		                txnVolumeScore = 3;
		            } 
	            	else if (txnVolume > 20001) 
	            	{
		                txnVolumeScore = 2;
		            } 
	            	else 
	            	{
		                txnVolumeScore = 1;
		            }
	            }

	            //8.txnCount
	            if ("New".equalsIgnoreCase(customerType))
	            {
	            	txnCountScore = 2;
	            }
	            else
	            {
	            	if (txnCount > 12) 
	            	{
	            		txnCountScore = 3;
		            } 
	            	else if (txnCount > 6) 
	            	{
	            		txnCountScore = 2;
		            } 
	            	else 
	            	{
	            		txnCountScore = 1;
		            }
	            }
	            
	            //9.income
	            if (income > 50000) 
            	{
	            	incomeScore = 1;
	            } 
            	else if (income > 20001) 
            	{
            		incomeScore = 2;
	            } 
            	else 
            	{
            		incomeScore = 3;
	            }
	            
	            //Get Weightage as per Defination
	            double productTypeWgt = 5.00,deliveryChannelWgt = 5.00,jurisdictionWgt = 5.00,
		                   customerTenureWgt = 5.00,occupationWgt = 25.00,txnVolumeWgt = 23.00,
		                   txnCountWgt = 25.00,incomeWgt = 2.00,PEPWtg = 0.0,beneficiryExitsWgt=5.00;
	            
	            ArrayList weightageResult = new ArrayList();
	            RGUserController usrCntrl = new RGUserController();
	            
				try
				{
					weightageResult = usrCntrl.getCustomerRiskScoreWeightage(groupId, customerType);
				}
				catch(Throwable t)
				{
					Logger.log("Error in AuthFilter ", "SecurityJWTTokenFilter.java", "CustomerRiskRating", t, Logger.CRITICAL,groupId);					
				}
				
				if(weightageResult != null && weightageResult.size() > 0)
				{
					String [] temp1	= (String [])weightageResult.get(0);	
					
					productTypeWgt = (temp1[0] == null || temp1[0] == "") ? 0:Double.parseDouble(temp1[1]);

					// Convert weight-related fields to double with null safety
					productTypeWgt     = (temp1[1]  == null || temp1[1].isEmpty()) ? 0 : Double.parseDouble(temp1[1]);
					deliveryChannelWgt = (temp1[2]  == null || temp1[2].isEmpty()) ? 0 : Double.parseDouble(temp1[2]);
					jurisdictionWgt    = (temp1[3]  == null || temp1[3].isEmpty()) ? 0 : Double.parseDouble(temp1[3]);
					customerTenureWgt  = (temp1[4]  == null || temp1[4].isEmpty()) ? 0 : Double.parseDouble(temp1[4]);
					beneficiryExitsWgt = (temp1[5]  == null || temp1[5].isEmpty()) ? 0 : Double.parseDouble(temp1[5]);
					occupationWgt      = (temp1[6]  == null || temp1[6].isEmpty()) ? 0 : Double.parseDouble(temp1[6]);
					txnVolumeWgt       = (temp1[7]  == null || temp1[7].isEmpty()) ? 0 : Double.parseDouble(temp1[7]);
					txnCountWgt        = (temp1[8]  == null || temp1[8].isEmpty()) ? 0 : Double.parseDouble(temp1[8]);
					incomeWgt          = (temp1[9]  == null || temp1[9].isEmpty()) ? 0 : Double.parseDouble(temp1[9]);
				}
	            
				double totalRiskScore = 0;

				// Multiply each score by its corresponding weight
				totalRiskScore += productTypeScore * productTypeWgt;
				totalRiskScore += deliveryChannelScore * deliveryChannelWgt;
				totalRiskScore += jurisdictionScore * jurisdictionWgt;
				totalRiskScore += customerTenureScore * customerTenureWgt;
				totalRiskScore += atleastOneICICIBeneScore * beneficiryExitsWgt;
				totalRiskScore += occupationScore * occupationWgt;
				totalRiskScore += txnVolumeScore * txnVolumeWgt;
				totalRiskScore += txnCountScore * txnCountWgt;
				totalRiskScore += incomeScore * incomeWgt;

				// Normalize by dividing total weight (assuming weights are percentages)
				double totalWeight = productTypeWgt + deliveryChannelWgt + jurisdictionWgt +
				                     customerTenureWgt + beneficiryExitsWgt +
				                     occupationWgt + txnVolumeWgt + txnCountWgt + incomeWgt;
				
		        Logger.log("Log 2 GetCustomerRiskRating Request Details: requestId- " + requestId +",totalWeight-"+totalWeight, "CustomerRiskRating.java", "CustomerRiskRating", null, Logger.INFO,groupId);

		        Logger.log("Log 3 GetCustomerRiskRating Request Details: requestId- " + requestId +",totalRiskScore-"+totalRiskScore, "CustomerRiskRating.java", "CustomerRiskRating", null, Logger.INFO,groupId);

				if (totalWeight > 0) 
				{
				    totalRiskScore = totalRiskScore / totalWeight;
				} 
				else 
				{
				    totalRiskScore = 3; // fallback if all weights are 0
				}
	            

	            if (totalRiskScore <= 1.5 && totalRiskScore > 0) 
	            {
	                finalRisk = "Low";
	            } 
	            else if (totalRiskScore > 1.5 && totalRiskScore <= 2.5) 
	            {
	                finalRisk = "Medium";
	            } 
	            else
	            {
	                finalRisk = "High";
	            }

	            riskDataResponse.put("customerRiskScore", finalRisk);
	            riskDataResponse.put("totalRiskScore", ""+totalRiskScore);
	            
		        Logger.log("GetCustomerRiskRating Request Details: requestId- " + requestId +",finalRisk-"+finalRisk, "CustomerRiskRating.java", "CustomerRiskRating", null, Logger.INFO,groupId);

	        }
	    } 
	    else 
	    {
	        Logger.log("Error getCustomerRiskRating - No Request Found", "CustomerRiskRating.java", "CustomerRiskRating", null, Logger.INFO,groupId);
	    }
	    
		return riskDataResponse;
	}
	
	
	@GET
	@Path("/{groupId}/{language}/get-propertyfile-data")
	@PermitAll
	@Produces(MediaType.APPLICATION_JSON)
	public Response getPropertyFileData( @PathParam("groupId") String groupId,@PathParam("language") String language) 
	{
	    StringBuilder jsonBuilder = null;

	    Logger.log("Entering getPropertyFileData()", "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);
	    Logger.log("Input Params - groupId: " + groupId + ", language: " + language, "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);

	    try 
	    {
	        String basePath = "/jbossapp/jboss-eap-7.1/Qaone/app-config-remitapp/remittance/messages";
	        Logger.log("Base path set to: " + basePath, "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);

	        String[] filePrefixes = { "PageHeaders", "FieldNames", "MenuPanelMessages" };
	        String[] languages = { language };

	        Map<String, Map<String, List<String>>> allProperties = new LinkedHashMap<>();

	        for (String lang : languages)
	        {
	            Logger.log("Processing language: " + lang, "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);

	            Map<String, List<String>> langProps = new LinkedHashMap<>();

	            for (String prefix : filePrefixes) 
	            {
	                String fileName = prefix + "_" + lang + ".properties";
	                File file = new File(basePath, fileName);
	                Logger.log("Looking for file: " + file.getAbsolutePath(), "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);

	                List<String> lines = new ArrayList<>();
	                if (file.exists())
	                {
	                    Logger.log("File found: " + fileName, "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);

	                    try (BufferedReader br = new BufferedReader(new FileReader(file))) 
	                    {
	                        String line;
	                        while ((line = br.readLine()) != null)
	                        {
	                            if (line.trim().startsWith("#"))
	                            {
	                                continue;
	                            }
	                            
	                         // Skip comments, blank lines, #,or stray comma lines
								if (line.isEmpty() || line.equals(",") || line.startsWith("#")) {
									continue;
								}
								
	                            if (line.contains("=")) {
									String[] parts = line.split("=", 2); // split only on first "="
									String key = parts[0].trim();
									String value = parts.length > 1 ? parts[1].trim() : "";
									line = "\"" + key + "\":\"" + value + "\""; // quotes here

								}
								lines.add(line);
	                        }
	                        Logger.log("File read successfully: " + fileName + " | Total lines: " + lines.size(),"CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);
	                    } 
	                    catch (IOException e) 
	                    {
	                        Logger.log("Error in reading file: " + fileName, "CallbackAPIController.java", "CallbackAPIController", e, Logger.CRITICAL);
	                    }
	                } 
	                else
	                {
	                    Logger.log("File does NOT exist: " + fileName, "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);
	                }
	                langProps.put(prefix, lines);
	            }
	            allProperties.put(lang, langProps);
	        }

	        // Build JSON
	        Logger.log("Starting JSON build", "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);

	        jsonBuilder = new StringBuilder("{\n");
	        int langCount = 0;
			
	        for (String lang : allProperties.keySet())
	        {
	            Map<String, List<String>> prefixMap = allProperties.get(lang);

	            for (String prefix : prefixMap.keySet())
	            {	               
	                List<String> lines = prefixMap.get(prefix);

					for (String line : lines)
					{
					jsonBuilder.append("      ").append(line).append(",\n");
				    }

	                jsonBuilder.append("\n");
	            }

	            langCount++;
	            if (langCount < allProperties.size()) jsonBuilder.append(",");
	            jsonBuilder.append("\n");
	
	        }		
				// Remove trailing comma before closing JSON
				int lastComma = jsonBuilder.lastIndexOf(",");
				if (lastComma != -1)
				{
					jsonBuilder.deleteCharAt(lastComma);
			    }		
	        jsonBuilder.append("}");

	      Logger.log("JSON built successfully", "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);
	    }
	    catch (Throwable t) 
	    {
	        Logger.log("Error in Returning JSON: ", "CallbackAPIController.java", "CallbackAPIController", t, Logger.CRITICAL);
	        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
	                       .entity("{\"status\":\"F\",\"error\":\"" + t.getMessage() + "\"}")
	                       .build();
	    }

	    Logger.log("Returning response", "CallbackAPIController.java", "CallbackAPIController", null, Logger.INFO);
	    return Response.ok().entity(jsonBuilder.toString()).build();
	}
		
	@POST
	@Path("/{groupId}/v1/whatsapp")
	@PermitAll
	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response IncomingWhatsAppMsgs(@PathParam("groupId") String  groupId, String request) throws Throwable {
		
		JSONObject response = new JSONObject();
		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		ObjectMapper mapper = new ObjectMapper();
		
		IncomingWhatsAppMsg obj = new IncomingWhatsAppMsg();
		try 
		{
			obj = mapper.readValue(request, IncomingWhatsAppMsg.class);
			
			obj.setGroupId(groupId);
			RGWhatsApp rGWhatsApp = new RGWhatsApp();
			rGWhatsApp.responseToMsg(obj);
			
			response.put("statusCode", "200");
			response.put("message", "success");
		} 
		catch (IOException e) 
		{
			response.put("statusCode", "500");
			response.put("message", e.getMessage());
			Logger.log(e.getMessage(), "whatsAppCallback.java", "whatsAppCallback", e, Logger.CRITICAL);
		}
		
		Logger.log("incomingWhatsAppMsg : " + request + " obj : " +obj.toString(), "whatsAppCallback.java", "whatsAppCallback", null, Logger.INFO, groupId);
		
		return Response.ok(response.toString()).build();
					
	}
	
	@POST
	@Path("{groupId}/health-daemon")
	@PermitAll
	@Produces(MediaType.TEXT_PLAIN) 
	@Consumes(MediaType.WILDCARD)
	public Response healthDaemon(@PathParam("groupId") String groupId, String encryptedRequest ) {
	
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		ArrayList healthDaemonData = new ArrayList();
		HashMap successDaemonMap = new HashMap();
		
		HealthDaemonController hdCntrl = new HealthDaemonController();
		
		String cronExpression = "", strDaemonCurrentTime = "", strDaemonStartTime = "", strDaemonEndTime = "",
		strQuery = "", strConditionOperator = "" , strDaemonLastExecutionTime = "";
		
		int txnCountDB = 0, condition1 = 0, condition2 = 0, updateResult = 0, updateMailCountResult = 0, mailSendCount = 0, timeInterval = 05;
		
		boolean isLastExecuteTimeMatch = false,isMailFailCountUpdateFlag = false;

		try
		{
			healthDaemonData = hdCntrl.getHealthQueriesList(groupId);
			
			Logger.log("Total Number of Daemons : " + healthDaemonData.size() , "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
			
			if (healthDaemonData != null && healthDaemonData.size() > 0)
			{
				for (int i = 0; i < healthDaemonData.size(); i++)
				{
					Logger.log("Daemon No: " + i +" Start", "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
					
					String[] healthDaemonTemp = (String[]) healthDaemonData.get(i);
					
					strDaemonLastExecutionTime = healthDaemonTemp[11];
					
					cronExpression = healthDaemonTemp[4];
					
					mailSendCount = Integer.parseInt(healthDaemonTemp[12]);
					
					String strVal[] = cronExpression.split(" ");
					
					if(strVal[0].equals("0"))// Execute Per Hour
					{
						strDaemonStartTime = HealthDaemonUtil.getCurrentHour() + ":00:00";
						Logger.log("cronExpression Parameter : 0 Time(Per Hour) Set in Daemon: " + strVal[0] , "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
					}
					else if(strVal[0].equals("*/15"))// Execute Per 15 min
					{
						strDaemonStartTime = HealthDaemonUtil.getCurrentHour() + ":" + HealthDaemonUtil.getCurrentMinutes(timeInterval);
						Logger.log("cronExpression Parameter : 15 Min Set in Daemon: " + strVal[0]+">>>>> strDaemonStartTime:"+strDaemonStartTime , "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
					}
					else
					{
						strDaemonStartTime = strVal[1] + ":00:00";
						Logger.log("cronExpression Parameter : 1 Time(Hrs) Set in Daemon: " + strVal[1] , "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
					}
					
					strDaemonCurrentTime = HealthDaemonUtil.getCurrentTime();
					
					strDaemonEndTime = HealthDaemonUtil.getDaemonEndTime(strDaemonStartTime,timeInterval);
					
					Logger.log("strDaemonStartTime:"+strDaemonStartTime+"	strDaemonEndTime:"+strDaemonEndTime, "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
					if(strDaemonLastExecutionTime!= null && !strDaemonLastExecutionTime.equals("null"))
					{
						isLastExecuteTimeMatch = HealthDaemonUtil.checkDaemonLastExecutionTimeMatch(strDaemonLastExecutionTime, strDaemonStartTime, strDaemonEndTime);
					}
					
					Logger.log("isLastExecuteTimeMatch :" + isLastExecuteTimeMatch, "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
	
					if(!isLastExecuteTimeMatch)
					{							
						if(HealthDaemonUtil.isTimeWith_in_Interval(strDaemonCurrentTime,strDaemonStartTime,strDaemonEndTime))
						{
							strQuery = healthDaemonTemp[10];
							txnCountDB = hdCntrl.getQueryDataList(healthDaemonTemp[14],strQuery);
							
							Logger.log("Query o/p Count : " + txnCountDB, "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
							
							//if(txnCountDB > 0 )
							{
								strConditionOperator = healthDaemonTemp[5];
								condition1 = Integer.parseInt(healthDaemonTemp[6]);
								
								if(healthDaemonTemp[7] != null && !healthDaemonTemp[7].equals(""))
								{
									condition2 = Integer.parseInt(healthDaemonTemp[7]);
								}
								
								Logger.log("Daemon Parameter are : \n Operator : " + strConditionOperator+" "+condition1+" AND "+condition2+"\n Daemon Id : "+healthDaemonTemp[0]+" : "+healthDaemonTemp[1]+"\n Query Count : "+txnCountDB, "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
								
								if(strConditionOperator.equalsIgnoreCase("Greater Than"))
								{
									if(txnCountDB > condition1)
									{						
										try
										{
											updateResult = hdCntrl.updateDaemonLastRunDate(healthDaemonTemp[0], mailSendCount, groupId);
										}
										catch(Throwable t)
										{
											Logger.log("updateDaemonLastRunDate() : \n result " + updateResult, "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL,groupId);
										}
										
										if(mailSendCount == 0)
										{
											//send Mail
											Logger.log("*** Mail Send ***", "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
											successDaemonMap.put(healthDaemonTemp[0], healthDaemonTemp[1] + "~" + healthDaemonTemp[3] + "~" + txnCountDB);									
										}
									}
									else
									{
										isMailFailCountUpdateFlag = true;
									}
								}
								else if(strConditionOperator.equalsIgnoreCase("Less Than"))
								{
									if(txnCountDB < condition1)
									{
										try
										{
											updateResult = hdCntrl.updateDaemonLastRunDate(healthDaemonTemp[0],mailSendCount, groupId);
										}
										catch(Throwable t)
										{
											Logger.log("updateDaemonLastRunDate() : \n result " + updateResult, "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL,groupId);
										}
										
										if(mailSendCount == 0)
										{
											//send Mail
											Logger.log("*** Mail Send ***", "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
											successDaemonMap.put(healthDaemonTemp[0], healthDaemonTemp[1] + "~" + healthDaemonTemp[3] + "~" + txnCountDB);									
										}								
									}
									else
									{
										isMailFailCountUpdateFlag = true;
									}
								}
								else if(strConditionOperator.equalsIgnoreCase("In Between"))
								{
									if(txnCountDB > condition1 && txnCountDB < condition2)
									{
										try
										{
											updateResult = hdCntrl.updateDaemonLastRunDate(healthDaemonTemp[0],mailSendCount, groupId);
										}
										catch(Throwable t)
										{
											Logger.log("updateDaemonLastRunDate() : \n result " + updateResult, "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL,groupId);
										}
										
										if(mailSendCount == 0)
										{
											//send Mail
											Logger.log("*** Mail Send ***", "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
											successDaemonMap.put(healthDaemonTemp[0], healthDaemonTemp[1] + "~" + healthDaemonTemp[3] + "~" + txnCountDB);									
										}
									}
									else
									{
										isMailFailCountUpdateFlag = true;
									}
								}
								else if(strConditionOperator.equalsIgnoreCase("Equals"))
								{
									if(txnCountDB == condition1)
									{
										try
										{
											updateResult = hdCntrl.updateDaemonLastRunDate(healthDaemonTemp[0],mailSendCount,groupId);
										}
										catch(Throwable t)
										{
											Logger.log("updateDaemonLastRunDate() : \n result " + updateResult, "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL,groupId);
										}
										
										if(mailSendCount == 0)
										{
											//send Mail
											Logger.log("*** Mail Send ***", "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
											successDaemonMap.put(healthDaemonTemp[0], healthDaemonTemp[1] + "~" + healthDaemonTemp[3] + "~" + txnCountDB);									
										}
									}
									else
									{
										isMailFailCountUpdateFlag = true;
									}
								}
								else if(strConditionOperator.equalsIgnoreCase("Not Equals"))
								{
									if(txnCountDB != condition1)
									{
										try
										{
											updateResult = hdCntrl.updateDaemonLastRunDate(healthDaemonTemp[0],mailSendCount,groupId);
										}
										catch(Throwable t)
										{
											Logger.log("updateDaemonLastRunDate() : \n result " + updateResult, "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL,groupId);
										}								
										
										if(mailSendCount == 0)
										{
											//send Mail
											Logger.log("*** Mail Send ***", "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
											successDaemonMap.put(healthDaemonTemp[0], healthDaemonTemp[1] + "~" + healthDaemonTemp[3] + "~" + txnCountDB);									
										}
									}
									else
									{
										isMailFailCountUpdateFlag = true;
									}
								}			
														
								if(isMailFailCountUpdateFlag)
								{
									try
									{
										updateMailCountResult = hdCntrl.updateDaemonLastRunDate(healthDaemonTemp[0],-1,groupId);
									}
									catch(Throwable t)
									{
										Logger.log("updateDaemonLastRunDate() : \n updateMailCountResult " + updateMailCountResult, "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL,groupId);
									}
								}
							}
						}
						else
						{
							Logger.log("Daemon time not match for cron pattern: "+cronExpression, "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
						}
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in Health for Group Id : " + groupId , "HealthDaemons.java", "HealthDaemons", t, Logger.CRITICAL,groupId);
		}

		Logger.log("successDaemonMap: "+successDaemonMap +" successDaemonMap size:"+successDaemonMap.size(), "HealthDaemons.java", "HealthDaemons", null, Logger.INFO,groupId);
		
		if(successDaemonMap.size() > 0)
		{
			EventHandler eh = new EventHandler();
			
			eh.setGroupId(groupId);
			eh.setEventName("ONEREMIT_ALERT_SMS");
			eh.raiseEvent();
			
			eh.setEventName("ONEREMIT_ALERT_MAIL");
			eh.raiseEvent();
		}	
		String response = "";
		
		return Response.ok().entity(CryptoUtils.encryptResponse(groupId, response)).build();

	}
}

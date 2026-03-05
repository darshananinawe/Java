package com.api.remitGuru.webapi.filter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import javax.annotation.Priority;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import org.json.JSONObject;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.FrontController;
import com.api.remitGuru.webapi.controller.RemitAPIAudit;
import com.api.remitGuru.webapi.entity.LoginResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.security.EncryptDecryptEntity;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.validation.validator.SiteValidations;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@RemitAPIAudit
@Provider
@Priority(1)
public class RemitAPIRequestFilter implements ContainerRequestFilter, ContainerResponseFilter {

	private static String validChannelIds	= EnvProperties.getPropertyValue("API_VALIDCHANNELIDS");
	private static String validClientIds	= EnvProperties.getPropertyValue("API_VALIDCLIENTDS");
	private static String COOKIES_SETTINGS	= EnvProperties.getPropertyValue("COOKIES_SETTINGS");
	
	@Context
    private ResourceInfo resourceInfo; // set by JAX-RS implementation
	
	@Context
    private HttpServletRequest httpServletRequest; // set by JAX-RS

	@Override
	public void filter(ContainerRequestContext crctx) throws IOException {

		
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.ULID, "0") //set default to 0 for postgre
			.put(RequestAttributeTypes.SESSIONID, "")
			.put(RequestAttributeTypes.GROUPID, "")
			.put(RequestAttributeTypes.LOGINID, "")			
			.put(RequestAttributeTypes.LOGINFO, "")
			.put(RequestAttributeTypes.LOGREQUESTID, "")
			.put(RequestAttributeTypes.CSRF_SESSIONID, "")			
			.put(RequestAttributeTypes.CSRF_TRACKING_NUMBER, "")
			.put(RequestAttributeTypes.CSRF_LEAD_ID, "")
			.put(RequestAttributeTypes.CSRF_MOBILE_NUMBER, "")			
			.put(RequestAttributeTypes.CSRF_EMAIL_ID, "")			
			.put(RequestAttributeTypes.CLIENT_KEY, "")
			.put(RequestAttributeTypes.AUDITTRAIL_ID, "")			
			.put(RequestAttributeTypes.WEBNAME,"")
			.put(RequestAttributeTypes.USERID,"");
		});		
		
		RemitAPIResponseDTO remitAPIRespDTO = new RemitAPIResponseDTO();
		
		//****************** Read Request Data ********************************
		InputStream reqData = crctx.getEntityStream();
		StringBuilder strBuilder = new StringBuilder();
		
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(reqData));
			String line = null;
			while ((line = in.readLine()) != null) {
				strBuilder.append(line);
			}
		} catch (Exception e) {
			
			Logger.log("Exception errCode : 2011 \nerrMsg : Error while reading request data : " + e, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.CRITICAL);
			crctx.abortWith(Response.status(400).entity("Invalid Request Data").build());
			return;
		}	
		
		String requestData = strBuilder.toString();
		//****************** Read Request Data ********************************
		
		// ************************ Decryption started ***********************************
		try 
		{
			requestData = EncryptDecryptEntity.decrypt(requestData, crctx, resourceInfo);
		} 
		catch (Exception e1) 
		{
			Logger.log("Exception errCode : 400 \nerrMsg : Error while Invalid request body : " + e1, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.CRITICAL);
			crctx.abortWith(Response.status(400).entity("Invalid request body. Provide encrypted body").build());
			return;
		}
		// ************************ Decryption ended ***********************************		
		
		//****************** Check Request Data for XSS Error ******************
		boolean xssResult = false;
		
		//Logger.log(" requestData : " + requestData+": uri path : " + crctx.getUriInfo().getPath(), "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.CRITICAL);
		
		if(!((crctx.getUriInfo().getPath().endsWith("/user-doc-upload")) || (crctx.getUriInfo().getPath().endsWith("/verify-user-transunion"))  || (crctx.getUriInfo().getPath().endsWith("verify-user-shuftipro")) || (crctx.getUriInfo().getPath().endsWith("batelco-sso")) || (crctx.getUriInfo().getPath().endsWith("add-ach-bank-accounts")) || (crctx.getUriInfo().getPath().endsWith("vi-america-linktokenexchange")) || (crctx.getUriInfo().getPath().endsWith("vi-america-add-get-bank-accounts")) || (crctx.getUriInfo().getPath().endsWith("vi-america-createlinktoken")) 
				|| (crctx.getUriInfo().getPath().endsWith("refresh-token")) || (crctx.getUriInfo().getPath().endsWith("swagger.json")) || (crctx.getUriInfo().getPath().endsWith("user-doc-upload-via")) || (crctx.getUriInfo().getPath().endsWith("vi-america-get-funding-accounts")) || (crctx.getUriInfo().getPath().endsWith("generateOTP")) || (crctx.getUriInfo().getPath().endsWith("validate-fields")) || (crctx.getUriInfo().getPath().endsWith("validate-user-fields"))))
		{
			try
			{
				xssResult = SiteValidations.checkForXSSError(requestData);
			}
			catch(Exception e)
			{
				Logger.log("Exception errCode : 2012 \nerrMsg : Error xssCheck requestData : " + requestData, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", e, Logger.CRITICAL);
			}

			if(!xssResult)
			{
				Logger.log("errCode : 2012 \nerrMsg : xssCheck Fail requestData : " + requestData, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.CRITICAL);
				//crctx.abortWith(Response.status(400).entity("Invalid value").build());
				crctx.abortWith(Response.status(400).entity(EnvProperties.getMessage("message.xss.error", SQLRepository.getDBLanguage(null))).build());
				return;
			}	
		}
		//****************** Check Request Data for XSS Error ******************
		
		//****************** Store Request Data in Table for Audit *************
		ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);	
		
		RemitAPIRequestDTO remitAPIReqDto = null;
		try
	    {
			remitAPIReqDto = objectMapper.readValue(requestData, RemitAPIRequestDTO.class);
	    }
		catch (Exception e)
		{
			Logger.log("errCode : 2013 \nerrMsg : Error in mapping requestData : " + requestData, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", e, Logger.CRITICAL);
			crctx.abortWith(Response.status(400).entity("Fields Missing in Request").build());
			return;
		}	
		
		//Thread Local
		String gId = remitAPIReqDto.getGroupId();
		String uId = remitAPIReqDto.getUserId();
		String sId = remitAPIReqDto.getSessionId();
		String wName = EnvProperties.getValue("WEB_NAME");
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, gId)
			.put(RequestAttributeTypes.SESSIONID, sId)
			.put(RequestAttributeTypes.WEBNAME,wName)
			.put(RequestAttributeTypes.USERID,uId)
			.put(RequestAttributeTypes.REQUEST_URL,crctx.getUriInfo().getAbsolutePath().toString());
		});
			
		remitAPIRespDTO.setRequestId(remitAPIReqDto.getRequestId());
		remitAPIRespDTO.setResponseType(remitAPIReqDto.getRequestType());
		remitAPIRespDTO.setGroupId(remitAPIReqDto.getGroupId());
				
		boolean isGroupIdProper = false;
		
		try
		{
			ArrayList groupIds = (ArrayList)FrontController.filterConfig.getServletContext().getAttribute("groupIds") ;
			isGroupIdProper = (groupIds != null && groupIds.size()>0 && groupIds.contains(remitAPIReqDto.getGroupId()));
		}
		catch(Throwable t)
		{							
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("1011");
			remitAPIRespDTO.setErrorMessage("Error in validating GroupId");
			Logger.log("errCode : 1011\nerrMsg : Error in in validating GroupId requestData : " + requestData, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			
			crctx.abortWith(Response.status(400).entity(remitAPIRespDTO).build());
			return;
		}
		
		if (!isGroupIdProper)
		{	
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("1012");
			remitAPIRespDTO.setErrorMessage("Invalid GroupId");
			Logger.log("errCode : 1012\nerrMsg : Invalid GroupId requestData : " + requestData, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			
			crctx.abortWith(Response.status(400).entity(remitAPIRespDTO).build());
			return;
		}	
		
		try {
			if (("HDFC".equals(gId) || "IUK".equals(gId) || "ICA".equals(gId)) && httpServletRequest != null) {
				String ip = httpServletRequest.getHeader("x-forwarded-for") == null ? "" : httpServletRequest.getHeader("x-forwarded-for");
				if (ip != null && !"".equals(ip)) {
					ip = ip.split(",")[0];
				}
				
				Logger.log("ip :" +ip+": gId :"+gId+": x-forwarded-for : "+httpServletRequest.getHeader("x-forwarded-for"), "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.INFO, remitAPIReqDto.getGroupId());

				if (ip != null && !ip.isEmpty()) remitAPIReqDto.setIpAddress(ip);
			}
		} catch (Throwable t) {
			Logger.log("Error occured while getting IP address from request.", "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		Logger.log("IP address from request :" +remitAPIReqDto.getIpAddress()+": request type :"+remitAPIReqDto.getRequestType()+" : "+remitAPIReqDto.getRequestId(), "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.INFO, remitAPIReqDto.getGroupId());

		try 
		{
			String ip = remitAPIReqDto.getIpAddress();
			
			if (ip != null && !"".equals(ip) && ip.contains(",")) 
			{
				ip = ip.split(",")[0];
				remitAPIReqDto.setIpAddress(ip.trim());
				
				try
			    {
				    // Convert string to JSONObject
			        JSONObject jsonObject = new JSONObject(requestData);
			        // Replace the value of a key
			        jsonObject.put("ipAddress",ip.trim());
			        // Convert back to string
			        String updatedJson = jsonObject.toString();
					Logger.log("updatedJson :" +updatedJson+": requestData :"+requestData, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.INFO, remitAPIReqDto.getGroupId());

					if(null != updatedJson && !"".equals(updatedJson))
						requestData=updatedJson;
			    }
				catch (Exception e)
				{
					Logger.log("errCode : 2013 \nerrMsg : Error in mapping requestData : " + requestData, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", e, Logger.CRITICAL);
					crctx.abortWith(Response.status(400).entity("Fields Missing in Request").build());
					return;
				}	
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error occured while getting IP address from request.", "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}
		
		if(remitAPIReqDto.getChannelId() == null ||  (validChannelIds).indexOf(","+remitAPIReqDto.getChannelId().toUpperCase()+",") == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("1015");
			remitAPIRespDTO.setErrorMessage("Invalid ChannelId");
			Logger.log("errCode : 1015\nerrMsg : Invalid ChannelId requestData : " + requestData, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			
			crctx.abortWith(Response.status(400).entity(remitAPIRespDTO).build());
			return;
		}				 
		
		if(remitAPIReqDto.getClientId() == null || (validClientIds).indexOf(","+remitAPIReqDto.getClientId().toUpperCase()+",") == -1)
		{
			remitAPIRespDTO.setStatus("F");
			remitAPIRespDTO.setErrorCode("1016");
			remitAPIRespDTO.setErrorMessage("Invalid ClientId");
			Logger.log("errCode : 1016\nerrMsg : Invalid ClientId requestData : " + requestData, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
			
			crctx.abortWith(Response.status(400).entity(remitAPIRespDTO).build());
			return;
		}
		
		// skip audit insert for the following request URL
		if(!((crctx.getUriInfo().getPath().endsWith("/country-phone-codes")) || (crctx.getUriInfo().getPath().endsWith("/exchange-rate"))  || (crctx.getUriInfo().getPath().endsWith("/banner-lists")) ||
				(crctx.getUriInfo().getPath().endsWith("/ticker-messages"))))
		{
			APIAuditManager apiAuditManager = new APIAuditManager();
			ArrayList<String> reqDataTemp = new ArrayList<String>();
			int auditRequestId =  -1;
			
			try
			{
				String req = "";
				try {			
					req = requestData;
					
					if (req != null && req.contains("password")) {
						req = apiAuditManager.getStringWithMaskedPassValue(gId, req);
					}
				}catch(Exception e) {
					Logger.log("error in writeValueAsString trhDataObj :" + req + "requestedGroupId :"+ gId, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.INFO, gId);
				}
				
	        	Logger.log("req : " + crctx.getUriInfo().getAbsolutePath().toString() + "\n" + req, "RemitAPIRequestFilter.java", "RemitAPIReqResp", null, Logger.DEBUG, gId);
	        	
	        	// don't add request body if doc upload or big size request related request.
	        	if((crctx.getUriInfo().getPath().endsWith("/user-doc-upload")) || (crctx.getUriInfo().getPath().endsWith("/verify-user-transunion"))  || (crctx.getUriInfo().getPath().endsWith("verify-user-shuftipro")) ||
	    				(crctx.getUriInfo().getPath().endsWith("swagger.json")) || (crctx.getUriInfo().getPath().endsWith("user-doc-upload-via"))|| (crctx.getUriInfo().getPath().endsWith("/recv-doc-upload")) || (crctx.getUriInfo().getPath().endsWith("/user-doc-upload-hdfc"))  || (crctx.getUriInfo().getPath().endsWith("/corp-user-doc-upload")) || (crctx.getUriInfo().getPath().endsWith("/invoice-doc-upload")))
	        	{
	        		reqDataTemp.add("document uplaod request body");
	        	}
	        	else
	        	{
	        		reqDataTemp.add(req);
	        	}
	        	
				reqDataTemp.add("JSON");
				reqDataTemp.add(EnvProperties.getValue("WEB_NAME"));
				reqDataTemp.add(remitAPIReqDto.getIpAddress());
				reqDataTemp.add(gId);
				reqDataTemp.add(crctx.getUriInfo().getAbsolutePath().toString());
				
				if(requestData.length() > 1000)
					Logger.log("requestData is greater than 1000  requestData : " + req + "\nipAddress : " + remitAPIReqDto.getIpAddress(), "getTxnRequestHandler.jsp", "getTxnRequestHandlerSize", null, Logger.WARNING, gId);
				
				//auditRequestId = apiAuditManager.insertRequestData(reqDataTemp);
				
				RGUtil rgutil = new RGUtil();
				auditRequestId = rgutil.generateOtp(6);
				
				//Logger.log("ramdom id printed auditRequestId : " + auditRequestId, "RemitAPIRequestFilter.java", "RemitAPIReqResp", null, Logger.WARNING, gId);

			}
			catch(Throwable t)
			{
				auditRequestId = -1;			
				Logger.log("errCode : 2021 \nerrMsg : Error in logging request. requestData : " + reqDataTemp, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}
			
			if(auditRequestId == -1)
			{
				remitAPIRespDTO.setStatus("F");
				remitAPIRespDTO.setErrorCode("2081");
				remitAPIRespDTO.setErrorMessage("Logging request fail");
				Logger.log("errCode : 2081\nerrMsg : Error in logging request requestData : " + reqDataTemp, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.ERROR, remitAPIReqDto.getGroupId());
				
				crctx.abortWith(Response.status(400).entity(remitAPIRespDTO).build());
				return;
			}
			else
			{
				String atId = "" + auditRequestId;
				CurrentThreadRequest.set(attributes -> {
					attributes.put(RequestAttributeTypes.AUDITTRAIL_ID, atId);
				});
			}
		}
		else
		{
			CurrentThreadRequest.set(attributes -> {
				attributes.put(RequestAttributeTypes.AUDITTRAIL_ID, "");
			});
			Logger.log("\nINFO: logging request skipped for URL  : " + crctx.getUriInfo().getPath(), "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", null, Logger.DEBUG, remitAPIReqDto.getGroupId());
		}
		
		//****************** Store Request Data in Table for Audit *************
		
		//****************** Match KEY for data tampering **********************
		
		//****************** Match KEY for data tampering **********************
		
		
		
		crctx.setEntityStream(new ByteArrayInputStream(requestData.getBytes()));
	}

	@Override
	public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
		
		Object responseData = responseContext.getEntity();
        RemitAPIResponseDTO remitAPIResponse = new RemitAPIResponseDTO();
        //ConstraintViolation<RemitAPIResponseDTO> exception;
        
        String resp = "";
        if (responseData != null) {
        	resp = new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(responseData);
        	
        	Logger.log("resp : " + resp, "RemitAPIRequestFilter.java", "RemitAPIReqResp", null, Logger.DEBUG, remitAPIResponse.getGroupId());
        }
        
        if (responseData instanceof RemitAPIResponseDTO) {
        	
        	remitAPIResponse = (RemitAPIResponseDTO) responseData;    
        	
        	// skip audit insert for the following request URL
    		if(!((requestContext.getUriInfo().getPath().endsWith("/country-phone-codes")) || (requestContext.getUriInfo().getPath().endsWith("/exchange-rate"))  || (requestContext.getUriInfo().getPath().endsWith("/banner-lists")) ||
    				(requestContext.getUriInfo().getPath().endsWith("/ticker-messages"))))
    		{
	        	APIAuditManager apiAuditManager = new APIAuditManager();
	    		ArrayList<String> respDataTemp = new ArrayList<String>();
	        	int insertResult =  -1;
	        	
	        	// don't add response body if doc upload or big size request related request.
	        	if("S".equalsIgnoreCase(remitAPIResponse.getStatus()))
	        	{	
		        	if((requestContext.getUriInfo().getPath().endsWith("/user-doc-details-by-type")) || (requestContext.getUriInfo().getPath().endsWith("/pre-user-doc-upload-details")))
		        	{
		        		resp = "document uplaod details response body";
		        	}
	        	}
	        	
	        	try
				{
	        		if(remitAPIResponse.getResponseId() != null)
	        			insertResult = apiAuditManager.insertTransferResponseData(remitAPIResponse, resp);
				} 
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTransferResponseData trhDataObj : " + respDataTemp, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIResponse.getGroupId());
				}
	        	
	        	if(insertResult > 0)//Update flag in request table
				{
					try
					{
						insertResult = apiAuditManager.updateTransferRequestStatus(remitAPIResponse.getResponseId(), remitAPIResponse.getGroupId(), requestContext.getUriInfo().getPath());
					}
					catch(Throwable t)
					{
						insertResult = -1;
						Logger.log("Error in generateResponseData trhDataObj : " + respDataTemp, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIResponse.getGroupId());
					}			
				}
	        	
	        	//****************** Update audit table with Success / Fail Response ******************   
	        	//Audit table skipped
	    		/*try
	    		{
	    			int updateRes = apiAuditManager.updateTransferRequestAuditTrail(remitAPIResponse, resp);
	    		}
	    		catch(Throwable t)
	    		{
	    			Logger.log("Error in updateTransferRequestAuditTrail : for Data : " + respDataTemp, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIResponse.getGroupId());
	    		}*/
	        	
	        	String auditTrailId = CurrentThreadRequest.get().get(RequestAttributeTypes.AUDITTRAIL_ID);
				Logger.log("skip to log audit logs in updateTransferRequestAuditTrail for auditTrailId :"+auditTrailId+ " remitAPIResponse : " + remitAPIResponse + " resp :"+resp, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.DEBUG, remitAPIResponse.getGroupId());
    		}
    		else
    		{
				Logger.log("skip to log audit logs in insertTransferResponseData for URL : " + requestContext.getUriInfo().getPath(), "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.DEBUG, remitAPIResponse.getGroupId());
    		}
    		//****************** Update audit table with Success / Fail Response ******************
        	
        } else if (responseData instanceof ArrayList) {
        	
        	remitAPIResponse.setErrorList((ArrayList)responseData);
        	remitAPIResponse.setErrorMessage("Validation Error");
        	remitAPIResponse.setErrorCode("1001");
        	remitAPIResponse.setStatus("F");
        	
        	//****************** Update audit table with Success / Fail Response ******************
        	//audit table skipped
        	/*APIAuditManager apiAuditManager = new APIAuditManager();
    		try
    		{    			
    			int updateRes = apiAuditManager.updateTransferRequestAuditTrail(remitAPIResponse, resp);
    		}
    		catch(Throwable t)
    		{
    			Logger.log("Error in updateTransferRequestAuditTrail : for Data : " + remitAPIResponse, "RemitAPIRequestFilter.jsp", "RemitAPIRequestFilter", t, Logger.CRITICAL, remitAPIResponse.getGroupId());
    		}*/
        	String auditTrailId = CurrentThreadRequest.get().get(RequestAttributeTypes.AUDITTRAIL_ID);
			Logger.log("skip to log audit logs Validation Error updateTransferRequestAuditTrail for URL auditTrailId :"+auditTrailId+ " remitAPIResponse : " + remitAPIResponse + " resp :"+resp, "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", null, Logger.DEBUG, remitAPIResponse.getGroupId());

    		//****************** Update audit table with Success / Fail Response ******************
    		
        } /*else if (responseData instanceof ConstraintViolation) {
        	
        	exception = (ConstraintViolation<RemitAPIResponseDTO>) responseData;        	 
        	remitAPIResponse = new RemitAPIResponseDTO();
        	remitAPIResponse.setErrorMessage(exception.getPropertyPath() + " " + exception.getMessage() + "~" + exception.getInvalidValue());
        }*/
        else {
        	
        	remitAPIResponse = new RemitAPIResponseDTO();
        	remitAPIResponse.setErrorMessage(responseData.toString());
        	remitAPIResponse.setErrorCode("1002");
        	remitAPIResponse.setStatus("F");
        }
        //responseContext.setStatus(Response.Status.BAD_REQUEST.getStatusCode());
        
     
        
        String appToken = requestContext.getHeaderString("X-TID");
    	
    	if(appToken != null && !appToken.equals(""))
    		remitAPIResponse.setToken(appToken);
    		
        //responseContext.setEntity(remitAPIResponse);
        
        // ********************************Encryption started*******************************************
		if (responseData instanceof RemitAPIResponseDTO) 
		{
	        if (responseData != null) {
	        	resp = new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(remitAPIResponse);
	        }
	        
			try
			{
				resp = EncryptDecryptEntity.encrypt(resp, requestContext, resourceInfo);
			} 
			catch (Exception e1) 
			{
			}
			
			responseContext.setEntity(resp);
		}
		else
		{			
			responseContext.setEntity(remitAPIResponse);	
		}
     	// ********************************Encryption ended*******************************************
        
        requestContext.getHeaders().add("X-TID", "");
        
        //if(!requestContext.getUriInfo().getPath().contains("/login")) {			
			//String token = requestContext.getHeaderString("APPSID");
			//String appToken = requestContext.getHeaderString("APP-SESSION");
        
        	
			
			Map<String, Cookie> cookies = requestContext.getCookies();
			
			String token = (cookies.get("APPSID") != null ? cookies.get("APPSID").getValue() : "");
			
			//String SessionExp = EnvProperties.getPropertyValue("SessionExp") == null ? "10" : EnvProperties.getPropertyValue("SessionExp");
			//int maxage = Integer.parseInt("" + SessionExp) * 60;
			
			String SessionExp = EnvProperties.getPropertyValue("SessionExp") == null ? "10" : EnvProperties.getPropertyValue("SessionExp");
			
			int maxage = Integer.parseInt("" + SessionExp) * 60;
			
			if(requestContext.getUriInfo().getPath().endsWith("/login"))
			{ 
				try
				{
					if(null == remitAPIResponse.getStatus() || !"S".equals(remitAPIResponse.getStatus()))
					{
						token = "";
						maxage = -1;						
					}
					else
					{
						LoginResponseDTO  loginRespDto = null;
						loginRespDto = (LoginResponseDTO)remitAPIResponse;
						
						if(loginRespDto.getStatus().equals("S"))
						{
							try
							{
								EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
								token = encDec.encryptString(loginRespDto.getGroupId() + "-" + loginRespDto.getUserId()+"-"+UUID.randomUUID());
							}
							catch(Throwable t)
							{
								Logger.log("Error while decrypting loginRespDto.getUserId() : "+loginRespDto.getUserId(), "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", t, Logger.CRITICAL, loginRespDto.getGroupId());
							}
						}
						else
						{
							token = "";
							maxage = -1;
						}
					}
				}
				catch(Throwable t)
				{
					token = "";
					maxage = -1;
					Logger.log("Error while type casting   "+ requestContext.getUriInfo(), "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", t, Logger.CRITICAL);
				}
			}
			
			
			if((remitAPIResponse.getErrorMessage()!=null && remitAPIResponse.getErrorMessage().contains("Token Expired")) || requestContext.getUriInfo().getPath().endsWith("/logout"))
			{
				maxage = -1;
				token = "";
			}
			
			try
			{
				Date expdate= new Date();
				expdate.setTime (expdate.getTime() + (maxage * 1000));  //3600   120 - 2 min
				DateFormat df = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", java.util.Locale.US);
				df.setTimeZone(TimeZone.getTimeZone("GMT"));
				
				
				
				////NewCookie cookie = new NewCookie("APPSID", token, "/", ".remit.in","", maxage , false, true);
				
				//NewCookie cookie = new NewCookie("APPSID", token, "/", requestContext.getUriInfo().getBaseUri().getHost(),"", maxage , false, true);
				//remitAPIResponse.setToken(appToken);
				////responseContext.getHeaders().add("Set-Cookie", cookie);
				
				//to do
				//String allowedDomains = "http://localhost:3000,https://www.abc.in";
				
				
				//responseContext.getHeaders().add("Set-Cookie", "APPSID="+token+";Domain=.remit.in;Path=/;HttpOnly;SameSite=none;Expires=" + df.format(expdate));
				responseContext.getHeaders().add("Set-Cookie", "APPSID="+token+";" + COOKIES_SETTINGS + ";Expires=" + df.format(expdate));
		
				//responseContext.getHeaders().add("Access-Control-Allow-credentials","true");
				
				//if(requestContext.getHeaderString("access-control-request-headers") != null)
					//responseContext.getHeaders().add("Access-Control-Allow-headers",requestContext.getHeaderString("access-control-request-headers"));
				
				//responseContext.getHeaders().add("Access-Control-Allow-methods", "GET, POST, OPTIONS");
				//if(requestContext.getHeaderString("origin") != null && allowedDomains.indexOf(requestContext.getHeaderString("origin")) >= 0) {
				//	
				//	responseContext.getHeaders().add("Access-Control-Allow-Origin", requestContext.getHeaderString("origin"));
				//}
				responseContext.getHeaders().add("Access-Control-Max-Age","1");
				 
				responseContext.getHeaders().add("X-XSS-Protection", "1; mode=block");
				responseContext.getHeaders().add("X-Content-Type-Options", "nosniff");
				responseContext.getHeaders().add("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
				responseContext.getHeaders().add("X-Frame-Options", "SAMEORIGIN");
				responseContext.getHeaders().add("Cache-Control", "max-age=0, must-revalidate, no-cache, no-store, no-transform, private, post-check=0, pre-check=0"); // HTTP 1.1
				responseContext.getHeaders().add("Expires", "0"); // prevents caching
				responseContext.getHeaders().add("X-Content-Security-Policy", "script-src 'self'");
				responseContext.getHeaders().add("X-XSS-Protection", "1; mode=block");
				
				responseContext.getHeaders().add("Allow", "GET, POST");	// GET, POST, PUT, DELETE, HEAD
			 
			}
			catch(Exception e)
			{
				Logger.log("Error while setting exp date "+ requestContext.getUriInfo(), "RemitAPIRequestFilter.java", "RemitAPIRequestFilter", e, Logger.CRITICAL);
			}
		//}  
		
		CurrentThreadRequest.clearThreadContext();
	}
}

package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.json.JSONArray;
import org.json.JSONObject;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.TransactionReconciliationController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.EditProfileRequestDTO;
import com.api.remitGuru.webapi.entity.IntegrationsRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiverRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.SenderAccountAddRequestDTO;
import com.api.remitGuru.webapi.entity.WiseIntegrationRequestDTO;
import com.api.remitGuru.webapi.service.IntegrationService;
import com.api.remitGuru.webapi.service.Receiver;
import com.fasterxml.jackson.databind.ObjectMapper;



public class WiseIntegrations {
	
	static String logName = "WI_";
	static String baseUrl				= "baseUrl";
	static String readTimedOut			= "readTimeOut";
	static String connectionTimedOut	= "connectionTimeOut";
	static String clientId				= "clientId";

	private String getPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
		
			HashMap<String,String> propMap = intgCntrl.getApiPropDetails(groupId,"WISEAPI_CLIENT_TOKEN");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails for getting propName :" + propName ,"WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}
	
	public HashMap<String,String> generateAccessToken(ArrayList tokenDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String access_token="",error="";
		String groupId=(String)tokenDetails.get(0);
		String userId=(String)tokenDetails.get(1);
		String loginId=(String)tokenDetails.get(2);
		
		String apiName	= "WISEAPI_GENERATE_ACCESS_TOKEN";
		
		//if ("HDFC".equals(groupId)) 
		{
			try {
				// check if access token is already available for the user and is valid then return the same
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
				String userAccessToken = intgCntrl.getUserAccessToken(groupId, userId);

				Logger.log("Check for existing token ", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

				if(userAccessToken != null && !userAccessToken.isEmpty()) {
					respResult.put("access_token", userAccessToken);
					respResult.put("error", error);
					return respResult;
				}
				
				Logger.log("existing token not found ", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
				
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getUserAccessToken()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
			}
		}
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			String refreshToken = "";
			try
			{
				refreshToken = (String)intgCntrl.getUserRefreshToken(groupId, userId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getUserRefreshToken  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if (null == refreshToken || refreshToken.isEmpty()) 
			{				
				Logger.log("refreshToken is null or empty from getUserRefreshToken  ", "WiseIntegrations.java", logName + apiName, null, Logger.CRITICAL, groupId);
				respResult.put("access_token", "");
				respResult.put("error", error);
				
				return respResult; 
			}
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java",logName+apiName, null, Logger.INFO,groupId);
		
			String userName="",password="";
			if(null != propMap && propMap.size() > 0)
			{
				userName 	  = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			Logger.log("basicAuth :" + basicAuth+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(refreshToken); //refreshToken
			api.setReqValueList(reqValueList);	
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", "WiseIntegrations_"+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", "WiseIntegrations_"+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			access_token 	= resultHM.get("access_token") == null ? "" :resultHM.get("access_token");

			String expires_in = (resultHM.containsKey("expires_at") ? (String)resultHM.get("expires_at") : "").trim();
			
			if("HDFC".equalsIgnoreCase(groupId))
				expires_in = resultHM.get("expires_in") == null ? "" :resultHM.get("expires_in");
			
			error = resultHM.get("error") == null ? "" :resultHM.get("error");
						
			Logger.log("error :" + error, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);			
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(access_token);//3 access_token
				updData.add("");//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
			if (null != access_token && !access_token.isEmpty() && !"".equals(expires_in == null ? "" : expires_in)) //"HDFC".equals(groupId) && 
			{
				try {
					// new access token generated then save it for future use
					// WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
					ArrayList<String> updData = new ArrayList<>();
					updData.add(groupId);
					updData.add(userId);
					updData.add(access_token);
					updData.add(expires_in);
					int updated = intgCntrl.updateSenderAccessToken(updData);
					Logger.log("New token updated in DB for user updateSenderAccessToken : " + updated, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
				} catch (Throwable t) {
					Logger.log("4003 Error in WISE_INTEGRATIONS getUserAccessToken()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
		}		
		
		respResult.put("access_token", access_token);
		respResult.put("error", error);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createRecepient(ArrayList recepientDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String recepientId="",status="",errors="";
		String groupId=(String)recepientDetails.get(0);
		
		String apiName	= "WISEAPI_CREATE_RECEPIENT";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)recepientDetails.get(15);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			String userId=(String)recepientDetails.get(1);
			String loginId=(String)recepientDetails.get(2);
			String profile=(String)recepientDetails.get(3);
			String accountHolder=(String)recepientDetails.get(4);
			String legalType=(String)recepientDetails.get(5); 
			String currency=(String)recepientDetails.get(6);
			String type=(String)recepientDetails.get(7);
			String ifscCode=(String)recepientDetails.get(8);
			String accountNumber=(String)recepientDetails.get(9);
			String recvAddress=(String)recepientDetails.get(10);
			String recvCity=(String)recepientDetails.get(11);
			String recvState=(String)recepientDetails.get(12);
			String recvCountry=(String)recepientDetails.get(13);
			String recvPincode=(String)recepientDetails.get(14);
			String nickName=(String)recepientDetails.get(16) == null ? "" : (String)recepientDetails.get(16);
			String sendCountry=(String)recepientDetails.get(17) == null ? "" : (String)recepientDetails.get(17);
			String regCountry=(String)recepientDetails.get(18) == null ? "" : (String)recepientDetails.get(18);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			if(!"HDFC".equals(groupId)) {
				reqValueList.add(profile); //profile
			}
			reqValueList.add(accountHolder); //accountHolder
			reqValueList.add(currency); //currency
			reqValueList.add(type); //type
			reqValueList.add(recvAddress); //recvAddress
			reqValueList.add(recvCity); //recvCity
			reqValueList.add(recvState); //recvState
			
			if("US".equalsIgnoreCase(regCountry) && "SCB".equals(groupId))
				reqValueList.add(sendCountry); //recvCountry
			else
				reqValueList.add(recvCountry); //recvCountry
			
			reqValueList.add(recvPincode); //recvPincode
			reqValueList.add(legalType); //legalType
			reqValueList.add(ifscCode); //ifscCode
			reqValueList.add(accountNumber); //accountNumber
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("sendCountry : " + sendCountry + " :: groupId :: " + groupId + " :: requestString :: " + requestString, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(!"".equals(regCountry) && !"US".equalsIgnoreCase(regCountry) && "SCB".equals(groupId))
			{
				Logger.log("in condition : " , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				try
				{
					org.json.JSONObject jsonObject = new org.json.JSONObject(api.getRequestBody() == null ? "" : api.getRequestBody());
	
					jsonObject.getJSONObject("details").remove("address");
					
					if(null != jsonObject)
						api.setRequestBody(jsonObject.toString().trim());				 
				}
				catch(Throwable t)
				{
					Logger.log("Error while removing address section " + apiName, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+": \n getRequestBody : " + api.getRequestBody(), "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(null);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			recepientId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			errors = resultHM.get("errors") == null ? "" :resultHM.get("errors");
			Logger.log("recepientId :" + recepientId+" errors :" + errors, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if("SCB".equals(groupId))
			{
				try
				{
					if(null != errors && !"".equals(errors) && errors.startsWith("["))
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(errors);
						
						StringBuilder errorReasons = new StringBuilder();
						
						if(null != errors && !"".equals(errors) && errors.startsWith("["))
						{
							for (int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
					
								errorReasons.append(jsonProductObject.has("message") ? (String)jsonProductObject.get("message") : "");
							}
						}
						
						if(null != errorReasons && !"".equals(errorReasons.toString()))
							errors = errorReasons.toString();
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing errors : " + errors, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(recepientId);//3 recepientId
				updData.add(status);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					
				updData.add(nickName);	//9 nickName					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
			}
			
		}		
		
		respResult.put("recepientId", recepientId);
		respResult.put("errors", errors);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createRecepient(ArrayList recepientDetails, Map<String,String> dynamicFormData) 
	{
		HashMap<String,String> respResult =new HashMap<>();
		String recepientId="",status="",errors="";
		String groupId=(String)recepientDetails.get(0);
		
		String apiName	= "WISEAPI_CREATE_RECEPIENT_DYNAMIC";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			accessToken=(String)recepientDetails.get(15);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			String userId=(String)recepientDetails.get(1);
			String loginId=(String)recepientDetails.get(2);
			String profile=(String)recepientDetails.get(3);
			String accountHolder=(String)recepientDetails.get(4);
			String legalType=(String)recepientDetails.get(5); 
			String currency=(String)recepientDetails.get(6);
			String type=(String)recepientDetails.get(7);
			String ifscCode=(String)recepientDetails.get(8);
			String accountNumber=(String)recepientDetails.get(9);
			String recvAddress=(String)recepientDetails.get(10);
			String recvCity=(String)recepientDetails.get(11);
			String recvState=(String)recepientDetails.get(12);
			String recvCountry=(String)recepientDetails.get(13);
			String recvPincode=(String)recepientDetails.get(14);
			ArrayList<String> reqValueList = new ArrayList<>();
			if(!"HDFC".equals(groupId)) {
				reqValueList.add(profile); //profile
			}
			reqValueList.add(accountHolder); //accountHolder
			reqValueList.add(currency); //currency
			reqValueList.add(type); //type
			reqValueList.add(recvAddress); //recvAddress
			reqValueList.add(recvCity); //recvCity
			reqValueList.add(recvState); //recvState
			reqValueList.add(recvCountry); //recvCountry
			reqValueList.add(recvPincode); //recvPincode
			reqValueList.add(legalType); //legalType
			reqValueList.add(ifscCode); //ifscCode
			reqValueList.add(accountNumber); //accountNumber
			
			if(dynamicFormData != null && !dynamicFormData.isEmpty()) {
				StringBuilder builder = new StringBuilder(","); // json
				dynamicFormData.entrySet().stream().forEach(e -> {builder.append("\"").append(e.getKey()).append("\"").append(":").append("\"").append(e.getValue()).append("\"").append(",");});
				if (builder.length() > 0) {
					builder.setLength(builder.length() - 1);
				}
				reqValueList.add(builder.toString()); //dynamicFormData
			} else {
				reqValueList.add(""); //dynamicFormData
			}
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(null);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			recepientId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			errors = resultHM.get("errors") == null ? "" :resultHM.get("errors");
			Logger.log("recepientId :" + recepientId+" errors :" + errors, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(recepientId);//3 recepientId
				updData.add(status);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
			}
			
		}		
		
		respResult.put("recepientId", recepientId);
		respResult.put("errors", errors);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createQuote(HashMap<String, String> quoteData) 
	{
		HashMap<String,String> respResult = new HashMap<String,String>();
		
		String quoteId = "", status = "F", apiName = "", readTimeOut = "", connectionTimeOut = "", preferredPayIn = "";
		
		String groupId			= quoteData.containsKey("groupId") ? ((String)quoteData.get("groupId")).trim() : "";
		String userId			= quoteData.containsKey("userId") ? ((String)quoteData.get("userId")).trim() : "";
		String loginId			= quoteData.containsKey("loginId") ? ((String)quoteData.get("loginId")).trim() : "";
		String rgtn				= quoteData.containsKey("rgtn") ? ((String)quoteData.get("rgtn")).trim() : "";
		String sourceCurrency	= quoteData.containsKey("sourceCurrency") ? ((String)quoteData.get("sourceCurrency")).trim() : "";
		String targetCurrency	= quoteData.containsKey("targetCurrency") ? ((String)quoteData.get("targetCurrency")).trim() : "";
		String sourceAmount		= quoteData.containsKey("sourceAmount") ? ((String)quoteData.get("sourceAmount")).trim() : "";
		String profile			= quoteData.containsKey("profile") ? ((String)quoteData.get("profile")).trim() : "";
		String accessToken		= quoteData.containsKey("accessToken") ? ((String)quoteData.get("accessToken")).trim() : "";
		String isReverse		= quoteData.containsKey("isReverse") ? ((String)quoteData.get("isReverse")).trim() : "";
		String payOut			= quoteData.containsKey("payOut") ? ((String)quoteData.get("payOut")).trim() : "";
		String callBack			= quoteData.containsKey("callBack") ? ((String)quoteData.get("callBack")).trim() : "";
		String registrationCode	= quoteData.containsKey("registrationCode") ? ((String)quoteData.get("registrationCode")).trim() : "";
		
		Logger.log("quoteData: " + quoteData , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		if(null != isReverse && "Y".equals(isReverse.toUpperCase()))
			apiName	= "WISEAPI_REVERSE_CREATE_QUOTE";
		else
			apiName	= "WISEAPI_CREATE_QUOTE";
		
		profile = (profile == null ? "" : profile).trim();
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= getPropVal(groupId,readTimedOut);
				connectionTimeOut 	= getPropVal(groupId,connectionTimedOut);
				
				if("IFR".equals(groupId) || "RRR".equals(groupId))
				{
					payOut 			= propMap.get("payOut") 			== null ? "" : propMap.get("payOut");				
					preferredPayIn	= propMap.get("preferredPayIn") 	== null ? "" : propMap.get("preferredPayIn");
				}
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api properties not found for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(groupId,baseUrl), profile));
			
			accessToken = accessToken == null ? "" : accessToken;
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			
			if(null != profile && !"".equals(profile) && null != accessToken && !"".equals(accessToken))
				reqPropertyMap.put("Authorization", "Bearer "+accessToken);
						
			if("".equals(accessToken == null ? "" : accessToken))
				profile = "";				
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(sourceCurrency == null ? "" : sourceCurrency); //sourceCurrency
			reqValueList.add(targetCurrency == null ? "" : targetCurrency); //targetCurrency
			reqValueList.add(sourceAmount == null ? "" : sourceAmount); //sourceAmount or targetAmount
			reqValueList.add(profile == null ? "" : profile); //profile
			
			if("IFR".equals(groupId) || "RRR".equals(groupId))
			{
				reqValueList.add(payOut == null ? "" : payOut); //payOut
				reqValueList.add(preferredPayIn == null ? "" : preferredPayIn); //preferredPayIn
			}
			else if(!"".equals(payOut))
				reqValueList.add(payOut == null ? "" : payOut); //payOut
			
			api.setReqValueList(reqValueList);			
			
			String res = "", wiseFeeAll = "", partnerFee = "", discount = "", payIn = "", transferwise = "", priceSetId = "", partner = "", wiseSourceAmount = "", disabledReason = "";
			
			api.setRequestBodyData();
			
			String requestString = api.getRequestBody();
			
			Logger.log("getIntegrationDetails : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);	//0 strGroupId
			insData.add(userId);	//1
			insData.add(loginId);	//2
			insData.add(rgtn);		//3
			insData.add(apiName);	//4
			insData.add(requestString);	//5
			insData.add(sourceAmount);	//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res : " + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				String diff = "", diffIn = "hour", expirationTime = "", createdTime = "", conversionRate = "", rateType = "", paymentOptions = "", totalFee = "", convertedAmount = "", estimatedDelivery = "", formattedEstimatedDelivery = "";
				
				if("HDFC".equals(groupId)) 
				{
					try {
						JSONObject parsedResponse = new JSONObject(res);
						StringBuilder errorReasons = new StringBuilder();
						if (parsedResponse.has("errors")) {
							JSONArray errorsArray = parsedResponse.getJSONArray("errors");
							if (null != errorsArray && errorsArray.length() > 0) {
								for (int i = 0; i < errorsArray.length(); i++) {
									JSONObject errorObject = errorsArray.getJSONObject(i);
									errorReasons.append(errorObject.getString("message")).append("\n");
								}
							}
							respResult.put("errors", errorsArray.toString());
							respResult.put("errorMessages", errorReasons.toString());
						}

						// quote may or may not have id, based on user
						respResult.put("quoteId", parsedResponse.has("id") ? parsedResponse.getString("id") : "");
						respResult.put("rateTimestamp", parsedResponse.has("rateTimestamp") ? parsedResponse.getString("rateTimestamp") : "");
						respResult.put("rateExpirationTime", parsedResponse.has("rateExpirationTime") ? parsedResponse.getString("rateExpirationTime") : "");
						respResult.put("clientId", parsedResponse.has("clientId") ? parsedResponse.getString("clientId") : "");
						respResult.put("type", parsedResponse.has("type") ? parsedResponse.getString("type") : "");
						respResult.put("expirationTime", parsedResponse.has("expirationTime") ? parsedResponse.getString("expirationTime") : "");
						respResult.put("status", parsedResponse.has("status") ? parsedResponse.getString("status") : "");
						respResult.put("profile", parsedResponse.has("profile") ? parsedResponse.getLong("profile") + "" : "");
						respResult.put("rate", parsedResponse.has("rate") ? parsedResponse.getDouble("rate") + "" : "");
						respResult.put("createdTime", parsedResponse.has("createdTime") ? parsedResponse.getString("createdTime") : "");
						respResult.put("user", parsedResponse.has("user") ? parsedResponse.getLong("user") + "" : "");
						respResult.put("rateType", parsedResponse.has("rateType") ? parsedResponse.getString("rateType") : "");
						respResult.put("payOut", parsedResponse.has("payOut") ? parsedResponse.getString("payOut") : "");
						respResult.put("providedAmountType", parsedResponse.has("providedAmountType") ? parsedResponse.getString("providedAmountType") : "");
						respResult.put("targetAccount", parsedResponse.has("targetAccount") ? parsedResponse.getLong("targetAccount") + "" : "");
						respResult.put("guaranteedTargetAmount", parsedResponse.has("guaranteedTargetAmount") ? parsedResponse.getBoolean("guaranteedTargetAmount") + "" : "");
						respResult.put("payInCountry", parsedResponse.has("payInCountry") ? parsedResponse.getString("payInCountry") : "");
						respResult.put("payOutCountry", parsedResponse.has("payOutCountry") ? parsedResponse.getString("payOutCountry") : "");
						respResult.put("targetCurrency", parsedResponse.has("targetCurrency") ? parsedResponse.getString("targetCurrency") : "");
						respResult.put("sourceCurrency", parsedResponse.has("sourceCurrency") ? parsedResponse.getString("sourceCurrency") : "");
						respResult.put("funding", parsedResponse.has("funding") ? parsedResponse.getString("funding") : "");

						JSONArray paymentOptionsArray = parsedResponse.getJSONArray("paymentOptions");
						for (int i = 0; i < paymentOptionsArray.length(); i++) {
							JSONObject object = (JSONObject) paymentOptionsArray.get(i);
							if (object.has("payIn") && object.has("payOut") && object.getString("payIn").equals("BANK_TRANSFER") && object.getString("payOut").equals("BANK_TRANSFER")) {
								if (object.has("disabled") && !object.getBoolean("disabled")) {
									// this is active quote for bank transfer, we have to use this for rateExpirationTime
									respResult.put("formattedEstimatedDelivery", object.has("formattedEstimatedDelivery") ? object.getString("formattedEstimatedDelivery") : "");
									respResult.put("feePercentage", object.has("feePercentage") ? object.getDouble("feePercentage") + "" : "");
									respResult.put("targetAmount", object.has("targetAmount") ? BigDecimal.valueOf(object.getDouble("targetAmount")).toPlainString() : "");
									respResult.put("sourceAmount", object.has("sourceAmount") ? BigDecimal.valueOf(object.getDouble("sourceAmount")).toPlainString() : "");								 
									respResult.put("estimatedDelivery", object.has("estimatedDelivery") ? object.getString("estimatedDelivery") : "");
									respResult.put("sourceCurrency", object.has("sourceCurrency") ? object.getString("sourceCurrency") : "");
									respResult.put("targetCurrency", object.has("targetCurrency") ? object.getString("targetCurrency") : "");
									respResult.put("payOut", object.has("payOut") ? object.getString("payOut") : "");
									respResult.put("payIn", object.has("payIn") ? object.getString("payIn") : "");
									respResult.put("disabled", object.has("disabled") ? object.getBoolean("disabled") + "" : "");

									JSONObject feesObject = object.getJSONObject("fee");
									respResult.put("transferwise", feesObject.has("transferwise") ? feesObject.getDouble("transferwise") + "" : "");
									respResult.put("payIn", feesObject.has("payIn") ? feesObject.getDouble("payIn") + "" : "");
									respResult.put("discount", feesObject.has("discount") ? feesObject.getDouble("discount") + "" : "");
									respResult.put("total", feesObject.has("total") ? feesObject.getDouble("total") + "" : "");
									respResult.put("priceSetId", feesObject.has("priceSetId") ? feesObject.getDouble("priceSetId") + "" : "");
									respResult.put("partner", feesObject.has("partner") ? feesObject.getDouble("partner") + "" : "");
								} else {
									Logger.log("Payin Disabled :" + object, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
									// quote for bank transfer is disabled, so stop user from doing further transaction
									JSONObject disabledReasonObject = object.getJSONObject("disabledReason");
									respResult.put("code", disabledReasonObject.has("code") ? disabledReasonObject.getString("code") : "");
									respResult.put("errorMessage", disabledReasonObject.has("message") ? disabledReasonObject.getString("message") : "");
								}
								break;
							}
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response data : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				} 
				else 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

					DecimalFormat df = new DecimalFormat("0.00");
					
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
						
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
							
					quoteId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
					status      = resultHM.get("status") == null ? "" :resultHM.get("status");
					 
					String error  = resultHM.containsKey("error") ? (String)resultHM.get("error") : "";
					String error_description  = resultHM.containsKey("error_description") ? (String)resultHM.get("error_description") : "";
										
					try 
					{
						org.json.JSONObject jsonProductObject = new org.json.JSONObject(res.trim());
						
						conversionRate	= jsonProductObject.has("rate") ? String.valueOf(jsonProductObject.get("rate")) : "";					
						rateType		= jsonProductObject.has("rateType") ? String.valueOf(jsonProductObject.get("rateType")) : "";					
						paymentOptions	= jsonProductObject.has("paymentOptions") ? String.valueOf(jsonProductObject.get("paymentOptions")) : "";
						respResult.put("rateExpirationTime", jsonProductObject.has("rateExpirationTime") ? jsonProductObject.getString("rateExpirationTime") : "");
						respResult.put("payInCountry", jsonProductObject.has("payInCountry") ? jsonProductObject.getString("payInCountry") : "");

						expirationTime		= jsonProductObject.has("expirationTime") ? String.valueOf(jsonProductObject.get("expirationTime")) : "";
						createdTime			= jsonProductObject.has("createdTime") ? String.valueOf(jsonProductObject.get("createdTime")) : "";
						
						if(null != paymentOptions && !"".equals(paymentOptions))
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(paymentOptions.trim());
							
							for (int i= 0; i<arrJson.length(); i++) //arrJson.length()
							{
								String jsonData = String.valueOf(arrJson.get(i));
								
								Logger.log("jsonData : " + jsonData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
							
								jsonProductObject = new org.json.JSONObject(jsonData);
								
								if("".equals(payOut == null ? "" : payOut))
									payOut = "BANK_TRANSFER";
								
								if(payOut.equalsIgnoreCase(String.valueOf(jsonProductObject.get("payIn")) == null ? "" : String.valueOf(jsonProductObject.get("payIn"))) && "BANK_TRANSFER".equalsIgnoreCase(String.valueOf(jsonProductObject.get("payOut")) == null ? "" : String.valueOf(jsonProductObject.get("payOut"))))
								{	
									status = "S";
									
									formattedEstimatedDelivery	= String.valueOf(jsonProductObject.get("formattedEstimatedDelivery"))== null ? "" : String.valueOf(jsonProductObject.get("formattedEstimatedDelivery"));							
									wiseSourceAmount	= 	String.valueOf(jsonProductObject.get("sourceAmount"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("sourceAmount"));
									totalFee			= String.valueOf(jsonProductObject.get("feePercentage"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("feePercentage"));					
									convertedAmount		= String.valueOf(jsonProductObject.get("targetAmount"))		== null ? "" : String.valueOf(jsonProductObject.get("targetAmount"));						
									estimatedDelivery	= String.valueOf(jsonProductObject.get("estimatedDelivery"))== null ? "" : String.valueOf(jsonProductObject.get("estimatedDelivery"));
									wiseFeeAll			= String.valueOf(jsonProductObject.get("fee"))== null ? "" : String.valueOf(jsonProductObject.get("fee"));
	
									totalFee = "" + df.format(Double.parseDouble(""+totalFee) * Double.parseDouble(""+"100"));					
									
									if(jsonData.contains("disabledReason"))
									{		
										disabledReason = String.valueOf(jsonProductObject.get("disabledReason")) == null ? "" : String.valueOf(jsonProductObject.get("disabledReason"));
										Logger.log("disabledReason :" + disabledReason, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
									}
									
									break;
								}
							}
						}
						
						if(null != wiseFeeAll && !"".equals(wiseFeeAll))
						{
							jsonProductObject = new org.json.JSONObject(wiseFeeAll.trim());
							
							partnerFee	= String.valueOf(jsonProductObject.get("total")) == null ? "" : String.valueOf(jsonProductObject.get("total"));
							discount	= String.valueOf(jsonProductObject.get("discount")) == null ? "" : String.valueOf(jsonProductObject.get("discount"));
							transferwise	= String.valueOf(jsonProductObject.get("transferwise")) == null ? "" : String.valueOf(jsonProductObject.get("transferwise"));
							payIn		= String.valueOf(jsonProductObject.get("payIn")) == null ? "" : String.valueOf(jsonProductObject.get("payIn"));
							priceSetId	= String.valueOf(jsonProductObject.get("priceSetId")) == null ? "" : String.valueOf(jsonProductObject.get("priceSetId"));
							partner		= String.valueOf(jsonProductObject.get("partner")) == null ? "" : String.valueOf(jsonProductObject.get("partner"));
						}
						
						if(!"".equals(createdTime == null ? "" : createdTime) && !"".equals(expirationTime == null ? "" : expirationTime))
						{
							// Parse strings to Instant
					        Instant instant1 = Instant.parse(createdTime);
					        Instant instant2 = Instant.parse(expirationTime);

					        // Calculate duration between instants
					        Duration duration = Duration.between(instant1, instant2);

					        // Get difference in hours
					        long hoursBetween = duration.toHours();
					        
					        if(hoursBetween == 0)
					        {
					        	hoursBetween = duration.toMinutes();
					        	diffIn = "minutes";
					        }
					        
					        diff = String.valueOf(hoursBetween);
						}
					}
					catch(Throwable t)
					{				
						Logger.log("ERROR: from getting JSONArray : ","WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL);
					}
					
					if("SCB".equals(groupId) && !"".equals(conversionRate == null ? "" : conversionRate))
					{
						ArrayList groupServiceData = new ArrayList<>();
						GroupController grpCntrl = new GroupController();
						
						try
						{
							groupServiceData = grpCntrl.getGroupServiceList(groupId);
							
							int exchnageRateDecimals = 4, exRateRoundingOption = 0, destAmtDecimals = 0, roundingOption = 0; 
							
							if(groupServiceData != null && groupServiceData.size() > 0)
							{
								String[] temp = (String[])groupServiceData.get(0);
								
								exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "4" : temp[26]);
								exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
								destAmtDecimals= Integer.parseInt(temp[27] == null ? "4" : temp[27]);
								roundingOption= Integer.parseInt(temp[8] == null ? "0" : temp[8]);
								destAmtDecimals = 4;
								BigDecimal rateValue = new BigDecimal(conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);								
								conversionRate = (""+rateValue).trim();
								
								BigDecimal convertedAmountBd = new BigDecimal(convertedAmount).setScale(destAmtDecimals, roundingOption);								
								convertedAmount = (""+convertedAmountBd).trim();	
							}
						}
						catch(Throwable t)
						{
							Logger.log( "4003 Error in getGroupServiceList()  ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL,groupId);
						}
					}
					
					respResult.put("conversionRate", conversionRate);
					respResult.put("rateType", rateType);
					//respResult.put("paymentOptions", paymentOptions);
					respResult.put("totalFee", totalFee);
					respResult.put("convertedAmount", convertedAmount);
					respResult.put("estimatedDelivery", estimatedDelivery);
					respResult.put("formattedEstimatedDelivery", formattedEstimatedDelivery);
					respResult.put("partnerFee", partnerFee);
					respResult.put("discount", discount);
					respResult.put("quoteId", quoteId);
					respResult.put("transferwise", transferwise);
					respResult.put("payIn", payIn);
					respResult.put("priceSetId", priceSetId);
					respResult.put("partner", partner);
					respResult.put("wiseSourceAmount", wiseSourceAmount);
					respResult.put("disabledReason", disabledReason);				
					respResult.put("diff", diff+ " " + diffIn);			
					respResult.put("error_description", error_description);			
					respResult.put("error", error);			
				}
				
				Logger.log("quoteId : " + quoteId + " : status : " + status, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				
				int updateResult = -1;
							
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(quoteId);//3 quoteId
				updData.add(status);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName				
				updData.add(conversionRate);//7 conversionRate				
				updData.add(totalFee);	//8 fee				
				updData.add(estimatedDelivery);	//9 estimatedDelivery	
				updData.add(formattedEstimatedDelivery);	//10 formattedEstimatedDelivery	
				
				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> handleToken(HashMap<String, String> quoteData)
	{
		HashMap<String,String> resMap = new HashMap<String,String>();
		String access_token = "";
		
		String groupId			= quoteData.containsKey("groupId") ? ((String)quoteData.get("groupId")).trim() : "";
		String userId			= quoteData.containsKey("userId") ? ((String)quoteData.get("userId")).trim() : "";
		String loginId			= quoteData.containsKey("loginId") ? ((String)quoteData.get("loginId")).trim() : "";
		String registrationcode	= quoteData.containsKey("registrationCode") ? ((String)quoteData.get("registrationCode")).trim() : "";
		
		WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
		
		if(!"".equals(registrationcode == null ? "" : registrationcode))
		{
			//remove invalid access token from db
			ArrayList<String> updProfileData = new ArrayList<String>();

			updProfileData.add(groupId);// 0 groupId
			updProfileData.add(userId);// 1 userId
			updProfileData.add("");// 2 profile ids
			updProfileData.add("wiseAccessToken");// 3 refresh_token

			try 
			{
				int updateResult = intgCntrl.updateSenderProfileId(updProfileData);
			} 
			catch (Throwable t)
			{
				Logger.log("Error while calling wiseAccessToken updateSenderProfileId tfData : " + updProfileData, "WiseIntegrations.java", "WiseIntegrations_handleToken", t, Logger.CRITICAL, groupId);
			}
			
			//remove invalid refresh token from db
			updProfileData = new ArrayList<String>();

			updProfileData.add(groupId);// 0 groupId
			updProfileData.add(userId);// 1 userId
			updProfileData.add("");// 2 profile ids
			updProfileData.add("refreshToken");// 3 refresh_token

			try 
			{
				int updateResult = intgCntrl.updateSenderProfileId(updProfileData);
			} 
			catch (Throwable t)
			{
				Logger.log("Error while calling refreshToken updateSenderProfileId tfData : " + updProfileData, "WiseIntegrations.java", "WiseIntegrations_handleToken", t, Logger.CRITICAL, groupId);
			}
			
			ArrayList tokenData = new ArrayList();
			
			tokenData.add(groupId);
			tokenData.add(userId);
			tokenData.add(loginId);
			tokenData.add(registrationcode);
			
			Map<String,String> resulttoken = getUsertToken(tokenData);
			
			if(null != resulttoken && resulttoken.containsKey("access_token"))
			{
				access_token = resulttoken.containsKey("access_token") ? (String)resulttoken.get("access_token") : "";
				
				if(!"".equals(access_token == null ? "" : access_token))
				{
					quoteData.put("accessToken", access_token.trim());
					quoteData.put("callBack", "Y");
					
					resMap = createQuote(quoteData);
				}
			}
		}
		
		return resMap;
	}

	public HashMap<String,String> createTransfer(ArrayList txnDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String transactionId="",status="",errors="", created="";
		String groupId=(String)txnDetails.get(0);
		String userId=(String)txnDetails.get(1);
		String loginId=(String)txnDetails.get(2);
		String rgtn=(String)txnDetails.get(3);
		String txnReferenceNo=(String)txnDetails.get(4);
		String sendCountryCode = ((String)txnDetails.get(17) == null ? "" : (String)txnDetails.get(17)).trim();
		String apiName	= "WISEAPI_CREATE_TRANSFER";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)txnDetails.get(11);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			SecureRandom r = new SecureRandom();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			String targetAccount=(String)txnDetails.get(5);
			String quoteUuid=(String)txnDetails.get(6);
			String customerTransactionId=UUID.nameUUIDFromBytes((txnReferenceNo+""+r.nextInt()).getBytes()).toString();;
			String reference=(String)txnDetails.get(7);
			String transferPurpose=(String)txnDetails.get(8);
			String transferPurposeSubTransferPurpose=(String)txnDetails.get(9);
			String sourceOfFunds=(String)txnDetails.get(10);
			String refundAccountId=(String)txnDetails.get(16);
			
			
			reqValueList.add(targetAccount); //targetAccount
			reqValueList.add(quoteUuid); //quoteUuid
			reqValueList.add(customerTransactionId); //customerTransactionId
			reqValueList.add(reference); //reference
			reqValueList.add(transferPurpose); //transferPurpose
			reqValueList.add(transferPurposeSubTransferPurpose); //transferPurposeSubTransferPurpose
			reqValueList.add(sourceOfFunds); //sourceOfFunds
			
			if("SCB".equalsIgnoreCase(groupId))
				reqValueList.add(refundAccountId); //sourceAccount
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(rgtn);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			transactionId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			errors = resultHM.get("errors") == null ? "" :resultHM.get("errors");
			created = resultHM.get("created") == null ? "" :resultHM.get("created");

			StringBuilder errorReasons = new StringBuilder();
			
			if(!"".equals(errors == null ? "" : errors) && errors.startsWith("["))
			{
				try
				{
					org.json.JSONArray arrJson = new org.json.JSONArray(errors);
					
					if(null != errors && !"".equals(errors) && errors.startsWith("["))
					{
						for (int i=0; i<arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
				
							errorReasons.append(jsonProductObject.has("message") ? (String)jsonProductObject.get("message") : "");
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing errors : " + errors, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				respResult.put("errorsMessage", errorReasons.toString());
			}
			
			Logger.log("quoteId :" + transactionId, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(transactionId);//3 transactionId
				updData.add(null);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					
				updData.add(quoteUuid);	//9 quotesId					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(updateResult!=-1)
				{
					if(errors!=null && !"".equals(errors))
					{
						ArrayList<String> updTxnData = new ArrayList<String>();
						
						updTxnData.add(groupId);//0 groupId
						updTxnData.add("301");//1 Status
						updTxnData.add("30101");//2 SubStatus
						updTxnData.add(rgtn);//3 rgtn
						try
						{
							updateResult = intgCntrl.updateTransactionStatus(updTxnData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						if(null != created && !"".equals(created)) 
						{
							try
							{
								// Input formatter
						        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		
						        // Output formatter
						        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
						        // Parse input
						        LocalDateTime localDateTime = LocalDateTime.parse(created, inputFormatter);
		
						        // Convert to UTC ZonedDateTime
						        ZonedDateTime utcDateTime = localDateTime.atZone(ZoneOffset.UTC);
		
						        // Format to desired output
						        String createdDt = utcDateTime.format(outputFormatter);
						        created = RGUtil.convertDateCountryWise(sendCountryCode, createdDt);
							}
							catch(Throwable t)
							{
								Logger.log("Error while formatting created tfData : " + created, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
							}
						}
						
						ArrayList<String> updTxnData = new ArrayList<String>();
						
						updTxnData.add(groupId);//0 groupId
						updTxnData.add(userId);//1 userId
						updTxnData.add(rgtn);//2 rgtn
						updTxnData.add(transactionId);//3 transactionId
						updTxnData.add(created);//4 created date from WISE
						
						if("SCB".equals(groupId) && !"".equals(quoteUuid == null ? "" : quoteUuid))
							updTxnData.add(quoteUuid); //5 quoteDetails
						else
							updTxnData.add((String)txnDetails.get(12)); //5 quoteDetails
						
						updTxnData.add((String)txnDetails.get(13)); //6 estimatedDelivery
						updTxnData.add((String)txnDetails.get(15)); //7 FormattedestimatedDelivery
						try
						{
							updateResult = intgCntrl.updateWiseTransactionId(updTxnData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateReceiverWiseId tfData : " + updTxnData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
						
						if(!"".equals(transactionId == null ? "" : transactionId) && "SCB".equals(groupId))
						{
							//update txn data	
							ArrayList txnData = new ArrayList();
			
							txnData.add(groupId);	
							txnData.add(userId);	
							txnData.add(loginId);	
							txnData.add(rgtn);
							txnData.add(transactionId);
							txnData.add(accessToken);
											
							try
							{
								HashMap<String, String> txnStatusRes = getWiseTransactionStatus(txnData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling getWiseTransactionStatus tfData : " + txnData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
							}
							
							// Run second call in the background with 5s delay
					        CompletableFuture.runAsync(() -> 
					        {
					        	try
					        	{
						        	  int intervalThread = Integer.parseInt(EnvProperties.getPropertyValue("THREAD_SLEEP_TIME") == null ? "5000" : EnvProperties.getPropertyValue("THREAD_SLEEP_TIME"));
										
									Thread.sleep(intervalThread);
									
									Logger.log("AML intervalThread- "+rgtn+",return :"+intervalThread, "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
										
									IntegrationService intgObj = new IntegrationService();
									
									//update expected delivery date
									IntegrationsRequestDTO remitAPIReqDTO2 = new IntegrationsRequestDTO();
									
									remitAPIReqDTO2.setGroupId(groupId);
									remitAPIReqDTO2.setUserId(userId);
									remitAPIReqDTO2.setRgtn(rgtn);
									
									try
									{
										RemitAPIResponseDTO remitDto = intgObj.deliveryEstimates(remitAPIReqDTO2);
									}
									catch (InterruptedException e) 
						            {
						                Thread.currentThread().interrupt();
						            }
					        	}
					        	catch(Throwable t)
								{
									Logger.log("Error while calling deliveryEstimates tfData : " + txnData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
								}
					        });
						}
					}					
				}
			}			
		}		
		
		respResult.put("errors", errors);
		respResult.put("transactionId", transactionId);
		respResult.put("created", created);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createTransfer(ArrayList txnDetails, Map<String,String> dynamicFormData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String transactionId="", errors="", created ="";
		String groupId=(String)txnDetails.get(0);
		String userId=(String)txnDetails.get(1);
		String loginId=(String)txnDetails.get(2);
		String rgtn=(String)txnDetails.get(3);
		String txnReferenceNo=(String)txnDetails.get(4);
		String apiName	= "WISEAPI_CREATE_TRANSFER_DYNAMIC";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)txnDetails.get(11);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			String targetAccount=(String)txnDetails.get(5);
			String quoteUuid=(String)txnDetails.get(6);
			String customerTransactionId=UUID.nameUUIDFromBytes(txnReferenceNo.getBytes()).toString();;
//			String reference=(String)txnDetails.get(7);
//			String transferPurpose=(String)txnDetails.get(8);
//			String transferPurposeSubTransferPurpose=(String)txnDetails.get(9);
//			String sourceOfFunds=(String)txnDetails.get(10);
			
			
			reqValueList.add(targetAccount); //targetAccount
			reqValueList.add(quoteUuid); //quoteUuid
			reqValueList.add(customerTransactionId); //customerTransactionId
			reqValueList.add(new JSONObject(dynamicFormData).toString());
//			reqValueList.add(reference); //reference
//			reqValueList.add(transferPurpose); //transferPurpose
//			reqValueList.add(transferPurposeSubTransferPurpose); //transferPurposeSubTransferPurpose
//			reqValueList.add(sourceOfFunds); //sourceOfFunds
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(rgtn);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			transactionId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			errors = resultHM.get("errors") == null ? "" :resultHM.get("errors");
			created = resultHM.get("created") == null ? "" :resultHM.get("created");
					
			Logger.log("quoteId :" + transactionId, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(transactionId);//3 transactionId
				updData.add(null);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					
				updData.add(quoteUuid);	//9 quotesId					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(updateResult!=-1)
				{
					if(errors!=null && !"".equals(errors))
					{
						ArrayList<String> updTxnData = new ArrayList<String>();
						
						updTxnData.add(groupId);//0 groupId
						updTxnData.add("301");//1 Status
						updTxnData.add("30101");//2 SubStatus
						updTxnData.add(rgtn);//3 rgtn
						try
						{
							updateResult = intgCntrl.updateTransactionStatus(updTxnData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{						
						ArrayList<String> updTxnData = new ArrayList<String>();
						
						updTxnData.add(groupId);//0 groupId
						updTxnData.add(userId);//1 userId
						updTxnData.add(rgtn);//2 rgtn
						updTxnData.add(transactionId);//3 transactionId
						updTxnData.add(created);//4 created date from WISE
						
						updTxnData.add((String)txnDetails.get(12)); //5 quoteDetails
						updTxnData.add((String)txnDetails.get(13)); //6 estimatedDelivery
						updTxnData.add((String)txnDetails.get(15)); //6 formattedEstimatedDelivery
						
						try
						{
							updateResult = intgCntrl.updateWiseTransactionId(updTxnData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateReceiverWiseId tfData : " + updTxnData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					
				}
			}
			
		}		
		
		respResult.put("errors", errors);
		respResult.put("transactionId", transactionId);
		respResult.put("created", created);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> cancelTransaction(ArrayList txnDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String transactionId="",status="";
		String groupId=(String)txnDetails.get(0);
		String userId=(String)txnDetails.get(1);
		String loginId=(String)txnDetails.get(2);
		String rgtn=(String)txnDetails.get(3);
		String wiseTransactionId=(String)txnDetails.get(4);
		String apiName	= "WISEAPI_CANCEL_TRANSACTION";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)txnDetails.get(5);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseTransactionId));
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(rgtn);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			transactionId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			status 	= resultHM.get("status") == null ? "" :resultHM.get("status");
			
			
			Logger.log("quoteId :" + transactionId, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(transactionId);//3 transactionId
				updData.add(status);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
		}		
		
		respResult.put("transactionId", transactionId);
		respResult.put("wiseStatus", status);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getClientToken(ArrayList tokenDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String access_token="",error="";
		String groupId=(String)tokenDetails.get(0);
		String userId=(String)tokenDetails.get(1);
		String loginId=(String)tokenDetails.get(2);
		
		String apiName	= "WISEAPI_CLIENT_TOKEN";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			String userName="",password="";
			if(null != propMap && propMap.size() > 0)
			{
				userName 	  = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			Logger.log("basicAuth :" + basicAuth+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			access_token 	= resultHM.get("access_token") == null ? "" :resultHM.get("access_token");
			error = resultHM.get("error") == null ? "" :resultHM.get("error");
			Logger.log("access_token :" + access_token, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(access_token);//3 access_token
				updData.add("");//4 status
				updData.add(loginId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
		}		
		
		respResult.put("client_access_token", access_token);
		respResult.put("error", error);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createUser(ArrayList userDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String ids = "", errors = "", status = "F", language = "", error = "";
		
		String groupId			= ((String)userDetails.get(0) == null ? "" : (String)userDetails.get(0)).trim();
		String userId			= ((String)userDetails.get(1) == null ? "" : (String)userDetails.get(1)).trim();
		String loginId			= ((String)userDetails.get(2) == null ? "" : (String)userDetails.get(2)).trim();
		String accessToken		= ((String)userDetails.get(3) == null ? "" : (String)userDetails.get(3)).trim();
		String registrationCode	= ((String)userDetails.get(4) == null ? "" : (String)userDetails.get(4)).trim();
		
		String apiName	= "WISEAPI_CREATE_USER";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				language			= propMap.get("language") == null ? "" : propMap.get("language");
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			String res = "";
			
			if("SCB".equalsIgnoreCase(groupId))
				loginId = (userId.trim()+"@sc-itt.wise.com").trim();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(loginId); //email
			reqValueList.add(registrationCode); //registrationCode
			reqValueList.add(language); //language
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
					
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
						
				ids		= (resultHM.containsKey("id") ? resultHM.get("id") : "").trim();
				errors	= (resultHM.containsKey("errors") ? resultHM.get("errors") : "").trim();
				error	= (resultHM.containsKey("error") ? resultHM.get("error") : "").trim();
				
				if(!"".equals(ids == null ? "" : ids))
					status = "S";
					
				Logger.log("id :" + ids + "\n error : " + error + "\n errors : " + errors, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				
				int updateResult = -1;
			
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);			//0 strGroupId
				updData.add(""+insertResult);	//1 insertResult
				updData.add(res);		//2
				updData.add(ids);		//3 access_token
				updData.add(status);	//4 status
				updData.add(loginId);	//5 userId
				updData.add(apiName);	//6 apiName
				updData.add("");		//7 conversionRate				
				updData.add("");		//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(updateResult!=-1 && "".equals(errors) && "S".equals(status))
				{
					ArrayList<String> updProfileData = new ArrayList<String>();
					
					updProfileData.add(groupId);//0 groupId
					updProfileData.add(userId);//1 userId
					updProfileData.add(registrationCode);//2 registrationCode
					
					try
					{
						updateResult = intgCntrl.updateSenderRegistrationCode(updProfileData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSenderRegistrationCode tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
			}			
		}		
		
		respResult.put("id", ids);
		respResult.put("errors", errors);
		respResult.put("status", status);
		respResult.put("error", error);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getUsertToken(ArrayList tokenDetails) 
	{
		HashMap<String,String> respResult = new HashMap<String,String>();
		
		String access_token = "", refresh_token = "", error = "", status = "F", userName = "", password = "", res = "";
		
		String groupId	= ((String)tokenDetails.get(0) == null ? "" : (String)tokenDetails.get(0)).trim();
		String userId	= ((String)tokenDetails.get(1) == null ? "" : (String)tokenDetails.get(1)).trim();
		String loginId	= ((String)tokenDetails.get(2) == null ? "" : (String)tokenDetails.get(2)).trim();
		String registrationCode	= ((String)tokenDetails.get(3) == null ? "" : (String)tokenDetails.get(3)).trim();
		
		String apiName	= "WISEAPI_GET_USER_TOKEN";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			try
			{
				HashMap<String,String> refreshtoken = generateAccessToken(tokenDetails);
				
				if(null != refreshtoken && refreshtoken.containsKey("access_token"))
				{
					String refreshTkn = (String)refreshtoken.get("access_token");
					
					if(!"".equals(refreshTkn == null ? "" : refreshTkn))
					{
						respResult.put("access_token", refreshTkn);
						respResult.put("refresh_token", refresh_token);
						respResult.put("error", "");
						respResult.put("status", "S");
						
						return respResult;
					}
				}					
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling generateAccessToken method", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				userName 	  		= propMap.get("userName") == null ? "" : propMap.get("userName");
				password			= propMap.get("password") == null ? "" : propMap.get("password");
				readTimeOut			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			if("".equals(registrationCode == null ? "" : registrationCode))
			{
				ArrayList getWiseData = new ArrayList();
				
				try
				{
					getWiseData = intgCntrl.getWiseDetails(groupId,userId);
				}
				catch(Throwable t)
				{
					Logger.log( "4003 Error in getWiseDetails ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
				}
				
				if(getWiseData != null && getWiseData.size() > 0) 
				{			
					String [] tempData = (String [])getWiseData.get(0);
					
					registrationCode = (tempData[3] == null ? "" : tempData[3]).trim();	
				}
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), userName, loginId, registrationCode));
						
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			if("SCB".equalsIgnoreCase(groupId))
				loginId = (userId.trim()+"@sc-itt.wise.com").trim();
			
			reqValueList.add(userName); //userName
			reqValueList.add(loginId); //loginId
			reqValueList.add(registrationCode); //registrationCode
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);		//0 groupId
			insData.add(userId);		//1 userId
			insData.add(loginId);		//2 loginId
			insData.add(null);			//3 rgtn
			insData.add(apiName);		//4 apiName
			insData.add(requestString);	//5 requestString
			insData.add(null);			//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			access_token 	= resultHM.get("access_token") == null ? "" :resultHM.get("access_token");
			refresh_token  	= resultHM.get("refresh_token") == null ? "" :resultHM.get("refresh_token");
			error  			= resultHM.get("error") == null ? "" :resultHM.get("error");
			String expires_in  = (resultHM.containsKey("expires_at") ? (String)resultHM.get("expires_at") : "").trim();
				
			if("HDFC".equalsIgnoreCase(groupId))
				expires_in = resultHM.get("expires_in") == null ? "" :resultHM.get("expires_in");
			
			if(!"".equals(access_token))
				status = "S";
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(access_token);//3 access_token
				updData.add(refresh_token);//4 refresh_token
				updData.add(loginId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if (null != access_token && !access_token.isEmpty() && !"".equals(expires_in == null ? "" : expires_in)) //"HDFC".equals(groupId) && 
				{
					try 
					{
						// new access token generated then save it for future use
						// WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
						updData = new ArrayList<>();
						updData.add(groupId);
						updData.add(userId);
						updData.add(access_token);
						updData.add(expires_in);
						
						int updated = intgCntrl.updateSenderAccessToken(updData);
						
						Logger.log("New token updated in DB for user updateSenderAccessToken : " + updated, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
					}
					catch (Throwable t)
					{
						Logger.log("4003 Error in WISE_INTEGRATIONS getUserAccessToken()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				if (null != refresh_token && !refresh_token.isEmpty()) //"HDFC".equals(groupId) && 
				{
					ArrayList<String> updProfileData = new ArrayList<String>();

					updProfileData.add(groupId);// 0 groupId
					updProfileData.add(userId);// 1 userId
					updProfileData.add(refresh_token);// 2 profile ids
					updProfileData.add("refreshToken");// 3 refresh_token

					try 
					{
						int updRes = intgCntrl.updateSenderProfileId(updProfileData);
					} 
					catch (Throwable t)
					{
						Logger.log("Error while calling refreshToken updateSenderProfileId tfData : " + updProfileData, "WiseIntegrations.java", "WiseIntegrations_handleToken", t, Logger.CRITICAL, groupId);
					}
				}
			}			
		}		
		
		respResult.put("access_token", access_token);
		respResult.put("refresh_token", refresh_token);
		respResult.put("error", error);
		respResult.put("status", status);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createUserProfile(ArrayList userProfileDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String ids="",errors="";
		String groupId=(String)userProfileDetails.get(0);
		String userId=(String)userProfileDetails.get(1);
		String loginId=(String)userProfileDetails.get(2);
		String firstName=(String)userProfileDetails.get(3);
		String lastName=(String)userProfileDetails.get(4);
		String dateOfBirth=(String)userProfileDetails.get(5);
		String mobileNo=(String)userProfileDetails.get(6);
		String accessToken=(String)userProfileDetails.get(7);
		String refresh_token=(String)userProfileDetails.get(8);
		String country=(String)userProfileDetails.get(9);
		String firstLine=(String)userProfileDetails.get(10);
		String postCode=(String)userProfileDetails.get(11);
		String city=(String)userProfileDetails.get(12);
		String state=(String)userProfileDetails.get(13);
		String occupation=(String)userProfileDetails.get(14);
		// for identification document
		String uniqueIdentifierType=(String)userProfileDetails.get(15);
		String uniqueIdentifierValue=(String)userProfileDetails.get(16);
		String issueDate=(String)userProfileDetails.get(17);
		String issuerCountry=(String)userProfileDetails.get(18);
		String issuerState=(String)userProfileDetails.get(19);
		String expiryDate=(String)userProfileDetails.get(20);
		String ssn=(String)userProfileDetails.get(21);
		String nationality=(String)userProfileDetails.get(22);
		String isoCountryCode=(String)userProfileDetails.get(23);
		
	    String apiName	= "WISEAPI_CREATE_USER_PROFILE";
	    Logger.log("userProfileDetails inside method : " + userProfileDetails , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			String type="";
			if(null != propMap && propMap.size() > 0)
			{
				type 	  = propMap.get("type") == null ? "" : propMap.get("type");
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			String res = "";
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			if("SCB".equals(groupId))
			{
				reqValueList.add(firstName);	//firstName
				reqValueList.add(lastName);		//lastName
				reqValueList.add(firstName);	//preferredName
				reqValueList.add(firstLine);	//addressFirstLine
				reqValueList.add(city);			//city
				reqValueList.add(isoCountryCode.toLowerCase());		//countryIso3Code
				reqValueList.add(postCode);		//postCode
				reqValueList.add(state);		//stateCode
				reqValueList.add(nationality.toLowerCase());	//nationality
				reqValueList.add(dateOfBirth);	//dateOfBirth
				reqValueList.add(loginId);		//email
				reqValueList.add(mobileNo);		//phoneNumber
				reqValueList.add(occupation);	//occupations
			}
			else
			{
				reqValueList.add(type); //type
				reqValueList.add(firstName); //firstName
				reqValueList.add(lastName); //lastName
				reqValueList.add(dateOfBirth); //dateOfBirth
				reqValueList.add(mobileNo); //mobileNo
			}
			
			Logger.log("reqValueList : " + reqValueList , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			ids 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			errors 	= resultHM.get("errors") == null ? "" :resultHM.get("errors");
			
			Logger.log("ids :" + ids, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(ids);//3 access_token
				updData.add("");//4 status
				updData.add(loginId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				
				if(updateResult!=-1 && ids!=null && !"".equals(ids))
				{
					ArrayList<String> updProfileData = new ArrayList<String>();
					int updateProfileResult=-1;
					updProfileData.add(groupId);//0 groupId
					updProfileData.add(userId);//1 userId
					
					//if("HDFC".equals(groupId))
					//updProfileData.add(ids);//2 profileId will be stored after completion of redirection
					//else
					
					if("SCB".equals(groupId))
						updProfileData.add(ids);//2 profile ids	
					else
						updProfileData.add("");//2 profile ids	
					
					updProfileData.add(refresh_token);//3 refresh_token
					
					try
					{
						updateProfileResult = intgCntrl.updateSenderProfileId(updProfileData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
					
					if("SCB".equals(groupId))
					{
						updProfileData = new ArrayList<String>();
						
						int updateProfileResult1 = -1;
						
						updProfileData.add(groupId);//0 groupId
						updProfileData.add(userId);	//1 userId
						updProfileData.add(ids);	//2 profile ids							
						updProfileData.add("kyc");	//3 refresh_token
						
						try
						{
							updateProfileResult1 = intgCntrl.updateSenderProfileId(updProfileData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
										
					if(updateProfileResult!=-1 && !"SCB".equals(groupId))					
					{
						
						if ("HDFC".equals(groupId)) {
							// profileId - for opening and closing update window API
							userProfileDetails.add(15, ids);
							openCloseUpdateWindow(userProfileDetails, true);
						}
						
						ArrayList<String> addressDtls = new ArrayList<String>();
						addressDtls.add(groupId);//0 groupId
						addressDtls.add(userId);//1 userId
						addressDtls.add(loginId);//2 loginId
						addressDtls.add(accessToken); //3 accessToken
						addressDtls.add(ids); //4 profileid
						addressDtls.add(country); //5 country
						addressDtls.add(firstLine); //6 country
						addressDtls.add(postCode); //7 postCode
						addressDtls.add(city); //8 city
						addressDtls.add(state); //9 state
						addressDtls.add(occupation); //10 occupation
						try
						{
							HashMap<String,String> createUserProfileAddress=createUserProfileAddress(addressDtls);
							
							respResult.put("addressId", createUserProfileAddress.get("id"));
							respResult.put("addressErrors", createUserProfileAddress.get("errors"));
							
							Logger.log("final response create User Profile Address Response: " + createUserProfileAddress, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling createUserProfileAddress : " + addressDtls, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
						
						/* 
						if("HDFC".equals(groupId)) {
							ArrayList<String> documentDetails = new ArrayList<>();
							documentDetails.add(groupId);//0 groupId
							documentDetails.add(userId);//1 userId
							documentDetails.add(loginId);//2 loginId
							documentDetails.add(accessToken); //3 accessToken
							documentDetails.add(ids); //4 profileid
							
							documentDetails.add(firstName); //5 firstName
							documentDetails.add(lastName); //6 lastName
							documentDetails.add(uniqueIdentifierType); //7 type - uniqueIdentifierType
							documentDetails.add(uniqueIdentifierValue); //8 uniqueIdentifier
							documentDetails.add(issueDate); //9 issueDate
							documentDetails.add(issuerCountry); //10 issuerCountry
							documentDetails.add(issuerState); //11 issuerState  
							documentDetails.add(expiryDate); //12 expiryDate
							documentDetails.add(ssn); //13 firstName
							
							try
							{
								HashMap<String,String> createUserProfileAddress=createIdentificationDocument(documentDetails);
								Logger.log("final response create User Profile Identification Document Response: " + createUserProfileAddress, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling createIdentificationDocument : " + documentDetails, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
							}
						}
						*/
						
						if ("HDFC".equals(groupId)) {
							openCloseUpdateWindow(userProfileDetails, false);
						}
						
					}
				}
			}
			
		}		
		
		respResult.put("id", ids);
		respResult.put("errors", errors);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createUserProfileAddress(ArrayList userProfileAddressDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String ids="",errors="";
		
		String groupId		= (String)userProfileAddressDetails.get(0) == null ? "" : (String)userProfileAddressDetails.get(0);
		String userId		= (String)userProfileAddressDetails.get(1) == null ? "" : (String)userProfileAddressDetails.get(1);
		String loginId		= (String)userProfileAddressDetails.get(2) == null ? "" : (String)userProfileAddressDetails.get(2);
		String accessToken	= (String)userProfileAddressDetails.get(3) == null ? "" : (String)userProfileAddressDetails.get(3);
		String profileId	= (String)userProfileAddressDetails.get(4) == null ? "" : (String)userProfileAddressDetails.get(4);
		String country		= (String)userProfileAddressDetails.get(5) == null ? "" : (String)userProfileAddressDetails.get(5);
		String firstLine	= (String)userProfileAddressDetails.get(6) == null ? "" : (String)userProfileAddressDetails.get(6);
		String postCode		= (String)userProfileAddressDetails.get(7) == null ? "" : (String)userProfileAddressDetails.get(7);
		String city			= (String)userProfileAddressDetails.get(8) == null ? "" : (String)userProfileAddressDetails.get(8);
		String state		= (String)userProfileAddressDetails.get(9) == null ? "" : (String)userProfileAddressDetails.get(9);
		String occupation	= (String)userProfileAddressDetails.get(10) == null ? "" : (String)userProfileAddressDetails.get(10);
		
	    String apiName	= "WISEAPI_CREATE_USER_PROFILE_ADDRESS";
	    Logger.log("userProfileDetails inside method : " + userProfileAddressDetails , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			String res = "";
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(profileId); //profileId
			reqValueList.add(country); //country
			reqValueList.add(firstLine); //firstLine
			reqValueList.add(postCode); //postCode
			reqValueList.add(city); //city
			reqValueList.add(state); //state
			reqValueList.add(occupation); //occupation
			
			if("".equalsIgnoreCase(occupation) && null != api.getRequestBody() && api.getRequestBody().toUpperCase().indexOf("OCCUPATIONS") > -1)
			{
				try
				{
					org.json.JSONObject jsonObject = new org.json.JSONObject(api.getRequestBody() == null ? "" : api.getRequestBody());
	
					jsonObject.getJSONObject("details").remove("occupations");
					 
					if(null != jsonObject)
						api.setRequestBody(jsonObject.toString().trim());
				}
				catch(Throwable t)
				{
					Logger.log("Error while removing occupation section " + apiName, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("reqValueList : " + reqValueList , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create User Address getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			ids 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			errors 	= resultHM.get("errors") == null ? "" :resultHM.get("errors");
			
			Logger.log("ids :" + ids, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(ids);//3 addressID
				updData.add("");//4 status
				updData.add(loginId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(updateResult!=-1 && ids!=null && !"".equals(ids))
				{
					ArrayList<String> updProfileData = new ArrayList<String>();
					int updateAddressResult=-1;
					updProfileData.add(groupId);//0 groupId
					updProfileData.add(userId);//1 userId
					updProfileData.add(ids);//2 address ids
					
					try
					{
						updateAddressResult = intgCntrl.updateSenderWiseAddressId(updProfileData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSenderWiseAddressId tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
			}
			
		}		
		
		respResult.put("id", ids);
		respResult.put("errors", errors);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createClaimAccount(ArrayList claimAccountDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String claimAccountCode="",message="";
		String groupId=(String)claimAccountDetails.get(0);
		String userId=(String)claimAccountDetails.get(1);
		String loginId=(String)claimAccountDetails.get(2);
		String registrationCode=(String)claimAccountDetails.get(3);
		String accessToken=(String)claimAccountDetails.get(4);
		

		String apiName	= "WISEAPI_CREATE_CLAIM_ACCOUNT";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			String res = "";
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(registrationCode); //registrationCode
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			claimAccountCode 	= resultHM.get("claimAccountCode") == null ? "" :resultHM.get("claimAccountCode");
			message = resultHM.get("message") == null ? "" :resultHM.get("message");
			Logger.log("claimAccountCode :" + claimAccountCode, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(claimAccountCode);//3 claimAccountCode
				updData.add("");//4 status
				updData.add(loginId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
		}		
		
		respResult.put("claimAccountCode", claimAccountCode);
		respResult.put("message", message);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getExistingUsertToken(ArrayList tokenDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String access_token="",refresh_token="",error="";
		String groupId=(String)tokenDetails.get(0);
		String userId=(String)tokenDetails.get(1);
		String loginId=(String)tokenDetails.get(2);
		String registrationCode=(String)tokenDetails.get(3);
		String profileId=(String)tokenDetails.get(4);
		String userData=(String)tokenDetails.get(5);
		
		String email="",firstName="",lastName="",phoneNumber="",occupation="",addressData="";
		
		String apiName	= "WISEAPI_GET_EXISTING_USER_TOKEN";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			String userName="",password="",redirectUrl="";
			if(null != propMap && propMap.size() > 0)
			{
				userName 	  = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
				redirectUrl = propMap.get("redirectUrl") == null ? "" : propMap.get("redirectUrl");
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			Logger.log("basicAuth :" + basicAuth+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), userName, loginId, registrationCode));
			String res = "";
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(userName); //userName
			reqValueList.add(redirectUrl); //redirectUrl
			reqValueList.add(registrationCode); //registrationCode
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			access_token 	= resultHM.get("access_token") == null ? "" :resultHM.get("access_token");
			refresh_token  = resultHM.get("refresh_token") == null ? "" :resultHM.get("refresh_token");
			error  = resultHM.get("error") == null ? "" :resultHM.get("error");
				
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(access_token);//3 access_token
				updData.add(refresh_token);//4 refresh_token
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(updateResult!=-1)
				{
					String dob="",isNewUserToken="";
					if ("HDFC".equals(groupId) && userData != null && !userData.isEmpty()) {
						try {
							// for HDFC we have to call this api before saving user data in DB, so all the user data we are taking from request			
							EditProfileRequestDTO userDataObj = new ObjectMapper().readValue(userData, EditProfileRequestDTO.class);  
							dob = userDataObj.getDob();
						} catch (Throwable t) {
							Logger.log("Error while parsing userData : " + userData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}						  
					} else {
						RGUserController usrCntrl = new RGUserController();
						ArrayList resultArray = new ArrayList();
						try
						{
							resultArray  = usrCntrl.getSenderDetailsPartner(groupId,loginId,userId);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getActiveGroupCountryCurrency()  ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
						
						if(null != resultArray && resultArray.size() > 0)
						{
							String [] temp = (String []) resultArray.get(0);
							dob=temp[4]==null?"":temp[4];
							isNewUserToken=temp[83]==null?"":temp[83];
						}
					}
					
					ArrayList<String> existingProfile = new ArrayList<String>();
					existingProfile.add(groupId);
					existingProfile.add(userId);
					existingProfile.add(loginId);
					existingProfile.add(access_token);
					existingProfile.add(profileId); // 4
					
					HashMap<String, String> getExistingUsertToken = new HashMap<>();
					if ("HDFC".equals(groupId)) {
						Map<String, String> profileDetails = (HashMap<String, String>) getProfileById(existingProfile);
						Map<String, String> addressDetails = new HashMap<>();
						if(profileDetails.get("primaryAddress")!=null && !profileDetails.get("primaryAddress").isEmpty()) {
							String primaryAddress = profileDetails.get("primaryAddress");
							// get the address id from profile and send it to get address by address id api 
							ArrayList<String> getAddressDetials = new ArrayList<>();
							getAddressDetials.add(groupId); // 0
							getAddressDetials.add(userId); // 1
							getAddressDetials.add(loginId); // 2
							getAddressDetials.add(access_token); // 3
							getAddressDetials.add(primaryAddress); // 4 address id 
							addressDetails = (HashMap<String, String>) getAddressById(getAddressDetials);
						}						 
						getExistingUsertToken.putAll(profileDetails);
						getExistingUsertToken.putAll(addressDetails);
					} else {
						getExistingUsertToken = (HashMap<String, String>) getExistingProfile(existingProfile);
					}
					
					String wiseUserActive=(String)getExistingUsertToken.get("active");
					String wiseDateOfBirth=(String)getExistingUsertToken.get("dateOfBirth");
					email=(String)getExistingUsertToken.get("email");
					firstName=(String)getExistingUsertToken.get("firstName");
					lastName=(String)getExistingUsertToken.get("lastName");
					phoneNumber=(String)getExistingUsertToken.get("phoneNumber");
					occupation=(String)getExistingUsertToken.get("occupation");
					addressData=(String)getExistingUsertToken.get("addressData");
					
					if("IFR".equals(groupId) || "RRR".equals(groupId))
					{
						isNewUserToken = "";
						//wiseUserActive = "true";
					}
					
					// get wise profile by profile id, does not return active parameter
					if ("HDFC".equals(groupId)) {
						wiseUserActive = "true";
					}					
					
					if("".equals(isNewUserToken))
					{
						if (wiseUserActive != null && "true".equals(wiseUserActive)) {
							if (wiseDateOfBirth != null && dob != null && dob.equals(wiseDateOfBirth)) {
								ArrayList<String> updProfileData = new ArrayList<String>();

								updProfileData.add(groupId);// 0 groupId
								updProfileData.add(userId);// 1 userId
								updProfileData.add(profileId);// 2 profile ids
								updProfileData.add(refresh_token);// 3 refresh_token

								try {
									updateResult = intgCntrl.updateSenderProfileId(updProfileData);
								} catch (Throwable t) {
									Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
								}
							} else if ("HDFC".equals(groupId)) {
								Logger.log("Entered date of birth (" + dob + ") is not matching with the date of birth set in WISE (" + wiseDateOfBirth + "), please use the same date of birth.", "WiseIntegrations.java", logName + apiName, null, Logger.CRITICAL, groupId);
								respResult.put("error", "Entered date of birth is not matching with the date of birth set in WISE, please use the same date of birth.");
								return respResult;
							} else {
								respResult.put("error", "IFR DOB and WISE DOB cannot match please change DOB");
								return respResult;
							}
						} else {
							respResult.put("error", "Wise User not active");
							return respResult;
						}
					}
					else
					{
						ArrayList<String> updProfileData = new ArrayList<String>();
						
						updProfileData.add(groupId);//0 groupId
						updProfileData.add(userId);//1 userId
						updProfileData.add(profileId);//2 profile ids
						updProfileData.add(refresh_token);//3 refresh_token
						updProfileData.add("Y");// 4 existing_wise_user
						
						try
							{
								updateResult = intgCntrl.updateSenderProfileId(updProfileData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
							}
					}
				}
			}
			
		}		
		
		respResult.put("access_token", access_token);
		respResult.put("refresh_token", refresh_token);
		respResult.put("email",email);
		respResult.put("firstName",firstName);
		respResult.put("lastName",lastName);
		respResult.put("phoneNumber",phoneNumber);
		respResult.put("occupation",occupation);
		respResult.put("addressData",addressData);
		respResult.put("error", error);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getWiseTransactionStatus(ArrayList txnDetails) 
	{
		HashMap<String,String> respResult = new HashMap<String,String>();
				
		String transactionId = "", status = "", errors = "", createdDate = "", res = "";
		
		String groupId	= ((String)txnDetails.get(0) == null ? "" : (String)txnDetails.get(0)).trim();
		String userId	= ((String)txnDetails.get(1) == null ? "" : (String)txnDetails.get(1)).trim();
		String loginId	= ((String)txnDetails.get(2) == null ? "" : (String)txnDetails.get(2)).trim();
		String rgtn		= ((String)txnDetails.get(3) == null ? "" : (String)txnDetails.get(3)).trim();
		String wiseTransactionId = ((String)txnDetails.get(4) == null ? "" : (String)txnDetails.get(4)).trim();
		
		String apiName	= "WISEAPI_GET_TRANSACTION_STATUS";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			accessToken = ((String)txnDetails.get(5) == null ? "" : (String)txnDetails.get(5)).trim();
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseTransactionId));
						
			api.setRequestBodyData();
			
			String requestString = api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(rgtn);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res : " + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
					
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
						
				transactionId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
				status 			= resultHM.get("status") == null ? "" :resultHM.get("status");
				createdDate 	= resultHM.get("created") == null ? "" :resultHM.get("created");
				errors			= resultHM.get("errors") == null ? "" :resultHM.get("errors");
				
				respResult.put("rate", (resultHM.get("rate") == null ? "" :resultHM.get("rate")));
				respResult.put("sourceValue", (resultHM.get("sourceValue") == null ? "" :resultHM.get("sourceValue")));
				respResult.put("targetValue", (resultHM.get("targetValue") == null ? "" :resultHM.get("targetValue")));			
				
				Logger.log("transactionId :" + transactionId, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			}
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(transactionId);//3 transactionId
				updData.add(status);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}			
		}		
		
		respResult.put("transactionId", transactionId);
		respResult.put("status", status);
		respResult.put("createdDate", createdDate);
		respResult.put("errors", errors);
		respResult.put("resData", res);

		String conversionRate 	= (respResult.get("rate") == null ? "" : respResult.get("rate")).trim();
		String sourceValue 		= (respResult.get("sourceValue") == null ? "" : respResult.get("sourceValue")).trim();
		String targetValue 		= (respResult.get("targetValue") == null ? "" : respResult.get("targetValue")).trim();
		
		if(null != respResult && !"".equals(conversionRate == null ? "" : conversionRate) && !"0.0".equalsIgnoreCase(conversionRate) && "SCB".equalsIgnoreCase(groupId) && !"0.0".equals(targetValue) && !"".equals(targetValue == null ? "" : targetValue))
		{
			TransactionQueriesController txnQryCntrl = new TransactionQueriesController();
			ArrayList txnData = new ArrayList<String>();
			
			ArrayList groupServiceData = new ArrayList<>();
			GroupController grpCntrl = new GroupController();
			
			try
			{
				groupServiceData = grpCntrl.getGroupServiceList(groupId);
				
				int exchnageRateDecimals = 4, exRateRoundingOption = 0, destAmtDecimals = 0, roundingOption = 0; 
				
				if(groupServiceData != null && groupServiceData.size() > 0)
				{
					String[] temp = (String[])groupServiceData.get(0);
					
					exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "4" : temp[26]);
					exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
					
					BigDecimal rateValue = new BigDecimal(conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
					
					conversionRate = (""+rateValue).trim();
					
					destAmtDecimals= Integer.parseInt(temp[27] == null ? "0" : temp[27]);
					roundingOption= Integer.parseInt(temp[8] == null ? "0" : temp[8]);
					
					BigDecimal convertedAmountBd = new BigDecimal(targetValue).setScale(destAmtDecimals, roundingOption);
					
					targetValue = (""+convertedAmountBd).trim();
				}
			}
			catch(Throwable t)
			{
				Logger.log( "4003 Error in getGroupServiceList()  ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL,groupId);
			}
			
			try
			{
				txnData.add(groupId);			//0 strGroupId
				txnData.add(rgtn);				//1
				txnData.add(conversionRate);	//2
				txnData.add(targetValue);		//3
				txnData.add(sourceValue);		//4
				txnData.add(status);			//5
				txnData.add(createdDate);		//6
				
				int updRes = txnQryCntrl.updateTxnAmount(txnData);
			}
			catch(Throwable t)
			{
				Logger.log( "4003 Error in updateTxnAmount method", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL,groupId);
			}
		}
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> transferRequirement(ArrayList txnDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String transactionId="",status="";
		String groupId=(String)txnDetails.get(0);
		String userId=(String)txnDetails.get(1);
		String loginId=(String)txnDetails.get(2);
		String nickName=(String)txnDetails.get(4);
		String apiName	= "WISEAPI_TRANSFER_REQUIREMENT";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)txnDetails.get(5);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			String recipeintAccountId="";
			try 
			{
				recipeintAccountId=intgCntrl.getWiseReceiverId(groupId, userId, nickName);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getWiseReceiverId " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("recipeintAccountId :" +recipeintAccountId+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			String quoteUuid=(String)txnDetails.get(3);
			
			reqValueList.add(recipeintAccountId); //recipeintId
			reqValueList.add(quoteUuid); //quoteUuid
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add("");//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			HashMap<String,String> resultHM=new HashMap<String,String>();
			
			if(res!=null && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					if(res.contains("errors"))
					{
						
						ArrayList<String> reqData = new ArrayList<String>();
						
						reqData.add(res);
							
						resultHM = trjsonp.readJSONRequestData(reqData);
						respResult.put("errors", resultHM.get("errors"));
						respResult.put("transferResponse",res);
					}
					else 
					{
						res=res.replace("’", "");
						JSONArray json = new JSONArray(res); 
						
						ArrayList reqType=new ArrayList();
						JSONObject jsonObj = json.getJSONObject(0);
						JSONArray jsonArray=(JSONArray)jsonObj.get("fields");
				        for (int i = 0; i < jsonArray.length(); i++) 
				        {
				        	JSONObject explrObject = jsonArray.getJSONObject(i);  
				        	JSONArray jsonArray1=(JSONArray)explrObject.get("group");
				            for (int j = 0; j < jsonArray1.length(); j++) 
				            {
				            	JSONObject explrObject1 = jsonArray1.getJSONObject(j); 
				            	respResult.put((String)explrObject1.get("key"), ""+explrObject1.get("refreshRequirementsOnChange"));
				            }
				        }
				        respResult.put("transferResponse",res);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
			
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(null);//3 transactionId
				updData.add(null);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getDespositeBankDetails(ArrayList txnDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String transactionId="",status="",errors="";
		String groupId=(String)txnDetails.get(0);
		String userId=(String)txnDetails.get(1);
		String loginId=(String)txnDetails.get(2);
		String rgtn=(String)txnDetails.get(3);
		String wiseTransactionId=(String)txnDetails.get(4);
		String profileId=(String)txnDetails.get(5);
		String apiName	= "WISEAPI_GET_BANK_DEPOSITE_DETAILS";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)txnDetails.get(6);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), profileId, wiseTransactionId));
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(rgtn);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					try {
					res = api.executeApi();
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
					
				respResult = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + respResult , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				
				
				int updateResult = -1;
			
			
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(null);//3 transactionId
				updData.add(null);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				respResult.put("error", "No Record found !");
			}
			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> updateQuote(ArrayList quoteDetails) 
	{
		BufferedReader in = null;
		HashMap<String,String> respResult =new HashMap<String,String>();

		String quoteId = "", status = "", errors = "";
		
		String groupId			= ((String)quoteDetails.get(0) == null ? "" : (String)quoteDetails.get(0));
		String userId			= ((String)quoteDetails.get(1) == null ? "" : (String)quoteDetails.get(1));
		String loginId			= ((String)quoteDetails.get(2) == null ? "" : (String)quoteDetails.get(2));
		String wiseQuoteId		= ((String)quoteDetails.get(3) == null ? "" : (String)quoteDetails.get(3));
		String wiseReceiverId	= ((String)quoteDetails.get(4) == null ? "" : (String)quoteDetails.get(4));
		String profileId		= ((String)quoteDetails.get(5) == null ? "" : (String)quoteDetails.get(5));
		String rgtn				= ((String)quoteDetails.get(6) == null ? "" : (String)quoteDetails.get(6));
		String payOut			= ((String)quoteDetails.get(8) == null ? "" : (String)quoteDetails.get(8));
		
		String apiName	= "WISEAPI_UPDATE_QUOTE";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PATCH");
			//api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)quoteDetails.get(7);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("X-HTTP-Method-Override", "PATCH");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			api.setReqPropertyMap(reqPropertyMap);	
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), profileId, wiseQuoteId));
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(wiseReceiverId);
			
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(rgtn);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			String res = "";
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res : " + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				if("HDFC".equals(groupId))
				{
	//				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
	//				ArrayList<String> reqData = new ArrayList<String>();
	//				reqData.add(res);
	//				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
	//				Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
	//				quoteId=(String)resultHM.get("id");
	//				errors=(String)resultHM.get("errors");
					try {
						JSONObject parsedResponse = new JSONObject(res);
						StringBuilder errorReasons = new StringBuilder();
						if (parsedResponse.has("errors")) {
							JSONArray errorsArray = parsedResponse.getJSONArray("errors");
							if (null != errorsArray && errorsArray.length() > 0) {
								for (int i = 0; i < errorsArray.length(); i++) {
									JSONObject errorObject = errorsArray.getJSONObject(i);
									errorReasons.append(errorObject.getString("message")).append("\n");
								}
							}
							respResult.put("errors", errorsArray.toString());
							respResult.put("errorMessages", errorReasons.toString());
						}
						
						if (parsedResponse.has("id")) {
							respResult.put("quoteId", parsedResponse.getString("id"));
							respResult.put("rateTimestamp", parsedResponse.getString("rateTimestamp"));
							respResult.put("rateExpirationTime", parsedResponse.getString("rateExpirationTime"));
							respResult.put("clientId", parsedResponse.getString("clientId"));
							respResult.put("rate", parsedResponse.getDouble("rate") + "");
							respResult.put("sourceAmount", parsedResponse.has("sourceAmount") ? BigDecimal.valueOf(parsedResponse.getDouble("sourceAmount")).toPlainString() : "");	
							respResult.put("createdTime", parsedResponse.has("createdTime") ? parsedResponse.getString("createdTime") : "");
							/*
							 * respResult.put("type", parsedResponse.getString("type")); respResult.put("expirationTime", parsedResponse.getString("expirationTime")); respResult.put("status", parsedResponse.getString("status")); respResult.put("profile", parsedResponse.getLong("profile")+""); 
							 *  respResult.put("user", parsedResponse.getLong("user")+""); respResult.put("rateType", parsedResponse.getString("rateType")); respResult.put("payOut", parsedResponse.getString("payOut")); respResult.put("providedAmountType",
							 * parsedResponse.getString("providedAmountType")); respResult.put("targetAccount", parsedResponse.getLong("targetAccount")+""); respResult.put("guaranteedTargetAmount", parsedResponse.getBoolean("guaranteedTargetAmount")+""); respResult.put("payInCountry", parsedResponse.getString("payInCountry"));
							 * respResult.put("payOutCountry", parsedResponse.getString("payOutCountry")); respResult.put("targetCurrency", parsedResponse.getString("targetCurrency")); respResult.put("sourceCurrency", parsedResponse.getString("sourceCurrency")); respResult.put("funding", parsedResponse.getString("funding"));
							 */
							JSONArray paymentOptionsArray = parsedResponse.getJSONArray("paymentOptions");
							for (int i = 0; i < paymentOptionsArray.length(); i++) {
								JSONObject object = (JSONObject) paymentOptionsArray.get(i);
								if (object.has("payIn") && object.has("payOut") && object.getString("payIn").equals("BANK_TRANSFER") && object.getString("payOut").equals("BANK_TRANSFER")) {
									if (object.has("disabled") && !object.getBoolean("disabled")) {
										// this is active quote for bank transfer, we have to use this for rateExpirationTime
										respResult.put("formattedEstimatedDelivery", object.has("formattedEstimatedDelivery") ? object.getString("formattedEstimatedDelivery") : "");
										respResult.put("feePercentage", object.has("feePercentage") ? object.getDouble("feePercentage") + "" : "");
										respResult.put("targetAmount", object.has("targetAmount") ? BigDecimal.valueOf(object.getDouble("targetAmount")).toPlainString() : "");
										respResult.put("sourceAmount", object.has("sourceAmount") ? BigDecimal.valueOf(object.getDouble("sourceAmount")).toPlainString() : "");		
										
										respResult.put("sourceCurrency", object.has("sourceCurrency") ? object.getString("sourceCurrency") : "");
										respResult.put("targetCurrency", object.has("targetCurrency") ? object.getString("targetCurrency") : "");
										respResult.put("payOut", object.has("payOut") ? object.getString("payOut") : "");
										respResult.put("payIn", object.has("payIn") ? object.getString("payIn") : "");
										respResult.put("disabled", object.has("disabled") ? object.getBoolean("disabled") + "" : "");
	
										String expDate = (object.has("estimatedDelivery") ? object.getString("estimatedDelivery") : "").trim();
										
										if("SCB".equalsIgnoreCase(groupId) && !"".equals(expDate == null ? "" : expDate))
										{
											try 
											{
												Date expDate1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX").parse(expDate);	
												
												expDate  = (""+new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(expDate1)).trim();
											} 
											catch (Throwable t) 
											{
												Logger.log("Error while parsing expDate data : " + expDate, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
											}
										}
										
										respResult.put("estimatedDelivery", expDate);
										
										JSONObject feesObject = object.getJSONObject("fee");
										respResult.put("transferwise", feesObject.has("transferwise") ? feesObject.getDouble("transferwise") + "" : "");
										respResult.put("payIn", feesObject.has("payIn") ? feesObject.getDouble("payIn") + "" : "");
										respResult.put("discount", feesObject.has("discount") ? feesObject.getDouble("discount") + "" : "");
										respResult.put("total", feesObject.has("total") ? feesObject.getDouble("total") + "" : "");
										respResult.put("priceSetId", feesObject.has("priceSetId") ? feesObject.getDouble("priceSetId") + "" : "");
										respResult.put("partner", feesObject.has("partner") ? feesObject.getDouble("partner") + "" : "");
										
										respResult.put("quoteDetails", feesObject.toString());
									} else {
										Logger.log("Payin Disabled :" + object, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
										// quote for bank transfer is disabled, so stop user from doing further transaction
										JSONObject disabledReasonObject = object.getJSONObject("disabledReason");
										respResult.put("code", disabledReasonObject.has("code") ? disabledReasonObject.getString("code") : "");
										respResult.put("errorMessage", disabledReasonObject.has("message") ? disabledReasonObject.getString("message") : "");
									}
									break;
								}
							}
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response data : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					String wiseFeeAll = "", partnerFee = "", discount = "", payIn = "", transferwise = "", priceSetId = "", partner = "", wiseSourceAmount = "", disabledReason = "", diff = "", diffIn = "hour", expirationTime = "", createdTime = "", conversionRate = "", rateType = "", paymentOptions = "", totalFee = "", convertedAmount = "", estimatedDelivery = "", formattedEstimatedDelivery = "";
					
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

					DecimalFormat df = new DecimalFormat("0.00");
					
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
						
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
							
					quoteId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
					status      = resultHM.get("status") == null ? "" :resultHM.get("status");
					
					String error  = resultHM.containsKey("error") ? (String)resultHM.get("error") : "";
					
					if("invalid_token".equalsIgnoreCase(error))
					{
						ArrayList tokenDetails = new ArrayList();
						
						tokenDetails.add(groupId);
						tokenDetails.add(userId);
						tokenDetails.add(loginId);
						
						//String newAccessToken = handleToken(tokenDetails, quoteData);
					}
					
					try 
					{
						org.json.JSONObject jsonProductObject = new org.json.JSONObject(res.trim());
						
						conversionRate	= String.valueOf(jsonProductObject.get("rate")) == null ? "" : String.valueOf(jsonProductObject.get("rate"));					
						rateType		= String.valueOf(jsonProductObject.get("rateType")) == null ? "" : String.valueOf(jsonProductObject.get("rateType"));					
						paymentOptions	= String.valueOf(jsonProductObject.get("paymentOptions")) == null ? "" : String.valueOf(jsonProductObject.get("paymentOptions"));
						respResult.put("rateExpirationTime", jsonProductObject.has("rateExpirationTime") ? jsonProductObject.getString("rateExpirationTime") : "");
						respResult.put("payInCountry", jsonProductObject.has("payInCountry") ? jsonProductObject.getString("payInCountry") : "");

						expirationTime		= String.valueOf(jsonProductObject.get("expirationTime")) == null ? "" : String.valueOf(jsonProductObject.get("expirationTime"));
						createdTime			= String.valueOf(jsonProductObject.get("createdTime")) == null ? "" : String.valueOf(jsonProductObject.get("createdTime"));
						
						org.json.JSONArray arrJson = new org.json.JSONArray(paymentOptions.trim());
						
						for (int i=0; i<arrJson.length(); i++) //arrJson.length()
						{
							String jsonData = String.valueOf(arrJson.get(i));
							
							Logger.log("jsonData : " + jsonData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
						
							jsonProductObject = new org.json.JSONObject(jsonData);
							
							if("".equals(payOut == null ? "" : payOut))
								payOut = "BANK_TRANSFER";
							
							if(payOut.equalsIgnoreCase(String.valueOf(jsonProductObject.get("payIn")) == null ? "" : String.valueOf(jsonProductObject.get("payIn"))) && "BANK_TRANSFER".equalsIgnoreCase(String.valueOf(jsonProductObject.get("payOut")) == null ? "" : String.valueOf(jsonProductObject.get("payOut"))))
							{	
								status = "S";
								
								formattedEstimatedDelivery	= String.valueOf(jsonProductObject.get("formattedEstimatedDelivery"))== null ? "" : String.valueOf(jsonProductObject.get("formattedEstimatedDelivery"));							
								wiseSourceAmount	= 	String.valueOf(jsonProductObject.get("sourceAmount"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("sourceAmount"));
								totalFee			= String.valueOf(jsonProductObject.get("feePercentage"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("feePercentage"));					
								convertedAmount		= String.valueOf(jsonProductObject.get("targetAmount"))		== null ? "" : String.valueOf(jsonProductObject.get("targetAmount"));						
								estimatedDelivery	= String.valueOf(jsonProductObject.get("estimatedDelivery"))== null ? "" : String.valueOf(jsonProductObject.get("estimatedDelivery"));
								wiseFeeAll			= String.valueOf(jsonProductObject.get("fee"))== null ? "" : String.valueOf(jsonProductObject.get("fee"));

								totalFee = "" + df.format(Double.parseDouble(""+totalFee) * Double.parseDouble(""+"100"));					
								
								if(jsonData.contains("disabledReason"))
								{		
									disabledReason = String.valueOf(jsonProductObject.get("disabledReason")) == null ? "" : String.valueOf(jsonProductObject.get("disabledReason"));
									Logger.log("disabledReason :" + disabledReason, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
								}
								
								break;
							}
						}
					
						jsonProductObject = new org.json.JSONObject(wiseFeeAll.trim());
						
						partnerFee	= String.valueOf(jsonProductObject.get("total")) == null ? "" : String.valueOf(jsonProductObject.get("total"));
						discount	= String.valueOf(jsonProductObject.get("discount")) == null ? "" : String.valueOf(jsonProductObject.get("discount"));
						transferwise	= String.valueOf(jsonProductObject.get("transferwise")) == null ? "" : String.valueOf(jsonProductObject.get("transferwise"));
						payIn		= String.valueOf(jsonProductObject.get("payIn")) == null ? "" : String.valueOf(jsonProductObject.get("payIn"));
						priceSetId	= String.valueOf(jsonProductObject.get("priceSetId")) == null ? "" : String.valueOf(jsonProductObject.get("priceSetId"));
						partner		= String.valueOf(jsonProductObject.get("partner")) == null ? "" : String.valueOf(jsonProductObject.get("partner"));
						
						if(!"".equals(createdTime == null ? "" : createdTime) && !"".equals(expirationTime == null ? "" : expirationTime))
						{
							// Parse strings to Instant
					        Instant instant1 = Instant.parse(createdTime);
					        Instant instant2 = Instant.parse(expirationTime);

					        // Calculate duration between instants
					        Duration duration = Duration.between(instant1, instant2);

					        // Get difference in hours
					        long hoursBetween = duration.toHours();
					        
					        if(hoursBetween == 0)
					        {
					        	hoursBetween = duration.toMinutes();
					        	diffIn = "minutes";
					        }
					        
					        diff = String.valueOf(hoursBetween);
						}
					}
					catch(Throwable t)
					{				
						Logger.log("ERROR: from getting JSONArray : ","WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL);
					}
					
					if("SCB".equals(groupId) && !"".equals(conversionRate == null ? "" : conversionRate))
					{
						ArrayList groupServiceData = new ArrayList<>();
						GroupController grpCntrl = new GroupController();
						
						try
						{
							groupServiceData = grpCntrl.getGroupServiceList(groupId);
							
							int exchnageRateDecimals = 4, exRateRoundingOption = 0, destAmtDecimals = 0, roundingOption = 0; 
							
							if(groupServiceData != null && groupServiceData.size() > 0)
							{
								String[] temp = (String[])groupServiceData.get(0);
								
								exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "4" : temp[26]);
								exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
								destAmtDecimals= Integer.parseInt(temp[27] == null ? "0" : temp[27]);
								roundingOption= Integer.parseInt(temp[8] == null ? "0" : temp[8]);
								
								BigDecimal rateValue = new BigDecimal(conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);								
								conversionRate = (""+rateValue).trim();
																
								BigDecimal convertedAmountBd = new BigDecimal(convertedAmount).setScale(destAmtDecimals, roundingOption);
								
								convertedAmount = (""+convertedAmountBd).trim();								
							}
						}
						catch(Throwable t)
						{
							Logger.log( "4003 Error in getGroupServiceList()  ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL,groupId);
						}
					}
					
					respResult.put("conversionRate", conversionRate);
					respResult.put("rateType", rateType);
					//respResult.put("paymentOptions", paymentOptions);
					respResult.put("totalFee", totalFee);
					respResult.put("convertedAmount", convertedAmount);
					respResult.put("estimatedDelivery", estimatedDelivery);
					respResult.put("formattedEstimatedDelivery", formattedEstimatedDelivery);
					respResult.put("partnerFee", partnerFee);
					respResult.put("discount", discount);
					respResult.put("quoteId", quoteId);
					respResult.put("transferwise", transferwise);
					respResult.put("payIn", payIn);
					respResult.put("priceSetId", priceSetId);
					respResult.put("partner", partner);
					respResult.put("wiseSourceAmount", wiseSourceAmount);
					respResult.put("disabledReason", disabledReason);				
					respResult.put("diff", diff+ " " + diffIn);	
				}
				 
				int updateResult = -1;
			
				ArrayList<String> updData = new ArrayList<String>();
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(wiseQuoteId);//3 wiseQuoteId
				updData.add(null);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					
				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
			}
			else
			{
				respResult.put("errors", "No Record found !");
			}
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> transferReceipt(ArrayList txnDetails) 
	{
		HashMap<String, String> resMap = new HashMap<String, String>();
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status="",errors="", accessToken="",wiseStatus="",wiseError="",statusCode="";
		String apiName="";
		String groupId=(String)txnDetails.get(0);
		String userId=(String)txnDetails.get(1);
		String loginId=(String)txnDetails.get(2);
		String wiseTransactionId=(String)txnDetails.get(3);
		String isProd=(String)txnDetails.get(5);
		String rgtn=(String)txnDetails.get(6);
		
		ArrayList apiNameList=new ArrayList();
		
		if(isProd!=null && "Y".equals(isProd))
		{
			apiNameList.add("WISEAPI_TRANSFER_OUTGOING_PAYMENT");
		}
		else
		{
			apiNameList.add("WISEAPI_TRANSFER_PROCESSING");
			apiNameList.add("WISEAPI_TRANSFER_FUNDS_CONVERTED");
			apiNameList.add("WISEAPI_TRANSFER_OUTGOING_PAYMENT");
		}
		
		for(int i=0;i<apiNameList.size();i++)
		{
		
			apiName	= (String)apiNameList.get(i);
			
			APIHandler api = new APIHandler(groupId, apiName);
			api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
			if("Y".equals(api.getIntgCallFlag()))
			{
				api.setReqMethod("GET");
				api.setPostQueryParamFlag(false);
				
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
	
				HashMap<String,String> propMap = new HashMap<String,String>();
	
				String readTimeOut = "", connectionTimeOut = "";			
				
				try
				{
					propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
				}
				
				Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
				if(null != propMap && propMap.size() > 0)
				{
					readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
					connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
				}
				
				api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
				api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
				
				accessToken=(String)txnDetails.get(4);
				
				
				HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
				reqPropertyMap.put("Authorization", "Bearer "+accessToken);
				
				api.setReqPropertyMap(reqPropertyMap);	
				api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseTransactionId));
				
				String res = "";
				
				api.setRequestBodyData();
				
				String requestString=api.getRequestBody();
				
				Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);
	
				Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
					
				int insertResult=-1;
				ArrayList<String> insData = new ArrayList<String>();
				insData.add(groupId);//0 strGroupId
				insData.add(userId);//1
				insData.add(loginId);//2
				insData.add(rgtn);//3
				insData.add(apiName);//4
				insData.add(requestString);//5
				insData.add(null);//6
	
				try
				{
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						try {
						res = api.executeApi();
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					}
				}
				
				Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
						
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					status=(String)resultHM.get("status");
					errors=(String)resultHM.get("errors");
					
					int updateResult = -1;
				
				
					ArrayList<String> updData = new ArrayList<String>();
					
					updData.add(groupId);//0 strGroupId
					updData.add(""+insertResult);//1 insertResult
					updData.add(res);//2
					updData.add(null);//3 wiseQuoteId
					updData.add(status);//4 status
					updData.add(userId);//5 userId
					updData.add(apiName);//6 apiName
					updData.add("");//7 conversionRate				
					updData.add("");	//8 fee					
	
					try
					{
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					respResult.put("errors", "No Record found !");
					return respResult;
				}
				
			}		
			
			Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		}
		
		
		/*if(status!=null && !"".equals(status))
		{
			ArrayList txnUpData = new ArrayList();
			txnUpData.add(groupId);
			txnUpData.add(userId);
			txnUpData.add(loginId);
			txnUpData.add(rgtn);
			txnUpData.add(wiseTransactionId);
			txnUpData.add(accessToken);
		
			try
			{
				resMap = getWiseTransactionStatus(txnUpData);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling getWiseTransactionStatus for ref no : "+rgtn , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL,groupId);
			}
				
			if(null != resMap && resMap.size() > 0)
			{	
				wiseStatus 	= resMap.get("status") == null ? "" :resMap.get("status");
				wiseError	= resMap.get("errors") == null ? "" :resMap.get("errors");	
			}
			
			Logger.log("wiseStatus :"+wiseStatus+  " wiseErrors :"+wiseError, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(!"".equals(wiseStatus) && !"".equals(wiseStatus))
			{
				// update status responses in transfast transaction details
				int updResult = -1;
				
				if("incoming_payment_sent".equals(wiseStatus))
					statusCode="101";
				else if("processing".equals(wiseStatus))
					statusCode="152";
				else if("funds_converted".equals(wiseStatus))
					statusCode="202";
				else if("outgoing_payment_sent".equals(wiseStatus))
					statusCode="203";
				else if("bounced_back".equals(wiseStatus))
					statusCode="302";
				else if("cancelled".equals(wiseStatus))
					statusCode="301";
				else if("funds_refunded".equals(wiseStatus))
					statusCode="307";
				else
					statusCode="101";
				
				try
				{
					updResult = updateTransactionStatusDetails(wiseTransactionId,groupId,statusCode);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR  in calling updateTransactionStatusDetails for wiseTransactionId : " + wiseTransactionId, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL,groupId);
				}
				
				if(updResult!=-1 && "203".equals(statusCode))
				{
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId); //Group Id
					eh.setUserId(userId); //User Id
					eh.setRgtn(rgtn); //RGTN

					eh.setEventName("MAIL_TXN_STATUS_"+statusCode);
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+statusCode);
					eh.raiseEvent();
					
					eh.setEventName("MAIL_TXN_STATUS_RECV_"+statusCode);
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_RECV_"+statusCode);
					eh.raiseEvent();
				}
				
				Logger.log("updateTransactionStatusDetails : updResult :"+updResult , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId.toUpperCase());
			}
		}
		else
		{
			Logger.log("No Status Found status :" +status, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId.toUpperCase());
		}
		*/
		
		respResult.put("status", status);
		respResult.put("errors", errors);
		return respResult;
	}
	
	public static String GetUpdateQuote(String groupId,String quoteId,String profileId,String receiverId,String accessToken)
	{
		BufferedReader in = null;
		String responsebody="";
		String apiName="UPDATE_QUOTE";
		try
		{
			Logger.log("Inside Method ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			Field methodsField = HttpURLConnection.class.getDeclaredField("methods");
			 methodsField.setAccessible(true);
			 // get the methods field modifiers
			 Field modifiersField = Field.class.getDeclaredField("modifiers");
			 // bypass the "private" modifier 
			 modifiersField.setAccessible(true);

			 // remove the "final" modifier
			 modifiersField.setInt(methodsField, methodsField.getModifiers() & ~Modifier.FINAL);

			 /* valid HTTP methods */
			 String[] methods = {
						"GET", "POST", "HEAD", "OPTIONS", "PUT", "DELETE", "TRACE", "PATCH"
			 };
			 // set the new methods - including patch
			 methodsField.set(null, methods); 
			String WISE_UPDATE_QUOTE_URL = EnvProperties.getPropertyValue("WISE_UPDATE_QUOTE_URL") == null ? "" : EnvProperties.getPropertyValue("WISE_UPDATE_QUOTE_URL");
			WISE_UPDATE_QUOTE_URL = java.text.MessageFormat.format(WISE_UPDATE_QUOTE_URL,profileId,quoteId);
			 
			URL url = new URL(WISE_UPDATE_QUOTE_URL);
			HttpURLConnection connection = (HttpURLConnection)url.openConnection();
			connection.setRequestProperty("Accept", "application/json");
			connection.setRequestProperty("Authorization", "Bearer "+accessToken);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setRequestMethod("PATCH");
			String data = "{\r\n"
			+ "    \"targetAccount\": "+receiverId+"\r\n"
			+ "}";

			byte[] out1 = data.getBytes(StandardCharsets.UTF_8);

			OutputStream stream = connection.getOutputStream();
			stream.write(out1);

			
			
			if (connection.getResponseCode() >= 400)
			{
				in = new BufferedReader(new InputStreamReader(connection.getErrorStream()));				
			}
			else
			{
				in = new BufferedReader(new InputStreamReader(connection.getInputStream()));				
			}
			String line = "";
			while ((line = in.readLine()) != null) 
			{
				responsebody = responsebody + line;
			}
			Logger.log("responsebody ::  "+responsebody, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		}
		catch (Exception  e) 
		{
			Logger.log("Error ::  "+e.getMessage(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		}
		
		return responsebody;
	}
	
	public int updateTransactionStatusDetails(String wiseTransactionId,String groupid,String statusCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;
		SQLRepository repository = new SQLRepository();
		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				");	//0
			updQry.append("		updatedDate=GETDATE(),			");	//1
			updQry.append("		updatedBy='-7'				");	//2
			updQry.append("		where rgtn in (select rgtn from transactions where wisetransactiondid=?) ");	//3
			

			params.add(statusCode);
			paramTypes.add(0);
			params.add(wiseTransactionId);
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupid);
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateTransactionStatusDetails Inner : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatusDetails : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}

		return updateResult;
	}
	
	
	public HashMap<String,String> deleteRecepient(ArrayList recvDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status="",errors="";
		String groupId=(String)recvDetails.get(0);
		String userId=(String)recvDetails.get(1);
		String loginId=(String)recvDetails.get(2);
		String wiseRecipientId=(String)recvDetails.get(3);
		String apiName	= "WISEAPI_DELETE_RECEPIENT";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("DELETE");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)recvDetails.get(4);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseRecipientId));
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			if(wiseRecipientId!=null && !"".equals(wiseRecipientId))
			{	
				int insertResult=-1;
				ArrayList<String> insData = new ArrayList<String>();
				insData.add(groupId);//0 strGroupId
				insData.add(userId);//1
				insData.add(loginId);//2
				insData.add("");//3
				insData.add(apiName);//4
				insData.add(requestString);//5
				insData.add(null);//6
	
				try
				{
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						try {
						res = api.executeApi();
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					}
				}
				
				Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					HashMap<String,String> getResult =new HashMap<String,String>();
						
					getResult = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + getResult , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
					status=(String)getResult.get("active");
					errors=(String)getResult.get("errors");
					respResult.put("status", status);
					respResult.put("errors", errors);
					
					int updateResult = -1;
				
				
					ArrayList<String> updData = new ArrayList<String>();
					
					updData.add(groupId);//0 strGroupId
					updData.add(""+insertResult);//1 insertResult
					updData.add(res);//2
					updData.add(null);//3 transactionId
					updData.add(null);//4 status
					updData.add(userId);//5 userId
					updData.add(apiName);//6 apiName
					updData.add("");//7 conversionRate				
					updData.add("");	//8 fee					
	
					try
					{
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					respResult.put("error", "No Record found !");
				}
			}
			else
			{
				respResult.put("error", "Wise Receiver Id not found !");
			}
			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getRecepientIndividual(ArrayList recvDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String id="",status="",errors="";
		String groupId=(String)recvDetails.get(0);
		String userId=(String)recvDetails.get(1);
		String loginId=(String)recvDetails.get(2);
		String wiseRecipientId=(String)recvDetails.get(3);
		String apiName	= "WISEAPI_GET_RECEPIENT_INDV";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)recvDetails.get(4);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseRecipientId));
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			if(wiseRecipientId!=null && !"".equals(wiseRecipientId))
			{	
				int insertResult=-1;
				ArrayList<String> insData = new ArrayList<String>();
				insData.add(groupId);//0 strGroupId
				insData.add(userId);//1
				insData.add(loginId);//2
				insData.add("");//3
				insData.add(apiName);//4
				insData.add(requestString);//5
				insData.add(null);//6
	
				try
				{
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						try {
						res = api.executeApi();
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					}
				}
				
				Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					HashMap<String,String> getResult =new HashMap<String,String>();
						
					getResult = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + getResult , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
					id=(String)getResult.get("id");
					status=(String)getResult.get("active");
					errors=(String)getResult.get("errors");
					respResult.put("id", id);
					respResult.put("status", status);
					respResult.put("errors", errors);
					
					int updateResult = -1;
				
				
					ArrayList<String> updData = new ArrayList<String>();
					
					updData.add(groupId);//0 strGroupId
					updData.add(""+insertResult);//1 insertResult
					updData.add(res);//2
					updData.add(id);//3 transactionId
					updData.add(status);//4 status
					updData.add(userId);//5 userId
					updData.add(apiName);//6 apiName
					updData.add("");//7 conversionRate				
					updData.add("");	//8 fee					
	
					try
					{
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					respResult.put("error", "No Record found !");
				}
			}
			else
			{
				respResult.put("error", "Wise Receiver Id not found !");
			}
			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getRecepientList(ArrayList recvDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status="",errors="";
		String groupId=(String)recvDetails.get(0);
		String userId=(String)recvDetails.get(1);
		String loginId=(String)recvDetails.get(2);
		String currency=(String)recvDetails.get(3);
		String apiName	= "WISEAPI_GET_RECEPIENT_LIST";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)recvDetails.get(4);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), currency));
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			if(currency!=null && !"".equals(currency))
			{	
				int insertResult=-1;
				ArrayList<String> insData = new ArrayList<String>();
				insData.add(groupId);//0 strGroupId
				insData.add(userId);//1
				insData.add(loginId);//2
				insData.add("");//3
				insData.add(apiName);//4
				insData.add(requestString);//5
				insData.add(null);//6
	
				try
				{
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						try {
						res = api.executeApi();
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					}
				}
				
				Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				if (null != res && !"".equals(res)) {

					ArrayList<String> updData = new ArrayList<String>();
					updData.add(groupId);//0 strGroupId
					updData.add(""+insertResult);//1 insertResult
					updData.add(res);//2
					updData.add(null);//3 transactionId
					updData.add(null);//4 status
					updData.add(userId);//5 userId
					updData.add(apiName);//6 apiName
					updData.add("");//7 conversionRate				
					updData.add("");	//8 fee					
	
					try
					{
						int updateResult = intgCntrl.updateTxnWiseDetails(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
					
					// Logger.log("Adding bene of existing users : " + res, "WiseIntegrations.java", logName+apiName, null, Logger.CRITICAL, groupId);
					
					// add receivers from wise to DB
					processRecepientData(groupId, userId, apiName, res);
				}
				else
				{
					respResult.put("error", "No Record found !");
				}
			}
			else
			{
				respResult.put("error", "Wise currency Cannot be blanck !");
			}
			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String,String> getRecepientAccountRequirement(ArrayList recvDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status="",errors="";
		String groupId=(String)recvDetails.get(0);
		String userId=(String)recvDetails.get(1);
		String loginId=(String)recvDetails.get(2);
		String destinationCurrency=(String)recvDetails.get(3);
		String sendAmount=(String)recvDetails.get(4);
		String apiName	= "WISEAPI_GET_RECEPIENT_ACCOUNT_REQUIREMENT";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			//api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)recvDetails.get(5);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), destinationCurrency,sendAmount));
			
			String res = "";
			
			//api.setRequestBodyData();
			
			//String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			if(destinationCurrency!=null && !"".equals(destinationCurrency))
			{	
				int insertResult=-1;
				ArrayList<String> insData = new ArrayList<String>();
				insData.add(groupId);//0 strGroupId
				insData.add(userId);//1
				insData.add(loginId);//2
				insData.add("");//3
				insData.add(apiName);//4
				insData.add("");//5
				insData.add(null);//6
	
				try
				{
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						try {
						res = api.executeApi();
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					}
				}
				
				Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					String accountMinLength="",accountMaxLength="",accountKey="",accountRequired="";
					String ifscMinLength="",ifscMaxLength="",ifscKey="",ifscRequired="";
					
					if(res.contains("Account number") || res.contains("IFSC Code"))
					{
						try 
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(res.trim());
							String jsonData = String.valueOf(arrJson.get(0));
							Logger.log("jsonData :" + jsonData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
							org.json.JSONObject jsonProductObject = new org.json.JSONObject(jsonData);
							Logger.log("fieldsList :" + jsonProductObject.get("fields"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
							String jsonFieldsData = String.valueOf(jsonProductObject.get("fields"));
							org.json.JSONArray arrFields = new org.json.JSONArray(jsonFieldsData.trim());
							for (int i=0; i<arrFields.length(); i++) //arrJson.length()
							{
								Logger.log("fields :" + arrFields.get(i).toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
								if(arrFields.get(i).toString()!=null && arrFields.get(i).toString().contains("Account number"))
								{
									String jsonAccountData = String.valueOf(arrFields.get(i));
									Logger.log("jsonAccountData :" + jsonAccountData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
									org.json.JSONObject jsonAccountObject = new org.json.JSONObject(jsonAccountData);
									Logger.log("group :" + jsonAccountObject.get("group"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
									String jsonGroupData = String.valueOf(jsonAccountObject.get("group"));
									org.json.JSONArray arrGroup = new org.json.JSONArray(jsonGroupData.trim());
									for (int j=0; j<arrGroup.length(); j++) //arrJson.length()
									{
										String jsonGroupValue = String.valueOf(arrGroup.get(j));
										org.json.JSONObject jsonGroupObject = new org.json.JSONObject(jsonGroupValue);
										accountMinLength=String.valueOf(jsonGroupObject.get("minLength"))	== null ? "" : String.valueOf(jsonGroupObject.get("minLength"));
										accountMaxLength=String.valueOf(jsonGroupObject.get("maxLength"))	== null ? "" : String.valueOf(jsonGroupObject.get("maxLength"));
										accountKey=String.valueOf(jsonGroupObject.get("key"))	== null ? "" : String.valueOf(jsonGroupObject.get("key"));
										accountRequired=String.valueOf(jsonGroupObject.get("required"))	== null ? "" : String.valueOf(jsonGroupObject.get("required"));
										Logger.log("Account minLength :" + accountMinLength, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
										Logger.log("Account maxLength :" + accountMaxLength, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
										Logger.log("Account required :" + accountRequired, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
										
									}
								}
								
								if(arrFields.get(i).toString()!=null && arrFields.get(i).toString().contains("IFSC Code"))
								{
									String jsonAccountData = String.valueOf(arrFields.get(i));
									Logger.log("jsonAccountData :" + jsonAccountData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
									org.json.JSONObject jsonAccountObject = new org.json.JSONObject(jsonAccountData);
									Logger.log("group :" + jsonAccountObject.get("group"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
									String jsonGroupData = String.valueOf(jsonAccountObject.get("group"));
									org.json.JSONArray arrGroup = new org.json.JSONArray(jsonGroupData.trim());
									for (int j=0; j<arrGroup.length(); j++) //arrJson.length()
									{
										String jsonGroupValue = String.valueOf(arrGroup.get(j));
										org.json.JSONObject jsonGroupObject = new org.json.JSONObject(jsonGroupValue);
										ifscMinLength=String.valueOf(jsonGroupObject.get("minLength"))	== null ? "" : String.valueOf(jsonGroupObject.get("minLength"));
										ifscMaxLength=String.valueOf(jsonGroupObject.get("maxLength"))	== null ? "" : String.valueOf(jsonGroupObject.get("maxLength"));
										ifscKey=String.valueOf(jsonGroupObject.get("key"))	== null ? "" : String.valueOf(jsonGroupObject.get("key"));
										ifscRequired=String.valueOf(jsonGroupObject.get("required"))	== null ? "" : String.valueOf(jsonGroupObject.get("required"));
										Logger.log("IFSC minLength :" + ifscMinLength, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
										Logger.log("IFSC maxLength :" + ifscMaxLength, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
										Logger.log("IFSC required :" + ifscRequired, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
										
									}
								}
							}
							respResult.put("accountMinLength", accountMinLength);
							respResult.put("accountMaxLength", accountMaxLength);
							respResult.put("accountKey", accountKey);
							respResult.put("accountRequired", accountRequired);
							respResult.put("ifscMinLength", ifscMinLength);
							respResult.put("ifscMaxLength", ifscMaxLength);
							respResult.put("ifscKey", ifscKey);
							respResult.put("ifscRequired", ifscRequired);
							respResult.put("requirementResponse", res);
						}
						catch(Throwable t)
						{
							Logger.log("Error while Parsing response ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
							
					}
					else if(res.contains("errors"))
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						ArrayList<String> reqData = new ArrayList<String>();
						reqData.add(res);
						HashMap<String,String> getResult =new HashMap<String,String>();
						getResult = trjsonp.readJSONRequestData(reqData);	
						Logger.log("getResult :" + getResult, "AccountRequirement.jsp", "AccountRequirement", null, Logger.INFO);
						errors=(String)getResult.get("errors");
						respResult.put("errors", errors);
						respResult.put("requirementResponse", res);
					}
					else if(res.contains("error"))
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						ArrayList<String> reqData = new ArrayList<String>();
						reqData.add(res);
						HashMap<String,String> getResult =new HashMap<String,String>();
						getResult = trjsonp.readJSONRequestData(reqData);	
						Logger.log("getResult :" + getResult, "AccountRequirement.jsp", "AccountRequirement", null, Logger.INFO);
						errors=(String)getResult.get("error");
						respResult.put("errors", errors);
						respResult.put("requirementResponse", res);
					}
					else
					{
						respResult.put("errors", "No Response");
						respResult.put("requirementResponse", res);
					}
					
					
					int updateResult = -1;
				
				
					ArrayList<String> updData = new ArrayList<String>();
					
					updData.add(groupId);//0 strGroupId
					updData.add(""+insertResult);//1 insertResult
					updData.add(res);//2
					updData.add(null);//3 transactionId
					updData.add(null);//4 status
					updData.add(userId);//5 userId
					updData.add(apiName);//6 apiName
					updData.add("");//7 conversionRate				
					updData.add("");	//8 fee					
	
					try
					{
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					respResult.put("error", "No Record found !");
				}
			}
			else
			{
				respResult.put("error", "Wise currency Cannot be blanck !");
			}
			
		}	
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getExistingProfile(ArrayList recvDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status="",errors="";
		String groupId=(String)recvDetails.get(0);
		String userId=(String)recvDetails.get(1);
		String loginId=(String)recvDetails.get(2);
		String apiName	= "WISEAPI_GET_EXISTING_PROFILE";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)recvDetails.get(3);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			if(accessToken!=null && !"".equals(accessToken))
			{	
				int insertResult=-1;
				ArrayList<String> insData = new ArrayList<String>();
				insData.add(groupId);//0 strGroupId
				insData.add(userId);//1
				insData.add(loginId);//2
				insData.add("");//3
				insData.add(apiName);//4
				insData.add(requestString);//5
				insData.add(null);//6
	
				try
				{
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						try {
						res = api.executeApi();
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					}
				}
				
				Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					String profileId="",email="",active="",firstName="",lastName="",phoneNumber="",dateOfBirth="",countryCode="",occupation="";
					
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					try 
					{
						ArrayList<String> reqData1 = new ArrayList<String>();
						reqData1.add(res);
						HashMap<String,String> getResult1 =new HashMap<String,String>();
						getResult1 = trjsonp.readJSONRequestData(reqData1);	
						Logger.log("getResult1 :" + getResult1, "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("profileId :" + getResult1.get("id"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("email :" + getResult1.get("email"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("active :" + getResult1.get("active"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("details :" + getResult1.get("details"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);	
						profileId=(String)getResult1.get("id");
						email=(String)getResult1.get("email");
						active=(String)getResult1.get("active");
						
						String profileData = String.valueOf(getResult1.get("details"));
						org.json.JSONObject jsonProfileObject = new org.json.JSONObject(profileData);
						Logger.log("jsonProfileObject :" + jsonProfileObject, "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("firstName :" + jsonProfileObject.get("firstName"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("lastName :" + jsonProfileObject.get("lastName"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("phoneNumber :" + jsonProfileObject.get("phoneNumber"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						Logger.log("dateOfBirth :" + jsonProfileObject.get("dateOfBirth"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						firstName=jsonProfileObject.isNull("firstName")?"":(String)jsonProfileObject.get("firstName");
						lastName=jsonProfileObject.isNull("lastName")?"":(String)jsonProfileObject.get("lastName");
						phoneNumber=jsonProfileObject.isNull("phoneNumber")?"":(String)jsonProfileObject.get("phoneNumber");
						dateOfBirth=jsonProfileObject.isNull("dateOfBirth")?"":(String)jsonProfileObject.get("dateOfBirth");
						occupation = jsonProfileObject.isNull("occupation")? "" : (String)jsonProfileObject.get("occupation");
						
						String addressData = String.valueOf(jsonProfileObject.get("address"));
						org.json.JSONObject jsonAddressObject = new org.json.JSONObject(addressData);
						Logger.log("countryCode :" + jsonAddressObject.get("countryCode"), "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
						countryCode=(String)jsonAddressObject.get("countryCode");
						
						respResult.put("profileId", profileId);
						respResult.put("email", email);
						respResult.put("active", active);
						respResult.put("firstName", firstName);
						respResult.put("lastName", lastName);
						respResult.put("phoneNumber", phoneNumber);
						respResult.put("dateOfBirth", dateOfBirth);
						respResult.put("countryCode", countryCode);
						respResult.put("occupation", occupation);
						respResult.put("addressData", addressData);
						
						String city = jsonAddressObject.has("city") ? (String) jsonAddressObject.get("city") : "";
						respResult.put("city", city);
						String postCode = jsonAddressObject.has("postCode") ? (String) jsonAddressObject.get("postCode") : "";
						respResult.put("postCode", postCode);
						String firstLine = jsonAddressObject.has("firstLine") ? (String) jsonAddressObject.get("firstLine") : "";
						respResult.put("firstLine", firstLine);
						String state = jsonAddressObject.has("state") ? (String) jsonAddressObject.get("state") : "";
						respResult.put("state", state);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
					int updateResult = -1;
				
				
					ArrayList<String> updData = new ArrayList<String>();
					
					updData.add(groupId);//0 strGroupId
					updData.add(""+insertResult);//1 insertResult
					updData.add(res);//2
					updData.add(null);//3 transactionId
					updData.add(null);//4 status
					updData.add(userId);//5 userId
					updData.add(apiName);//6 apiName
					updData.add("");//7 conversionRate				
					updData.add("");	//8 fee					
	
					try
					{
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					respResult.put("error", "No Record found !");
				}
			}
			else
			{
				respResult.put("error", "Access Token Cannot be blanck !");
			}
			
		}	
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> updateUserProfile(ArrayList userProfileDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String ids="",errors="";
		String groupId=(String)userProfileDetails.get(0);
		String userId=(String)userProfileDetails.get(1);
		String loginId=(String)userProfileDetails.get(2);
		String firstName=(String)userProfileDetails.get(3);
		String lastName=(String)userProfileDetails.get(4);
		String dateOfBirth=(String)userProfileDetails.get(5);
		String mobileNo=(String)userProfileDetails.get(6);
		String accessToken=(String)userProfileDetails.get(7);
		//String refresh_token=(String)userProfileDetails.get(8);
		String country=(String)userProfileDetails.get(9);
		String firstLine=(String)userProfileDetails.get(10);
		String postCode=(String)userProfileDetails.get(11);
		String city=(String)userProfileDetails.get(12);
		String state=(String)userProfileDetails.get(13);
		String occupation=(String)userProfileDetails.get(14);
		String profileId=(String)userProfileDetails.get(15);
		
		openCloseUpdateWindow(userProfileDetails, true);
		
		// update profile
	    String apiName	= "WISEAPI_UPDATE_USER_PROFILE";
	    Logger.log("userProfileDetails inside method : " + userProfileDetails , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			String type="";
			if(null != propMap && propMap.size() > 0)
			{
				type 	  		  = propMap.get("type") == null ? "" : propMap.get("type");
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			String res = "";
			
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(type); //type
			reqValueList.add(firstName); //firstName
			reqValueList.add(lastName); //lastName
			reqValueList.add(dateOfBirth); //dateOfBirth
			reqValueList.add(mobileNo); //mobileNo
			reqValueList.add(profileId); //profileId
			Logger.log("reqValueList : " + reqValueList , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			ids 	= resultHM.get("id") == null ? "" :resultHM.get("id");
			errors 	= resultHM.get("errors") == null ? "" :resultHM.get("errors");
			
			Logger.log("ids :" + ids, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<>();				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(ids);//3 profileId
				updData.add("");//4 status
				updData.add(userId);//5 userId
				updData.add("");//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee		

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(updateResult!=-1)
				{
					// update address
					ArrayList<String> addressDtls = new ArrayList<>();
					addressDtls.add(groupId);//0 groupId
					addressDtls.add(userId);//1 userId
					addressDtls.add(loginId);//2 loginId/emailid
					addressDtls.add(accessToken); //3 accessToken
					addressDtls.add(profileId); //4 profileid
					addressDtls.add(country); //5 country
					addressDtls.add(firstLine); //6 country
					addressDtls.add(postCode); //7 postCode
					addressDtls.add(city); //8 city
					addressDtls.add(state); //9 state
					addressDtls.add(occupation); //10 occupation
					try
					{
						HashMap<String,String> createUserProfileAddress = createUserProfileAddress(addressDtls);
						
						respResult.put("addressId", createUserProfileAddress.get("id"));
						respResult.put("addressErrors", createUserProfileAddress.get("errors"));
						
						Logger.log("final response update User Profile Address Response: " + createUserProfileAddress, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateUserProfileAddress : " + addressDtls, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
			}
			
		}		
		
		respResult.put("id", ids);
		respResult.put("errors", errors);
		
		openCloseUpdateWindow(userProfileDetails, false);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> openCloseUpdateWindow(ArrayList userProfileAddressDetails, boolean open) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String ids="",errors="";
		String groupId=(String)userProfileAddressDetails.get(0);
		String userId=(String)userProfileAddressDetails.get(1);
		String loginId=(String)userProfileAddressDetails.get(2);
		String accessToken=(String)userProfileAddressDetails.get(7);
		String profileId=(String)userProfileAddressDetails.get(15);
		 
	    String apiName	= "WISEAPI_OPEN_CLOSE_UPDATE_WINDOW";
	    //Logger.log("userProfileDetails inside method : " + userProfileAddressDetails , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			if(open) {
				api.setReqMethod("POST");
			} else {
				api.setReqMethod("DELETE");
			}
			
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			 
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//https://api.sandbox.transferwise.tech/v1/profiles/{profileId}/update-window
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), profileId));
			
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add("");//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			String res = "";
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
//			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
//			int updateResult = -1;
//			if(null != res && !"".equals(res))
//			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add(ids);//3 profileId
				updData.add("");//4 status
				updData.add(userId);//5 userId
				updData.add("");//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee		

				try
				{
					intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
//			}
			
		}		
		
		respResult.put("id", ids);
		respResult.put("errors", errors);
		
		return respResult;
	}
	
	public HashMap<String,String> createIdentificationDocument(ArrayList documentDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String success="",errors="";
		String groupId=(String)documentDetails.get(0);
		String userId=(String)documentDetails.get(1);
		String loginId=(String)documentDetails.get(2);
		String accessToken=(String)documentDetails.get(3);
		String profileId=(String)documentDetails.get(4);
		
		String firstName=(String)documentDetails.get(5);
		String lastName=(String)documentDetails.get(6);
		String type=(String)documentDetails.get(7);
		String uniqueIdentifier=(String)documentDetails.get(8);
		String issueDate=(String)documentDetails.get(9); // 2017-12-31
		String issuerCountry=(String)documentDetails.get(10);
		String issuerState=(String)documentDetails.get(11);
		String expiryDate=(String)documentDetails.get(12);  // 2027-12-31
		String ssn=(String)documentDetails.get(13);
		 
	    String apiName	= "WISEAPI_CREATE_IDENTIFICATION_DOCUMENT";
	    Logger.log("createIdentificationDocument inside method : " + documentDetails , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			 	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), profileId));
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(firstName);  
			reqValueList.add(lastName);  
			if(ssn != null && !ssn.isEmpty()) {
				reqValueList.add("SSN");  
				reqValueList.add(ssn); 
			} else {
				reqValueList.add(type);  
				reqValueList.add(uniqueIdentifier); 
			}			
			reqValueList.add(issueDate == null ? "" : issueDate);
			reqValueList.add(issuerCountry == null ? "" : issuerCountry);
			reqValueList.add(issuerState == null ? "" : issuerState);
			reqValueList.add(expiryDate == null ? "" : expiryDate);
			Logger.log("reqValueList : " + reqValueList , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI createIdentificationDocument getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("createIdentificationDocument() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);//0 groupId
			insData.add(userId);//1 userId
			insData.add(loginId);//2 loginId
			insData.add(null);//3 rgtn
			insData.add(apiName);//4 apiName
			insData.add(requestString);//5 requestString
			insData.add(null);//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			String res = "";
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			errors 	= resultHM.get("errorMessage") == null ? "" :resultHM.get("errorMessage");
			success = resultHM.get("success") == null ? "" :resultHM.get("success");	
			
			int updateResult = -1;
			
			if(null != res && !res.isEmpty())
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add("");//3 addressID
				updData.add("");//4 status
				updData.add(loginId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			} else {
				Logger.log("res in else : " + res , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			}
			
		}		
		
		respResult.put("success", success);
		respResult.put("errors", errors);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> getDeliveryEstimate(ArrayList txnDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String res = "";
		String estimatedDeliveryDate="",status="",errors="";
		String groupId=(String)txnDetails.get(0);
		String userId=(String)txnDetails.get(1);
		String loginId=(String)txnDetails.get(2);
		String rgtn=(String)txnDetails.get(3);
		String wiseTransactionId=(String)txnDetails.get(4);
		String apiName	= "WISEAPI_GET_DELIVERY_ESTIMATE";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)txnDetails.get(5);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseTransactionId));
			
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<>();
			insData.add(groupId);//0 strGroupId
			insData.add(userId);//1
			insData.add(loginId);//2
			insData.add(rgtn);//3
			insData.add(apiName);//4
			insData.add(requestString);//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
			 
			estimatedDeliveryDate = resultHM.get("estimatedDeliveryDate") == null ? "" :resultHM.get("estimatedDeliveryDate");
			status 	= resultHM.get("status") == null ? "" :resultHM.get("status");
			errors	= resultHM.get("errors") == null ? "" :resultHM.get("errors");
			
			Logger.log("estimatedDeliveryDate :" + estimatedDeliveryDate, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add("");//3 profileId
				updData.add(status);//4 status
				updData.add(userId);//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee			
				updData.add(estimatedDeliveryDate);//9 estimatedDeliveryDate

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
		}		
		
		respResult.put("estimatedDeliveryDate", estimatedDeliveryDate);
		respResult.put("status", status);
		respResult.put("errors", errors);
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> createWebhookSubscription(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String ids = "", errors = "", status = "F", connectionTimeOut = "", readTimeOut = "", client_id = "", res = "";
				
	    String apiName	= "WISEAPI_CREATE_WEBHOOK_SUBSCRIPTION";
		
		APIHandler api = new APIHandler(remitAPIReqDTO.getGroupId(), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			try
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
				client_id 			= getPropVal(remitAPIReqDTO.getGroupId(),clientId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in createWebhookSubscription getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("client_id : " + client_id, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
					
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//get access token for header
			try
			{
				if("".equals(remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken()))
				{
					ArrayList tokenDetails = new ArrayList();
					
					tokenDetails.add(remitAPIReqDTO.getGroupId());
					tokenDetails.add(remitAPIReqDTO.getUserId());
					tokenDetails.add("");
					
					HashMap<String,String> tokenMap = getClientToken(tokenDetails);
					
					if(null != tokenMap && tokenMap.size() > 0)
						remitAPIReqDTO.setAccessToken((tokenMap.containsKey("client_access_token") ? tokenMap.get("client_access_token") : "").trim());
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getClientToken", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, remitAPIReqDTO.getGroupId());
			}
			
			//set headers
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			 
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), client_id));
			
			//set request
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(remitAPIReqDTO.getWebhookName() == null ? "" : remitAPIReqDTO.getWebhookName());   //name
			reqValueList.add(remitAPIReqDTO.getTriggerOn() == null ? "" : remitAPIReqDTO.getTriggerOn());  		//trigger_on
			reqValueList.add(remitAPIReqDTO.getRedirectUrl() == null ? "" : remitAPIReqDTO.getRedirectUrl());	//url  
			  
			Logger.log("reqValueList : " + reqValueList , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			Logger.log("createWebhookSubscription api details : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(apiName);						//2 requestType
			insData.add(api.getRequestBody());			//3 request
			insData.add(remitAPIReqDTO.getWebhookName()); //4 webhookName
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 

			try
			{
				insertResult = intgCntrl.insertWebhookDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertWebhookDetails : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	
			
			if(null != res && !"".equals(res))
			{
				try
				{
					ArrayList<String> reqData = new ArrayList<String>();			
					reqData.add(res);			
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					if(null != resultHM)
					{
						ids = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
					}
	
					if(null != ids && !"".equals(ids))
						status = "S";
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing response : " + res, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				int updateResult = -1;
				
				insData.add(""+insertResult);	//6 insertResult
				insData.add(res);				//7 response
				insData.add(status);			//8 status
				insData.add(ids);				//9 whId	
				
				try
				{
					updateResult = intgCntrl.updateWebhookDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateWebhookDetails method", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			respResult.put("status", status);
			respResult.put("responseData", res);
			respResult.put("id", ids);
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		return respResult;
	}
	
	public HashMap<String,String> listApplicationWebhookSubscriptions(ArrayList recvDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String status = "", errors = "";
		
		String groupId	= ((String)recvDetails.get(0) == null ? "" : (String)recvDetails.get(0)).trim();
		String userId	= ((String)recvDetails.get(1) == null ? "" : (String)recvDetails.get(1)).trim();
		String loginId	= ((String)recvDetails.get(2) == null ? "" : (String)recvDetails.get(2)).trim();
		
		String apiName	= "WISEAPI_LIST_APPLICATION_WEBHOOK_SUBSCRIPTIONS";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String clientId="", readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				clientId			= propMap.get("clientId") == null ? "" : propMap.get("clientId");
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			accessToken = ((String)recvDetails.get(3) == null ? "" : (String)recvDetails.get(3)).trim();
			//get access token for header
			
			try
			{
				if("".equals(accessToken == null ? "" : accessToken))
				{
					ArrayList tokenDetails = new ArrayList();
					
					tokenDetails.add(groupId);
					tokenDetails.add(userId);
					tokenDetails.add("");
					
					HashMap<String,String> tokenMap = getClientToken(tokenDetails);
					
					if(null != tokenMap && tokenMap.size() > 0)
						accessToken = ((tokenMap.containsKey("client_access_token") ? tokenMap.get("client_access_token") : "").trim());
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getClientToken", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), clientId));
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			 	
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);// 0 strGroupId
			insData.add(userId);// 1
			insData.add(loginId);// 2
			insData.add("");// 3
			insData.add(apiName);// 4
			insData.add(requestString);// 5
			insData.add(null);// 6

			try {
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			} catch (Throwable t) {
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
			}

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					try {
						res = api.executeApi();
					} catch (Throwable t) {
						Logger.log("Error while calling execute API: ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
				}
			}

			Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (null != res && !"".equals(res)) 
			{	
				respResult.put("res", res);
				
				int updateResult = -1;

				ArrayList<String> updData = new ArrayList<String>();

				updData.add(groupId);// 0 strGroupId
				updData.add("" + insertResult);// 1 insertResult
				updData.add(res);// 2
				updData.add(null);// 3 transactionId
				updData.add(null);// 4 status
				updData.add(userId);// 5 userId
				updData.add(apiName);// 6 apiName
				updData.add("");// 7 conversionRate
				updData.add(""); // 8 fee

				try {
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}
			} else {
				respResult.put("error", "No Record found !");
			}
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> deleteApplicationWebhookSubscription(ArrayList recvDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status="",errors="";
		String groupId=(String)recvDetails.get(0);
		String userId=(String)recvDetails.get(1);
		String loginId=(String)recvDetails.get(2);
		String webhookSubscriptionId=(String)recvDetails.get(3);
		
		String apiName	= "WISEAPI_DELETE_APPLICATION_WEBHOOK_SUBSCRIPTION";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("DELETE");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String clientId = "", readTimeOut = "", connectionTimeOut = "", accessToken="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				clientId = propMap.get("clientId") == null ? "" : propMap.get("clientId");
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			
			accessToken=(String)recvDetails.get(4);
			
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), clientId, webhookSubscriptionId));
			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			if(webhookSubscriptionId!=null && !"".equals(webhookSubscriptionId))
			{	
				int insertResult=-1;
				ArrayList<String> insData = new ArrayList<String>();
				insData.add(groupId);//0 strGroupId
				insData.add(userId);//1
				insData.add(loginId);//2
				insData.add("");//3
				insData.add(apiName);//4
				insData.add(requestString);//5
				insData.add(null);//6
	
				try
				{
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						try {
						res = api.executeApi();
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling execute API: " , "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					}
				}
				
				Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					HashMap<String,String> getResult =new HashMap<String,String>();
						
					getResult = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + getResult , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
					
					status=(String)getResult.get("active");
					errors=(String)getResult.get("errors");
					respResult.put("status", status);
					respResult.put("errors", errors);
					
					int updateResult = -1;
				
				
					ArrayList<String> updData = new ArrayList<String>();
					
					updData.add(groupId);//0 strGroupId
					updData.add(""+insertResult);//1 insertResult
					updData.add(res);//2
					updData.add(null);//3 transactionId
					updData.add(null);//4 status
					updData.add(userId);//5 userId
					updData.add(apiName);//6 apiName
					updData.add("");//7 conversionRate				
					updData.add("");	//8 fee					
	
					try
					{
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					respResult.put("error", "No Record found !");
				}
			}
			else
			{
				respResult.put("error", "Wise Webhook Subscription Id Id not found !");
			}			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	// add receivers from wise to DB
	private void processRecepientData(String groupId, String userId, String apiName, String res) {
		try {
			JSONObject parsedResponse = new JSONObject(res);
			Map<String,String> wiseReceiverIdMap = new HashMap<>();
			if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("content")) {

				JSONArray content = parsedResponse.getJSONArray("content");
				if (content.length() > 0) {
					Receiver receiver = new Receiver();

					for (int i = 0; i < content.length(); i++) {

						JSONObject beneObject = content.getJSONObject(i);

						boolean active = beneObject.getBoolean("active");
						if (!active) {
							// delete the inactive beneficiary from DB as well
							String id = beneObject.has("id") ? beneObject.getLong("id") + "" : ""; // accountId
							receiver.deleteWiseReceiverFromDB(groupId, userId, id);
							continue; // inactive user, not need to add it in DB
						}

						String legalEntityType = beneObject.has("legalEntityType") ? beneObject.getString("legalEntityType") : "";
						if (!legalEntityType.equals("PERSON")) {
							continue; // only individual benes are allowed
						}

						String id = beneObject.has("id") ? beneObject.getLong("id") + "" : ""; // accountId
						wiseReceiverIdMap.put(id, id);
						
						// String creatorId = beneObject.has("creatorId") ? beneObject.getLong("creatorId")+"":"";
						// String profileId = beneObject.has("profileId") ? beneObject.getLong("profileId")+"":"";
						String recvCurrency = beneObject.has("currency") ? beneObject.getString("currency") : "";
						String recvCountry = beneObject.has("country") ? beneObject.getString("country") : "";
						String email = beneObject.has("email") ? beneObject.getString("email") : "";

						String type = beneObject.has("type") ? beneObject.getString("type") : "";
						if (type.equals("IndianUpi")) {
							// upi user, ignored
//							continue;
						}
						
						// String longAccountSummary = beneObject.has("longAccountSummary") ? beneObject.getString("longAccountSummary") : "";
						// String accountSummary = beneObject.has("accountSummary") ? beneObject.getString("accountSummary") : "";

						JSONObject nameObject = beneObject.getJSONObject("name");
						String fullName = nameObject.getString("fullName").trim();
						String firstName = "";
						String lastName = "";
						
						if (fullName != null && !fullName.isEmpty()) {
							String[] firstnameLastname = fullName.split(" ");
							firstName = firstnameLastname[0];
							if (firstnameLastname.length > 1) {
								lastName = firstnameLastname[firstnameLastname.length - 1];
							} else {
								lastName = "";
							}
						}
						
						JSONObject detailsObject = beneObject.getJSONObject("details");
						String accountNumber = detailsObject.has("accountNumber") ? detailsObject.getString("accountNumber") : "";
						String ifscCode = detailsObject.has("ifscCode") ? detailsObject.getString("ifscCode") : "";
						String accountType = detailsObject.has("accountType") ? detailsObject.getString("accountType") : "";

						String country = "", firstLine = "", postCode = "", city = "", state = "", wiseUpdateRequired="Y";
						if (beneObject.has("address")) {
							JSONObject addressObject = beneObject.getJSONObject("address");
							country = (addressObject.has("country") && !addressObject.isNull("country")) ? addressObject.getString("country") : "";
							firstLine = (addressObject.has("firstLine") && !addressObject.isNull("firstLine")) ? addressObject.getString("firstLine") : "";
							postCode = (addressObject.has("postCode") && !addressObject.isNull("postCode")) ? addressObject.getString("postCode") : "";
							city = (addressObject.has("city") && !addressObject.isNull("city")) ? addressObject.getString("city") : "TEMP";
							state = (addressObject.has("state") && !addressObject.isNull("state")) ? addressObject.getString("state") : "TEMP";
							wiseUpdateRequired = "N";
						} else {
							// TEMP values used for bene additional from wise
							country = "IN";
							firstLine = "TEMP";
							postCode = "000000";
							city = "TEMP";
							state = "TEMP";
							wiseUpdateRequired = "Y";
						}

						ReceiverRequestDTO recvAPIReqDto = new ReceiverRequestDTO();
						recvAPIReqDto.setWiseReceiverId(id);
						recvAPIReqDto.setGroupId(groupId);
						recvAPIReqDto.setClientId("WISE");
						recvAPIReqDto.setUserId(userId);
						recvAPIReqDto.setReceiverType("INDIVIDUAL");
						recvAPIReqDto.setAccountHolderName(fullName.trim());
						recvAPIReqDto.setFirstName(firstName.trim());
						recvAPIReqDto.setLastName(lastName.trim());
						recvAPIReqDto.setNickName(new com.api.remitGuru.component.util.RGUtil().generateOtp(6) + ""); // Auto generated 
						recvAPIReqDto.setAccountNo(accountNumber.trim());
						recvAPIReqDto.setRelationship("NA");
						recvAPIReqDto.setDob("");
						recvAPIReqDto.setAddress1(firstLine.trim());
						recvAPIReqDto.setAddress2(country.trim());
						recvAPIReqDto.setState(state.trim());
						recvAPIReqDto.setCity(city.trim());
						recvAPIReqDto.setZipcode(postCode.trim());
						recvAPIReqDto.setRecvCountry(country);
						recvAPIReqDto.setRecvCurrency(recvCurrency);
						recvAPIReqDto.setMobileNo("0000000000");
						recvAPIReqDto.setEmailId(email);
						if (type.equals("IndianUpi")) {
							// upi user
							recvAPIReqDto.setRecvMode("UPI"); // DC or UPI
						} else {
							// IndianLocal - bank user
							recvAPIReqDto.setRecvMode("DC"); // DC or UPI
						}
						if (accountType != null && !accountType.isEmpty()) {
							recvAPIReqDto.setAccountType(accountType.charAt(0) + "");
						} else {
							recvAPIReqDto.setAccountType("S");
						}

						recvAPIReqDto.setRecvCountry((recvCountry != null && !recvCountry.isEmpty()) ? recvCountry : "IN"); // "IN"
						recvAPIReqDto.setRecvCurrency((recvCurrency != null && !recvCurrency.isEmpty()) ? recvCurrency : "INR"); // "INR"
						recvAPIReqDto.setTwofa("N");// ": "N",
						recvAPIReqDto.setIsSameBank("N");// ": "Y",
						recvAPIReqDto.setMobileCountryCode("91");// ": "91",
						recvAPIReqDto.setFavouriteFlag("0");// ": "0",
						recvAPIReqDto.setWiseUpdateRequired(wiseUpdateRequired);						

						String bankName = "";
						String bankCity = "";
						String bankBranch = "";
						String branchCode = "";
						String bankState = "";
						String bankAddress = "";
						if (ifscCode != null && !ifscCode.isEmpty()) {
							// get bank details based on IFSC
							BankController bankCntrl = new com.api.remitGuru.web.controller.BankController();
							ArrayList<String[]> result = bankCntrl.getBankDetailsforIFSC(groupId, ifscCode,"","");
							if (result != null && result.size() > 0) {
								String[] temp = (String[]) result.get(0);
								bankName = temp[0] == null ? "" : temp[0];
								bankCity = temp[1] == null ? "" : temp[1];
								bankBranch = temp[2] == null ? "" : temp[2];
								branchCode = temp[3] == null ? "" : temp[3];
								bankState = temp[5] == null ? "" : temp[5];
								bankAddress = temp[6] == null ? "" : temp[6];
							}
						}
						recvAPIReqDto.setBankName(bankName);
						recvAPIReqDto.setBankAddress(bankAddress);
						recvAPIReqDto.setBankState(bankState);
						recvAPIReqDto.setBankCity(bankCity);
						recvAPIReqDto.setBankBranch(bankBranch);
						recvAPIReqDto.setBranchCode(branchCode);
						try {
							receiver.addReceiver2(recvAPIReqDto);
						} catch (Throwable t) {
							Logger.log("Error occurred while saving beneficiary from wise", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
						}
					}
					
					// get all the wise user list from DB
					WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
					ArrayList wiseReceiverIdList = intgCntrl.getWiseReceiverIdList(groupId, userId);
					if (wiseReceiverIdList != null && !wiseReceiverIdList.isEmpty()) {
						for (int i = 0; i < wiseReceiverIdList.size(); i++) {
							String[] temp = (String[]) wiseReceiverIdList.get(i);
							if (temp[0] != null && !temp[0].isEmpty() && !wiseReceiverIdMap.containsKey(temp[0])) {
								// id only present in our DB, so delete it
								receiver.deleteWiseReceiverFromDB(groupId, userId, temp[0]);
							}
						}
					}
				}

			} else {
				Logger.log("No records found", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error occurred while parsing response", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
		}
	}
	
	public HashMap<String,String> wiseChekUserExistance(ArrayList userDetails) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		String ids = "", errors = "";
		String groupId = (String) userDetails.get(0);
		String userId = userDetails.get(1) == null || ((String) userDetails.get(1)).isEmpty() ? "-7" : (String) userDetails.get(1);
		String loginId = (String) userDetails.get(2);
		String accessToken = (String) userDetails.get(3);
		String registrationCode = (String) userDetails.get(4);
		String apiName = "WISEAPI_CREATE_USER";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String, String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "";

			try {
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			String language = "";
			if (null != propMap && propMap.size() > 0) {
				language = propMap.get("language") == null ? "" : propMap.get("language");
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			api.setReqPropertyMap(reqPropertyMap);

			String res = "";

			if("SCB".equalsIgnoreCase(groupId))
				loginId = (userId.trim()+"@sc-itt.wise.com").trim();
			
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(loginId); // email
			reqValueList.add(registrationCode); // registrationCode
			reqValueList.add(language); // language
			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			String requestString = api.getRequestBody();

			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.CONF, groupId);

			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<>();
			insData.add(groupId);// 0 groupId
			insData.add(userId);// 1 userId
			insData.add(loginId);// 2 loginId
			insData.add(null);// 3 rgtn
			insData.add(apiName);// 4 apiName
			insData.add(requestString);// 5 requestString
			insData.add(null);// 6 sourceAmount

			try {
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			} catch (Throwable t) {
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
			}

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					res = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
				}
			}

			Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

			ArrayList<String> reqData = new ArrayList<>();

			reqData.add(res);

			Map<String, String> resultHM = trjsonp.readJSONRequestData(reqData);

			Logger.log("parsedResponse resultHM : " + resultHM, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			ids = resultHM.get("id") == null ? "" : resultHM.get("id");
			errors = resultHM.get("errors") == null ? "" : resultHM.get("errors");
			Logger.log("id :" + ids, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			int updateResult = -1;

			if (null != res && !"".equals(res)) {
				ArrayList<String> updData = new ArrayList<>();

				updData.add(groupId);// 0 strGroupId
				updData.add("" + insertResult);// 1 insertResult
				updData.add(res);// 2
				updData.add(ids);// 3 access_token
				updData.add("");// 4 status
				updData.add(loginId);// 5 userId
				updData.add(apiName);// 6 apiName
				updData.add("");// 7 conversionRate
				updData.add(""); // 8 fee

				try {
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(updateResult!=-1 && "".equals(errors))
				{
					ArrayList<String> updProfileData = new ArrayList<String>();
					
					updProfileData.add(groupId);//0 groupId
					updProfileData.add(userId);//1 userId
					updProfileData.add(registrationCode);//2 registrationCode
					
					try
					{
						updateResult = intgCntrl.updateSenderRegistrationCode(updProfileData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSenderRegistrationCode tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}					
				}
				
				try
				{
					Logger.log("updateWiseExistingUserStatus : ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
					
					ArrayList<String> updProfileData = new ArrayList<String>();
					updProfileData.add(groupId);//0 groupId
					updProfileData.add(userId);//1 userId
					updProfileData.add(registrationCode);//2 registrationCode
					
					if (res.contains("NOT_UNIQUE")) {
						updProfileData.add("Y");// 3 wiseExistingUser
					} else {
						updProfileData.add("N");// 3 wiseExistingUser
					}
					
					Logger.log("updateWiseExistingUserStatus : " + updProfileData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
					
					updateResult = intgCntrl.updateWiseExistingUserStatus(updProfileData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateWiseExistingUserStatus", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
			}

		}

		respResult.put("id", ids);
		respResult.put("errors", errors);
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

		return respResult;
	}
	
	public HashMap<String, String> wiseVerifyUser(ArrayList recvDetails) {
		HashMap<String, String> respResult = new HashMap<>();
		String status = "", errors = "";
		String groupId = (String) recvDetails.get(0);
		String userId = (String) recvDetails.get(1);
		String loginId = (String) recvDetails.get(2);
		String wiseProfileId = (String) recvDetails.get(3);
		String accessToken = (String) recvDetails.get(4);
		
		String apiName = "WISEAPI_VERIFY_USER";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String, String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "";

			try {
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			api.setReqPropertyMap(reqPropertyMap);
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseProfileId));

			api.setRequestBodyData();
			
			String requestString = api.getRequestBody();

			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.CONF, groupId);

			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (wiseProfileId != null && !"".equals(wiseProfileId)) {
				int insertResult = -1;
				ArrayList<String> insData = new ArrayList<>();
				insData.add(groupId);// 0 strGroupId
				insData.add(userId);// 1
				insData.add(loginId);// 2
				insData.add("");// 3
				insData.add(apiName);// 4
				insData.add(requestString);// 5
				insData.add(null);// 6

				try {
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				} catch (Throwable t) {
					Logger.log("Error while calling insertTxnWiseDetails : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}

				String res = "";
				if (insertResult > 0) {
					if ("N".equals(api.getStopFlag())) {
						try {
							res = api.executeApi();
						} catch (Throwable t) {
							Logger.log("Error while calling execute API: ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
						}
					} else {
						Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
					}
				}

				Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

				if (null != res && !"".equals(res)) {

					ArrayList<String> updData = new ArrayList<String>();
					updData.add(groupId);// 0 strGroupId
					updData.add("" + insertResult);// 1 insertResult
					updData.add(res);// 2
					updData.add(null);// 3 transactionId
					updData.add(null);// 4 status
					updData.add(userId);// 5 userId
					updData.add(apiName);// 6 apiName
					updData.add("");// 7 conversionRate
					updData.add(""); // 8 fee

					try {
						int updateResult = intgCntrl.updateTxnWiseDetails(updData);
					} catch (Throwable t) {
						Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}

					try {
						JSONObject parsedResponse = new JSONObject(res);
						if (null != parsedResponse && parsedResponse.length() > 0 && parsedResponse.has("routes")) {
							// String request_id = parsedResponse.has("request_id") ? parsedResponse.getString("request_id") : "";
							JSONArray routes = parsedResponse.getJSONArray("routes");
							if (routes.length() > 0) {
								for (int i = 0; i < routes.length(); i++) {
									JSONObject beneObject = routes.getJSONObject(i);
									String maximumEntitledAmount = beneObject.has("maximum_entitled_amount") ? beneObject.getLong("maximum_entitled_amount") + "" : "";
									String sourceCurrency = beneObject.has("source_currency") ? beneObject.getString("source_currency") : "";
									String currentStatus = beneObject.has("current_status") ? beneObject.getString("current_status") : "";
									if (sourceCurrency != null && !sourceCurrency.isEmpty() && sourceCurrency.equals("USD")) {
										respResult.put("maximum_entitled_amount", maximumEntitledAmount);
										respResult.put("source_currency", sourceCurrency);
										respResult.put("current_status", currentStatus);
										break;
									}
								}
							}
						} else {
							Logger.log("No records found", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
						}
					} catch (Throwable t) {
						Logger.log("Error occurred while parsing response", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}	
				} else {
					respResult.put("error", "No Response From API");
				}
			} else {
				respResult.put("error", "Invalid wise profile id.");
			}
		}

		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

		return respResult;
	}

	public HashMap<String, String> getExistingProfiles(ArrayList recvDetails) {
		HashMap<String, String> respResult = new HashMap<>();
		String status = "", errors = "";
		String groupId = (String) recvDetails.get(0);
		String userId = (String) recvDetails.get(1);
		String loginId = (String) recvDetails.get(2);
		String apiName = "WISEAPI_GET_EXISTING_PROFILES";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String, String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "", accessToken = "";

			try {
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			accessToken = (String) recvDetails.get(3);

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			api.setReqPropertyMap(reqPropertyMap);

			String res = "";

			api.setRequestBodyData();

			String requestString = api.getRequestBody();

			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.CONF, groupId);

			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (accessToken != null && !"".equals(accessToken)) {
				int insertResult = -1;
				ArrayList<String> insData = new ArrayList<>();
				insData.add(groupId);// 0 strGroupId
				insData.add(userId);// 1
				insData.add(loginId);// 2
				insData.add("");// 3
				insData.add(apiName);// 4
				insData.add(requestString);// 5
				insData.add(null);// 6

				try {
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}

				if (insertResult > 0) {
					if ("N".equals(api.getStopFlag())) {
						try {
							res = api.executeApi();
						} catch (Throwable t) {
							Logger.log("Error while calling execute API: ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
						}
					} else {
						Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
					}
				}

				Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

				if (null != res && !"".equals(res)) {
					String profileId = "", email = "", active = "", firstName = "", lastName = "", phoneNumber = "", dateOfBirth = "", countryCode = "", occupation = "";

					try {

						JSONArray profilesArray = new JSONArray(res);
						if (profilesArray != null && profilesArray.length() > 0) {

							for (int i = 0; i < profilesArray.length(); i++) {
								JSONObject profile = profilesArray.getJSONObject(i);
								if (profile.has("type") && profile.getString("type").equals("PERSONAL")) {

									profileId = profile.has("id") ? profile.getLong("id") + "" : "";
									String wiseUserId = profile.has("userId") ? profile.getLong("userId") + "" : "";

									email = profile.has("email") ? profile.getString("email") : "";
									active = profile.has("active") ? profile.getString("active") : "";

									firstName = profile.has("firstName") ? profile.getString("firstName") : "";
									lastName = profile.has("lastName") ? profile.getString("lastName") : "";
									phoneNumber = profile.has("phoneNumber") ? profile.getString("phoneNumber") : "";
									dateOfBirth = profile.has("dateOfBirth") ? profile.getString("dateOfBirth") : "";
									String currentState = profile.has("currentState") ? profile.getString("currentState") : "";

									JSONObject addressJsonObject = profile.getJSONObject("address");
									String addressData = addressJsonObject.toString();

									String addressFirstLine = addressJsonObject.has("addressFirstLine") ? addressJsonObject.getString("addressFirstLine") : "";
									String city = addressJsonObject.has("city") ? addressJsonObject.getString("city") : "";
									countryCode = addressJsonObject.has("countryIso2Code") ? addressJsonObject.getString("countryIso2Code") : "";
									String postCode = addressJsonObject.has("postCode") ? addressJsonObject.getString("postCode") : "";
									String stateCode = (addressJsonObject.has("stateCode") && !addressJsonObject.isNull("stateCode")) ? addressJsonObject.getString("stateCode") : "";

									respResult.put("profileId", profileId);
									respResult.put("wiseUserId", wiseUserId);
									respResult.put("email", email);
									respResult.put("active", active);
									respResult.put("firstName", firstName);
									respResult.put("lastName", lastName);
									respResult.put("phoneNumber", phoneNumber);
									respResult.put("dateOfBirth", dateOfBirth);
									respResult.put("currentState", currentState);
									respResult.put("firstLine", addressFirstLine);
									respResult.put("city", city);
									respResult.put("postCode", postCode);
									respResult.put("state", stateCode);
									respResult.put("countryCode", countryCode);
									respResult.put("occupation", occupation);
									respResult.put("addressData", addressData);
									break;
								} 
							}
						}
					} catch (Throwable t) {
						Logger.log("Error while calling processing profiles data : " + res, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
					int updateResult = -1;

					ArrayList<String> updData = new ArrayList<String>();

					updData.add(groupId);// 0 strGroupId
					updData.add("" + insertResult);// 1 insertResult
					updData.add(res);// 2
					updData.add(null);// 3 transactionId
					updData.add(null);// 4 status
					updData.add(userId);// 5 userId
					updData.add(apiName);// 6 apiName
					updData.add("");// 7 conversionRate
					updData.add(""); // 8 fee

					try {
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					} catch (Throwable t) {
						Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				} else {
					respResult.put("error", "No Record found !");
				}
			} else {
				respResult.put("error", "Access Token Cannot be blanck !");
			}

		}

		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

		return respResult;
	}
	
	public HashMap<String, String> getProfileById(ArrayList recvDetails) {
		HashMap<String, String> respResult = new HashMap<>();
		String status = "", errors = "";
		String groupId = (String) recvDetails.get(0);
		String userId = (String) recvDetails.get(1);
		String loginId = (String) recvDetails.get(2);
		String apiName = "WISEAPI_GET_PROFILE_BY_ID";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String, String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "", accessToken = "", profileId = "";

			try {
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			accessToken = (String) recvDetails.get(3);
			profileId = (String) recvDetails.get(4);

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			api.setReqPropertyMap(reqPropertyMap);

			// v1/profiles/{profileId}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), profileId));

			Logger.log("WiseAPI getProfileById getURl() :" + api.getApiUrl() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.CONF, groupId);

			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (accessToken != null && !"".equals(accessToken)) {
				int insertResult = -1;
				ArrayList<String> insData = new ArrayList<>();
				insData.add(groupId);// 0 strGroupId
				insData.add(userId);// 1
				insData.add(loginId);// 2
				insData.add("");// 3
				insData.add(apiName);// 4
				insData.add("");// 5
				insData.add(null);// 6

				try {
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				} catch (Throwable t) {
					Logger.log("Error while calling insertTxnWiseDetails Data : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}

				String res = "";
				if (insertResult > 0) {
					if ("N".equals(api.getStopFlag())) {
						try {
							res = api.executeApi();
						} catch (Throwable t) {
							Logger.log("Error while calling execute API: ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
						}
					} else {
						Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
					}
				}

				Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

				if (null != res && !"".equals(res)) {
					String firstName = "", lastName = "", phoneNumber = "", dateOfBirth = "", occupation = "", primaryAddress= "";
					try {
						JSONObject profile = new JSONObject(res);
						if (profile.has("type") && profile.getString("type").equalsIgnoreCase("PERSONAL")) {

							JSONObject detailsObject = profile.getJSONObject("details");

							firstName = detailsObject.has("firstName") ? detailsObject.getString("firstName") : "";
							lastName = detailsObject.has("lastName") ? detailsObject.getString("lastName") : "";
							dateOfBirth = detailsObject.has("dateOfBirth") ? detailsObject.getString("dateOfBirth") : "";
							phoneNumber = detailsObject.has("phoneNumber") ? detailsObject.getString("phoneNumber") : "";
							occupation = (detailsObject.has("occupation") && !detailsObject.isNull("occupation")) ? detailsObject.getString("occupation") : "";
							primaryAddress = (detailsObject.has("primaryAddress") && !detailsObject.isNull("primaryAddress")) ? detailsObject.getLong("primaryAddress")+"" : "";
							
							respResult.put("profileId", profileId);
							respResult.put("firstName", firstName);
							respResult.put("lastName", lastName);
							respResult.put("phoneNumber", phoneNumber);
							respResult.put("dateOfBirth", dateOfBirth);
							respResult.put("occupation", occupation);
							respResult.put("primaryAddress", primaryAddress);
						}
					} catch (Throwable t) {
						Logger.log("Error while calling processing profiles data : " + res, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
					int updateResult = -1;

					ArrayList<String> updData = new ArrayList<String>();

					updData.add(groupId);// 0 strGroupId
					updData.add("" + insertResult);// 1 insertResult
					updData.add(res);// 2
					updData.add(null);// 3 transactionId
					updData.add(null);// 4 status
					updData.add(userId);// 5 userId
					updData.add(apiName);// 6 apiName
					updData.add("");// 7 conversionRate
					updData.add(""); // 8 fee

					try {
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					} catch (Throwable t) {
						Logger.log("Error while calling updateTxnWiseDetails Data : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				} else {
					respResult.put("error", "No Record found !");
				}
			} else {
				respResult.put("error", "Access Token Cannot be blanck !");
			}
		}

		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

		return respResult;
	}

	public HashMap<String, String> getAddressesForProfile(ArrayList recvDetails) {
		HashMap<String, String> respResult = new HashMap<>();
		String status = "", errors = "";
		String groupId = (String) recvDetails.get(0);
		String userId = (String) recvDetails.get(1);
		String loginId = (String) recvDetails.get(2);
		String apiName = "WISEAPI_GET_ADDRESSES_FOR_PROFILE";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String, String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "", accessToken = "", profileId = "";

			try {
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			accessToken = (String) recvDetails.get(3);
			profileId = (String) recvDetails.get(4);

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			api.setReqPropertyMap(reqPropertyMap);

			///v1/addresses?profile={profileId}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), profileId));

			Logger.log("WiseAPI getProfileById getURl() :" + api.getApiUrl() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.CONF, groupId);

			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (accessToken != null && !"".equals(accessToken)) {
				int insertResult = -1;
				ArrayList<String> insData = new ArrayList<>();
				insData.add(groupId);// 0 strGroupId
				insData.add(userId);// 1
				insData.add(loginId);// 2
				insData.add("");// 3
				insData.add(apiName);// 4
				insData.add("");// 5
				insData.add(null);// 6

				try {
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				} catch (Throwable t) {
					Logger.log("Error while calling insertTxnWiseDetails Data : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}

				String res = "";
				if (insertResult > 0) {
					if ("N".equals(api.getStopFlag())) {
						try {
							res = api.executeApi();
						} catch (Throwable t) {
							Logger.log("Error while calling execute API: ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
						}
					} else {
						Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
					}
				}

				Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

				if (null != res && !"".equals(res)) {
					try {
						JSONArray profilesArray = new JSONArray(res);
						if (profilesArray != null && profilesArray.length() > 0) {
							for (int i = 0; i < profilesArray.length(); i++) {
								JSONObject profileAddress = profilesArray.getJSONObject(i);

								if (profileAddress.has("profile") && ((profileAddress.getLong("profile") + "").equals(profileId)) && profileAddress.has("details")) {

									// profileId = profile.has("id") ? profile.getLong("id") + "" : "";
									String addressId = profileAddress.has("id") ? profileAddress.getLong("id") + "" : "";

									JSONObject addressJsonObject = profileAddress.getJSONObject("details");
									String addressData = addressJsonObject.toString();

									String countryCode = addressJsonObject.has("country") ? addressJsonObject.getString("country") : "";
									String firstLine = addressJsonObject.has("firstLine") ? addressJsonObject.getString("firstLine") : "";
									String postCode = addressJsonObject.has("postCode") ? addressJsonObject.getString("postCode") : "";
									String city = addressJsonObject.has("city") ? addressJsonObject.getString("city") : "";
									String state = (addressJsonObject.has("state") && !addressJsonObject.isNull("state")) ? addressJsonObject.getString("state") : "";
									String occupation = (addressJsonObject.has("occupation") && !addressJsonObject.isNull("occupation")) ? addressJsonObject.getString("occupation") : "";

									//respResult.put("profileId", profileId);
									respResult.put("addressId", addressId);

									respResult.put("firstLine", firstLine);
									respResult.put("city", city);
									respResult.put("postCode", postCode);
									respResult.put("state", state);
									respResult.put("countryCode", countryCode);
									respResult.put("occupation", occupation);
									respResult.put("addressData", addressData);

									break;
								}
							}
						}
					} catch (Throwable t) {
						Logger.log("Error while calling processing profiles data : " + res, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
					int updateResult = -1;

					ArrayList<String> updData = new ArrayList<String>();

					updData.add(groupId);// 0 strGroupId
					updData.add("" + insertResult);// 1 insertResult
					updData.add(res);// 2
					updData.add(null);// 3 transactionId
					updData.add(null);// 4 status
					updData.add(userId);// 5 userId
					updData.add(apiName);// 6 apiName
					updData.add("");// 7 conversionRate
					updData.add(""); // 8 fee

					try {
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					} catch (Throwable t) {
						Logger.log("Error while calling updateTxnWiseDetails Data : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				} else {
					respResult.put("error", "No Record found !");
				}
			} else {
				respResult.put("error", "Access Token Cannot be blanck !");
			}

		}

		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

		return respResult;
	}
	
	public HashMap<String, String> getAddressById(ArrayList recvDetails) {
		HashMap<String, String> respResult = new HashMap<>();
		String status = "", errors = "";
		String groupId = (String) recvDetails.get(0);
		String userId = (String) recvDetails.get(1);
		String loginId = (String) recvDetails.get(2);
		String apiName = "WISEAPI_GET_ADDRESS_BY_ID";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String, String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "", accessToken = "", addressId = "";

			try {
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			accessToken = (String) recvDetails.get(3);
			addressId = (String) recvDetails.get(4);

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			api.setReqPropertyMap(reqPropertyMap);

			/// v1/addresses/{addressId}
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), addressId));

			Logger.log("WiseAPI getProfileById getURl() :" + api.getApiUrl() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.CONF, groupId);

			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (accessToken != null && !"".equals(accessToken)) {
				int insertResult = -1;
				ArrayList<String> insData = new ArrayList<>();
				insData.add(groupId);// 0 strGroupId
				insData.add(userId);// 1
				insData.add(loginId);// 2
				insData.add("");// 3
				insData.add(apiName);// 4
				insData.add("");// 5
				insData.add(null);// 6

				try {
					insertResult = intgCntrl.insertTxnWiseDetails(insData);
				} catch (Throwable t) {
					Logger.log("Error while calling insertTxnWiseDetails Data : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}

				String res = "";
				if (insertResult > 0) {
					if ("N".equals(api.getStopFlag())) {
						try {
							res = api.executeApi();
						} catch (Throwable t) {
							Logger.log("Error while calling execute API: ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
						}
					} else {
						Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
					}
				}

				Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

				if (null != res && !"".equals(res)) {

					try {
						JSONObject profile = new JSONObject(res);
						if (profile.has("details")) {

							// profileId = profile.has("id") ? profile.getLong("id") + "" : "";
							// String addressId = profile.has("id") ? profile.getLong("id") + "" : "";

							JSONObject addressJsonObject = profile.getJSONObject("details");
							String addressData = addressJsonObject.toString();

							String countryCode = addressJsonObject.has("country") ? addressJsonObject.getString("country") : "";
							String firstLine = addressJsonObject.has("firstLine") ? addressJsonObject.getString("firstLine") : "";
							String postCode = addressJsonObject.has("postCode") ? addressJsonObject.getString("postCode") : "";
							String city = addressJsonObject.has("city") ? addressJsonObject.getString("city") : "";
							String state = (addressJsonObject.has("state") && !addressJsonObject.isNull("state")) ? addressJsonObject.getString("state") : "";
							String occupation = (addressJsonObject.has("occupation") && !addressJsonObject.isNull("occupation")) ? addressJsonObject.getString("occupation") : "";

							// respResult.put("profileId", profileId);
							respResult.put("addressId", addressId);

							respResult.put("firstLine", firstLine);
							respResult.put("city", city);
							respResult.put("postCode", postCode);
							respResult.put("state", state);
							respResult.put("countryCode", countryCode);
							respResult.put("occupation", occupation);
							respResult.put("addressData", addressData);
						}

					} catch (Throwable t) {
						Logger.log("Error while calling processing profiles data : " + res, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
					int updateResult = -1;

					ArrayList<String> updData = new ArrayList<String>();

					updData.add(groupId);// 0 strGroupId
					updData.add("" + insertResult);// 1 insertResult
					updData.add(res);// 2
					updData.add(null);// 3 transactionId
					updData.add(null);// 4 status
					updData.add(userId);// 5 userId
					updData.add(apiName);// 6 apiName
					updData.add("");// 7 conversionRate
					updData.add(""); // 8 fee

					try {
						updateResult = intgCntrl.updateTxnWiseDetails(updData);
					} catch (Throwable t) {
						Logger.log("Error while calling updateTxnWiseDetails Data : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
					}
				} else {
					respResult.put("error", "No Record found !");
				}
			} else {
				respResult.put("error", "Access Token Cannot be blanck !");
			}

		}

		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

		return respResult;
	}
	
	public HashMap<String,String> getQuoteDetails(ArrayList quoteDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String quoteId = "", status = "", apiName = "";
		
		String groupId			= (String)quoteDetails.get(0);
		String sourceCurrency	= (String)quoteDetails.get(1);
		String targetCurrency	= (String)quoteDetails.get(2);
		String sourceAmount		= (String)quoteDetails.get(3);
		
		apiName	= "WISEAPI_CREATE_QUOTE";
		String logName1 = "WI_DAEMON_";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", accessToken = "", preferredPayIn = "", payOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName1+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				payOut 				= propMap.get("payOut") 			== null ? "" : propMap.get("payOut");
				preferredPayIn		= propMap.get("preferredPayIn") 	== null ? "" : propMap.get("preferredPayIn");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName1+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(sourceCurrency == null ? "" : sourceCurrency); //sourceCurrency
			reqValueList.add(targetCurrency == null ? "" : targetCurrency); //targetCurrency
			reqValueList.add(sourceAmount == null ? "" : sourceAmount); //sourceAmount or targetAmount
			reqValueList.add(""); //profile
			
			if("IFR".equals(groupId) || "RRR".equals(groupId))
			{
				reqValueList.add(payOut == null ? "" : payOut); //payOut
				reqValueList.add(preferredPayIn == null ? "" : preferredPayIn); //preferredPayIn
			}
			
			api.setReqValueList(reqValueList);			
			
			String res = "", wiseFeeAll = "", partnerFee = "", discount = "",payIn="",transferwise="",priceSetId="",partner="",wiseSourceAmount="",disabledReason="";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName1+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);	
			}
						
			Logger.log("res :" + res, "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				String conversionRate = "", rateType = "", paymentOptions = "", totalFee = "", convertedAmount = "", estimatedDelivery = "", formattedEstimatedDelivery = "";
				
				if("HDFC".equals(groupId)) 
				{
					try {
						JSONObject parsedResponse = new JSONObject(res);
						StringBuilder errorReasons = new StringBuilder();
						if (parsedResponse.has("errors")) {
							JSONArray errorsArray = parsedResponse.getJSONArray("errors");
							if (null != errorsArray && errorsArray.length() > 0) {
								for (int i = 0; i < errorsArray.length(); i++) {
									JSONObject errorObject = errorsArray.getJSONObject(i);
									errorReasons.append(errorObject.getString("message")).append("\n");
								}
							}
							respResult.put("errors", errorsArray.toString());
							respResult.put("errorMessages", errorReasons.toString());
						}

						// quote may or may not have id, based on user
						respResult.put("quoteId", parsedResponse.has("id") ? parsedResponse.getString("id") : "");
						respResult.put("rateTimestamp", parsedResponse.has("rateTimestamp") ? parsedResponse.getString("rateTimestamp") : "");
						respResult.put("rateExpirationTime", parsedResponse.has("rateExpirationTime") ? parsedResponse.getString("rateExpirationTime") : "");
						respResult.put("clientId", parsedResponse.has("clientId") ? parsedResponse.getString("clientId") : "");
						respResult.put("type", parsedResponse.has("type") ? parsedResponse.getString("type") : "");
						respResult.put("expirationTime", parsedResponse.has("expirationTime") ? parsedResponse.getString("expirationTime") : "");
						respResult.put("status", parsedResponse.has("status") ? parsedResponse.getString("status") : "");
						respResult.put("profile", parsedResponse.has("profile") ? parsedResponse.getLong("profile") + "" : "");
						respResult.put("rate", parsedResponse.has("rate") ? parsedResponse.getDouble("rate") + "" : "");
						respResult.put("createdTime", parsedResponse.has("createdTime") ? parsedResponse.getString("createdTime") : "");
						respResult.put("user", parsedResponse.has("user") ? parsedResponse.getLong("user") + "" : "");
						respResult.put("rateType", parsedResponse.has("rateType") ? parsedResponse.getString("rateType") : "");
						respResult.put("payOut", parsedResponse.has("payOut") ? parsedResponse.getString("payOut") : "");
						respResult.put("providedAmountType", parsedResponse.has("providedAmountType") ? parsedResponse.getString("providedAmountType") : "");
						respResult.put("targetAccount", parsedResponse.has("targetAccount") ? parsedResponse.getLong("targetAccount") + "" : "");
						respResult.put("guaranteedTargetAmount", parsedResponse.has("guaranteedTargetAmount") ? parsedResponse.getBoolean("guaranteedTargetAmount") + "" : "");
						respResult.put("payInCountry", parsedResponse.has("payInCountry") ? parsedResponse.getString("payInCountry") : "");
						respResult.put("payOutCountry", parsedResponse.has("payOutCountry") ? parsedResponse.getString("payOutCountry") : "");
						respResult.put("targetCurrency", parsedResponse.has("targetCurrency") ? parsedResponse.getString("targetCurrency") : "");
						respResult.put("sourceCurrency", parsedResponse.has("sourceCurrency") ? parsedResponse.getString("sourceCurrency") : "");
						respResult.put("funding", parsedResponse.has("funding") ? parsedResponse.getString("funding") : "");

						JSONArray paymentOptionsArray = parsedResponse.getJSONArray("paymentOptions");
						for (int i = 0; i < paymentOptionsArray.length(); i++) {
							JSONObject object = (JSONObject) paymentOptionsArray.get(i);
							if (object.has("payIn") && object.has("payOut") && object.getString("payIn").equals("BANK_TRANSFER") && object.getString("payOut").equals("BANK_TRANSFER")) {
								if (object.has("disabled") && !object.getBoolean("disabled")) {
									// this is active quote for bank transfer, we have to use this for rateExpirationTime
									respResult.put("formattedEstimatedDelivery", object.has("formattedEstimatedDelivery") ? object.getString("formattedEstimatedDelivery") : "");
									respResult.put("feePercentage", object.has("feePercentage") ? object.getDouble("feePercentage") + "" : "");
									respResult.put("targetAmount", object.has("targetAmount") ? BigDecimal.valueOf(object.getDouble("targetAmount")).toPlainString() : "");
									respResult.put("sourceAmount", object.has("sourceAmount") ? BigDecimal.valueOf(object.getDouble("sourceAmount")).toPlainString() : "");								 
									respResult.put("estimatedDelivery", object.has("estimatedDelivery") ? object.getString("estimatedDelivery") : "");
									respResult.put("sourceCurrency", object.has("sourceCurrency") ? object.getString("sourceCurrency") : "");
									respResult.put("targetCurrency", object.has("targetCurrency") ? object.getString("targetCurrency") : "");
									respResult.put("payOut", object.has("payOut") ? object.getString("payOut") : "");
									respResult.put("payIn", object.has("payIn") ? object.getString("payIn") : "");
									respResult.put("disabled", object.has("disabled") ? object.getBoolean("disabled") + "" : "");

									JSONObject feesObject = object.getJSONObject("fee");
									respResult.put("transferwise", feesObject.has("transferwise") ? feesObject.getDouble("transferwise") + "" : "");
									respResult.put("payIn", feesObject.has("payIn") ? feesObject.getDouble("payIn") + "" : "");
									respResult.put("discount", feesObject.has("discount") ? feesObject.getDouble("discount") + "" : "");
									respResult.put("total", feesObject.has("total") ? feesObject.getDouble("total") + "" : "");
									respResult.put("priceSetId", feesObject.has("priceSetId") ? feesObject.getDouble("priceSetId") + "" : "");
									respResult.put("partner", feesObject.has("partner") ? feesObject.getDouble("partner") + "" : "");
								} else {
									Logger.log("Payin Disabled :" + object, "WiseIntegrations.java", logName1 + apiName, null, Logger.INFO, groupId);
									// quote for bank transfer is disabled, so stop user from doing further transaction
									JSONObject disabledReasonObject = object.getJSONObject("disabledReason");
									respResult.put("code", disabledReasonObject.has("code") ? disabledReasonObject.getString("code") : "");
									respResult.put("errorMessage", disabledReasonObject.has("message") ? disabledReasonObject.getString("message") : "");
								}
								break;
							}
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response data : " , "WiseIntegrations.java", logName1 + apiName, t, Logger.CRITICAL, groupId);
					}
				} 
				else 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					DecimalFormat df = new DecimalFormat("0.00");
					reqData.add(res);
						
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);	
							
					quoteId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
					status      = resultHM.get("status") == null ? "" :resultHM.get("status");
					
					try 
					{
						org.json.JSONObject jsonProductObject = new org.json.JSONObject(res.trim());
						
						conversionRate	= String.valueOf(jsonProductObject.get("rate")) == null ? "" : String.valueOf(jsonProductObject.get("rate"));					
						rateType		= String.valueOf(jsonProductObject.get("rateType")) == null ? "" : String.valueOf(jsonProductObject.get("rateType"));					
						paymentOptions	= String.valueOf(jsonProductObject.get("paymentOptions")) == null ? "" : String.valueOf(jsonProductObject.get("paymentOptions"));
						
						org.json.JSONArray arrJson = new org.json.JSONArray(paymentOptions.trim());
						
						for (int i=0; i<arrJson.length(); i++) //arrJson.length()
						{
							String jsonData = String.valueOf(arrJson.get(i));
							
							Logger.log("jsonData :" + jsonData, "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);
						
							jsonProductObject = new org.json.JSONObject(jsonData);
							
							if("BANK_TRANSFER".equalsIgnoreCase(String.valueOf(jsonProductObject.get("payIn")) == null ? "" : String.valueOf(jsonProductObject.get("payIn"))) && "BANK_TRANSFER".equalsIgnoreCase(String.valueOf(jsonProductObject.get("payOut")) == null ? "" : String.valueOf(jsonProductObject.get("payOut"))))
							{		
								formattedEstimatedDelivery	= String.valueOf(jsonProductObject.get("formattedEstimatedDelivery"))== null ? "" : String.valueOf(jsonProductObject.get("formattedEstimatedDelivery"));							
								wiseSourceAmount = 	String.valueOf(jsonProductObject.get("sourceAmount"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("sourceAmount"));
								totalFee		= String.valueOf(jsonProductObject.get("feePercentage"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("feePercentage"));					
								convertedAmount	= String.valueOf(jsonProductObject.get("targetAmount"))		== null ? "" : String.valueOf(jsonProductObject.get("targetAmount"));						
								estimatedDelivery	= String.valueOf(jsonProductObject.get("estimatedDelivery"))== null ? "" : String.valueOf(jsonProductObject.get("estimatedDelivery"));
								wiseFeeAll	= String.valueOf(jsonProductObject.get("fee"))== null ? "" : String.valueOf(jsonProductObject.get("fee"));
								totalFee = "" + df.format(Double.parseDouble(""+totalFee) * Double.parseDouble(""+"100"));					
								
								if(jsonData.contains("disabledReason"))
								{		
									disabledReason =String.valueOf(jsonProductObject.get("disabledReason"))== null ? "" : String.valueOf(jsonProductObject.get("disabledReason"));
									Logger.log("disabledReason :" + disabledReason, "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);
								}
								
								break;
							}
						}
					
						jsonProductObject = new org.json.JSONObject(wiseFeeAll.trim());
						
						partnerFee	= String.valueOf(jsonProductObject.get("total")) == null ? "" : String.valueOf(jsonProductObject.get("total"));
						discount	= String.valueOf(jsonProductObject.get("discount")) == null ? "" : String.valueOf(jsonProductObject.get("discount"));
						transferwise	= String.valueOf(jsonProductObject.get("transferwise")) == null ? "" : String.valueOf(jsonProductObject.get("transferwise"));
						payIn	= String.valueOf(jsonProductObject.get("payIn")) == null ? "" : String.valueOf(jsonProductObject.get("payIn"));
						priceSetId	= String.valueOf(jsonProductObject.get("priceSetId")) == null ? "" : String.valueOf(jsonProductObject.get("priceSetId"));
						partner	= String.valueOf(jsonProductObject.get("partner")) == null ? "" : String.valueOf(jsonProductObject.get("partner"));
					}
					catch(Throwable t)
					{				
						Logger.log("ERROR: from getting JSONArray : ","WiseIntegrations.java", logName1+apiName, t, Logger.CRITICAL);
					}
					
					if(!"".equals(conversionRate))
						status = "S";
				
					respResult.put("conversionRate", conversionRate);
					respResult.put("rateType", rateType);
					//respResult.put("paymentOptions", paymentOptions);
					respResult.put("totalFee", totalFee);
					respResult.put("convertedAmount", convertedAmount);
					respResult.put("estimatedDelivery", estimatedDelivery);
					respResult.put("formattedEstimatedDelivery", formattedEstimatedDelivery);
					respResult.put("partnerFee", partnerFee);
					respResult.put("discount", discount);
					respResult.put("quoteId", quoteId);
					respResult.put("transferwise", transferwise);
					respResult.put("payIn", payIn);
					respResult.put("priceSetId", priceSetId);
					respResult.put("partner", partner);
					respResult.put("wiseSourceAmount", wiseSourceAmount);
					respResult.put("disabledReason", disabledReason);				
					respResult.put("status", status);				
				}
				
				Logger.log("quoteId :" + quoteId+" status :" + status, "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);
			}			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName1+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> addressRequired(WiseIntegrationRequestDTO wiseIntegrationRequestDTO) 
	{
		HashMap<String,String> respResult = new HashMap<String,String>();
		String quoteId = "", status = "F", apiName = "", res = "", readTimeOut = "", connectionTimeOut = "", accessToken = "";

		apiName	= "WISEAPI_ADDRESS_REQUIREMENTS";
		logName = "WI_";
		
		APIHandler api = new APIHandler(wiseIntegrationRequestDTO.getGroupId(), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISEAPI_ADDRESS_REQUIREMENTS getApiPropDetails ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,wiseIntegrationRequestDTO.getGroupId());
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut")			== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISEAPI_ADDRESS_REQUIREMENTS Api properties not found for userId :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, wiseIntegrationRequestDTO.getGroupId());
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + wiseIntegrationRequestDTO.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(wiseIntegrationRequestDTO.getSendCountry()); //sourceCurrency
						
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("WiseAPI addressRequired request :" + api.getRequestBody(), "WiseIntegrations.java", logName+apiName, null, Logger.CONF,wiseIntegrationRequestDTO.getGroupId());

			Logger.log("getIntegrationDetails() : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,wiseIntegrationRequestDTO.getGroupId());
			
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(wiseIntegrationRequestDTO.getGroupId());	//0 groupId
			insData.add(wiseIntegrationRequestDTO.getUserId());		//1 userId
			insData.add(wiseIntegrationRequestDTO.getLoginId());	//2 loginId
			insData.add(null);		//3 rgtn
			insData.add(apiName);	//4 apiName
			insData.add(api.getRequestBody());	//5 requestString
			insData.add(null);		//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,wiseIntegrationRequestDTO.getGroupId());	
				}
			}
						
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,wiseIntegrationRequestDTO.getGroupId());
			
			Map<String, String> occupationList = new HashMap<String, String>();
			
			if(null != res && !"".equals(res))
			{
				if(res.startsWith("["))
				{
					try
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res.trim());
						
						for (int i=0; i<arrJson.length(); i++)
						{
							String jsonData = String.valueOf(arrJson.get(i));
							
							org.json.JSONObject jsonProductObject = new org.json.JSONObject(jsonData.trim());
							
							if(null != jsonProductObject.get("fields") && jsonProductObject.get("fields").toString().startsWith("["))
							{
								org.json.JSONArray arrJsonFields = new org.json.JSONArray(jsonProductObject.get("fields").toString());
								
								for (int j=0; j<arrJsonFields.length(); j++)
								{
									String jsonDataFields = String.valueOf(arrJsonFields.get(j));
									
									org.json.JSONObject jsonProductObjectFields = new org.json.JSONObject(jsonDataFields.trim());
									
									String name = ((String) jsonProductObjectFields.get("name") == null ? "" : (String) jsonProductObjectFields.get("name")).trim();
									
									if(name.equalsIgnoreCase("Occupation"))
									{
										if(null != jsonProductObjectFields.get("group") && jsonProductObjectFields.get("group").toString().startsWith("["))
										{
											org.json.JSONArray arrJsonGroup = new org.json.JSONArray(jsonProductObjectFields.get("group").toString());
											
											for (int k=0; k<arrJsonGroup.length(); k++)
											{
												String jsonDataGroup = String.valueOf(arrJsonGroup.get(k));
												
												org.json.JSONObject jsonProductObjectGroup = new org.json.JSONObject(jsonDataGroup.trim());
												
												String key = ((String) jsonProductObjectGroup.get("key") == null ? "" : (String) jsonProductObjectGroup.get("key")).trim();										
												String required = String.valueOf(jsonProductObjectGroup.get("required")) == null ? "" : String.valueOf(jsonProductObjectGroup.get("required")).trim();
												
												if(key.equalsIgnoreCase("occupation") && required.equalsIgnoreCase("true"))
												{
													if(null != jsonProductObjectGroup.get("valuesAllowed") && jsonProductObjectGroup.get("valuesAllowed").toString().startsWith("["))
													{
														org.json.JSONArray arrJsonValue = new org.json.JSONArray(jsonProductObjectGroup.get("valuesAllowed").toString());
														
														for (int l=0; l<arrJsonValue.length(); l++)
														{
															String jsonDataValue = String.valueOf(arrJsonValue.get(l));
															
															org.json.JSONObject jsonProductObjectValue = new org.json.JSONObject(jsonDataValue.trim());
															
															String occKey = ((String) jsonProductObjectValue.get("key") == null ? "" : (String) jsonProductObjectValue.get("key")).trim();
															String occName = ((String) jsonProductObjectValue.get("name") == null ? "" : (String) jsonProductObjectValue.get("name")).trim();
															
															status = "S";
															occupationList.put(occKey, occName);
														}
													}
												}
											}									
										}
									}
								}
							}
						}
					}
					catch (Throwable t) 
					{
						Logger.log("Error in parsing response : " + res, "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
					}
				}
				
				respResult.put("status", status);
				
				if(null != occupationList && occupationList.size() > -1)
				{
					org.json.JSONObject jsonOccupation = new org.json.JSONObject(occupationList);				
					respResult.put("occupationList", jsonOccupation.toString());
				}
				
				int updateResult = -1;
				
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(wiseIntegrationRequestDTO.getGroupId());	//0 strGroupId
				updData.add(""+insertResult);	//1 insertResult
				updData.add(res);				//2
				updData.add(wiseIntegrationRequestDTO.getAccessToken());//3 access_token
				updData.add(status);			//4 status
				updData.add(wiseIntegrationRequestDTO.getUserId());		//5 userId
				updData.add(apiName);			//6 apiName
				updData.add("");				//7 conversionRate				
				updData.add("");				//8 fee					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes updateResult : " + updateResult, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, wiseIntegrationRequestDTO.getGroupId());
				}				
			}			
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,wiseIntegrationRequestDTO.getGroupId());
		
		return respResult;
	}
	
	//Get payout information
	public HashMap<String,String> getWiseBankReferenceNumberForTransaction(ArrayList txnDetails) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		String res = "";
		String errors = "";
		String processorName = "";
		String deliveryMode = "";
		String bankingPartnerReference = "";
		String bankingPartnerName = "";
		String mt103 = "";

		String groupId = (String) txnDetails.get(0);
		String userId = (String) txnDetails.get(1);
		String loginId = (String) txnDetails.get(2);
		String rgtn = (String) txnDetails.get(3);
		String wiseTransactionId = (String) txnDetails.get(4);
		String accessToken = (String) txnDetails.get(5);
		String apiName = "WISEAPI_GET_PAYOUT_INFORMATION";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String, String> propMap = new HashMap<>();

			String readTimeOut = "", connectionTimeOut = "" ;

			try {
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			} catch (Throwable t) {
				Logger.log("4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			if (null != propMap && propMap.size() > 0) {
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("WISE_INTEGRATIONS Api properties not found  for userId  :", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);

			api.setReqPropertyMap(reqPropertyMap);
			// /v1/transfers/{0}/invoices/bankingpartner
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), wiseTransactionId));

			api.setRequestBodyData();

			String requestString = api.getRequestBody();

			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.CONF, groupId);

			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<>();
			insData.add(groupId);// 0 strGroupId
			insData.add(userId);// 1
			insData.add(loginId);// 2
			insData.add(rgtn);// 3
			insData.add(apiName);// 4
			insData.add(requestString);// 5
			insData.add(null);// 6

			try {
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			} catch (Throwable t) {
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
			}

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					res = api.executeApi();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);
				}
			}

			Logger.log("res :" + res, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

			ArrayList<String> reqData = new ArrayList<>();

			reqData.add(res);

			Map<String, String> resultHM = trjsonp.readJSONRequestData(reqData);

			Logger.log("parsedResponse resultHM : " + resultHM, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			processorName = resultHM.get("processorName") == null ? "" : resultHM.get("processorName");
			deliveryMode = resultHM.get("deliveryMode") == null ? "" : resultHM.get("deliveryMode");
			bankingPartnerReference = resultHM.get("bankingPartnerReference") == null ? "" : resultHM.get("bankingPartnerReference");
			bankingPartnerName = resultHM.get("bankingPartnerName") == null ? "" : resultHM.get("bankingPartnerName");
			mt103 = resultHM.get("mt103") == null ? "" : resultHM.get("mt103");

			errors = resultHM.get("errors") == null ? "" : resultHM.get("errors");

			Logger.log("processorName :" + processorName + " | deliveryMode :" + deliveryMode + " | bankingPartnerReference :" + bankingPartnerReference + " | bankingPartnerName :" + bankingPartnerName, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

			int updateResult = -1;

			if (null != res && !"".equals(res)) {
				
				HashMap<String, String> resMap = getWiseTransactionStatus(txnDetails);
				
				if(null != resMap && resMap.size() > 0)
				{
					respResult.put("rate", (resMap.get("rate") == null ? "" :resMap.get("rate")));
					respResult.put("sourceValue", (resMap.get("sourceValue") == null ? "" :resMap.get("sourceValue")));
					respResult.put("targetValue",(resMap.get("targetValue") == null ? "" :resMap.get("targetValue")));
				}
						
				ArrayList<String> updData = new ArrayList<>();

				updData.add(groupId);// 0 strGroupId
				updData.add("" + insertResult);// 1 insertResult
				updData.add(res);// 2
				updData.add(bankingPartnerReference);// 3 transactionId
				updData.add("");// 4 status
				updData.add(userId);// 5 userId
				updData.add(apiName);// 6 apiName
				updData.add("");// 7 conversionRate
				updData.add(""); // 8 fee

				try {
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}
			}

		}

		respResult.put("processorName", processorName);
		respResult.put("deliveryMode", deliveryMode);
		respResult.put("bankingPartnerReference", bankingPartnerReference);
		respResult.put("bankingPartnerName", bankingPartnerName);
		respResult.put("mt103", mt103);

		respResult.put("errors", errors);
		respResult.put("resData", res);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName + apiName, null, Logger.INFO, groupId);

		return respResult;
	}
	
	public HashMap<String,String> createAnonymousQuote(ArrayList quoteDetails) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String quoteId = "", status = "";
		
		String groupId			= (String)quoteDetails.get(0) == null ? "" : (String)quoteDetails.get(0);
		String sourceCurrency	= (String)quoteDetails.get(1) == null ? "" : (String)quoteDetails.get(1);
		String targetCurrency	= (String)quoteDetails.get(2) == null ? "" : (String)quoteDetails.get(2);
		String sourceAmount		= (String)quoteDetails.get(3) == null ? "" : (String)quoteDetails.get(3);

		String apiName = "WISEAPI_CREATE_ANONYMOUS_QUOTE";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS   Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(sourceCurrency == null ? "" : sourceCurrency); //sourceCurrency
			reqValueList.add(targetCurrency == null ? "" : targetCurrency); //targetCurrency
			reqValueList.add(sourceAmount == null ? "" : sourceAmount); //sourceAmount or targetAmount
			
			api.setReqValueList(reqValueList);			
			
			String res = "", wiseFeeAll = "", partnerFee = "", discount = "",payIn="",transferwise="",priceSetId="",partner="",wiseSourceAmount="",disabledReason="";
			
			api.setRequestBodyData();
			
			String requestString = api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "WiseIntegrations.java", logName+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				String conversionRate = "", rateType = "", paymentOptions = "", totalFee = "", convertedAmount = "", estimatedDelivery = "", formattedEstimatedDelivery = "";
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				DecimalFormat df = new DecimalFormat("0.00");
				reqData.add(res);
					
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
						
				quoteId 	= resultHM.get("id") == null ? "" :resultHM.get("id");
				status      = resultHM.get("status") == null ? "" :resultHM.get("status");
				
				try 
				{
					org.json.JSONObject jsonProductObject = new org.json.JSONObject(res.trim());
					
					conversionRate	= String.valueOf(jsonProductObject.get("rate")) == null ? "" : String.valueOf(jsonProductObject.get("rate"));					
					paymentOptions	= String.valueOf(jsonProductObject.get("paymentOptions")) == null ? "" : String.valueOf(jsonProductObject.get("paymentOptions"));
					
					org.json.JSONArray arrJson = new org.json.JSONArray(paymentOptions.trim());
					
					for (int i=0; i<arrJson.length(); i++) //arrJson.length()
					{
						String jsonData = String.valueOf(arrJson.get(i));
						
						jsonProductObject = new org.json.JSONObject(jsonData);
						
						if("BANK_TRANSFER".equalsIgnoreCase(String.valueOf(jsonProductObject.get("payIn")) == null ? "" : String.valueOf(jsonProductObject.get("payIn"))) && "BANK_TRANSFER".equalsIgnoreCase(String.valueOf(jsonProductObject.get("payOut")) == null ? "" : String.valueOf(jsonProductObject.get("payOut"))))
						{							
							wiseSourceAmount = 	String.valueOf(jsonProductObject.get("sourceAmount"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("sourceAmount"));
							totalFee		= String.valueOf(jsonProductObject.get("feePercentage"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("feePercentage"));					
							convertedAmount	= String.valueOf(jsonProductObject.get("targetAmount"))		== null ? "" : String.valueOf(jsonProductObject.get("targetAmount"));	
							wiseFeeAll	= String.valueOf(jsonProductObject.get("fee"))== null ? "" : String.valueOf(jsonProductObject.get("fee"));
							totalFee = "" + df.format(Double.parseDouble(""+totalFee) * Double.parseDouble(""+"100"));		
							
							break;
						}
					}
					
					if(null != wiseFeeAll && !"".equals(wiseFeeAll))
					{
						reqData = new ArrayList<String>();
						reqData.add(wiseFeeAll);
							
						resultHM = trjsonp.readJSONRequestData(reqData);	
							
						if(null != resultHM &&  resultHM.containsKey("total"))
							totalFee = resultHM.get("total") == null ? "" :resultHM.get("total");
					}
				}
				catch(Throwable t)
				{				
					Logger.log("ERROR: from getting JSONArray : ","WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL);
				}
				
				respResult.put("totalFee", totalFee);
				respResult.put("convertedAmount", convertedAmount);
				respResult.put("wiseSourceAmount", wiseSourceAmount);
				respResult.put("conversionRate", conversionRate);
			}			
		}
		
		return respResult;
	}

	public Map<String, String> getKycReviewId(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String ids = "", errors = "", status = "F", connectionTimeOut = "", readTimeOut = "", res = "", apiStatus = "", kycStatus = "", pageSize = "";
				
	    String apiName	= "GET_KYC_REVIEW_ID";
		
		APIHandler api = new APIHandler(remitAPIReqDTO.getGroupId(), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			if(null != propMap && propMap.size() > 0)
			{
				pageSize = propMap.get("pageSize") == null ? "100" : propMap.get("pageSize");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api properties not found for userId : ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, remitAPIReqDTO.getGroupId());
			}
			
			try
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getKycReviewId getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
				
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			//set headers
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//set page size as per txn count

			try 
			{
				//get total txn count
				TransactionQueriesController txnCntrl = new TransactionQueriesController();
				
				int txnCount = txnCntrl.getProcessedTransactionCount(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getUserId(), 0, 0);
				Logger.log("getProcessedTransactionCount result : " + txnCount, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
								
				if(txnCount > -1)
					remitAPIReqDTO.setTxnCount(""+txnCount);
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling getProcessedTransactionCount ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			int pageNumber = 1;
			if(!"".equals(pageSize == null ? "" : pageSize))
			{
				String txnCount = remitAPIReqDTO.getTxnCount() == null ? "0" : remitAPIReqDTO.getTxnCount();				
				int finalPageSize = Integer.valueOf(txnCount);
				
				Logger.log("txnCount : " + txnCount + " :: pageSize :: " + pageSize, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
				while (finalPageSize > Integer.valueOf(pageSize) && Integer.valueOf(pageSize) > 0)
				{
					pageNumber = pageNumber+1;	
					finalPageSize = finalPageSize-Integer.valueOf(pageSize);
				}
			}
			
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), remitAPIReqDTO.getProfileId(),(""+pageNumber).trim(),pageSize.trim()));
			
			Logger.log("getKycReviewId api details : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(apiName);						//2 requestType
			insData.add(api.getApiUrl());				//3 request
			insData.add(remitAPIReqDTO.getRgtn()); 		//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 

			try
			{
				insertResult = intgCntrl.insertWiseWebhookKycReview(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertWiseWebhookKycReview : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	
			
			if(null != res && !"".equals(res))
			{
				Boolean findData = false;
				
				try
				{
					if(!"".equals(res == null ? "" : res) && res.startsWith("["))
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res.trim());
						
						for (int i=0; i<arrJson.length(); i++) //arrJson.length()
						{
							String jsonData = String.valueOf(arrJson.get(i));
							
							Logger.log(i + "] jsonData : " + jsonData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
						
							ArrayList<String> reqData = new ArrayList<String>();			
							reqData.add(jsonData);			
							Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
							
							if(null != resultHM)
							{
								String triggerReferences = (resultHM.containsKey("triggerReferences") ? (String)resultHM.get("triggerReferences") : "").trim();
								ids = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
								apiStatus = (resultHM.containsKey("status") ? (String)resultHM.get("status") : "").trim();
								
								Logger.log(i + "] triggerReferences : " + triggerReferences, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
								
								if(!"".equals(triggerReferences) && triggerReferences.startsWith("["))
								{
									org.json.JSONArray arrJson1 = new org.json.JSONArray(triggerReferences.trim());
									
									for (int j=0; j<arrJson1.length(); j++) //arrJson.length()
									{
										String jsonData1 = String.valueOf(arrJson1.get(j));
										
										Logger.log(i + "] jsonData1 : " + jsonData1, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
										
										reqData = new ArrayList<String>();			
										reqData.add(jsonData1);			
										resultHM = trjsonp.readJSONRequestData(reqData);
										
										if(null != resultHM)
										{
											String type = (resultHM.containsKey("type") ? (String)resultHM.get("type") : "").trim();
											String triggerData = (resultHM.containsKey("triggerData") ? (String)resultHM.get("triggerData") : "").trim();
											
											Logger.log(i + "] type : " + type + " : triggerData : " + triggerData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
											
											if(null != triggerData && !"".equals(triggerData) && "TRANSFER".equalsIgnoreCase(type))
											{
												reqData = new ArrayList<String>();			
												reqData.add(triggerData);			
												resultHM = trjsonp.readJSONRequestData(reqData);
												
												String id =  (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
												
												Logger.log(i + "] id : " + id + " : remitAPIReqDTO.getTransferId() : " + remitAPIReqDTO.getTransferId(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
												
												if(!"".equals(id) && id.equalsIgnoreCase(remitAPIReqDTO.getTransferId()))
												{
													kycStatus = apiStatus.trim();
													findData = true;
													break;
												}
											}
										}
									}
								}
							}
							
							if(findData)
								break;
						}
					}
	
					if(null != ids && !"".equals(ids) && findData)
						status = "S";
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing response : " + res, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				int updateResult = -1;
				
				insData.add(""+insertResult);	//6 insertResult
				insData.add(res);				//7 response
				insData.add(status);			//8 status
				insData.add(ids);				//9 reviewId	
				insData.add(kycStatus);			//10 apiStatus
				insData.add("");				//11 kycReviewCheckId
				insData.add("");				//12 subscription_id(
									
				try
				{
					updateResult = intgCntrl.updateWiseWebhookKycReview(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateWiseWebhookKycReview method", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			respResult.put("status", status);
			respResult.put("apiStatus", apiStatus);
			respResult.put("id", ids);
			respResult.put("kycStatus", kycStatus);
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		return respResult;
	}

	public Map<String, String> kycReviewCheck(IntegrationsRequestDTO remitAPIReqDTO)
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String ids = "", errors = "", status = "F", connectionTimeOut = "", readTimeOut = "", res = "", apiStatus = "", callBackUrl = "", urlLink = "", expiresAt = "";
				
	    String apiName	= "KYC_REVIEW_CHECK";
		
		APIHandler api = new APIHandler(remitAPIReqDTO.getGroupId(), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PATCH");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,api.getGroupId());
			
			if(null != propMap && propMap.size() > 0)
			{
				callBackUrl = propMap.get("callBackUrl") == null ? "" : propMap.get("callBackUrl");
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api  properties not found  for userId  :", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, remitAPIReqDTO.getGroupId());
			}
							
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			//set headers
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("X-HTTP-Method-Override", "PATCH");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			 
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), remitAPIReqDTO.getProfileId(),remitAPIReqDTO.getKycReviewId()));
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(callBackUrl == null ? "" : callBackUrl); //redirectUrl
			
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("getKycReviewId api details : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(apiName);						//2 requestType
			insData.add(api.getRequestBody());				//3 request
			insData.add(remitAPIReqDTO.getRgtn() == null ? "0" : remitAPIReqDTO.getRgtn()); 	//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 

			try
			{
				insertResult = intgCntrl.insertWiseWebhookKycReview(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertWiseWebhookKycReview : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	

			Boolean findData = false;
		
			if(null != res && !"".equals(res))
			{
				try
				{
					ArrayList<String> reqData = new ArrayList<String>();			
				
					reqData.add(res);			
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					if(null != resultHM)
					{
						ids = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
						apiStatus = (resultHM.containsKey("status") ? (String)resultHM.get("status") : "").trim();
						String link = (resultHM.containsKey("link") ? (String)resultHM.get("link") : "").trim();
						String triggerReferences = (resultHM.containsKey("triggerReferences") ? (String)resultHM.get("triggerReferences") : "").trim();
						
						if(!"".equals(link == null ? "" : link))
						{
							reqData = new ArrayList<String>();		
							
							reqData.add(link);			
							resultHM = trjsonp.readJSONRequestData(reqData);	
							
							if(null != resultHM)
							{
								urlLink = (resultHM.containsKey("value") ? (String)resultHM.get("value") : "").trim();
								expiresAt = (resultHM.containsKey("expiresAt") ? (String)resultHM.get("expiresAt") : "").trim();
							}
						}
						
						if(!"".equals(triggerReferences) && triggerReferences.startsWith("["))
						{
							org.json.JSONArray arrJson1 = new org.json.JSONArray(triggerReferences.trim());
							
							for (int j=0; j<arrJson1.length(); j++) //arrJson.length()
							{
								String jsonData1 = String.valueOf(arrJson1.get(j));
								
								Logger.log("jsonData1 : " + jsonData1, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
								
								reqData = new ArrayList<String>();			
								reqData.add(jsonData1);			
								resultHM = trjsonp.readJSONRequestData(reqData);
								
								if(null != resultHM)
								{
									String type = (resultHM.containsKey("type") ? (String)resultHM.get("type") : "").trim();
									String triggerData = (resultHM.containsKey("triggerData") ? (String)resultHM.get("triggerData") : "").trim();
									
									Logger.log("type : " + type + " : triggerData : " + triggerData, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
									
									if(null != triggerData && !"".equals(triggerData) && "TRANSFER".equalsIgnoreCase(type) && !"".equals(remitAPIReqDTO.getTransferId() == null ? "" : remitAPIReqDTO.getTransferId()))
									{
										reqData = new ArrayList<String>();			
										reqData.add(triggerData);			
										resultHM = trjsonp.readJSONRequestData(reqData);
										
										String id =  (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
										
										Logger.log("id : " + id + " : remitAPIReqDTO.getTransferId() : " + remitAPIReqDTO.getTransferId(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
										
										if(!"".equals(id) && id.equalsIgnoreCase(remitAPIReqDTO.getTransferId()))
										{
											findData = true;
											break;
										}
									}
								}
							}
						}
		
						if(null != ids && !"".equals(ids)) //&& findData
							status = "S";
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing response : " + res, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				int updateResult = -1;
				
				insData.add(""+insertResult);	//6 insertResult
				insData.add(res);				//7 response
				insData.add(status);			//8 status
				insData.add(remitAPIReqDTO.getKycReviewId());		//9 reviewId	
				insData.add(apiStatus);			//10 apiStatus
				insData.add(ids);				//11 ids
				insData.add(ids);				//12 subscription_id
									
				try
				{
					updateResult = intgCntrl.updateWiseWebhookKycReview(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateWiseWebhookKycReview method", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			respResult.put("status", status);
			respResult.put("apiStatus", apiStatus);
			respResult.put("id", ids);
			respResult.put("transferId", remitAPIReqDTO.getTransferId());
			respResult.put("expiresAt", expiresAt);
			respResult.put("urlLink", urlLink);
			respResult.put("findData", ""+findData);
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		return respResult;
	}

	public Map<String, String> refundAccounts(IntegrationsRequestDTO intgRequestDTO,SenderAccountAddRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String ids = "", errors = "", status = "F", connectionTimeOut = "", readTimeOut = "", client_id = "", res = "";
				
	    String apiName	= "REFUND_ACCOUNTS";
		
		APIHandler api = new APIHandler(remitAPIReqDTO.getGroupId(), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			try
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
				client_id 			= getPropVal(remitAPIReqDTO.getGroupId(),clientId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in createWebhookSubscription getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("client_id : " + client_id, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
					
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			//set headers
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+intgRequestDTO.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			 
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), client_id));
			
			String accountType = (remitAPIReqDTO.getAccountType() == null ? "" : remitAPIReqDTO.getAccountType()).trim();
			
			if("S".equalsIgnoreCase(remitAPIReqDTO.getAccountType()))
				accountType = "SAVINGS";
			else if("C".equalsIgnoreCase(remitAPIReqDTO.getAccountType()))
				accountType = "CHECKING";			
			
			//set request
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(remitAPIReqDTO.getCurrencyCode() == null ? "" : remitAPIReqDTO.getCurrencyCode());   	//currency
			reqValueList.add(intgRequestDTO.getProfileId() == null ? "" : intgRequestDTO.getProfileId());			//profile 			
			reqValueList.add(remitAPIReqDTO.getAccountHolder() == null ? "" : remitAPIReqDTO.getAccountHolder());	//accountHolderName 
			reqValueList.add(remitAPIReqDTO.getRoutingNumber() == null ? "" : remitAPIReqDTO.getRoutingNumber());	//abartn   
			reqValueList.add(accountType);		//accountType
			reqValueList.add(remitAPIReqDTO.getAccountNo() == null ? "" : remitAPIReqDTO.getAccountNo());			//accountNumber 
			reqValueList.add(remitAPIReqDTO.getBankAddress() == null ? "" : remitAPIReqDTO.getBankAddress());  		//firstLine
			reqValueList.add(remitAPIReqDTO.getBankCity() == null ? "" : remitAPIReqDTO.getBankCity());  			//city
			reqValueList.add(remitAPIReqDTO.getPostCode() == null ? "" : remitAPIReqDTO.getPostCode());  			//postCode
			reqValueList.add(remitAPIReqDTO.getBankState() == null ? "" : remitAPIReqDTO.getBankState());  			//state
			reqValueList.add(remitAPIReqDTO.getCountryCode() == null ? "" : remitAPIReqDTO.getCountryCode());  		//countryCode
			  
			Logger.log("reqValueList : " + reqValueList , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			Logger.log("refundAccounts api details : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(intgRequestDTO.getLoginId());	//2 loginId
			insData.add(null);		//3 rgtn
			insData.add(apiName);	//4 apiName
			insData.add(api.getRequestBody());	//5 requestString
			insData.add(null);	//6 sourceAmount

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	
			
			if(null != res && !"".equals(res))
			{
				try
				{
					ArrayList<String> reqData = new ArrayList<String>();			
					reqData.add(res);			
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					if(null != resultHM)
					{
						ids = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
						errors = (resultHM.containsKey("errors") ? (String)resultHM.get("errors") : "").trim();
					}
	
					if(null != ids && !"".equals(ids))
						status = "S";
					
					if(null != errors && !"".equals(errors) && errors.startsWith("["))
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(errors);
						
						StringBuilder errorReasons = new StringBuilder();
						
						if(null != errors && !"".equals(errors) && errors.startsWith("["))
						{
							for (int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
					
								if((jsonProductObject.has("message") ? (String)jsonProductObject.get("message") : "").trim().contains("This routing number cannot be used for ACH payments"))
									errorReasons.append("This routing number cannot be used. Please input your bank's ACH routing number.");
								else
									errorReasons.append(jsonProductObject.has("message") ? (String)jsonProductObject.get("message") : "");
							}
						}

						respResult.put("errors", errorReasons.toString());
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing response : " + res, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				ArrayList<String> updData = new ArrayList<>();
				int updateResult = -1;

				updData.add(remitAPIReqDTO.getGroupId());// 0 strGroupId
				updData.add("" + insertResult);// 1 insertResult
				updData.add(res);// 2
				updData.add("");// 3 transactionId
				updData.add("");// 4 status
				updData.add(remitAPIReqDTO.getUserId());// 5 userId
				updData.add(apiName);// 6 apiName
				updData.add("");// 7 conversionRate
				updData.add(""); // 8 fee

				try 
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				} 
				catch (Throwable t) 
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName + apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			respResult.put("status", status);
			respResult.put("responseData", res);
			respResult.put("id", ids);
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		return respResult;		
	}
			
	public HashMap<String,String> deleteWebhookSubscription(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String ids = "", errors = "", status = "F", connectionTimeOut = "", readTimeOut = "", client_id = "", res = "";
				
	    String apiName	= "WISEAPI_DELETE_WEBHOOK_SUBSCRIPTION";
		
		APIHandler api = new APIHandler(remitAPIReqDTO.getGroupId(), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("DELETE");
			api.setPostQueryParamFlag(false);

			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			try
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
				client_id 			= getPropVal(remitAPIReqDTO.getGroupId(),clientId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in deleteWebhookSubscription getApiPropDetails()  ", "WiseIntegrations.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("client_id : " + client_id, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
					
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//get access token for header
			try
			{
				if("".equals(remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken()))
				{
					ArrayList tokenDetails = new ArrayList();
					
					tokenDetails.add(remitAPIReqDTO.getGroupId());
					tokenDetails.add(remitAPIReqDTO.getUserId());
					tokenDetails.add("");
					
					HashMap<String,String> tokenMap = getClientToken(tokenDetails);
					
					if(null != tokenMap && tokenMap.size() > 0)
						remitAPIReqDTO.setAccessToken((tokenMap.containsKey("client_access_token") ? tokenMap.get("client_access_token") : "").trim());
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getClientToken", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, remitAPIReqDTO.getGroupId());
			}
			
			//set headers
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			 
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), client_id, remitAPIReqDTO.getSubscription_id()));
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(remitAPIReqDTO.getSubscription_id()); // Assuming backend expects only this
			api.setReqValueList(reqValueList);

			Logger.log("deleteWebhookSubscription api details : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(apiName);						//2 requestType
			insData.add(api.getApiUrl());			//3 request
			insData.add(remitAPIReqDTO.getWebhookName()); //4 webhookName
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 

			try
			{
				insertResult = intgCntrl.insertWebhookDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertWebhookDetails : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();	
			
			if(null != res && !"".equals(res))
			{
				try
				{
					if(res.contains("id")) 
					{
						ArrayList<String> reqData = new ArrayList<String>();			
						reqData.add(res);			
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						
						if(null != resultHM)
						{
							ids = (resultHM.containsKey("id") ? (String)resultHM.get("id") : "").trim();
						}
					}
	
					if((null != ids && !"".equals(ids)) || "204".equals(res) || "200".equals(res))
						status = "S";
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing response : " + res, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				int updateResult = -1;
				
				insData.add(""+insertResult);	//6 insertResult
				insData.add(res);				//7 response
				insData.add(status);			//8 status
				insData.add(ids);				//9 whId	
				
				try
				{
					updateResult = intgCntrl.updateWebhookDetails(insData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateWebhookDetails method", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			
			respResult.put("status", status);
			respResult.put("responseData", res);
			respResult.put("id", ids);
		}		
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
		
		return respResult;
	}

	public Map<String, String> downloadReceipt(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status = "F", errors = "", res = "", base64Encoded = "";
		String groupId = remitAPIReqDTO.getGroupId();
		
		String apiName	= "WISE_DOWNLOAD_RECEIPT";
		
		if("US".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()))
			apiName	= "WISE_DOWNLOAD_RECEIPT_US";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api properties not found for userId  : ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();

			//get access token
			Map<String, String> resultMap = new HashMap<String, String>();		
			ArrayList tokenDetails = new ArrayList();
			
			tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
			tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
			tokenDetails.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
			tokenDetails.add(remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode());
			
			try 
			{
				resultMap = getUsertToken(tokenDetails);
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling getUsertToken ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
			{
				String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
				remitAPIReqDTO.setAccessToken(access_token.trim());
			}
			
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
				
			api.setReqPropertyMap(reqPropertyMap);	
			
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), remitAPIReqDTO.getTransferId()));
				
			String rootPath = EnvProperties.getValue("KYCDOCPATH");
			String fileNameS = remitAPIReqDTO.getTransferId()+"_receipt.pdf";
			
			rootPath = rootPath+fileNameS;
			api.setKeyStorePath(rootPath.trim());
			
			Logger.log("getIntegrationDetails() : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);//0 strGroupId
			insData.add(remitAPIReqDTO.getUserId());//1
			insData.add(remitAPIReqDTO.getGroupId());//2
			insData.add(remitAPIReqDTO.getRgtn());//3
			insData.add(apiName);//4
			insData.add(api.getApiUrl());//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);

			if("Success".equalsIgnoreCase(res))
			{
				status = "S";
				
				try 
				{
		            // Read file into byte array
		            File pdfFile = new File(api.getKeyStorePath());
		            
		            if(pdfFile.exists())
		            {
			            byte[] fileContent = new byte[(int) pdfFile.length()];
			            try (FileInputStream fis = new FileInputStream(pdfFile)) {
			                fis.read(fileContent);
			            }
	
			            // Encode to Base64
			            base64Encoded = Base64.getEncoder().encodeToString(fileContent);
		            }
		        } 
				catch (Throwable e) 
				{
					Logger.log("Error while reading pdf : " + api.getKeyStorePath(), "WiseIntegrations.java", logName+apiName, e, Logger.CRITICAL, groupId);
		        }
			}
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add("");//3 recepientId
				updData.add(status);//4 status
				updData.add(remitAPIReqDTO.getUserId());//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					
				updData.add("");	//9 nickName					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}			
		}		
		
		respResult.put("downloadPath", api.getKeyStorePath());
		respResult.put("status", status);
		respResult.put("base64Encoded", base64Encoded);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}	
	
	public Map<String, String> getRateList(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status = "F", errors = "", res = "", base64Encoded = "";
		String groupId = remitAPIReqDTO.getGroupId();
		
		String apiName	= "RATE_CONFIRMATION_LIST";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api properties not found for userId  : ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();

			//get access token
			Map<String, String> resultMap = new HashMap<String, String>();		
			ArrayList tokenDetails = new ArrayList();
			
			tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
			tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
			tokenDetails.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
			tokenDetails.add(remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode());
			
			try 
			{
				resultMap = getUsertToken(tokenDetails);
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling getUsertToken ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
			{
				String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
				remitAPIReqDTO.setAccessToken(access_token.trim());
			}
			
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
				
			api.setReqPropertyMap(reqPropertyMap);	
			
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl),remitAPIReqDTO.getProfileId(), remitAPIReqDTO.getTransferId()));
		
			Logger.log("getIntegrationDetails() : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(apiName);						//2 requestType
			insData.add(api.getApiUrl());				//3 request
			insData.add(remitAPIReqDTO.getRgtn()); 		//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 

			try
			{
				insertResult = intgCntrl.insertwebhookTransferSuspension(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertwebhookTransferSuspension tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			String decision = "", rate = "", expiredAt = "", expiredRate = "", type = "";
			
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
				ArrayList<String> reqData = new ArrayList<String>();			
				reqData.add(res);			
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				if(null != resultHM)
				{
					rate 		= (resultHM.containsKey("rate") ? (String)resultHM.get("rate") : "").trim();
					type 		= (resultHM.containsKey("type") ? (String)resultHM.get("type") : "").trim();
					decision 	= (resultHM.containsKey("decision") ? (String)resultHM.get("decision") : "").trim();
					expiredRate = (resultHM.containsKey("expiredRate") ? (String)resultHM.get("expiredRate") : "").trim();
					expiredAt 	= (resultHM.containsKey("expiredAt") ? (String)resultHM.get("expiredAt") : "").trim();
					
					status = "S";
				}
			}
			
			int updateResult = -1;
			
			insData.add(""+insertResult);	//6 insertResult
			insData.add(res);				//7 response
			insData.add(status);			//8 status
			insData.add(decision);			//9 apiStatus	
			insData.add(rate);				//10 rate
			insData.add(expiredRate);		//11 expired_rate
			insData.add(expiredAt);			//12 expired_at

			try
			{
				updateResult = intgCntrl.updatewebhookTransferSuspension(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updatewebhookTransferSuspension tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			respResult.put("rate", rate);
			respResult.put("decision", decision);	
			respResult.put("expiredRate", expiredRate);	
			respResult.put("expiredAt", expiredAt);	
		}
		
		respResult.put("status", status);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public Map<String, String> rateConfirmationDecision(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status = "F", errors = "", res = "", base64Encoded = "";
		String groupId = remitAPIReqDTO.getGroupId();
		
		String apiName	= "RATE_CONFIRMATION_DECISION";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PATCH");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api properties not found for userId  : ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();

			//get access token
			Map<String, String> resultMap = new HashMap<String, String>();		
			ArrayList tokenDetails = new ArrayList();
			
			tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
			tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
			tokenDetails.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
			tokenDetails.add(remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode());
			
			try 
			{
				resultMap = getUsertToken(tokenDetails);
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling getUsertToken ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
			{
				String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
				remitAPIReqDTO.setAccessToken(access_token.trim());
			}
			
			reqPropertyMap.put("X-HTTP-Method-Override", "PATCH");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl),remitAPIReqDTO.getProfileId(), remitAPIReqDTO.getTransferId()));
		
			//set request
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(remitAPIReqDTO.getDecision() == null ? "" : remitAPIReqDTO.getDecision());  //decision
			  
			Logger.log("reqValueList : " + reqValueList , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			api.setReqValueList(reqValueList);	
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(remitAPIReqDTO.getGroupId());	//0 groupId
			insData.add(remitAPIReqDTO.getUserId());	//1 userId
			insData.add(apiName);						//2 requestType
			insData.add(api.getRequestBody());			//3 request
			insData.add(remitAPIReqDTO.getRgtn()); 		//4 rgtn
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 

			try
			{
				insertResult = intgCntrl.insertwebhookTransferSuspension(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertwebhookTransferSuspension tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			String decision = "";
			
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
				ArrayList<String> reqData = new ArrayList<String>();			
				reqData.add(res);			
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				if(null != resultHM)
				{
					decision = (resultHM.containsKey("decision") ? (String)resultHM.get("decision") : "").trim();
					
					status = "S";
				}
			}
			
			int updateResult = -1;
			
			insData.add(""+insertResult);	//6 insertResult
			insData.add(res);				//7 response
			insData.add(status);			//8 status
			insData.add(decision);			//9 apiStatus	
			insData.add("");				//10 rate
			insData.add("");				//11 expired_rate
			insData.add("");				//12 expired_at

			try
			{
				updateResult = intgCntrl.updatewebhookTransferSuspension(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updatewebhookTransferSuspension tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			respResult.put("decision", decision);
		}
		
		respResult.put("status", status);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public Map<String, String> invoicesBankingPartner(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status = "F", errors = "", res = "", base64Encoded = "";
		String groupId = remitAPIReqDTO.getGroupId();
		
		String apiName	= "INVOICE_BANKING_PARTNER";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api properties not found for userId  : ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();

			//if("".equals(remitAPIReqDTO.getAccessToken() == null ? "" : remitAPIReqDTO.getAccessToken()))
			if(true)
			{
				//get access token
				Map<String, String> resultMap = new HashMap<String, String>();		
				ArrayList tokenDetails = new ArrayList();
				
				tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
				tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
				tokenDetails.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
				tokenDetails.add(remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode());
				
				try 
				{
					resultMap = getUsertToken(tokenDetails);
				} 
				catch(Throwable t)
				{	
					Logger.log("4003 Error in calling getUsertToken ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
				
				if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
				{
					String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
					remitAPIReqDTO.setAccessToken(access_token.trim());
				}
			}
			
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
				
			api.setReqPropertyMap(reqPropertyMap);	
			
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), remitAPIReqDTO.getTransferId()));
				
			Logger.log("getIntegrationDetails() : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);//0 strGroupId
			insData.add(remitAPIReqDTO.getUserId());//1
			insData.add(remitAPIReqDTO.getGroupId());//2
			insData.add(remitAPIReqDTO.getRgtn());//3
			insData.add(apiName);//4
			insData.add(api.getApiUrl());//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			if(!"".equals(res))
			{
				try 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();			
					reqData.add(res);			
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					if(null != resultHM)
					{
						String processorName = (resultHM.containsKey("processorName") ? (String)resultHM.get("processorName") : "").trim();
						String deliveryMode = (resultHM.containsKey("deliveryMode") ? (String)resultHM.get("deliveryMode") : "").trim();
						String bankingPartnerReference = (resultHM.containsKey("bankingPartnerReference") ? (String)resultHM.get("bankingPartnerReference") : "").trim();
						String bankingPartnerName = (resultHM.containsKey("bankingPartnerName") ? (String)resultHM.get("bankingPartnerName") : "").trim();
						String mt103 = (resultHM.containsKey("mt103") ? (String)resultHM.get("mt103") : "").trim();						
						
						if(!"".equals(processorName))
							status = "S";
						
						respResult.put("processorName", processorName);
						respResult.put("deliveryMode", deliveryMode);
						respResult.put("bankingPartnerReference", bankingPartnerReference);
						respResult.put("bankingPartnerName", bankingPartnerName);
						respResult.put("mt103", mt103);
					}
		        } 
				catch (Throwable e) 
				{
					Logger.log("Error while parsing res : " + res, "WiseIntegrations.java", logName+apiName, e, Logger.CRITICAL, groupId);
		        }
			}
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add("");//3 recepientId
				updData.add(status);//4 status
				updData.add(remitAPIReqDTO.getUserId());//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					
				updData.add("");	//9 nickName					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(!"".equals((respResult.containsKey("bankingPartnerReference") ? (String)respResult.get("bankingPartnerReference") : "").trim()))
				{
					TransactionReconciliationController txnRecCntrl = new TransactionReconciliationController();
					
					try
					{
						int resp = txnRecCntrl.updateTransactionRespUpdatedDate(groupId, "", remitAPIReqDTO.getRgtn(), ((respResult.containsKey("bankingPartnerReference") ? (String)respResult.get("bankingPartnerReference") : "").trim()),"IMPS");						
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransactionRespUpdatedDate tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				if(!"".equals(remitAPIReqDTO.getTriggerOn() == null ? "" : remitAPIReqDTO.getTriggerOn()) && "S".equalsIgnoreCase(status))
				{
					try
					{
						String processorName = (respResult.containsKey("processorName") ? (String)respResult.get("processorName") : "").trim();
						String deliveryMode = (respResult.containsKey("deliveryMode") ? (String)respResult.get("deliveryMode") : "").trim();
						String bankingPartnerReference = (respResult.containsKey("bankingPartnerReference") ? (String)respResult.get("bankingPartnerReference") : "").trim();
						String bankingPartnerName = (respResult.containsKey("bankingPartnerName") ? (String)respResult.get("bankingPartnerName") : "").trim();
						String mt103 = (respResult.containsKey("mt103") ? (String)respResult.get("mt103") : "").trim();
						
						ArrayList userData = new ArrayList();
						
						userData.add(remitAPIReqDTO.getGroupId()); //0
						userData.add(""+remitAPIReqDTO.getTriggerOn());	//1
						userData.add(processorName);	//2
						userData.add(deliveryMode);		//3
						userData.add(bankingPartnerReference);	//4
						userData.add(bankingPartnerName);		//5
						userData.add(mt103);			//6
						userData.add(remitAPIReqDTO.getUserId());	//7
						
						int updRes = intgCntrl.updateWiseInvoiceData(userData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateWiseInvoiceData tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
					}
				}
			}			
		}		
		
		respResult.put("status", status);
		respResult.put("res", res);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}	

	public Map<String, String> deliveryEstimates(IntegrationsRequestDTO remitAPIReqDTO) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String status = "F", errors = "", res = "", base64Encoded = "";
		String groupId = remitAPIReqDTO.getGroupId();
		
		String apiName	= "DELIVERY_ESTIMATES";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
			
			WiseIntegrationsController intgCntrl = new WiseIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";			
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= getPropVal(remitAPIReqDTO.getGroupId(),readTimedOut);
				connectionTimeOut 	= getPropVal(remitAPIReqDTO.getGroupId(),connectionTimedOut);
			}
			else
			{
				Logger.log("WISE_INTEGRATIONS Api properties not found for userId  : ", "WiseIntegrations.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();

			//get access token
			Map<String, String> resultMap = new HashMap<String, String>();		
			ArrayList tokenDetails = new ArrayList();
			
			tokenDetails.add(remitAPIReqDTO.getGroupId() == null ? "" : remitAPIReqDTO.getGroupId());
			tokenDetails.add(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId());
			tokenDetails.add(remitAPIReqDTO.getLoginId() == null ? "" : remitAPIReqDTO.getLoginId());
			tokenDetails.add(remitAPIReqDTO.getRegistrationCode() == null ? "" : remitAPIReqDTO.getRegistrationCode());
			
			try 
			{
				resultMap = getUsertToken(tokenDetails);
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in calling getUsertToken ", "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(null != resultMap && "S".equalsIgnoreCase(resultMap.containsKey("status") ? (String)resultMap.get("status") : ""))
			{
				String access_token = resultMap.containsKey("access_token") ? (String)resultMap.get("access_token") : "";
				remitAPIReqDTO.setAccessToken(access_token.trim());
			}
			
			reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
			reqPropertyMap.put("Authorization", "Bearer "+remitAPIReqDTO.getAccessToken());
				
			api.setReqPropertyMap(reqPropertyMap);	
			
			//set url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(remitAPIReqDTO.getGroupId(),baseUrl), remitAPIReqDTO.getTransferId()));
				
			Logger.log("getIntegrationDetails() : " + api.toString(), "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
				
			int insertResult = -1;
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);//0 strGroupId
			insData.add(remitAPIReqDTO.getUserId());//1
			insData.add(remitAPIReqDTO.getGroupId());//2
			insData.add(remitAPIReqDTO.getRgtn());//3
			insData.add(apiName);//4
			insData.add(api.getApiUrl());//5
			insData.add(null);//6

			try
			{
				insertResult = intgCntrl.insertTxnWiseDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnWiseDetails tfData : " + insData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
			
			String expDeliveryDate_tz = "", expDeliveryDate = "";
			
			if(!"".equals(res))
			{
				try 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();			
					reqData.add(res);			
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					if(null != resultHM)
					{
						String estimatedDeliveryDate = (resultHM.containsKey("estimatedDeliveryDate") ? (String)resultHM.get("estimatedDeliveryDate") : "").trim();
												
						if(!"".equals(estimatedDeliveryDate))
						{
							status = "S";
							
							expDeliveryDate_tz = RGUtil.convertDateCountryWise(remitAPIReqDTO.getSendCountry(), estimatedDeliveryDate);
							expDeliveryDate = RGUtil.convertDateCountryWise("IN", estimatedDeliveryDate);
						}
						
						respResult.put("estimatedDeliveryDate", estimatedDeliveryDate);
					}
		        } 
				catch (Throwable e) 
				{
					Logger.log("Error while parsing res : " + res, "WiseIntegrations.java", logName+apiName, e, Logger.CRITICAL, groupId);
		        }
			}
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> updData = new ArrayList<String>();
				
				updData.add(groupId);//0 strGroupId
				updData.add(""+insertResult);//1 insertResult
				updData.add(res);//2
				updData.add("");//3 recepientId
				updData.add(status);//4 status
				updData.add(remitAPIReqDTO.getUserId());//5 userId
				updData.add(apiName);//6 apiName
				updData.add("");//7 conversionRate				
				updData.add("");	//8 fee					
				updData.add("");	//9 nickName					

				try
				{
					updateResult = intgCntrl.updateTxnWiseDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTxnWiseDetails tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
				
				try
				{
					if(!"".equals(expDeliveryDate_tz))
					{
						TransactionQueriesController txnQryCntl = new TransactionQueriesController();
						updData = new ArrayList<String>();
						
						updData.add(groupId);	//0 strGroupId
						updData.add(remitAPIReqDTO.getRgtn());	//1 rgtn
						updData.add(expDeliveryDate_tz);	//2 expDeliveryDate_tz
						updData.add(expDeliveryDate);	//3 expDeliveryDate
						
						int updRes = txnQryCntl.updateExpDeliveryDate_tz(updData);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateExpDeliveryDate_tz tfData : " + updData, "WiseIntegrations.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}			
		}		
		
		respResult.put("status", status);
		
		Logger.log("final response respResult : " + respResult, "WiseIntegrations.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}	
}

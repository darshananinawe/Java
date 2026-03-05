package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.api.remitGuru.web.controller.AccessApiIntegrationsController;

public class AccessApiIntegration {

	
	static String propApiName ="ACCESSBANK_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	
	
	public String getAccessToken(String groupId,String userId) 
	{

		String apiName			= "ACCESSBANK_TOKEN";
		String status 			= "F";
		String res = "",token = "";
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "",grantType = "",resource = "",clientId= "",clientSecret = "";			
			
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_TOKEN getApiPropDetails()  ", "API_AccessApiIntegration.java","ACCESSBANK_TOKEN_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");
				grantType				= propMap.get("grant_type") == null ? "" : propMap.get("grant_type");
				resource				= propMap.get("resource") == null ? "" : propMap.get("resource");
				clientId				= propMap.get("client_id") == null ? "" : propMap.get("client_id");
				clientSecret			= propMap.get("client_secret") == null ? "" : propMap.get("client_secret");
			}
			else
			{
				Logger.log("ACCESSBANK_TOKEN  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(grantType);
			reqValueList.add(resource);
			reqValueList.add(clientId);
			reqValueList.add(clientSecret);
			api.setReqValueList(reqValueList);		
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_TOKEN getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{	
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				String resData="";
				
				if (null != resultHM  && resultHM.size()>0)
				{
					token =  resultHM.get("access_token") == null ?  "" : resultHM.get("access_token");
				}
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_TOKEN_Integrations", null, Logger.INFO,groupId);
		}		
		
		return token;
	}
	
	public String AccessCountryListIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "ACCESSBANK_COUNTRIES";
		String status 			= "F";
		String res = "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode	= exData.get(2) == null ? "" : exData.get(2);
		String paymentType		= exData.get(3) == null ? "" : exData.get(3);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "";			
			
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_COUNTRIES getApiPropDetails()  ", "API_AccessApiIntegration.java","ACCESSBANK_COUNTRIES_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");
				
			}
			else
			{
				Logger.log("ACCESSBANK_COUNTRIES  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.DEBUG, groupId);
			}
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,"");
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getAccessToken  ", "API_Integrations.java", "ACCESSAPI_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			RGUtil rgutil = new RGUtil();
			
			//requestId = groupId + "" +rgutil.generateOtp(6);
			
			requestId = (UUID.randomUUID().toString()).replaceAll("-", "");
			
			reqValueList.add(sendCountryCode);	
			
			reqValueList.add(paymentType);	
			reqValueList.add(appId);	
			reqValueList.add(requestId);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_COUNTRIES getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> accessData = new ArrayList<String>();

			accessData.add(groupId);	
			accessData.add(sendCountryCode);
			accessData.add(paymentType);
			accessData.add(requestId);
			accessData.add(api.getRequestBody());	
			accessData.add(status);	
			accessData.add("Y");	
			accessData.add("-7");
			accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = accessIntCntrl.insertAccessApiCountries(accessData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccessApiCountries()", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    accessData = new ArrayList<String>();
		
					accessData.add(groupId);//0 strGroupId
					accessData.add("-7");//0 userId
					accessData.add(""+insertResult);//0 insertResult
					accessData.add(res);
					accessData.add("S");
					accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = accessIntCntrl.updateAccessApiCountries(accessData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateAccessApiCountries accessData : " + accessData, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRIES_Integrations", null, Logger.INFO,groupId);
		}		
		
		return res;
	}
	
	public String AccessCountryBanksIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "ACCESSBANK_COUNTRYBANKS";
		String status 			= "F";
		String res = "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode	= exData.get(2) == null ? "" : exData.get(2);
		String paymentType		= exData.get(3) == null ? "" : exData.get(3);
		String paymentMode		= exData.get(4) == null ? "" : exData.get(4);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "";			
			
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_COUNTRYBANKS getApiPropDetails()  ", "API_AccessApiIntegration.java","ACCESSBANK_COUNTRYBANKS_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");
			}
			else
			{
				Logger.log("ACCESSBANK_COUNTRYBANKS  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.DEBUG, groupId);
			}
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getAccessToken  ", "API_Integrations.java", "ACCESSAPI_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			RGUtil rgutil = new RGUtil();
			
			//requestId = groupId + "" +rgutil.generateOtp(6);
			
			requestId = (UUID.randomUUID().toString()).replaceAll("-", "");
			
			reqValueList.add(sendCountryCode);	
			reqValueList.add(paymentType);	
			reqValueList.add(paymentMode);	
			reqValueList.add(appId);	
			reqValueList.add(requestId);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_COUNTRIES getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> accessData = new ArrayList<String>();

			accessData.add(groupId);
			accessData.add(userId);	
			accessData.add(sendCountryCode);
			accessData.add(paymentType);
			accessData.add(paymentMode);
			accessData.add(requestId);
			accessData.add(api.getRequestBody());	
			accessData.add(status);	
			accessData.add("Y");	
			accessData.add("-7");
			accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = accessIntCntrl.insertAccessApiCountryBanks(accessData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccessApiCountryBanks()", "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    accessData = new ArrayList<String>();
		
					accessData.add(groupId);//0 strGroupId
					accessData.add("-7");//0 userId
					accessData.add(""+insertResult);//0 insertResult
					accessData.add(res);
					accessData.add("S");
					accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = accessIntCntrl.updateAccessApiCountryBanks(accessData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling insertAccessApiCountryBanks accessData : " + accessData, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO,groupId);
		}		
		
		return res;
	}
	
	public String AccessNameEnquiryIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "ACCESSBANK_NAMEENQUIRY";
		String status 			= "F";
		String res = "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode	= exData.get(2) == null ? "" : exData.get(2);
		String paymentType		= exData.get(3) == null ? "" : exData.get(3);
		String paymentMode		= exData.get(4) == null ? "" : exData.get(4);
		String bankCode			= exData.get(5) == null ? "" : exData.get(5);
		String accountNumber	= exData.get(6) == null ? "" : exData.get(6);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "";			
			
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_NAMEENQUIRY getApiPropDetails()  ", "API_AccessApiIntegration.java","ACCESSBANK_NAMEENQUIRY_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");
			}
			else
			{
				Logger.log("ACCESSBANK_NAMEENQUIRY  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.DEBUG, groupId);
			}
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getAccessToken  ", "API_Integrations.java", "ACCESSAPI_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			requestId = (UUID.randomUUID().toString()).replaceAll("-", "");
			
			reqValueList.add(sendCountryCode);	
			reqValueList.add(bankCode);	
			reqValueList.add(paymentMode);	
			reqValueList.add(accountNumber);	
			reqValueList.add(paymentType);	
			reqValueList.add(appId);	
			reqValueList.add(requestId);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_NAMEENQUIRY getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> accessData = new ArrayList<String>();

			accessData.add(groupId);	
			accessData.add(userId);	
			accessData.add(sendCountryCode);
			accessData.add(paymentType);
			accessData.add(paymentMode);
			accessData.add(bankCode);	
			accessData.add(accountNumber);	
			accessData.add(requestId);
			accessData.add(api.getRequestBody());	
			accessData.add(status);	
			accessData.add("Y");	
			accessData.add("-7");
			accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = accessIntCntrl.insertAccessApiNameEnquiry(accessData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccessApiNameEnquiry()", "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				String responseName = "",customerCategory = "";
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    accessData = new ArrayList<String>();
		
					accessData.add(groupId);//0 strGroupId
					accessData.add("-7");//0 userId
					accessData.add(""+insertResult);//0 insertResult
					accessData.add(res);
					accessData.add(responseName);
					accessData.add(customerCategory);
					accessData.add("S");
					accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = accessIntCntrl.updateAccessApiNameEnquiry(accessData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateAccessApiCountryBanks accessData : " + accessData, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO,groupId);
		}		
		
		return res;
	}
	
	public HashMap<String, String> AccessPaymentFee(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "ACCESSBANK_PAYMENTFEE";
		String status 			= "F";
		String res 				= "";
		
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String tfpin			= exData.get(2) == null ? "" : exData.get(2);
		String senderUId 		= exData.get(3) == null ? "" :  exData.get(3);
		String senderName		= exData.get(4) == null ? "" :  exData.get(4);
		String senderPhone 		= exData.get(5) == null ? "" :  exData.get(5);
		String senderEmail 		= exData.get(6) == null ? "" :  exData.get(6);
		String senderAddress 	= exData.get(7) == null ? "" :  exData.get(7);
		String senderState 		= exData.get(8) == null ? "" :  exData.get(8);
		String senderCountry 	= exData.get(9) == null ? "" :  exData.get(9);
		String senderIdNumber	= exData.get(10) == null ? "" :  exData.get(10);
		String senderIdType 	= exData.get(11) == null ? "" :  exData.get(11);
		String senderIdIssueDate= exData.get(12) == null ? "" :  exData.get(12);
		String senderIdExpireDate 	= exData.get(13) == null ? "" :  exData.get(13);
		String receiverUId 			= exData.get(14) == null ? "" :  exData.get(14);
		String receiverName 		= exData.get(15) == null ? "" :  exData.get(15);
		String receiverPhone 		= exData.get(16) == null ? "" :  exData.get(16);
		String receiverEmail 		= exData.get(17) == null ? "" :  exData.get(17);
		String receiverAddress 		= exData.get(18) == null ? "" :  exData.get(18);
		String receiverState 		= exData.get(19) == null ? "" :  exData.get(19);
		String receiverCountry 		= exData.get(20) == null ? "" :  exData.get(20);
		String receiverIdNumber 	= exData.get(21) == null ? "" :  exData.get(21);
		String receiverIdType 		= exData.get(22) == null ? "" :  exData.get(22);
		String receiverIdIssueDate 	= exData.get(23) == null ? "" :  exData.get(23);
		String receiverIdExpireDate = exData.get(24) == null ? "" :  exData.get(24);
		String sendBranchCode 		= exData.get(25) == null ? "" :  exData.get(25);
		String paymentPurpose 		= exData.get(26) == null ? "" :  exData.get(26);
		String extReference 		= exData.get(27) == null ? "" :  exData.get(27);
		String bankCodeTypeValue 	= exData.get(28) == null ? "" :  exData.get(28);
		String paymentType 			= exData.get(29) == null ? "" :  exData.get(29);
		String feeType 				= exData.get(30) == null ? "" :  exData.get(30);
		String senderCategory 		= exData.get(31) == null ? "" :  exData.get(31);
		String receiverCategory 	= exData.get(32) == null ? "" :  exData.get(32);
		String sendCountry 			= exData.get(33) == null ? "" :  exData.get(33);
		String sendAmount 			= exData.get(34) == null ? "" :  exData.get(34);
		String senderAccountCurrency= exData.get(35) == null ? "" :  exData.get(35);
		String senderAccountNumber 	= exData.get(36) == null ? "" :  exData.get(36);
		String senderAccountName 	= exData.get(37) == null ? "" :  exData.get(37);
		String sendCurrency			= exData.get(38) == null ? "" :  exData.get(38);
		String receiveCountry 		= exData.get(39) == null ? "" :  exData.get(39);
		String receiveAmount 		= exData.get(40) == null ? "" :  exData.get(40);
		String receiverAccountCurrency 	= exData.get(41) == null ? "" :  exData.get(41);
		String receiverAccountNumber 	= exData.get(42) == null ? "" :  exData.get(42);
		String receiverAccountName 		= exData.get(43) == null ? "" :  exData.get(43);
		String receiveCurrency 			= exData.get(44) == null ? "" :  exData.get(44);
		String senderBankCode 			= exData.get(45) == null ? "" :  exData.get(45);
		String senderBankCodeType 		= exData.get(46) == null ? "" :  exData.get(46);
		String senderBankName 			= exData.get(47) == null ? "" :  exData.get(47);
		String senderBankAddress 		= exData.get(48) == null ? "" :  exData.get(48);
		String senderBankState  		= exData.get(49) == null ? "" :  exData.get(49);
		String receiverBankCode 		= exData.get(50) == null ? "" :  exData.get(50);
		String receiverBankCodeType 	= exData.get(51) == null ? "" :  exData.get(51);
		String receiverBankName 		= exData.get(52) == null ? "" :  exData.get(52);
		String receiverBankAddress		= exData.get(53) == null ? "" :  exData.get(53);
		String receiverBankState		= exData.get(54) == null ? "" :  exData.get(54);
		String receiverIntermediaryBankCode 	= exData.get(55) == null ? "" :  exData.get(55);
		String receiverIntermediaryBankCodeType = exData.get(56) == null ? "" :  exData.get(56);
		String receiverIntermediaryBankName 	= exData.get(57) == null ? "" :  exData.get(57);
		String receiverIntermediaryBankAddress 	= exData.get(58) == null ? "" :  exData.get(58);
		String receiverIntermediaryBankState	= exData.get(59) == null ? "" :  exData.get(59);
		String senderPaymentMode 				= exData.get(60) == null ? "" :  exData.get(60);
		String receiverPaymentMode 				= exData.get(61) == null ? "" :  exData.get(61);

		String dummySenderIdIssueDate = EnvProperties.getPropertyValue("DUMMY_SENDER_ID_ISSUE_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_SENDER_ID_ISSUE_DATE");
		String dummySenderIdExpireDate = EnvProperties.getPropertyValue("DUMMY_SENDER_ID_EXPIRY_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_SENDER_ID_EXPIRY_DATE");
		String dummyReceievrIdIssueDate = EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_ISSUE_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_ISSUE_DATE");
		String dummyReceiverIdExpireDate = EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_EXPIRY_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_EXPIRY_DATE");

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "",paymentFeeCheck = "";			
			String senderAccountCountry="",gateway="",fee = "";
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_PAYMENTFEE getApiPropDetails()  ", "API_AccessApiIntegration.java","accessBankPaymentFeeIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");
				
				senderAccountCountry	= propMap.get(sendCountry+"_senderAccountCountry") == null ? "" : propMap.get(sendCountry+"_senderAccountCountry");
				senderAccountNumber		= propMap.get(sendCountry+"_senderAccountNumber") == null ? "" : propMap.get(sendCountry+ "_senderAccountNumber");
				senderAccountName		= propMap.get(sendCountry+"_senderAccountName") == null ? "" : propMap.get(sendCountry+"_senderAccountName");
				senderAccountCurrency	= propMap.get(sendCountry+"_senderAccountCurrency") == null ? "" : propMap.get(sendCountry+"_senderAccountCurrency");
				
				Logger.log("Inside propMap senderAccountCountry country wise : " + senderAccountCountry , "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.INFO,groupId);

				if(null ==senderAccountCountry || "".equals(senderAccountCountry))
				{
					senderAccountCountry	= propMap.get("senderAccountCountry") == null ? "" : propMap.get("senderAccountCountry");
					senderAccountNumber		= propMap.get("senderAccountNumber") == null ? "" : propMap.get("senderAccountNumber");
					senderAccountCurrency	= propMap.get("senderAccountCurrency") == null ? "" : propMap.get("senderAccountCurrency");
					senderAccountName		= propMap.get("senderAccountName") == null ? "" : propMap.get("senderAccountName");
					
					Logger.log("Account Details NOT Found : default senderAccountCountry country wise : " + senderAccountCountry + " for sendCountry :"+sendCountry, "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.INFO,groupId);
				}
				
				//senderCategory			= propMap.get("senderCategory") == null ? "" : propMap.get("senderCategory");
				//gateway					= propMap.get("gateway") == null ? "" : propMap.get("gateway");
				senderBankCode			= propMap.get("senderBankCode") == null ? "" : propMap.get("senderBankCode");
				senderBankName			= propMap.get("senderBankName") == null ? "" : propMap.get("senderBankName");
				senderPaymentMode		= propMap.get("senderPaymentMode") == null ? "" : propMap.get("senderPaymentMode");
				paymentFeeCheck		= propMap.get("paymentFeeCheck") == null ? "true" : propMap.get("paymentFeeCheck");
			}
			else
			{
				Logger.log("ACCESSBANK_PAYMENTFEE  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.DEBUG, groupId);
			}
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getAccessToken  ", "API_Integrations.java", "ACCESSAPI_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			RGUtil rgutil = new RGUtil();
			
			//requestId = groupId +"" +rgutil.generateOtp(6);
			requestId = (UUID.randomUUID().toString()).replaceAll("-", "");
			
			reqValueList.add(senderUId);//0
			reqValueList.add(senderName);
			reqValueList.add(senderPhone);//2
			reqValueList.add(senderEmail);
			reqValueList.add(senderAddress);
			reqValueList.add(senderState);
			reqValueList.add(senderCountry);
			reqValueList.add(senderIdNumber);
			reqValueList.add(senderIdType);
			reqValueList.add(senderIdIssueDate=="" ? dummySenderIdIssueDate:senderIdIssueDate);
			reqValueList.add(senderIdExpireDate=="" ? dummySenderIdExpireDate:senderIdExpireDate);
			reqValueList.add(receiverUId);
			reqValueList.add(receiverName);//12
			reqValueList.add(receiverPhone);
			reqValueList.add(receiverEmail);
			reqValueList.add(receiverAddress);
			reqValueList.add(receiverState);
			reqValueList.add(receiverCountry);
			reqValueList.add(receiverIdNumber);
			reqValueList.add(receiverIdType);
			reqValueList.add(receiverIdIssueDate=="" ? dummyReceievrIdIssueDate:receiverIdIssueDate);
			reqValueList.add(receiverIdExpireDate=="" ? dummyReceiverIdExpireDate:receiverIdExpireDate);
			reqValueList.add(gateway);//22
			reqValueList.add(paymentPurpose);
			reqValueList.add(extReference);
			reqValueList.add(bankCodeTypeValue);
			reqValueList.add(paymentType );
			reqValueList.add(feeType);
			reqValueList.add(senderCategory);
			reqValueList.add(receiverCategory);
			reqValueList.add(senderAccountCountry);//30 sender account configured country
			reqValueList.add(sendAmount);
			reqValueList.add(senderAccountCurrency);//32
			reqValueList.add(senderAccountNumber);
			reqValueList.add(senderAccountName);
			reqValueList.add(sendCurrency);
			reqValueList.add(receiveCountry);
			reqValueList.add(receiveAmount);
			reqValueList.add(receiverAccountCurrency);
			reqValueList.add(receiverAccountNumber);
			reqValueList.add(receiverAccountName);
			reqValueList.add(receiveCurrency);
			reqValueList.add(senderBankCode); //42
			reqValueList.add(senderBankCodeType);
			reqValueList.add(senderBankName);
			reqValueList.add(senderBankAddress);
			reqValueList.add(senderBankState);
			reqValueList.add(receiverBankCode);
			reqValueList.add(receiverBankCodeType);
			reqValueList.add(receiverBankName);
			reqValueList.add(receiverBankAddress);
			reqValueList.add(receiverBankState);
			reqValueList.add(receiverIntermediaryBankCode);//52
			reqValueList.add(receiverIntermediaryBankCodeType);
			reqValueList.add(receiverIntermediaryBankName);
			reqValueList.add(receiverIntermediaryBankAddress);
			reqValueList.add(receiverIntermediaryBankState);
			reqValueList.add(senderPaymentMode);
			reqValueList.add(receiverPaymentMode);
			reqValueList.add(appId);
			reqValueList.add(requestId);

			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_PAYMENTFEE getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> accessData = new ArrayList<String>();

			accessData.add(groupId);	
			accessData.add(userId);	
			accessData.add(tfpin);
			accessData.add(extReference);
			accessData.add(requestId);
			accessData.add(api.getRequestBody());	
			accessData.add(status);	
			accessData.add("Y");	
			accessData.add("-7");
			accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = accessIntCntrl.insertAccessApiPaymntFee(accessData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccessApiPaymntFee()", "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				String txnReference="",txnStatus="";
				
				if(null != res && !"".equals(res))
				{	
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					String resData="";
					
					if (null != resultHM  && resultHM.size()>0)
					{
						respResult.put("successFlag", resultHM.get("success") == null ?  "" : resultHM.get("success").trim());
						respResult.put("message", resultHM.get("message") == null ?  "" : resultHM.get("message"));
						resData =  resultHM.get("data") == null ?  "" : resultHM.get("data");
					}
					
					if(null != resData  && !"".equals(resData))
					{
						ArrayList<String> parseData = new ArrayList<String>();
						status = "S";
						
						parseData.add(resData);
						
						Map<String,String> parseResultHM = trjsonp.readJSONRequestData(parseData);	
						
						gateway 	= parseResultHM.get("gateway") == null ?  "" : parseResultHM.get("gateway").trim();
						fee  		= parseResultHM.get("fee") == null ?  "" : parseResultHM.get("fee").trim();
					
						respResult.put("gateway", gateway);
						respResult.put("fee", fee);
					}
					
					if("false".equalsIgnoreCase(paymentFeeCheck))
					{
						status = "S";
						respResult.put("gateway", "bank");
						respResult.put("fee", "0.00");
					}
					
					Logger.log("txnStatus :" + txnReference +""+txnStatus, "API_AccessApiIntegration.java", "accessBankPaymentFeeIntegrations", null, Logger.INFO,groupId);
					
				    accessData = new ArrayList<String>();
				    
					accessData.add(groupId);//0 strGroupId
					accessData.add("-7");//0 userId
					accessData.add(""+insertResult);//0 insertResult
					accessData.add(res);
					accessData.add(gateway);
					accessData.add(fee);
					accessData.add(status);
					accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = accessIntCntrl.updateAccessApiPaymentFee(accessData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateAccessApiPaymntFee accessData : " + accessData, "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);
		}		
		
		return respResult;
	}
	
	public HashMap<String, String> AccessAddPayment(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "ACCESSBANK_ADDPAYMENT";
		String status 			= "F";
		String res 				= "";
		
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String tfpin			= exData.get(2) == null ? "" : exData.get(2);
		String senderUId 		= exData.get(3) == null ? "" :  exData.get(3);
		String senderName		= exData.get(4) == null ? "" :  exData.get(4);
		String senderPhone 		= exData.get(5) == null ? "" :  exData.get(5);
		String senderEmail 		= exData.get(6) == null ? "" :  exData.get(6);
		String senderAddress 	= exData.get(7) == null ? "" :  exData.get(7);
		String senderState 		= exData.get(8) == null ? "" :  exData.get(8);
		String senderCountry 	= exData.get(9) == null ? "" :  exData.get(9);
		String senderIdNumber	= exData.get(10) == null ? "" :  exData.get(10);
		String senderIdType 	= exData.get(11) == null ? "" :  exData.get(11);
		String senderIdIssueDate= exData.get(12) == null ? "" :  exData.get(12);
		String senderIdExpireDate 	= exData.get(13) == null ? "" :  exData.get(13);
		String receiverUId 			= exData.get(14) == null ? "" :  exData.get(14);
		String receiverName 		= exData.get(15) == null ? "" :  exData.get(15);
		String receiverPhone 		= exData.get(16) == null ? "" :  exData.get(16);
		String receiverEmail 		= exData.get(17) == null ? "" :  exData.get(17);
		String receiverAddress 		= exData.get(18) == null ? "" :  exData.get(18);
		String receiverState 		= exData.get(19) == null ? "" :  exData.get(19);
		String receiverCountry 		= exData.get(20) == null ? "" :  exData.get(20);
		String receiverIdNumber 	= exData.get(21) == null ? "" :  exData.get(21);
		String receiverIdType 		= exData.get(22) == null ? "" :  exData.get(22);
		String receiverIdIssueDate 	= exData.get(23) == null ? "" :  exData.get(23);
		String receiverIdExpireDate = exData.get(24) == null ? "" :  exData.get(24);
		String sendBranchCode 		= exData.get(25) == null ? "" :  exData.get(25);
		String paymentPurpose 		= exData.get(26) == null ? "" :  exData.get(26);
		String extReference 		= exData.get(27) == null ? "" :  exData.get(27);
		String bankCodeTypeValue 	= exData.get(28) == null ? "" :  exData.get(28);
		String paymentType 			= exData.get(29) == null ? "" :  exData.get(29);
		String feeType 				= exData.get(30) == null ? "" :  exData.get(30);
		String senderCategory 		= exData.get(31) == null ? "" :  exData.get(31);
		String receiverCategory 	= exData.get(32) == null ? "" :  exData.get(32);
		String sendCountry 			= exData.get(33) == null ? "" :  exData.get(33);
		String sendAmount 			= exData.get(34) == null ? "" :  exData.get(34);
		String senderAccountCurrency= exData.get(35) == null ? "" :  exData.get(35);
		String senderAccountNumber 	= exData.get(36) == null ? "" :  exData.get(36);
		String senderAccountName 	= exData.get(37) == null ? "" :  exData.get(37);
		String sendCurrency			= exData.get(38) == null ? "" :  exData.get(38);
		String receiveCountry 		= exData.get(39) == null ? "" :  exData.get(39);
		String receiveAmount 		= exData.get(40) == null ? "" :  exData.get(40);
		String receiverAccountCurrency 	= exData.get(41) == null ? "" :  exData.get(41);
		String receiverAccountNumber 	= exData.get(42) == null ? "" :  exData.get(42);
		String receiverAccountName 		= exData.get(43) == null ? "" :  exData.get(43);
		String receiveCurrency 			= exData.get(44) == null ? "" :  exData.get(44);
		String senderBankCode 			= exData.get(45) == null ? "" :  exData.get(45);
		String senderBankCodeType 		= exData.get(46) == null ? "" :  exData.get(46);
		String senderBankName 			= exData.get(47) == null ? "" :  exData.get(47);
		String senderBankAddress 		= exData.get(48) == null ? "" :  exData.get(48);
		String senderBankState  		= exData.get(49) == null ? "" :  exData.get(49);
		String receiverBankCode 		= exData.get(50) == null ? "" :  exData.get(50);
		String receiverBankCodeType 	= exData.get(51) == null ? "" :  exData.get(51);
		String receiverBankName 		= exData.get(52) == null ? "" :  exData.get(52);
		String receiverBankAddress		= exData.get(53) == null ? "" :  exData.get(53);
		String receiverBankState		= exData.get(54) == null ? "" :  exData.get(54);
		String receiverIntermediaryBankCode 	= exData.get(55) == null ? "" :  exData.get(55);
		String receiverIntermediaryBankCodeType = exData.get(56) == null ? "" :  exData.get(56);
		String receiverIntermediaryBankName 	= exData.get(57) == null ? "" :  exData.get(57);
		String receiverIntermediaryBankAddress 	= exData.get(58) == null ? "" :  exData.get(58);
		String receiverIntermediaryBankState	= exData.get(59) == null ? "" :  exData.get(59);
		String senderPaymentMode 				= exData.get(60) == null ? "" :  exData.get(60);
		String receiverPaymentMode 				= exData.get(61) == null ? "" :  exData.get(61);
		String gateway 							= exData.get(62) == null ? "" :  exData.get(62);

		String dummySenderIdIssueDate = EnvProperties.getPropertyValue("DUMMY_SENDER_ID_ISSUE_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_SENDER_ID_ISSUE_DATE");
		String dummySenderIdExpireDate = EnvProperties.getPropertyValue("DUMMY_SENDER_ID_EXPIRY_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_SENDER_ID_EXPIRY_DATE");
		String dummyReceievrIdIssueDate = EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_ISSUE_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_ISSUE_DATE");
		String dummyReceiverIdExpireDate = EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_EXPIRY_DATE") == null ? "1990-01-01" : EnvProperties.getPropertyValue("DUMMY_RECEIVER_ID_EXPIRY_DATE");

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "";			
			String senderAccountCountry="";
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_ADDPAYMENT getApiPropDetails()  ", "API_AccessApiIntegration.java","accessBankAddPaymentIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");

				senderAccountCountry	= propMap.get(sendCountry+"_senderAccountCountry") == null ? "" : propMap.get(sendCountry+"_senderAccountCountry");
				senderAccountNumber		= propMap.get(sendCountry+"_senderAccountNumber") == null ? "" : propMap.get(sendCountry+ "_senderAccountNumber");
				senderAccountName		= propMap.get(sendCountry+"_senderAccountName") == null ? "" : propMap.get(sendCountry+"_senderAccountName");
				senderAccountCurrency	= propMap.get(sendCountry+"_senderAccountCurrency") == null ? "" : propMap.get(sendCountry+"_senderAccountCurrency");
				
				Logger.log("Inside propMap senderAccountCountry country wise : " + senderAccountCountry , "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);
				
				if(null ==senderAccountCountry || "".equals(senderAccountCountry))
				{
					senderAccountCountry	= propMap.get("senderAccountCountry") == null ? "" : propMap.get("senderAccountCountry");
					senderAccountNumber		= propMap.get("senderAccountNumber") == null ? "" : propMap.get("senderAccountNumber");
					senderAccountCurrency	= propMap.get("senderAccountCurrency") == null ? "" : propMap.get("senderAccountCurrency");
					senderAccountName		= propMap.get("senderAccountName") == null ? "" : propMap.get("senderAccountName");
					
					Logger.log("Account Details NOT Found : default senderAccountCountry country wise : " + senderAccountCountry + " for sendCountry :"+sendCountry, "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);
				}
				//senderCategory			= propMap.get("senderCategory") == null ? "" : propMap.get("senderCategory");
				senderBankCode			= propMap.get("senderBankCode") == null ? "" : propMap.get("senderBankCode");
				senderBankName			= propMap.get("senderBankName") == null ? "" : propMap.get("senderBankName");
				senderPaymentMode		= propMap.get("senderPaymentMode") == null ? "" : propMap.get("senderPaymentMode");
			}
			else
			{
				Logger.log("ACCESSBANK_ADDPAYMENT  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.DEBUG, groupId);
			}
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getAccessToken  ", "API_Integrations.java", "ACCESSAPI_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			RGUtil rgutil = new RGUtil();
			
			//requestId = groupId +"" +rgutil.generateOtp(6);
			requestId = (UUID.randomUUID().toString()).replaceAll("-", "");
			
			reqValueList.add(senderUId);//0
			reqValueList.add(senderName);
			reqValueList.add(senderPhone);//2
			reqValueList.add(senderEmail);
			reqValueList.add(senderAddress);
			reqValueList.add(senderState);
			reqValueList.add(senderCountry);
			reqValueList.add(senderIdNumber);
			reqValueList.add(senderIdType);
			reqValueList.add(senderIdIssueDate=="" ? dummySenderIdIssueDate:senderIdIssueDate);
			reqValueList.add(senderIdExpireDate=="" ? dummySenderIdExpireDate:senderIdExpireDate);
			reqValueList.add(receiverUId);
			reqValueList.add(receiverName);//12
			reqValueList.add(receiverPhone);
			reqValueList.add(receiverEmail);
			reqValueList.add(receiverAddress);
			reqValueList.add(receiverState);
			reqValueList.add(receiverCountry);
			reqValueList.add(receiverIdNumber);
			reqValueList.add(receiverIdType);
			reqValueList.add(receiverIdIssueDate=="" ? dummyReceievrIdIssueDate:receiverIdIssueDate);
			reqValueList.add(receiverIdExpireDate=="" ? dummyReceiverIdExpireDate:receiverIdExpireDate);
			reqValueList.add(gateway);//22
			reqValueList.add(paymentPurpose);
			reqValueList.add(extReference);
			reqValueList.add(bankCodeTypeValue);
			reqValueList.add(paymentType );
			reqValueList.add(feeType);
			reqValueList.add(senderCategory);
			reqValueList.add(receiverCategory);
			reqValueList.add(senderAccountCountry);//30 sender account configured country
			reqValueList.add(sendAmount);
			reqValueList.add(senderAccountCurrency);//32
			reqValueList.add(senderAccountNumber);
			reqValueList.add(senderAccountName);
			reqValueList.add(sendCurrency);
			reqValueList.add(receiveCountry);
			reqValueList.add(receiveAmount);
			reqValueList.add(receiverAccountCurrency);
			reqValueList.add(receiverAccountNumber);
			reqValueList.add(receiverAccountName);
			reqValueList.add(receiveCurrency);
			reqValueList.add(senderBankCode); //42
			reqValueList.add(senderBankCodeType);
			reqValueList.add(senderBankName);
			reqValueList.add(senderBankAddress);
			reqValueList.add(senderBankState);
			reqValueList.add(receiverBankCode);
			reqValueList.add(receiverBankCodeType);
			reqValueList.add(receiverBankName);
			reqValueList.add(receiverBankAddress);
			reqValueList.add(receiverBankState);
			reqValueList.add(receiverIntermediaryBankCode);//52
			reqValueList.add(receiverIntermediaryBankCodeType);
			reqValueList.add(receiverIntermediaryBankName);
			reqValueList.add(receiverIntermediaryBankAddress);
			reqValueList.add(receiverIntermediaryBankState);
			reqValueList.add(senderPaymentMode);
			reqValueList.add(receiverPaymentMode);
			reqValueList.add(appId);
			reqValueList.add(requestId);

			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_ADDPAYMENT getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> accessData = new ArrayList<String>();

			accessData.add(groupId);	
			accessData.add(userId);	
			accessData.add(tfpin);
			accessData.add(extReference);
			accessData.add(requestId);
			accessData.add(api.getRequestBody());	
			accessData.add(status);	
			accessData.add("Y");	
			accessData.add("-7");
			accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = accessIntCntrl.insertAccessApiAddPayment(accessData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccessApiAddPayment()", "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				String txnReference="",txnStatus="";
				
				if(null != res && !"".equals(res))
				{	
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					String resData="";
					
					if (null != resultHM  && resultHM.size()>0)
					{
						respResult.put("successFlag", resultHM.get("success") == null ?  "" : resultHM.get("success").trim());
						respResult.put("message", resultHM.get("message") == null ?  "" : resultHM.get("message"));
						resData =  resultHM.get("data") == null ?  "" : resultHM.get("data");
					}
					
					if(null != resData  && !"".equals(resData))
					{
						ArrayList<String> parseData = new ArrayList<String>();
						status = "S";
						
						parseData.add(resData);
						
						Map<String,String> parseResultHM = trjsonp.readJSONRequestData(parseData);	
						
						txnReference 	= parseResultHM.get("reference") == null ?  "" : parseResultHM.get("reference").trim();
						txnStatus  		= parseResultHM.get("status") == null ?  "" : parseResultHM.get("status").trim();
					
						respResult.put("txnReference", txnReference);
						respResult.put("txnStatus", txnStatus);
					}
					
					Logger.log("txnStatus :" + txnReference +""+txnStatus, "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);
					
				    accessData = new ArrayList<String>();
				    
					accessData.add(groupId);//0 strGroupId
					accessData.add("-7");//0 userId
					accessData.add(""+insertResult);//0 insertResult
					accessData.add(res);
					accessData.add(txnReference);
					accessData.add(txnStatus);
					accessData.add(status);
					accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = accessIntCntrl.updateAccessApiAddPayment(accessData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateAccessApiAddPayment accessData : " + accessData, "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "accessBankAddPaymentIntegrations", null, Logger.INFO,groupId);
		}		
		
		return respResult;
	}
	
	public String AccessFetchTransactionsIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "ACCESSBANK_FETCHTRANSACTIONS";
		String status 			= "F";
		String res 				= "";
		String resDataArray		= "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String transactionDate	= exData.get(2) == null ? "" : exData.get(2);
		String pageIndex		= exData.get(3) == null ? "" : exData.get(3);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "";			
			
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_FETCHTRANSACTIONS getApiPropDetails()  ", "API_AccessApiIntegration.java","AccessFetchTransactions", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");
			}
			else
			{
				Logger.log("ACCESSBANK_FETCHTRANSACTIONS  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.DEBUG, groupId);
			}
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getAccessToken  ", "API_Integrations.java", "ACCESSAPI_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			RGUtil rgutil = new RGUtil();
			
			//requestId = groupId + "" +rgutil.generateOtp(6);
			requestId = (UUID.randomUUID().toString()).replaceAll("-", "");
			reqValueList.add(transactionDate);	
			reqValueList.add(pageIndex);	
			reqValueList.add(appId);	
			reqValueList.add(requestId);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_FETCHTRANSACTIONS getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> accessData = new ArrayList<String>();

			accessData.add(groupId);				//0
			accessData.add(userId);					//1
			accessData.add(requestId);				//2
			accessData.add(transactionDate);		//3
			accessData.add(api.getRequestBody());	//4
			accessData.add(status);					//5
			accessData.add("-7");					//6
			accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = accessIntCntrl.insertAccessFetchTransactions(accessData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccessFetchTransactions()", "API_AccessApiIntegration.java", "AccessFetchTransactions", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_AccessApiIntegration.java", "AccessFetchTransactions", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				String successFlag="";
				if(null != res && !"".equals(res))
				{	
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					if (null != resultHM  && resultHM.size()>0)
					{
						successFlag = resultHM.get("success") == null ? "" : resultHM.get("success").trim();
						if ("true".equalsIgnoreCase(successFlag))
						{
							status = "S";
							ArrayList<String> dataBlock = new ArrayList<String>();
							dataBlock.add(resultHM.get("data"));
							
							if (null != dataBlock && dataBlock.size()>0)
							{
								Map<String,String> dataBlockMap = trjsonp.readJSONRequestData(dataBlock);
								Logger.log("dataBlockMap: " + dataBlockMap , "AccessFetchTransactions.java", "AccessFetchTransactions", null, Logger.INFO,groupId);
								
								resDataArray =  dataBlockMap.get("transactions") == null ? "" : dataBlockMap.get("transactions");
							}
						}
					}
					
				    accessData = new ArrayList<String>();
					accessData.add(groupId);		//0 strGroupId
					accessData.add(userId);			//1 userId
					accessData.add(""+insertResult);//2 insertResult
					accessData.add(res);			//3
					accessData.add(status);			//4
					accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = accessIntCntrl.updateAccessFetchTransactions(accessData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling ACCESSBANK_FETCHTRANSACTIONS accessData : " + accessData, "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_AccessApiIntegration.java", "ACCESSBANK_NAMEENQUIRY_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "ACCESSBANK_COUNTRYBANKS_Integrations", null, Logger.INFO,groupId);
		}		
		
		return resDataArray;
	}
	
	public HashMap<String, String> AccessTransactionStatusIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "ACCESSBANK_TRANSACTION_STATUS";
		String status 			= "F";
		String res 				= "";
		String resDataArray		= "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String tfpin			= exData.get(2) == null ? "" : exData.get(2);
		String aaRefNo			= exData.get(3) == null ? "" : exData.get(3);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			AccessApiIntegrationsController accessIntCntrl = new AccessApiIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", ocpApimSubscriptionKey="",appId= "",requestId = "";			
			
			try
			{
				propMap = accessIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in ACCESSBANK_TRANSACTION_STATUS getApiPropDetails()  ", "API_AccessApiIntegration.java","accessBankTxnStatusIntegration", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				appId					= propMap.get("appId") == null ? "" : propMap.get("appId");
				ocpApimSubscriptionKey	= propMap.get("OcpApimSubscriptionKey") == null ? "" : propMap.get("OcpApimSubscriptionKey");
			}
			else
			{
				Logger.log("ACCESSBANK_TRANSACTION_STATUS  Api  properties not found  for userId  :", "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.DEBUG, groupId);
			}
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getAccessToken  ", "API_Integrations.java", "ACCESSAPI_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Ocp-Apim-Subscription-Key", ocpApimSubscriptionKey);
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			RGUtil rgutil = new RGUtil();
			
			//requestId = groupId + "" +rgutil.generateOtp(6);
			requestId = (UUID.randomUUID().toString()).replaceAll("-", "");
			
			reqValueList.add(tfpin);	
			reqValueList.add(aaRefNo);	
			reqValueList.add(appId);	
			reqValueList.add(requestId);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("ACCESSBANK_TRANSACTION_STATUS getURl() :" + api.getApiUrl()+":", "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> accessData = new ArrayList<String>();

			accessData.add(groupId);				//0
			accessData.add(userId);					//1
			accessData.add(tfpin);					//2
			accessData.add(aaRefNo);				//3
			accessData.add(api.getRequestBody());	//4
			accessData.add(status);					//5
			accessData.add("-7");					//6
			accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = accessIntCntrl.insertAccessTransactionStatus(accessData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccessFetchTransactions()", "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					String txnReference="",txnStatus="";
					reqData.add(res);
					
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					respResult.put("successFlag", resultHM.get("success") == null ?  "" : resultHM.get("success").trim());
					respResult.put("message", resultHM.get("message") == null ?  "" : resultHM.get("message"));
					
					String resData =  resultHM.get("data");
					
					if(null != resData  && !"".equals(resData))
					{
						ArrayList<String> parseData = new ArrayList<String>();
						status = "S";
						
						parseData.add(resData);
						
						Map<String,String> parseResultHM = trjsonp.readJSONRequestData(parseData);	
						
						if (parseResultHM !=null && parseResultHM.size()>0)
						{
							txnReference 	= parseResultHM.get("reference") == null ?  "" : parseResultHM.get("reference").trim();
							txnStatus  		= parseResultHM.get("status") == null ?  "" : parseResultHM.get("status").trim();
							
							respResult.put("txnReference", txnReference);
							respResult.put("txnStatus", txnStatus);
						}
					}
					
					Logger.log("txnStatus :" + txnReference +""+txnStatus, "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.INFO,groupId);
					
				    accessData = new ArrayList<String>();
					accessData.add(groupId);		//0 strGroupId
					accessData.add(userId);			//1 userId
					accessData.add(""+insertResult);//2 insertResult
					accessData.add(res);			//3
					accessData.add(status);			//4
					accessData.add(txnStatus);		//5
					accessData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6 updatedUlId
	
					try
					{
						updateResult = accessIntCntrl.updateAccessTransactionStatus(accessData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateAccessTransactionStatus accessData : " + accessData, "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateAccessTransactionStatus updateResult :" + updateResult, "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_AccessApiIntegration.java", "accessBankTxnStatusIntegration", null, Logger.INFO,groupId);
		}		
		
		return respResult;
	}
}

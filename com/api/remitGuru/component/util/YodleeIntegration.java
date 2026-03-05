package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.YodleeIntegrationsController;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class YodleeIntegration {

	static String propApiName ="YODLEE_INTEGRATION";
	
	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	
	public String generateUserToken(String groupId,String userId,String achId)
	{
		
		String apiName			= "YODLEE_GENERATE_USERTOKEN_API";
		String status 			= "F";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		String token = "", accessTokenVal = "",issuedAt = "" , expiresIn = "";

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			YodleeIntegrationsController yodleeIntegrationCntrl = new YodleeIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",clientId="",secretId="",apiKey="",loginName="",apiVersion="";
			
			try
			{
				propMap = yodleeIntegrationCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in YODLEE_INTEGRATION_API at generateUserToken()  ", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				clientId				= propMap.get("clientId") == null ? "" : propMap.get("clientId");
				secretId				= propMap.get("secret") == null ? "" : propMap.get("secret");
				apiKey					= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				loginName				= propMap.get("loginName") == null ? "40769570371" : propMap.get("loginName");
				apiVersion				= propMap.get("apiVersion") == null ? "1.1" : propMap.get("apiVersion");
			}	
			else
			{
				Logger.log("Api  properties not found  for userId  :", "YodleeIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			String authorizationToken = "";
			try
			{
				authorizationToken = generateAuthToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting generateAuthToken ()  ", "YodleeIntegration.java","Yodlee_Verified_Accounts", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("authorizationToken :"+authorizationToken, "YodleeIntegration.java", "Yodlee_Verified_Accounts", null, Logger.INFO,groupId);

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authorizationToken);
			reqPropertyMap.put("apikey", apiKey);
			//reqPropertyMap.put("loginName", loginName);
			//reqPropertyMap.put("Api-Version", apiVersion);
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(clientId);
			reqValueList.add(secretId);
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("YODLEE_INTEGRATION_API getURl() :" + api.getApiUrl()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);
			
			
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);                            					  	//0
			exrateData.add(userId);  							 						//1						
			exrateData.add(achId);							     						//2
			exrateData.add(status);								 					 	//3
			exrateData.add(api.getRequestBody());										//4
			exrateData.add(api.getReqMethod());					 					 	//5		
			exrateData.add(api.getApiUrl());											//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			
			int insertResult	= -1;
			
			try
			{
				insertResult = yodleeIntegrationCntrl.insertGenTokenData(exrateData);//.
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertYodleeIntegrationApi()", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+achId+":"+insertResult, "YodleeIntegration.java", apiName, null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("YODLEE_INTEGRATION_API generate token api stopped : " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
				
				if(null!=res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
				
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						Logger.log("YODLEE_INTEGRATION_API parsedResponse : " + resultHM , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						token =  resultHM.get("token") == null ? "" : resultHM.get("token") ;
						
						if (null != token && !"".equals(token))
						{
							reqData = new ArrayList<String>();
							reqData.add(token);
							HashMap <String,String> pasedToken = new HashMap<String,String>();
							
							try
							{
								pasedToken = trjsonp.readJSONRequestData(reqData);	
							}
							catch(Throwable t)
							{
								Logger.log("Error in calling pasedToken parsing", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}
							
							if (null != pasedToken && pasedToken.size()>0)
							{
								accessTokenVal	=pasedToken.get("accessToken") == null ? "" : pasedToken.get("accessToken") ;
								issuedAt		=pasedToken.get("issuedAt") == null ? "" : pasedToken.get("issuedAt") ;
								expiresIn		=pasedToken.get("expiresIn") == null ? "" : pasedToken.get("expiresIn") ;
							}
							if (!"".equals(accessTokenVal))
							{
								status="S";
							}
						}
					}
					catch(Throwable t)
					{
							Logger.log("ERROR: YODLEE_INTEGRATION_API- in read response", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
		}
				
		int updateResult = -1;
		
		if(null != res && !"".equals(res))
		{	 
			exrateData = new ArrayList<String>();
			
			exrateData.add(groupId);        //0
			exrateData.add(userId);	        //1
			exrateData.add(""+insertResult);//2			
			exrateData.add(res);			//3
			exrateData.add(status);			//4
			exrateData.add(accessTokenVal);	//5
			exrateData.add(issuedAt);		//6
			exrateData.add(expiresIn);		//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
			
			try
			{
				updateResult = yodleeIntegrationCntrl.updateGenTokenData(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("YODLEE_INTEGRATION_API- Error while calling updateGenTokenData exrateData : " + exrateData, "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
		}
		Logger.log("updateResult :" + updateResult, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
	 }
	else
	{
	 Logger.log("YODLEE_INTEGRATION_API Integration is stopped due to issues " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
	}	
		
	Logger.log("YODLEE_INTEGRATION_API Integration response respResult : " + accessTokenVal, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		
	return accessTokenVal;
	
	}
	
	public HashMap<String,String> getVerifiedAccounts(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "YODLEE_VERIFY_ACCOUNTS_API";
		String status 				= "F";	
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String achId				= exData.get(2) == null ? "" : exData.get(2);	
		String providerAccountId 	= exData.get(3) == null ? "" : exData.get(3);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		String accountState = "",verifiedAccount="";
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			YodleeIntegrationsController yodleeIntegrationCntrl = new YodleeIntegrationsController();
	
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",apiKey="",loginName="",apiVersion="";
			
			try
			{
				propMap = yodleeIntegrationCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in YODLEE_INTEGRATION_API at generateUserToken()  ", "YodleeIntegration.java","Yodlee_Verified_Accounts", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey					= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				loginName				= propMap.get("loginName") == null ? "40769570371" : propMap.get("loginName");
				apiVersion				= propMap.get("apiVersion") == null ? "1.1" : propMap.get("apiVersion");
			}	
			else
			{
				Logger.log("GET_VERIFIED_ACCOUNTS_API  Api  properties not found  for userId  :", "YodleeIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			String authToken = "";//yodleeToken
			String authorizationToken = "";//gatewayToken
			
			
			//iciciAuthToken
			try
			{
				authorizationToken = generateAuthToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting generateAuthToken ()  ", "YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		
			if (null != authorizationToken && !"".equalsIgnoreCase(authorizationToken))
			{
				//YodleeAuthToken
				try
				{
					authToken = generateUserToken(groupId,userId,achId);				
				}
				catch (Throwable t) 
				{
					Logger.log(apiName+"4003 Error getting authToken ()  ", "YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
				}
				Logger.log("authorizationToken :"+authToken, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			}
			
	
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("apikey", apiKey);
			reqPropertyMap.put("Authorization", "Bearer "+authorizationToken);
			reqPropertyMap.put("token", authToken);
			//reqPropertyMap.put("Api-Version", apiVersion);
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(providerAccountId);
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("GET_VERIFIED_ACCOUNTS_API getURl() :" + api.getApiUrl()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);
	
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);
			
			
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();
	
			exrateData.add(groupId);                            					  	//0
			exrateData.add(userId);  							 						//1						
			exrateData.add(achId);							     						//2
			exrateData.add(status);								 					 	//3
			exrateData.add(api.getRequestBody());										//4
			exrateData.add(api.getReqMethod());					 					 	//5		
			exrateData.add(api.getApiUrl());											//6
			exrateData.add(providerAccountId);											//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			
			int insertResult	= -1;
			
			try
			{
				insertResult = yodleeIntegrationCntrl.insertGetVerifiedAccounts(exrateData);//.
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertGetVerifiedAccounts()", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+achId+":"+insertResult, "YodleeIntegration.java", apiName, null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("GET_VERIFIED_ACCOUNTS_API api stopped : " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
				
				if(null!=res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
						
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						
						Logger.log("GET_VERIFIED_ACCOUNTS_API parsedResponse : " + resultHM , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						accountState 	=  resultHM.get("state") == null ? "" : resultHM.get("state") ;
						verifiedAccount =  resultHM.get("verifiedAccount") == null ? "" : resultHM.get("verifiedAccount") ;
	
						if ("COMPLETED".equalsIgnoreCase(accountState))
						{
							status="S";
						}
					}
					catch(Throwable t)
					{
							Logger.log("ERROR: GET_VERIFIED_ACCOUNTS_API- in read response", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					respResult.put("verifiedAccount", verifiedAccount);
					respResult.put("accountState", accountState);
					respResult.put("status", status);
				}
			}
				
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{	 
				exrateData = new ArrayList<String>();
				
				exrateData.add(groupId);        											//0
				exrateData.add(userId);	        											//1
				exrateData.add(""+insertResult);											//2			
				exrateData.add(res);														//3
				exrateData.add(status);														//4
				exrateData.add(accountState);												//5
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//6
				
				try
				{
					updateResult = yodleeIntegrationCntrl.updateGetVerifiedAccounts(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log("GET_VERIFIED_ACCOUNTS_API- Error while calling updateGenTokenData exrateData : " + exrateData, "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		}
		else
		{
			Logger.log("GET_VERIFIED_ACCOUNTS_API Integration is stopped due to issues " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
			
		Logger.log("GET_VERIFIED_ACCOUNTS_API Integration FINAL response : " + respResult, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
		return respResult;	
	 }


	public HashMap<String,String> getAccountDetails(ArrayList <String> exData)
		{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "YODLEE_GET_ACCOUNT_DETAILS_API";
		String status 				= "F";	
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String achId				= exData.get(2) == null ? "" : exData.get(2);	
		String accountId 			= exData.get(3) == null ? "" : exData.get(3);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		String accountStatus = "";
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			YodleeIntegrationsController yodleeIntegrationCntrl = new YodleeIntegrationsController();
	
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",apiKey="",loginName="",apiVersion="";
			
			try
			{
				propMap = yodleeIntegrationCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in YODLEE_GET_ACCOUNT_DETAILS_API ()  ", "YodleeIntegration.java","Yodlee_Account_Dtls", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey					= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				loginName				= propMap.get("loginName") == null ? "40769570371" : propMap.get("loginName");
				apiVersion				= propMap.get("apiVersion") == null ? "1.1" : propMap.get("apiVersion");
			}	
			else
			{
				Logger.log("YODLEE_GET_ACCOUNT_DETAILS_API  Api  properties not found  for userId  :", "YodleeIntegration.java", "Yodlee_Account_Dtls", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			String authToken = "";//yodleeToken
			String authorizationToken = "";//gatewayToken
			
			
			//iciciAuthToken
			try
			{
				authorizationToken = generateAuthToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting generateAuthToken ()  ", "YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		
			if (null != authorizationToken && !"".equalsIgnoreCase(authorizationToken))
			{
				//YodleeAuthToken
				try
				{
					authToken = generateUserToken(groupId,userId,achId);				
				}
				catch (Throwable t) 
				{
					Logger.log(apiName+"4003 Error getting authToken ()  ", "YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
				}
				Logger.log("authorizationToken :"+authToken, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			}
	
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("apikey", apiKey);
			reqPropertyMap.put("Authorization", "Bearer "+authorizationToken);
			reqPropertyMap.put("token", authToken);
			//reqPropertyMap.put("Api-Version", apiVersion);
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(accountId);
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("YODLEE_GET_ACCOUNT_DETAILS_API getURl() :" + api.getApiUrl()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);
	
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);
			
			
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();
	
			exrateData.add(groupId);                            					  	//0
			exrateData.add(userId);  							 						//1						
			exrateData.add(achId);							     						//2
			exrateData.add(status);								 					 	//3
			exrateData.add(api.getRequestBody());										//4
			exrateData.add(api.getReqMethod());					 					 	//5		
			exrateData.add(api.getApiUrl());											//6
			exrateData.add(accountId);											        //7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			
			int insertResult	= -1;
			
			try
			{
				insertResult = yodleeIntegrationCntrl.insertGetAccountDetails(exrateData);//.
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertYodleeIntegrationApi()", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+achId+":"+insertResult, "YodleeIntegration.java", apiName, null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("YODLEE_GET_ACCOUNT_DETAILS_API generate token api stopped : " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
				
				if(null!=res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					String account="",accountName="",bankTransferCode="",availableBalance="",balenceAmount="",routingNumber="";
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
						
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						Logger.log("YODLEE_GET_ACCOUNT_DETAILS_API parsedResponse : " + resultHM , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						account =  resultHM.get("account") == null ? "" : resultHM.get("account") ;
						
						if (null != account && !"".equals(account))
						{
							try 
							{
								JSONArray ary = new JSONArray(account);
														
								for (int i = 0; i < 1; i++) 
								{
									JSONObject jsonobject = ary.getJSONObject(i);
									
									accountStatus			= jsonobject.getString("accountStatus");
									
									if(jsonobject.has("accountName"))
									{
										accountName			= jsonobject.getString("accountName");
									}
									
									if(jsonobject.has("availableBalance"))
									{
										availableBalance =jsonobject.getJSONObject("availableBalance").toString();
									}
									
									if(jsonobject.has("bankTransferCode"))
									{
										bankTransferCode =jsonobject.getJSONArray("bankTransferCode").toString();
									}
								}
								
								Logger.log("Parsed Response (account) : " + accountStatus+","+availableBalance+","+bankTransferCode , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
	
								//parse availableBalance
								ArrayList balenceReq = new ArrayList();
								HashMap<String,String> resultHMBalence = new HashMap<>();	
	
								if (null !=availableBalance && !"".equalsIgnoreCase(availableBalance))
								{
									balenceReq.add(availableBalance);
									
									try
									{
										resultHMBalence = trjsonp.readJSONRequestData(balenceReq);	
									}
									catch(Throwable t)
									{	
										Logger.log( "Error in readJSONRequestData ", "API_Account.java","AccountEP", t, Logger.CRITICAL,groupId);
									}
								
									if (null != resultHMBalence && resultHMBalence.size()>0) 
									{
										balenceAmount 	=  resultHMBalence.get("amount") == null ? "" : resultHMBalence.get("amount") ;
									}
									Logger.log("Parsed Response (balenceAmount) : " + balenceAmount , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
	
								}
								
								//parse bankTransferCode to get routing number
								if (null != bankTransferCode && !"".equals(bankTransferCode))
								{
									try 
									{
										JSONArray ary1 = new JSONArray(bankTransferCode);
										for (int j = 0; j < ary1.length(); j++) 
										{
											JSONObject jsonobject1 = ary1.getJSONObject(j);
											String id				= jsonobject1.getString("id");
											String type				= jsonobject1.getString("type");
										
											if ("ROUTING_NUMBER".equalsIgnoreCase(type))
											{
												routingNumber = id;
												break;
											}
										}
									} 
									catch (JSONException t) 
									{
											Logger.log("Error while calling parse callback", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
									}	
								}
							} 
							catch (JSONException t) 
							{
								Logger.log("Error while calling parseTUResponse debitParty", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}
							
							if (!"".equals(accountStatus))
							{
								status= "S";
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: YODLEE_GET_ACCOUNT_DETAILS_API- in read response", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					respResult.put("status", status);
					respResult.put("accountStatus", accountStatus);
					respResult.put("accountName", accountName);
					respResult.put("response", account);
					respResult.put("balenceAmount", balenceAmount);
					respResult.put("routingNumber", routingNumber);
				}
			}
				
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{	 
				exrateData = new ArrayList<String>();
				
				exrateData.add(groupId);        											//0
				exrateData.add(userId);	        											//1
				exrateData.add(""+insertResult);											//2			
				exrateData.add(res);														//3
				exrateData.add(status);														//4
				exrateData.add(accountStatus);												//5
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//6
				
				try
				{
					updateResult = yodleeIntegrationCntrl.updateGetAccountDetails(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log("YODLEE_GET_ACCOUNT_DETAILS_API- Error while calling updateGenTokenData exrateData : " + exrateData, "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		}
		else
		{
			Logger.log("YODLEE_GET_ACCOUNT_DETAILS_API Integration is stopped due to issues " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
			
		Logger.log("YODLEE_GET_ACCOUNT_DETAILS_API Integration response respResult : " + respResult, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
		return respResult;	
	}

	public HashMap<String,String> YodleeProviderIdsIntegration(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "YODLEE_PROVIDER_IDS";
		String status 				= "F";	
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String achId				= exData.get(2) == null ? "" : exData.get(2);	
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			YodleeIntegrationsController yodleeIntegrationCntrl = new YodleeIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",configName="",apiKey="",loginName="",apiVersion="",skip="",top="";
			
			try
			{
				propMap = yodleeIntegrationCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails():  "+apiName ,"YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				configName 				= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey					= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
				loginName				= propMap.get("loginName") == null ? "40769570371" : propMap.get("loginName");
				apiVersion				= propMap.get("apiVersion") == null ? "1.1" : propMap.get("apiVersion");
				skip					= propMap.get("skip") == null ? "5000" : propMap.get("skip");
				top						= propMap.get("top") == null ? "500" : propMap.get("top");

			}	
			else
			{
				Logger.log(apiName+" Api  properties not found  for userId  :", "YodleeIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			String authToken = "";//yodleeToken
			String authorizationToken = "";//gatewayToken
			
			
			//iciciAuthToken
			try
			{
				authorizationToken = generateAuthToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting generateAuthToken ()  ", "YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		
			if (null != authorizationToken && !"".equalsIgnoreCase(authorizationToken))
			{
				//YodleeAuthToken
				try
				{
					authToken = generateUserToken(groupId,userId,achId);				
				}
				catch (Throwable t) 
				{
					Logger.log(apiName+"4003 Error getting authToken ()  ", "YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
				}
				Logger.log("authorizationToken :"+authToken, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("apikey", apiKey);
			reqPropertyMap.put("Authorization", "Bearer "+authorizationToken);
			reqPropertyMap.put("token", authToken);
			//reqPropertyMap.put("Api-Version", apiVersion);
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(skip);
			reqValueList.add(top);
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);

			Logger.log(apiName+" getIntegrationDetails() :" + api.toString()+":", "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);
			
			
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);                            					  	//0
			exrateData.add(userId);  							 						//1						
			exrateData.add(achId);							     						//2
			exrateData.add(status);								 					 	//3
			exrateData.add(api.getRequestBody());										//4
			exrateData.add(api.getReqMethod());					 					 	//5		
			exrateData.add(api.getApiUrl());											//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			
			int insertResult	= -1;
			
			try
			{
				insertResult = yodleeIntegrationCntrl.insertYodProviderIdIntDtls(exrateData);//.
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertYodleeIntegrationApi()", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult :"+achId+":"+insertResult, "YodleeIntegration.java", apiName, null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log(apiName+" execute Api is stopped : " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				Logger.log("Response :" + res, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
				
				if(null!=res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					String provider = "";
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
						
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						
						Logger.log(" parsedResponse : " + resultHM , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);							
						
						provider =  resultHM.get("provider") == null ? "" : resultHM.get("provider") ;
						
						if (null != provider && !"".equals(provider))
						{ 
							status= "S";
						}
					}
					catch(Throwable t)
					{
						Logger.log(apiName+ "ERROR in read response", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					respResult.put("status", status);
					respResult.put("response", provider);
				}
			}
				
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{	 
				exrateData = new ArrayList<String>();
				
				exrateData.add(groupId);        											//0
				exrateData.add(userId);	        											//1
				exrateData.add(""+insertResult);											//2			
				exrateData.add(res);														//3
				exrateData.add(status);														//4
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));	//5
				
				try
				{
					updateResult = yodleeIntegrationCntrl.updateYodProviderIdIntDtls(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log(apiName+" Error while calling update response: " + exrateData, "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("Update Result :" + updateResult, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		}
		else
		{
			Logger.log(apiName+ "Integration is stopped due to issues " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
			
		Logger.log("Final Integration Response : " + respResult, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
		return respResult;	
	}
	
	public String generateAuthToken(String groupId)
	{
		String apiName			= "GENERATE_AUTHTOKEN_API";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		String authTokenStatus = "", accessTokenVal = "",issuedAt ="" , expiresIn ="",tokenType="";

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			YodleeIntegrationsController yodleeIntegrationCntrl = new YodleeIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",clientKey="",secretkey="",grantType="";
			
			try
			{
				propMap = yodleeIntegrationCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getApiPropDetails ", "YodleeIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				clientKey				= propMap.get("authClientKey") == null ? "" : propMap.get("authClientKey");
				secretkey				= propMap.get("authSecretKey") == null ? "" : propMap.get("authSecretKey");
				grantType				= propMap.get("grantType") == null ? "client_credentials" : propMap.get("grantType");
			}	
			else
			{
				Logger.log(apiName+" Api  properties not found:", "YodleeIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			/*
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = clientKey+":" +secretkey;
			String basicAuth = new String(base64.encodeString(userCredentials));
			*/
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			//reqPropertyMap.put("grant_type", grantType);
			//reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(grantType);
			reqValueList.add(clientKey);
			reqValueList.add(secretkey);
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getURl() :" + api.getApiUrl()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "YodleeIntegration.java", apiName, null, Logger.CONF,groupId);
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log(apiName+" api stopped : " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
			
			if(null!=res && !"".equals(res)) 
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				try
				{
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("YODLEE_INTEGRATION_API parsedResponse : " + resultHM , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					authTokenStatus =  resultHM.get("status") == null ? "" : resultHM.get("status") ;
					
					if ("Approved".equalsIgnoreCase(authTokenStatus))
					{
						accessTokenVal 	=  resultHM.get("access_token") == null ? "" : resultHM.get("access_token") ;
						expiresIn 		=  resultHM.get("expires_in") == null ? "" : resultHM.get("expires_in") ;
						issuedAt 		=  resultHM.get("issued_at") == null ? "" : resultHM.get("issued_at") ;
						tokenType 		=  resultHM.get("token_type") == null ? "" : resultHM.get("token_type") ;
					}
					
				}
				catch(Throwable t)
				{
						Logger.log("ERROR: "+apiName+" in read response", "YodleeIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
				
		Logger.log("authTokenStatus :"+authTokenStatus+",accessTokenVal"+accessTokenVal,"YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
	 }
	else
	{
		Logger.log("Integration is stopped due to issues " + api.toString() , "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
	}	
		
	Logger.log("Integration final response: " + accessTokenVal, "YodleeIntegration.java", apiName, null, Logger.INFO,groupId);
		
	return accessTokenVal;
	
	}
}

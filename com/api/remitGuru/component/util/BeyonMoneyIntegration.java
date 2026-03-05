package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.web.controller.BeyonMoneyIntegrationController;

public class BeyonMoneyIntegration 
{
	static String propApiName ="BEYON_MONEY_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	BeyonMoneyIntegrationController mgCnt =new BeyonMoneyIntegrationController();

	public HashMap<String, String> beyonMoneyUpdateProfile(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "BEYON_MONEY_UPDATE_PROFILE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String firstName  			= exData.get(2) == null ? "" : exData.get(2);
		String middleName			= exData.get(3) == null ? "" : exData.get(3);
		String lastName  			= exData.get(4) == null ? "" : exData.get(4);
		String address				= exData.get(5) == null ? "" : exData.get(5);
		String zip					= exData.get(6) == null ? "" : exData.get(6);
		String mobilePhoneCode		= exData.get(7) == null ? "" : exData.get(7);
		String mobileNo				= exData.get(8) == null ? "" : exData.get(8);
		String countryIsoCode		= exData.get(9) == null ? "" : exData.get(9);
		String state				= exData.get(10) == null ? "" : exData.get(10);
		String city					= exData.get(11) == null ? "" : exData.get(11);
		String emailId				= exData.get(12) == null ? "" : exData.get(12);
		String dateOfBirth			= exData.get(13) == null ? "" : exData.get(13);
		String loginId				= exData.get(14) == null ? "" : exData.get(14);
		String idExpiryDate			= exData.get(15) == null ? "" : exData.get(15);
		String nationality			= exData.get(16) == null ? "" : exData.get(16);
		String occupation			= exData.get(17) == null ? "" : exData.get(17);
		String senderStatus			= exData.get(18) == null ? "" : exData.get(18);
		String requestId			= exData.get(19) == null ? "" : exData.get(19);
		String sessionId			= exData.get(20) == null ? "" : exData.get(20);
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", clientId="", errorCode="",responseId="",respMessage="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "BeyonMoneyIntegration.java","BeyonMoneyIntegration", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				clientId				= propMap.get("clientId") == null ? "FABLE" : propMap.get("clientId");
			}
			else
			{
				Logger.log("BeyonMoneyUpdateProfile  Api  properties not found  for userId  :", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(requestId);				//0 requestId
			reqValueList.add(clientId);					//1
			reqValueList.add(sessionId);				//2 sessionId
			reqValueList.add(userId);					//3 Unique FABLE user id
			reqValueList.add(firstName);				//4
			reqValueList.add(middleName);				//5
			reqValueList.add(lastName);					//6	
			reqValueList.add(address);					//7 buildingName- need to discuss
			reqValueList.add(address);					//8 flat-need to discuss
			reqValueList.add(address);					//9 street -need to discuss
			reqValueList.add(zip);						//10
			reqValueList.add(mobilePhoneCode);			//11
			reqValueList.add(mobileNo);					//12
			reqValueList.add(countryIsoCode);			//13
			reqValueList.add(state);					//14
			reqValueList.add(city);						//15
			reqValueList.add(emailId);					//16	
			reqValueList.add(dateOfBirth);				//17
			reqValueList.add(loginId);					//18
			reqValueList.add(idExpiryDate);				//19
			reqValueList.add(nationality);				//20
			reqValueList.add(occupation);				//21
			reqValueList.add(senderStatus);				//22

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("BeyonMoneyUpdateProfile getURl() :" + api.getApiUrl()+":", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.CONF,groupId);
			
			Logger.log("BeyonMoneyUpdateProfile- getRequestBody() :" + api.getRequestBody()+":", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(loginId);//2	
			exrateData.add(api.getRequestBody());	//3
			exrateData.add(status);	//4				
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 
			exrateData.add(api.getReqMethod());//6			
			exrateData.add(api.getApiUrl());//7
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertBeyonMoneyUpdateSender(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertBeyonMoneyUpdateSender- Error in calling insertBeyonMoneyUpdateSender()", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertBeyonMoneyUpdateSender- "+userId+",insertResult:"+insertResult, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("BeyonMoneyUpdateProfile- Daemon is stopped : " + api.toString() , "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log("BeyonMoneyRateResponse- Error in read Error Response", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", t, Logger.CRITICAL, groupId);
					}
					Logger.log("BeyonMoneyRate parsedResponse : " + resultHM , "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);	
					
					responseId 			= resultHM.get("responseId") == null ? "" : resultHM.get("responseId");
					respMessage 		= resultHM.get("message") == null ? "" : resultHM.get("message");
					errorCode 			= resultHM.get("code") == null ? "" : resultHM.get("code");

					if (responseId !=null && !"".equalsIgnoreCase(responseId))
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("respMessage", respMessage);
					respResult.put("errorCode", errorCode);
					respResult.put("responseId", responseId);
				}
				else
				{
					Logger.log("BeyonMoneyUpdateProfile API Response Blank: " + res, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2
					exrateData.add(res);				//3
					exrateData.add(status);				//4
					exrateData.add(responseId);			//5
					exrateData.add(respMessage);		//6
					exrateData.add(errorCode);			//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = mgCnt.updateBeyonMoneyUpdateSender(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateBeyonMoneyUpdateSender- Error while calling updateBeyonMoneyUpdateProfile exrateData : " + exrateData, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("BeyonMoneyUpdateProfile Integration is stopped due to issues " + api.toString() , "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
		}	
		
		Logger.log("BeyonMoneyUpdateProfile Integration final feeResponse : " + respResult, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
		
		return respResult;
	}
	public HashMap<String, String> beyonMoneyAuthToken(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "BEYON_MONEY_UPDATE_PROFILE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String username  			= exData.get(2) == null ? "" : exData.get(2);
		String password				= exData.get(3) == null ? "" : exData.get(3);
		String grant_type  			= exData.get(4) == null ? "" : exData.get(4);
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", clientId="", errorCode="",responseId="",respMessage="",clientSecret="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "BeyonMoneyIntegration.java","BeyonMoneyIntegration", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				clientId				= propMap.get("client_id") == null ? "FABLE" : propMap.get("client_id");
				clientSecret				= propMap.get("client_secret") == null ? "FABLE" : propMap.get("client_secret");
			}
			else
			{
				Logger.log("BeyonMoneyAuthToken  Api  properties not found  for userId  :", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = clientId + ":" + clientSecret;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization",basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0 requestId
			reqValueList.add(password);					//1
			reqValueList.add(grant_type);				//2 sessionId
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("BeyonMoneyIntegration getURl() :" + api.getApiUrl()+":", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.CONF,groupId);
			
			Logger.log("BeyonMoneyIntegration- getRequestBody() :" + api.getRequestBody()+":", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(api.getRequestBody());	//2
			exrateData.add(status);	//3		
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //4
			exrateData.add(api.getReqMethod());//5			
			exrateData.add(api.getApiUrl());//6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertBeyonMoneyAuthToken(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertBeyonMoneyAuthToken- Error in calling insertBeyonMoneyAuthToken()", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertBeyonMoneyAuthToken- "+userId+",insertResult:"+insertResult, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("BeyonMoneyAuthToken- Daemon is stopped : " + api.toString() , "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log("BeyonMoneyTokenResponse- Error in read Error Response", "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", t, Logger.CRITICAL, groupId);
					}
					Logger.log("BeyonMoneyToken parsedResponse : " + resultHM , "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);	
					
					responseId 			= resultHM.get("responseId") == null ? "" : resultHM.get("responseId");
					respMessage 		= resultHM.get("message") == null ? "" : resultHM.get("message");
					errorCode 			= resultHM.get("code") == null ? "" : resultHM.get("code");

					if (responseId !=null && !"".equalsIgnoreCase(responseId))
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("respMessage", respMessage);
					respResult.put("errorCode", errorCode);
					respResult.put("responseId", responseId);
				}
				else
				{
					Logger.log("BeyonMoneyAuthToken API Response Blank: " + res, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2
					exrateData.add(res);				//3
					exrateData.add(status);				//4
					exrateData.add(responseId);			//5
					exrateData.add(respMessage);		//6
					exrateData.add(errorCode);			//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = mgCnt.updateBeyonMoneyAuthToken(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateBeyonMoneyAuthToken- Error while calling updateBeyonMoneyAuthToken exrateData : " + exrateData, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("BeyonMoneyAuthToken Integration is stopped due to issues " + api.toString() , "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
		}	
		
		Logger.log("BeyonMoneyAuthToken Integration final feeResponse : " + respResult, "BeyonMoneyIntegration.java", "BeyonMoneyIntegration", null, Logger.INFO,groupId);
		
		return respResult;
	
	}
	
}

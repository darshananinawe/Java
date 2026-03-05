package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.web.controller.IPQSIntegrationController;
import com.api.remitGuru.web.controller.IPQSIntegrationController;
import com.api.remitGuru.web.controller.IPQSIntegrationController;



public class IPQSIntegration 
{
	static String propApiName ="IPQS_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	
	IPQSIntegrationController ipCnt =new IPQSIntegrationController();
	
	
	public HashMap<String, String> IPQSPhoneNumberValidation(ArrayList <String> exData) 
	{

		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "IPQS_PHONE_NUMBER_VALIDATION";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String mobile 				= exData.get(2) == null ? "" : exData.get(2).toString();

		String respMessage="",responseCode="",res=""; 	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",apiKey="";
			String errorCode="",errorMsg="";
			String fraud_score="",risky="",line_type="",user_activity="";
			
			try
			{
				propMap = ipCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "IPQSIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 					= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
			}
			else
			{
				Logger.log("IPQSPhoneNumberValidation  Api  properties not found  for userId  :", "IPQSIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(apiKey);        	 // 0
			reqValueList.add(mobile);         // 1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("IPQSPhoneNumberValidation getURl() :" + api.getApiUrl()+":", "IPQSIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log("IPQSPhoneNumberValidation- getRequestBody() :" + api.getRequestBody()+":", "IPQSIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(mobile); //2 				
			exrateData.add(api.getRequestBody());//3
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //4
			exrateData.add(api.getReqMethod());//5
			exrateData.add(api.getApiUrl());//6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = ipCnt.insertIPQSPhoneNumberValidation(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("IPQSPhoneNumberValidation- Error in calling insertIPQSPhoneNumberValidation()", "IPQSIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("IPQSPhoneNumberValidation- "+userId+",insertResult:"+insertResult, "IPQSIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("IPQSPhoneNumberValidation- Daemon is stopped : " + api.toString() , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						
						Logger.log(" parsedResponse : " + resultHM , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);							

						responseCode		 	= resultHM.get("success") == null ? "" : resultHM.get("success");
						fraud_score  			=  resultHM.get("fraud_score") == null ? "" : resultHM.get("fraud_score") ;
						risky		 			= resultHM.get("risky") == null ? "" : resultHM.get("risky");
						line_type 			 	= resultHM.get("line_type") == null ? "" : resultHM.get("line_type");
						user_activity 	   		=  resultHM.get("user_activity") == null ? "" : resultHM.get("user_activity") ;

						if (null != responseCode && !"".equals(responseCode)  && "True".equalsIgnoreCase(responseCode) )
						{ 
							apiStatus= "S";
							respMessage 			= resultHM.get("message") == null ? "" : resultHM.get("message");
						}
						
						if ("false".equalsIgnoreCase(responseCode) || "0".equalsIgnoreCase(fraud_score) )
						{ 
							errorCode = responseCode;
							errorMsg  = resultHM.get("message") == null ? "" : resultHM.get("message");
						}
						
						Logger.log("Parsed Response: fraud_score " + fraud_score + " risky : " +risky +" line_type "+line_type + "user_activity "+user_activity, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);	
						
					}
					catch(Throwable t)
					{
						Logger.log("IPQSPhoneNumberValidation Response- Error in read Error Response", "IPQSIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("IPQSPhoneNumberValidation parsedResponse : " + resultHM , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);	

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("fraud_score", fraud_score);
					respResult.put("risky", risky);
					respResult.put("line_type", line_type);
					respResult.put("user_activity", user_activity);
					respResult.put("responseCode", responseCode);
					respResult.put("message", respMessage);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("IPQSPhoneNumberValidation API Response Blank: " + res, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(apiStatus);			//4
					exrateData.add(responseCode);	//5
					exrateData.add(respMessage);		//6
					exrateData.add(fraud_score);			//7
					exrateData.add(risky);			//8		
					exrateData.add(line_type);//9
					exrateData.add(user_activity);//10
					exrateData.add(errorCode);		//11
					exrateData.add(errorMsg);		//12
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//13
					
					try
					{
						updateResult = ipCnt.updateIPQSPhoneNumberValidation(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("IPQSPhoneNumberValidation- Error while calling updateIPQSPhoneNumberValidation exrateData : " + exrateData, "IPQSIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("IPQSPhoneNumberValidation Integration is stopped due to issues " + api.toString() , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("IPQSPhoneNumberValidation Integration final feeResponse : " + respResult, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> IPQSEmailVerification(ArrayList <String> exData) 
	{


		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "IPQS_EMAIL_VERIFICATION";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String email 				= exData.get(2) == null ? "" : exData.get(2).toString();

		String respMessage="",responseCode="",res=""; 	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",apiKey="";
			String errorCode="",errorMsg="";
			String fraud_score="",valid="",human="",user_activity="",first_seen="";
			
			try
			{
				propMap = ipCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "IPQSIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				apiKey 					= propMap.get("apiKey") == null ? "" : propMap.get("apiKey");
			}
			else
			{
				Logger.log("IPQSEmailVerification  Api  properties not found  for userId  :", "IPQSIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(apiKey);        	 // 0
			reqValueList.add(email);         // 1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("IPQSEmailVerification getURl() :" + api.getApiUrl()+":", "IPQSIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log("IPQSEmailVerification- getRequestBody() :" + api.getRequestBody()+":", "IPQSIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(email); //2 				
			exrateData.add(api.getRequestBody());//3
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //4
			exrateData.add(api.getReqMethod());//5
			exrateData.add(api.getApiUrl());//6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = ipCnt.insertIPQSEmailVerification(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("IPQSEmailVerification- Error in calling insertIPQSEmailVerification()", "IPQSIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("IPQSEmailVerification- "+userId+",insertResult:"+insertResult, "IPQSIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("IPQSEmailVerification- Daemon is stopped : " + api.toString() , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						
						Logger.log(" parsedResponse : " + resultHM , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);							

						responseCode		 	= resultHM.get("success") == null ? "" : resultHM.get("success");
						valid		 			= resultHM.get("valid") == null ? "" : resultHM.get("valid");
						fraud_score  			=  resultHM.get("fraud_score") == null ? "" : resultHM.get("fraud_score") ;
						user_activity 	   		=  resultHM.get("user_activity") == null ? "" : resultHM.get("user_activity") ;
						first_seen 			 	= resultHM.get("first_seen") == null ? "" : resultHM.get("first_seen");

						if (null != responseCode && !"".equals(responseCode)  && "True".equalsIgnoreCase(responseCode) )
						{ 
							apiStatus= "S";
							respMessage 			= resultHM.get("message") == null ? "" : resultHM.get("message");
						}
						
						if ("false".equalsIgnoreCase(responseCode) || "0".equalsIgnoreCase(fraud_score) )
						{ 
							errorCode = responseCode;
							errorMsg  = resultHM.get("message") == null ? "" : resultHM.get("message");
						}
						
						//parse first_seen
						ArrayList fSeenReq = new ArrayList();
						HashMap<String,String> resultHMfSeen = new HashMap<>();	

						if (null !=first_seen && !"".equalsIgnoreCase(first_seen))
						{
							fSeenReq.add(first_seen);
							
							try
							{
								resultHMfSeen = trjsonp.readJSONRequestData(fSeenReq);	
							}
							catch(Throwable t)
							{	
								Logger.log( "Error in readJSONRequestData ", "IPQSIntegration.java",apiName, t, Logger.CRITICAL,groupId);
							}
							
							if (null != resultHMfSeen && resultHMfSeen.size()>0) 
							{
								human =  resultHMfSeen.get("human") == null ? "" : resultHMfSeen.get("human") ;
							}
							
							Logger.log("Parsed Response (first_seen) : " + first_seen , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);	
						}
						
						
						Logger.log("Parsed Response: fraud_score " + fraud_score + " valid : " +valid +" human "+human + "user_activity "+user_activity, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);	
						
					}
					catch(Throwable t)
					{
						Logger.log("IPQSEmailVerification Response- Error in read Error Response", "IPQSIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("IPQSEmailVerification parsedResponse : " + resultHM , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);	

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("valid", valid);
					respResult.put("fraud_score", fraud_score);
					respResult.put("user_activity", user_activity);
					respResult.put("human", human);
					respResult.put("responseCode", responseCode);
					respResult.put("message", respMessage);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("IPQSEmailVerification API Response Blank: " + res, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(apiStatus);		//4
					exrateData.add(responseCode);	//5
					exrateData.add(respMessage);	//6
					exrateData.add(valid);			//7
					exrateData.add(fraud_score);	//8		
					exrateData.add(user_activity); //9
					exrateData.add(human);			//10
					exrateData.add(errorCode);		//11
					exrateData.add(errorMsg);		//12
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//13
					
					try
					{
						updateResult = ipCnt.updateIPQSEmailVerification(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("IPQSEmailVerification- Error while calling updateIPQSEmailVerification exrateData : " + exrateData, "IPQSIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("IPQSEmailVerification Integration is stopped due to issues " + api.toString() , "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("IPQSEmailVerification Integration final feeResponse : " + respResult, "IPQSIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
		
	}
	
}

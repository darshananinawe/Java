package com.api.remitGuru.component.util;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.AUBankIntegrationGenerateOTPRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationNTBRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.AUBankSinglepayoutReqDTO;
import com.api.remitGuru.webapi.entity.RazorpayIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.BranchLocatorRequestDTO;


public class AUBankIntegration 
{
	static String token = "token";
	static String readTimedOut = "readTimeOut";
	static String connectionTimedOut = "connectionTimeOut";
	static String apiBaseUrl = "baseUrl";
		
	private String getPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			IntegrationsController intCntrl = new IntegrationsController();
		
			HashMap<String,String> propMap = intCntrl.getApiPropDetails(groupId,"GET_ACCESS_TOKEN");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails for getting propName :" + propName ,"AUBankIntegration.java", "AUBankIntegration", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}

	public Map<String, String> getAccessToken(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "GET_ACCESS_TOKEN", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", grantType = "", expires_in = "";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Map<String, String> respResult = new HashMap<String, String>();
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			api.setPostQueryParamFlag(false);
	
			try
			{
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
				userName 			= getPropVal(requestDto.getGroupId(),"userName");
				password 			= getPropVal(requestDto.getGroupId(),"password");
				grantType 			= getPropVal(requestDto.getGroupId(),"grantType");
			}
			catch (Throwable t) 
			{
				Logger.log("Error while getting prop values : ", "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n grantType : " + grantType,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl),grantType));
			
			String userCredentials = userName + ":" + password;
			
			Base64Coder base64 = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "AUBankIntegrationk.java", "AUBankIntegration_"+apiname, null, Logger.CONF,requestDto.getGroupId());
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				
			int insertResult = -1;
			
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(apiname);					//2 apiName

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.deleteAccessTokenData(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling deleteAccessTokenData tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			insertResult = -1;
			
			insData = new ArrayList<String>();
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getApiUrl());			//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
//			if(insertResult > 0)
//			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
//			}
			
			Logger.log("res :" + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			if(!"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);						
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
										
					if(res.contains("access_token"))
					{		
						status = "S";
						String access_token = resultHM.get("access_token") == null ? "" :resultHM.get("access_token");				
						expires_in = resultHM.get("expires_in") == null ? "" :resultHM.get("expires_in");
						
						respResult.put("access_token", access_token);
						respResult.put("expires_in", expires_in);
					}
					else
					{
						String error = resultHM.get("Error") == null ? "" :resultHM.get("Error");
						respResult.put("error", error);
					}	
				}
				catch(Throwable t)
				{
					Logger.log("Error in parsing response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respResult.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add((String)respResult.get("access_token") == null ? "" : (String)respResult.get("access_token"));	//8 access_token			
					insData.add(expires_in);		//9 expires_in	
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustomerId());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}			
		}		

		Logger.log("respResult :" + respResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());			
		
		return respResult;
	}
	
	public Map<String, String> holdMarking(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "HOLD_MARKING", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setHoldNarrative((propMap.get("HoldNarrative") == null ? "" : propMap.get("HoldNarrative")).trim());
					requestDto.setEarMarkType((propMap.get("EarMarkType") == null ? "" : propMap.get("EarMarkType")).trim());
					requestDto.setOriginatingChannel((propMap.get("OriginatingChannel") == null ? "" : propMap.get("OriginatingChannel")).trim());
					requestDto.setReasonForEarMark((propMap.get("ReasonForEarMark") == null ? "" : propMap.get("ReasonForEarMark")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}			
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getIPOreferenceNo() == null ? "" : requestDto.getIPOreferenceNo());	 //ReferenceNumber	
			reqValueList.add(requestDto.getTransactionBranch() == null ? "" : requestDto.getTransactionBranch());		
			reqValueList.add(requestDto.getIPOreferenceNo() == null ? "" : requestDto.getIPOreferenceNo());	 //request Id	
			reqValueList.add(requestDto.getOriginatingChannel() == null ? "" : requestDto.getOriginatingChannel());		
			reqValueList.add(requestDto.getAccountNumber() == null ? "" : requestDto.getAccountNumber());		
			reqValueList.add(requestDto.getHoldAmount() == null ? "" : requestDto.getHoldAmount());		
			reqValueList.add(requestDto.getReasonForEarMark() == null ? "" : requestDto.getReasonForEarMark());		
			reqValueList.add(requestDto.getEarMarkType() == null ? "" : requestDto.getEarMarkType());		
			reqValueList.add(requestDto.getHoldNarrative() == null ? "" : requestDto.getHoldNarrative());		
			reqValueList.add(requestDto.getIPOreferenceNo() == null ? "" : requestDto.getIPOreferenceNo());		
			reqValueList.add(requestDto.getUserReferenceNumber() == null ? "" : requestDto.getUserReferenceNumber());		
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String TransactionStatus = (String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus");
						
						if(!"".equals(TransactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(TransactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("ResponseCode", (String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode"));
							respMap.put("ResponseMessage", (String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
							
							if("Success".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
								status = "S";
							else
							{
								String ExtendedErrorDetails = ((String)tempRespMap.get("ExtendedErrorDetails") == null ? "" : (String)tempRespMap.get("ExtendedErrorDetails")).trim();
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(ExtendedErrorDetails);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String messages = ((String)tempRespMap.get("messages") == null ? "" : (String)tempRespMap.get("messages")).trim();
								
								if(!"".equals(messages) && messages.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(messages);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										errorMsg += ((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message")).trim()+"~";
									}
									
									if(!"".equals(errorMsg) && errorMsg.lastIndexOf("~") > -1)
									{
										errorMsg = errorMsg.substring(0, errorMsg.length()-1);
										respMap.put("error",errorMsg);
									}
									
									if("".equals(errorMsg) && !"S".equals(status))
										respMap.put("error","Something went wrong. Please try again later.");
								}
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in	
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustomerId());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
					
					ArrayList txnData = new ArrayList();
					
					txnData.add(requestDto.getGroupId());	//0
					txnData.add(requestDto.getRgtn());		//1
					txnData.add(requestDto.getIPOreferenceNo());	//2 partnerTransactionId
					txnData.add("");	//3 bankRefNo
					txnData.add("");	//4 partnerRefData
					txnData.add("");	//5 refCode
					
					try
					{
						int updData = txnQueryCntrl.updateTransactionId(txnData);
					}
					catch(Throwable t)
					{	
						Logger.log("Error while calling updateTransactionId tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		respMap.put("status", status);
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}
	
	public String sendSMS(ArrayList<String> reqData)
	{
		String groupId = "",apiName = "",mobileNo = "",msgContent = "", code = "",status = "F";
		
		groupId = (String) reqData.get(0) == null ? "" : (String) reqData.get(0);
		mobileNo = (String) reqData.get(1) == null ? "" : (String) reqData.get(1);
		msgContent = (String) reqData.get(2) == null ? "" : (String) reqData.get(2);
		
		if(!"".equals(mobileNo) && mobileNo.indexOf("-") > -1)
			mobileNo = mobileNo.replace("-", "").trim();
		
		String logName = "SEND_SMS_Integrations";
		apiName = "SEND_SMS"; 
	 
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("SEND_SMS api handler : " + api.toString(), "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setConnectionTimeOut(5000);
			api.setReadTimeOut(5000);
			
			String userName = "", password = "";
			try
			{
				userName = getPropVal(groupId,"userName");
				password = getPropVal(groupId,"password");
			}
			catch (Throwable t) 
			{
				Logger.log("Error while getting prop values : ", "AUBankIntegration_.java", logName, t, Logger.CRITICAL, groupId);
			}

			AUBankIntegrationRequestDTO requestDto = new AUBankIntegrationRequestDTO();
			requestDto.setGroupId(groupId);
			requestDto.setUserId("0");

			Map<String, String>  parsedResponse1 = getAccessToken(requestDto);
				 
			String accessToken = parsedResponse1.get("access_token");
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);		
			
			Logger.log("EotpIntegration api handler : " + api.toString() + " :: reqPropertyMap :" +reqPropertyMap, "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(mobileNo);		//channel
			reqValueList.add(msgContent);	//applicationName
			
			api.setReqValueList(reqValueList);
			
			String res = "";

			Logger.log("\n getIntegrationDetails for api SEND_SMS : " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO,requestDto.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api SEND_SMS : " + api.getRequestBody(), "AUBankIntegration.java", logName, null, Logger.INFO,requestDto.getGroupId());
			
			if("N".equals(api.getStopFlag()))
			{
				Logger.log("Inside getStopFlag "+api.getStopFlag(), "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);
				
				res = api.executeApi();
			}
			else
			{
				Logger.log("SEND_SMS Daemon is stopped "+ api.toString(), "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);	
			}
			
			Logger.log("SEND_SMS Response : " + res , "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);
			
			String parsedResponse = "";
			
			if(null != res && !"".equals(res))
			{
				try 
				{
					parsedResponse = parsesendSMSResponse(res, "SEND_SMS", groupId);
				} 
				catch(Throwable t) 
				{
					Logger.log("Error while parsing SEND_SMS response", "AUBankIntegration_.java", logName, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" SMS parsedResponse : " + parsedResponse , "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);
				
				if(!"".equals(parsedResponse))
				{
					String parseResult = parsedResponse.split("~~",-1)[2];
					
					if("Success".equals(parseResult))
						status = "Success";
				}
			}

			Logger.log("\n SMS SEND status : " + status, "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("SEND_SMS Integartion is stopped due to issues " + api.toString() , "AUBankIntegration_.java", logName, null, Logger.INFO,groupId);
		}
		
		return status;
	}
	
	public String sendMail(ArrayList<String> reqData)
	{
		String groupId = "", apiName = "", mailTo = "", subject = "", mailtext = "";
		
		groupId		= ((String) reqData.get(0) == null ? "" : (String) reqData.get(0)).trim();
		mailTo		= ((String) reqData.get(1) == null ? "" : (String) reqData.get(1)).trim();		
		subject		= ((String) reqData.get(2) == null ? "" : (String) reqData.get(2)).trim();
		mailtext	= ((String) reqData.get(3) == null ? "" : (String) reqData.get(3)).trim();
		
		apiName = "SEND_MAIL"; 
	 
		String logName = "SEND_MAIL_Integrations";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("sendMail api handler : " + api.toString(), "AUBankIntegration.java", logName, null, Logger.DEBUG,groupId);

		String status = "F";
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			Logger.log("Inside getIntgCallFlag for sendMail : " + api.getIntgCallFlag(), "AUBankIntegration.java", logName, null, Logger.DEBUG,groupId);
					
			api.setReqMethod("POST");
			
			api.setConnectionTimeOut(5000);
			api.setReadTimeOut(5000);
			
			String userName = "", password = "";
			
			try
			{
				userName = getPropVal(groupId,"userName");
				password = getPropVal(groupId,"password");
			}
			catch(Throwable t) 
			{
				Logger.log("Error while getting prop values : ", "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
			}

			AUBankIntegrationRequestDTO requestDto = new AUBankIntegrationRequestDTO();
			
			requestDto.setGroupId(groupId);
			requestDto.setUserId("0");

			Map<String, String>  parsedResponse1 = getAccessToken(requestDto);
				 
			String accessToken = parsedResponse1.get("access_token");
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);		
						
			Logger.log("SEND_MAIL api handler : " + api.toString() + " :: reqPropertyMap : " + reqPropertyMap, "AUBankIntegration.java", logName, null, Logger.DEBUG,groupId);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			api.setReqMethod("POST");
			
			reqValueList.add(mailTo);	//applicationName		
			reqValueList.add(subject);	//field3 - senderName
			reqValueList.add(mailtext);	//amount			
			
			api.setReqValueList(reqValueList);
			
			String res = "";

			Logger.log("\n getIntegrationDetails for api SEND_MAIL : " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO,requestDto.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api SEND_MAIL : " + api.getRequestBody(), "AUBankIntegration.java", logName, null, Logger.INFO,requestDto.getGroupId());
			
			if("N".equals(api.getStopFlag()))
			{
				Logger.log("Inside getStopFlag "+api.getStopFlag(), "AUBankIntegration.java", logName, null, Logger.DEBUG,groupId);
				
				res = api.executeApi();
			}
			else
			{
				Logger.log("SEND_MAIL Daemon is stopped "+ api.toString(),"AUBankIntegration.java", logName, null, Logger.DEBUG,groupId);	
			}
			
			Logger.log("Mail Response : " + res , "AUBankIntegration.java", logName, null, Logger.DEBUG,groupId);
			
			//parse the response
			
			String parsedResponse = "";
			
			if(null != res && !"".equals(res))
			{
				try 
				{
					parsedResponse = parsesendSMSResponse(res, "SEND_MAIL", groupId);
				} 
				catch(Throwable t) 
				{
					Logger.log("Error while parsing SEND_MAIL response", "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" Mail parsedResponse : " + parsedResponse , "AUBankIntegration.java", logName, null, Logger.INFO,groupId);
				
				if(!"".equals(parsedResponse))
				{
					String parseResult = parsedResponse.split("~~",-1)[2];
					
					if("Success".equals(parseResult))
						status = "Success";
				}
			}

			Logger.log("\n MAIL SEND status : " + status, "AUBankIntegration.java", logName, null, Logger.INFO,groupId);
		}
		else
		{
			Logger.log(" sendMail Integartion is stopped due to issues " + api.toString() , "AUBankIntegration.java", logName, null, Logger.DEBUG,groupId);
		}
		
		return status;
	}
	
	private String parsesendSMSResponse(String res, String mailSmsFlag, String groupId)
	{
		String finalResult = "";
	
		Logger.log(" res : " + res + "\n mailSmsFlag : " + mailSmsFlag, "AUBankIntegration.java", "parsesendSMSResponse_Integrations", null, Logger.INFO, groupId);
		
		try
		{
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				
				try 
				{
					Map tempRespMap = new HashMap();
					
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData); 
					
					String res1 = tempRespMap.containsKey("TransactionStatus") ? (String) tempRespMap.get("TransactionStatus") : "";
					
					Logger.log(" res1 : " + res1 + "\n mailSmsFlag : " + mailSmsFlag, "AUBankIntegration.java", "parsesendSMSResponse_Integrations", null, Logger.INFO, groupId);
					
					if(null != res1 && !"".equals(res1))
					{
						reqData = new ArrayList();
						reqData.add(res1);
						tempRespMap = trjsonp.readJSONRequestData(reqData);
					}
					
					String res4 = tempRespMap.containsKey("ResponseCode") ? (String) tempRespMap.get("ResponseCode") : "";					
					String res5 = tempRespMap.containsKey("ResponseMessage") ? (String) tempRespMap.get("ResponseMessage") : "";
					String res2 = tempRespMap.containsKey("ExtendedErrorDetails") ? (String) tempRespMap.get("ExtendedErrorDetails") : "";
										
					if(null != res2 && !"".equals(res2))
					{
						reqData = new ArrayList();
						reqData.add(res2);
						tempRespMap = trjsonp.readJSONRequestData(reqData);
					}
					
					String res3 = tempRespMap.containsKey("messages") ? (String) tempRespMap.get("messages") : "";
					
					if(null != res3 && !"".equals(res3))
					{
						reqData = new ArrayList();
						reqData.add(res3);
						tempRespMap = trjsonp.readJSONRequestData(reqData);
					}
					
					String res8 = tempRespMap.containsKey("messages") ? (String) tempRespMap.get("messages") : "";
					String res9 = tempRespMap.containsKey("code") ? (String) tempRespMap.get("code") : "";
					
					finalResult = res8 + "~~" + res9 + "~~" + res5 + "~~" + res4;
					
					Logger.log(" res3 : " + res3 + "\n res8 : " + res8 + "\n res9 : " + res9 + "\n res2 : " + res2 + "\n res5 : " + res5 + "\n res4 : " + res4 + "\n mailSmsFlag : " + mailSmsFlag, "AUBankIntegration.java", "parsesendSMSResponse_Integrations", null, Logger.INFO, groupId);
				}
				catch(Throwable t) 
				{
					Logger.log("Error while initializing array data response For groupId : " + groupId + "\n mailSmsFlag : " + mailSmsFlag, "AUBankIntegration.java", "parsesendSMSResponse_Integrations", t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("Blank Response For groupId : " + groupId + "\n response : " + res + "\n mailSmsFlag : " + mailSmsFlag, "AUBankIntegration.java", "parsesendSMSResponse_Integrations", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in parsesendSMSResponse", "AUBankIntegration.java", "parsesendSMSResponse_Integrations", t, Logger.CRITICAL, groupId);
		}
		
		return finalResult;
	}

	public Map<String, String> getCustomer360Details(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "GETCUSTOMER360DETAILS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setAuChannel(propMap.get("channel") == null ? "" : propMap.get("channel"));
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());			//RequestId
			reqValueList.add(requestDto.getAuChannel() == null ? "" : requestDto.getAuChannel());						//Channel
			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());			//ReferenceNumber				
			reqValueList.add(requestDto.getTransactionBranch() == null ? "" : requestDto.getTransactionBranch());		//TransactionBranch	
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());						//CustomerId		
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String TransactionStatus = (String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus");
						
						if(TransactionStatus.toUpperCase().indexOf("SUCCESS") > -1)
						{
							respMap.put("CustomerResponse", (String)tempRespMap.get("CustomerResponse") == null ? "" : (String)tempRespMap.get("CustomerResponse"));
							respMap.put("AccountDetails", (String)tempRespMap.get("AccountDetails") == null ? "" : (String)tempRespMap.get("AccountDetails"));
						}
						
						if(!"".equals(TransactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(TransactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("ResponseCode", (String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode"));
							respMap.put("ResponseMessage", (String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
							respMap.put("resp", res.trim());
														
							if("Success".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
							{
								status = "S";
							}
							else
							{
								String ExtendedErrorDetails = ((String)tempRespMap.get("ExtendedErrorDetails") == null ? "" : (String)tempRespMap.get("ExtendedErrorDetails")).trim();
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(ExtendedErrorDetails);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String messages = ((String)tempRespMap.get("messages") == null ? "" : (String)tempRespMap.get("messages")).trim();
								
								if(!"".equals(messages) && messages.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(messages);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										errorMsg += ((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message")).trim()+"~";
									}
									
									if(!"".equals(errorMsg) && errorMsg.lastIndexOf("~") > -1)
									{
										errorMsg = errorMsg.substring(0, errorMsg.length()-1);
										respMap.put("error",errorMsg);
									}
									
									if("".equals(errorMsg) && !"S".equals(status))
										respMap.put("error","Something went wrong. Please try again later.");
								}
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add("0");			//11 rgtn			
					insData.add(requestDto.getCustomerId());	//12 customerId			
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, Object> searchCustomer(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "SEARCH_CUSTOMER", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<String, Object>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setAuChannel(propMap.get("channel") == null ? "" : propMap.get("channel"));
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());	//RequestId
			reqValueList.add(requestDto.getAuChannel() == null ? "" : requestDto.getAuChannel());		//Channel
			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());			//ReferenceNumber
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());		//CustomerId					
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());				//MobileNumber					
			reqValueList.add(requestDto.getAadhaarNumber() == null ? "" : requestDto.getAadhaarNumber());			//AadhaarNumber					
			reqValueList.add(requestDto.getPanNumber() == null ? "" : requestDto.getPanNumber());					//PanNumber					
			reqValueList.add(requestDto.getTransactionBranch() == null ? "" : requestDto.getTransactionBranch());	//TransactionBranch		
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String TransactionStatus = (String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus");
						
						if(TransactionStatus.toUpperCase().indexOf("SUCCESS") > -1)
						{
							respMap.put("CustomerResponse", (String)tempRespMap.get("MatchFound") == null ? "" : (String)tempRespMap.get("MatchFound"));
						}
						
						if(!"".equals(TransactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(TransactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("ResponseCode", (String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode"));
							respMap.put("ResponseMessage", (String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
														
							if("Success".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
							{
								status = "S";
							}
							else
							{
								String ExtendedErrorDetails = ((String)tempRespMap.get("ExtendedErrorDetails") == null ? "" : (String)tempRespMap.get("ExtendedErrorDetails")).trim();
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(ExtendedErrorDetails);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String messages = ((String)tempRespMap.get("messages") == null ? "" : (String)tempRespMap.get("messages")).trim();
								
								if(!"".equals(messages) && messages.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(messages);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										errorMsg += ((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message")).trim()+"~";
									}
									
									if(!"".equals(errorMsg) && errorMsg.lastIndexOf("~") > -1)
									{
										errorMsg = errorMsg.substring(0, errorMsg.length()-1);
										respMap.put("error",errorMsg);
									}
									
									if("".equals(errorMsg) && !"S".equals(status))
										respMap.put("error","Something went wrong. Please try again later.");
								}
								else if(!"".equals(messages))
								{
									tempRespMap = new HashMap();
									reqData = new ArrayList();
									reqData.add(messages);
									
									tempRespMap = trjsonp.readJSONRequestData(reqData);
									
									if(null != tempRespMap)
										messages = (tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "").trim();
									
									respMap.put("error",messages);
								}
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn	
					insData.add(requestDto.getCustomerId());	//12 customerId	
					
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> login(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "AU_LOGIN", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getAuChannel() == null ? "" : requestDto.getAuChannel());		//Channel
			reqValueList.add(requestDto.getUsername() == null ? "" : requestDto.getUsername());			//UserId	
			reqValueList.add(requestDto.getPassword() == null ? "" : requestDto.getPassword());			//Password	
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String returnRes = (String)tempRespMap.get("return") == null ? "" : (String)tempRespMap.get("return");
						
						if("true".equalsIgnoreCase(returnRes))
							status = "S";
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in	
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getUsername());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}
		
	public Map<String, String> HoldInquiry(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "HOLD_INQUIRY", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setOriginatingChannel((propMap.get("OriginatingChannel") == null ? "" : propMap.get("OriginatingChannel")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());	 //ReferenceNumber	
			reqValueList.add(requestDto.getTransactionBranch() == null ? "" : requestDto.getTransactionBranch());		
			reqValueList.add(requestDto.getAuRequestId() == null ? "" : requestDto.getAuRequestId());		
			reqValueList.add(requestDto.getOriginatingChannel() == null ? "" : requestDto.getOriginatingChannel());		
			reqValueList.add(requestDto.getAccountNumber() == null ? "" : requestDto.getAccountNumber());
			reqValueList.add(requestDto.getIPOreferenceNo() == null ? "" : requestDto.getIPOreferenceNo());		
			reqValueList.add(requestDto.getUserReferenceNumber() == null ? "" : requestDto.getUserReferenceNumber());		
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String TransactionStatus = (String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus");
						
						if(!"".equals(TransactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(TransactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("ResponseCode", (String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode"));
							respMap.put("ResponseMessage", (String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
							
							if("Success".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
								status = "S";
							else
							{
								String ExtendedErrorDetails = ((String)tempRespMap.get("ExtendedErrorDetails") == null ? "" : (String)tempRespMap.get("ExtendedErrorDetails")).trim();
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(ExtendedErrorDetails);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String messages = ((String)tempRespMap.get("messages") == null ? "" : (String)tempRespMap.get("messages")).trim();
								
								if(!"".equals(messages) && messages.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(messages);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										errorMsg += ((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message")).trim()+"~";
									}
									
									if(!"".equals(errorMsg) && errorMsg.lastIndexOf("~") > -1)
									{
										errorMsg = errorMsg.substring(0, errorMsg.length()-1);
										respMap.put("error",errorMsg);
									}
									
									if("".equals(errorMsg) && !"S".equals(status))
										respMap.put("error","Something went wrong. Please try again later.");
								}
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in	
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustomerId());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}
	
	public Map<String, String> HoldFundsRelease(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "HOLD_FUNDS_RELEASE", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setOriginatingChannel((propMap.get("OriginatingChannel") == null ? "" : propMap.get("OriginatingChannel")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());	 //ReferenceNumber	
			reqValueList.add(requestDto.getTransactionBranch() == null ? "" : requestDto.getTransactionBranch());		
			reqValueList.add(requestDto.getAuRequestId() == null ? "" : requestDto.getAuRequestId());		
			reqValueList.add(requestDto.getOriginatingChannel() == null ? "" : requestDto.getOriginatingChannel());		
			reqValueList.add(requestDto.getAccountNumber() == null ? "" : requestDto.getAccountNumber());
			reqValueList.add(requestDto.getIPOreferenceNo() == null ? "" : requestDto.getIPOreferenceNo());		
			reqValueList.add(requestDto.getUserReferenceNumber() == null ? "" : requestDto.getUserReferenceNumber());		
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String TransactionStatus = (String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus");
						
						if(!"".equals(TransactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(TransactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("ResponseCode", (String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode"));
							respMap.put("ResponseMessage", (String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
							
							if("Success".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
								status = "S";
							else
							{
								String ExtendedErrorDetails = ((String)tempRespMap.get("ExtendedErrorDetails") == null ? "" : (String)tempRespMap.get("ExtendedErrorDetails")).trim();
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(ExtendedErrorDetails);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String messages = ((String)tempRespMap.get("messages") == null ? "" : (String)tempRespMap.get("messages")).trim();
								
								if(!"".equals(messages) && messages.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(messages);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										errorMsg += ((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message")).trim()+"~";
									}
									
									if(!"".equals(errorMsg) && errorMsg.lastIndexOf("~") > -1)
									{
										errorMsg = errorMsg.substring(0, errorMsg.length()-1);
										respMap.put("error",errorMsg);
									}
									
									if("".equals(errorMsg) && !"S".equals(status))
										respMap.put("error","Something went wrong. Please try again later.");
								}
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in	
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustomerId());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> pushNotification(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "PUSH_NOTIFICATION", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss:SSS'Z'");
			Date currentdate1	= new Date();
			String currentDate	= sdf.format(currentdate1);	
			
			requestDto.setCdDate(currentDate);
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getImage() == null ? "" : requestDto.getImage());	//image
			reqValueList.add(requestDto.getIdentifierTag() == null ? "" : requestDto.getIdentifierTag());	//identifierTag
			reqValueList.add(requestDto.getAuChannel() == null ? "" : requestDto.getAuChannel());			//channel
			reqValueList.add(requestDto.getIcon() == null ? "" : requestDto.getIcon());						//icon					
			reqValueList.add(requestDto.getNotificationCategory() == null ? "" : requestDto.getNotificationCategory());		//notificationCategory					
			reqValueList.add(requestDto.getBody() == null ? "" : requestDto.getBody());						//body					
			reqValueList.add(requestDto.getPriority() == null ? "" : requestDto.getPriority());				//priority					
			reqValueList.add(requestDto.getTemplateId() == null ? "" : requestDto.getTemplateId());			//templateId		
			reqValueList.add(requestDto.getTitle() == null ? "" : requestDto.getTitle());					//title		
			reqValueList.add(requestDto.getCtaaction() == null ? "" : requestDto.getCtaaction());			//ctaaction		
			reqValueList.add(requestDto.getMerchantKey() == null ? "" : requestDto.getMerchantKey());		//merchantKey		
			reqValueList.add(requestDto.getCdDate() == null ? "" : requestDto.getCdDate());					//createdDate		
			reqValueList.add(requestDto.getCdBy() == null ? "" : requestDto.getCdBy());						//createdBy		
			reqValueList.add(requestDto.getMerchantId() == null ? "" : requestDto.getMerchantId());			//merchantId		
			reqValueList.add(requestDto.getAuRequestId() == null ? "" : requestDto.getAuRequestId());		//requestId		
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());			//requestId		
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String TransactionStatus = (String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus");
						
						if(!"".equals(TransactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(TransactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("ResponseCode", (String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode"));
							respMap.put("ResponseMessage", (String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
														
							if("Success".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
							{
								status = "S";
							}

							String ExtendedErrorDetails = ((String)tempRespMap.get("ExtendedErrorDetails") == null ? "" : (String)tempRespMap.get("ExtendedErrorDetails")).trim();
							
							if(!"".equals(ExtendedErrorDetails))
							{								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(ExtendedErrorDetails);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								String messages = ((String)tempRespMap.get("messages") == null ? "" : (String)tempRespMap.get("messages")).trim();
								
								if(!"".equals(messages) && messages.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(messages);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

										errorMsg += ((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message")).trim()+"~";
									}
									
									if(!"".equals(errorMsg) && errorMsg.lastIndexOf("~") > -1)
									{
										errorMsg = errorMsg.substring(0, errorMsg.length()-1);
										respMap.put("error",errorMsg);
									}
									
									if("".equals(errorMsg) && !"S".equals(status))
										respMap.put("error","Something went wrong. Please try again later.");
								}
								
								if(!"".equals(messages) && messages.startsWith("{"))
								{
									tempRespMap = new HashMap();
									reqData = new ArrayList();
									reqData.add(messages);
									
									tempRespMap = trjsonp.readJSONRequestData(reqData);
									
									errorMsg = ((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")).trim();
									respMap.put("error",errorMsg);
								}
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn	
					insData.add(requestDto.getCustomerId());	//12 customerId	
					
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> generateOTP(AUBankIntegrationGenerateOTPRequestDTO requestDto)
	{
		String apiname = "GENERATE_OTP", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getAuRequestId() == null ? "" : requestDto.getAuRequestId());				//RequestId
			reqValueList.add(requestDto.getAuChannel() == null ? "" : requestDto.getAuChannel());					//Channel
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());				//mobile					
			reqValueList.add(requestDto.getOtptype() == null ? "" : requestDto.getOtptype());						//otptype					
			reqValueList.add(requestDto.getOtplength() == null ? "" : requestDto.getOtplength());					//otplength		
			reqValueList.add(requestDto.getOtptimeout() == null ? "" : requestDto.getOtptimeout());					//otptimeout		
			reqValueList.add(requestDto.getMsgContent() == null ? "" : requestDto.getMsgContent());					//msgContent		
			reqValueList.add(requestDto.getCustRef() == null ? "" : requestDto.getCustRef());						//custRef		
			reqValueList.add(requestDto.getEmailId() == null ? "" : requestDto.getEmailId());						//emailId		
			reqValueList.add(requestDto.getEmailContent() == null ? "" : requestDto.getEmailContent());				//emailContent		
			reqValueList.add(requestDto.getEmailfromaddress() == null ? "" : requestDto.getEmailfromaddress());		//emailfromaddress		
			reqValueList.add(requestDto.getEmailSubject() == null ? "" : requestDto.getEmailSubject());				//emailSubject		
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String RequestStatus	= (String)tempRespMap.get("RequestStatus") == null ? "" : (String)tempRespMap.get("RequestStatus");
						String StatusDesc		= (String)tempRespMap.get("StatusDesc") == null ? "" : (String)tempRespMap.get("StatusDesc");
						
						if("Success".equalsIgnoreCase(RequestStatus))
							status = "S";
						
						respMap.put("message", StatusDesc);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustRef());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> validateOTP(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "VALIDATE_OTP", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getAuRequestId() == null ? "" : requestDto.getAuRequestId());				//RequestId
			reqValueList.add(requestDto.getAuChannel() == null ? "" : requestDto.getAuChannel());					//Channel
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());				//mobile	
			reqValueList.add(requestDto.getCustRef() == null ? "" : requestDto.getCustRef());						//custRef		
			reqValueList.add(requestDto.getEmailId() == null ? "" : requestDto.getEmailId());						//emailId		
			reqValueList.add(requestDto.getOtp() == null ? "" : requestDto.getOtp());								//otp	
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String RequestStatus	= (String)tempRespMap.get("RequestStatus") == null ? "" : (String)tempRespMap.get("RequestStatus");
						String StatusDesc		= (String)tempRespMap.get("StatusDesc") == null ? "" : (String)tempRespMap.get("StatusDesc");
						
						if("Success".equalsIgnoreCase(RequestStatus))
							status = "S";
						
						respMap.put("message", StatusDesc);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn	
					insData.add(requestDto.getCustRef());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> resendOTP(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "RESEND_OTP", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getAuRequestId() == null ? "" : requestDto.getAuRequestId());				//RequestId
			reqValueList.add(requestDto.getAuChannel() == null ? "" : requestDto.getAuChannel());					//Channel
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());				//mobile	
			reqValueList.add(requestDto.getCustRef() == null ? "" : requestDto.getCustRef());						//custRef		
			reqValueList.add(requestDto.getEmailId() == null ? "" : requestDto.getEmailId());						//emailId	
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String RequestStatus	= (String)tempRespMap.get("RequestStatus") == null ? "" : (String)tempRespMap.get("RequestStatus");
						String StatusDesc		= (String)tempRespMap.get("StatusDesc") == null ? "" : (String)tempRespMap.get("StatusDesc");
						
						if("Success".equalsIgnoreCase(RequestStatus))
							status = "S";
						
						respMap.put("message", StatusDesc);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustRef());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> amLock(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "AMLOCK", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", OriginatingChannel = "", sourceName = "", eventReferenceId = "", eventReferenceNo = "", counterPartyId = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					OriginatingChannel	= (propMap.get("OriginatingChannel") == null ? "" : propMap.get("OriginatingChannel")).trim();
					sourceName			= (propMap.get("sourceName") == null ? "" : propMap.get("sourceName")).trim();
					eventReferenceId	= (propMap.get("eventReferenceId") == null ? "" : propMap.get("eventReferenceId")).trim();
					eventReferenceNo	= (propMap.get("eventReferenceNo") == null ? "" : propMap.get("eventReferenceNo")).trim();
					counterPartyId		= (propMap.get("counterPartyId") == null ? "" : propMap.get("counterPartyId")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getTxnRefNo() == null ? "" : requestDto.getTxnRefNo());				//RequestId
			reqValueList.add(OriginatingChannel);															//OriginatingChannel
			reqValueList.add(requestDto.getTxnRefNo() == null ? "" : requestDto.getTxnRefNo());				//requestId	
			reqValueList.add(requestDto.getTransactionBranch() == null ? "" : requestDto.getTransactionBranch());	//branchCode		
			reqValueList.add(sourceName);																	//sourceName	
			reqValueList.add(requestDto.getTxnRefNo() == null ? "" : requestDto.getTxnRefNo());				//masterTransactionReference	
			reqValueList.add(eventReferenceId);																//eventReferenceId	
			reqValueList.add(eventReferenceNo);																//eventReferenceNo	
			reqValueList.add(requestDto.getCdDate() == null ? "" : requestDto.getCdDate());					//transactionDateTime	
			reqValueList.add(requestDto.getCustRef() == null ? "" : requestDto.getCustRef());				//cif	
			reqValueList.add(counterPartyId);																//counterPartyId	
			reqValueList.add(requestDto.getHoldAmount() == null ? "" : requestDto.getHoldAmount());			//amount	
			reqValueList.add(requestDto.getRecvCurrency() == null ? "" : requestDto.getRecvCurrency());		//currency
			reqValueList.add(requestDto.getApplicantName() == null ? "" : requestDto.getApplicantName());			//applicantName
			reqValueList.add(requestDto.getBeneficiaryName() == null ? "" : requestDto.getBeneficiaryName());		//beneficiaryName
			reqValueList.add(requestDto.getBeneficiaryBank() == null ? "" : requestDto.getBeneficiaryBank());		//beneficiaryBank
			reqValueList.add(requestDto.getIntermediaryBank() == null ? "" : requestDto.getIntermediaryBank());		//intermediaryBank
						
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String errorStatus	= (String)tempRespMap.get("errorStatus") == null ? "" : (String)tempRespMap.get("errorStatus");

						if("".equals(errorStatus == null ? "" : errorStatus) || "null".equalsIgnoreCase(errorStatus == null ? "" : errorStatus))
						{
							status = "S";
							errorStatus	= res;
						}
						
						respMap.put("message", errorStatus);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn	
					insData.add(requestDto.getCustomerId());	//12 customerId	
					
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> commonTxnFetch(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "COMMONTXNFETCH", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", sourceCode = "", hostCode = "", txnBranch = "", paymentTxnType = "", networkCode = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					hostCode		= (propMap.get("hostCode") == null ? "" : propMap.get("hostCode")).trim();
					txnBranch		= (propMap.get("txnBranch") == null ? "" : propMap.get("txnBranch")).trim();
					paymentTxnType	= (propMap.get("paymentTxnType") == null ? "" : propMap.get("paymentTxnType")).trim();
					networkCode		= (propMap.get("networkCode") == null ? "" : propMap.get("networkCode")).trim();
					sourceCode		= (propMap.get("sourceCode") == null ? "" : propMap.get("sourceCode")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			if(null != requestDto.getCustRef() && !"".equals(requestDto.getCustRef() == null ? "" : requestDto.getCustRef()))
				sourceCode = requestDto.getCustRef() == null ? "" : requestDto.getCustRef();
			
			reqValueList.add(sourceCode);			//sourceCode	
			reqValueList.add(hostCode);																	//hostCode	
			reqValueList.add(txnBranch);																//txnBranch	
			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());	//masterTransactionReference
			reqValueList.add(paymentTxnType);		//paymentTxnType
			reqValueList.add(networkCode);			//networkCode
			reqValueList.add(requestDto.getTxnRefNo());		//txnRefNo
						
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String MSGSTATUS = (String)tempRespMap.get("MSGSTATUS") == null ? "" : (String)tempRespMap.get("MSGSTATUS");

						if("SUCCESS".equals(MSGSTATUS == null ? "" : MSGSTATUS))
						{
							status = "S";
						}
						
						respMap.put("message", res);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustomerId());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> singleTxnFetch(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "SINGLETXNFETCH", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", sourceCode = "", hostCode = "", txnBranch = "", paymentTxnType = "", networkCode = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					hostCode		= (propMap.get("hostCode") == null ? "" : propMap.get("hostCode")).trim();
					txnBranch		= (propMap.get("txnBranch") == null ? "" : propMap.get("txnBranch")).trim();
					paymentTxnType	= (propMap.get("paymentTxnType") == null ? "" : propMap.get("paymentTxnType")).trim();
					networkCode		= (propMap.get("networkCode") == null ? "" : propMap.get("networkCode")).trim();
					sourceCode		= (propMap.get("sourceCode") == null ? "" : propMap.get("sourceCode")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			if(null != requestDto.getCustRef() && !"".equals(requestDto.getCustRef() == null ? "" : requestDto.getCustRef()))
				sourceCode = requestDto.getCustRef() == null ? "" : requestDto.getCustRef();
			
			reqValueList.add(sourceCode);			//sourceCode
			reqValueList.add(hostCode);																	//hostCode	
			reqValueList.add(txnBranch);																//txnBranch	
			reqValueList.add(requestDto.getReferenceNumber() == null ? "" : requestDto.getReferenceNumber());	//masterTransactionReference
			reqValueList.add(paymentTxnType);		//paymentTxnType
			reqValueList.add(networkCode);			//networkCode
			reqValueList.add(requestDto.getTxnRefNo());		//txnRefNo
						
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());

			String errorMsg = "", txnDetail = "", txnStatus = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{
						String MSGSTATUS = (String)tempRespMap.get("MSGSTATUS") == null ? "" : (String)tempRespMap.get("MSGSTATUS");
						txnStatus = (String)tempRespMap.get("txnStatus") == null ? "" : (String)tempRespMap.get("txnStatus");

						if("SUCCESS".equals(MSGSTATUS == null ? "" : MSGSTATUS))
						{
							status = "S";
							
							txnDetail = (String)tempRespMap.get("txnDetail") == null ? "" : (String)tempRespMap.get("txnDetail");
							
							if(!"".equals(txnDetail))
							{
								txnDetail = txnDetail.replaceAll("]]>", "").trim();
								txnDetail = txnDetail.replace("<TxnAmt Ccy=\\\"", "<TxnAmt Ccy=\"").replace("\\\">", "\">"); 
							}
						}
						
						respMap.put("message", res);						
						respMap.put("txnDetail", txnDetail);						
						respMap.put("txnStatus", txnStatus);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				String TrnRefno = "", EventSrno = "", AmtTag = "", AcCcy = "", AcAmt = "", FcyAmt = "", AcBranch = "", AcNo = "", DrCrIndicator = "", LcyAmt = "", TrnCode = "",  IsReversal = "", OtherId2 = "", Ccy2 = "", EndToEndId = "", InstructionDt = "", CrValDt = "", DrValDt = "", ActvnDt = "", OrigValDate = "", ServiceLevelCd = "", BankOperCd = "", isGPI = "", gpiUetr = "", Nm = "", AdrLine1 = "", NmDBTRAcc = "", OtherId = "", Ccy = "", AccountCtry = "", ReferenceNo = "", Branch = "",  SourceCode = "", HostCode = "", UserId = "", MakerDtTm = "", AuthId = "", AuthDtTm = "", SourceReference = "", UserReference = "", NetworkCode = "", PaymentType = "", PaymentTxnType = "", TransferType = "", Channel = "", Customer = "", QueueCode = "", Status = "";
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn	
					insData.add(requestDto.getCustomerId());	//12 customerId	
					
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					if(!"".equals(txnStatus))
					{	
						WiseIntegrationsController intgCntrl1 = new WiseIntegrationsController();
						ArrayList updTxnData = new ArrayList();
						
						String statusCode = "", subStatusCode = "";
						
						if("S".equalsIgnoreCase(txnStatus))
						{
							statusCode = "107";
							subStatusCode = "10701";
							
							//send pdf email
							EventHandler eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());//agencyid
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TXN_BOOKING_MAIL_PDF");					
							eh.raiseEvent();
							
							//send pdf SMS
							eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());//agencyid
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TXN_BOOKING_MAIL_PDF_SMS");					
							eh.raiseEvent();
						}
						else if("E".equalsIgnoreCase(txnStatus))
						{
							statusCode = "190";
							subStatusCode = "19006";
						}
						else if("A".equalsIgnoreCase(txnStatus))
						{
							statusCode = "190";
							subStatusCode = "19005";
						}
						else if("P".equalsIgnoreCase(txnStatus))
						{
							statusCode = "190";
							subStatusCode = "19002";
						}
						else if("R".equalsIgnoreCase(txnStatus))
						{
							statusCode = "190";
							subStatusCode = "19003";
						}
						else if("V".equalsIgnoreCase(txnStatus))
						{
							statusCode = "301";
							subStatusCode = "30101";
							
							//send pdf email
							EventHandler eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TRANSACTION_FAIL_MAIL");					
							eh.raiseEvent();
							
							//send pdf SMS
							eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TRANSACTION_FAIL_SMS");					
							eh.raiseEvent();
						}
						else if("T".equalsIgnoreCase(txnStatus))
						{
							statusCode = "301";
							subStatusCode = "30102";
							
							//send pdf email
							EventHandler eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TRANSACTION_FAIL_MAIL");					
							eh.raiseEvent();
							
							//send pdf SMS
							eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TRANSACTION_FAIL_SMS");					
							eh.raiseEvent();
						}
						else if("F".equalsIgnoreCase(txnStatus))
						{
							statusCode = "190";
							subStatusCode = "19004";
						}
						else if("C".equalsIgnoreCase(txnStatus))
						{
							statusCode = "301";
							subStatusCode = "30103";
							
							//send pdf email
							EventHandler eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TRANSACTION_FAIL_MAIL");					
							eh.raiseEvent();
							
							//send pdf SMS
							eh = new EventHandler();

							eh.setGroupId(requestDto.getGroupId());
							eh.setUserId(requestDto.getUserId());
							eh.setLoginId(requestDto.getUserId());
			 				eh.setRgtn(requestDto.getRgtn());
							eh.setEventName("TRANSACTION_FAIL_SMS");					
							eh.raiseEvent();
						}
						
						updTxnData.add(requestDto.getGroupId());//0 groupId
						updTxnData.add(statusCode);//1 Status
						updTxnData.add(subStatusCode);//2 SubStatus
						updTxnData.add(requestDto.getRgtn());//3 rgtn
						updTxnData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId());//4 userId

						if(!"".equals(statusCode))
						{
							try
							{
								int updateResult1 = intgCntrl1.updateTransactionStatusAU(updTxnData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
							}
							
							if("107".equals(statusCode) || "190".equals(statusCode) || "301".equals(statusCode))
							{
								try
								{
									int updateResult1 = intgCntrl1.closeDocumentUploadRequest(updTxnData);
								}
								catch(Throwable t)
								{
									Logger.log("Error while calling closeDocumentUploadRequest : " + updTxnData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
								}
							}
							
							
						}
					}
					
					if(null != txnDetail && !"".equals(txnDetail))
					{
						HashMap<ArrayList,Object>  resultHM = null;
						HashMap<ArrayList,Object>  CommonHdr = null;
						HashMap<ArrayList,Object>  InputInfo = null;
						HashMap<ArrayList,Object>  CurrentInfo = null;
						HashMap<ArrayList,Object>  CurrentInfo1 = null;
						HashMap<ArrayList,Object>  CurrentInfo2 = null;
						HashMap<ArrayList,Object>  CurrentInfo3 = null;
						HashMap<ArrayList,Object>  CurrentInfo4 = null;
						HashMap<ArrayList,Object>  CurrentInfo5 = null;
						HashMap<ArrayList,Object>  accounting2 = null;
						
						Object accounting = null;
						
						try
						{
					        XmlParser xmlParser = new XmlParser(txnDetail);

							Map<String,Object> xmlMap = xmlParser.parseXML(txnDetail);
							 
							try
							{
								Logger.log("INSIDE TRY : ", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
								
								resultHM		= (HashMap<ArrayList,Object>) xmlMap.get("COMMON_XML_FOR_NOTIF_IR");
								CommonHdr		= (HashMap<ArrayList,Object>) resultHM.get("CommonHdr");
								InputInfo		= (HashMap<ArrayList,Object>) resultHM.get("InputInfo");
								CurrentInfo		= (HashMap<ArrayList,Object>) resultHM.get("CurrentInfo");
								CurrentInfo1	= (HashMap<ArrayList,Object>) CurrentInfo.get("PmtinfId");
								CurrentInfo2	= (HashMap<ArrayList,Object>) CurrentInfo.get("Dbtr");
								CurrentInfo3	= (HashMap<ArrayList,Object>) CurrentInfo2.get("PstlAdr");
								CurrentInfo4	= (HashMap<ArrayList,Object>) CurrentInfo.get("DbtrAcct");
								CurrentInfo5	= (HashMap<ArrayList,Object>) CurrentInfo.get("ChrgAcct");

								accounting = resultHM.get("Accounting");
															
								Logger.log("InputInfo : " + CurrentInfo, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
								if(null != CommonHdr && CommonHdr.size() > -1)
								{
									ReferenceNo	= (String) CommonHdr.get("ReferenceNo")	== null ? "" : (String) CommonHdr.get("ReferenceNo");
									Branch		= (String) CommonHdr.get("Branch")	== null ? "" : (String) CommonHdr.get("Branch");
									SourceCode	= (String) CommonHdr.get("SourceCode")	== null ? "" : (String) CommonHdr.get("SourceCode");
									HostCode		= (String) CommonHdr.get("HostCode")	== null ? "" : (String) CommonHdr.get("HostCode");
									UserId		= (String) CommonHdr.get("UserId")	== null ? "" : (String) CommonHdr.get("UserId");
									MakerDtTm	= (String) CommonHdr.get("MakerDtTm")	== null ? "" : (String) CommonHdr.get("MakerDtTm");
									AuthId		= (String) CommonHdr.get("AuthId")	== null ? "" : (String) CommonHdr.get("AuthId");
									AuthDtTm		= (String) CommonHdr.get("AuthDtTm")	== null ? "" : (String) CommonHdr.get("AuthDtTm");
									SourceReference= (String) CommonHdr.get("SourceReference")	== null ? "" : (String) CommonHdr.get("SourceReference");
									UserReference= (String) CommonHdr.get("UserReference")	== null ? "" : (String) CommonHdr.get("UserReference");
									NetworkCode	= (String) CommonHdr.get("NetworkCode")	== null ? "" : (String) CommonHdr.get("NetworkCode");
									PaymentType	= (String) CommonHdr.get("PaymentType")	== null ? "" : (String) CommonHdr.get("PaymentType");
									PaymentTxnType= (String) CommonHdr.get("PaymentTxnType")	== null ? "" : (String) CommonHdr.get("PaymentTxnType");
									TransferType	= (String) CommonHdr.get("TransferType")	== null ? "" : (String) CommonHdr.get("TransferType");
									Channel		= (String) CommonHdr.get("Channel")	== null ? "" : (String) CommonHdr.get("Channel");
									Customer		= (String) CommonHdr.get("Customer")	== null ? "" : (String) CommonHdr.get("Customer");
									QueueCode	= (String) CommonHdr.get("QueueCode")	== null ? "" : (String) CommonHdr.get("QueueCode");
									Status		= (String) CommonHdr.get("Status")	== null ? "" : (String) CommonHdr.get("Status");
									// String MessageInfo = (String) CommonHdr.get("MessageInfo")	== null ? "" : (String) CommonHdr.get("MessageInfo");
								}
								
								//CurrentInfo
								
								if(null != CurrentInfo1 && CurrentInfo1.size() > 0)					
									EndToEndId	= (String) CurrentInfo1.get("EndToEndId") == null ? "" : (String) CurrentInfo1.get("EndToEndId");
								
								if(null != CurrentInfo && CurrentInfo.size() > 0)	
								{
									InstructionDt= (String) CurrentInfo.get("EndToEndId") == null ? "" : (String) CurrentInfo.get("EndToEndId");
									CrValDt		= (String) CurrentInfo.get("CrValDt") == null ? "" : (String) CurrentInfo.get("CrValDt");
									DrValDt		= (String) CurrentInfo.get("DrValDt") == null ? "" : (String) CurrentInfo.get("DrValDt");
									ActvnDt		= (String) CurrentInfo.get("ActvnDt") == null ? "" : (String) CurrentInfo.get("ActvnDt");
									OrigValDate	= (String) CurrentInfo.get("OrigValDate") == null ? "" : (String) CurrentInfo.get("OrigValDate");
									ServiceLevelCd= (String) CurrentInfo.get("ServiceLevelCd") == null ? "" : (String) CurrentInfo.get("ServiceLevelCd");
									BankOperCd	= (String) CurrentInfo.get("BankOperCd") == null ? "" : (String) CurrentInfo.get("BankOperCd");
									isGPI		= (String) CurrentInfo.get("isGPI")	== null ? "" : (String) CurrentInfo.get("isGPI");
									gpiUetr		= (String) CurrentInfo.get("GpiUetr")	== null ? "" : (String) CurrentInfo.get("GpiUetr");
								}
								
								if(null != CurrentInfo2 && CurrentInfo2.size() > 0)
									Nm			= (String) CurrentInfo2.get("Nm") == null ? "" : (String) CurrentInfo2.get("Nm");
								
								if(null != CurrentInfo3 && CurrentInfo3.size() > 0)
									AdrLine1		= (String) CurrentInfo3.get("AdrLine1")	== null ? "" : (String) CurrentInfo3.get("AdrLine1");
								
								if(null != CurrentInfo4 && CurrentInfo4.size() > 0)
								{
									NmDBTRAcc	= (String) CurrentInfo4.get("Nm") == null ? "" : (String) CurrentInfo4.get("Nm");
									OtherId		= (String) CurrentInfo4.get("OtherId") == null ? "" : (String) CurrentInfo4.get("OtherId");
									Ccy			= (String) CurrentInfo4.get("Ccy") == null ? "" : (String) CurrentInfo4.get("Ccy");
									AccountCtry	= (String) CurrentInfo4.get("AccountCtry") == null ? "" : (String) CurrentInfo4.get("AccountCtry");
								}
								
								if(null != CurrentInfo5 && CurrentInfo5.size() > 0)
								{
									OtherId2		= (String) CurrentInfo5.get("OtherId") == null ? "" : (String) CurrentInfo5.get("OtherId");
									Ccy2			= (String) CurrentInfo5.get("Ccy") == null ? "" : (String) CurrentInfo5.get("Ccy");
								}
								
								HashMap<ArrayList,Object> accountingHM  = null;
								
								if(null != accounting)
								{
									if(accounting.toString().startsWith("["))
									{
										ArrayList<String> accountingArr = new ArrayList();
										accountingArr = (ArrayList<String>) accounting;

										Logger.log("accountingArr.size() : "+accountingArr.size(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
										
										if(null != accountingArr && accountingArr.size() > -1)
										{
											for (int i = 0; i < accountingArr.size(); i++) 
											{
												Object accountingVal = accountingArr.get(i);												

												Logger.log("accountingVal : "+accountingVal, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
												
												accountingHM = (HashMap<ArrayList,Object>)accountingVal;
												
												Logger.log("accountingHM : "+accountingHM, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
												
												if(null != accountingHM && accountingHM.size() > 0)
												{
													//Accounting
													TrnRefno		+= ((String) accountingHM.get("TrnRefno") == null ? "" : (String) accountingHM.get("TrnRefno"))+"|";
													EventSrno	+= ((String) accountingHM.get("EventSrno") == null ? "" : (String) accountingHM.get("EventSrno"))+"|";
													AmtTag		+= ((String) accountingHM.get("AmtTag") == null ? "" : (String) accountingHM.get("AmtTag"))+"|";
													AcCcy		+= ((String) accountingHM.get("AcCcy") == null ? "" : (String) accountingHM.get("AcCcy"))+"|";
													AcAmt		+= ((String) accountingHM.get("AcAmt") == null ? "" : (String) accountingHM.get("AcAmt"))+"|";
													FcyAmt		+= ((String) accountingHM.get("FcyAmt")	== null ? "" : (String) accountingHM.get("FcyAmt"))+"|";
													AcBranch		+= ((String) accountingHM.get("AcBranch") == null ? "" : (String) accountingHM.get("AcBranch"))+"|";
													AcNo			+= ((String) accountingHM.get("AcNo")	== null ? "" : (String) accountingHM.get("AcNo"))+"|";
													DrCrIndicator+= ((String) accountingHM.get("DrCrIndicator")	== null ? "" : (String) accountingHM.get("DrCrIndicator"))+"|";
													LcyAmt		+= ((String) accountingHM.get("LcyAmt")	== null ? "" : (String) accountingHM.get("LcyAmt"))+"|";
													TrnCode		+= ((String) accountingHM.get("TrnCode") == null ? "" : (String) accountingHM.get("TrnCode"))+"|";
													IsReversal	+= ((String) accountingHM.get("IsReversal")	== null ? "" : (String) accountingHM.get("IsReversal"))+"|";								
												}
											}
										}
										Logger.log("accountingArr : "+accountingArr, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
									}
									else
									{
										accountingHM = (HashMap<ArrayList,Object>) accounting;
										
										Logger.log("accountingHM : "+accountingHM, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
										
										if(null != accountingHM && accountingHM.size() > 0)
										{
											//Accounting
											TrnRefno		= (String) accountingHM.get("TrnRefno") == null ? "" : (String) accountingHM.get("TrnRefno");
											EventSrno	= (String) accountingHM.get("EventSrno") == null ? "" : (String) accountingHM.get("EventSrno");
											AmtTag		= (String) accountingHM.get("AmtTag") == null ? "" : (String) accountingHM.get("AmtTag");
											AcCcy		= (String) accountingHM.get("AcCcy") == null ? "" : (String) accountingHM.get("AcCcy");
											AcAmt		= (String) accountingHM.get("AcAmt") == null ? "" : (String) accountingHM.get("AcAmt");
											FcyAmt		= (String) accountingHM.get("FcyAmt")	== null ? "" : (String) accountingHM.get("FcyAmt");
											AcBranch		= (String) accountingHM.get("AcBranch") == null ? "" : (String) accountingHM.get("AcBranch");
											AcNo			= (String) accountingHM.get("AcNo")	== null ? "" : (String) accountingHM.get("AcNo");
											DrCrIndicator= (String) accountingHM.get("DrCrIndicator")	== null ? "" : (String) accountingHM.get("DrCrIndicator");
											LcyAmt		= (String) accountingHM.get("LcyAmt")	== null ? "" : (String) accountingHM.get("LcyAmt");
											TrnCode		= (String) accountingHM.get("TrnCode") == null ? "" : (String) accountingHM.get("TrnCode");
											IsReversal	= (String) accountingHM.get("IsReversal")	== null ? "" : (String) accountingHM.get("IsReversal");
											
										}
									}
								}

								if(!"".equals(AcAmt == null ? "" : AcAmt) && AcAmt.lastIndexOf("|") > -1)
									AcAmt = AcAmt.substring(0, AcAmt.length()-1);
								
								if(!"".equals(AcCcy == null ? "" : AcCcy) && AcCcy.lastIndexOf("|") > -1)
									AcCcy = AcCcy.substring(0, AcCcy.length()-1);
								
								if(!"".equals(TrnRefno == null ? "" : TrnRefno) && TrnRefno.lastIndexOf("|") > -1)
									TrnRefno = TrnRefno.substring(0, TrnRefno.length()-1);
									
								if(!"".equals(EventSrno == null ? "" : EventSrno) && EventSrno.lastIndexOf("|") > -1)
									EventSrno = EventSrno.substring(0, EventSrno.length()-1);
									
								if(!"".equals(AmtTag == null ? "" : AmtTag) && AmtTag.lastIndexOf("|") > -1)
									AmtTag = AmtTag.substring(0, AmtTag.length()-1);
									
								if(!"".equals(FcyAmt == null ? "" : FcyAmt) && FcyAmt.lastIndexOf("|") > -1)
									FcyAmt = FcyAmt.substring(0, FcyAmt.length()-1);
									
								if(!"".equals(AcBranch == null ? "" : AcBranch) && AcBranch.lastIndexOf("|") > -1)
									AcBranch = AcBranch.substring(0, AcBranch.length()-1);
									
								if(!"".equals(AcNo == null ? "" : AcNo) && AcNo.lastIndexOf("|") > -1)
									AcNo = AcNo.substring(0, AcNo.length()-1);
									
								if(!"".equals(DrCrIndicator == null ? "" : DrCrIndicator) && DrCrIndicator.lastIndexOf("|") > -1)
									DrCrIndicator = DrCrIndicator.substring(0, DrCrIndicator.length()-1);
									
								if(!"".equals(LcyAmt == null ? "" : LcyAmt) && LcyAmt.lastIndexOf("|") > -1)
									LcyAmt = LcyAmt.substring(0, LcyAmt.length()-1);	
									
								if(!"".equals(TrnCode == null ? "" : TrnCode) && TrnCode.lastIndexOf("|") > -1)
									TrnCode = TrnCode.substring(0, TrnCode.length()-1);
									
								if(!"".equals(IsReversal == null ? "" : IsReversal) && IsReversal.lastIndexOf("|") > -1)
									IsReversal = IsReversal.substring(0, IsReversal.length()-1);
																
								Logger.log("IsReversal : " + IsReversal + "\n AcAmt : " + AcAmt + "\n AcCcy : " + AcCcy, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
																
								ArrayList xmlParseData = new ArrayList();
								
								xmlParseData.add(requestDto.getGroupId()); // groupId 	0 
								xmlParseData.add(requestDto.getUserId());	//userId 1
								xmlParseData.add(requestDto.getUserId());	//loginId 2
								xmlParseData.add(requestDto.getTxnRefNo());	//txnRefNo	3
								xmlParseData.add(ReferenceNo); //ReferenceNoCHR	4
								xmlParseData.add(Branch); //BranchCHR 5	
								xmlParseData.add(SourceCode); //SourceCodeCHR 6
								xmlParseData.add(HostCode);	//HostCodeCHR 7
								xmlParseData.add(UserId); //UserIdCHR 8	
								xmlParseData.add(MakerDtTm); //MakerDtTmCHR 9
								xmlParseData.add(AuthId); //AuthIdCHR 10
								xmlParseData.add(SourceReference); //SourceReferenceCHR 11
								xmlParseData.add(UserReference); //UserReferenceCHR 12
								xmlParseData.add(NetworkCode); //NetworkCodeCHR 13
								xmlParseData.add(PaymentType); //PaymentTypeCHR	14 
								xmlParseData.add(PaymentTxnType); //PaymentTxnTypeCHR 15
								xmlParseData.add(TransferType); //TransferTypeCHR 16
								xmlParseData.add(Channel); //ChannelCHR 17	
								xmlParseData.add(Customer); //CustomerCHR 18
								xmlParseData.add(QueueCode); //QueueCodeCHR	 19
								xmlParseData.add(Status); //StatusCHR 20
								xmlParseData.add(EndToEndId); //EndToEndIdCI 21
								xmlParseData.add(InstructionDt); //InstructionDtCI 22
								xmlParseData.add(CrValDt); //CrValDtCI 23
								xmlParseData.add(DrValDt); //DrValDtCI 24
								xmlParseData.add(ActvnDt); //ActvnDtCI 25
								xmlParseData.add(OrigValDate); //OrigValDateCI 26
								xmlParseData.add(ServiceLevelCd); //ServiceLevelCdCI 27
								xmlParseData.add(BankOperCd); //BankOperCdCI 28
								xmlParseData.add(isGPI); //isGPICI 29
								xmlParseData.add(Nm); //Nm1CI 30
								xmlParseData.add(AdrLine1); //AdrLine1CI  31
								xmlParseData.add(NmDBTRAcc); //NmDBTRAccCI 32
								xmlParseData.add(OtherId); //OtherIdCI 33
								xmlParseData.add(Ccy); //CcyCI 34
								xmlParseData.add(AccountCtry); //AccountCtryCI 35
								xmlParseData.add(OtherId2); //OtherId2CI 36
								xmlParseData.add(Ccy2); //Ccy2CI 37
								xmlParseData.add(TrnRefno); //TrnRefnoACC 38
								xmlParseData.add(EventSrno); //EventSrnoACC 39
								xmlParseData.add(AmtTag); //AmtTagACC 40
								xmlParseData.add(AcCcy); //AcCcyACC 41
								xmlParseData.add(AcAmt); //AcAmtACC 42
								xmlParseData.add(FcyAmt); //AcBranchACC 43
								xmlParseData.add(AcBranch); //AcNoACC 44
								xmlParseData.add(AcNo); //DrCrIndicatorACC 45
								xmlParseData.add(DrCrIndicator); //DrCrIndicatorACC 46
								xmlParseData.add(LcyAmt); //LcyAmtACC 47
								xmlParseData.add(TrnCode); //TrnCodeACC 48
								xmlParseData.add(IsReversal); //IsReversalACC 49
								xmlParseData.add(requestDto.getUserId()); //IsReversalACC 50
								xmlParseData.add(txnStatus); //txnStatus 51
								xmlParseData.add(gpiUetr); //gpiUetr 52
								
								Logger.log("xmlParseData arraylist :" + xmlParseData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
								
								int insResult = -1;

								try
								{
									insResult = intgCntrl.addOBPMDTxnDetails(xmlParseData);
									
									Logger.log("Txn Details insResult : " + insResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
								}
								catch(Throwable t)
								{
									Logger.log("Error: in calling method addOBPMDtl : ", "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL,requestDto.getGroupId());
								}								
							}
							catch(Throwable t)
							{
								Logger.log("Error in parsing XML Inner catch : ", "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL,requestDto.getGroupId());
							}
						}
						catch (Throwable t) 
						{
							Logger.log("Error in parsing XML Outer catch : ", "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL,requestDto.getGroupId());							
						}
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> singlepayout(AUBankSinglepayoutReqDTO requestDto) 
	{
		String apiname = "SINGLEPAYOUT", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", dbtrAccoThrId = "", inputChrgAcNo = "", dbtracctiban = "", drAcBrn = "", inputChrgAcBrn = "", inputChrgCcy = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setSourceCode(propMap.get("sourceCode") == null ? "" : propMap.get("sourceCode"));
					requestDto.setHostCode(propMap.get("hostCode") == null ? "" : propMap.get("hostCode"));
					requestDto.setTxnBranch(propMap.get("txnBranch") == null ? "" : propMap.get("txnBranch"));
					requestDto.setTransferType(propMap.get("transferType") == null ? "" : propMap.get("transferType"));
					requestDto.setPrefundedPayments(propMap.get("prefundedPayments") == null ? "" : propMap.get("prefundedPayments"));
					requestDto.setMakerId(propMap.get("makerId") == null ? "" : propMap.get("makerId"));
					requestDto.setLclinstrmprtry(propMap.get("lclinstrmprtry") == null ? "" : propMap.get("lclinstrmprtry"));
					requestDto.setSvclvlprtry(propMap.get("svclvlprtry") == null ? "" : propMap.get("svclvlprtry"));
					requestDto.setRemitterType(propMap.get("remitterType") == null ? "" : propMap.get("remitterType"));
					requestDto.setBeneficiaryType(propMap.get("beneficiaryType") == null ? "" : propMap.get("beneficiaryType"));
					
					requestDto.setFieldLabelRemarks(propMap.get("fieldLabelRemarks") == null ? "" : propMap.get("fieldLabelRemarks"));
					requestDto.setFieldValueRemarks(propMap.get("fieldValueRemarks") == null ? "" : propMap.get("fieldValueRemarks"));
					requestDto.setFieldLabel15CAForm(propMap.get("fieldLabel15CAForm") == null ? "" : propMap.get("fieldLabel15CAForm"));
					requestDto.setFieldValue15CAForm(propMap.get("fieldValue15CAForm") == null ? "" : propMap.get("fieldValue15CAForm"));
					requestDto.setFieldLabelUltimateService(propMap.get("fieldLabelUltimateService") == null ? "" : propMap.get("fieldLabelUltimateService"));
					
					recvMicr = propMap.get("recvr_"+requestDto.getInstdamtccy()) == null ? "" : propMap.get("recvr_"+requestDto.getInstdamtccy());
					//inputChrgAcNo = propMap.get("inputChrgAcNo") == null ? "" : propMap.get("inputChrgAcNo");
					//dbtrAccoThrId = propMap.get("dbtrAccoThrId") == null ? "" : propMap.get("dbtrAccoThrId");
					//dbtracctiban = propMap.get("dbtracctiban") == null ? "" : propMap.get("dbtracctiban");
					drAcBrn = propMap.get("drAcBrn") == null ? "" : propMap.get("drAcBrn");
					inputChrgAcBrn = propMap.get("inputChrgAcBrn") == null ? "" : propMap.get("inputChrgAcBrn");
					inputChrgCcy = propMap.get("inputChrgCcy") == null ? "" : propMap.get("inputChrgCcy");
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			if(null != recvMicr && !"".equals(recvMicr))
				requestDto.setRecvr(recvMicr);

			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			/*	
			if("NEFT".equalsIgnoreCase(requestDto.getPaymentMode()))
			{
				requestDto.setDbtraccothrid((dbtrAccoThrId == null ? "" : dbtrAccoThrId).trim());
				//requestDto.setDbtracctiban((dbtracctiban == null ? "" : dbtracctiban).trim());
				requestDto.setDbtracctiban((requestDto.getCustomerNo() == null ? "" : requestDto.getCustomerNo()).trim());
			}
			*/
					
			reqValueList.add((requestDto.getSourceCode() == null ? "" : requestDto.getSourceCode()).trim());	//sourceCode	
			reqValueList.add((requestDto.getHostCode() == null ? "" : requestDto.getHostCode()).trim());		//hostCode	
			reqValueList.add((requestDto.getTxnBranch() == null ? "" : requestDto.getTxnBranch()).trim());		//txnBranch
			reqValueList.add((requestDto.getCredttm() == null ? "" : requestDto.getCredttm()).trim());							//txnBranch
			reqValueList.add((requestDto.getTransferType() == null ? "" : requestDto.getTransferType()).trim());				//transferType
			reqValueList.add((requestDto.getCustomerNo() == null ? "" : requestDto.getCustomerNo()).trim());					//customerNo
			reqValueList.add((requestDto.getPrefundedPayments() == null ? "" : requestDto.getPrefundedPayments()).trim());		//prefundedPayments
			reqValueList.add((requestDto.getMakerId() == null ? "" : requestDto.getMakerId()).trim());							//makerId
			reqValueList.add((requestDto.getRecvr() == null ? "" : requestDto.getRecvr()).trim());								//recvr
			
			reqValueList.add((requestDto.getInstrid() == null ? "" : requestDto.getInstrid()).trim());							//instrid
			reqValueList.add((requestDto.getCdtraccothrid() == null ? "" : requestDto.getCdtraccothrid()).trim());				//cdtraccothrid
			reqValueList.add((requestDto.getCdtraccccy() == null ? "" : requestDto.getCdtraccccy()).trim());					//cdtraccccy
			reqValueList.add((requestDto.getInstdamt() == null ? "" : requestDto.getInstdamt()).trim());						//instdamt
			reqValueList.add((requestDto.getInstdamtccy() == null ? "" : requestDto.getInstdamtccy()).trim());					//instdamtccy
			reqValueList.add((requestDto.getCdtrnm() == null ? "" : requestDto.getCdtrnm()).trim());							//cdtrnm
			reqValueList.add((requestDto.getCdtradrline1() == null ? "" : requestDto.getCdtradrline1()).trim());				//cdtradrline1
			reqValueList.add((requestDto.getCdtradrline2() == null ? "" : requestDto.getCdtradrline2()).trim());				//cdtradrline2
			reqValueList.add((requestDto.getCdtradrline3() == null ? "" : requestDto.getCdtradrline3()).trim());				//cdtradrline3
			reqValueList.add((requestDto.getCdtradrline4() == null ? "" : requestDto.getCdtradrline4()).trim());				//cdtradrline4
			reqValueList.add((requestDto.getCdtrtwnnm() == null ? "" : requestDto.getCdtrtwnnm()).trim());						//cdtrtwnnm
			reqValueList.add((requestDto.getCdtrctry() == null ? "" : requestDto.getCdtrctry()).trim());						//cdtrctry
			reqValueList.add((requestDto.getXchgrate() == null ? "" : requestDto.getXchgrate()).trim());						//xchgrate
			reqValueList.add((requestDto.getEqvtamt() == null ? "" : requestDto.getEqvtamt()).trim());										//eqvtamt
			reqValueList.add((requestDto.getCdtracctiban() == null ? "" : requestDto.getCdtracctiban()).trim());							//cdtracctiban
			reqValueList.add((requestDto.getCdtragtbicfi() == null ? "" : requestDto.getCdtragtbicfi()).trim());							//cdtragtbicfi
			reqValueList.add((requestDto.getIntrmyagt1adrline1() == null ? "" : requestDto.getIntrmyagt1adrline1()).trim());				//intrmyagt1adrline1
			reqValueList.add((requestDto.getIntrmyagt1adrline2() == null ? "" : requestDto.getIntrmyagt1adrline2()).trim());				//intrmyagt1adrline2
			reqValueList.add((requestDto.getIntrmyagt1adrline3() == null ? "" : requestDto.getIntrmyagt1adrline3()).trim());				//intrmyagt1adrline3
			reqValueList.add((requestDto.getIntrmyagt1adrline4() == null ? "" : requestDto.getIntrmyagt1adrline4()).trim());				//intrmyagt1adrline4
			reqValueList.add((requestDto.getIntrmyagt1bicfi() == null ? "" : requestDto.getIntrmyagt1bicfi()).trim());						//intrmyagt1bicfi
			reqValueList.add((requestDto.getIntrmyagt1ctry() == null ? "" : requestDto.getIntrmyagt1ctry()).trim());						//intrmyagt1ctry
			reqValueList.add((requestDto.getPurpcd() == null ? "" : requestDto.getPurpcd()).trim());										//purpcd
			reqValueList.add((requestDto.getPurpprtry() == null ? "" : requestDto.getPurpprtry()).trim());									//purpprtry
						
			reqValueList.add((requestDto.getReqdexctndt() == null ? "" : requestDto.getReqdexctndt()).trim());						//reqdexctndt
			reqValueList.add((requestDto.getDbtraccccy() == null ? "" : requestDto.getDbtraccccy()).trim());						//dbtraccccy
			reqValueList.add((requestDto.getDbtraccnm() == null ? "" : requestDto.getDbtraccnm()).trim());							//dbtraccnm
			reqValueList.add((requestDto.getChrgbr() == null ? "" : requestDto.getChrgbr()).trim());								//chrgbr
			if (requestDto.getProcessingPartner().contains("_NTB"))
			{
				reqValueList.add((requestDto.getCustomerNo() == null ? "" : requestDto.getCustomerNo()).trim());					//customerCIF
			}
			else
			{
				reqValueList.add((requestDto.getDbtracctiban() == null ? "" : requestDto.getDbtracctiban()).trim());					//dbtracctiban
			}
			
			reqValueList.add((requestDto.getDbtrnm() == null ? "" : requestDto.getDbtrnm()).trim());								//dbtrnm
			reqValueList.add((requestDto.getDbtradrline1() == null ? "" : requestDto.getDbtradrline1()).trim());					//dbtradrline1
			reqValueList.add((requestDto.getDbtradrline2() == null ? "" : requestDto.getDbtradrline2()).trim());					//dbtradrline2
			reqValueList.add((requestDto.getDbtradrline3() == null ? "" : requestDto.getDbtradrline3()).trim());					//dbtradrline3
			reqValueList.add((requestDto.getDbtradrline4() == null ? "" : requestDto.getDbtradrline4()).trim());					//dbtradrline4
			reqValueList.add((requestDto.getDbtrtwnnm() == null ? "" : requestDto.getDbtrtwnnm()).trim());							//dbtrtwnnm
			reqValueList.add((requestDto.getDbtrctry() == null ? "" : requestDto.getDbtrctry()).trim());							//dbtrctry
			reqValueList.add((requestDto.getDbtremailadr() == null ? "" : requestDto.getDbtremailadr()).trim());					//dbtremailadr
			if (requestDto.getProcessingPartner().contains("_NTB"))
			{
				reqValueList.add((requestDto.getDbtracctiban() == null ? "" : requestDto.getDbtracctiban()).trim());		//getDbtracctiban
			}
			else
			{
				reqValueList.add((requestDto.getDbtraccothrid() == null ? "" : requestDto.getDbtraccothrid()).trim());					//dbtraccothrid
			}
			
			reqValueList.add((requestDto.getDbtracctpcd() == null ? "" : requestDto.getDbtracctpcd()).trim());						//dbtracctpcd
			reqValueList.add((requestDto.getLclinstrmprtry() == null ? "" : requestDto.getLclinstrmprtry()).trim());				//lclinstrmprtry
			reqValueList.add((requestDto.getSvclvlprtry() == null ? "" : requestDto.getSvclvlprtry()).trim());						//svclvlprtry
			reqValueList.add((requestDto.getActivationDate() == null ? "" : requestDto.getActivationDate()).trim());				//activationDate
			reqValueList.add((requestDto.getAdditionalField1() == null ? "" : requestDto.getAdditionalField1()).trim());			//additionalField1
			reqValueList.add((requestDto.getAdditionalField2() == null ? "" : requestDto.getAdditionalField2()).trim());			//additionalField2
			reqValueList.add((requestDto.getAdditionalField3() == null ? "" : requestDto.getAdditionalField3()).trim());			//additionalField3
			reqValueList.add((requestDto.getAdditionalField4() == null ? "" : requestDto.getAdditionalField4()).trim());			//additionalField4
			reqValueList.add((requestDto.getAdditionalField5() == null ? "" : requestDto.getAdditionalField5()).trim());			//additionalField5
			reqValueList.add((requestDto.getAdditionalField6() == null ? "" : requestDto.getAdditionalField6()).trim());			//additionalField6
			reqValueList.add((requestDto.getAdditionalField7() == null ? "" : requestDto.getAdditionalField7()).trim());			//additionalField7
			reqValueList.add((requestDto.getAdditionalField8() == null ? "" : requestDto.getAdditionalField8()).trim());			//additionalField8
			reqValueList.add((requestDto.getMerchantUserIdentity() == null ? "" : requestDto.getMerchantUserIdentity()).trim());	//merchantUserIdentity
			reqValueList.add((requestDto.getRemitterPAN() == null ? "" : requestDto.getRemitterPAN()).trim());						//remitterPAN
			reqValueList.add((requestDto.getAadharSeedingStatus() == null ? "" : requestDto.getAadharSeedingStatus()).trim());		//aadharSeedingStatus
			reqValueList.add((requestDto.getItDeclaration() == null ? "" : requestDto.getItDeclaration()).trim());					//declaration
			reqValueList.add((requestDto.getDbtrclrsysmmbid() == null ? "" : requestDto.getDbtrclrsysmmbid()).trim());				//dbtrclrsysmmbid
			reqValueList.add((requestDto.getBeneficiaryType() == null ? "" : requestDto.getBeneficiaryType()).trim());				//beneficiaryType
			reqValueList.add((requestDto.getIntermsortcode() == null ? "" : requestDto.getIntermsortcode()).trim());				//intermsortcode
			reqValueList.add((requestDto.getTcsAmount() == null ? "" : requestDto.getTcsAmount()).trim());							//tcsAmount
			reqValueList.add((requestDto.getLRSUtilizedAmt() == null ? "" : requestDto.getLRSUtilizedAmt()).trim());				//lRSUtilizedAmt
			reqValueList.add((requestDto.getEnhancedLRSLimit() == null ? "" : requestDto.getEnhancedLRSLimit()).trim());			//enhancedLRSLimit
			reqValueList.add((requestDto.getTxnFee() == null ? "" : requestDto.getTxnFee()).trim());								//txnFee
			reqValueList.add((requestDto.getCurrencyConversionTax() == null ? "" : requestDto.getCurrencyConversionTax()).trim());	//currencyConversionTax
			reqValueList.add((requestDto.getRemitterType() == null ? "" : requestDto.getRemitterType()).trim());					//remitterType
			reqValueList.add((requestDto.getForeignBankCharges() == null ? "" : requestDto.getForeignBankCharges()).trim());		//foreignBankCharges
			reqValueList.add((requestDto.getGstOnCharges() == null ? "" : requestDto.getGstOnCharges()).trim());					//gstOnCharges
			reqValueList.add((requestDto.getTotalTcsTaxableAmount() == null ? "" : requestDto.getTotalTcsTaxableAmount()).trim());	//totalTcsTaxableAmount
			reqValueList.add((requestDto.getLclinstrmcd() == null ? "" : requestDto.getLclinstrmcd()).trim());						//lclinstrmcd
			reqValueList.add((requestDto.getCtgypurpcd() == null ? "" : requestDto.getCtgypurpcd()).trim());						//ctgypurpcd
			
			reqValueList.add((requestDto.getSndrChgCcy1() == null ? "" : requestDto.getSndrChgCcy1()).trim());						//sndrChgCcy1
			reqValueList.add((requestDto.getSndrChgAmt1() == null ? "" : requestDto.getSndrChgAmt1()).trim());						//sndrChgAmt1
			reqValueList.add((requestDto.getSndrChgCcy2() == null ? "" : requestDto.getSndrChgCcy2()).trim());						//sndrChgCcy2
			reqValueList.add((requestDto.getSndrChgAmt2() == null ? "" : requestDto.getSndrChgAmt2()).trim());						//sndrChgAmt2
			reqValueList.add((requestDto.getSndrChgCcy3() == null ? "" : requestDto.getSndrChgCcy3()).trim());						//sndrChgCcy3
			reqValueList.add((requestDto.getSndrChgAmt3() == null ? "" : requestDto.getSndrChgAmt3()).trim());						//sndrChgAmt3
			reqValueList.add((requestDto.getSndrChgCcy4() == null ? "" : requestDto.getSndrChgCcy4()).trim());						//sndrChgCcy4
			reqValueList.add((requestDto.getSndrChgAmt4() == null ? "" : requestDto.getSndrChgAmt4()).trim());						//sndrChgAmt4
			reqValueList.add((requestDto.getSndrChgCcy5() == null ? "" : requestDto.getSndrChgCcy5()).trim());						//sndrChgCcy5
			reqValueList.add((requestDto.getSndrChgAmt5() == null ? "" : requestDto.getSndrChgAmt5()).trim());						//sndrChgAmt5
			reqValueList.add((requestDto.getSndrChgCcy6() == null ? "" : requestDto.getSndrChgCcy6()).trim());						//sndrChgCcy6
			reqValueList.add((requestDto.getSndrChgAmt6() == null ? "" : requestDto.getSndrChgAmt6()).trim());						//sndrChgAmt6
			reqValueList.add((requestDto.getSndrToRcvrInfo1() == null ? "" : requestDto.getSndrToRcvrInfo1()).trim());				//sndrToRcvrInfo1
			
			reqValueList.add((requestDto.getFieldLabelRemarks() == null ? "" : requestDto.getFieldLabelRemarks()).trim());				//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldValueRemarks() == null ? "" : requestDto.getFieldValueRemarks()).trim());				//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldLabel15CAForm() == null ? "" : requestDto.getFieldLabel15CAForm()).trim());			//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldValue15CAForm() == null ? "" : requestDto.getFieldValue15CAForm()).trim());			//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldLabelUltimateService() == null ? "" : requestDto.getFieldLabelUltimateService()).trim());			//sndrToRcvrInfo1
			reqValueList.add((requestDto.getFieldValueUltimateService() == null ? "" : requestDto.getFieldValueUltimateService()).trim());			//sndrToRcvrInfo1
			
			reqValueList.add((requestDto.getFieldLabel15CA() == null ? "" : requestDto.getFieldLabel15CA()).trim());			
			reqValueList.add((requestDto.getFieldValue15CA() == null ? "" : requestDto.getFieldValue15CA()).trim());			
			reqValueList.add((requestDto.getFieldLabelTRANSACTION_TYPE() == null ? "" : requestDto.getFieldLabelTRANSACTION_TYPE()).trim());
			reqValueList.add((requestDto.getFieldValueTRANSACTION_TYPE() == null ? "" : requestDto.getFieldValueTRANSACTION_TYPE()).trim());
			reqValueList.add((requestDto.getFieldLabel15CB() == null ? "" : requestDto.getFieldLabel15CB()).trim());
			reqValueList.add((requestDto.getFieldValue15CB() == null ? "" : requestDto.getFieldValue15CB()).trim());
			reqValueList.add((requestDto.getFieldLabelCUSTOMER_TYPE() == null ? "" : requestDto.getFieldLabelCUSTOMER_TYPE()).trim());
			reqValueList.add((requestDto.getFieldValueCUSTOMER_TYPE() == null ? "" : requestDto.getFieldValueCUSTOMER_TYPE()).trim());			
			
			reqValueList.add((requestDto.getRmtinfustrd1() == null ? "" : requestDto.getRmtinfustrd1()).trim());			//rmtinfustrd1
			reqValueList.add((requestDto.getRmtinfustrd2() == null ? "" : requestDto.getRmtinfustrd2()).trim());			//rmtinfustrd2
			reqValueList.add((requestDto.getRmtinfustrd3() == null ? "" : requestDto.getRmtinfustrd3()).trim());			//rmtinfustrd3
			reqValueList.add((requestDto.getRmtinfustrd4() == null ? "" : requestDto.getRmtinfustrd4()).trim());			//rmtinfustrd4
			
			reqValueList.add((requestDto.getCdtragtaccothrid() == null ? "" : requestDto.getCdtragtaccothrid()).trim());	//cdtragtaccothrid
			reqValueList.add((requestDto.getLrsTaxRule() == null ? "" : requestDto.getLrsTaxRule()).trim());				//lrsTaxRule
			reqValueList.add((requestDto.getLrsApplication() == null ? "" : requestDto.getLrsApplication()).trim());		// 110: lrsApplication
			reqValueList.add((requestDto.getUtrno1() == null ? "" : requestDto.getUtrno1()).trim());		// 111 getUtrno1
			reqValueList.add((requestDto.getUtrno2() == null ? "" : requestDto.getUtrno2()).trim());		// 112 getUtrno2
			reqValueList.add((requestDto.getUtrno3() == null ? "" : requestDto.getUtrno3()).trim());		// 113 getUtrno3


			/*
			if("NEFT".equalsIgnoreCase(requestDto.getPaymentMode()))
				reqValueList.add((inputChrgAcNo == null ? "" : inputChrgAcNo).trim()); //inputChrgAcNo
			else
				reqValueList.add((requestDto.getDbtracctiban() == null ? "" : requestDto.getDbtracctiban()).trim());		//inputChrgAcNo
			*/
			reqValueList.add((drAcBrn == null ? "" : drAcBrn).trim());					//drAcBrn
			reqValueList.add((inputChrgAcBrn == null ? "" : inputChrgAcBrn).trim());	//inputChrgAcBrn
			reqValueList.add((inputChrgCcy == null ? "" : inputChrgCcy).trim());		//inputChrgCcy
			reqValueList.add((requestDto.getRgltryrptginf1() == null ? "" : requestDto.getRgltryrptginf1()).trim());	//rgltryrptginf1
			reqValueList.add((requestDto.getRgltryrptginf2() == null ? "" : requestDto.getRgltryrptginf2()).trim());	//rgltryrptginf2
			reqValueList.add((requestDto.getRgltryrptginf3() == null ? "" : requestDto.getRgltryrptginf3()).trim());	//rgltryrptginf3
			reqValueList.add((requestDto.getIntermidatotry() == null ? "" : requestDto.getIntermidatotry()).trim());	//intrmyagt1accothrid 120
			reqValueList.add((requestDto.getCdtragtclrsysidcd() == null ? "" : requestDto.getCdtragtclrsysidcd()).trim());	//cdtragtclrsysidcd 121
			reqValueList.add((requestDto.getCdtragtclrsysmmbid() == null ? "" : requestDto.getCdtragtclrsysmmbid()).trim());	//cdtragtclrsysmmbid 122

			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();

			if(null != api.getRequestBody() && !"".equals(requestDto.getProcessingPartner() == null ? "" : requestDto.getProcessingPartner()) && !(requestDto.getProcessingPartner().toUpperCase().trim().indexOf("_NTB") > -1))
			{
				try
				{
					org.json.JSONObject jsonObject = new org.json.JSONObject(api.getRequestBody() == null ? "" : api.getRequestBody());
					
					jsonObject.getJSONObject("txnDet").getJSONObject("custcrdtrfinitPmtinfDto").remove("drAcBrn");
					jsonObject.getJSONObject("txnDet").getJSONObject("custcrdtrfinitPmtinfDto").remove("inputChrgAcBrn");
					jsonObject.getJSONObject("txnDet").getJSONObject("custcrdtrfinitPmtinfDto").remove("inputChrgCcy");
					 
					if(null != jsonObject)
						api.setRequestBody(jsonObject.toString().trim());
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling setRequestBodyData : ", "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "", txnDetail = "";
					
					if(tempRespMap != null)
					{
						String MSGSTATUS = (String)tempRespMap.get("MSGSTATUS") == null ? "" : (String)tempRespMap.get("MSGSTATUS");
						String txnrefno = (String)tempRespMap.get("txnrefno") == null ? "" : (String)tempRespMap.get("txnrefno");
						String sourceCode = (String)tempRespMap.get("sourceCode") == null ? "" : (String)tempRespMap.get("sourceCode");
						String endtoendid = (String)tempRespMap.get("endtoendid") == null ? "" : (String)tempRespMap.get("endtoendid");
						String instrid = (String)tempRespMap.get("instrid") == null ? "" : (String)tempRespMap.get("instrid");
						String TXNID = (String)tempRespMap.get("TXNID") == null ? "" : (String)tempRespMap.get("TXNID");
						String resp = (String)tempRespMap.get("resp") == null ? "" : (String)tempRespMap.get("resp");

						if("SUCCESS".equals(MSGSTATUS == null ? "" : MSGSTATUS))
						{
							status = "S";
						}
						
						respMap.put("txnrefno", txnrefno);						
						respMap.put("endtoendid", endtoendid);						
						respMap.put("sourceCode", sourceCode);						
						respMap.put("instrid", instrid);						
						respMap.put("TXNID", TXNID);						
						respMap.put("resp", resp);						
						respMap.put("MSGSTATUS", MSGSTATUS);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn	
					insData.add(requestDto.getCustomerNo());	//12 customerId	
					
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					if("S".equalsIgnoreCase(status))
					{
						TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
					
						ArrayList txnData = new ArrayList();
						
						txnData.add(requestDto.getGroupId());	//0
						txnData.add(requestDto.getRgtn());		//1
						txnData.add("");	//2 partnerTransactionId
						txnData.add((String)respMap.get("txnrefno") == null ? "" : (String)respMap.get("txnrefno"));	//3 bankRefNo
						txnData.add((String)respMap.get("TXNID") == null ? "" : (String)respMap.get("TXNID"));			//4 partnerRefData
						txnData.add((String)respMap.get("sourceCode") == null ? "" : (String)respMap.get("sourceCode")); //5 refCode
						
						try
						{
							int updData = txnQueryCntrl.updateTransactionId(txnData);
						}
						catch(Throwable t)
						{	
							Logger.log("Error while calling updateTransactionId tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}
	
	public Map<String, String> singlepayoutNEFT(AUBankSinglepayoutReqDTO requestDto)
	{
		String apiname = "SINGLEPAYOUT_NEFT", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", recvMicr = "", Rmtinfustrd1 = "", dbtrAccoThrId = "", inputChrgAcNo = "", dbtracctiban = "", drAcBrn = "", inputChrgAcBrn = "", inputChrgCcy = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setEntityId(propMap.get("entityId") == null ? "" : propMap.get("entityId"));
					requestDto.setFunctionId(propMap.get("functionId") == null ? "" : propMap.get("functionId"));
					requestDto.setActionData(propMap.get("actionData") == null ? "" : propMap.get("actionData"));
					requestDto.setChannel(propMap.get("channel") == null ? "" : propMap.get("channel"));
					requestDto.setTransactionId(propMap.get("transactionId") == null ? "" : propMap.get("transactionId"));
					requestDto.setUserBranch(propMap.get("userBranch") == null ? "" : propMap.get("userBranch"));
					requestDto.setSourceCode(propMap.get("sourceCode") == null ? "" : propMap.get("sourceCode"));
					requestDto.setHostCode(propMap.get("hostCode") == null ? "" : propMap.get("hostCode"));
					requestDto.setTxnBranch(propMap.get("txnBranch") == null ? "" : propMap.get("txnBranch"));
					requestDto.setTransferType(propMap.get("transferType") == null ? "" : propMap.get("transferType"));
					requestDto.setPrefundedPayments(propMap.get("prefundedPayments") == null ? "" : propMap.get("prefundedPayments"));
					requestDto.setPmtType(propMap.get("pmtType") == null ? "" : propMap.get("pmtType"));
					requestDto.setNetworkCode(propMap.get("networkCode") == null ? "" : propMap.get("networkCode"));
					requestDto.setModuleId(propMap.get("moduleId") == null ? "" : propMap.get("moduleId"));
					requestDto.setUserId(propMap.get("userId") == null ? "" : propMap.get("userId"));
					
					
					recvMicr = propMap.get("recvr_"+requestDto.getInstdamtccy()) == null ? "" : propMap.get("recvr_"+requestDto.getInstdamtccy());
					dbtrAccoThrId = propMap.get("dbtrAccoThrId") == null ? "" : propMap.get("dbtrAccoThrId");
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			if(null != recvMicr && !"".equals(recvMicr))
				requestDto.setRecvr(recvMicr);

			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
				
			if("NEFT".equalsIgnoreCase(requestDto.getPaymentMode()))
			{
				requestDto.setDbtraccothrid((dbtrAccoThrId == null ? "" : dbtrAccoThrId).trim());
			}
			
			//Generate bookdate
	        LocalDate currentDate = LocalDate.now();
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	        String bookDate = currentDate.format(formatter);
				
			reqValueList.add((requestDto.getEntityId() == null ? "" : requestDto.getEntityId()).trim());
			reqValueList.add((requestDto.getFunctionId() == null ? "" : requestDto.getFunctionId()).trim());
			reqValueList.add((requestDto.getActionData() == null ? "" : requestDto.getActionData()).trim());
			reqValueList.add((requestDto.getModuleId() == null ? "" : requestDto.getModuleId()).trim());
			reqValueList.add((requestDto.getUserId() == null ? "" : requestDto.getUserId()).trim());
			reqValueList.add((requestDto.getHostCode() == null ? "" : requestDto.getHostCode()).trim());		//hostCode	
			reqValueList.add((requestDto.getSourceCode() == null ? "" : requestDto.getSourceCode()).trim());	//sourceCode
			reqValueList.add((requestDto.getChannel() == null ? "" : requestDto.getChannel()).trim());
			reqValueList.add((requestDto.getTransactionId() == null ? "" : requestDto.getTransactionId()).trim());
			reqValueList.add((requestDto.getUserBranch() == null ? "" : requestDto.getUserBranch()).trim());
			
			reqValueList.add((requestDto.getTxnBranch() == null ? "" : requestDto.getTxnBranch()).trim());		//txnBranch
			reqValueList.add(bookDate);																		//bookDate
			reqValueList.add((requestDto.getTxnRefNo() == null ? "" : requestDto.getTxnRefNo()).trim());		//TxnRefNo
			reqValueList.add((requestDto.getCustomerNo() == null ? "" : requestDto.getCustomerNo()).trim());
			reqValueList.add((requestDto.getNetworkCode() == null ? "" : requestDto.getNetworkCode()).trim());
			reqValueList.add((requestDto.getPmtType() == null ? "" : requestDto.getPmtType()).trim());
			reqValueList.add((requestDto.getSsiLabel() == null ? "" : requestDto.getSsiLabel()).trim());
			reqValueList.add((requestDto.getActivationDate() == null ? "" : requestDto.getActivationDate()).trim());
			reqValueList.add((requestDto.getRemarks() == null ? "" : requestDto.getRemarks()).trim());
			reqValueList.add((requestDto.getAuthStat() == null ? "" : requestDto.getAuthStat()).trim());
			
			reqValueList.add((requestDto.getMakerId() == null ? "" : requestDto.getMakerId()).trim());
			reqValueList.add((requestDto.getCheckerId() == null ? "" : requestDto.getCheckerId()).trim());
			reqValueList.add((requestDto.getMakerDtStamp() == null ? "" : requestDto.getMakerDtStamp()).trim());
			reqValueList.add((requestDto.getCheckerDtStamp() == null ? "" : requestDto.getCheckerDtStamp()).trim());
			reqValueList.add((requestDto.getPrefundedPayments() == null ? "" : requestDto.getPrefundedPayments()).trim());	//prefundedPayments
			reqValueList.add((requestDto.getFileRefNo() == null ? "" : requestDto.getFileRefNo()).trim());
			reqValueList.add((requestDto.getMsgid() == null ? "" : requestDto.getMsgid()).trim());	//sourceCode	
			reqValueList.add((requestDto.getTransferType() == null ? "" : requestDto.getTransferType()).trim());		//hostCode
			reqValueList.add((requestDto.getUtrno1() == null ? "" : requestDto.getUtrno1()).trim());		//hostCode
			reqValueList.add((requestDto.getDbtrnm() == null ? "" : requestDto.getDbtrnm()).trim());								//dbtrnm
			
			reqValueList.add((requestDto.getDbtradrline1() == null ? "" : requestDto.getDbtradrline1()).trim());					//dbtradrline1
			reqValueList.add((requestDto.getDbtradrline2() == null ? "" : requestDto.getDbtradrline2()).trim());					//dbtradrline2
			reqValueList.add((requestDto.getDbtradrline3() == null ? "" : requestDto.getDbtradrline3()).trim());					//dbtradrline3
			reqValueList.add((requestDto.getDbtradrline4() == null ? "" : requestDto.getDbtradrline4()).trim());
			reqValueList.add((requestDto.getDbtrmobnb() == null ? "" : requestDto.getDbtrmobnb()).trim());
			reqValueList.add((requestDto.getDbtremailadr() == null ? "" : requestDto.getDbtremailadr()).trim());
			reqValueList.add((requestDto.getDbtraccothrid() == null ? "" : requestDto.getDbtraccothrid()).trim());		//dbtremailadr
			reqValueList.add((requestDto.getDbtracctpcd() == null ? "" : requestDto.getDbtracctpcd()).trim());
			reqValueList.add((requestDto.getDbtraccnm() == null ? "" : requestDto.getDbtraccnm()).trim());	
			reqValueList.add((requestDto.getDbtracctpprtry() == null ? "" : requestDto.getDbtracctpprtry()).trim());	
			
			reqValueList.add((requestDto.getChrgbr() == null ? "" : requestDto.getChrgbr()).trim());		//dbtraccnm
			reqValueList.add((requestDto.getCtgypurpcd() == null ? "" : requestDto.getCtgypurpcd()).trim());										//purpcd
			reqValueList.add((requestDto.getCtgypurpprtry() == null ? "" : requestDto.getCtgypurpprtry()).trim());		
			reqValueList.add((requestDto.getInstrprty() == null ? "" : requestDto.getInstrprty()).trim());		//recvr//purpprtry
			reqValueList.add((requestDto.getReqdexctndt() == null ? "" : requestDto.getReqdexctndt()).trim());		//recvr//purpprtry
			reqValueList.add((requestDto.getRmtinfustrd1() == null ? "" : requestDto.getRmtinfustrd1()).trim());		//recvr//purpprtry
			reqValueList.add((requestDto.getRmtinfustrd2() == null ? "" : requestDto.getRmtinfustrd2()).trim());		//recvr//purpprtry
			reqValueList.add((requestDto.getRmtinfustrd3() == null ? "" : requestDto.getRmtinfustrd3()).trim());		//recvr//purpprtry
			reqValueList.add((requestDto.getRmtinfustrd4() == null ? "" : requestDto.getRmtinfustrd4()).trim());		//recvr//purpprtry
			reqValueList.add((requestDto.getRmtinfustrd5() == null ? "" : requestDto.getRmtinfustrd5()).trim());		//recvr//purpprtry
		
			reqValueList.add((requestDto.getRmtinfustrd6() == null ? "" : requestDto.getRmtinfustrd6()).trim());		//recvr//purpprtry
			reqValueList.add((requestDto.getCdtragtclrsysmmbid() == null ? "" : requestDto.getCdtragtclrsysmmbid()).trim());		//recvr
			reqValueList.add((requestDto.getCdtragtnm() == null ? "" : requestDto.getCdtragtnm()).trim());		//recvr
			reqValueList.add((requestDto.getCdtrnm() == null ? "" : requestDto.getCdtrnm()).trim());							//cdtrnm
			reqValueList.add((requestDto.getCdtradrline1() == null ? "" : requestDto.getCdtradrline1()).trim());				//cdtradrline1
			reqValueList.add((requestDto.getCdtradrline2() == null ? "" : requestDto.getCdtradrline2()).trim());				//cdtradrline2
			reqValueList.add((requestDto.getCdtradrline3() == null ? "" : requestDto.getCdtradrline3()).trim());				//cdtradrline3
			reqValueList.add((requestDto.getCdtradrline4() == null ? "" : requestDto.getCdtradrline4()).trim());				//cdtradrline4
			reqValueList.add((requestDto.getCdtraccothrid() == null ? "" : requestDto.getCdtraccothrid()).trim());				//cdtraccothrid
			reqValueList.add((requestDto.getCdtracctpcd() == null ? "" : requestDto.getCdtracctpcd()).trim());							//instrid
			
			reqValueList.add((requestDto.getCdtracctpprtry() == null ? "" : requestDto.getCdtracctpprtry()).trim());							//instrid
			reqValueList.add((requestDto.getInstrid() == null ? "" : requestDto.getInstrid()).trim());							//instrid
			reqValueList.add((requestDto.getEndtoendid() == null ? "" : requestDto.getEndtoendid()).trim());							//instrid
			reqValueList.add((requestDto.getInstdamt() == null ? "" : requestDto.getInstdamt()).trim());						//instdamt
			reqValueList.add((requestDto.getInstdamtccy() == null ? "" : requestDto.getInstdamtccy()).trim());					//instdamtccy
			reqValueList.add((requestDto.getInstrforcdtragtcd() == null ? "" : requestDto.getInstrforcdtragtcd()).trim());					//instdamtccy
			reqValueList.add((requestDto.getInstrforcdtragtinstrinf() == null ? "" : requestDto.getInstrforcdtragtinstrinf()).trim());					//instdamtccy
		
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();

			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					JSONObject jsonObject = new JSONObject(res);
			        String MSGSTATUS = "", TXNID = "", respCode = "", respDesc = "";

			        try
			        {
			        	MSGSTATUS = jsonObject.getString("MSGSTATUS") == null ? "" : jsonObject.getString("MSGSTATUS");
				        TXNID =   jsonObject.getString("TXNID") == null ? "" : jsonObject.getString("TXNID");
				        
				        JSONArray jsonArray = jsonObject.getJSONArray("resp");
				        JSONObject resp = jsonArray.getJSONObject(0);	       
				        respCode = resp.getString("respCode") == null ? "" : resp.getString("respCode");
				        respDesc = resp.getString("respDesc") == null ? "" : resp.getString("respDesc");
			        }
			        catch(Throwable t)
					{
						Logger.log("Error while parsing api response " + t, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
			        
			        if("SUCCESS".equals(MSGSTATUS == null ? "" : MSGSTATUS))
					{
						status = "S";
					}
			        else
			        {
			        	status = "F";
			        }
										
					respMap.put("respCode", respCode);						
					respMap.put("respDesc", respDesc);						
					respMap.put("TXNID", TXNID);						
					respMap.put("resp", respDesc);						
					respMap.put("MSGSTATUS", MSGSTATUS);
			        		        				
					
					
					String errorMsg = "", txnDetail = "";
					
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn	
					insData.add(requestDto.getCustomerNo());	//12 customerId	
					
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					if("S".equalsIgnoreCase(status))
					{
						TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
					
						ArrayList txnData = new ArrayList();
						
						txnData.add(requestDto.getGroupId());	//0
						txnData.add(requestDto.getRgtn());		//1
						txnData.add("");	//2 partnerTransactionId
						txnData.add((String)respMap.get("txnrefno") == null ? "" : (String)respMap.get("txnrefno"));	//3 bankRefNo
						txnData.add((String)respMap.get("TXNID") == null ? "" : (String)respMap.get("TXNID"));			//4 partnerRefData
						txnData.add((String)respMap.get("sourceCode") == null ? "" : (String)respMap.get("sourceCode")); //5 refCode
						
						try
						{
							int updData = txnQueryCntrl.updateTransactionId(txnData);
						}
						catch(Throwable t)
						{	
							Logger.log("Error while calling updateTransactionId tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> aadharGenerateOTP(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "AADHAR_GENERATE_OTP", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setRun_mode((propMap.get("run_mode") == null ? "" : propMap.get("run_mode")).trim());
					requestDto.setActor_type((propMap.get("actor_type") == null ? "" : propMap.get("actor_type")).trim());
					requestDto.setUser_handle_type((propMap.get("user_handle_type") == null ? "" : propMap.get("user_handle_type")).trim());
					requestDto.setFunction_code((propMap.get("function_code") == null ? "" : propMap.get("function_code")).trim());
					requestDto.setFunction_sub_code((propMap.get("function_sub_code") == null ? "" : propMap.get("function_sub_code")).trim());
					requestDto.setOperation_mode((propMap.get("operation_mode") == null ? "" : propMap.get("operation_mode")).trim());
					requestDto.setNotification_channel((propMap.get("notification_channel") == null ? "" : propMap.get("notification_channel")).trim());
					requestDto.setEnvironment((propMap.get("environment") == null ? "" : propMap.get("environment")).trim());
					requestDto.setPurpose((propMap.get("purpose") == null ? "" : propMap.get("purpose")).trim());
					requestDto.setRemark((propMap.get("remark") == null ? "" : propMap.get("remark")).trim());
					requestDto.setClient_code((propMap.get("client_code") == null ? "" : propMap.get("client_code")).trim());
					requestDto.setSub_client_code((propMap.get("sub_client_code") == null ? "" : propMap.get("sub_client_code")).trim());
					requestDto.setReq_channel((propMap.get("req_channel") == null ? "" : propMap.get("req_channel")).trim());
					requestDto.setChannel_version((propMap.get("channel_version") == null ? "" : propMap.get("channel_version")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getSub_client_code() == null ? "" : requestDto.getSub_client_code());		//sub_client_code	
			reqValueList.add(requestDto.getActor_type() == null ? "" : requestDto.getActor_type());					//actor_type	
			reqValueList.add(requestDto.getReq_channel() == null ? "" : requestDto.getReq_channel());				//channel	
			reqValueList.add(requestDto.getOperation_mode() == null ? "" : requestDto.getOperation_mode());			//operation_mode	
			reqValueList.add(requestDto.getChannel_code() == null ? "" : requestDto.getChannel_code());				//channel_code	
			reqValueList.add(requestDto.getChannel_version() == null ? "" : requestDto.getChannel_version());		//channel_version	
			reqValueList.add(requestDto.getFunction_sub_code() == null ? "" : requestDto.getFunction_sub_code());	//function_sub_code	
			reqValueList.add(requestDto.getFunction_code() == null ? "" : requestDto.getFunction_code());			//function_code	
			reqValueList.add(requestDto.getRun_mode() == null ? "" : requestDto.getRun_mode());						//run_mode	
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());			//requestId	
			reqValueList.add(requestDto.getStan() == null ? "" : requestDto.getStan());								//stan	
			reqValueList.add(requestDto.getUser_handle_value() == null ? "" : requestDto.getUser_handle_value());	//user_handle_value	
			reqValueList.add(requestDto.getClient_ip() == null ? "" : requestDto.getClient_ip());					//client_ip	
			reqValueList.add(requestDto.getLocation() == null ? "" : requestDto.getLocation());						//location	
			reqValueList.add(requestDto.getUser_handle_type() == null ? "" : requestDto.getUser_handle_type());		//user_handle_type	
			reqValueList.add(requestDto.getClient_code() == null ? "" : requestDto.getClient_code());				//client_code	
			reqValueList.add(requestDto.getTransmission_datetime() == null ? "" : requestDto.getTransmission_datetime());	//transmission_datetime	
			reqValueList.add(requestDto.getNotification_channel() == null ? "" : requestDto.getNotification_channel());	//notification_channel	
			reqValueList.add(requestDto.getClient_ref_number() == null ? "" : requestDto.getClient_ref_number());	//client_ref_number	
			reqValueList.add(requestDto.getUid() == null ? "" : requestDto.getUid());								//uid	
			reqValueList.add(requestDto.getEnvironment() == null ? "" : requestDto.getEnvironment());				//environment	
			reqValueList.add(requestDto.getPurpose() == null ? "" : requestDto.getPurpose());						//purpose	
			reqValueList.add(requestDto.getRemark() == null ? "" : requestDto.getRemark());							//remark	
			reqValueList.add(requestDto.getConsent() == null ? "" : requestDto.getConsent());						//consent	
			reqValueList.add(requestDto.getTransaction_ref_number() == null ? "" : requestDto.getTransaction_ref_number());	//transaction_ref_number	
						
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String txn = "", ret = "", code = "", message = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						String response_status	= tempRespMap.containsKey("response_status") ? (String)tempRespMap.get("response_status") : "";
						String response_data	= tempRespMap.containsKey("response_data") ? (String)tempRespMap.get("response_data") : "";
						
						if(null != response_status && !"".equals(response_status))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(response_status);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
													    	
							if("000".equalsIgnoreCase((String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code")) && "SUCCESS".equalsIgnoreCase((String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status")))
								status = "S";							

							message = (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message");
						}
						
						if(null != response_data && !"".equals(response_data))
						{							
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(response_data);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
								
							String data = (String)tempRespMap.get("data") == null ? "" : (String)tempRespMap.get("data");
							
							if(!"".equals(data))
							{
								byte[] decoded		= Base64.getDecoder().decode(data);
								String decodedStr	= new String(decoded, StandardCharsets.UTF_8);
								
								 HashMap<Object,Object>  resultHM = null;
						         HashMap<Object,Object>  resultHM1 = null;
						         
								try
								{
									XmlParser xmlParser = new XmlParser(decodedStr);
								
									Map<String,Object> xmlMap = xmlParser.parseXML(decodedStr);
									
									if(null != xmlMap)
										resultHM	= (HashMap<Object,Object>) xmlMap.get("OtpRes");
									
									if(null != resultHM)
										resultHM1	= (HashMap<Object,Object>) resultHM.get("<<attributes>>");
								
									if(null != resultHM1)
									{
										txn		= (String) resultHM1.get("txn")		== null ? "" : (String) resultHM1.get("txn");
										code	= (String) resultHM1.get("code")	== null ? "" : (String) resultHM1.get("code");
										ret		= (String) resultHM1.get("ret")		== null ? "" : (String) resultHM1.get("ret");
									}
								}
								catch(Throwable t)
								{
									Logger.log("Error while parsing XML " + apiname + " XML response : " + decodedStr, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
								}
							}
						}
						
						respMap.put("message", message);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("insertResult", ""+insertResult);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add(txn);		//13 txn	
					insData.add(code);		//14 code	
					insData.add(ret);		//15 ret	
					insData.add(requestDto.getStan());	//16 stan	
					insData.add(requestDto.getClient_ref_number());	//17 client_ref_number	
					insData.add(requestDto.getUid());	//18 aadharNumber	
					insData.add("");		//19 panNumber	
					insData.add(message);	//20 message	
					insData.add("");		//21	
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> aadharVerifyOTP(AUBankIntegrationNTBRequestDTO requestDto)
	{
		String apiname = "AADHAR_VERIFY_OTP", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setRun_mode((propMap.get("run_mode") == null ? "" : propMap.get("run_mode")).trim());
					requestDto.setActor_type((propMap.get("actor_type") == null ? "" : propMap.get("actor_type")).trim());
					requestDto.setUser_handle_type((propMap.get("user_handle_type") == null ? "" : propMap.get("user_handle_type")).trim());
					requestDto.setFunction_code((propMap.get("function_code") == null ? "" : propMap.get("function_code")).trim());
					requestDto.setFunction_sub_code((propMap.get("function_sub_code") == null ? "" : propMap.get("function_sub_code")).trim());
					requestDto.setOperation_mode((propMap.get("operation_mode") == null ? "" : propMap.get("operation_mode")).trim());
					requestDto.setNotification_channel((propMap.get("notification_channel") == null ? "" : propMap.get("notification_channel")).trim());
					requestDto.setEnvironment((propMap.get("environment") == null ? "" : propMap.get("environment")).trim());
					requestDto.setPurpose((propMap.get("purpose") == null ? "" : propMap.get("purpose")).trim());
					requestDto.setRemark((propMap.get("remark") == null ? "" : propMap.get("remark")).trim());
					requestDto.setClient_code((propMap.get("client_code") == null ? "" : propMap.get("client_code")).trim());
					requestDto.setSub_client_code((propMap.get("sub_client_code") == null ? "" : propMap.get("sub_client_code")).trim());
					requestDto.setReq_channel((propMap.get("req_channel") == null ? "" : propMap.get("req_channel")).trim());
					requestDto.setChannel_version((propMap.get("channel_version") == null ? "" : propMap.get("channel_version")).trim());
					requestDto.setPid_type((propMap.get("pid_type") == null ? "" : propMap.get("pid_type")).trim());
					requestDto.setModalities_pi((propMap.get("modalities_pi") == null ? "" : propMap.get("modalities_pi")).trim());
					requestDto.setModalities_pfa((propMap.get("modalities_pfa") == null ? "" : propMap.get("modalities_pfa")).trim());
					requestDto.setModalities_bio((propMap.get("modalities_bio") == null ? "" : propMap.get("modalities_bio")).trim());
					requestDto.setModalities_pa((propMap.get("modalities_pa") == null ? "" : propMap.get("modalities_pa")).trim());
					requestDto.setModalities_bt((propMap.get("modalities_bt") == null ? "" : propMap.get("modalities_bt")).trim());
					requestDto.setModalities_otp((propMap.get("modalities_otp") == null ? "" : propMap.get("modalities_otp")).trim());
					requestDto.setLr((propMap.get("lr") == null ? "" : propMap.get("lr")).trim());
					requestDto.setPdf((propMap.get("pdf") == null ? "" : propMap.get("pdf")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getReq_channel() == null ? "" : requestDto.getReq_channel());				//channel
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());			//requestId	
			reqValueList.add(requestDto.getClient_code() == null ? "" : requestDto.getClient_code());				//client_code
			reqValueList.add(requestDto.getSub_client_code() == null ? "" : requestDto.getSub_client_code());		//sub_client_code	
			reqValueList.add(requestDto.getChannel_code() == null ? "" : requestDto.getChannel_code());				//channel_code	
			reqValueList.add(requestDto.getChannel_version() == null ? "" : requestDto.getChannel_version());		//channel_version	
			reqValueList.add(requestDto.getStan() == null ? "" : requestDto.getStan());								//stan	
			reqValueList.add(requestDto.getClient_ip() == null ? "" : requestDto.getClient_ip());					//client_ip	
			reqValueList.add(requestDto.getTransmission_datetime() == null ? "" : requestDto.getTransmission_datetime());	//transmission_datetime	
			reqValueList.add(requestDto.getOperation_mode() == null ? "" : requestDto.getOperation_mode());			//operation_mode
			reqValueList.add(requestDto.getRun_mode() == null ? "" : requestDto.getRun_mode());						//run_mode	
			reqValueList.add(requestDto.getActor_type() == null ? "" : requestDto.getActor_type());					//actor_type	
			reqValueList.add(requestDto.getUser_handle_type() == null ? "" : requestDto.getUser_handle_type());		//user_handle_type	
			reqValueList.add(requestDto.getUser_handle_value() == null ? "" : requestDto.getUser_handle_value());	//user_handle_value	
			reqValueList.add(requestDto.getLocation() == null ? "" : requestDto.getLocation());						//location	
			reqValueList.add(requestDto.getFunction_code() == null ? "" : requestDto.getFunction_code());			//function_code	
			reqValueList.add(requestDto.getFunction_sub_code() == null ? "" : requestDto.getFunction_sub_code());	//function_sub_code	
			reqValueList.add(requestDto.getClient_ref_number() == null ? "" : requestDto.getClient_ref_number());	//client_ref_number
			reqValueList.add(requestDto.getTransaction_ref_number() == null ? "" : requestDto.getTransaction_ref_number());	//transaction_ref_number
			reqValueList.add(requestDto.getRemark() == null ? "" : requestDto.getRemark());							//remark
			reqValueList.add(requestDto.getEnvironment() == null ? "" : requestDto.getEnvironment());				//environment	
			reqValueList.add(requestDto.getNotification_channel() == null ? "" : requestDto.getNotification_channel());	//notification_channel	
			reqValueList.add(requestDto.getHmac() == null ? "" : requestDto.getHmac());								//hmac	
			reqValueList.add(requestDto.getUid() == null ? "" : requestDto.getUid());								//uid	
			reqValueList.add(requestDto.getConsent() == null ? "" : requestDto.getConsent());						//consent	
			reqValueList.add(requestDto.getPdf() == null ? "" : requestDto.getPdf());								//pdf	
			reqValueList.add(requestDto.getLr() == null ? "" : requestDto.getLr());									//lr
			reqValueList.add(requestDto.getPurpose() == null ? "" : requestDto.getPurpose());						//purpose	
			reqValueList.add(requestDto.getSkey_ci() == null ? "" : requestDto.getSkey_ci());						//ci	
			reqValueList.add(requestDto.getSkey_value() == null ? "" : requestDto.getSkey_value());					//value	
			reqValueList.add(requestDto.getPid_type() == null ? "" : requestDto.getPid_type());						//type	
			reqValueList.add(requestDto.getPid_value() == null ? "" : requestDto.getPid_value());					//value	
			reqValueList.add(requestDto.getModalities_pi() == null ? "" : requestDto.getModalities_pi());			//pi
			reqValueList.add(requestDto.getModalities_pa() == null ? "" : requestDto.getModalities_pa());			//pa
			reqValueList.add(requestDto.getModalities_pfa() == null ? "" : requestDto.getModalities_pfa());			//pfa
			reqValueList.add(requestDto.getModalities_bio() == null ? "" : requestDto.getModalities_bio());			//bio
			reqValueList.add(requestDto.getModalities_bt() == null ? "" : requestDto.getModalities_bt());			//bt
			reqValueList.add(requestDto.getModalities_otp() == null ? "" : requestDto.getModalities_otp());			//otp
										
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String txn = "", ret = "", code = "", uid_token = "", message = "", gender = "", dob = "", name = "", addressMap = "", encPhoto = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{
						String response_status	= tempRespMap.containsKey("response_status") ? (String)tempRespMap.get("response_status") : "";
						String response_data	= tempRespMap.containsKey("response_data") ? (String)tempRespMap.get("response_data") : "";
						uid_token		= tempRespMap.containsKey("uid_token") ? (String)tempRespMap.get("uid_token") : "";
						
						if(null != response_status && !"".equals(response_status))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(response_status);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
													    	
							if("000".equalsIgnoreCase((String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code")) && "SUCCESS".equalsIgnoreCase((String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status")))
								status = "S";							

							message = (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message");
						}
						
						if(null != response_data && !"".equals(response_data))
						{							
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(response_data);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
								
							String data = (String)tempRespMap.get("data") == null ? "" : (String)tempRespMap.get("data");
							
							if(!"".equals(data))
							{
								byte[] decoded		= Base64.getDecoder().decode(data);
								String decodedStr	= new String(decoded, StandardCharsets.UTF_8);
								
								 HashMap<Object,Object>  resultHM = null;
						         HashMap<Object,Object>  resultHM1 = null;
						         HashMap<Object,Object>  resultHM2 = null;
						         HashMap<Object,Object>  resultHM3 = null;
						         
								try
								{
									XmlParser xmlParser = new XmlParser(decodedStr);
								
									Map<String,Object> xmlMap = xmlParser.parseXML(decodedStr);
									
									if(null != xmlMap)
										resultHM	= (HashMap<Object,Object>) xmlMap.get("KycRes");
									
									if(null != resultHM)
										resultHM1	= (HashMap<Object,Object>) resultHM.get("UidData");
									
									if(null != resultHM1)
										resultHM2	= (HashMap<Object,Object>) resultHM1.get("Poa");
									
									if(null != resultHM2)
										resultHM2	= (HashMap<Object,Object>) resultHM2.get("<<attributes>>");
									
									if(null != resultHM2)
										addressMap = resultHM2.toString();
																			
									if(null != resultHM1)
										resultHM3	= (HashMap<Object,Object>) resultHM1.get("Poi");
									
									if(null != resultHM1)
										resultHM3	= (HashMap<Object,Object>) resultHM3.get("<<attributes>>");
									
									gender	= (String) resultHM3.get("gender")	== null ? "" : (String) resultHM3.get("gender");
									dob		= (String) resultHM3.get("dob")		== null ? "" : (String) resultHM3.get("dob");
									name	= (String) resultHM3.get("name")	== null ? "" : (String) resultHM3.get("name");
									
									encPhoto = (String) resultHM1.get("Pht") == null ? "" : (String) resultHM1.get("Pht");
																		
									if(null != resultHM)
										resultHM1	= (HashMap<Object,Object>) resultHM.get("<<attributes>>");
								
									if(null != resultHM1)
									{
										txn		= (String) resultHM1.get("txn")		== null ? "" : (String) resultHM1.get("txn");
										code	= (String) resultHM1.get("code")	== null ? "" : (String) resultHM1.get("code");
										ret		= (String) resultHM1.get("ret")		== null ? "" : (String) resultHM1.get("ret");
									}
								}
								catch(Throwable t)
								{
									Logger.log("Error while parsing XML " + apiname + " XML response : " + decodedStr, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
								}
							}
						}
						
						respMap.put("message", message);						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("insertResult", ""+insertResult);
				respMap.put("dob", ""+dob);
				respMap.put("name", ""+name);
				respMap.put("gender", ""+gender);
				respMap.put("addressMap", ""+addressMap);
				respMap.put("encPhoto", ""+encPhoto);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add(txn);		//13 txn	
					insData.add(code);		//14 code	
					insData.add(ret);		//15 ret	
					insData.add(requestDto.getStan());	//16 stan	
					insData.add(requestDto.getClient_ref_number());	//17 client_ref_number
					insData.add(requestDto.getUid());	//18 aadharNumber	
					insData.add("");		//19 panNumber	
					insData.add(message);	//20 message
					insData.add(uid_token);	//21 uid_token	
					insData.add(gender);	//22 gender	
					insData.add(dob);		//23 dob	
					insData.add(name);		//24 name	
					insData.add(addressMap);	//25 address	
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> verifyPan(AUBankIntegrationNTBRequestDTO requestDto)
	{
		String apiname = "VERIFY_PAN", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setReq_channel((propMap.get("OriginatingChannel") == null ? "" : propMap.get("OriginatingChannel")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
							
			reqValueList.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());	 	//DateOfBirth		
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());	//RequestId		
			reqValueList.add(requestDto.getReq_channel() == null ? "" : requestDto.getReq_channel());	 	//OriginatingChannel		
			reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan());	 					//pan		
			reqValueList.add(requestDto.getName() == null ? "" : requestDto.getName());	 					//name		
			reqValueList.add(requestDto.getFatherName() == null ? "" : requestDto.getFatherName());	 		//FatherName		
						
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String resrStatus = "", SeedingStatus = "", NameOnCard = "", 	DateofBirth = "", PAN = "", Name = "", 	FatherName = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						String headers	= tempRespMap.containsKey("headers") ? (String)tempRespMap.get("headers") : "";
						String response	= tempRespMap.containsKey("response") ? (String)tempRespMap.get("response") : "";
						
						if(null != headers && !"".equals(headers))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(headers);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
													    	
							if("0".equalsIgnoreCase((String)tempRespMap.get("responseCode") == null ? "" : (String)tempRespMap.get("responseCode")) && "SUCCESS".equalsIgnoreCase((String)tempRespMap.get("responseMsg") == null ? "" : (String)tempRespMap.get("responseMsg")))
								status = "S";
						}
						
						if(null != response && !"".equals(response) && response.startsWith("["))
						{	
							org.json.JSONArray arrJson = new org.json.JSONArray(response);
																						
							for (int i=0; i<arrJson.length(); i++) //arrJson.length()
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(jsonProductObject.toString());
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
										            
								resrStatus	= (String)tempRespMap.get("Status") == null ? "" : (String)tempRespMap.get("Status");
								SeedingStatus = (String)tempRespMap.get("SeedingStatus") == null ? "" : (String)tempRespMap.get("SeedingStatus");
								NameOnCard	= (String)tempRespMap.get("NameOnCard") == null ? "" : (String)tempRespMap.get("NameOnCard");
								DateofBirth = (String)tempRespMap.get("DateofBirth") == null ? "" : (String)tempRespMap.get("DateofBirth");
								PAN			= (String)tempRespMap.get("PAN") == null ? "" : (String)tempRespMap.get("PAN");
								Name 		= (String)tempRespMap.get("Name") == null ? "" : (String)tempRespMap.get("Name");
								FatherName	= (String)tempRespMap.get("FatherName") == null ? "" : (String)tempRespMap.get("FatherName");
							}
						}					
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("panStatus", resrStatus);
				respMap.put("seedingStatus", SeedingStatus);
				respMap.put("nameStatus", Name);
				respMap.put("dateofBirthStatus", DateofBirth);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add("");		//18 aadharNumber	
					insData.add(requestDto.getPan());		//19 panNumber	
					insData.add("");		//20 message	
					insData.add("");		//21 token_uid	
					insData.add("");		//22 gender	
					insData.add(DateofBirth);		//23 dob	
					insData.add(NameOnCard);		//24 name	
					insData.add(resrStatus);		//25 panStatus
					insData.add(SeedingStatus);		//26 SeedingStatus	
					insData.add(Name);				//27 nameStatus
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> aadharInsertToken(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "AADHAR_INSERT_TOKEN", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", source = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					source = (propMap.get("Source") == null ? "" : propMap.get("Source")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl),requestDto.getReq_requestId(),source,requestDto.getUid(),requestDto.getTokenProperty()));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getApiUrl());			//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String token = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						token = tempRespMap.containsKey("token") ? (String)tempRespMap.get("token") : "";
						
						if(null != token && !"".equals(token))
							status = "S";				
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("token", token);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add(requestDto.getUid());		//18 aadharNumber	
					insData.add("");		//19 panNumber	
					insData.add("");		//20 message	
					insData.add(token);		//21 token_uid	
					insData.add("");		//22 gender	
					insData.add("");		//23 dob	
					insData.add("");		//24 name	
					insData.add("");		//25 panStatus
					insData.add("");		//26 SeedingStatus	
					insData.add("");		//27 nameStatus
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> getValue(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "GET_VALUE", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", source = "", format = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					source = (propMap.get("Source") == null ? "" : propMap.get("Source")).trim();
					format = (propMap.get("Format") == null ? "" : propMap.get("Format")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl),requestDto.getReq_requestId(),source,requestDto.getTokenProperty(),format));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getApiUrl());			//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String value = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						value = tempRespMap.containsKey("token") ? (String)tempRespMap.get("token") : "";

						if("".equals(value == null ? "" : value))
						value = tempRespMap.containsKey("value") ? (String)tempRespMap.get("value") : "";
						
						if(null != value && !"".equals(value))
							status = "S";				
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("value", value);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add(requestDto.getUid());		//18 aadharNumber	
					insData.add("");		//19 panNumber	
					insData.add("");		//20 message	
					insData.add(value);		//21 token_uid	
					insData.add("");		//22 gender	
					insData.add("");		//23 dob	
					insData.add("");		//24 name	
					insData.add("");		//25 panStatus
					insData.add("");		//26 SeedingStatus	
					insData.add("");		//27 nameStatus
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> cifCreation(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "CIF_CREATION", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					requestDto.setReq_channel((propMap.get("OriginatingChannel") == null ? "" : propMap.get("OriginatingChannel")).trim());
					requestDto.setmISClass((propMap.get("MISClass") == null ? "" : propMap.get("MISClass")).trim());
					requestDto.setmISCode((propMap.get("MISCode") == null ? "" : propMap.get("MISCode")).trim());
					requestDto.setLanguage((propMap.get("language") == null ? "" : propMap.get("language")).trim());
					requestDto.setIsStaff((propMap.get("IsStaff") == null ? "" : propMap.get("IsStaff")).trim());
					requestDto.setHomeBranchCode((propMap.get("homeBranchCode") == null ? "" : propMap.get("homeBranchCode")).trim());
					requestDto.setCifType((propMap.get("cifType") == null ? "" : propMap.get("cifType")).trim());
					requestDto.setCategory((propMap.get("category") == null ? "" : propMap.get("category")).trim());
					requestDto.setNumberOfAttempt((propMap.get("numberOfAttempt") == null ? "" : propMap.get("numberOfAttempt")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			String nationalIdentificationCode = (requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId()).trim();
			
			if(null != nationalIdentificationCode && !"".equals(nationalIdentificationCode))
			{
				nationalIdentificationCode = nationalIdentificationCode.replace("-", "");
				
				if(nationalIdentificationCode.length() > 10)
					nationalIdentificationCode = nationalIdentificationCode.substring(0,10);
			}
			
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());		//RequestId		
			reqValueList.add(requestDto.getReq_channel() == null ? "" : requestDto.getReq_channel());	 		//OriginatingChannel		
			reqValueList.add(requestDto.getmISClass() == null ? "" : requestDto.getmISClass());	 				//MISClass		
			reqValueList.add(requestDto.getmISCode() == null ? "" : requestDto.getmISCode());	 				//MISCode		
			reqValueList.add(requestDto.getHomeBranchCode() == null ? "" : requestDto.getHomeBranchCode());	 	//TransactionBranch		
			reqValueList.add(requestDto.getCountryOfResidence() == null ? "" : requestDto.getCountryOfResidence());	 	//CountryOfResidence		
			reqValueList.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());	 		//DateOfBirth		
			reqValueList.add(requestDto.getCategory() == null ? "" : requestDto.getCategory());	 				//Category		
			reqValueList.add(requestDto.getUid() == null ? "" : requestDto.getUid());	 						//AadhaarNumber		
			reqValueList.add(requestDto.getZip() == null ? "" : requestDto.getZip());	 						//Zip		
			reqValueList.add((requestDto.getState() == null ? "" : requestDto.getState()).toUpperCase());	 	//State		
			reqValueList.add(requestDto.getCountryOfResidence() == null ? "" : requestDto.getCountryOfResidence());	 	//Country
			reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity());	 						//City		
			reqValueList.add(requestDto.getLine1() == null ? "" : requestDto.getLine1());	 					//Line1		
			reqValueList.add(requestDto.getLine2() == null ? "" : requestDto.getLine2());	 					//Line2		
			reqValueList.add(requestDto.getLine3() == null ? "" : requestDto.getLine3());	 					//Line3		
			reqValueList.add(requestDto.getCustomerEducation() == null ? "" : requestDto.getCustomerEducation());	//CustomerEducation		
			reqValueList.add(requestDto.getGender() == null ? "" : requestDto.getGender());						//Sex		
			reqValueList.add(requestDto.getCifType() == null ? "" : requestDto.getCifType());					//CifType	
			reqValueList.add(requestDto.getZip() == null ? "" : requestDto.getZip());	 						//Zip		
			reqValueList.add((requestDto.getState() == null ? "" : requestDto.getState()).toUpperCase());	 	//State		
			reqValueList.add(requestDto.getCountryOfResidence() == null ? "" : requestDto.getCountryOfResidence());	 	//Country
			reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity());	 						//City		
			reqValueList.add(requestDto.getLine1() == null ? "" : requestDto.getLine1());	 					//Line1		
			reqValueList.add(requestDto.getLine2() == null ? "" : requestDto.getLine2());	 					//Line2		
			reqValueList.add(requestDto.getLine3() == null ? "" : requestDto.getLine3());	 					//Line3		
			reqValueList.add(requestDto.getCountryOfResidence() == null ? "" : requestDto.getCountryOfResidence());	 	//Nationality
			reqValueList.add(requestDto.getIncomeCategory() == null ? "" : requestDto.getIncomeCategory());	 	//IncomeCategory
			reqValueList.add(requestDto.getFirstName() == null ? "" : requestDto.getFirstName());	 			//FirstName
			reqValueList.add(requestDto.getFormattedFullName() == null ? "" : requestDto.getFormattedFullName());	 	//FormattedFullName
			reqValueList.add(requestDto.getShortName() == null ? "" : requestDto.getShortName());	 			//ShortName
			reqValueList.add(requestDto.getPrefix() == null ? "" : requestDto.getPrefix());	 					//Prefix
			reqValueList.add(requestDto.getLastName() == null ? "" : requestDto.getLastName());	 				//LastName
			reqValueList.add(requestDto.getMiddleName() == null ? "" : requestDto.getMiddleName());	 			//MiddleName
			reqValueList.add(requestDto.getHomeBranchCode() == null ? "" : requestDto.getHomeBranchCode());	 	//HomeBranchCode
			reqValueList.add(requestDto.getMaritalStatus() == null ? "" : requestDto.getMaritalStatus());	 	//MaritalStatus
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());	 		//MobileNumber
			reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail()); 
			reqValueList.add(requestDto.getLanguage() == null ? "" : requestDto.getLanguage());	 				//Language
			//reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan());	 						//NationalIdentificationCode
			reqValueList.add(nationalIdentificationCode);		//NationalIdentificationCode	
			reqValueList.add(requestDto.getIsStaff() == null ? "" : requestDto.getIsStaff());	 				//IsStaff
			reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan());	 						//PAN
			reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan());	 						//LeadId
			reqValueList.add(requestDto.getNumberOfAttempt() == null ? "" : requestDto.getNumberOfAttempt());	//NumberOfAttempt
			reqValueList.add(requestDto.getInoperativePan() == null ? "" : requestDto.getInoperativePan());		//InoperativePan
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String leadId = "", customerId = "", messages = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						String transactionStatus	= tempRespMap.containsKey("TransactionStatus") ? (String)tempRespMap.get("TransactionStatus") : "";
						String applicantReturn		= tempRespMap.containsKey("ApplicantReturn") ? (String)tempRespMap.get("ApplicantReturn") : "";
						String MatchFound			= tempRespMap.containsKey("MatchFound") ? (String)tempRespMap.get("MatchFound") : "";
						
						if(null != transactionStatus && !"".equals(transactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(transactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
													    	
							if("0".equalsIgnoreCase((String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode")) && "SUCCESS".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
								status = "S";
							
							String ExtendedErrorDetails = tempRespMap.containsKey("ExtendedErrorDetails") ? (String)tempRespMap.get("ExtendedErrorDetails") : "";
							
							if(null != ExtendedErrorDetails && !"".equals(ExtendedErrorDetails))
							{
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(ExtendedErrorDetails);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
								
								messages = tempRespMap.containsKey("messages") ? (String)tempRespMap.get("messages") : "";
								
								if(null != messages && !"".equals(messages) && messages.startsWith("["))
								{	
									org.json.JSONArray arrJson = new org.json.JSONArray(messages);
																								
									for (int i=0; i<arrJson.length(); i++) //arrJson.length()
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
										
										tempRespMap = new HashMap();
										reqData = new ArrayList();
										reqData.add(jsonProductObject.toString());
										
										tempRespMap = trjsonp.readJSONRequestData(reqData);
												            
										messages = tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "";
										
										if(null != messages && !"".equals(messages))
											break;
									}
								}
							}
						}
						
						if(null != applicantReturn && !"".equals(applicantReturn) && applicantReturn.startsWith("["))
						{	
							org.json.JSONArray arrJson = new org.json.JSONArray(applicantReturn);
																						
							for (int i=0; i<arrJson.length(); i++) //arrJson.length()
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(jsonProductObject.toString());
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
									            
								leadId	= tempRespMap.containsKey("LeadId") ? (String)tempRespMap.get("LeadId") : "";
								customerId	= tempRespMap.containsKey("CustomerId") ? (String)tempRespMap.get("CustomerId") : "";
							}
						}
						

						if(null != MatchFound && !"".equals(MatchFound) && MatchFound.startsWith("["))
						{	
							org.json.JSONArray arrJson = new org.json.JSONArray(MatchFound);
																						
							for (int i=0; i<arrJson.length(); i++) //arrJson.length()
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
								
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(jsonProductObject.toString());
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
									            
								leadId	= tempRespMap.containsKey("LeadId") ? (String)tempRespMap.get("LeadId") : "";
								customerId	= tempRespMap.containsKey("CustomerID") ? (String)tempRespMap.get("CustomerID") : "";
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("customerId", customerId);
				respMap.put("leadId", leadId);				
				respMap.put("message", messages);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add(customerId);		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add("");		//18 aadharNumber	
					insData.add(requestDto.getPan());		//19 panNumber	
					insData.add(messages);		//20 message	
					insData.add(leadId);		//21 token_uid	
					insData.add("");		//22 gender	
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> bankAccountVerification(AUBankIntegrationNTBRequestDTO requestDto)
	{
		String apiname = "BANK_ACC_VERIFICATION", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", Channel = "", consent = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					Channel = (propMap.get("Channel") == null ? "" : propMap.get("Channel")).trim();
					consent = (propMap.get("consent") == null ? "" : propMap.get("consent")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl),Channel,requestDto.getReq_requestId(),consent,requestDto.getIfscCode(),requestDto.getAccountNo()));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getApiUrl());			//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String result = "", bankTxnStatus = "", bankResponse = "", accountName = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						result = tempRespMap.containsKey("result") ? (String)tempRespMap.get("result") : "";
						
						if(null != result && !"".equals(result))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(result);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							bankTxnStatus	= tempRespMap.containsKey("bankTxnStatus") ? (String)tempRespMap.get("bankTxnStatus") : "";
							bankResponse	= tempRespMap.containsKey("bankResponse") ? (String)tempRespMap.get("bankResponse") : "";
							accountName		= tempRespMap.containsKey("accountName") ? (String)tempRespMap.get("accountName") : "";
						}
						
						if(null != bankTxnStatus && "true".equalsIgnoreCase(bankTxnStatus))
							status = "S";				
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("bankResponse", bankResponse);
				respMap.put("accountName", accountName);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add(requestDto.getUid());		//18 aadharNumber	
					insData.add("");		//19 panNumber	
					insData.add("");		//20 message	
					insData.add("");		//21 token_uid	
					insData.add("");		//22 gender	
					insData.add("");		//23 dob	
					insData.add("");		//24 name	
					insData.add("");		//25 panStatus
					insData.add("");		//26 SeedingStatus	
					insData.add("");		//27 nameStatus
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> amlock(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "FRAUDCHECK_AMLOCK", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", batchmode = "", systemname = "", userid = "", BranchCode = "", callbackurl = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					batchmode	= (propMap.get("batchmode") == null ? "" : propMap.get("batchmode")).trim();
					systemname	= (propMap.get("systemname") == null ? "" : propMap.get("systemname")).trim();
					callbackurl = (propMap.get("callbackurl") == null ? "" : propMap.get("callbackurl")).trim();
					userid		= (propMap.get("userid") == null ? "" : propMap.get("userid")).trim();
					BranchCode	= (propMap.get("BranchCode") == null ? "" : propMap.get("BranchCode")).trim();
					requestDto.setE_or_i((propMap.get("E_or_i") == null ? "" : propMap.get("E_or_i")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			  
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());	//referenceid	
			reqValueList.add(batchmode == null ? "" : batchmode);	 										//batchmode		
			reqValueList.add(systemname == null ? "" : systemname);	 										//systemname		
			reqValueList.add(callbackurl == null ? "" : callbackurl);	 									//callbackurl		
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());	//refid	
			reqValueList.add(userid == null ? "" : userid);	 												//userid
			reqValueList.add(BranchCode == null ? "" : BranchCode);	 										//BranchCode
			reqValueList.add(requestDto.getTransmission_datetime() == null ? "" : requestDto.getTransmission_datetime());	//datetime
			reqValueList.add(requestDto.getName() == null ? "" : requestDto.getName());						//name
			reqValueList.add(requestDto.getPassport() == null ? "" : requestDto.getPassport());				//passport
			reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan());						//pan
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());		//mobile
			reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());					//email
			reqValueList.add(requestDto.getDriving_license() == null ? "" : requestDto.getDriving_license());	//driving_license
			reqValueList.add(requestDto.getUid() == null ? "" : requestDto.getUid());						//aadhar_no
			reqValueList.add(requestDto.getCkyc() == null ? "" : requestDto.getCkyc());						//ckyc
			reqValueList.add(requestDto.getVid() == null ? "" : requestDto.getVid());						//vid
			reqValueList.add(requestDto.getAddress() == null ? "" : requestDto.getAddress());				//address
			reqValueList.add(requestDto.getCinno() == null ? "" : requestDto.getCinno());					//cinno
			reqValueList.add(requestDto.getIdentification_id_1() == null ? "" : requestDto.getIdentification_id_1());	//identification_id_1
			reqValueList.add(requestDto.getIdentification_id_2() == null ? "" : requestDto.getIdentification_id_2());	//identification_id_2
			reqValueList.add(requestDto.getIdentification_id_3() == null ? "" : requestDto.getIdentification_id_3());	//identification_id_3
			reqValueList.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());		//dob
			reqValueList.add(requestDto.getE_or_i() == null ? "" : requestDto.getE_or_i());					//e/i
			reqValueList.add(requestDto.getNationality() == null ? "" : requestDto.getNationality());		//nationality
			reqValueList.add(requestDto.getSendCountry() == null ? "" : requestDto.getSendCountry());		//country
			reqValueList.add(requestDto.getGender() == null ? "" : requestDto.getGender());					//gender
						    
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String errorMsg = "", AML_ACTION = "", MATCH = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						AML_ACTION	= tempRespMap.containsKey("AML_ACTION") ? (String)tempRespMap.get("AML_ACTION") : "";
						errorMsg	= tempRespMap.containsKey("errorMsg") ? (String)tempRespMap.get("errorMsg") : "";
						MATCH		= tempRespMap.containsKey("MATCH") ? (String)tempRespMap.get("MATCH") : "";
				    	
						if(null != AML_ACTION && !"".equals(AML_ACTION) && ("Approved".equalsIgnoreCase(AML_ACTION == null ? "" : AML_ACTION) || "No Match".equalsIgnoreCase(AML_ACTION == null ? "" : AML_ACTION)))
							status = "S";				
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);			
				respMap.put("message", errorMsg);
				respMap.put("AML_ACTION", AML_ACTION);
				respMap.put("MATCH", MATCH);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add("");		//18 aadharNumber	
					insData.add(requestDto.getPan());		//19 panNumber	
					insData.add(errorMsg);		//20 message	
					insData.add(requestDto.getUid());		//21 token_uid	
					insData.add("");		//22 gender	
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}

	public Map<String, String> getVkycSummary(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "GET_VT_SUMMARY", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", clientsecret = "", orgid = "", servicename = "", appid = "", txnKey = "", baseUrl = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					clientsecret	= (propMap.get("clientsecret") == null ? "" : propMap.get("clientsecret")).trim();
					orgid			= (propMap.get("orgid") == null ? "" : propMap.get("orgid")).trim();
					servicename		= (propMap.get("servicename") == null ? "" : propMap.get("servicename")).trim();
					appid			= (propMap.get("appid") == null ? "" : propMap.get("appid")).trim();
					baseUrl			= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			  
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "*/*");
			reqPropertyMap.put("requestid", requestDto.getReq_requestId());
			reqPropertyMap.put("servicename", servicename);
			reqPropertyMap.put("clientsecret", clientsecret);
			reqPropertyMap.put("orgid", orgid);
			reqPropertyMap.put("appid", appid);
			reqPropertyMap.put("loginid", requestDto.getMobileNumber());

			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getVt_id() == null ? "" : requestDto.getVt_id());	//VT_ID	
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());	//MOBILE_NUMBER	
			reqValueList.add(requestDto.getChannel_code() == null ? "" : requestDto.getChannel_code());	//CHANNEL_REF_NO	
						    
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String records = "", data = "", resstatus = "", journeyDetails = "", message = "", response = "", workappsStatus = "", vtStatus = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						String GET_VT_SUMMARY	= tempRespMap.containsKey("GET_VT_SUMMARY") ? (String)tempRespMap.get("GET_VT_SUMMARY") : "";
						
						if(null != GET_VT_SUMMARY)
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(GET_VT_SUMMARY);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
												
							if(tempRespMap != null)
							{
								records = tempRespMap.containsKey("records") ? (String)tempRespMap.get("records") : "";
							}
							
							if(null != records && !"".equals(records) && records.startsWith("["))
							{	
								org.json.JSONArray arrJson = new org.json.JSONArray(records);
																							
								for (int i=0; i<arrJson.length(); i++) //arrJson.length()
								{
									org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
									
									tempRespMap = new HashMap();
									reqData = new ArrayList();
									reqData.add(jsonProductObject.toString());
									
									tempRespMap = trjsonp.readJSONRequestData(reqData);
										            
									data = tempRespMap.containsKey("data") ? (String)tempRespMap.get("data") : "";
								}
							}
							
							if(null != data && !"".equals(data) && data.startsWith("["))
							{	
								org.json.JSONArray arrJson = new org.json.JSONArray(data);
																							
								for (int i=0; i<arrJson.length(); i++) //arrJson.length()
								{
									org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
									
									tempRespMap = new HashMap();
									reqData = new ArrayList();
									reqData.add(jsonProductObject.toString());
									
									tempRespMap = trjsonp.readJSONRequestData(reqData);
										            
									resstatus = tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
									journeyDetails = tempRespMap.containsKey("journeyDetails") ? (String)tempRespMap.get("journeyDetails") : "";
									message = tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "";
									response = tempRespMap.containsKey("response") ? (String)tempRespMap.get("response") : "";
									
									requestDto.setPan(tempRespMap.containsKey("panNumber") ? (String)tempRespMap.get("panNumber") : "");								
								}
							}
							
							if(null != response)
							{
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(response);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
													
								if(tempRespMap != null)
								{
									vtStatus = tempRespMap.containsKey("vtStatus") ? (String)tempRespMap.get("vtStatus") : "";
									workappsStatus = tempRespMap.containsKey("workappsStatus") ? (String)tempRespMap.get("workappsStatus") : "";
								}
							}
							
							if(null != resstatus && !"".equals(resstatus) && "SUCCESS".equalsIgnoreCase(resstatus == null ? "" : resstatus))
								status = "S";
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);			
				respMap.put("message", message);
				respMap.put("journeyDetails", journeyDetails);
				respMap.put("vtStatus", vtStatus);
				respMap.put("workappsStatus", workappsStatus);
				respMap.put("vKycStatus", resstatus);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add("");		//18 aadharNumber	
					insData.add(requestDto.getPan());		//19 panNumber	
					insData.add(message);		//20 message	
					insData.add(requestDto.getUid());		//21 token_uid	
					insData.add("");		//22 gender	
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}

	public Map<String, String> razorPayOrders(RazorpayIntegrationRequestDTO requestDto) 
	{
		String apiname = "RAZORPAY_CREATE_ORDERS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", baseUrl = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					userName	= (propMap.get("username") == null ? "" : propMap.get("username")).trim();
					password	= (propMap.get("password") == null ? "" : propMap.get("password")).trim();
					baseUrl		= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.CONF,requestDto.getGroupId());
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
						
			reqValueList.add(requestDto.getAmount() == null ? "" : requestDto.getAmount());	//amount	
			reqValueList.add(requestDto.getReceipt() == null ? "" : requestDto.getReceipt());	//receipt	
			reqValueList.add(requestDto.getCurrency() == null ? "" : requestDto.getCurrency());	//currency	
			reqValueList.add(requestDto.getAccount_number() == null ? "" : requestDto.getAccount_number());	//account_number	
			reqValueList.add(requestDto.getName() == null ? "" : requestDto.getName());	//name	
			reqValueList.add(requestDto.getIfsc() == null ? "" : requestDto.getIfsc());	//ifsc	
						    
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertRazorpayApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String resStatus = "", amount = "", 	amount_due = "", amount_paid = "", attempts = "", created_at = "", currency = "", entity = "", id = "", receipt = "", error = "", description = "";			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{						
						resStatus	= tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
						amount		= tempRespMap.containsKey("amount") ? (String)tempRespMap.get("amount") : "";
						amount_due	= tempRespMap.containsKey("amount_due") ? (String)tempRespMap.get("amount_due") : "";
						amount_paid	= tempRespMap.containsKey("amount_paid") ? (String)tempRespMap.get("amount_paid") : "";
						attempts	= tempRespMap.containsKey("attempts") ? (String)tempRespMap.get("attempts") : "";
						created_at	= tempRespMap.containsKey("created_at") ? (String)tempRespMap.get("created_at") : "";
						currency	= tempRespMap.containsKey("currency") ? (String)tempRespMap.get("currency") : "";
						entity		= tempRespMap.containsKey("entity") ? (String)tempRespMap.get("entity") : "";
						id			= tempRespMap.containsKey("id") ? (String)tempRespMap.get("id") : "";
						receipt		= tempRespMap.containsKey("receipt") ? (String)tempRespMap.get("receipt") : "";
						error		= tempRespMap.containsKey("error") ? (String)tempRespMap.get("error") : "";
													
						if(null != resStatus && !"".equals(resStatus) && "created".equalsIgnoreCase(resStatus == null ? "" : resStatus))
							status = "S";
					}
					
					if(null != error && !"".equals(error))
					{
						tempRespMap = new HashMap();
						reqData = new ArrayList();
						reqData.add(error);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap != null)
							description	= tempRespMap.containsKey("description") ? (String)tempRespMap.get("description") : "";
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("".equals(resStatus == null ? "" : resStatus) && !"".equals(description == null ? "" : description))
					resStatus = description;
				
				respMap.put("status", status);			
				respMap.put("resStatus", resStatus);
				respMap.put("amount", amount);
				respMap.put("amount_due", amount_due);
				respMap.put("amount_paid", amount_paid);
				respMap.put("attempts", attempts);
				respMap.put("created_at", created_at);
				respMap.put("currency", currency);
				respMap.put("entity", entity);
				respMap.put("id", id);
				respMap.put("receipt", receipt);
				respMap.put("message", description);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{

					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getRgtn());	 //8 rgtn
					insData.add(receipt);			//9 txnRefNo
					insData.add(resStatus);			//10 message
					insData.add(id);				//11 txnId
					
	
					try
					{
						updateResult = intgCntrl.updateRazorpayApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}

	public Map<String, String> razorPayGetOrders(RazorpayIntegrationRequestDTO requestDto) 
	{
		String apiname = "RAZORPAY_GET_ORDERS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", baseUrl = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),"RAZORPAY_CREATE_ORDERS");
				
				if(null != propMap && propMap.size() > 0)
				{
					userName	= (propMap.get("username") == null ? "" : propMap.get("username")).trim();
					password	= (propMap.get("password") == null ? "" : propMap.get("password")).trim();
					baseUrl		= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.CONF,requestDto.getGroupId());
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl,requestDto.getCid()));
						
			api.setReqPropertyMap(reqPropertyMap);
							
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertRazorpayApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String resStatus = "", amount = "", 	amount_due = "", amount_paid = "", attempts = "", created_at = "", currency = "", entity = "", id = "", receipt = "", error = "", description = "", notes = "";			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{						
						resStatus	= tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
						amount		= tempRespMap.containsKey("amount") ? (String)tempRespMap.get("amount") : "";
						amount_due	= tempRespMap.containsKey("amount_due") ? (String)tempRespMap.get("amount_due") : "";
						amount_paid	= tempRespMap.containsKey("amount_paid") ? (String)tempRespMap.get("amount_paid") : "";
						attempts	= tempRespMap.containsKey("attempts") ? (String)tempRespMap.get("attempts") : "";
						created_at	= tempRespMap.containsKey("created_at") ? (String)tempRespMap.get("created_at") : "";
						currency	= tempRespMap.containsKey("currency") ? (String)tempRespMap.get("currency") : "";
						entity		= tempRespMap.containsKey("entity") ? (String)tempRespMap.get("entity") : "";
						id			= tempRespMap.containsKey("id") ? (String)tempRespMap.get("id") : "";
						receipt		= tempRespMap.containsKey("receipt") ? (String)tempRespMap.get("receipt") : "";
						error		= tempRespMap.containsKey("error") ? (String)tempRespMap.get("error") : "";
						notes		= tempRespMap.containsKey("notes") ? (String)tempRespMap.get("notes") : "";
						
						if(null != resStatus && !"".equals(resStatus) && "processed".equalsIgnoreCase(resStatus == null ? "" : resStatus))
							status = "S";
					}
					
					if(null != error && !"".equals(error))
					{
						tempRespMap = new HashMap();
						reqData = new ArrayList();
						reqData.add(error);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap != null)
							description	= tempRespMap.containsKey("description") ? (String)tempRespMap.get("description") : "";							
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("".equals(resStatus == null ? "" : resStatus) && !"".equals(description == null ? "" : description))
					resStatus = description;
				
				respMap.put("status", status);			
				respMap.put("resStatus", resStatus);
				respMap.put("amount", amount);
				respMap.put("amount_due", amount_due);
				respMap.put("amount_paid", amount_paid);
				respMap.put("attempts", attempts);
				respMap.put("created_at", created_at);
				respMap.put("currency", currency);
				respMap.put("entity", entity);
				respMap.put("id", id);
				respMap.put("receipt", receipt);
				respMap.put("message", description);
				respMap.put("notes", notes);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{

					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getRgtn());	 //8 rgtn
					insData.add(receipt);			//9 txnRefNo
					insData.add(resStatus);			//10 message
					insData.add(id);				//11 txnId
						
					try
					{
						updateResult = intgCntrl.updateRazorpayApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateRazorpayApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}

	public Map<String, String> razorPayRefund(RazorpayIntegrationRequestDTO requestDto) 
	{
		String apiname = "RAZORPAY_REFUND", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", baseUrl = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),"RAZORPAY_CREATE_ORDERS");
				
				if(null != propMap && propMap.size() > 0)
				{
					userName	= (propMap.get("username") == null ? "" : propMap.get("username")).trim();
					password	= (propMap.get("password") == null ? "" : propMap.get("password")).trim();
					baseUrl		= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.CONF,requestDto.getGroupId());
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl,requestDto.getCid()));
						
			api.setReqPropertyMap(reqPropertyMap);
				
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
						
			reqValueList.add(requestDto.getAmount() == null ? "" : requestDto.getAmount());	//amount
						    
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertRazorpayApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String resStatus = "", amount = "", amount_due = "", amount_paid = "", attempts = "", created_at = "", currency = "", entity = "", id = "", receipt = "", error = "", description = "", notes = "", payment_id = "", speed_processed = "", speed_requested = "", reason = "";			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{						
						resStatus	= tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
						amount		= tempRespMap.containsKey("amount") ? (String)tempRespMap.get("amount") : "";
						amount_due	= tempRespMap.containsKey("amount_due") ? (String)tempRespMap.get("amount_due") : "";
						amount_paid	= tempRespMap.containsKey("amount_paid") ? (String)tempRespMap.get("amount_paid") : "";
						attempts	= tempRespMap.containsKey("attempts") ? (String)tempRespMap.get("attempts") : "";
						created_at	= tempRespMap.containsKey("created_at") ? (String)tempRespMap.get("created_at") : "";
						currency	= tempRespMap.containsKey("currency") ? (String)tempRespMap.get("currency") : "";
						entity		= tempRespMap.containsKey("entity") ? (String)tempRespMap.get("entity") : "";
						id			= tempRespMap.containsKey("id") ? (String)tempRespMap.get("id") : "";
						receipt		= tempRespMap.containsKey("receipt") ? (String)tempRespMap.get("receipt") : "";
						error		= tempRespMap.containsKey("error") ? (String)tempRespMap.get("error") : "";
						notes		= tempRespMap.containsKey("notes") ? (String)tempRespMap.get("notes") : "";
						payment_id	= tempRespMap.containsKey("payment_id") ? (String)tempRespMap.get("payment_id") : "";
						speed_processed	= tempRespMap.containsKey("speed_processed") ? (String)tempRespMap.get("speed_processed") : "";
						payment_id	= tempRespMap.containsKey("payment_id") ? (String)tempRespMap.get("payment_id") : "";
						speed_requested	= tempRespMap.containsKey("speed_requested") ? (String)tempRespMap.get("speed_requested") : "";
						
						//if(null != resStatus && !"".equals(resStatus) && ("created".equalsIgnoreCase(resStatus == null ? "" : resStatus) || "processed".equalsIgnoreCase(resStatus == null ? "" : resStatus)))
						if(null != resStatus && !"".equals(resStatus) && "processed".equalsIgnoreCase(resStatus == null ? "" : resStatus))
							status = "S";
					}
					
					if(null != error && !"".equals(error))
					{
						tempRespMap = new HashMap();
						reqData = new ArrayList();
						reqData.add(error);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap != null)
						{
							description	= tempRespMap.containsKey("description") ? (String)tempRespMap.get("description") : "";	
							reason	= tempRespMap.containsKey("reason") ? (String)tempRespMap.get("reason") : "";

							if("BAD_REQUEST_ERROR".equalsIgnoreCase(((tempRespMap.containsKey("code") ? (String)tempRespMap.get("code") : "")).trim()))
								attempts = "1";							
						}						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("".equals(resStatus == null ? "" : resStatus) && !"".equals(description == null ? "" : description))
					resStatus = description;
				
				respMap.put("status", status);			
				respMap.put("resStatus", resStatus);
				respMap.put("amount", amount);
				respMap.put("amount_due", amount_due);
				respMap.put("amount_paid", amount_paid);
				respMap.put("attempts", attempts);
				respMap.put("created_at", created_at);
				respMap.put("currency", currency);
				respMap.put("entity", entity);
				respMap.put("id", id);
				respMap.put("receipt", receipt);
				respMap.put("message", description);
				respMap.put("notes", notes);
				respMap.put("reason", reason);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					//if((null != id && !"".equals(id)) || !"".equals(description == null ? "" : description))
					if("S".equals(status))
					{
						TransactionQueriesController txnCntl = new TransactionQueriesController();
						
						ArrayList refundData = new ArrayList();
						
						if(!"".equals(created_at))
						{
							long seconds = Long.valueOf(created_at);
							long millis = seconds * 1000;
							
							Date date = new Date(millis);
							
							Calendar cal = Calendar.getInstance();
							cal.setTime(date);
							
							date = cal.getTime();
							
							SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ENGLISH);
							sdf.setTimeZone(TimeZone.getTimeZone("IST"));
							created_at = sdf.format(date);
						}
						
						String txnSubStatus = "30701", txnStatus = "307", refundStatus = description;
						
						if("S".equals(status))
						{
							txnStatus = "301";
							txnSubStatus = "30700";
							refundStatus = resStatus;
						}
						else
						{
							if(!"".equals(description == null ? "" : description))
								attempts = "1";	
						}
							
						refundData.add(requestDto.getRgtn());					
						refundData.add(refundStatus);	//refundBy	//1			
						refundData.add(created_at);		//refundDate	//2				
						refundData.add(id);	 			//refundUlId //3
						refundData.add("".equals(amount) ? "0" : amount);	 		//refundAmt //4
						refundData.add("".equals(amount_paid) ? "0" : amount_paid);	//totalRefundAmt //5										
						refundData.add(txnStatus);		//statusCode //6											
						refundData.add(txnSubStatus);	//subStatusCode	//7							
						refundData.add("".equals(attempts) ? "0" : attempts);	//noOfAttempts //8										
						refundData.add(requestDto.getGroupId());	//groupid	//9										
						
						try
						{
							updateResult = txnCntl.updateRefundData(refundData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateRefundData tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						if(updateResult > -1)
						{
							respMap.put("refundAuStatus", txnStatus);
							respMap.put("refundAuSubStatus", txnSubStatus);
						}
					}

					updateResult = -1;
					
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getRgtn());	 //8 rgtn
					insData.add(receipt);			//9 txnRefNo
					insData.add(resStatus);			//10 message
					insData.add(id);				//11 txnId
						
					try
					{
						updateResult = intgCntrl.updateRazorpayApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateRazorpayApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}
	
	public Map<String, String> fetchRazorPayRefundId(RazorpayIntegrationRequestDTO requestDto) 
	{
		String apiname = "RAZORPAY_REFUND_ID", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", baseUrl = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),"RAZORPAY_CREATE_ORDERS");
				
				if(null != propMap && propMap.size() > 0)
				{
					userName	= (propMap.get("username") == null ? "" : propMap.get("username")).trim();
					password	= (propMap.get("password") == null ? "" : propMap.get("password")).trim();
					baseUrl		= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.CONF,requestDto.getGroupId());
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl,requestDto.getCid()));
						
			api.setReqPropertyMap(reqPropertyMap);
				
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getRazorpay_payment_id() == null ? "" : requestDto.getRazorpay_payment_id());	//amount

			reqValueList.add(requestDto.getRazorpay_Refund_id() == null ? "" : requestDto.getRazorpay_Refund_id());	//amount

						    
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertRazorpayApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String id = "", entity = "", paymentId = "", recstatus = "", speedProcessed = "", currency = "",
					speedRequested = "", notes = "", comment = "", batchId = "",
							receipt = "", code = "", description = "", source = "", step = "", reason = "", error = "" ;
			String isMetadataEmpty = "", amount = "", createdAt = "", apiStatus = "";
			String arn = "";
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					 JSONObject tempRespMap = new JSONObject(res);
					 
					if(tempRespMap != null)
					{	
						id = tempRespMap.getString("id");
					    entity = tempRespMap.getString("entity");
					    amount = tempRespMap.getString("amount");
					    currency = tempRespMap.getString("currency");
					    paymentId = tempRespMap.getString("payment_id");
					    recstatus = tempRespMap.getString("status");
					    speedProcessed = tempRespMap.getString("speed_processed");
					    speedRequested = tempRespMap.getString("speed_requested");

					    JSONObject resNotes = tempRespMap.getJSONObject("notes");
					    comment = resNotes.getString("comment");

					    JSONObject acquirerData = tempRespMap.getJSONObject("acquirer_data");
					    arn = acquirerData.getString("arn");
					        
					    createdAt = tempRespMap.getString("created_at");
					    
					   

						if(null != recstatus && !"".equals(recstatus) && "processed".equalsIgnoreCase(recstatus == null ? "" : recstatus))
							apiStatus = "S";
						else
							apiStatus = "F";
					}
					
					if(null != description && "F".equals(apiStatus))
					{
						JSONObject errorObject = tempRespMap.getJSONObject("error");

					    code = errorObject.getString("code");
					    description = errorObject.getString("description");
					    source = errorObject.getString("source");
					    step = errorObject.getString("step");
					    reason = errorObject.getString("reason");
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("".equals(status == null ? "" : status) && !"".equals(description == null ? "" : description))
					status = description;
					
				respMap.put("id", id);			
				respMap.put("entity", entity);
				respMap.put("amount", amount);
				respMap.put("currency", currency);
				respMap.put("paymentId", paymentId);
				respMap.put("comment", comment);
				respMap.put("receipt", receipt);
				respMap.put("arn", arn);
				respMap.put("createdAt", createdAt);
				respMap.put("batchId", batchId);
				respMap.put("recstatus", recstatus);
				respMap.put("speedProcessed", speedProcessed);
				respMap.put("source", source);
				respMap.put("step", step);
				respMap.put("reason", reason);
				respMap.put("isMetadataEmpty", isMetadataEmpty);
				respMap.put("error", error);
				respMap.put("description", description);
				respMap.put("code", code);
				respMap.put("apiStatus", apiStatus);
		
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{

					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(apiStatus);			//7
					insData.add(requestDto.getRgtn());	 //8 rgtn
					insData.add(receipt);			//9 txnRefNo
					insData.add(description);			//10 message
					insData.add(id);				//11 txnId
						
					try
					{
						updateResult = intgCntrl.updateRazorpayApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateRazorpayApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}
	

	public Map<String, String> razorPayGeneratepaymentLinks(RazorpayIntegrationRequestDTO requestDto)
	{
		String apiname = "RAZORPAY_GENERATE_PAYMENT_LINKS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", baseUrl = "", expire_by_inhours = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),"RAZORPAY_CREATE_ORDERS");
				
				if(null != propMap && propMap.size() > 0)
				{
					userName	= (propMap.get("username") == null ? "" : propMap.get("username")).trim();
					password	= (propMap.get("password") == null ? "" : propMap.get("password")).trim();
					baseUrl		= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
					expire_by_inhours	= (propMap.get("expire_by_inhours") == null ? "0" : propMap.get("expire_by_inhours")).trim();
					requestDto.setAccept_partial((propMap.get("accept_partial") == null ? "" : propMap.get("accept_partial")).trim());
					requestDto.setDesc((propMap.get("desc") == null ? "" : propMap.get("desc")).trim());
					requestDto.setNotifySms((propMap.get("notifySms") == null ? "" : propMap.get("notifySms")).trim());
					requestDto.setNotifyEmail((propMap.get("notifyEmail") == null ? "" : propMap.get("notifyEmail")).trim());
					requestDto.setReminder_enable((propMap.get("reminder_enable") == null ? "" : propMap.get("reminder_enable")).trim());
					requestDto.setOrderMethod((propMap.get("orderMethod") == null ? "" : propMap.get("orderMethod")).trim());
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.CONF,requestDto.getGroupId());
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl,requestDto.getCid()));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			String expire_by = "0";
			
			if((requestDto.getChannelId() == null ? "" : requestDto.getChannelId()).toUpperCase().trim().indexOf("BRANCH") > -1)
			{
				try
				{
					Calendar cal = Calendar.getInstance();
					cal.setTime(new Date());
					cal.add(Calendar.HOUR, Integer.valueOf(expire_by_inhours));
					cal.getTime();     
	
					String extdDate = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss").format(cal.getTime());	
					
					long epoch = new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm:ss").parse(extdDate).getTime() / 1000;
					expire_by = ""+epoch;
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in epoch" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			
			if((requestDto.getChannelId() == null ? "" : requestDto.getChannelId()).toUpperCase().trim().indexOf("WEB") > -1)
			{
				requestDto.setNotifySms("false");
				requestDto.setNotifyEmail("false");
				requestDto.setReminder_enable("false");
			}
			
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
						
			reqValueList.add(requestDto.getAmount() == null ? "" : requestDto.getAmount());	//amount
			reqValueList.add(requestDto.getCurrency() == null ? "" : requestDto.getCurrency());	//currency
			reqValueList.add(requestDto.getAccept_partial() == null ? "" : requestDto.getAccept_partial());	//accept_partial
			reqValueList.add(requestDto.getFirst_min_partial_amount() == null ? "" : requestDto.getFirst_min_partial_amount());	//first_min_partial_amount
			reqValueList.add(requestDto.getReference_id() == null ? "" : requestDto.getReference_id());	//reference_id
			reqValueList.add(requestDto.getDesc() == null ? "" : requestDto.getDesc());	//description
			reqValueList.add(requestDto.getName() == null ? "" : requestDto.getName());	//name
			reqValueList.add(requestDto.getContact() == null ? "" : requestDto.getContact());	//contact
			reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());	//email
			reqValueList.add(requestDto.getNotifySms() == null ? "" : requestDto.getNotifySms());	//sms
			reqValueList.add(requestDto.getNotifyEmail() == null ? "" : requestDto.getNotifyEmail());	//email
			reqValueList.add(requestDto.getReminder_enable() == null ? "" : requestDto.getReminder_enable());	//reminder_enable
			reqValueList.add(requestDto.getOrderMethod() == null ? "" : requestDto.getOrderMethod());	//method
			reqValueList.add(requestDto.getAccount_number() == null ? "" : requestDto.getAccount_number());	//account_number
			reqValueList.add(requestDto.getName() == null ? "" : requestDto.getName());	//name
			reqValueList.add(requestDto.getIfsc() == null ? "" : requestDto.getIfsc());	//ifsc
			reqValueList.add((expire_by == null ? "" : expire_by).trim());	//expire_by
							
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertRazorpayApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String resStatus = "", short_url = "", error = "", description = "", id = "";			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{						
						resStatus	= tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
						short_url	= tempRespMap.containsKey("short_url") ? (String)tempRespMap.get("short_url") : "";
						error		= tempRespMap.containsKey("error") ? (String)tempRespMap.get("error") : "";
						id			= tempRespMap.containsKey("id") ? (String)tempRespMap.get("id") : "";
						
						if(null != resStatus && !"".equals(resStatus) && "created".equalsIgnoreCase(resStatus == null ? "" : resStatus))
							status = "S";
					}
					
					if(null != error && !"".equals(error))
					{
						tempRespMap = new HashMap();
						reqData = new ArrayList();
						reqData.add(error);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap != null)
							description	= tempRespMap.containsKey("description") ? (String)tempRespMap.get("description") : "";						
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("".equals(resStatus == null ? "" : resStatus) && !"".equals(description == null ? "" : description))
					resStatus = description;
				
				respMap.put("status", status);			
				respMap.put("resStatus", resStatus);
				respMap.put("short_url", short_url);
				respMap.put("message", description);
				respMap.put("id", id);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{

					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getRgtn());	 //8 rgtn
					insData.add(requestDto.getReference_id());			//9 txnRefNo
					insData.add(resStatus);			//10 message
					insData.add("");				//11 txnId
						
					try
					{
						updateResult = intgCntrl.updateRazorpayApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateRazorpayApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}

	public Map<String, String> createVkyc(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "CREATE_VKYC_VT", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", clientsecret = "", orgid = "", servicename = "", appid = "", txnKey = "", baseUrl = "", PARENT_CHANNEL_PRODUCT_URL = "", RETURN_URL = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					clientsecret	= (propMap.get("clientsecret") == null ? "" : propMap.get("clientsecret")).trim();
					orgid			= (propMap.get("orgid") == null ? "" : propMap.get("orgid")).trim();
					servicename		= (propMap.get("servicename") == null ? "" : propMap.get("servicename")).trim();
					appid			= (propMap.get("appid") == null ? "" : propMap.get("appid")).trim();
					baseUrl			= (propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl")).trim();
					RETURN_URL		= (propMap.get("RETURN_URL") == null ? "" : propMap.get("RETURN_URL")).trim();
					PARENT_CHANNEL_PRODUCT_URL	= (propMap.get("PARENT_CHANNEL_PRODUCT_URL") == null ? "" : propMap.get("PARENT_CHANNEL_PRODUCT_URL")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			  
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "*/*");
			reqPropertyMap.put("requestid", requestDto.getReq_requestId());
			reqPropertyMap.put("servicename", servicename);
			reqPropertyMap.put("clientsecret", clientsecret);
			reqPropertyMap.put("orgid", orgid);
			reqPropertyMap.put("appid", appid);
			reqPropertyMap.put("loginid", requestDto.getMobileNumber());

			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
			
			RETURN_URL = java.text.MessageFormat.format(RETURN_URL,(requestDto.getReq_channel() == null ? "" : requestDto.getReq_channel()));
			PARENT_CHANNEL_PRODUCT_URL = java.text.MessageFormat.format(PARENT_CHANNEL_PRODUCT_URL,(requestDto.getReq_channel() == null ? "" : requestDto.getReq_channel()));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getReq_channel() == null ? "" : requestDto.getReq_channel());	//CHANNEL_REF_NO	
			reqValueList.add(requestDto.getMobileNumber() == null ? "" : requestDto.getMobileNumber());	//MOBILE_NO	
			reqValueList.add(requestDto.getPan() == null ? "" : requestDto.getPan());					//PAN_NUMBER	
			reqValueList.add(requestDto.getName() == null ? "" : requestDto.getName());					//NAME_AS_PER_NSDL	
			reqValueList.add(requestDto.getName() == null ? "" : requestDto.getName());					//NAME_AS_PER_AADHAR_CARD	
			reqValueList.add(requestDto.getFatherName() == null ? "" : requestDto.getFatherName());		//FATHER_NAME	
			reqValueList.add(requestDto.getMiddleName() == null ? "" : requestDto.getMiddleName());		//MOTHER_NAME	
			reqValueList.add(requestDto.getDateOfBirth() == null ? "" : requestDto.getDateOfBirth());	//DATE_OF_BIRTH	
			reqValueList.add(requestDto.getLine1() == null ? "" : requestDto.getLine1());				//PERMANENT_ADDRESS_LINE_1	
			reqValueList.add(requestDto.getLine2() == null ? "" : requestDto.getLine2());				//PERMANENT_ADDRESS_LINE_2	
			reqValueList.add(requestDto.getLine3() == null ? "" : requestDto.getLine3());				//PERMANENT_ADDRESS_LINE_3	
			reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity());					//PERMANENT_CITY	
			reqValueList.add(requestDto.getState()== null ? "" : requestDto.getState());				//PERMANENT_STATE	
			reqValueList.add(requestDto.getZip() == null ? "" : requestDto.getZip());					//PERMANENT_PINCODE	
			reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());				//EMAIL_ID
			reqValueList.add(RETURN_URL == null ? "" : RETURN_URL);										//RETURN_URL	
			reqValueList.add(PARENT_CHANNEL_PRODUCT_URL == null ? "" : PARENT_CHANNEL_PRODUCT_URL);		//PARENT_CHANNEL_PRODUCT_URL	
			reqValueList.add(requestDto.getIdentification_id_1() == null ? "" : requestDto.getIdentification_id_1());		//BASE64_USER_PHOTO	
			reqValueList.add(requestDto.getTransmission_datetime() == null ? "" : requestDto.getTransmission_datetime());		//EKYC_TIMESTAMP	
				    
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String records = "", data = "", resstatus = "", journeyDetails = "", message = "", response = "", redirectUrl = "", vtId = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						String CREATE_VT = tempRespMap.containsKey("CREATE_VT") ? (String)tempRespMap.get("CREATE_VT") : "";
						
						if(null != CREATE_VT)
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(CREATE_VT);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
												
							if(tempRespMap != null)
							{
								records = tempRespMap.containsKey("records") ? (String)tempRespMap.get("records") : "";
							}
							
							if(null != records && !"".equals(records) && records.startsWith("["))
							{	
								org.json.JSONArray arrJson = new org.json.JSONArray(records);
																							
								for (int i=0; i<arrJson.length(); i++) //arrJson.length()
								{
									org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
									
									tempRespMap = new HashMap();
									reqData = new ArrayList();
									reqData.add(jsonProductObject.toString());
									
									tempRespMap = trjsonp.readJSONRequestData(reqData);
										            
									data = tempRespMap.containsKey("data") ? (String)tempRespMap.get("data") : "";
								}
							}
							
							if(null != data && !"".equals(data) && data.startsWith("["))
							{	
								org.json.JSONArray arrJson = new org.json.JSONArray(data);
																							
								for (int i=0; i<arrJson.length(); i++) //arrJson.length()
								{
									org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
									
									tempRespMap = new HashMap();
									reqData = new ArrayList();
									reqData.add(jsonProductObject.toString());
									
									tempRespMap = trjsonp.readJSONRequestData(reqData);
										            
									resstatus = tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
									message = tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "";							
									response = tempRespMap.containsKey("response") ? (String)tempRespMap.get("response") : "";							
								}
							}
							
							if(null != response)
							{
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(response);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
													
								if(tempRespMap != null)
								{
									redirectUrl = tempRespMap.containsKey("redirectUrl") ? (String)tempRespMap.get("redirectUrl") : "";
									vtId		= tempRespMap.containsKey("vtId") ? (String)tempRespMap.get("vtId") : "";
								}
							}
							
							if(null != resstatus && !"".equals(resstatus) && "SUCCESS".equalsIgnoreCase(resstatus == null ? "" : resstatus))
								status = "S";
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);			
				respMap.put("message", message);
				respMap.put("redirectUrl", redirectUrl);
				respMap.put("vtId", vtId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add("");		//18 aadharNumber	
					insData.add(requestDto.getPan());		//19 panNumber	
					insData.add(message);		//20 message	
					insData.add(requestDto.getUid());		//21 token_uid	
					insData.add("");		//22 gender	
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}

	public Map<String, String> findIfsc(AUBankIntegrationNTBRequestDTO requestDto) 
	{
		String apiname = "SEARCH_IFSC", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", bankCode = "", transactionBranch = "", channel = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					bankCode			= (propMap.get("bankCode") == null ? "" : propMap.get("bankCode")).trim();
					transactionBranch	= (propMap.get("transactionBranch") == null ? "" : propMap.get("transactionBranch")).trim();
					channel				= (propMap.get("channel") == null ? "" : propMap.get("channel")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			  
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
						
			api.setReqPropertyMap(reqPropertyMap);
						
			//set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();
						
			reqValueList.add(bankCode == null ? "" : bankCode);	//bankCode	
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());	//RequestId	
			reqValueList.add(transactionBranch == null ? "" : transactionBranch);	//transactionBranch	
			reqValueList.add(channel == null ? "" : channel);	//channel	
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId());	//externalReferenceNo	
			reqValueList.add(requestDto.getIfscCode() == null ? "" : requestDto.getIfscCode());	//ifscCode	
			
			api.setReqValueList(reqValueList);
							
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String returnRes = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										
					if(tempRespMap != null)
					{
						returnRes = tempRespMap.containsKey("return") ? (String)tempRespMap.get("return") : "";
						
						if(null != returnRes && !"".equals(returnRes))
							status = "S";
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);			
				respMap.put("returnRes", returnRes);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add("");		//18 aadharNumber	
					insData.add(requestDto.getPan());		//19 panNumber	
					insData.add("");		//20 message	
					insData.add(requestDto.getUid());		//21 token_uid	
					insData.add("");		//22 gender	
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;
	}
	
	public Map<String, String> getCBSKYCStatus(AUBankIntegrationNTBRequestDTO requestDto) {
		String apiname = "CBS_KYC_STATUS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "",
				customerId = "", OriginatingChannel = "", channel = "";

		Map<String, String> respMap = new HashMap<>();

		IntegrationsController intCntrl = new IntegrationsController();

		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java",
				"AUBankIntegration_" + apiname, null, Logger.INFO, requestDto.getGroupId());

		if ("Y".equals(api.getIntgCallFlag())) {
			api.setReqMethod("POST");

			// header details
			readTimeOut = getPropVal(requestDto.getGroupId(), readTimedOut);
			connectionTimeOut = getPropVal(requestDto.getGroupId(), connectionTimedOut);

			try 
			{
				HashMap<String, String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);

				if (null != propMap && propMap.size() > 0) 
				{
					OriginatingChannel = (propMap.get("OriginatingChannel") == null ? "" : propMap.get("OriginatingChannel")).trim();
				}
			} catch (Throwable t) {
				Logger.log("4003 Error in getApiPropDetails for getting propName :", "AUBankIntegration.java",
						"AUBankIntegration" + apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}

			Logger.log("\n readTimeOut : " + readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,
					"AUBankIntegration.java", "AUBankIntegration_" + apiname, null, Logger.INFO,
					requestDto.getGroupId());

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + requestDto.getAccessToken());

			// set api url
			api.setApiUrl(
					java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(), apiBaseUrl)));

			api.setReqPropertyMap(reqPropertyMap);

			// set for request body
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getCustomerId()); 	// customerId
			reqValueList.add(OriginatingChannel); 			// OriginatingChannel
			reqValueList.add(requestDto.getReq_requestId() == null ? "" : requestDto.getReq_requestId()); // RequestId
			
			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java",
					"AUBankIntegration_" + apiname, null, Logger.INFO, requestDto.getGroupId());

			// insert api details
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;

			insData.add(requestDto.getGroupId()); // 0 groupId
			insData.add(requestDto.getUserId()); // 1 userId
			insData.add(apiname); // 2 apiName
			insData.add(api.getRequestBody()); // 3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId

			IntegrationsController intgCntrl = new IntegrationsController();

			try {
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			} catch (Throwable t) {
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java",
						"AUBankIntegration_" + apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}

			// call api
			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					res = api.executeApi();
				} else {
					status = "U";

					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(),
							"AUBankIntegration.java", "AUBankIntegration_" + apiname, null, Logger.INFO,
							requestDto.getGroupId());
				}
			}

			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult,
					"AUBankIntegration.java", "AUBankIntegration_" + apiname, null, Logger.INFO,
					requestDto.getGroupId());

			String KYCStatusResponse = "";

			// parsing response
			if (null != res && !"".equals(res)) {
				try {
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);

					tempRespMap = trjsonp.readJSONRequestData(reqData);

					if (tempRespMap != null) {
						KYCStatusResponse = tempRespMap.containsKey("KYCStatusResponse") ? (String) tempRespMap.get("KYCStatusResponse") : "";

						if (null != KYCStatusResponse && !"".equals(KYCStatusResponse))
							status = "S";
					}
				} catch (Throwable t) {
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java",
							"AUBankIntegration_" + apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}

				respMap.put("status", status);
				respMap.put("KYCStatusResponse", KYCStatusResponse);

				int updateResult = -1;

				if (null != res && !"".equals(res)) {
					insData.add("" + insertResult); // 5
					insData.add(res); // 6
					insData.add(status); // 7
					insData.add(requestDto.getAccessToken()); // 8 access_token
					insData.add(""); // 9 expires_in
					insData.add(""); // 10 txnRefno
					insData.add(""); // 11 rgtn
					insData.add(""); // 12 customerId
					insData.add(""); // 13 txn
					insData.add(""); // 14 code
					insData.add(""); // 15 ret
					insData.add(""); // 16 stan
					insData.add(""); // 17 client_ref_number
					insData.add(""); // 18 aadharNumber
					insData.add(requestDto.getPan()); // 19 panNumber
					insData.add(""); // 20 message
					insData.add(requestDto.getUid()); // 21 token_uid
					insData.add(""); // 22 gender

					try {
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					} catch (Throwable t) {
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData,
								"AUBankIntegration.java", "AUBankIntegration_" + apiname, t, Logger.CRITICAL,
								requestDto.getGroupId());
					}
				}
			} else {
				status = "F";
				respMap.put("status", status);
			}
		} else {
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString(),
					"AUBankIntegration.java", "AUBankIntegration_" + apiname, null, Logger.INFO,
					requestDto.getGroupId());
		}

		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_" + apiname, null,
				Logger.INFO, requestDto.getGroupId());

		return respMap;
	}

	public Map<String, String> emailAuthentication(AUBankIntegrationRequestDTO requestDto)
	{
		String apiname = "EMAIL_AUTHENTICATION", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", consent = "", channel = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
				
			//header details
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{
					channel = (propMap.get("channel") == null ? "" : propMap.get("channel")).trim();
					consent = (propMap.get("channel") == null ? "" : propMap.get("consent")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl),channel,requestDto.getAuRequestId(),consent,requestDto.getEmailId()));
						
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			//insert api details 
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getApiUrl());			//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertNTBAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			//call api 
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String resultVal = "";
			
			//parsing response
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
						
					if(tempRespMap != null)
					{
						String result = tempRespMap.containsKey("result") ? (String)tempRespMap.get("result") : "";
						
						if(null != result && !"".equals(result))
						{
							status = "S";
							
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(result);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							String data = tempRespMap.containsKey("data") ? (String)tempRespMap.get("data") : "";
							
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(data);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							if(tempRespMap != null)
							{
								resultVal = tempRespMap.containsKey("result") ? (String)tempRespMap.get("result") : "";
							}							
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("result", resultVal);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in			
					insData.add("");		//10 txnRefno
					insData.add("");		//11 rgtn
					insData.add("");		//12 customerId	
					insData.add("");		//13 txn	
					insData.add("");		//14 code	
					insData.add("");		//15 ret	
					insData.add("");		//16 stan	
					insData.add("");		//17 client_ref_number	
					insData.add("");		//18 aadharNumber	
					insData.add("");		//19 panNumber	
					insData.add(resultVal);		//20 message	
					insData.add("");		//21 token_uid	
					insData.add("");		//22 gender	
					insData.add("");		//23 dob	
					insData.add("");		//24 name	
					insData.add("");		//25 panStatus
					insData.add("");		//26 SeedingStatus	
					insData.add("");		//27 nameStatus
	
					try
					{
						updateResult = intgCntrl.updateNTBAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateNTBAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> ifundTransfer(AUBankIntegrationRequestDTO requestDto) 
	{
		String apiname = "I_FUND_TRNSFER", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", TransactionType = "", ToAccountCurrency = "", Channel = "", FromAccountBranch = "", ToAccountBranch = "", TransactionAmount = "", FromAccountCurrency = "", TransactionCurrency = "", Narrative = "", TransactionBranch = "", glReferenceNo = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			try
			{	
				HashMap<String,String> propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				if(null != propMap && propMap.size() > 0)
				{	
					TransactionType		= (propMap.get("TransactionType") == null ? "" : propMap.get("TransactionType")).trim();
					ToAccountCurrency	= (propMap.get("ToAccountCurrency") == null ? "" : propMap.get("ToAccountCurrency")).trim();
					Channel				= (propMap.get("Channel") == null ? "" : propMap.get("Channel")).trim();
					FromAccountBranch	= (propMap.get("FromAccountBranch") == null ? "" : propMap.get("FromAccountBranch")).trim();
					ToAccountBranch		= (propMap.get("ToAccountBranch") == null ? "" : propMap.get("ToAccountBranch")).trim();
					TransactionCurrency = (propMap.get("TransactionCurrency") == null ? "" : propMap.get("TransactionCurrency")).trim();
					FromAccountCurrency = (propMap.get("FromAccountCurrency") == null ? "" : propMap.get("FromAccountCurrency")).trim();
					glReferenceNo		= (propMap.get("GLRefrenceNo") == null ? "" : propMap.get("GLRefrenceNo")).trim();
					TransactionBranch	= (propMap.get("TransactionBranch") == null ? "" : propMap.get("TransactionBranch")).trim();
				}
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails for getting propName :" ,"AUBankIntegration.java", "AUBankIntegration"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}		
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),apiBaseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getUserReferenceNumber() == null ? "" : requestDto.getUserReferenceNumber());	 //UserReferenceNumber	
			reqValueList.add(TransactionType);		//TransactionType	
			reqValueList.add(ToAccountCurrency);	//ToAccountCurrency
			reqValueList.add(requestDto.getUserReferenceNumber() == null ? "" : requestDto.getUserReferenceNumber());	 //ReferenceNumber	
			reqValueList.add(Channel);	 			//Channel				
			reqValueList.add(FromAccountBranch);	//FromAccountBranch				
			reqValueList.add(ToAccountBranch);		//ToAccountBranch				
			reqValueList.add(TransactionCurrency);	//TransactionCurrency				
			reqValueList.add(FromAccountCurrency);	//FromAccountCurrency				
			reqValueList.add(requestDto.getTransactionAmount());	//TransactionAmount				
			reqValueList.add(requestDto.getToAccount() == null ? "" : requestDto.getToAccount());	 	//ToAccount				
			reqValueList.add(glReferenceNo);	//GLRefrenceNo				
			reqValueList.add(requestDto.getNarrative());	 		//Narrative				
			reqValueList.add(requestDto.getPostingDate() == null ? "" : requestDto.getPostingDate());	 //PostingDate	
			reqValueList.add(requestDto.getFromAccount() == null ? "" : requestDto.getFromAccount());	//FromAccount	
			reqValueList.add(requestDto.getChequeNumber());	//ChequeNumber		
			reqValueList.add(requestDto.getValueDate());	//ValueDate		
			reqValueList.add(TransactionBranch);	//TransactionBranch		

			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(requestDto.getGroupId());	//0 groupId
			insData.add(requestDto.getUserId());	//1 userId
			insData.add(apiname);					//2 apiName
			insData.add(api.getRequestBody());		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 

			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertAUBankApiDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertAUBankApiDetails tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errorMsg = "";
					
					if(tempRespMap != null)
					{
						String TransactionStatus = (String)tempRespMap.get("TransactionStatus") == null ? "" : (String)tempRespMap.get("TransactionStatus");
						
						if(!"".equals(TransactionStatus))
						{
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(TransactionStatus);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("ResponseCode", (String)tempRespMap.get("ResponseCode") == null ? "" : (String)tempRespMap.get("ResponseCode"));
							respMap.put("ResponseMessage", (String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage"));
							
							if("Success".equalsIgnoreCase((String)tempRespMap.get("ResponseMessage") == null ? "" : (String)tempRespMap.get("ResponseMessage")))
								status = "S";
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData.add(""+insertResult);	//5
					insData.add(res);				//6
					insData.add(status);			//7
					insData.add(requestDto.getAccessToken());	//8 access_token			
					insData.add("");		//9 expires_in	
					insData.add(requestDto.getTxnRefNo());		//10 txnRefno
					insData.add(requestDto.getRgtn());		//11 rgtn
					insData.add(requestDto.getCustomerId());	//12 customerId	
	
					try
					{
						updateResult = intgCntrl.updateAUBankApiDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransFastStatusRes tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
					
					ArrayList txnData = new ArrayList();
					
					txnData.add(requestDto.getGroupId());	//0
					txnData.add(requestDto.getRgtn());		//1
					txnData.add(requestDto.getIPOreferenceNo());	//2 partnerTransactionId
					txnData.add("");	//3 bankRefNo
					txnData.add("");	//4 partnerRefData
					txnData.add("");	//5 refCode
					
					try
					{
						int updData = txnQueryCntrl.updateTransactionId(txnData);
					}
					catch(Throwable t)
					{	
						Logger.log("Error while calling updateTransactionId tfData : " + insData, "AUBankIntegration.java", "AUBankIntegration_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		respMap.put("status", status);
		
		Logger.log("respResult :" + respMap, "AUBankIntegration.java", "AUBankIntegration_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		return respMap;	
	}
	
	public Map<String, String> generateSwiftAccessToken(AUBankIntegrationRequestDTO requestDto) {
    HashMap<String, String> respResult = new HashMap<>();
    String groupId = (String) requestDto.getGroupId();
    String userId = (String) requestDto.getUserId();
    String logName = "AU_";
    String apiName = "GENERATE_SWIFT_ACCESS_TOKEN";
    Logger.log("Inside try block util1 : " + requestDto.getSwift_grant_type() + " | " + requestDto.getSwift_assertion() + " | " +  requestDto.getSwift_scope(), "AUBankIntegration.java",  logName + apiName, null, Logger.INFO, requestDto.getGroupId());
    String access_token = "", error = "", refresh_token = "", token_type = "", expires_in = "", refresh_token_expires_in = "";

    try {
        IntegrationsController intgCntrl = new IntegrationsController();
        String userAccessToken = intgCntrl.getUserAccessToken(groupId, userId);
        Logger.log("Checking for existing token", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
        if (userAccessToken != null && !userAccessToken.isEmpty()) {
            // If valid token exists, return it
            respResult.put("access_token", userAccessToken);
            respResult.put("error", "");
            return respResult;
        }
    } catch (Throwable t) {
        Logger.log("Error in getUserAccessToken()", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
    }

    APIHandler api = new APIHandler(groupId, apiName);
    api.getIntegrationDetails(api.getGroupId(), api.getApiName());

    if ("Y".equals(api.getIntgCallFlag())) {
        api.setReqMethod("POST");
        api.setPostQueryParamFlag(false);

        IntegrationsController intgCntrl = new IntegrationsController();

        HashMap<String,String> propMap = new HashMap<String,String>();
        String readTimeOut = "", connectionTimeOut = "",contentType="";

        try {
            propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
        } catch (Throwable t) {
            Logger.log("Error in getApiPropDetails()", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, api.getGroupId());
        }

        Logger.log("Inside propMap not null : " + propMap , "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);

        String userName = "", password = "";
        if(null != propMap && propMap.size() > 0) {
            userName = propMap.get("userName") == null ? "" : propMap.get("userName");
            password = propMap.get("password") == null ? "" : propMap.get("password");
            readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
            contentType = propMap.get("contentType") == null ? "" : propMap.get("contentType");
            connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
        } else {
            Logger.log("AUBankIntegration Api properties not found for userId", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
        }

        api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
        api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

        String userCredentials = userName + ":" + password;
        Base64Coder base64 = new Base64Coder();
        String basicAuth = new String(base64.encodeString(userCredentials));
        Logger.log("basicAuth :" + basicAuth + ":", "AUBankIntegration.java", logName + apiName, null, Logger.CONF, groupId);

        HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
        reqPropertyMap.put("Content-Type", contentType);
        reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36");
		reqPropertyMap.put("AuAuthorization", "Bearer "+requestDto.getAccessToken());
        reqPropertyMap.put("Authorization", "Basic "+basicAuth);
		
		
		
        api.setReqPropertyMap(reqPropertyMap);
        Logger.log("Inside try block util2 : " + requestDto.getSwift_grant_type() + " | " + requestDto.getSwift_assertion() + " | " +  requestDto.getSwift_scope(), "AUBankIntegration.java",  logName + apiName, null, Logger.INFO, requestDto.getGroupId());
        // Use grant_type and scope from requestDto dynamically
        ArrayList<String> reqValueList = new ArrayList<>();
        reqValueList.add(requestDto.getSwift_grant_type() == null ? "urn:ietf:params:oauth:grant-type:jwt-bearer" : requestDto.getSwift_grant_type());
        reqValueList.add(requestDto.getSwift_assertion() == null ? "" : requestDto.getSwift_assertion());
        reqValueList.add(requestDto.getSwift_scope() == null ? "swift.apitracker" : requestDto.getSwift_scope());
        api.setReqValueList(reqValueList);

        api.setRequestBodyData();

        String requestString = api.getRequestBody();

        Logger.log("API URL: " + api.getApiUrl(), "AUBankIntegration.java", logName + apiName, null, Logger.CONF, groupId);
        Logger.log("Request Body: " + requestString, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);

        int insertResult = -1;
        ArrayList<String> insData = new ArrayList<String>();
        insData.add(groupId);        
        insData.add(userId);
        insData.add("USER_LOGIN"); // this is loginId replace this value with og loginId
        insData.add(null); //rgtn
        insData.add(requestDto.getRequestType()); //requestType
        insData.add(null);  //auRequest
        insData.add(null); //sourceAmount
        insData.add(userId); //createdBy;
     // 9 createdDate, handled in SQL
        insData.add(null); //acessToken
        insData.add(null);//auResponse
        insData.add(error); //error
        insData.add(null); //auApiResStatus;
        insData.add(null);//updatedBy;
        insData.add(null);//conversionRate
        insData.add(null); //fee
     // 17 updatedDate, handled in SQL
        insData.add(null); //refreshToken
        insData.add(requestDto.getSwift_grant_type()); //grantType
        insData.add(requestDto.getSwift_assertion()); //assertion
        insData.add(requestDto.getSwift_scope()); //scope
        insData.add(requestString); //requestBody
        insData.add(null); //statusCode
        insData.add(null); // errorMessage


        try {
            insertResult = intgCntrl.insertSwiftGPITxnDetails(insData);
        } catch(Throwable t) {
            Logger.log("Error while inserting transaction details: " + insData, "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
        }

        String res = "";

        if(insertResult > 0) {
            if("N".equals(api.getStopFlag())) {
                res = api.executeApi();
            } else {
                Logger.log("Daemon stopped, API call skipped", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
            }
        }

        Logger.log("API Response: " + res, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);

        com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

        ArrayList<String> reqData = new ArrayList<>();
        reqData.add(res);

        Map<String, String> resultHM = trjsonp.readJSONRequestData(reqData);

        Logger.log("Parsed Response: " + resultHM, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);

        refresh_token_expires_in = resultHM.containsKey("refresh_token_expires_in") ? resultHM.get("refresh_token_expires_in").trim() : "";
        token_type = resultHM.containsKey("token_type") ? resultHM.get("token_type").trim() : "";
        access_token = resultHM.get("access_token") == null ? "" : resultHM.get("access_token").trim();
        refresh_token = resultHM.containsKey("refresh_token") ? resultHM.get("refresh_token").trim() : "";
        expires_in = resultHM.containsKey("expires_in") ? resultHM.get("expires_in").trim() : "";
        error = resultHM.get("error") == null ? "" : resultHM.get("error");

        Logger.log("Error: " + error, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);

        if(res != null && !res.isEmpty()) {
            ArrayList<String> updData = new ArrayList<>();
            
            
            updData.add(groupId);                      // 0 - for WHERE groupId = ?
            updData.add(String.valueOf(insertResult)); // 1 - for WHERE txnId = ?
            updData.add(access_token);                 // 2 - accessToken
            updData.add(res);                          // 3 - auResponse (full API response)
            updData.add(error);                        // 4 - error
            updData.add(error.isEmpty() ? "SUCCESS" : "FAILED"); // 5 - auApiResStatus
            updData.add(userId);                       // 6 - updatedBy
            updData.add(refresh_token);                // 7 - refreshToken
            
            
            try {
                intgCntrl.updateSwiftGPITxnDetails(updData);
            } catch (Throwable t) {
                Logger.log("Error while updating transaction details: " + updData, "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
            }
        }


       if(access_token != null && !access_token.isEmpty() && !expires_in.isEmpty()) {
    try {
        ArrayList<String> tokenData = new ArrayList<>();
        
      
        boolean tokenExists = intgCntrl.doesTokenExist(groupId, userId);
        
        if (tokenExists) {
            
            Logger.log("Token exists - preparing UPDATE data", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
            
            tokenData.add(groupId);                      // 0 - groupId
            tokenData.add(userId);                       // 1 - userId
            tokenData.add(access_token);                 // 2 - auAccessToken
            tokenData.add(expires_in);                   // 3 - expires_in (String "1799")
            tokenData.add(refresh_token);                // 4 - auRefreshToken
            tokenData.add(refresh_token_expires_in);     // 5 - refresh_token_expires_in (String "86399")
            
            int updated = intgCntrl.updateSenderAccessToken(tokenData);
            
            if (updated > 0) {
                Logger.log("Token updated successfully", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
            } else {
                Logger.log("Token update returned 0 rows", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
            }
        } else {
            
            Logger.log("Token not found - preparing INSERT data", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
            
            tokenData.add(groupId);                      // 0 - groupId
            tokenData.add(userId);                       // 1 - userId
            tokenData.add(userId);                       // 2 - loginId (using userId)
            tokenData.add(null);                         // 3 - rgtn (null)
            tokenData.add(access_token);                 // 4 - auAccessToken
            tokenData.add(expires_in);                   // 5 - expires_in (String "1799")
            tokenData.add(refresh_token);                // 6 - auRefreshToken
            tokenData.add(refresh_token_expires_in);     // 7 - refresh_token_expires_in (String "86399")
            
            int inserted = intgCntrl.insertSenderAccessToken(tokenData);
            
            if (inserted > 0) {
                Logger.log("New token record created successfully", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
            } else {
                Logger.log("Failed to create token record", "AUBankIntegration.java", logName + apiName, null, Logger.CRITICAL, groupId);
            }
        }
        
    } catch (Throwable t) {
        Logger.log(" Error in token insert/update logic", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
    }
}



    }

    respResult.put("refresh_token_expires_in", refresh_token_expires_in);
    respResult.put("token_type", token_type);
    respResult.put("access_token", access_token);
    respResult.put("refresh_token", refresh_token);
    respResult.put("expires_in", expires_in);
    respResult.put("error", error);

    Logger.log("Final response: " + respResult, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);

    return respResult;
}

	


	public Map<String, String> refreshSwiftAccessToken(AUBankIntegrationRequestDTO requestDto) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String logName = "AU_";
		String srcnw ="", error="", refresh_token_expires_in = "", token_type = "", access_token="", refresh_token = "", institution = "", expires_in = "";
		String groupId=(String)requestDto.getGroupId();
		String userId=(String)requestDto.getUserId();
		String grant_type =(String)requestDto.getSwift_grant_type();
		//String assertion =(String)requestDto.getSwift_assertion();
		String scope =(String)requestDto.getSwift_scope();

		
		String apiName	= "WISEAPI_REFRESH_SWIFT_ACCESS_TOKEN";
		
		{
			try {
				// check if access token is already available for the user and is valid then return the same
				IntegrationsController intgCntrl = new IntegrationsController();
				String userAccessToken = intgCntrl.getUserAccessToken(groupId, userId);

				Logger.log("Check for existing token ", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);

				if(userAccessToken != null && !userAccessToken.isEmpty()) {
					respResult.put("access_token", userAccessToken);
					respResult.put("error", error);
					return respResult;
				}
				
				Logger.log("existing token not found ", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
				
			} catch (Throwable t) {
				Logger.log("4003 Error in AUBankIntegration getUserAccessToken()  ", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
			}
		}
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			String refreshToken = "";
			try
			{
				refreshToken = (String)intgCntrl.getUserRefreshToken(groupId, userId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in generateSwiftAccessToken  ", "AUBankIntegration.java",logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if (null == refreshToken || refreshToken.isEmpty()) 
			{				
				Logger.log("refreshToken is null or empty from generateSwiftAccessToken  ", "AUBankIntegration.java", logName + apiName, null, Logger.CRITICAL, groupId);
				respResult.put("access_token", "");
				respResult.put("error", error);
				
				return respResult; 
			}
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",contentType="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in AUBankIntegration getApiPropDetails()  ", "AUBankIntegration.java",logName+apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "AUBankIntegration.java",logName+apiName, null, Logger.INFO,groupId);
		
			String userName="",password="";
			if(null != propMap && propMap.size() > 0)
			{
				userName 	  = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				contentType = propMap.get("contentType") == null ? "" : propMap.get("contentType");
			       
			}
			else
			{
				Logger.log("AUBankIntegration   Api  properties not found  for userId  :", "AUBankIntegration.java", logName+apiName, null, Logger.INFO, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			String userCredentials = userName + ":" + password;
			Base64Coder base64  = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			Logger.log("basicAuth :" + basicAuth+":", "AUBankIntegration.java", logName+apiName, null, Logger.CONF,groupId);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", contentType);
		    reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36");
			reqPropertyMap.put("AuAuthorization", "Bearer "+requestDto.getAccessToken());
		    reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			 reqValueList.add(requestDto.getSwift_grant_type() == null ? "refresh_token" : requestDto.getSwift_grant_type());
		     reqValueList.add(refreshToken);
		     reqValueList.add(requestDto.getSwift_scope() == null ? "swift.apitracker" : requestDto.getSwift_scope());
			api.setReqValueList(reqValueList);

			
			String res = "";
			
			api.setRequestBodyData();
			
			String requestString=api.getRequestBody();
			
			Logger.log("WiseAPI Create Transfer getURl() :" + api.getApiUrl()+":", "AUBankIntegration.java", "AUBankIntegration"+apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "AUBankIntegration.java", "AUBankIntegration_"+apiName, null, Logger.INFO,groupId);
				
			int insertResult=-1;
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);                   // 0 - groupId
			insData.add(userId);                    // 1 - userId
			insData.add("USER_LOGIN");           // 2 - loginId (required, not nullable)
			insData.add(null);                      // 3 - rgtn (nullable)
			insData.add("TOKEN_REFRESH");           // 4 - requestType
			insData.add(requestString);             // 5 - auRequest (the request body)
			insData.add(null);                      // 6 - sourceAmount (nullable)
			insData.add(userId);                    // 7 - createdBy
			insData.add(null);                      // 8 - accessToken (will be NULL on first insert)
			insData.add(null);                      // 9 - auResponse (will be NULL until API response received)
			insData.add(null);                      // 10 - error (will be NULL on success)
			insData.add(null);                      // 11 - auApiResStatus (will be NULL initially)
			insData.add(userId);                    // 12 - updatedBy
			insData.add(null);                      // 13 - conversionRate (nullable)
			insData.add(null);                      // 14 - fee (nullable)
			insData.add(null);                      // 15 - refreshToken (will be updated after API response)
			insData.add(grant_type);                // 16 - grantType
			insData.add(null);                 		// 17 - assertion
			insData.add(scope);                     // 18 - scope
			insData.add(requestString);             // 19 - requestBody
			insData.add(null);                      // 20 - statusCode (nullable)
			insData.add(null);                      // 21 - errorMessage (nullable)

			try
			{
				insertResult = intgCntrl.insertSwiftGPITxnDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSwiftGPITxnDetails tfData : " + insData, "AUBankIntegration.java", logName+apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "AUBankIntegration.java", logName+apiName, null, Logger.INFO,groupId);	
				}
			}
			
			Logger.log("res :" + res, "AUBankIntegration.java", logName+apiName, null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "AUBankIntegration.java", logName+apiName, null, Logger.INFO,groupId);	
					
			refresh_token_expires_in = (resultHM.containsKey("refresh_token_expires_in") ? (String)resultHM.get("refresh_token_expires_in") : "").trim();
			token_type = (resultHM.containsKey("token_type") ? (String)resultHM.get("token_type") : "").trim();
			srcnw = (resultHM.containsKey("srcnw") ? (String)resultHM.get("srcnw") : "").trim();
			access_token 	= resultHM.get("access_token") == null ? "" :resultHM.get("access_token").trim();
			refresh_token = (resultHM.containsKey("refresh_token") ? (String)resultHM.get("refresh_token") : "").trim();
			institution = (resultHM.containsKey("institution") ? (String)resultHM.get("institution") : "").trim();
			expires_in = (resultHM.containsKey("expires_in") ? (String)resultHM.get("expires_in") : "").trim();
	
//			if("HDFC".equalsIgnoreCase(groupId))
//				expires_in = resultHM.get("expires_in") == null ? "" :resultHM.get("expires_in");
//			
			error = resultHM.get("error") == null ? "" :resultHM.get("error");
						
			Logger.log("error :" + error, "AUBankIntegration.java", logName+apiName, null, Logger.INFO,groupId);			
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				 ArrayList<String> updData = new ArrayList<String>();
				    
				   
				    updData.add(groupId);                       // 0 - WHERE groupId = ?
				    updData.add(String.valueOf(insertResult));  // 1 - WHERE txnId = ?
				    updData.add(access_token);                  // 2 - accessToken
				    updData.add(res);                           // 3 - auResponse
				    updData.add(error);                         // 4 - error
				    updData.add(error.isEmpty() ? "SUCCESS" : "FAILED");// 5 - auApiResStatus
				    updData.add(userId);                        // 6 - updatedBy
				    updData.add(refresh_token);                 // 7 - refreshToken
		

				try
				{
					updateResult = intgCntrl.updateSwiftGPITxnDetails(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateSwiftGPITxnDetails tfData : " + updData, "AUBankIntegration.java", logName+apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
			if (null != access_token && !access_token.isEmpty() && !"".equals(expires_in == null ? "" : expires_in)) //"AU".equals(groupId) && 
			{
				try {
					
					
					ArrayList<String> updData = new ArrayList<>();
			        
			        
			        updData.add(groupId);                      // 0 - groupId
			        updData.add(userId);                       // 1 - userId
			        updData.add(access_token);                 // 2 - auAccessToken
			        updData.add(expires_in);                   // 3 - expires_in
			        updData.add(refresh_token);                // 4 - auRefreshToken
			        updData.add(refresh_token_expires_in);     // 5 - refresh_token_expires_in

					int updated = intgCntrl.updateSenderAccessToken(updData);
					Logger.log("New token updated in DB for user updateSenderAccessToken : " + updated, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
				} catch (Throwable t) {
					Logger.log("4003 Error in AUBankIntegration getUserAccessToken()  ", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
				}
			}
			
		}		
		
		respResult.put("refresh_token_expires_in", refresh_token_expires_in);
		respResult.put("srcnw", srcnw);
		respResult.put("token_type", token_type);
		respResult.put("access_token", access_token);
		respResult.put("refresh_token", refresh_token);
		respResult.put("institution", institution);
		respResult.put("expires_in", expires_in);
		respResult.put("error", error);
		
		Logger.log("final response respResult : " + respResult, "AUBankIntegration.java", logName+apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public Map<String, String> swiftGPIStatus(AUBankIntegrationRequestDTO requestDto) {
	    
	    HashMap<String, String> respResult = new HashMap<>();
	    String groupId = requestDto.getGroupId();
	    String userId = requestDto.getUserId();
	    String uetr = requestDto.getUetr();
	    String logName = "AU_";
	    String apiName = "SWIFT_GPI_STATUS";
	    
	    Logger.log("Starting swiftGPIStatus for UETR: " + uetr, 
	        "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	    
	    String access_token = "";
	    String error = "";
	    String paymentStatus = "";
	    String transactionStatus = "";
	    String transactionStatusReason = "";
	    String statusCode = "";
	    String settlementMethod = "";
	    String chargeBearer = "";
	    String forwardedTo = "";
	    String instructedAmount = "";
	    String instructedAmountCurrency = "";
	    String completedTimestamp = "";
	    
	    try {
	        IntegrationsController intgCntrl = new IntegrationsController();
	        
	        //  Get valid access token from DB
	        access_token = intgCntrl.getUserAccessToken(groupId, userId);
	        
	        Logger.log("Checking for valid access token in DB", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	        
	        // If no valid token,
	        if (access_token == null || access_token.isEmpty()) {
	            Logger.log(" No valid access token found" , "AUBankIntegration.java", logName + apiName, null, Logger.CRITICAL, groupId);
	            
	            
	        } else {
	            Logger.log(" Valid access token found in DB", "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	        }
	        
	        //Setup API Handler
	        APIHandler api = new APIHandler(groupId, apiName);
	        api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	        
	        if (!"Y".equals(api.getIntgCallFlag())) {
	            respResult.put("status", "F");
	            respResult.put("errorCode", "4003");
	            respResult.put("errorMessage", "API integration not enabled");
	            respResult.put("error", "Integration disabled");
	            Logger.log(" API integration flag is not enabled", "AUBankIntegration.java", logName + apiName, null, Logger.ERROR, groupId);
	            return respResult;
	        }
	        
	        //Configure API Request
	        api.setReqMethod("GET");
	        api.setPostQueryParamFlag(false);
	        
	        // Get timeout settings
	        HashMap<String, String> propMap = new HashMap<>();
	        try {
	            propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
	        } catch (Throwable t) {
	            Logger.log("Error in getApiPropDetails()", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
	        }
	        
	        String readTimeOut = propMap.get("readTimeOut") == null ? "10000" : propMap.get("readTimeOut");
	        String connectionTimeOut = propMap.get("connectionTimeOut") == null ? "10000" : propMap.get("connectionTimeOut");
	        
	        api.setConnectionTimeOut(Integer.parseInt(connectionTimeOut));
	        api.setReadTimeOut(Integer.parseInt(readTimeOut));
	        
	        //Set Request Headers
	        HashMap<String, String> reqPropertyMap = new HashMap<>();
	        reqPropertyMap.put("Content-Type", "application/json");
	        reqPropertyMap.put("Accept", "application/json");
	        reqPropertyMap.put("Authorization", "Bearer " + access_token);
	        reqPropertyMap.put("AuAuthorization", "Bearer "+requestDto.getAccessToken());
	        reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/41.0.2228.0 Safari/537.36");
	        api.setReqPropertyMap(reqPropertyMap);
	        
	        // Build API URL with UETR
	        api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),requestDto.getUetr()));	        
	        
	        Logger.log("API URL: " + api.getApiUrl(), "AUBankIntegration.java", logName + apiName, null, Logger.CONF, groupId);
	        
	        // Insert transaction record BEFORE API call
	        int insertResult = -1;
	        ArrayList<String> insData = new ArrayList<>();
	        insData.add(groupId);                    // 0
	        insData.add(userId);                     // 1
	        insData.add(userId);                     // 2 - loginId
	        insData.add(null);                       // 3 - rgtn
	        insData.add("SWIFT_GPI_STATUS");         // 4 - requestType
	        insData.add(uetr);                       // 5 - auRequest
	        insData.add(null);                       // 6 - sourceAmount
	        insData.add(userId);                     // 7 - createdBy
	        insData.add(access_token);               // 8 - accessToken
	        insData.add(null);                       // 9 - auResponse
	        insData.add(null);                       // 10 - error
	        insData.add(null);                       // 11 - auApiResStatus
	        insData.add(userId);                     // 12 - updatedBy
	        insData.add(null);                       // 13 - conversionRate
	        insData.add(null);                       // 14 - fee
	        insData.add(null);                       // 15 - refreshToken
	        insData.add(null);                       // 16 - grantType
	        insData.add(null);                       // 17 - assertion
	        insData.add(null);                       // 18 - scope
	        insData.add("GET " + api.getApiUrl());   // 19 - requestBody
	        insData.add(null);                       // 20 - statusCode
	        insData.add(null);                       // 21 - errorMessage
	        
	        try {
	            insertResult = intgCntrl.insertSwiftGPITxnDetails(insData);
	            Logger.log("Transaction record inserted: txnId=" + insertResult, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	        } catch (Throwable t) {
	            Logger.log("Error inserting transaction details", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
	        }
	        
	        // Execute API Call
	        String res = "";
	        if (insertResult > 0) {
	            if ("N".equals(api.getStopFlag())) {
	                res = api.executeApi();
	                Logger.log("API Response received: length=" + (res != null ? res.length() : 0), "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	            } else {
	                Logger.log("Daemon stopped - API call skipped", "AUBankIntegration.java", logName + apiName, null, Logger.CRITICAL, groupId);
	            }
	        }
	        
	        Logger.log("API Response: " + res, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	        
	        //  Parse Response
	        if (res != null && !res.isEmpty()) {
	            com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = 
	                new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
	            
	            ArrayList<String> reqData = new ArrayList<>();
	            reqData.add(res);
	            Map<String, String> resultHM = trjsonp.readJSONRequestData(reqData);
	            
	            Logger.log("Parsed Response: " + resultHM, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	            
	            // Extract SWIFT GPI fields 
	            paymentStatus = resultHM.get("payment_status") == null ? "" : resultHM.get("payment_status").trim();
	            transactionStatus = resultHM.get("transaction_status") == null ? "" : resultHM.get("transaction_status").trim();
	            transactionStatusReason = resultHM.get("transaction_status_reason") == null ? "" : resultHM.get("transaction_status_reason").trim();
	            statusCode = resultHM.get("status_code") == null ? "" : resultHM.get("status_code").trim();
	            settlementMethod = resultHM.get("settlement_method") == null ? "" : resultHM.get("settlement_method").trim();
	            chargeBearer = resultHM.get("charge_bearer") == null ? "" : resultHM.get("charge_bearer").trim();
	            forwardedTo = resultHM.get("forwarded_to") == null ? "" : resultHM.get("forwarded_to").trim();
	            instructedAmount = resultHM.get("instructed_amount") == null ? "" : resultHM.get("instructed_amount").trim();
	            instructedAmountCurrency = resultHM.get("instructed_amount_currency") == null ? "" : resultHM.get("instructed_amount_currency").trim();
	            completedTimestamp = resultHM.get("completed_timestamp") == null ? "" : resultHM.get("completed_timestamp").trim();
	            error = resultHM.get("error") == null ? "" : resultHM.get("error").trim();
	            
	            //Update transaction record
	            ArrayList<String> updData = new ArrayList<>();
	            updData.add(groupId);                       // 0 - WHERE groupId
	            updData.add(String.valueOf(insertResult));  // 1 - WHERE txnId
	            updData.add(access_token);                  // 2 - accessToken
	            updData.add(res);                           // 3 - auResponse
	            updData.add(error);                         // 4 - error
	            
	            String apiStatus = "FAILED";
	            if (error.isEmpty() && !transactionStatus.isEmpty()) {
	                apiStatus = "SUCCESS";
	            }
	            updData.add(apiStatus);                     // 5 - auApiResStatus
	            updData.add(userId);                        // 6 - updatedBy
	            updData.add(null);                          // 7 - refreshToken
	            
	            try {
	                int updateResult = intgCntrl.updateSwiftGPITxnDetails(updData);
	                Logger.log("Transaction updated - status: " + apiStatus + ", rows: " + updateResult, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	            } catch (Throwable t) {
	                Logger.log(" Error updating transaction details", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
	            }
	        } else {
	            error = "Empty response from SWIFT API";
	        }
	        
	    } catch (Throwable t) {
	        error = "Internal error: " + t.getMessage();
	        Logger.log("Exception in swiftGPIStatus", "AUBankIntegration.java", logName + apiName, t, Logger.CRITICAL, groupId);
	    }
	    
	    // Build response map
	    respResult.put("status", (error.isEmpty() && !transactionStatus.isEmpty()) ? "S" : "F");
	    respResult.put("errorCode", error.isEmpty() ? "" : "4004");
	    respResult.put("errorMessage", error.isEmpty() ? "" : error);
	    respResult.put("payment_status", paymentStatus);
	    respResult.put("transaction_status", transactionStatus);
	    respResult.put("transaction_status_reason", transactionStatusReason);
	    respResult.put("status_code", statusCode);
	    respResult.put("settlement_method", settlementMethod);
	    respResult.put("charge_bearer", chargeBearer);
	    respResult.put("forwarded_to", forwardedTo);
	    respResult.put("instructed_amount", instructedAmount);
	    respResult.put("instructed_amount_currency", instructedAmountCurrency);
	    respResult.put("completed_timestamp", completedTimestamp);
	    respResult.put("error", error);
	    
	    Logger.log("Final response: " + respResult, "AUBankIntegration.java", logName + apiName, null, Logger.INFO, groupId);
	    
	    return respResult;
	}
	
	
	public Map<String, String> branchLocator(BranchLocatorRequestDTO requestDto) {
	        
			HashMap<String, String> respResult = new HashMap<>();
	        String groupId = requestDto.getGroupId();
	        String userId = requestDto.getUserId();
	        Integer pincode = requestDto.getPincode();
	        Integer noOfBranches = requestDto.getNoOfBranches();
	        String apiName = "BRANCH_LOCATOR";
	        String logName = apiName+"_AUBankIntegration";
	        
	        Logger.log("Starting branchLocator for PIN code: " + pincode, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
	        
	        String error = "";
	        String branchesJson = "";
	        int totalBranches = 0;
	        String apiStatus = "F";  
	        int responseCode = 0;  
	        String orgId = null, appId = null ,  clientSecret = null, requestId= null ;
	        
	        try {
	            IntegrationsController intgCntrl = new IntegrationsController();
	            
	            APIHandler api = new APIHandler(groupId, apiName);
	            api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	            
	            if (!"Y".equals(api.getIntgCallFlag())) {
	                respResult.put("status", "F");
	                respResult.put("errorCode", "4003");
	                respResult.put("errorMessage", "API integration not enabled");
	                respResult.put("error", "Integration disabled");
	                Logger.log("API integration flag is not enabled", "AUBankIntegration.java", logName, null, Logger.ERROR, groupId);
	                return respResult;
	            }
	            
	            api.setReqMethod("POST");
	            
	            HashMap<String, String> propMap = new HashMap<>();
	            try {
	                propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
	            } catch (Throwable t) {
	                Logger.log("Error in getApiPropDetails()", "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
	            }
	            
	            
	            if (propMap != null && !propMap.isEmpty()) {
	            	 orgId =  propMap.get("orgid");
	            	 appId = propMap.get("appid");
	            	 clientSecret = propMap.get("clientsecret");
	            	 requestId = System.currentTimeMillis() + "";
	    		} else {
	    			Logger.log("propMap properties not found", "AUBankIntegration.java", logName, null,Logger.DEBUG, groupId);
	    		}
	            
	            String readTimeOut = propMap.get("readTimeOut") == null ? "10000" : propMap.get("readTimeOut");
	            String connectionTimeOut = propMap.get("connectionTimeOut") == null ? "10000" : propMap.get("connectionTimeOut");
	            
	            api.setConnectionTimeOut(Integer.parseInt(connectionTimeOut));
	            api.setReadTimeOut(Integer.parseInt(readTimeOut));
	            
	            HashMap<String, String> reqPropertyMap = new HashMap<>();
	            reqPropertyMap.put("Content-Type", "application/json");
	            reqPropertyMap.put("orgid", orgId);
	            reqPropertyMap.put("appid", appId);
	            reqPropertyMap.put("clientsecret", clientSecret);
	            reqPropertyMap.put("requestid", requestId);
	            api.setReqPropertyMap(reqPropertyMap);
	            
	            Logger.log("API URL: " + api.getApiUrl() + "\nRequest ID: " + requestId, "AUBankIntegration.java", logName, null, Logger.CONF, groupId);
	            
	            ArrayList<String> reqValueList = new ArrayList<String>();
	            
	            reqValueList.add(pincode.toString());
	            reqValueList.add(noOfBranches != null ? noOfBranches.toString() : "3");
	           
	            api.setReqValueList(reqValueList);
	            api.setRequestBodyData();
	            
	            Logger.log("Request Body: " + api.getRequestBody(), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
	            
	            int insertResult = -1;
	            ArrayList<String> insData = new ArrayList<>();
	            insData.add(groupId);                           // 0 - group_id
	            insData.add(userId);                            // 1 - user_id
	            insData.add(apiName);                  // 2 - request_type
	            insData.add(api.getRequestBody());              // 3 - request_body (JSON)
	            insData.add(userId);                            // 4 - created_by
	            

	            try {
	                insertResult = intgCntrl.insertBranchLocatorTxnDetails(insData);
	                Logger.log("Transaction record inserted: txnId=" + insertResult, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
	            } catch (Throwable t) {
	                Logger.log("Error inserting transaction details", "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
	            }
	            
	            String res = "";
	            if (insertResult > 0) {
	                if ("N".equals(api.getStopFlag())) {
	                    res = api.executeApi();
	                    Logger.log("API Response received" + ", Length: " + (res != null ? res.length() : 0), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
	                } else {
	                    Logger.log("API call skipped", "AUBankIntegration.java", logName, null, Logger.CRITICAL, groupId);
	                    error = "API call skipped";
	                }
	            }
	            
	            Logger.log("Raw API Response: " + res, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
	            
	            if (res != null && !res.isEmpty()) {

	                Logger.log("Raw API Response: " + res, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

	                try {

	                    JSONObject json = new JSONObject(res);

	               
	                    JSONObject nearestRoot = json.getJSONObject("GET_NEAREST_BRANCHES");

	                    JSONArray recordsArr = nearestRoot.getJSONArray("records");
	                    JSONObject recordObj = recordsArr.getJSONObject(0);

	                    JSONArray dataArr = recordObj.getJSONArray("data");
	                    JSONObject dataObj = dataArr.getJSONObject(0);

	                    String status = dataObj.optString("status", "");
	                    String code = dataObj.optString("code", "");
	                    String message = dataObj.optString("message", "");
	                    String errorResponse = dataObj.optString("errorResponse", "");

	                    apiStatus = "F";

	                    if ("SUCCESS".equalsIgnoreCase(status) && "0".equals(code)) {

	                        JSONObject responseObj = dataObj.getJSONObject("response");

	                        JSONArray nearestBranchesArr = responseObj.optJSONArray("nearestBranches");

	                        if (nearestBranchesArr != null && nearestBranchesArr.length() > 0) {

	                            apiStatus = "S";
	                            responseCode = 200;

	                            branchesJson = nearestBranchesArr.toString(); 
	                            totalBranches = nearestBranchesArr.length();

	                            Logger.log("Total branches found: " + totalBranches,"AUBankIntegration.java", logName, null, Logger.INFO, groupId);

	                        } else {
	                            error = "No nearest branches returned.";
	                        }

	                    } else {
	                        error = errorResponse.isEmpty() ? message : errorResponse;
	                    }

	                } catch (Exception ex) {
	                    apiStatus = "F";
	                    error = "Error parsing JSON: " + ex.getMessage();
	                    Logger.log(error, "AUBankIntegration.java", logName, ex, Logger.ERROR, groupId);
	                }

	            } else {
	                error = "Empty response from Branch Locator API";
	                apiStatus = "F";
	            }

	            
	            ArrayList<String> updData = new ArrayList<>();
                updData.add(groupId);                       // 0 - WHERE groupId
                updData.add(String.valueOf(insertResult));  // 1 - WHERE txnId
                updData.add(res.trim());                    // 2 - responseBody
                updData.add(apiStatus);                     // 3 - responseStatus
                
                try {
                    int updateResult = intgCntrl.updateBranchLocatorTxnDetails(updData);
                    if (updateResult == 0) {
                        Logger.log("WARNING: Transaction update affected 0 rows - txnId: " + insertResult, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
                    }
                    Logger.log("Transaction updated - status: " + apiStatus + ", responseCode: " + responseCode + ", rows: " + updateResult, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
                } catch (Throwable t) {
                    Logger.log("Error updating transaction details", "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
                }

	    }
	        catch (Throwable t) {  
	            error = "Internal error: " + t.getMessage();
	            apiStatus = "F";
	            Logger.log("Exception in branchLocator", "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
	        }
	        

            respResult.put("status", (apiStatus.equals("S") && totalBranches > 0) ? "S" : "F");
            respResult.put("errorCode", error.isEmpty() ? "" : "4004");
            respResult.put("errorMessage", error.isEmpty() ? "" : error);
            respResult.put("branchesJson", branchesJson);
            respResult.put("totalBranches", String.valueOf(totalBranches));
            respResult.put("responseCode", String.valueOf(responseCode));
            respResult.put("apiStatus", apiStatus);

            Logger.log("Final response: status=" + apiStatus + ", responseCode=" + responseCode + ", totalBranches=" + totalBranches, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

            return respResult;


   }

	public Map < String, String > utrDetailedInquiry(AUBankIntegrationRequestDTO requestDto) {

		  HashMap < String, String > respMap = new HashMap < > ();
		  String groupId = requestDto.getGroupId();
		  String userId = requestDto.getUserId();
		  String source = requestDto.getSource();
		  String utr = requestDto.getTxnRefNo();

		  String apiName = "UTR_VALIDATION", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";
	      String logName = apiName+"_AUBankIntegration";

		  IntegrationsController intCntrl = new IntegrationsController();

		  APIHandler api = new APIHandler(groupId, apiName);
		  api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		  Logger.log("api handler : " + api.toString() + "apiName : " + apiName, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

		  Logger.log("Starting utrDetailedInquiry for UTR: " + utr, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

		  if ("Y".equals(api.getIntgCallFlag())) {
		    api.setReqMethod("POST");
		    HashMap < String, String > propMap = new HashMap < String, String > ();

            try {
                propMap = intCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
            } catch (Throwable t) {
                Logger.log("Error in getApiPropDetails()", "AUBankIntegration.java", logName, t, "CRITICAL", api.getGroupId());
            }


            if (propMap != null && propMap.size() > 0) {
                readTimeOut = propMap.get("readTimeOut") == null ? "" : (String)propMap.get("readTimeOut");
                connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : (String)propMap.get("connectionTimeOut");
            } else {
                Logger.log("AUBankIntegration Api properties not found for userId", "AUBankIntegration.java", logName, (Throwable)null, "INFO", groupId);
            }

            Logger.log("readTimeOut : " + readTimeOut + "connectionTimeOut : " + connectionTimeOut, "AUBankIntegration.java", logName, (Throwable)null, "INFO", groupId);
            api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
            api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));


            HashMap<String, String> reqPropertyMap = new HashMap();

            reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36");
            reqPropertyMap.put("Content-Type", "application/json");
            reqPropertyMap.put("Authorization", "Bearer "+requestDto.getAccessToken());

		    api.setReqPropertyMap(reqPropertyMap);

		    //set for request body
		    ArrayList < String > reqValueList = new ArrayList < String > ();

		    reqValueList.add(source); //Source	
		    reqValueList.add(utr); //UTR		

		    api.setReqValueList(reqValueList);

		    api.setRequestBodyData();

    		Logger.log("getIntegrationDetails for api " + apiName + " : " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
    		IntegrationsController intgCntrl = new IntegrationsController();

		    int insertResult = -1;
		    ArrayList < String > insData = new ArrayList < > ();
		    insData.add(groupId); // 0 - group_id
		    insData.add(userId); // 1 - user_id
		    insData.add(apiName); // 2 - request_type
		    insData.add(api.getRequestBody()); // 3 - request_body (JSON)
		    insData.add(userId); // 4 - created_by

		    try {
		      insertResult = intgCntrl.insertBranchLocatorTxnDetails(insData);
		      Logger.log("Inserted UTR Validation request with txnId: " + insertResult, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
		    } catch (Throwable t) {
		      Logger.log("Error while calling insertAUBankApiDetails insData : " + insData, "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
		    }

		    //call api 
		    if (insertResult > 0) {
		      if ("N".equals(api.getStopFlag())) {
		        res = api.executeApi();
		      } else {
		        status = "U";

		        Logger.log("Daemon is stopped for api " + apiName + " : " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
		      }
		    }

		    Logger.log("Response for api " + apiName + " : " + res + "Insert Result : " + insertResult, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

		    String transactionReferenceNumber = "", amount = "", receivingCustomerName = "", valueDate = "", senderIFSC = "", iphref = "", receiverIFSC = "", senderAccountNumber = "", receiverAccountNumber = "", senderToReceiverInfo = "", sendingCustomerName = "", utrStatus = "", remarks = "", responseCode = "";

		    if (null != res && !"".equals(res)) {
		      try {
		        com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

		        Map tempRespMap = new HashMap();
		        ArrayList reqData = new ArrayList();
		        reqData.add(res);

		        tempRespMap = trjsonp.readJSONRequestData(reqData);

		        if (tempRespMap != null) {
		          String transactionResponseDetailed = tempRespMap.containsKey("TransactionResponseDetailed") ? (String) tempRespMap.get("TransactionResponseDetailed") : "";

		          if (null != transactionResponseDetailed && !"".equals(transactionResponseDetailed)) {
		            tempRespMap = new HashMap();
		            reqData = new ArrayList();
		            reqData.add(transactionResponseDetailed);

		            tempRespMap = trjsonp.readJSONRequestData(reqData);

		            transactionReferenceNumber = (String) tempRespMap.get("TransactionReferenceNumber") == null ? "" : (String) tempRespMap.get("TransactionReferenceNumber");
		            amount = (String) tempRespMap.get("Amount") == null ? "" : (String) tempRespMap.get("Amount");
		            receivingCustomerName = (String) tempRespMap.get("ReceivingCustomerName") == null ? "" : (String) tempRespMap.get("ReceivingCustomerName");
		            valueDate = (String) tempRespMap.get("ValueDate") == null ? "" : (String) tempRespMap.get("ValueDate");
		            senderIFSC = (String) tempRespMap.get("SenderIFSC") == null ? "" : (String) tempRespMap.get("SenderIFSC");
		            iphref = (String) tempRespMap.get("IPHREF") == null ? "" : (String) tempRespMap.get("IPHREF");
		            receiverIFSC = (String) tempRespMap.get("ReceiverIFSC") == null ? "" : (String) tempRespMap.get("ReceiverIFSC");
		            senderAccountNumber = (String) tempRespMap.get("SenderAccountNumber") == null ? "" : (String) tempRespMap.get("SenderAccountNumber");
		            receiverAccountNumber = (String) tempRespMap.get("ReceiverAccountNumber") == null ? "" : (String) tempRespMap.get("ReceiverAccountNumber");
		            senderToReceiverInfo = (String) tempRespMap.get("SenderToReceiverInfo") == null ? "" : (String) tempRespMap.get("SenderToReceiverInfo");
		            sendingCustomerName = (String) tempRespMap.get("SendingCustomerName") == null ? "" : (String) tempRespMap.get("SendingCustomerName");
		            utrStatus = (String) tempRespMap.get("Status") == null ? "" : (String) tempRespMap.get("Status");
		            remarks = (String) tempRespMap.get("Remarks") == null ? "" : (String) tempRespMap.get("Remarks");
		            responseCode = (String) tempRespMap.get("ResponseCode") == null ? "" : (String) tempRespMap.get("ResponseCode");

		            if ("0".equalsIgnoreCase(responseCode) && "S".equalsIgnoreCase(utrStatus))
		              status = "S";
		          }
		        }
		      } catch (Throwable t) {
		        Logger.log("Error while parsing api " + apiName + " response : " + res, "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
		      }

		      respMap.put("status", status);
		      respMap.put("transactionReferenceNumber", transactionReferenceNumber);
		      respMap.put("amount", amount);
		      respMap.put("receivingCustomerName", receivingCustomerName);
		      respMap.put("valueDate", valueDate);
		      respMap.put("senderIFSC", senderIFSC);
		      respMap.put("iphref", iphref);
		      respMap.put("receiverIFSC", receiverIFSC);
		      respMap.put("senderAccountNumber", senderAccountNumber);
		      respMap.put("receiverAccountNumber", receiverAccountNumber);
		      respMap.put("senderToReceiverInfo", senderToReceiverInfo);
		      respMap.put("sendingCustomerName", sendingCustomerName);
		      respMap.put("utrStatus", utrStatus);
		      respMap.put("remarks", remarks);
		      respMap.put("responseCode", responseCode);
		    } else {
		      status = "F";
		      respMap.put("status", status);
		    }
		    int updateResult = -1;

		    ArrayList < String > updData = new ArrayList < > ();
		    updData.add(groupId); // 0 - WHERE groupId
		    updData.add(String.valueOf(insertResult)); // 1 - WHERE txnId
		    updData.add(res != null ? res.trim() : ""); // 2 - responseBody  
		    updData.add(status); // 3 - responseStatus

		    try {
		      updateResult = intgCntrl.updateBranchLocatorTxnDetails(updData);
		      Logger.log("Updated UTR Validation response for txnId: " + insertResult + " with status: " + status, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
		    } catch (Throwable t) {
		      Logger.log("Error while calling updateAUBankApiDetails updData : " + updData, "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
		    }

		  } else {
		    Logger.log("Integartion is stopped for api " + apiName + " due to issues " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
		  }

		  Logger.log("respResult :" + respMap, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

		  return respMap;

		}
	public Map<String, String> pennyDrop(AUBankIntegrationRequestDTO requestDto) {

	    HashMap<String, String> respMap = new HashMap<>();
	    String groupId = requestDto.getGroupId();
	    String userId = requestDto.getUserId();
	    String ifsc = requestDto.getIfsc();
	    String accountNumber = requestDto.getAccountNumber();

	    String apiName = "PENNY_DROP", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";
	    String logName = apiName + "_AUBankIntegration";

	    IntegrationsController intCntrl = new IntegrationsController();

	    APIHandler api = new APIHandler(groupId, apiName);
	    api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	    Logger.log("api handler : " + api.toString() + "apiName : " + apiName, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

	    Logger.log("Starting pennyDrop for IFSC: " + ifsc + " Account: " + accountNumber, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

	    if ("Y".equals(api.getIntgCallFlag())) {
	        api.setReqMethod("POST");
	        HashMap<String, String> propMap = new HashMap<String, String>();

	        try {
	            propMap = intCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
	        } catch (Throwable t) {
	            Logger.log("Error in getApiPropDetails()", "AUBankIntegration.java", logName, t, "CRITICAL", api.getGroupId());
	        }

	        if (propMap != null && propMap.size() > 0) {
	            readTimeOut = propMap.get("readTimeOut") == null ? "" : (String) propMap.get("readTimeOut");
	            connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : (String) propMap.get("connectionTimeOut");
	        } else {
	            Logger.log("AUBankIntegration Api properties not found for userId", "AUBankIntegration.java", logName, (Throwable) null, "INFO", groupId);
	        }

	        Logger.log("readTimeOut : " + readTimeOut + "connectionTimeOut : " + connectionTimeOut, "AUBankIntegration.java", logName, (Throwable) null, "INFO", groupId);
	        api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "30000" : connectionTimeOut));
	        api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "30000" : readTimeOut));

	        HashMap<String, String> reqPropertyMap = new HashMap();

	        reqPropertyMap.put("User-Agent", "Mozilla/5.0 (Windows NT 6.1) AppleWebKit/537.36");
	        reqPropertyMap.put("Content-Type", "application/json");
	        reqPropertyMap.put("Authorization", "Bearer " + requestDto.getAccessToken());

	        api.setReqPropertyMap(reqPropertyMap);

	        //set for request body
	        ArrayList<String> reqValueList = new ArrayList<String>();

	        reqValueList.add(requestDto.getRequestId()); // requestId
	        reqValueList.add("FABL"); // channel
	        reqValueList.add("Y"); // consent
	        reqValueList.add(ifsc); // ifsc
	        reqValueList.add(accountNumber); // accountNumber

	        api.setReqValueList(reqValueList);

	        api.setRequestBodyData();

    		Logger.log("getIntegrationDetails for api " + apiName + " : " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
    		IntegrationsController intgCntrl = new IntegrationsController();
    		//insert api details 
    		int insertResult = -1;
		    ArrayList < String > insData = new ArrayList < > ();
		    insData.add(groupId); // 0 - group_id
		    insData.add(userId); // 1 - user_id
		    insData.add(apiName); // 2 - request_type
		    insData.add(api.getRequestBody()); // 3 - request_body (JSON)
		    insData.add(userId); // 4 - created_by

			    try {
			      insertResult = intgCntrl.insertBranchLocatorTxnDetails(insData);
			      Logger.log("Inserted Penny Drop request with txnId: " + insertResult, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
			    } catch (Throwable t) {
			      Logger.log("Error while calling insertAUBankApiDetails insData : " + insData, "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
			    }

	        //call api 
	        if (insertResult > 0) {
	            if ("N".equals(api.getStopFlag())) {
	                res = api.executeApi();
	            } else {
	                status = "U";

	                Logger.log("Daemon is stopped for api " + apiName + " : " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
	            }
	        }

	        Logger.log("Response for api " + apiName + " : " + res + "Insert Result : " + insertResult, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

	        String verifiedAccountNumber = "", verifiedIfsc = "", accountName = "", bankResponse = "", bankTxnStatus = "", requestId = "", statusCode = "";

	        if (null != res && !"".equals(res)) {
	            try {
	                com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

	                Map tempRespMap = new HashMap();
	                ArrayList reqData = new ArrayList();
	                reqData.add(res);

	                tempRespMap = trjsonp.readJSONRequestData(reqData);

	                if (tempRespMap != null) {
	                    statusCode = tempRespMap.containsKey("status-code") ? (String) tempRespMap.get("status-code") : "";
	                    requestId = tempRespMap.containsKey("request_id") ? (String) tempRespMap.get("request_id") : "";

	                    String result = tempRespMap.containsKey("result") ? (String) tempRespMap.get("result") : "";

	                    if (null != result && !"".equals(result)) {
	                        tempRespMap = new HashMap();
	                        reqData = new ArrayList();
	                        reqData.add(result);

	                        tempRespMap = trjsonp.readJSONRequestData(reqData);

	                        verifiedAccountNumber = (String) tempRespMap.get("accountNumber") == null ? "" : (String) tempRespMap.get("accountNumber");
	                        verifiedIfsc = (String) tempRespMap.get("ifsc") == null ? "" : (String) tempRespMap.get("ifsc");
	                        accountName = (String) tempRespMap.get("accountName") == null ? "" : (String) tempRespMap.get("accountName");
	                        bankResponse = (String) tempRespMap.get("bankResponse") == null ? "" : (String) tempRespMap.get("bankResponse");
	                        bankTxnStatus = (String) tempRespMap.get("bankTxnStatus") == null ? "" : (String) tempRespMap.get("bankTxnStatus");

	                        if ("101".equalsIgnoreCase(statusCode) && "true".equalsIgnoreCase(bankTxnStatus))
	                            status = "S";
	                    }
	                }
	            } catch (Throwable t) {
	                Logger.log("Error while parsing api " + apiName + " response : " + res, "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
	            }

			      respMap.put("status", status);
			      respMap.put("accountNumber", verifiedAccountNumber);
			      respMap.put("ifsc", verifiedIfsc);
			      respMap.put("accountName", accountName);
			      respMap.put("bankResponse", bankResponse);
			      respMap.put("bankTxnStatus", bankTxnStatus);
			      respMap.put("requestId", requestId);
			      respMap.put("statusCode", statusCode);
			    } else {
			      status = "F";
			      respMap.put("status", status);
			    }
			    int updateResult = -1;

			    ArrayList < String > updData = new ArrayList < > ();
			    updData.add(groupId); // 0 - WHERE groupId
			    updData.add(String.valueOf(insertResult)); // 1 - WHERE txnId
				updData.add(res != null ? res.trim() : ""); // 2 - responseBody
			    updData.add(status); // 3 - responseStatus

			    try {
			      updateResult = intgCntrl.updateBranchLocatorTxnDetails(updData);
			      Logger.log("Updated Penny Drop response for txnId: " + insertResult + " with status: " + status, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
			    } catch (Throwable t) {
			      Logger.log("Error while calling updateAUBankApiDetails updData : " + updData, "AUBankIntegration.java", logName, t, Logger.CRITICAL, groupId);
			    }

			  } else {
			    Logger.log("Integartion is stopped for api " + apiName + " due to issues " + api.toString(), "AUBankIntegration.java", logName, null, Logger.INFO, groupId);
			  }

			  Logger.log("respResult :" + respMap, "AUBankIntegration.java", logName, null, Logger.INFO, groupId);

			  return respMap;
			}
 
 }


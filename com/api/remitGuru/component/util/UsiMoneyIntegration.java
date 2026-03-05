package com.api.remitGuru.component.util;

import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.UsiMoneyIntegrationController;

public class UsiMoneyIntegration 
{
	static String propApiName ="USIMONEY_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	
	public HashMap<String, String> usiMoneyGetRate(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		UsiMoneyIntegrationController mgCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_GET_RATES";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode		= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode		= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String res 					= "";
		String parsingtag			= "getRate";
		String recvCountryName		= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		CountryController countryCntrl = new CountryController();
		ArrayList countryInfo= new ArrayList();
		
		
		try
		{
			countryInfo = countryCntrl.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("getCountryDetails():", "UsiMoneyIntegration.java", "usiMoneyGetRate", t, Logger.CRITICAL, groupId);
		}
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp	= (String [])countryInfo.get(0);	
			recvCountryName		= (temp[1] == null) ? "" : temp[1];
		}

		Logger.log("getCountryDetails: " + recvCountryCode+" ,name-"+recvCountryName, "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.CONF,groupId);

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyGetRate", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
			}
			else
			{
				Logger.log("usiMoneyGetRate  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(sendCurrencyCode);
			reqValueList.add(recvCountryName);
			reqValueList.add(recvCurrencyCode);
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyGetRate getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.CONF,groupId);
			Logger.log("usiMoneyGetRate- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(sendCountryCode);		//2
			exrateData.add(sendCurrencyCode);		//3
			exrateData.add(recvCountryCode);		//4
			exrateData.add(recvCurrencyCode);		//5
			exrateData.add(api.getRequestBody());	//6
			exrateData.add(status);					//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //08 	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneyGetRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertUsiMoneyGetRate- Error in calling insertUsiMoneyGetRate()", "UsiMoneyIntegration.java", "usiMoneyGetRate", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneyGetRate- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyGetRate- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO,groupId);	
				}
				
				String dcRate="",mwRate="",cpRate="",apiStatus="",responseCode="",message="",sourceCurrency="",destinationCurrency="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyGetRate", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyGetRate", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyGetRate", null, Logger.DEBUG,groupId);
						
						apiStatus 				= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						sourceCurrency 			= parsedResponse.get("source_currency") == null ? ""  : parsedResponse.get("source_currency").trim();
						destinationCurrency 	= parsedResponse.get("dest_currency") == null ? ""  : parsedResponse.get("dest_currency").trim();

						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus) /*&& (recvCurrencyCode==destinationCurrency) && (sendCurrencyCode==sourceCurrency)*/)
							{
								dcRate		 	= parsedResponse.get("account") == null ? ""  : parsedResponse.get("account").trim();
								cpRate 			= parsedResponse.get("cash_collection") == null ? ""  : parsedResponse.get("cash_collection").trim();
								mwRate 			= parsedResponse.get("mobile_transfer") == null ? ""  : parsedResponse.get("mobile_transfer").trim();
								status			= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
							}
							responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
							feeResponse.put("account", dcRate);
							feeResponse.put("cash_collection", cpRate);
							feeResponse.put("mobile_transfer", mwRate);
							feeResponse.put("status", status);
							feeResponse.put("responseCode", responseCode);
							feeResponse.put("apiStatus", apiStatus);
						}
						Logger.log("GetRateParseResponse:apiStatus-" + apiStatus+",dcRate-"+dcRate+",cpRate-"+cpRate+",mwrate-"+mwRate+",error-"+message, "API_Integrations.java", "usiMoneyGetRate", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyGetRate parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyGetRate API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(dcRate);//5
					exrateData.add(mwRate);//6
					exrateData.add(cpRate);//7
					exrateData.add(message);//8
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateUsiMoneyGetRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateusiMoneyGetRate- Error while calling updateusiMoneyGetRate exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyGetRate", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyGetRate Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyGetRate Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneyGetRate", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	
	/*  transaction status */
	
	public HashMap<String, String> usiMoneyGetTransactionStatus(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();
		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController mgCnt =new 
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController();
		String apiName				= "USI_MONEY_GET_TRANSACTION_STATUS";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String usiMoneyRefNum		= exData.get(2) == null ? "" : exData.get(2);
		String rgtn					= exData.get(3) == null ? "" : exData.get(3);
		String res 					= "";
		String parsingtag			= "getTransStatus";
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyGetTransactionStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				soapAction				= propMap.get(apiName) == null ? "" : propMap.get(apiName);
			}
			else
			{
				Logger.log("UsiMoneyTransactionStatus  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/x-www-form-urlencoded");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(usiMoneyRefNum);
			
			api.setReqValueList(reqValueList);
								
			api.setRequestBodyData();
			
			Logger.log("UsiMoneyTransactionStatus getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.CONF,groupId);
			Logger.log("UsiMoneyTransactionStatus- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(usiMoneyRefNum);			//2
			exrateData.add(rgtn);				    //3
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);					//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneyGetTransactionStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertUsiMoneyTransactionStatus- Error in calling insertUsiMoneyTransactionStatus()", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneyTransactionStatus- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "UsiMoneyTransactionStatus", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("UsiMoneyTransactionStatus- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);	
				}
				
				String transStatus="",apiStatus="",responseCode="",message="",errorCode="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				com.api.remitGuru.component.util.UsiMoneyIntegration hblInt=new com.api.remitGuru.component.util.UsiMoneyIntegration();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse =hblInt.convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyGetTransactionStatus", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyGetTransactionStatus", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyGetTransactionStatus", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("statusFlag") == null ? ""  : parsedResponse.get("statusFlag").trim();
						String responseId 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								transStatus		 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
								status			= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								errorCode			= parsedResponse.get("errorCode") == null ? ""  : parsedResponse.get("errorCode").trim();
							}
						
							feeResponse.put("transStatus", transStatus);
							feeResponse.put("trans_ref", usiMoneyRefNum);
							feeResponse.put("status", status);
							feeResponse.put("apiStatus", apiStatus);
							feeResponse.put("errorCode", errorCode);
							feeResponse.put("message", message);
							
						}
						Logger.log("UsiMoneyTransactionStatusParseResponse:apiStatus-" + apiStatus+",status-"+status+",transRefNo-"+usiMoneyRefNum+",error-"+message, "API_Integrations.java", "usiMoneyGetTransactionStatus", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("UsiMoneyTransactionStatus parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("UsiMoneyTransactionStatus API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(transStatus);	//04
					exrateData.add(status);			//05
					exrateData.add(errorCode);		//6	
					exrateData.add(message);		//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					Logger.log("exrateData test "  + exrateData, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);
										
					try
					{
						updateResult = mgCnt.updateUsiMoneyGetTransactionStatus(exrateData);
						
					}
					catch(Throwable t)
					{
						Logger.log("updateUsiMoneyTransactionStatus- Error while calling updateUsiMoneyGetTransactionStatus exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("UsiMoneyTransactionStatus Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);
		}	
		
		Logger.log("UsiMoneyTransactionStatus Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	// transaction status by agent 
	public HashMap<String, String> usiMoneyGetTransactionStatusByAgent(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();
		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController mgCnt =new 
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController();
		String apiName				= "USI_MONEY_GET_TRANSACTION_STATUS_BY_AGENT";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String transactionRefNo		= exData.get(2) == null ? "" : exData.get(2);
		String rgtn					= exData.get(3) == null ? "" : exData.get(3);
		String res 					= "";
		String parsingtag			= "getTransStatus";
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),"USIMONEY_INTEGRATIONS");
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyGetTransactionStatusByAgent", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				soapAction				= propMap.get(apiName) == null ? "" : propMap.get(apiName);
			}
			else
			{
				Logger.log("usiMoneyGetTransactionStatusByAgent  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/x-www-form-urlencoded");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(transactionRefNo);
			
			api.setReqValueList(reqValueList);
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyGetTransactionStatusByAgent getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.CONF,groupId);
			Logger.log("usiMoneyGetTransactionStatusByAgent- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(transactionRefNo);		//2
			exrateData.add(rgtn);				    //3
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);					//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneyGetTransactionStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertusiMoneyGetTransactionStatusByAgent- Error in calling insertusiMoneyGetTransactionStatusByAgent()", "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertusiMoneyGetTransactionStatusByAgent- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyGetTransactionStatusByAgent- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO,groupId);	
				}
				
				String transStatus="",apiStatus="",responseCode="",message="",errorCode="",usiMoneyRefNum="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				com.api.remitGuru.component.util.UsiMoneyIntegration hblInt=new com.api.remitGuru.component.util.UsiMoneyIntegration();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse =convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyGetTransactionStatusByAgent", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("statusFlag") == null ? ""  : parsedResponse.get("statusFlag").trim();
						String responseId 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								transStatus		 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
								usiMoneyRefNum		= parsedResponse.get("trans_ref") == null ? ""  : parsedResponse.get("trans_ref").trim();
								status				= "S";
							}
							else
							{
								message		 		= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								errorCode			= parsedResponse.get("errorCode") == null ? ""  : parsedResponse.get("errorCode").trim();
							}
							
							feeResponse.put("transStatus", transStatus);
							feeResponse.put("trans_ref", usiMoneyRefNum);
							feeResponse.put("status", status);
							feeResponse.put("apiStatus", apiStatus);
							feeResponse.put("errorCode", errorCode);
							feeResponse.put("message", message);
						}
						Logger.log("usiMoneyGetTransactionStatusByAgentParseResponse:apiStatus-" + apiStatus+",status-"+status+",transRefNo-"+usiMoneyRefNum+",error-"+message, "API_Integrations.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyGetTransactionStatusByAgent parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyGetTransactionStatusByAgent API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(transStatus);	//04
					exrateData.add(status);			//05
					exrateData.add(errorCode);		//6		
					exrateData.add(message);		//7	
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
										
					try
					{
						updateResult = mgCnt.updateUsiMoneyGetTransactionStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateusiMoneyGetTransactionStatusByAgent- Error while calling updateUsiMoneyGetTransactionStatus exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyGetTransactionStatusByAgent Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyGetTransactionStatusByAgent Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatusByAgent", null, Logger.INFO,groupId);
		return feeResponse;
	}

	public HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception 
	{
        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	Logger.log("tagName : " + tagName +  " actual Response  : " + xmlString  , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	Logger.log("xmlMap : " + xmlMap.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		if("getRate".equals(tagName))
        		{
        			HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
					
					Logger.log("response : " + response.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
					
            		String status 		=response.get("status")==null ? "":response.get("status").toString();
            		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();

					if (response.get("result")!=null)
                	{
                		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                		
                		for (Map.Entry<String, Object> k : result.entrySet()) 
    					{
            				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
            			}
                    	Logger.log("result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                    	if ("SUCCESS".equalsIgnoreCase(status))
                    	{
                    		HashMap<String,Object> rate =  (HashMap<String,Object>)result.get("rate");
                			
                        	Logger.log("rate : " + rate.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
                        	
                        	for (Map.Entry<String, Object> k : rate.entrySet()) 
        					{
                				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                			}
                    	}
                    	else
                    	{
                    		for (Map.Entry<String, Object> k : result.entrySet()) 
        					{
                				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                			}
                    	}
                    	
                    	respMap.put("status", status);
                    	respMap.put("responseId", responseid);
                	}
        		}
        		// get transaction Status 
        		
        		else if("getTransStatus".equals(tagName))
        		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
    					
                		String statusFlag 		=response.get("status")==null ? "":response.get("status").toString();
                		String responseid 		=response.get("responseId")==null ? "":response.get("responseId").toString();
                		
                		if(null != response && response.size()>0)
                		{
                			try
                			{
                				HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                    			
                            	Logger.log("getTransStatus-result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                            	if ("SUCCESS".equalsIgnoreCase(statusFlag))
                            	{
                                	
                                	for (Map.Entry<String, Object> k : result.entrySet()) 
                					{
                        				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                        			}
                            	}
                            	else
                            	{
        											
        							String errorCode =response.get("response_code")==null ? "":response.get("response_code").toString();
                            		
        							for (Map.Entry<String, Object> k : result.entrySet()) 
                					{
                        				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                        				Logger.log("usiMoneyGetTransactionStatus Integration final feeResponse : " + result, "UsiMoneyIntegration.java", "usiMoneyGetTransactionStatus", null, Logger.INFO,groupId);
                                		
                					}
        								respMap.put("errorCode", errorCode);
                            	}
                            	
                            	respMap.put("statusFlag", statusFlag);
                            	respMap.put("responseId", responseid);
                			}
                			catch (Throwable t) 
                			{
                				Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneySearchSender", t, Logger.CRITICAL, groupId);
                			}
                		}
        			}
        			catch (Throwable t) 
        			{
        				Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneySearchSender", t, Logger.CRITICAL, groupId);
        			}
        		}
        		
        		//createSender
        		else if("createSender".equals(tagName))
        		{
        			try 
					{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
    					
        				if(null != response && response.size()>0)
        				{
        					String status 			=response.get("status")==null ? "":response.get("status").toString().trim();
                    		String responseid 		=response.get("responseId")==null ? "":response.get("responseId").toString();
                    		String new_remitter_id 	=response.get("new_remitter_id")==null ? "":response.get("new_remitter_id").toString();

        					if (response.get("result")!=null)
                        	{
                        		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                    			
                            	Logger.log("createSender: result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                            	if ("FAIL".equalsIgnoreCase(status))
                            	{
                            		String message 	=result.get("message")==null ? "":result.get("message").toString();
                                	respMap.put("message", message);
                            	}
                        	}
        					
        					respMap.put("status", status);
                        	respMap.put("responseId", responseid);
                        	respMap.put("new_remitter_id", new_remitter_id);
        				}
                		
					}
        			catch (Throwable t) 
					{
						Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
					}
        		}
        		else if ("updateSender".equalsIgnoreCase(tagName))
        		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
    					
                		String status 		=response.get("status")==null ? "":response.get("status").toString().trim();
                		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();

                		if (null != response && response.size()>0)
                		{
                			if (response.get("result")!=null)
                        	{
                        		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                    			
                            	Logger.log("updateSender-result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                            	if ("SUCCESS".equalsIgnoreCase(status))
                            	{
                            		HashMap<String,Object> remitter =(HashMap<String,Object>)(result.get("remitter")==null ? "": result.get("remitter"));
                                	
                            		Logger.log("updateSender-remitter : " + remitter.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
                            	
                                	for (Map.Entry<String, Object> k : remitter.entrySet()) 
                					{
                        				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                        			}
                            	}
                            	else                  	
                            	{
                            		String message 	=result.get("message")==null ? "":result.get("message").toString();
                                	respMap.put("message", message);
                            	}
                        	}
        					
        					respMap.put("status", status);
                        	respMap.put("responseId", responseid);
                		}
    					
        			}
        			catch (Throwable t) 
					{
						Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
					}
        			
        		}
        		else if ("searchSender".equalsIgnoreCase(tagName))
        		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
    					
                		String status 		=response.get("status")==null ? "":response.get("status").toString();
                		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();

    					if (response.get("result")!=null)
                    	{
                    		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                			
                        	Logger.log("searchSender - result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                        	if ("SUCCESS".equalsIgnoreCase(status))
                        	{
                        		try 
            					{
                        			HashMap<String,Object> remitters =  (HashMap<String,Object>)result.get("remitters");
                        			
                        			if(null !=remitters && remitters.size()>0)
                        			{
                        				try 
                    					{
                        					HashMap<String,Object> remitter =  (HashMap<String,Object>)remitters.get("remitter");
                        					
                        					if (null != remitter && remitter.size()>0)
                        					{
                        						for (Map.Entry<String, Object> k : remitter.entrySet()) 
                     	    					{
                     	            				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                     	            			}
                        					}
                    					} 
                    					catch (Throwable t) 
                    					{
                    						Logger.log("Error while parsing usiMoneySearchSender response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
                    					}
                        			}
            					} 
            					catch (Throwable t) 
            					{
            						Logger.log("Error while parsing usiMoneySearchSender response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
            					}
                        	}
                        	else                  	
                        	{
                        		String message 	=result.get("message")==null ? "":result.get("message").toString();
                            	respMap.put("message", message);
                        	}
                    	}
    					
    					respMap.put("status", status);
                    	respMap.put("responseId", responseid);
        			}
        			catch (Throwable t) 
					{
						Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
					}
        		}
        		else if("createReceiver".equals(tagName))
        		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
    					
                		String status 				=response.get("status")==null ? "":response.get("status").toString();
                		String responseid 			=response.get("responseId")==null ? "":response.get("responseId").toString();
                		String new_beneficiary_id 	=response.get("new_beneficiary_id")==null ? "":response.get("new_beneficiary_id").toString();

    					if (response.get("result")!= null)
                    	{
                    		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                			
                        	Logger.log("createReceiver-result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                        	if ("FAIL".equalsIgnoreCase(status))
                        	{
                        		String message 	=result.get("message")==null ? "":result.get("message").toString();
                            	respMap.put("message", message);
                            	
                            	//check already beneficiary Exist Error
                            	if (response.get("error_data")!= null)
                            	{
                            		HashMap<String,Object> errorData =  (HashMap<String,Object>)response.get("error_data");
                                	Logger.log("error_data-result : " + errorData.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
                                	
                                	String existingBeneficiaryId 	= errorData.get("existing_beneficiary_id")==null ? "":errorData.get("existing_beneficiary_id").toString();
                                	Logger.log("existingBeneficiaryId : " +existingBeneficiaryId , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
                                	
                                	respMap.put("existingBeneficiaryId", existingBeneficiaryId);
                            	}
                            	
                        	}
                    	}
    					
    					respMap.put("status", status);
                    	respMap.put("responseId", responseid);
                    	respMap.put("new_beneficiary_id", new_beneficiary_id);
        			}
        			catch (Throwable t) 
					{
						Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
					}
        		}
        		else if("updateReciever".equals(tagName))
        		{
        			try 
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
     					
                 		String status 		=response.get("status")==null ? "":response.get("status").toString();
                 		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();
                 		
     					if (response.get("result")!=null)
                     	{
     						HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
         					Logger.log("updateReciever- result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

     						if ("SUCCESS".equalsIgnoreCase(status))
     						{
     							try 
            					{
     								HashMap<String,Object> beneficiary =  (HashMap<String,Object>)result.get("beneficiary");
                    					
                    					if (null != beneficiary && beneficiary.size()>0)
                    					{
                    						for (Map.Entry<String, Object> k : beneficiary.entrySet()) 
                 	    					{
                 	            				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                 	            			}
                    					}
            					} 
            					catch (Throwable t) 
            					{
            						Logger.log("Error while parsing usiMoneySearchSender response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
            					}
     						}
     						else
     						{
     							String message 	=result.get("message")==null ? "":result.get("message").toString();
                             	respMap.put("message", message);
     						}
                     	}
     					respMap.put("status", status);
                     	respMap.put("responseId", responseid);
        			}
        			catch (Throwable t) 
					{
						Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
					}
         		}
        		else if("searchReciver".equals(tagName))
         		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
        				
                 		String status 		=response.get("status")==null ? "":response.get("status").toString();
                 		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();

     					if (response.get("result")!=null)
                     	{
     						HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
    	             			
    	                     Logger.log("searchReciver- result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

     						if ("SUCCESS".equalsIgnoreCase(status))
     						{
     							try 
            					{
                        			HashMap<String,Object> beneficiaries =  (HashMap<String,Object>)result.get("beneficiaries");
                        			
                        			if(null !=beneficiaries && beneficiaries.size()>0)
                        			{
             	                     	Logger.log("beneficiaries : " + beneficiaries.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
                        				try 
                    					{
                        					HashMap<String,Object> beneficiary =  (HashMap<String,Object>)beneficiaries.get("beneficiary");
                        					
                        					if (null != beneficiary && beneficiary.size()>0)
                        					{
                     	                     	Logger.log("beneficiary : " + beneficiary.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                        						for (Map.Entry<String, Object> k : beneficiary.entrySet()) 
                     	    					{
                     	            				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                     	            			}
                        					}
                    					} 
                    					catch (Throwable t) 
                    					{
                    						Logger.log("Error while parsing usiMoneySearchReceiver response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
                    					}
                        			}
            					} 
            					catch (Throwable t) 
            					{
            						Logger.log("Error while parsing usiMoneySearchReceiver response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
            					}
     						}
     						else
     						{
     							String message 	=result.get("message")==null ? "":result.get("message").toString();
                            	respMap.put("message", message);
     						}
                     	}
     					respMap.put("status", status);
                     	respMap.put("responseId", responseid);
        			}
        			catch (Throwable t) 
					{
						Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
					}
         		}
        		else if ("createTransaction".equalsIgnoreCase(tagName))
        		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
                		String status 		=response.get("status")==null ? "":response.get("status").toString();
                		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();
                		
                		if (null != response && response.size()>0)
                		{
                			try
                			{
                        		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                            	Logger.log("createTransaction-result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                            	if ("SUCCESS".equalsIgnoreCase(status))
                            	{
                                	for (Map.Entry<String, Object> k : result.entrySet()) 
                					{
                        				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                        			}
                            	}
                            	else                  	
                            	{
                            		String message 	=result.get("message")==null ? "":result.get("message").toString();
                                	respMap.put("message", message);
                            	}
                        	
                			}
                			catch (Throwable t) 
                			{
                				Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
                			}
                		}
                		respMap.put("statusFlag", status);
                    	respMap.put("responseId", responseid);
        			}
        			catch (Throwable t) 
        			{
        				Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
        			}
        		}
        		else if ("confirmTransaction".equalsIgnoreCase(tagName))
        		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
    					
                		String status 		=response.get("status")==null ? "":response.get("status").toString().trim();
                		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();
                		
                		if (null != response && response.size()>0)
                		{
                			if (response.get("result")!=null)
                        	{
                        		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                    			
                            	Logger.log("confirmTransaction- result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                            	if ("SUCCESS".equalsIgnoreCase(status))
                            	{
                                	for (Map.Entry<String, Object> k : result.entrySet()) 
                					{
                        				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                        			}
                            	}
                            	else                  	
                            	{
                            		String message 	=result.get("message")==null ? "":result.get("message").toString();
                                	respMap.put("message", message);
                            	}
                        	}
                		}
                		respMap.put("statusFlag", status);
                    	respMap.put("responseId", responseid);
        			}
        			catch (Throwable t) 
        			{
        				Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
        			}
        		}
        		else if ("verifysender".equalsIgnoreCase(tagName))
        		{
        			try
        			{
        				HashMap<String,Object> response =  (HashMap<String,Object>)xmlMap.get("response");
    					
                		String status 		=response.get("status")==null ? "":response.get("status").toString().trim();
                		String responseid 	=response.get("responseId")==null ? "":response.get("responseId").toString();

                		if (null != response && response.size()>0)
                		{
                			if (response.get("result")!=null)
                        	{
                        		HashMap<String,Object> result =  (HashMap<String,Object>)response.get("result");
                    			
                            	Logger.log("verifysender-result : " + result.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);

                            	if ("SUCCESS".equalsIgnoreCase(status))
                            	{
                            		HashMap<String,Object> remitter =(HashMap<String,Object>)(result.get("remitter")==null ? "": result.get("remitter"));
                                	
                            		Logger.log("verifysender-remitter : " + remitter.toString() , "UsiMoneyIntegration.java", "usiMoneyXmlParsing", null, Logger.INFO, groupId);
                            	
                                	for (Map.Entry<String, Object> k : remitter.entrySet()) 
                					{
                        				if(k.getValue() instanceof String) respMap.put(k.getKey(), (String) k.getValue());
                        			}
                            	}
                            	else                  	
                            	{
                            		String message 	=result.get("message")==null ? "":result.get("message").toString();
                                	respMap.put("message", message);
                            	}
                        	}
        					
        					respMap.put("status", status);
                        	respMap.put("responseId", responseid);
                		}
    					
        			}
        			catch (Throwable t) 
					{
						Logger.log("Error while parsing "+tagName+" response", "API_Integrations.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
					}
        			
        		}
        	 }
        }
        catch(Throwable t)
		{
			Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "UsiMoneyIntegration.java", "usiMoneyXmlParsing", t, Logger.CRITICAL, groupId);
		}

        return respMap;
    }
	
	public HashMap<String, String> usiMoneyCreateSender(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		UsiMoneyIntegrationController mgCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_CREATE_REMITTER";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode		= exData.get(2) == null ? "" : exData.get(2);
		String firstName			= exData.get(3) == null ? "" : exData.get(3).trim();
		String lastName				= exData.get(4) == null ? "" : exData.get(4).trim();
		String address				= exData.get(5) == null ? "" : exData.get(5).trim();
		String city					= exData.get(6) == null ? "" : exData.get(6).trim();
		String nationality			= exData.get(7) == null ? "" : exData.get(7).trim();
		String mobile				= exData.get(8) == null ? "" : exData.get(8).trim();
		String idExpiryDate			= exData.get(9) == null ? "" : exData.get(9).trim();
		String idNumber				= exData.get(10) == null ? "" : exData.get(10).trim();
		String idIssueCountry		= exData.get(11) == null ? "" : exData.get(11).trim();
		String dob					= exData.get(12) == null ? "" : exData.get(12).trim();
		String postCode				= exData.get(13) == null ? "" : exData.get(13).trim();
		String gender				= exData.get(14) == null ? "" : exData.get(14).trim();
		String idType				= "National_ID";
		String senderStatus			= "valid";
		String senderType			= "registered";
		String res 					= "";
		String parsingtag			= "createSender";
		String requestType			= "CREATE";
		String usiSenderId			= "";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		CountryController countryCntrl = new CountryController();
		ArrayList countryInfo= new ArrayList();
		

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="",encodingType="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyCreateSender", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
			}
			else
			{
				Logger.log("usiMoneyCreateSender  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			try 
			{
				firstName 	= URLEncoder.encode(firstName, encodingType);
				lastName 	= URLEncoder.encode(lastName, encodingType);
				address 	= URLEncoder.encode(address, encodingType);
				city 		= URLEncoder.encode(city, encodingType);
				postCode 	= URLEncoder.encode(postCode, encodingType);
				mobile 		= URLEncoder.encode(mobile, encodingType);
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
	    	}
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(firstName);
			reqValueList.add(lastName);
			reqValueList.add(senderType);
			reqValueList.add(senderStatus);
			reqValueList.add(address);
			reqValueList.add(city);
			reqValueList.add(nationality);
			reqValueList.add(postCode);
			reqValueList.add(mobile);
			reqValueList.add(idType);
			reqValueList.add(idExpiryDate);
			reqValueList.add(idNumber);
			reqValueList.add(dob);
			reqValueList.add(idIssueCountry);
			reqValueList.add(gender);
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyCreateSender getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.CONF,groupId);
			Logger.log("usiMoneyCreateSender- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(sendCountryCode);		//2
			exrateData.add(requestType);			//3
			exrateData.add(usiSenderId);			//4
			exrateData.add(api.getRequestBody());	//5
			exrateData.add(status);					//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //07	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneySender(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertUsiMoneySender- Error in calling insertUsiMoneySender()", "UsiMoneyIntegration.java", "usiMoneyCreateSender", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneySender- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyCreateSender- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);	
				}
				
				String new_remitter_id="",apiStatus="",responseCode="",message="",error="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyCreateSender", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyCreateSender", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyCreateSender", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								new_remitter_id		 	= parsedResponse.get("new_remitter_id") == null ? ""  : parsedResponse.get("new_remitter_id").trim();
								status					= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								error			= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
							}
							responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
							feeResponse.put("new_remitter_id", new_remitter_id);
							feeResponse.put("status", status);
							feeResponse.put("message", message);
							feeResponse.put("responseCode", responseCode);
							feeResponse.put("apiStatus", apiStatus);
							feeResponse.put("error", error);
						}
						Logger.log("GetRateParseResponse:apiStatus-" + apiStatus+",new_remitter_id-"+new_remitter_id+",message-"+message+",error-"+error, "API_Integrations.java", "usiMoneyCreateSender", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyCreateSender parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyCreateSender API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(new_remitter_id);//5
					exrateData.add(message);//6
					exrateData.add(error);//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateUsiMoneySender(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateusiMoneyCreateSender- Error while calling updateUsiMoneySender exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyCreateSender", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyCreateSender Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyCreateSender Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> usiMoneyUpdateSender(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		UsiMoneyIntegrationController mgCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_UPDATE_REMITTER";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode		= exData.get(2) == null ? "" : exData.get(2);
		String firstName			= exData.get(3) == null ? "" : exData.get(3).trim();
		String lastName				= exData.get(4) == null ? "" : exData.get(4).trim();
		String address				= exData.get(5) == null ? "" : exData.get(5).trim();
		String city					= exData.get(6) == null ? "" : exData.get(6).trim();
		String nationality			= exData.get(7) == null ? "" : exData.get(7).trim();
		String mobile				= exData.get(8) == null ? "" : exData.get(8).trim();
		String idExpiryDate			= exData.get(9) == null ? "" : exData.get(9).trim();
		String idNumber				= exData.get(10) == null ? "" : exData.get(10).trim();
		String idIssueCountry		= exData.get(11) == null ? "" : exData.get(11).trim();
		String dob					= exData.get(12) == null ? "" : exData.get(12).trim();
		String postCode				= exData.get(13) == null ? "" : exData.get(13).trim();
		String usiSenderId			= exData.get(14) == null ? "" : exData.get(14).trim();
		String gender				= exData.get(15) == null ? "" : exData.get(15).trim();
		String idType				= "National_ID";
		String senderStatus			= "valid";
		String senderType			= "registered";
		String res 					= "";
		String parsingtag			= "updateSender";
		String requestType			= "UPDATE";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		CountryController countryCntrl = new CountryController();
		ArrayList countryInfo= new ArrayList();
		

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="",encodingType="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyUpdateSender", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
			}
			else
			{
				Logger.log("usiMoneyUpdateSender  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			try 
			{
				firstName 	= URLEncoder.encode(firstName, encodingType);
				lastName 	= URLEncoder.encode(lastName, encodingType);
				address 	= URLEncoder.encode(address, encodingType);
				city 		= URLEncoder.encode(city, encodingType);
				postCode 	= URLEncoder.encode(postCode, encodingType);
				mobile 		= URLEncoder.encode(mobile, encodingType);
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
	    	}
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(firstName);
			reqValueList.add(lastName);
			reqValueList.add(senderType);
			reqValueList.add(senderStatus);
			reqValueList.add(address);
			reqValueList.add(city);
			reqValueList.add(nationality);
			reqValueList.add(postCode);
			reqValueList.add(mobile);
			reqValueList.add(idType);
			reqValueList.add(idExpiryDate);
			reqValueList.add(idNumber);
			reqValueList.add(dob);
			reqValueList.add(idIssueCountry);
			reqValueList.add(usiSenderId);
			reqValueList.add(gender);
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyUpdateSender getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.CONF,groupId);
			Logger.log("usiMoneyUpdateSender- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(sendCountryCode);		//2
			exrateData.add(requestType);			//3
			exrateData.add(usiSenderId);			//4
			exrateData.add(api.getRequestBody());	//5
			exrateData.add(status);					//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //07	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneySender(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertUsiMoneySender- Error in calling insertUsiMoneySender()", "UsiMoneyIntegration.java", "usiMoneyUpdateSender", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneySender- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyUpdateSender- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.INFO,groupId);	
				}
				
				String new_remitter_id="",apiStatus="",responseCode="",message="",error="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyUpdateSender", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyUpdateSender", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyUpdateSender", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								new_remitter_id		 	= parsedResponse.get("remitter_id") == null ? ""  : parsedResponse.get("remitter_id").trim();
								status					= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								error			= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
							}
							responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
							feeResponse.put("new_remitter_id", new_remitter_id);
							feeResponse.put("status", status);
							feeResponse.put("message", message);
							feeResponse.put("responseCode", responseCode);
							feeResponse.put("apiStatus", apiStatus);
							feeResponse.put("error", error);
						}
						Logger.log("GetRateParseResponse:apiStatus-" + apiStatus+",new_remitter_id-"+new_remitter_id+",message-"+message+",error-"+error, "API_Integrations.java", "usiMoneyUpdateSender", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyUpdateSender parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyUpdateSender API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(new_remitter_id);//5
					exrateData.add(message);//6
					exrateData.add(error);//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateUsiMoneySender(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateusiMoneyUpdateSender- Error while calling updateUsiMoneySender exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyUpdateSender", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyCreateSender", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyUpdateSender Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyUpdateSender Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneyUpdateSender", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> usiMoneyCreateReciever(ArrayList <String> recvData) 
	{
		HashMap<String, String> mapeResponse = new HashMap<String, String>();
		UsiMoneyIntegrationController usiCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_CREATE_BENEFICIARY";
		String status 				= "F";
		String groupId				= recvData.get(0)  == null ? "" : recvData.get(0);
		String userId				= recvData.get(1)  == null ? "" : recvData.get(1);
		String firstName			= recvData.get(2)  == null ? "" : recvData.get(2);
		String lastName				= recvData.get(3)  == null ? "" : recvData.get(3).trim();
		String address				= recvData.get(4)  == null ? "" : recvData.get(4).trim();
		String city					= recvData.get(5)  == null ? "" : recvData.get(5).trim();
		String state				= recvData.get(6)  == null ? "" : recvData.get(6).trim();
		String country				= recvData.get(7)  == null ? "" : recvData.get(7).trim();
		String accountNumber		= recvData.get(8)  == null ? "" : recvData.get(8).trim();
		String linkedMemberId		= recvData.get(9)  == null ? "" : recvData.get(9).trim();
		String mobile				= recvData.get(10) == null ? "" : recvData.get(10).trim();
		String bank					= recvData.get(11) == null ? "" : recvData.get(11).trim();
		String bankBranch			= recvData.get(12) == null ? "" : recvData.get(12).trim();
		String bankBranchCity		= recvData.get(13) == null ? "" : recvData.get(13).trim();
		String bankBranchState		= recvData.get(14) == null ? "" : recvData.get(14).trim();
		String benefBankIfscCode	= recvData.get(15) == null ? "" : recvData.get(15).trim();
		String recvCountryCode		= recvData.get(16) == null ? "" : recvData.get(16).trim();
		String recvCurrencyCode		= recvData.get(17) == null ? "" : recvData.get(17).trim();
		String recvNickName			= recvData.get(18) == null ? "" : recvData.get(18).trim();
		String recvMode				= recvData.get(19) == null ? "" : recvData.get(19).trim();
		String rgtn					= recvData.get(20) == null ? "" : recvData.get(20).trim();
		String res 					= "";
		String parsingtag			= "createReceiver";
		String requestType			= "CREATE";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",encodingType="",defaultRecvMobile="";
			
			try
			{
				propMap = usiCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyCreateReceiver", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
				defaultRecvMobile		= propMap.get(recvCountryCode+"_defaultRecvMobile") == null ? "+923000000000" : propMap.get(recvCountryCode+"_defaultRecvMobile");
				bankBranchCity			= propMap.get(recvCountryCode+"_bankBranchCity") == null ? bankBranchCity : propMap.get(recvCountryCode+"_bankBranchCity");
				bankBranchState			= propMap.get(recvCountryCode+"_bankBranchState") == null ? bankBranchState : propMap.get(recvCountryCode+"_bankBranchState");
			}
			else
			{
				Logger.log("usiMoneyCreateReciever  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			if("DC".equalsIgnoreCase(recvMode))
			{
				if ("".equalsIgnoreCase(mobile))
				{
					mobile=defaultRecvMobile;
				}
			}
			
			try 
			{
				firstName 			= URLEncoder.encode(firstName, encodingType);
				lastName 			= URLEncoder.encode(lastName, encodingType);
				address 			= URLEncoder.encode(address, encodingType);
				city 				= URLEncoder.encode(city, encodingType);
				state 				= URLEncoder.encode(state, encodingType);
				country 			= URLEncoder.encode(country, encodingType);
				accountNumber 		= URLEncoder.encode(accountNumber, encodingType);
				linkedMemberId 		= URLEncoder.encode(linkedMemberId, encodingType);
				mobile 				= URLEncoder.encode(mobile, encodingType);
				bank 				= URLEncoder.encode(bank, encodingType);
				bankBranch 			= URLEncoder.encode(bankBranch, encodingType);
				bankBranchCity 		= URLEncoder.encode(bankBranchCity, encodingType);
				bankBranchState 	= URLEncoder.encode(bankBranchState, encodingType);
				benefBankIfscCode 	= URLEncoder.encode(benefBankIfscCode, encodingType);
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", t, Logger.CRITICAL, groupId);
	    	}
			
			String ibanReqCountries = EnvProperties.getPropertyValue("USIMONEY_IBAN_COUNTRIES") == null ? ",PK," : EnvProperties.getPropertyValue("USIMONEY_IBAN_COUNTRIES"); 

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(firstName+"%20%"+lastName);
			reqValueList.add(firstName);
			reqValueList.add(lastName);
			reqValueList.add(address);
			reqValueList.add(city);
			reqValueList.add(state);
			reqValueList.add(country);
			reqValueList.add(accountNumber);
			reqValueList.add(linkedMemberId);
			reqValueList.add(mobile);
			
			if("DC".equals(recvMode))
			{
				reqValueList.add(bank);
				reqValueList.add(bankBranch);
				reqValueList.add(bankBranchCity);
				reqValueList.add(bankBranchState);
				reqValueList.add(benefBankIfscCode);
			}
			else
			{
				reqValueList.add("");
				reqValueList.add("");
				reqValueList.add("");
				reqValueList.add("");
				reqValueList.add("");
			}
			
			if (ibanReqCountries.indexOf(","+recvCountryCode+",") > -1)
			{
				reqValueList.add(accountNumber); //18
			}
			else 
			{
				reqValueList.add(""); //IBAN keep blank for other
			}
			
			api.setReqValueList(reqValueList);		
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyCreateReceiver getURl() :" + api.getApiUrl()+": getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.CONF,groupId);
				
			// insert integration usi data 
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);				//0
			insData.add(userId);				//1
			insData.add(recvCountryCode);		//2
			insData.add(recvCurrencyCode);		//3
			insData.add(recvNickName);			//4
			insData.add(requestType);			//5
			insData.add(api.getRequestBody());	//6
			insData.add(status);					//7
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			insData.add(""); //9
			insData.add(rgtn);					//10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = usiCnt.insertUsiMoneyReceiver(insData);
			}
			catch(Throwable t)
			{
				Logger.log("iError in calling insertUsiMoneyReceiver()", "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneyReceiver insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO, groupId);
						
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyCreateReciever - Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO,groupId);	
				}
				
				String new_beneficiary_id="",apiStatus="",responseCode="",message="",error="",existingBeneficiaryId="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyCreateReceiver", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" usiMoneyCreateReciever parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyCreateReceiver", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						apiStatus 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								new_beneficiary_id		= parsedResponse.get("new_beneficiary_id") == null ? ""  : parsedResponse.get("new_beneficiary_id").trim();
								status					= "S";
							}
							else
							{
								message					= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								error					= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
								existingBeneficiaryId	= parsedResponse.get("existingBeneficiaryId") == null ? ""  : parsedResponse.get("existingBeneficiaryId").trim();
							}
							
							responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
							mapeResponse.put("new_remitter_id", new_beneficiary_id);
							mapeResponse.put("status", status);
							mapeResponse.put("message", message);
							mapeResponse.put("responseCode", responseCode);
							mapeResponse.put("apiStatus", apiStatus);
							mapeResponse.put("error", error);
							mapeResponse.put("existingBeneficiaryId", existingBeneficiaryId);
						}
						Logger.log("usiMoneyCreateReciever:apiStatus-" + apiStatus+",new_beneficiary_id-"+new_beneficiary_id+",message-"+message+",error-"+error, "API_Integrations.java", "usiMoneyCreateReceiver", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyCreateReciever parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyCreateReciever API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					ArrayList updData = new ArrayList<String>();
					updData.add(groupId);//0
					updData.add(userId);   //1
					updData.add(""+insertResult);//2
					updData.add(res);	//3
					updData.add(status);	//4
					updData.add(new_beneficiary_id);//5
					updData.add(message);//6
					updData.add(error);//7
					updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = usiCnt.updateUsiMoneyReceiver(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateUsiMoneyReceiver updData : " + updData, "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyCreateReciever Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyCreateReciever Integration final mapeResponse : " + mapeResponse, "UsiMoneyIntegration.java", "usiMoneyCreateReceiver", null, Logger.INFO,groupId);
		
		return mapeResponse;
	}
	
	public HashMap<String, String> usiMoneyUpdateReciever(ArrayList <String> recvData) 
	{
		HashMap<String, String> mapeResponse = new HashMap<String, String>();
		UsiMoneyIntegrationController usiCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_UPDATE_BENEFICIARY";
		String status 				= "F";
		String groupId				= recvData.get(0)  == null ? "" : recvData.get(0);
		String userId				= recvData.get(1)  == null ? "" : recvData.get(1);
		String firstName			= recvData.get(2)  == null ? "" : recvData.get(2);
		String lastName				= recvData.get(3)  == null ? "" : recvData.get(3).trim();
		String address				= recvData.get(4)  == null ? "" : recvData.get(4).trim();
		String city					= recvData.get(5)  == null ? "" : recvData.get(5).trim();
		String state				= recvData.get(6)  == null ? "" : recvData.get(6).trim();
		String country				= recvData.get(7)  == null ? "" : recvData.get(7).trim();
		String accountNumber		= recvData.get(8)  == null ? "" : recvData.get(8).trim();
		String linkedMemberId		= recvData.get(9)  == null ? "" : recvData.get(9).trim();
		String mobile				= recvData.get(10) == null ? "" : recvData.get(10).trim();
		String bank					= recvData.get(11) == null ? "" : recvData.get(11).trim();
		String bankBranch			= recvData.get(12) == null ? "" : recvData.get(12).trim();
		String bankBranchCity		= recvData.get(13) == null ? "" : recvData.get(13).trim();
		String bankBranchState		= recvData.get(14) == null ? "" : recvData.get(14).trim();
		String benefBankIfscCode	= recvData.get(15) == null ? "" : recvData.get(15).trim();
		String recvCountryCode		= recvData.get(16) == null ? "" : recvData.get(16).trim();
		String recvCurrencyCode		= recvData.get(17) == null ? "" : recvData.get(17).trim();
		String recvNickName			= recvData.get(18) == null ? "" : recvData.get(18).trim();
		String recvMode				= recvData.get(19) == null ? "" : recvData.get(19).trim();
		String usiReciverId			= recvData.get(20) == null ? "" : recvData.get(20).trim();
		String rgtn					= recvData.get(21) == null ? "" : recvData.get(21).trim();
		String res 					= "";
		String parsingtag			= "updateReciever";
		String requestType			= "UPDATE";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",encodingType="",defaultRecvMobile="";
			
			try
			{
				propMap = usiCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyUpdateReceiver", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
				defaultRecvMobile		= propMap.get(recvCountryCode+"_defaultRecvMobile") == null ? "+923000000000" : propMap.get(recvCountryCode+"_defaultRecvMobile");
				bankBranchCity			= propMap.get(recvCountryCode+"_bankBranchCity") == null ? bankBranchCity : propMap.get(recvCountryCode+"_bankBranchCity");
				bankBranchState			= propMap.get(recvCountryCode+"_bankBranchState") == null ? bankBranchState : propMap.get(recvCountryCode+"_bankBranchState");
			}
			else
			{
				Logger.log("usiMoneyUpdateReciver  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			if("DC".equalsIgnoreCase(recvMode))
			{
				if ("".equalsIgnoreCase(mobile))
				{
					mobile=defaultRecvMobile;
				}
			}
			
			try 
			{
				firstName 			= URLEncoder.encode(firstName, encodingType);
				lastName 			= URLEncoder.encode(lastName, encodingType);
				address 			= URLEncoder.encode(address, encodingType);
				city 				= URLEncoder.encode(city, encodingType);
				state 				= URLEncoder.encode(state, encodingType);
				country 			= URLEncoder.encode(country, encodingType);
				accountNumber 		= URLEncoder.encode(accountNumber, encodingType);
				linkedMemberId 		= URLEncoder.encode(linkedMemberId, encodingType);
				mobile 				= URLEncoder.encode(mobile, encodingType);
				bank 				= URLEncoder.encode(bank, encodingType);
				bankBranch 			= URLEncoder.encode(bankBranch, encodingType);
				bankBranchCity 		= URLEncoder.encode(bankBranchCity, encodingType);
				bankBranchState 	= URLEncoder.encode(bankBranchState, encodingType);
				benefBankIfscCode 	= URLEncoder.encode(benefBankIfscCode, encodingType);
				usiReciverId 		= URLEncoder.encode(usiReciverId, encodingType);
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", t, Logger.CRITICAL, groupId);
	    	}
			
			String ibanReqCountries = EnvProperties.getPropertyValue("USIMONEY_IBAN_COUNTRIES") == null ? ",PK," : EnvProperties.getPropertyValue("USIMONEY_IBAN_COUNTRIES"); 

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(firstName+"%20%"+lastName);
			reqValueList.add(firstName);
			reqValueList.add(lastName);
			reqValueList.add(address);
			reqValueList.add(city);
			reqValueList.add(state);
			reqValueList.add(country);
			reqValueList.add(accountNumber);
			reqValueList.add(linkedMemberId);
			reqValueList.add(mobile);
			
			if("DC".equals(recvMode))
			{
				reqValueList.add(bank);
				reqValueList.add(bankBranch);
				reqValueList.add(bankBranchCity);
				reqValueList.add(bankBranchState);
				reqValueList.add(benefBankIfscCode);
			}
			else
			{
				reqValueList.add("");
				reqValueList.add("");
				reqValueList.add("");
				reqValueList.add("");
				reqValueList.add("");
			}
			reqValueList.add(usiReciverId);
			if (ibanReqCountries.indexOf(","+recvCountryCode+",") > -1)
			{
				reqValueList.add(accountNumber); //19 IBAN
			}
			else 
			{
				reqValueList.add(""); // 19 IBAN keep blank for other
			}
			
			api.setReqValueList(reqValueList);	
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyUpdateReciver getURl() :" + api.getApiUrl()+": getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.CONF,groupId);
				
			// insert integration usi data 
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);				//0
			insData.add(userId);					//1
			insData.add(recvCountryCode);		//2
			insData.add(recvCurrencyCode);		//3
			insData.add(recvNickName);			//4
			insData.add(requestType);			//5
			insData.add(api.getRequestBody());	//6
			insData.add(status);					//7
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			insData.add(usiReciverId); //9
			insData.add(rgtn);					//10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = usiCnt.insertUsiMoneyReceiver(insData);
			}
			catch(Throwable t)
			{
				Logger.log("iError in calling insertUsiMoneyReceiver()", "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneyReceiver insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO, groupId);
						
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyUpdateReciver - Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO,groupId);	
				}
				
				String new_beneficiary_id="",apiStatus="",responseCode="",message="",error="",beneficiary_id="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyUpdateReceiver", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" usiMoneyUpdateReciver parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyUpdateReceiver", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						apiStatus 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();

						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								beneficiary_id		= parsedResponse.get("beneficiary_id") == null ? ""  : parsedResponse.get("beneficiary_id").trim();
								status				= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								error			= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
							}
							mapeResponse.put("beneficiary_id", beneficiary_id);
							mapeResponse.put("status", status);
							mapeResponse.put("message", message);
							mapeResponse.put("responseCode", responseCode);
							mapeResponse.put("apiStatus", apiStatus);
							mapeResponse.put("error", error);
						}
						Logger.log("usiMoneyCreateReciever:apiStatus-" + apiStatus+",beneficiary_id-"+beneficiary_id+",message-"+message+",error-"+error, "API_Integrations.java", "usiMoneyUpdateReceiver", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyUpdateReciver parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyUpdateReciver API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					ArrayList updData = new ArrayList<String>();
					updData.add(groupId);//0
					updData.add(userId);   //1
					updData.add(""+insertResult);//2
					updData.add(res);	//3
					updData.add(status);	//4
					updData.add(beneficiary_id);//5
					updData.add(message);//6
					updData.add(error);//7
					updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = usiCnt.updateUsiMoneyReceiver(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateUsiMoneyReceiver updData : " + updData, "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyUpdateReciver Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyUpdateReciver Integration final mapeResponse : " + mapeResponse, "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", null, Logger.INFO,groupId);
		
		return mapeResponse;
	}
	
	public HashMap<String, String> usiMoneySearchReciever(ArrayList <String> recvData) 
	{
		HashMap<String, String> mapeResponse = new HashMap<String, String>();
		UsiMoneyIntegrationController usiCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_SEARCH_BENEFICIARY";
		String status 				= "F";
		String groupId				= recvData.get(0)  == null ? "" : recvData.get(0);
		String userId				= recvData.get(1)  == null ? "" : recvData.get(1);
		String firstName			= recvData.get(2)  == null ? "" : recvData.get(2);
		String lastName				= recvData.get(3)  == null ? "" : recvData.get(3).trim();
		String address				= recvData.get(4)  == null ? "" : recvData.get(4).trim();
		String city					= recvData.get(5)  == null ? "" : recvData.get(5).trim();
		String state				= recvData.get(6)  == null ? "" : recvData.get(6).trim();
		String country				= recvData.get(7)  == null ? "" : recvData.get(7).trim();
		String accountNumber		= recvData.get(8)  == null ? "" : recvData.get(8).trim();
		String linkedMemberId		= recvData.get(9)  == null ? "" : recvData.get(9).trim();
		String mobile				= recvData.get(10) == null ? "" : recvData.get(10).trim();
		String recvCountryCode		= recvData.get(11) == null ? "" : recvData.get(11).trim();
		String recvCurrencyCode		= recvData.get(12) == null ? "" : recvData.get(12).trim();
		String recvMode				= recvData.get(13) == null ? "" : recvData.get(13).trim();
		String usiReciverId			= recvData.get(14) == null ? "" : recvData.get(14).trim();
		String recvNickName			= recvData.get(15) == null ? "" : recvData.get(15).trim();
		String rgtn					= recvData.get(16) == null ? "" : recvData.get(16).trim();
		String res 					= "";
		String parsingtag			= "searchReciver";
		String requestType			= "SEARCH";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",encodingType="",defaultRecvMobile="";
			
			try
			{
				propMap = usiCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneySearchReceiver", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
				defaultRecvMobile		= propMap.get(recvCountryCode+"_defaultRecvMobile") == null ? "+923000000000" : propMap.get(recvCountryCode+"_defaultRecvMobile");
			}
			else
			{
				Logger.log("usiMoneySearchReciver  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			if("DC".equalsIgnoreCase(recvMode))
			{
				if ("".equalsIgnoreCase(mobile))
				{
					mobile=defaultRecvMobile;
				}
			}
			
			try 
			{
				firstName 			= URLEncoder.encode(firstName, encodingType);
				lastName 			= URLEncoder.encode(lastName, encodingType);
				address 			= URLEncoder.encode(address, encodingType);
				city 				= URLEncoder.encode(city, encodingType);
				state 				= URLEncoder.encode(state, encodingType);
				country 			= URLEncoder.encode(country, encodingType);
				accountNumber 		= URLEncoder.encode(accountNumber, encodingType);
				linkedMemberId 		= URLEncoder.encode(linkedMemberId, encodingType);
				mobile 				= URLEncoder.encode(mobile, encodingType);
				usiReciverId 		= URLEncoder.encode(usiReciverId, encodingType);
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "UsiMoneyIntegration.java", "usiMoneySearchReceiver", t, Logger.CRITICAL, groupId);
	    	}
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(firstName+"%20%"+lastName);
			reqValueList.add(firstName);
			reqValueList.add(lastName);
			reqValueList.add(accountNumber);
			reqValueList.add(city);
			reqValueList.add(country);
			reqValueList.add(linkedMemberId);
			reqValueList.add(mobile);
			reqValueList.add(usiReciverId);		
			
			api.setReqValueList(reqValueList);	
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneySearchReciver getURl() :" + api.getApiUrl()+": getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.CONF,groupId);
				
			// insert integration usi data 
			ArrayList<String> insData = new ArrayList<String>();
			
			insData.add(groupId);				//0
			insData.add(userId);					//1
			insData.add(recvCountryCode);		//2
			insData.add(recvCurrencyCode);		//3
			insData.add(recvNickName);					//4
			insData.add(requestType);			//5
			insData.add(api.getRequestBody());	//6
			insData.add(status);					//7
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			insData.add(usiReciverId); //9
			insData.add(rgtn);					//10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = usiCnt.insertUsiMoneyReceiver(insData);
			}
			catch(Throwable t)
			{
				Logger.log("iError in calling insertUsiMoneyReceiver()", "UsiMoneyIntegration.java", "usiMoneySearchReceiver", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneyReceiver insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO, groupId);
						
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneySearchReciever - Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO,groupId);	
				}
				
				String beneficiary_id="",apiStatus="",responseCode="",message="",error="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneySearchReciver", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" usiMoneySearchReciever parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneySearchReceiver", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						apiStatus 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();

						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								beneficiary_id		= parsedResponse.get("beneficiary_id") == null ? ""  : parsedResponse.get("beneficiary_id").trim();
								status				= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								error			= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
							}
							mapeResponse.put("beneficiary_id", beneficiary_id);
							mapeResponse.put("status", status);
							mapeResponse.put("message", message);
							mapeResponse.put("responseCode", responseCode);
							mapeResponse.put("apiStatus", apiStatus);
							mapeResponse.put("error", error);
						}
						Logger.log("usiMoneySearchReciver:apiStatus-" + apiStatus+",beneficiary_id-"+beneficiary_id+",message-"+message+",error-"+error, "API_Integrations.java", "usiMoneySearchReceiver", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneySearchReciver parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneySearchReciver API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					ArrayList updData = new ArrayList<String>();
					updData.add(groupId);//0
					updData.add(userId);   //1
					updData.add(""+insertResult);//2
					updData.add(res);	//3
					updData.add(status);	//4
					updData.add(beneficiary_id);//5
					updData.add(message);//6
					updData.add(error);//7
					updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = usiCnt.updateUsiMoneyReceiver(updData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateUsiMoneyReceiver updData : " + updData, "UsiMoneyIntegration.java", "usiMoneySearchReceiver", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneySearchReceiver Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneySearchReceiver Integration final mapeResponse : " + mapeResponse, "UsiMoneyIntegration.java", "usiMoneySearchReceiver", null, Logger.INFO,groupId);
		
		return mapeResponse;
	}
	
	public HashMap<String, String> usiMoneyCreateTransaction(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		UsiMoneyIntegrationController mgCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_CREATE_TRANSACTION";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String txnRefNum			= exData.get(3) == null ? "" : exData.get(3).trim();
		String usiSenderId			= exData.get(4) == null ? "" : exData.get(4).trim();
		String usiReceiverId		= exData.get(5) == null ? "" : exData.get(5).trim();
		String recvModeCode			= exData.get(6) == null ? "" : exData.get(6).trim();
		String sendCountry			= exData.get(7) == null ? "" : exData.get(7).trim();
		String sendCurrency			= exData.get(8) == null ? "" : exData.get(8).trim();
		String recvCountryCode		= exData.get(9) == null ? "" : exData.get(9).trim();
		String recvCurrencyCode		= exData.get(10) == null ? "" : exData.get(10).trim();
		String purpose				= exData.get(11) == null ? "" : exData.get(11).trim();
		String sourceOfFund			= exData.get(12) == null ? "" : exData.get(12).trim();
		String recvAmount			= exData.get(13) == null ? "" : exData.get(13).trim();
		String sendAmount			= exData.get(14) == null ? "" : exData.get(14).trim(); // required for DC Only
		String recvMobile			= exData.get(15) == null ? "" : exData.get(15).trim(); // required for MW Only
		String recvMobileWalletName	= exData.get(16) == null ? "" : exData.get(16).trim();// required for MW Only
		String recvNickName			= exData.get(17) == null ? "" : exData.get(17).trim();

		String amountType			= "DESTINATION";
		String res= "",recvCountryName="",usiTransferType="";
		String parsingtag			= "createTransaction";
		
		if ("DC".equalsIgnoreCase(recvModeCode))
		{
			usiTransferType="Account";
		}
		else if ("MW".equalsIgnoreCase(recvModeCode))
		{
			usiTransferType="Mobile Transfer";
		}
		else if ("CP".equalsIgnoreCase(recvModeCode))
		{
			usiTransferType="Cash Collection";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		CountryController countryCntrl = new CountryController();
		ArrayList countryInfo= new ArrayList();
		try
		{
			countryInfo = countryCntrl.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("getCountryDetails():", "UsiMoneyIntegration.java", "usiMoneyCreateTxn", t, Logger.CRITICAL, groupId);
		}
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp		= (String [])countryInfo.get(0);	
			recvCountryName		= (temp[1] == null) ? "" : temp[1];
		}
		Logger.log("getCountryDetails: " + recvCountryCode+" ,name-"+recvCountryName, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.CONF,groupId);

		if ("".equalsIgnoreCase(usiTransferType) || "".equalsIgnoreCase(recvCountryName))
		{
			return feeResponse;
		}
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="",encodingType="",usiSourceCurrency="";
			String serviceLevel	= "",paymentMethod="",collectionPoint="",collectionPointBank="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyCreateTxn", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
				serviceLevel			= propMap.get("serviceLevel") == null ? "" : propMap.get("serviceLevel");
				collectionPoint			= propMap.get("collectionPoint") == null ? "" : propMap.get("collectionPoint");
				collectionPointBank		= propMap.get("collectionPointBank") == null ? "" : propMap.get("collectionPointBank");
				usiSourceCurrency		= propMap.get("usiSourceCurrency") == null ? "" : propMap.get("usiSourceCurrency");
				paymentMethod			= propMap.get("paymentMethod") == null ? "" : propMap.get("paymentMethod");
				amountType				= propMap.get("amountType") == null ? "" : propMap.get("amountType");
			}
			else
			{
				Logger.log("usiMoneyUpdateSender  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//configure
			if (!"CP".equalsIgnoreCase(recvModeCode))
			{
				collectionPoint="";
				collectionPointBank="";
			}
			if (!"MW".equalsIgnoreCase(recvModeCode))
			{
				recvMobileWalletName="";
				recvMobile="";
			}
			
			//Get formatted mobile no 
			String usiRecvMobileCode="",usiRecvMobile="";
			if("MW".equalsIgnoreCase(recvModeCode))
			{
				if(null!=recvMobile && !"".equals(recvMobile))
				{
					try
					{
						usiRecvMobileCode 	= recvMobile.split("-")[0];
						usiRecvMobile		= recvMobile.split("-")[1];
					}
					catch(Throwable t)
					{
						Logger.log("Error while splitting recvMobile :code " + recvMobile, "API_Transactions.java", "usiMoneyCreateTxn", t, Logger.CRITICAL,groupId);
					}
				}
			}
			
			try 
			{
				purpose 			= "".equalsIgnoreCase(purpose) ? "" : URLEncoder.encode(purpose, encodingType);
				sourceOfFund		= "".equalsIgnoreCase(sourceOfFund) ? "" : URLEncoder.encode(sourceOfFund, encodingType);
				collectionPoint 	= "".equalsIgnoreCase(collectionPoint) ? "" : URLEncoder.encode(collectionPoint, encodingType);
				collectionPointBank = "".equalsIgnoreCase(collectionPointBank) ? "" : URLEncoder.encode(collectionPointBank, encodingType);
				recvMobileWalletName= "".equalsIgnoreCase(recvMobileWalletName) ? "" : URLEncoder.encode(recvMobileWalletName, encodingType);
				usiTransferType		= "".equalsIgnoreCase(usiTransferType) ? "" : URLEncoder.encode(usiTransferType, encodingType);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
	    	}
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);//0
			reqValueList.add(password);//1
			reqValueList.add(pin);//2
			reqValueList.add(usiSenderId);//3
			reqValueList.add(usiReceiverId);//4
			reqValueList.add(usiSourceCurrency);//5
			reqValueList.add(recvCountryName);//6
			reqValueList.add(recvCurrencyCode);//7
			reqValueList.add(usiTransferType);//8
			reqValueList.add(purpose);//9
			reqValueList.add(sourceOfFund);//10
			reqValueList.add(paymentMethod);//11
			reqValueList.add(serviceLevel);//12
			reqValueList.add(amountType);//13
			reqValueList.add(recvAmount);//14
			reqValueList.add(txnRefNum);// 15 Agent Reference No
			if("MW".equalsIgnoreCase(recvModeCode))
			{
				reqValueList.add(usiRecvMobile);//16
				reqValueList.add(recvMobileWalletName);//17
			}
			else
			{
				reqValueList.add("");//16
				reqValueList.add("");//17
			}
			if("CP".equalsIgnoreCase(recvModeCode))
			{
				reqValueList.add(collectionPoint);//18
				reqValueList.add(collectionPointBank);//19
			}
			else
			{
				reqValueList.add("");//18
				reqValueList.add("");//19
			}
			api.setReqValueList(reqValueList);		
			
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyCreateTxn getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.CONF,groupId);
			Logger.log("usiMoneyCreateTxn- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(rgtn);					//2
			exrateData.add(txnRefNum);				//3
			exrateData.add(usiSenderId);			//4
			exrateData.add(usiReceiverId);			//5
			exrateData.add(recvNickName);			//6
			exrateData.add(recvCountryCode);		//7
			exrateData.add(recvCurrencyCode);		//8
			exrateData.add(recvModeCode);			//9
			exrateData.add(api.getRequestBody());	//10
			exrateData.add(status);					//11
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //12	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneyCreateTxn(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertUsiMoneyCreateTxn- Error in calling insertUsiMoneySender()", "UsiMoneyIntegration.java", "usiMoneyCreateTxn", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneyCreateTxn- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyCreateTxn- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO,groupId);	
				}
				
				String txnSessionId="",apiStatus="",exRate="",message="",error="",finalRecvAmount="",responseCode="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyCreateTxn", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyCreateTxn", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyCreateTxn", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("statusFlag") == null ? ""  : parsedResponse.get("statusFlag").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								txnSessionId		= parsedResponse.get("trans_session_id") == null ? ""  : parsedResponse.get("trans_session_id").trim();
								exRate				= parsedResponse.get("rate") == null ? ""  : parsedResponse.get("rate").trim();
								finalRecvAmount		= parsedResponse.get("destination_amount") == null ? ""  : parsedResponse.get("destination_amount").trim();
								status				= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								error			= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
							}
							
							responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
							feeResponse.put("txnSessionId", txnSessionId);
							feeResponse.put("status", status);
							feeResponse.put("message", message);
							feeResponse.put("responseCode", responseCode);
							feeResponse.put("apiStatus", apiStatus);
							feeResponse.put("error", error);
						}
						Logger.log("GetRateParseResponse:apiStatus-" + apiStatus+",txnSessionId-"+txnSessionId+",message-"+message+",error-"+error, "API_Integrations.java", "usiMoneyCreateTxn", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyCreateTxn parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyCreateTxn API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(txnSessionId);//5
					exrateData.add(exRate);//6
					exrateData.add(finalRecvAmount);//7
					exrateData.add(message);//8
					exrateData.add(error);//9
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = mgCnt.updateUsiMoneyCreateTxn(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateUsiMoneyCreateTxn - Error while calling updateUsiMoneyCreateTxn exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateUsiMoneyCreateTxn: updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyCreateTxn Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyCreateTxn Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneyCreateTxn", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> usiMoneySearchSender(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String apiName				= "USI_MONEY_SEARCH_REMITTER";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode		= exData.get(2) == null ? "" : exData.get(2);
		String firstName			= exData.get(3) == null ? "" : exData.get(3).trim();
		String lastName				= exData.get(4) == null ? "" : exData.get(4).trim();
		String address				= exData.get(5) == null ? "" : exData.get(5).trim();
		String city					= exData.get(6) == null ? "" : exData.get(6).trim();
		String nationality			= exData.get(7) == null ? "" : exData.get(7).trim();
		String mobile				= exData.get(8) == null ? "" : exData.get(8).trim();
		String idExpiryDate			= exData.get(9) == null ? "" : exData.get(9).trim();
		String idNumber				= exData.get(10) == null ? "" : exData.get(10).trim();
		String idIssueCountry		= exData.get(11) == null ? "" : exData.get(11).trim();
		String dob					= exData.get(12) == null ? "" : exData.get(12).trim();
		String postCode				= exData.get(13) == null ? "" : exData.get(13).trim();
		String gender				= exData.get(14) == null ? "" : exData.get(14).trim();
		String idType				= "National_ID";
		String senderStatus			= "valid";
		String senderType			= "registered";
		String res 					= "";
		String parsingtag			= "searchSender";
		String requestType			= "SEARCH";
		String usiSenderId			= "";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		UsiMoneyIntegrationController mgCnt =new UsiMoneyIntegrationController();
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",encodingType="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneySearchSender", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
			}
			else
			{
				Logger.log("usiMoneyCreateSender  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			try 
			{
				firstName 	= URLEncoder.encode(firstName, encodingType);
				lastName 	= URLEncoder.encode(lastName, encodingType);
				address 	= URLEncoder.encode(address, encodingType);
				city 		= URLEncoder.encode(city, encodingType);
				postCode 	= URLEncoder.encode(postCode, encodingType);
				mobile 		= URLEncoder.encode(mobile, encodingType);
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "usiMoneyIntegrations.java", "usiMoneySearchSender", t, Logger.CRITICAL, groupId);
	    	}
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(firstName);
			reqValueList.add(lastName);
			reqValueList.add(senderType);
			reqValueList.add(senderStatus);
			reqValueList.add(address);
			reqValueList.add(city);
			reqValueList.add(nationality);
			reqValueList.add(postCode);
			reqValueList.add(mobile);
			reqValueList.add(idType);
			reqValueList.add(idExpiryDate);
			reqValueList.add(idNumber);
			reqValueList.add(dob);
			reqValueList.add(idIssueCountry);
			reqValueList.add(gender);
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneySearchSender getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.CONF,groupId);
			Logger.log("usiMoneySearchSender- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(sendCountryCode);		//2
			exrateData.add(requestType);			//3
			exrateData.add(usiSenderId);			//4
			exrateData.add(api.getRequestBody());	//5
			exrateData.add(status);					//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //07	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneySender(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("usiMoneySearchSender- Error in calling usiMoneySearchSender()", "UsiMoneyIntegration.java", "usiMoneySearchSender", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("usiMoneySearchSender- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneySearchSender- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO,groupId);	
				}
				
				String remitterId="",apiStatus="",responseCode="",message="",error="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing usiMoneySearchSender response", "API_Integrations.java", "usiMoneySearchSender", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" usiMoneySearchSender parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneySearchSender", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneySearchSender", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								remitterId		 	= parsedResponse.get("remitter_id") == null ? ""  : parsedResponse.get("remitter_id").trim();
								status					= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								error			= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
							}
							responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
							feeResponse.put("remitterId", remitterId);
							feeResponse.put("status", status);
							feeResponse.put("message", message);
							feeResponse.put("responseCode", responseCode);
							feeResponse.put("apiStatus", apiStatus);
							feeResponse.put("error", error);
						}
						Logger.log("usiMoneySearchSender:apiStatus-" + apiStatus+",remitterId-"+remitterId+",message-"+message+",error-"+error, "API_Integrations.java", "usiMoneySearchSender", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneySearchSender parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneySearchSender API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(remitterId);//5
					exrateData.add(message);//6
					exrateData.add(error);//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateUsiMoneySender(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("usiMoneySearchSender- Error while calling usiMoneySearchSender exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneySearchSender", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneySearchSender Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneySearchSender Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneySearchSender", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	public HashMap<String, String> usiMoneyConfirmTransaction(ArrayList <String> txnData)
	{
		HashMap<String, String> confirmTxnResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)txnData.get(0));
		UsiMoneyIntegrationController mgCnt =new UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_CONFIRM_TRANSACTION";
		String status 				= "F";
		String groupId				= txnData.get(0) == null ? "" : txnData.get(0);
		String userId				= txnData.get(1) == null ? "" : txnData.get(1);
		String rgtn					= txnData.get(2) == null ? "" : txnData.get(2);
		String recvModeCode			= txnData.get(3) == null ? "" : txnData.get(3).trim();
		String transSessionId		= txnData.get(4) == null ? "" : txnData.get(4);
		String parsingtag			= "confirmTransaction";
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="",encodingType="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyConfirmTxn", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
			}
			else
			{
				Logger.log("usiMoneyConfirmTxn  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);//0
			reqValueList.add(password);//1
			reqValueList.add(pin);//2
			reqValueList.add(transSessionId);//3
			
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
			
			Logger.log("usiMoneyConfirmTxn getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.CONF,groupId);
			Logger.log("usiMoneyConfirmTxn- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.CONF,groupId);
			
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();
			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(rgtn);					//2
			exrateData.add(api.getRequestBody());	//3
			exrateData.add(status);					//4
			exrateData.add(transSessionId);			//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
			
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.updateUsiMoneyConfirmTxnReq(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertUsiMoneyConfirmTxn- Error in calling insertUsiMoneyConfirmTxnr()", "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertUsiMoneyConfirmTxn- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO, groupId);
			
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyConfirmTxn- Daemon is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO,groupId);	
				}
				
				String responseCode="", message="",errorMsg="", apiStatus = "", referenceNumber = "", remitterId = "", remitterName = "", beneficiaryName = "", confirmStatus = "", transType = ""; 
				String destinationCountry = "", sourceCurrency = "", sourceTransferAmount = "", rate = "", destinationCurrency = "";
				String destinationAmount = "", commission = "", commissionFixed = "", commissionPercentage = "", agentFee = "", hqFee = "";
				String tax = "", remitterPayAmount = "", agentDeduction = "", agentToPayHq = "", deliveryDate = "", complianceCheck = "", extComplianceCheck = "", beneTransRef = "";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyConfirmTxn", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyConfirmTxn", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyConfirmTxn", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("statusFlag") == null ? ""  : parsedResponse.get("statusFlag").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								
								referenceNumber			= parsedResponse.get("reference_number") == null ? ""  : parsedResponse.get("reference_number").trim();
								remitterId				= parsedResponse.get("remitter_id") == null ? ""  : parsedResponse.get("remitter_id").trim();
								remitterName			= parsedResponse.get("remitter_name") == null ? ""  : parsedResponse.get("remitter_name").trim();
								beneficiaryName			= parsedResponse.get("beneficiary_name") == null ? ""  : parsedResponse.get("beneficiary_name").trim();
								confirmStatus			= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
								transType				= parsedResponse.get("trans_type") == null ? ""  : parsedResponse.get("trans_type").trim();
								destinationCountry		= parsedResponse.get("destination_country") == null ? ""  : parsedResponse.get("destination_country").trim();
								sourceCurrency			= parsedResponse.get("source_currency") == null ? ""  : parsedResponse.get("source_currency").trim();
								sourceTransferAmount	= parsedResponse.get("source_transfer_amount") == null ? ""  : parsedResponse.get("source_transfer_amount").trim();
								rate					= parsedResponse.get("rate") == null ? ""  : parsedResponse.get("rate").trim();
								destinationCurrency		= parsedResponse.get("destination_currency") == null ? ""  : parsedResponse.get("destination_currency").trim();
								destinationAmount		= parsedResponse.get("destination_amount") == null ? ""  : parsedResponse.get("destination_amount").trim();
								commission				= parsedResponse.get("commission") == null ? ""  : parsedResponse.get("commission").trim();
								commissionFixed			= parsedResponse.get("commission_fixed") == null ? ""  : parsedResponse.get("commission_fixed").trim();
								commissionPercentage	= parsedResponse.get("commission_percentage") == null ? ""  : parsedResponse.get("commission_percentage").trim();
								agentFee				= parsedResponse.get("agent_fee") == null ? ""  : parsedResponse.get("agent_fee").trim();
								hqFee					= parsedResponse.get("hq_fee") == null ? ""  : parsedResponse.get("hq_fee").trim();
								tax						= parsedResponse.get("tax") == null ? ""  : parsedResponse.get("tax").trim();
								remitterPayAmount		= parsedResponse.get("remitter_pay_amount") == null ? ""  : parsedResponse.get("remitter_pay_amount").trim();
								agentDeduction			= parsedResponse.get("agent_deduction") == null ? ""  : parsedResponse.get("agent_deduction").trim();
								agentToPayHq			= parsedResponse.get("agent_to_pay_hq") == null ? ""  : parsedResponse.get("agent_to_pay_hq").trim();
								deliveryDate			= parsedResponse.get("delivery_date") == null ? ""  : parsedResponse.get("delivery_date").trim();
								complianceCheck			= parsedResponse.get("compliance_check_required") == null ? ""  : parsedResponse.get("compliance_check_required").trim();
								extComplianceCheck		= parsedResponse.get("ext_compliance_check_required") == null ? ""  : parsedResponse.get("ext_compliance_check_required").trim();
								beneTransRef			= parsedResponse.get("benef_trans_ref") == null ? ""  : parsedResponse.get("benef_trans_ref").trim();
								status					= "S";
							}
							else
							{
								message				= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
								errorMsg			= parsedResponse.get("error") == null ? ""  : parsedResponse.get("error").trim();
							}
							
							responseCode 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
							confirmTxnResponse.put("referenceNumber", referenceNumber);
							confirmTxnResponse.put("remitterId", remitterId);
							confirmTxnResponse.put("remitterName", remitterName);
							confirmTxnResponse.put("beneficiaryName", beneficiaryName);
							confirmTxnResponse.put("confirmStatus", confirmStatus);
							confirmTxnResponse.put("transType", transType);
							confirmTxnResponse.put("destinationCountry", destinationCountry);
							confirmTxnResponse.put("sourceCurrency", sourceCurrency);
							confirmTxnResponse.put("sourceTransferAmount", sourceTransferAmount);
							confirmTxnResponse.put("rate", rate);
							confirmTxnResponse.put("destinationCurrency", destinationCurrency);
							confirmTxnResponse.put("destinationAmount", destinationAmount);
							confirmTxnResponse.put("commission", commission);
							confirmTxnResponse.put("commissionFixed", commissionFixed);
							confirmTxnResponse.put("commissionPercentage", commissionPercentage);
							confirmTxnResponse.put("agentFee", agentFee);
							confirmTxnResponse.put("hqFee", hqFee);
							confirmTxnResponse.put("tax", tax);
							confirmTxnResponse.put("remitterPayAmount", remitterPayAmount);
							confirmTxnResponse.put("agentDeduction", agentDeduction);
							confirmTxnResponse.put("agentToPayHq", agentToPayHq);
							confirmTxnResponse.put("deliveryDate", deliveryDate);
							confirmTxnResponse.put("complianceCheck", complianceCheck);
							confirmTxnResponse.put("extComplianceCheck", extComplianceCheck);
							confirmTxnResponse.put("beneTransRef", beneTransRef);
							confirmTxnResponse.put("message", message);
							confirmTxnResponse.put("responseCode", responseCode);
							confirmTxnResponse.put("apiStatus", apiStatus);
							confirmTxnResponse.put("error", errorMsg);
						}
						Logger.log("GetRateParseResponse:apiStatus-" + apiStatus + ",message-"+message+",error-"+errorMsg, "API_Integrations.java", "usiMoneyConfirmTxn", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyCreateTxn parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyCreateTxn API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);				//0
					exrateData.add(userId);					//1
					exrateData.add(rgtn);					//2
					exrateData.add(res);					//3
					exrateData.add(status);					//4
					exrateData.add(referenceNumber);		//5
					exrateData.add(message);				//6
					exrateData.add(errorMsg);				//7
					exrateData.add(transSessionId);			//8
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9
					
					try
					{
						updateResult = mgCnt.updateUsiMoneyConfirmTxnRes(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateUsiMoneyConfirmTxnRes - Error while calling updateUsiMoneyCreateTxn exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateUsiMoneyConfirmTxnRes: updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO,groupId);
			}
		}
		else
		{
			Logger.log("usiMoneyConfirmTxn Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyConfirmTxn Integration final feeResponse : " + confirmTxnResponse, "UsiMoneyIntegration.java", "usiMoneyConfirmTxn", null, Logger.INFO,groupId);
		
		return confirmTxnResponse;
		
	}
	
	public String usiMoneyGetBank(ArrayList <String> exData) 
	{
		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController mgCnt =new 
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_BANK";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String countryCode			= exData.get(2) == null ? "" : exData.get(2);
		String res					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),"USIMONEY_INTEGRATIONS");
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyGetBank", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
			}
			else
			{
				Logger.log("usiMoneyGetBank  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/x-www-form-urlencoded");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(countryCode);
			
			api.setReqValueList(reqValueList);
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyGetBank getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.CONF,groupId);
			Logger.log("usiMoneyGetBank- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(countryCode);			//2
			exrateData.add("Bank");				    //3
			exrateData.add("");					    //4
			exrateData.add(api.getRequestBody());	//5
			exrateData.add(status);					//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //07	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneyBank(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("usiMoneyGetBank- Error in calling insertusiMoneyGetBank()", "UsiMoneyIntegration.java", "usiMoneyGetBank", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("usiMoneyGetBank- "+countryCode+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyGetBank- Integration Stop : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);	
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	
					status="S";
					
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(status);			//04
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
										
					try
					{
						updateResult = mgCnt.updateUsiMoneyBank(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("usiMoneyGetBank- Error while calling usiMoneyGetBank exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyGetBank", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyGetBank Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyGetBank Integration final feeResponse : " + res, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
		
		return res;
	}
	
	public String usiMoneyGetBankBranch(ArrayList <String> exData) 
	{
		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController mgCnt =new 
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController();
		
		String apiName				= "USI_MONEY_BANK_BRANCH";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String countryCode			= exData.get(2) == null ? "" : exData.get(2);
		String bankname				= exData.get(3) == null ? "" : exData.get(3);
		String res					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",encodingType="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),"USIMONEY_INTEGRATIONS");
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyGetBank", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
				encodingType			= propMap.get("encodingType") == null ? "UTF-8" : propMap.get("encodingType");
			}
			else
			{
				Logger.log("usiMoneyGetBank  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/x-www-form-urlencoded");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			try 
			{
				bankname 			= URLEncoder.encode(bankname, encodingType);
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "UsiMoneyIntegration.java", "usiMoneyUpdateReceiver", t, Logger.CRITICAL, groupId);
	    	}
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(countryCode);
			reqValueList.add(bankname);
			
			api.setReqValueList(reqValueList);
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyGetBank getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.CONF,groupId);
			Logger.log("usiMoneyGetBank- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(countryCode);			//2
			exrateData.add("Branch");				    //3
			exrateData.add(bankname);					    //4
			exrateData.add(api.getRequestBody());	//5
			exrateData.add(status);					//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //07	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneyBank(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("usiMoneyGetBank- Error in calling insertusiMoneyGetBank()", "UsiMoneyIntegration.java", "usiMoneyGetBank", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("usiMoneyGetBank- "+countryCode+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyGetBank- Integration Stop : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);	
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	
					status="S";
					
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(status);			//04
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
										
					try
					{
						updateResult = mgCnt.updateUsiMoneyBank(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("usiMoneyGetBank- Error while calling usiMoneyGetBank exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyGetBank", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyGetBank Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyGetBank Integration final feeResponse : " + res, "UsiMoneyIntegration.java", "usiMoneyGetBank", null, Logger.INFO,groupId);
		
		return res;
	}
	
	public HashMap<String, String> usiMoneyVerifyRemitter(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();
		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController mgCnt =new 
		com.api.remitGuru.web.controller.UsiMoneyIntegrationController();
		String apiName				= "USI_MONEY_VERIFY_REMITTER";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String remitterId			= exData.get(2) == null ? "" : exData.get(2);
		String res 					= "";
		String parsingtag			= "verifysender";
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", pin="",soapAction="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "UsiMoneyIntegration.java","usiMoneyVerifyRemitter", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				pin						= propMap.get("pin") == null ? "" : propMap.get("pin");
			}
			else
			{
				Logger.log("usiMoneyVerifyRemitter  Api  properties not found  for userId  :", "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/x-www-form-urlencoded");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(pin);
			reqValueList.add(remitterId);
			
			api.setReqValueList(reqValueList);
								
			api.setRequestBodyData();
			
			Logger.log("usiMoneyVerifyRemitter getURl() :" + api.getApiUrl()+":", "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.CONF,groupId);
			Logger.log("usiMoneyVerifyRemitter- getRequestBody() :" + api.getRequestBody()+":", "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(remitterId);				//2
			exrateData.add(api.getRequestBody());	//3
			exrateData.add(status);					//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //05	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertUsiMoneyVerifyRemitter(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertusiMoneyVerifyRemitter- Error in calling insertUsiMoneyTransactionStatus()", "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertusiMoneyVerifyRemitter- "+userId+",insertResult:"+insertResult, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("usiMoneyVerifyRemitter- is stopped : " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);	
				}
				
				String apiStatus="",responseCode="",message="",errorCode="",verifiedRemitter_id="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				com.api.remitGuru.component.util.UsiMoneyIntegration hblInt=new com.api.remitGuru.component.util.UsiMoneyIntegration();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse =hblInt.convertXMLToHashMap(res,groupId,parsingtag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "usiMoneyVerifyRemitter", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "usiMoneyVerifyRemitter", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "usiMoneyVerifyRemitter", null, Logger.DEBUG,groupId);
						
						apiStatus 	= parsedResponse.get("status") == null ? ""  : parsedResponse.get("status").trim();
						String responseId 	= parsedResponse.get("responseId") == null ? ""  : parsedResponse.get("responseId").trim();
						
						if (null !=apiStatus && !"".equalsIgnoreCase(apiStatus))
						{
							if ("SUCCESS".equalsIgnoreCase(apiStatus))
							{
								verifiedRemitter_id		 = parsedResponse.get("remitter_id") == null ? ""  : parsedResponse.get("remitter_id").trim();
								status			= "S";
							}
							else
							{
								message			= parsedResponse.get("message") == null ? ""  : parsedResponse.get("message").trim();
							}
						
							feeResponse.put("verifiedRemitter_id", verifiedRemitter_id);
							feeResponse.put("status", status);
							feeResponse.put("apiStatus", apiStatus);
							feeResponse.put("errorCode", message);
							feeResponse.put("responseId", responseId);
							
						}
						Logger.log("usiMoneyVerifyRemitter ParseResponse:apiStatus-" + apiStatus+",status-"+status+",remitterId-"+remitterId+",error-"+message, "API_Integrations.java", "usiMoneyVerifyRemitter", null, Logger.DEBUG,groupId);
					}
					else
					{
						Logger.log("usiMoneyVerifyRemitter parsedResponse Blank " + parsedResponse, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("usiMoneyVerifyRemitter API Response Blank: " + res, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);		//0
					exrateData.add(userId);   		//1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);			//3
					exrateData.add(status);			//4
					exrateData.add(message);		//5		
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//6
					
					Logger.log("exrateData test "  + exrateData, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);
										
					try
					{
						updateResult = mgCnt.updateUsiMoneyVerifyRemitter(exrateData);
						
					}
					catch(Throwable t)
					{
						Logger.log("updateusiMoneyVerifyRemitter- Error while calling updateusiMoneyVerifyRemitter exrateData : " + exrateData, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("usiMoneyVerifyRemitter Integration is stopped due to issues " + api.toString() , "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);
		}	
		
		Logger.log("usiMoneyVerifyRemitter Integration final feeResponse : " + feeResponse, "UsiMoneyIntegration.java", "usiMoneyVerifyRemitter", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
}

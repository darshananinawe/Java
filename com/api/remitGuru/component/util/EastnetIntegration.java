package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.web.controller.EastnetIntegrationController;

public class EastnetIntegration 
{
	static String propApiName ="EASTNET_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	EastnetIntegrationController mgCnt =new EastnetIntegrationController();
	

	public HashMap<String, String> EastnetTransactionStatus(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EASTNET_TRANSACTION_STATUS";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String mesgId				= exData.get(3) == null ? "" : exData.get(3);
		String res 						= "";
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", key="", value="";
			String action="",actionId="" ,errorReturn="",errorMessage="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EastnetIntegration.java","EastnetTransactionStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				key						= propMap.get("Key") == null ? "" : propMap.get("Key");
				value					= propMap.get("Value") == null ? "" : propMap.get("Value");
			}
			else
			{
				Logger.log("EastnetTransactionStatus  Api  properties not found  for userId  :", "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("charset", "utf-8");
			reqPropertyMap.put(key,value);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
								
			reqValueList.add(mesgId);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EastnetTransactionStatus getURl() :" + api.getApiUrl()+":", "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.CONF,groupId);
			
			Logger.log("EastnetTransactionStatus- getRequestBody() :" + api.getRequestBody()+":", "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(rgtn);	//1
			exrateData.add(mesgId);//2				
			exrateData.add(api.getRequestBody());	//3
			exrateData.add(status);	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
			exrateData.add(api.getReqMethod());//6		
			exrateData.add(api.getApiUrl());//7
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEastnetTransactionStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEastnetTransactionStatus- Error in calling insertEastnetTransactionStatus()", "EastnetIntegration.java", "EastnetTransactionStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEastnetTransactionStatus- "+userId+",insertResult:"+insertResult, "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EastnetTransactionStatus- Daemon is stopped : " + api.toString() , "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					
					res=res.trim();
					
					if (res.startsWith("{") && res.endsWith("}"))
					{
						ArrayList<String> reqData = new ArrayList<String>();
						reqData.add(res);
						
						try
						{
							resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
						}
						catch(Throwable t)
						{
							Logger.log("EastnetTransactionStatus- Error in read Error Response", "EastnetIntegration.java", "EastnetTransactionStatus", t, Logger.CRITICAL, groupId);
						}
						Logger.log("EastnetTransactionStatus parsedResponse : " + resultHM , "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO,groupId);	
						
						actionId 				= resultHM.get("actionId") == null ? "": resultHM.get("actionId");
						action 					= resultHM.get("action") == null ? ""  : resultHM.get("action");
						errorReturn 			= resultHM.get("return") == null ? ""  : resultHM.get("return");
						errorMessage 			= resultHM.get("message") == null ? "" : resultHM.get("message");
							
						if (null != action && !"".equalsIgnoreCase(action))
						{
							status="S";
						}
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("actionId", actionId);
					respResult.put("action", action);
					respResult.put("errorReturn", errorReturn);
					respResult.put("errorMessage", errorMessage);
				}
				else
				{
					Logger.log("EastnetTransactionStatus API Response Blank: " + res, "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO,groupId);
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
					exrateData.add(actionId);				//5
					exrateData.add(action);	//6
					exrateData.add(errorReturn);				//7
					exrateData.add(errorMessage);	//8
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateEastnetTransactionStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEastnetTransactionStatus- Error while calling updateEastnetTransactionStatus exrateData : " + exrateData, "EastnetIntegration.java", "EastnetTransactionStatus", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EastnetTransactionStatus Integration is stopped due to issues " + api.toString() , "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EastnetTransactionStatus Integration final feeResponse : " + respResult, "EastnetIntegration.java", "EastnetTransactionStatus", null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> EastnetCreateTransactions(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EASTNET_CREATE_TRANSACTIONS";
		String status 				= "F";
		String groupId               = exData.get(0) == null ? "" : exData.get(0);
		String userId                = exData.get(1) == null ? "" : exData.get(1);
		String rgtn                  = exData.get(2) == null ? "" : exData.get(2).toString();
		String recvModeCode          = exData.get(3) == null ? "" : exData.get(3).toString();
		String messageId             = exData.get(4) == null ? "" : exData.get(4).toString(); // Unique message ID (Integer, M)
		String partitionId           = exData.get(5) == null ? "" : exData.get(5).toString(); // Always 0 (Integer, M)
		String TxnDate               = exData.get(6) == null ? "" : exData.get(6).toString(); // Date of the transaction (YYYYMMDD, M)
		String TxnTime               = exData.get(7) == null ? "" : exData.get(7).toString(); // Time of the transaction (HH:mm:ss, M)
		String SenderAccIdentifier   = exData.get(8) == null ? "" : exData.get(8).toString(); // Unique identifier of sending account (Alphanumeric, max length 50, M)
		String BenfAccountNo         = exData.get(9) == null ? "" : exData.get(9).toString(); // Account of receiving party (Alphanumeric, max length 50, O)
		String TxnTypeId             = exData.get(10) == null ? "" : exData.get(10).toString(); // Transaction type CODE (Alphanumeric, M)
		String ChannelId             = exData.get(11) == null ? "" : exData.get(11).toString(); // Channel CODE related to transactions (Alphanumeric, M)
		String sendAmtBHD            = exData.get(12) == null ? "" : exData.get(12).toString(); // Amount in default currency (Decimal, M)
		String sendAmt               = exData.get(13) == null ? "" : exData.get(13).toString(); // Amount in original currency (Decimal, M)
		String benfCurrency          = exData.get(14) == null ? "" : exData.get(14).toString(); // Currency ISO code (e.g., EUR, USD) (Alphanumeric, max length 3, M)
		String DCIndicator           = exData.get(15) == null ? "" : exData.get(15).toString(); // Debit/Credit indicator ('C' or 'D') (Char, max length 1, M)
		String Source                = exData.get(16) == null ? "" : exData.get(16).toString(); // Additional info about transaction source (Alphanumeric, max length 25, O)
		String TxnReference          = exData.get(17) == null ? "" : exData.get(17).toString(); // Unique transaction ID (Alphanumeric, max length 50, M)
		String SourceRemark          = exData.get(18) == null ? "" : exData.get(18).toString(); // Additional source remark (Alphanumeric, max length 50, O)
		String Description           = exData.get(19) == null ? "" : exData.get(19).toString(); // Description or remark on the transaction (Alphanumeric, max length 160, O)
		String SendCountry           = exData.get(20) == null ? "" : exData.get(20).toString(); // ISO code of bank's country (Always "BH") (Alphanumeric, max length 2, O)
		String RecvCountry           = exData.get(21) == null ? "" : exData.get(21).toString(); // ISO code of counterparty's country (Alphanumeric, max length 2, O)
		String IP                    = exData.get(22) == null ? "" : exData.get(22).toString(); // IP address of the device (Alphanumeric, max length 15, O)
		String CusNo                 = exData.get(23) == null ? "" : exData.get(23).toString(); // Additional customer information (Alphanumeric, max length 50, O)
		String benfFirstName         = exData.get(24) == null ? "" : exData.get(24).toString(); // Beneficiary First Name + Last Name (Alphanumeric, max length 100, M)
		String benfLastName          = exData.get(25) == null ? "" : exData.get(25).toString(); // Beneficiary First Name + Last Name (Alphanumeric, max length 100, M)
		String benfAddress           = exData.get(26) == null ? "" : exData.get(26).toString(); // Beneficiary Address (Alphanumeric, max length 100, M)
		String benfMobileNo          = exData.get(27) == null ? "" : exData.get(27).toString(); // Beneficiary Mobile Number (Alphanumeric, max length 100, M)
		String relationship          = exData.get(28) == null ? "" : exData.get(28).toString(); // Relationship with Beneficiary (Alphanumeric, max length 100, M)
		String EXTRA_5               = exData.get(29) == null ? "" : exData.get(29).toString(); // Extra information (Alphanumeric, max length 100, O)
		String Zone_ID               = exData.get(30) == null ? "" : exData.get(30).toString(); // Always "1" (Numeric, M)
		String programCode           = exData.get(31) == null ? "" : exData.get(31).toString(); // Always "1" (Numeric, M)
		String recvmiddleName        = exData.get(32) == null ? "" : exData.get(32).toString();

		
		String message="",benfFullName="",res="",AccTo="",recvMobileCode="",recvMobileNo="";  		
		if (null != recvmiddleName && !"".equals(recvmiddleName))
		{
			benfFullName=benfFirstName+" "+recvmiddleName+" "+benfLastName;
		}
		else
		{
			benfFullName=benfFirstName+" "+benfLastName;
		}
				
		/*if(null !=benfMobileNo && !"".equals(benfMobileNo))
		{
			benfMobileNo = benfMobileNo.replace("-", "");
		}*/
		
		//recvmobileno
		if(null!=benfMobileNo && !"".equals(benfMobileNo))
		{
			try
			{
				recvMobileCode 	= benfMobileNo.split("-")[0];
				recvMobileNo	= benfMobileNo.split("-")[1];
			}
			catch(Throwable t)
			{
				Logger.log("Error while splitting recvMobile :code " + benfMobileNo, "EastnetIntegration.java", "EastnetCreateTransactions", t, Logger.CRITICAL,groupId);
			}
		}
		//AccTo
		if ("MW".equalsIgnoreCase(recvModeCode) || "CP".equalsIgnoreCase(recvModeCode))
		{
			AccTo=recvMobileNo;
		}
		else if("DC".equalsIgnoreCase(recvModeCode))
		{
			AccTo=BenfAccountNo;
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", key="", value="",zoneId="",partitionedID="";
			String errorCode="", errorMsg="",responseStatus="",tempResponse="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EastnetIntegration.java","EastnetCreateTransactions", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				key						= propMap.get("Key") == null ? "" : propMap.get("Key");
				value					= propMap.get("Value") == null ? "" : propMap.get("Value");
				ChannelId				= propMap.get(groupId+"_ChannelId") == null ? "" : propMap.get(groupId+"_ChannelId");
				TxnTypeId				= propMap.get(groupId+"_"+programCode+"_txnType") == null ? "" : propMap.get(groupId+"_"+programCode+"_txnType");
				partitionId				= propMap.get("partitionedId") == null ? "" : propMap.get("partitionedId");
				DCIndicator				= propMap.get("DCIndicator") == null ? "" : propMap.get("DCIndicator");
				Zone_ID					= propMap.get("zoneId") == null ? "" : propMap.get("zoneId");
			
			}
			else
			{
				Logger.log("EastnetCreateTransactions  Api  properties not found  for userId  :", "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("charset", "utf-8");
			reqPropertyMap.put(key, value);
			api.setReqPropertyMap(reqPropertyMap);
						 
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();		
			reqValueList.add(messageId);           // 0
			reqValueList.add(partitionId);          // 1
			reqValueList.add(TxnDate);              // 2
			reqValueList.add(TxnTime);              // 3
			reqValueList.add(SenderAccIdentifier);  // 4
			reqValueList.add(AccTo);        		// 5
			reqValueList.add(TxnTypeId);            // 6
			reqValueList.add(ChannelId);            // 7
			reqValueList.add(sendAmtBHD);           // 8
			reqValueList.add(sendAmt);              // 9
			reqValueList.add(benfCurrency);         // 10
			reqValueList.add(DCIndicator);          // 11
			reqValueList.add(Source);               // 12
			reqValueList.add(TxnReference);         // 13
			reqValueList.add(SourceRemark);         // 14
			reqValueList.add(Description);          // 15
			reqValueList.add(SendCountry);          // 16
			reqValueList.add(RecvCountry);          // 17
			reqValueList.add(IP);                   // 18
			reqValueList.add(userId);               // 19
			reqValueList.add(CusNo);                // 20
			reqValueList.add(benfFullName);         // 21
			reqValueList.add(benfAddress);          // 22
			reqValueList.add(recvMobileNo);         // 23
			reqValueList.add(relationship);         // 24
			reqValueList.add(EXTRA_5);              // 25
			reqValueList.add(Zone_ID);              // 26

			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EastnetCreateTransactions getURl() :" + api.getApiUrl()+":", "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.CONF,groupId);
			
			Logger.log("EastnetCreateTransactions- getRequestBody() :" + api.getRequestBody()+":", "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(messageId);//3		
			exrateData.add(partitionId);//4	
			exrateData.add(recvModeCode);//5				
			exrateData.add(api.getRequestBody());//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			exrateData.add(api.getReqMethod());//8			
			exrateData.add(api.getApiUrl());//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEastnetCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEastnetCreateTransaction- Error in calling insertEastnetGetQuote()", "EastnetIntegration.java", "EastnetCreateTransactions", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEastnetCreateTransaction- "+userId+",insertResult:"+insertResult, "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EastnetCreateTransactions- Daemon is stopped : " + api.toString() , "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO,groupId);	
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
						Logger.log("EastnetCreateTransactions Response- Error in read Error Response", "EastnetIntegration.java", "EastnetCreateTransactions", t, Logger.CRITICAL, groupId);
					}
					Logger.log("EastnetCreateTransactions parsedResponse : " + resultHM , "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO,groupId);	
					
					tempResponse 		= resultHM.get("return") == null ? "" : resultHM.get("return");
					
					if(null != tempResponse && !"".equals(tempResponse) )
					{
						if ("SUCCESS".equalsIgnoreCase(tempResponse))
						{
							responseStatus 	= resultHM.get("return") == null ? "" : resultHM.get("return");
							message 		= resultHM.get("message") == null ? "" : resultHM.get("message");
							status			= "S";
						}
						else
						{
							errorCode 		= resultHM.get("return") == null ? "" : resultHM.get("return");
							errorMsg 		= resultHM.get("message") == null ? "" : resultHM.get("message");
						}
					}
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("return", responseStatus);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMessage", errorMsg);
					
				}
				else
				{
					Logger.log("EastnetCreateTransactions API Response Blank: " + res, "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO,groupId);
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
					exrateData.add(responseStatus);	//5
					exrateData.add(message);		//6
					exrateData.add(errorCode);		//7
					exrateData.add(errorMsg);		//8
					exrateData.add("Y");		//9 isactive
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = mgCnt.updateEastnetCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("EastnetCreateTransactions- Error while calling updateEastnetCreateTransaction exrateData : " + exrateData, "EastnetIntegration.java", "EastnetCreateTransactions", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EastnetCreateTransactions Integration is stopped due to issues " + api.toString() , "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EastnetCreateTransactions Integration final feeResponse : " + respResult, "EastnetIntegration.java", "EastnetCreateTransactions", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> EastnetCreateTransactionOffline(ArrayList <String> exData) 
	{

		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EASTNET_CREATE_TRANSACTION_OFFLINE";
		String status 				= "F";
		String groupId               = exData.get(0) == null ? "" : exData.get(0);
		String userId                = exData.get(1) == null ? "" : exData.get(1);
		String rgtn                  = exData.get(2) == null ? "" : exData.get(2).toString();
		String recvModeCode          = exData.get(3) == null ? "" : exData.get(3).toString();
		String TxnDate               = exData.get(4) == null ? "" : exData.get(4).toString(); // Date of the transaction (YYYYMMDD, M)
		String TxnTime               = exData.get(5) == null ? "" : exData.get(5).toString(); // Time of the transaction (HH:mm:ss, M)
		String DCIndicator           = exData.get(6) == null ? "" : exData.get(6).toString(); // Debit/Credit indicator ('C' or 'D') (Char, max length 1, M)
		String SenderAccIdentifier   = exData.get(7) == null ? "" : exData.get(7).toString(); // Unique identifier of sending account (Alphanumeric, max length 50, M)
		String SendCountry           = exData.get(8) == null ? "" : exData.get(8).toString(); // ISO code of bank's country (Always "BH") (Alphanumeric, max length 2, O)
		String BenfAccountNo         = exData.get(9) == null ? "" : exData.get(9).toString(); // Account of receiving party (Alphanumeric, max length 50, O)
		String RecvCountry           = exData.get(10) == null ? "" : exData.get(10).toString(); // ISO code of counterparty's country (Alphanumeric, max length 2, O)
		String sendAmtBHD            = exData.get(11) == null ? "" : exData.get(11).toString(); // Amount in default currency (Decimal, M)
		String sendAmt               = exData.get(12) == null ? "" : exData.get(12).toString(); // Amount in original currency (Decimal, M)
		String benfCurrency          = exData.get(13) == null ? "" : exData.get(13).toString(); // Currency ISO code (e.g., EUR, USD) (Alphanumeric, max length 3, M)
		String TxnTypeId             = exData.get(14) == null ? "" : exData.get(14).toString(); // Transaction type CODE (Alphanumeric, M)
		String ChannelId             = exData.get(15) == null ? "" : exData.get(15).toString(); // Channel CODE related to transactions (Alphanumeric, M)
		String Source                = exData.get(16) == null ? "" : exData.get(16).toString(); // Additional info about transaction source (Alphanumeric, max length 25, O)
		String TxnReference          = exData.get(17) == null ? "" : exData.get(17).toString(); // Unique transaction ID (Alphanumeric, max length 50, M)
		String SourceRemark          = exData.get(18) == null ? "" : exData.get(18).toString(); // Additional source remark (Alphanumeric, max length 50, O)
		String Description           = exData.get(19) == null ? "" : exData.get(19).toString(); // Description or remark on the transaction (Alphanumeric, max length 160, O)
		String benfFirstName         = exData.get(20) == null ? "" : exData.get(20).toString(); // Beneficiary First Name + Last Name (Alphanumeric, max length 100, M)
		String benfLastName          = exData.get(21) == null ? "" : exData.get(21).toString(); // Beneficiary First Name + Last Name (Alphanumeric, max length 100, M)
		String recvmiddleName        = exData.get(22) == null ? "" : exData.get(22).toString(); // Middle name of the recipient (Alphanumeric, max length 100, O)
		String benfAddress           = exData.get(23) == null ? "" : exData.get(23).toString(); // Beneficiary Address (Alphanumeric, max length 100, M)
		String benfMobileNo          = exData.get(24) == null ? "" : exData.get(24).toString(); // Beneficiary Mobile Number (Alphanumeric, max length 100, M)
		String relationship          = exData.get(25) == null ? "" : exData.get(25).toString(); // Relationship with Beneficiary (Alphanumeric, max length 100, M)
		String field5                = exData.get(26) == null ? "" : exData.get(26).toString(); // Extra information (Alphanumeric, max length 100, O)
		String Zone_ID               = exData.get(27) == null ? "" : exData.get(27).toString(); // Always "1" (Numeric, M)
		String programCode           = exData.get(28) == null ? "" : exData.get(28).toString(); // Always "1" (Numeric, M)
		
		String message="",benfFullName="",res="",AccTo="",recvMobileCode="",recvMobileNo="";  
		
		if (null != recvmiddleName && !"".equals(recvmiddleName))
		{
			benfFullName=benfFirstName+" "+recvmiddleName+" "+benfLastName;
		}
		else
		{
			benfFullName=benfFirstName+" "+benfLastName;
		}
		
		//recvmobileno
		if(null!=benfMobileNo && !"".equals(benfMobileNo))
		{
			try
			{
				recvMobileCode 	= benfMobileNo.split("-")[0];
				recvMobileNo	= benfMobileNo.split("-")[1];
			}
			catch(Throwable t)
			{
				Logger.log("Error while splitting recvMobile :code " + benfMobileNo, "EastnetIntegration.java", "EastnetCreateTransactionOffline", t, Logger.CRITICAL,groupId);
			}
		}
		//AccTo
		if ("MW".equalsIgnoreCase(recvModeCode) || "CP".equalsIgnoreCase(recvModeCode))
		{
			AccTo=recvMobileNo;
		}
		else if("DC".equalsIgnoreCase(recvModeCode))
		{
			AccTo=BenfAccountNo;
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", key="", value="";
			String errorCode="",errorMsg="",responseStatus="",tempResponse="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EastnetIntegration.java","EastnetCreateTransactionOffline", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				key						= propMap.get("Key") == null ? "" : propMap.get("Key");
				value					= propMap.get("Value") == null ? "" : propMap.get("Value");
				ChannelId				= propMap.get(groupId+"_ChannelId") == null ? "" : propMap.get(groupId+"_ChannelId");
				TxnTypeId				= propMap.get(groupId+"_"+programCode+"_txnType") == null ? "" : propMap.get(groupId+"_"+programCode+"_txnType");
				DCIndicator				= propMap.get("DCIndicator") == null ? "" : propMap.get("DCIndicator");
				Zone_ID					= propMap.get("zoneId") == null ? "" : propMap.get("zoneId");
			}
			else
			{
				Logger.log("EastnetCreateTransactionOffline  Api  properties not found  for userId  :", "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("charset", "utf-8");
			reqPropertyMap.put(key, value);
			api.setReqPropertyMap(reqPropertyMap);
						 
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();		
		
			reqValueList.add(TxnDate);              // 0
			reqValueList.add(TxnTime);              // 1
			reqValueList.add(DCIndicator);          // 2
			reqValueList.add(SenderAccIdentifier);  // 3
			reqValueList.add(SendCountry);          // 4
			reqValueList.add(AccTo);                // 5
			reqValueList.add(RecvCountry);          // 6
			reqValueList.add(sendAmtBHD);           // 7
			reqValueList.add(sendAmt);              // 8
			reqValueList.add(benfCurrency);         // 9
			reqValueList.add(TxnTypeId);            // 10
			reqValueList.add(ChannelId);            // 11
			reqValueList.add(Source);               // 12
			reqValueList.add(TxnReference);         // 13
			reqValueList.add(SourceRemark);         // 14
			reqValueList.add(Description);          // 15
			reqValueList.add(benfFullName);         // 16
			reqValueList.add(benfAddress);          // 17
			reqValueList.add(recvMobileNo);         // 18
			reqValueList.add(relationship);         // 19
			reqValueList.add(field5);               // 20
			reqValueList.add(Zone_ID);              // 21

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EastnetCreateTransactionOffline getURl() :" + api.getApiUrl()+":", "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.CONF,groupId);
			
			Logger.log("EastnetCreateTransactionOffline- getRequestBody() :" + api.getRequestBody()+":", "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(recvModeCode);//3				
			exrateData.add(api.getRequestBody());//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
			exrateData.add(api.getReqMethod());//6			
			exrateData.add(api.getApiUrl());//7
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEastnetCreateTransactionOffline(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEastnetCreateTransactionOffline- Error in calling insertEastnetGetQuote()", "EastnetIntegration.java", "EastnetCreateTransactionOffline", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEastnetCreateTransactionOffline- "+userId+",insertResult:"+insertResult, "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EastnetCreateTransactionOffline- Daemon is stopped : " + api.toString() , "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO,groupId);	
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
						Logger.log("EastnetCreateTransactionOffline Response- Error in read Error Response", "EastnetIntegration.java", "EastnetCreateTransactionOffline", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("EastnetCreateTransactionOffline parsedResponse : " + resultHM , "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO,groupId);	
									
					tempResponse 		= resultHM.get("return") == null ? "" : resultHM.get("return");
					
					if(null != tempResponse && !"".equals(tempResponse) )
					{
						if ("SUCCESS".equalsIgnoreCase(tempResponse))
						{
							responseStatus 	= resultHM.get("return") == null ? "" : resultHM.get("return");
							message 		= resultHM.get("message") == null ? "" : resultHM.get("message");
							status			= "S";
						}
						else
						{
							errorCode 		= resultHM.get("return") == null ? "" : resultHM.get("return");
							errorMsg 		= resultHM.get("message") == null ? "" : resultHM.get("message");
						}
					}

					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("return", responseStatus);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("EastnetCreateTransactionOffline API Response Blank: " + res, "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO,groupId);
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
					exrateData.add(responseStatus);	//5
					exrateData.add(message);		//6
					exrateData.add(errorCode);		//7
					exrateData.add(errorMsg);		//8
					exrateData.add("Y");		//9 isactive
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = mgCnt.updateEastnetCreateTransactionOffline(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("EastnetCreateTransactionOffline- Error while calling updateEastnetCreateTransactionOffline exrateData : " + exrateData, "EastnetIntegration.java", "EastnetCreateTransactionOffline", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EastnetCreateTransactionOffline Integration is stopped due to issues " + api.toString() , "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EastnetCreateTransactionOffline Integration final feeResponse : " + respResult, "EastnetIntegration.java", "EastnetCreateTransactionOffline", null, Logger.INFO,groupId);
		
		return respResult;
	
	}
	
}

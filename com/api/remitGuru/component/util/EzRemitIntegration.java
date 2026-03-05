package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.web.controller.EzRemitIntegrationController;

public class EzRemitIntegration 
{
	static String propApiName ="EZREMIT_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	EzRemitIntegrationController mgCnt =new EzRemitIntegrationController();
	
	public HashMap<String, String> EzRemitGetQuote(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_GET_QUOTE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode  		= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode		= exData.get(3) == null ? "" : exData.get(3);
		String recvAmount  			= exData.get(4) == null ? "" : exData.get(4);
		String recvCountryCode		= exData.get(5) == null ? "" : exData.get(5);
		String recvCurrencyCode		= exData.get(6) == null ? "" : exData.get(6);
		String recvNickName		  	= exData.get(7) == null ? "" : exData.get(7);
		String payoutAgentIdentifier	= exData.get(8) == null ? "" : exData.get(8);
		String payoutBranchIdentifier	= exData.get(9) == null ? "" : exData.get(9);
		String partnerIdentifier		= exData.get(10) == null ? "" : exData.get(10);
		String partnerBranchCode		= exData.get(11) == null ? "" : exData.get(11);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String sendAmount="",actualReceiveAmount="",fxRate="",errorCode="",errorMsg="";
			String commission="",backendCharges="",totalSettlement="",agentMargin="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzremitGetQuote", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitGetQuote  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzremitGetQuote", null, Logger.DEBUG, groupId);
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
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			reqValueList.add(typeOfTransaction);		//2
			reqValueList.add(sendCurrencyCode);			//3
			reqValueList.add(recvAmount);				//4
			reqValueList.add(recvCountryCode);			//5
			reqValueList.add(payoutAgentIdentifier);	//6	
			reqValueList.add(payoutBranchIdentifier);	//7
			reqValueList.add(recvCurrencyCode);			//8
			reqValueList.add(partnerIdentifier);		//9
			reqValueList.add(partnerBranchCode);		//10

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitGetQuote getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitGetQuote- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvNickName);//2	
			exrateData.add(recvModeCode);//3				
			exrateData.add(sendCurrencyCode);//4
			exrateData.add(recvAmount);//5				
			exrateData.add(recvCountryCode);//6	
			exrateData.add(recvCurrencyCode);	//7			
			exrateData.add(api.getRequestBody());	//8
			exrateData.add(status);	//9				
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10 
			exrateData.add(api.getReqMethod());//11				
			exrateData.add(api.getApiUrl());//12	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitGetQuote(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitGetQuote- Error in calling insertEzRemitGetQuote()", "EzRemitIntegration.java", "EzRemitGetQuote", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitGetQuote- "+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitGetQuote- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO,groupId);	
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
						Logger.log("EzRemitRateResponse- Error in read Error Response", "EzRemitIntegration.java", "EzRemitGetQuote", t, Logger.CRITICAL, groupId);
					}
					Logger.log("EzRemitRate parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO,groupId);	
					
					sendAmount 			= resultHM.get("payInAmount") == null ? "" : resultHM.get("payInAmount");
					actualReceiveAmount = resultHM.get("actualPayoutAmount") == null ? "" : resultHM.get("actualPayoutAmount");
					fxRate 				= resultHM.get("rate") == null ? "" : resultHM.get("rate");
					errorCode 			= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 			= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
					commission 			= resultHM.get("commission") == null ? "" : resultHM.get("commission");
					backendCharges 		= resultHM.get("backendCharges") == null ? "" : resultHM.get("backendCharges");
					totalSettlement 	= resultHM.get("totalSettlement") == null ? "" : resultHM.get("totalSettlement");
					agentMargin 		= resultHM.get("agentMargin") == null ? "" : resultHM.get("agentMargin");

					if (sendAmount !=null && !"".equalsIgnoreCase(sendAmount) && fxRate !=null && !"".equalsIgnoreCase(fxRate))
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("sendAmount", sendAmount);
					respResult.put("actualReceiveAmount", actualReceiveAmount);
					respResult.put("rate", fxRate);
					respResult.put("commission", commission);
					respResult.put("backendCharges", backendCharges);
					respResult.put("totalSettlement", totalSettlement);
					respResult.put("agentMargin", agentMargin);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("EzRemitGetQuote API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO,groupId);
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
					exrateData.add(sendAmount);				//5
					exrateData.add(actualReceiveAmount);	//6
					exrateData.add(fxRate);					//7
					exrateData.add(errorCode);				//8
					exrateData.add(errorMsg);				//9
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = mgCnt.updateEzRemitGetQuote(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitGetQuote- Error while calling updateEzRemitGetQuote exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitGetQuote", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EzRemitGetQuote Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EzRemitGetQuote Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitGetQuote", null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> EzRemitTransactionDetails(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_TRANSACTION_DETAILS";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String EzRefNum				= exData.get(3) == null ? "" : exData.get(3);
		String recvModeCode  		= exData.get(4) == null ? "" : exData.get(4);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String transactionStatus="",transactionStatusMsg="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzremitTransactionDetails", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitTransactionDetails  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzremitTransactionDetails", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), EzRefNum, typeOfTransaction));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitTransactionDetails getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitTransactionDetails- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(rgtn);//2
			exrateData.add(EzRefNum);//3
			exrateData.add(recvModeCode);//4					
			exrateData.add(api.getRequestBody());	//5
			exrateData.add(status);	//6	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			exrateData.add(api.getReqMethod());//8			
			exrateData.add(api.getApiUrl());//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitTransactionDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitTransactionDetails- Error in calling insertEzRemitTransactionDetails()", "EzRemitIntegration.java", "EzRemitTransactionDetails", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitTransactionDetails- "+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitTransactionDetails- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO,groupId);	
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
						Logger.log("EzRemitTransactionDetails- Error in read Error Response", "EzRemitIntegration.java", "EzRemitTransactionDetails", t, Logger.CRITICAL, groupId);
					}
					Logger.log("EzRemitTransactionDetails parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO,groupId);	
					
					transactionStatus 		= resultHM.get("transactionStatus") == null ? "" : resultHM.get("transactionStatus");
					transactionStatusMsg 	= resultHM.get("transactionStatusMsg") == null ? "" : resultHM.get("transactionStatusMsg");
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");

					if (null != transactionStatus && !"".equalsIgnoreCase(transactionStatus))
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("transactionStatus", transactionStatus);
					respResult.put("transactionStatusMsg", transactionStatusMsg);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("EzRemitTransactionDetails API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO,groupId);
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
					exrateData.add(transactionStatus);				//5
					exrateData.add(transactionStatusMsg);	//6
					exrateData.add(errorCode);				//7
					exrateData.add(errorMsg);				//8
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateEzRemitTransactionDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitTransactionDetails- Error while calling updateEzRemitTransactionDetails exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitTransactionDetails", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EzRemitTransactionDetails Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EzRemitTransactionDetails Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitTransactionDetails", null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> EzRemitCreateTransactions(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_CREATE_TRANSACTIONS";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String clientRefNo 			= exData.get(2) == null ? "" : exData.get(2).toString();
		String typeOfTransaction 	= exData.get(3) == null ? "" : exData.get(3).toString();
		String payInCurrencyCode 	= exData.get(4) == null ? "" : exData.get(4).toString();
		String payoutCountryCode 	= exData.get(5) == null ? "" : exData.get(5).toString();
		String payoutCurrencyCode 	= exData.get(6) == null ? "" : exData.get(6).toString();
		String payoutAgentIdentifier= exData.get(7) == null ? "" : exData.get(7).toString();
		String payoutBranchIdentifier 	= exData.get(8) == null ? "" : exData.get(8).toString();
		String partnerIdentifier 		= exData.get(9) == null ? "" : exData.get(9).toString();
		String partnerBranchCode 		= exData.get(10) == null ? "" : exData.get(10).toString();
		String transferMode 			= exData.get(11) == null ? "" : exData.get(11).toString();
		String payInAmount 				= exData.get(12) == null ? "" :exData.get(12).toString();
		String actualPayoutAmount 		= exData.get(13) == null ? "" : exData.get(13).toString();
		String payoutAmount 			= exData.get(14) == null ? "" :exData.get(14).toString();
		String rate 					= exData.get(15) == null ? "" : exData.get(15).toString();
		String commission 				= exData.get(16) == null ? "" : exData.get(16).toString();
		String backendCharges 			= exData.get(17) == null ? "" : exData.get(17).toString();
		String totalSettlement			= exData.get(18) == null ? "" : exData.get(18).toString();
		String receivedAmount 			= exData.get(19) == null ? "" : exData.get(19).toString();

		// Sender details
		String senderIdentifier 		= exData.get(20) == null ? "" : exData.get(20).toString();
		String idType 					= exData.get(21) == null ? "" : exData.get(21).toString();
		String idNo 					= exData.get(22) == null ? "" : exData.get(22).toString();
		String idExpiryDate 			= exData.get(23) == null ? "" : exData.get(23).toString();
		String firstName 				= exData.get(24) == null ? "" : exData.get(24).toString();
		String middleName 				= exData.get(25) == null ? "" : exData.get(25).toString();
		String lastName 				= exData.get(26) == null ? "" : exData.get(26).toString();
		String nationality 				= exData.get(27) == null ? "" : exData.get(27).toString();
		String dateOfBirth 				= exData.get(28) == null ? "" : exData.get(28).toString();
		String countryCode 				= exData.get(29) == null ? "" : exData.get(29).toString();
		String mobileNoCountry 			= exData.get(30) == null ? "" : exData.get(30).toString();
		String mobileNo 				= exData.get(31) == null ? "" : exData.get(31).toString();
		String address1 				= exData.get(32) == null ? "" : exData.get(32).toString();
		String address2 				= exData.get(33) == null ? "" : exData.get(33).toString();
		String city 					= exData.get(34) == null ? "" : exData.get(34).toString();
		String state 					= exData.get(35) == null ? "" : exData.get(35).toString();
		String postcode 				= exData.get(36) == null ? "" : exData.get(36).toString();
		String countryOfBirthCode 		= exData.get(37) == null ? "" : exData.get(37).toString();
		String purposeCode 				= exData.get(38) == null ? "" : exData.get(38).toString();
		String fundSourceCode 			= exData.get(39) == null ? "" : exData.get(39).toString();
		String emailAddress 			= exData.get(40) == null ? "" : exData.get(40).toString();
		String occupation 				= exData.get(41) == null ? "" : exData.get(41).toString();
		String senderFatherName 		= exData.get(42) == null ? "" : exData.get(42).toString();


		//Beneficiary Details	
		String beneficiaryIdentifier 	= exData.get(43) == null ? "" : exData.get(43).toString();
		String bidType 					= exData.get(44) == null ? "" : exData.get(44).toString();
		String bidNo 					= exData.get(45) == null ? "" : exData.get(45).toString();
		String bidExpiryDate 			= exData.get(46) == null ? "" : exData.get(46).toString();
		String bbeneficiaryBankAccountNo = exData.get(47) == null ? "" : exData.get(47).toString();
		String bibanAccountNo 			= exData.get(48) == null ? "" : exData.get(48).toString();
		String bfirstName 				= exData.get(49) == null ? "" : exData.get(49).toString();
		String bmiddleName 				= exData.get(50) == null ? "" : exData.get(50).toString();
		String blastName 				= exData.get(51) == null ? "" : exData.get(51).toString();
		String bnationality 			= exData.get(52) == null ? "" : exData.get(52).toString();
		String bdateOfBirth 			= exData.get(53) == null ? "" : exData.get(53).toString();
		String bcountryCode				= exData.get(54) == null ? "" : exData.get(54).toString();
		String bmobileNoCountry 		= exData.get(55) == null ? "" : exData.get(55).toString();
		String bmobileNo 				= exData.get(56) == null ? "" : exData.get(56).toString();
		String baddress1 				= exData.get(57) == null ? "" : exData.get(57).toString();
		String baddress2 				= exData.get(58) == null ? "" : exData.get(58).toString();
		String bcity 					= exData.get(59) == null ? "" : exData.get(59).toString();
		String bstate 					= exData.get(60) == null ? "" : exData.get(60).toString();
		String bpostcode 				= exData.get(61) == null ? "" : exData.get(61).toString();
		String bcountryOfBirthCode 		= exData.get(62) == null ? "" : exData.get(62).toString();
		String bemailAddress 			= exData.get(63) == null ? "" : exData.get(63).toString();
		String boccupation 				= exData.get(64) == null ? "" : exData.get(64).toString();
		String bbeneficiaryFatherName 	= exData.get(65) == null ? "" : exData.get(65).toString();
		String brelationship 			= exData.get(66) == null ? "" : exData.get(66).toString();
		String bsenderIdentifier 		= exData.get(67) == null ? "" : exData.get(67).toString();
		String recvModeCode 			= exData.get(68) == null ? "" : exData.get(68).toString(); 
		String rgtn 					= exData.get(69) == null ? "" : exData.get(69).toString(); 

		String message=""; 		
		String transactionId ="";	
		String securityCode="",responseCode="",res=""; 	
		String sendMobileCode 	= "",sendMobileNo="",recvMobileCode 	= "",recvMobileNo="";
		

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String sendAmount="",actualReceiveAmount="",fxRate="",errorCode="",errorMsg="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitCreateTransactions", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				idType					= propMap.get("idType") == null ? "" : propMap.get("idType");
				//brelationship			= propMap.get("recvrelationship") == null ? "" : propMap.get("recvrelationship");
			
			}
			else
			{
				Logger.log("EzRemitCreateTransactions  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			//beneficiary mobile number
			if(null!=bmobileNo && !"".equals(bmobileNo))
			{
				try
				{
					recvMobileCode 	= bmobileNo.split("-")[0];
					recvMobileNo	= bmobileNo.split("-")[1];
				}
				catch(Throwable t)
				{
					Logger.log("Error while splitting recvMobile :code " + bmobileNo, "EzRemitIntegration.java", "EzRemitTransactionDetails", t, Logger.CRITICAL,groupId);
				}
			}
			//sender mobile number
			if(null!=mobileNo && !"".equals(mobileNo))
			{
				try
				{
					sendMobileCode 	= mobileNo.split("-")[0];
					sendMobileNo	= mobileNo.split("-")[1];
				}
				catch(Throwable t)
				{
					Logger.log("Error while splitting recvMobile :code " + mobileNo, "EzRemitIntegration.java", "EzRemitTransactionDetails", t, Logger.CRITICAL,groupId);
				}
			}
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1			
			reqValueList.add(clientRefNo); //2
			reqValueList.add(typeOfTransaction); //3
			reqValueList.add(payInCurrencyCode); // 4
			reqValueList.add(payoutCountryCode); // 5
			reqValueList.add(payoutCurrencyCode); // 6 
			reqValueList.add(payoutAgentIdentifier); // 7
			reqValueList.add(payoutBranchIdentifier);// 8
			reqValueList.add(partnerIdentifier); // 9
			reqValueList.add(partnerBranchCode); //10
			reqValueList.add(transferMode);// 11
			reqValueList.add(payInAmount);// 12
			reqValueList.add(actualPayoutAmount);// 13
			reqValueList.add(payoutAmount);// 14
			reqValueList.add(rate); //15
			reqValueList.add(commission); //16
			reqValueList.add(backendCharges);// 17
			reqValueList.add(totalSettlement);// 18
			reqValueList.add(receivedAmount);// 19
			reqValueList.add(senderIdentifier);// 20
			reqValueList.add(idType);//21
			reqValueList.add(idNo);//22
			reqValueList.add(idExpiryDate);//23
			reqValueList.add(firstName);//24
			reqValueList.add(middleName); //25
			reqValueList.add(lastName); //26
			reqValueList.add(nationality); //27
			reqValueList.add(dateOfBirth); //28
			reqValueList.add(countryCode); //29
			reqValueList.add(mobileNoCountry); //30
			reqValueList.add(sendMobileNo); //31
			reqValueList.add(address1); //32
			reqValueList.add(address2); //33
			reqValueList.add(city);   //34
			reqValueList.add(state);  //35
			reqValueList.add(postcode); //36
			reqValueList.add(countryOfBirthCode); //37
			reqValueList.add(purposeCode);//38
			reqValueList.add(fundSourceCode);//39
			reqValueList.add(emailAddress);//40
			reqValueList.add(occupation); //41
			reqValueList.add(senderFatherName);// 42
			reqValueList.add(beneficiaryIdentifier);//43
			reqValueList.add(bidType); //44
			reqValueList.add(bidNo); //45
			reqValueList.add(bidExpiryDate); //46
			reqValueList.add(bbeneficiaryBankAccountNo); //47
			reqValueList.add(bibanAccountNo); //48
			reqValueList.add(bfirstName); //49
			reqValueList.add(bmiddleName);  //50
			reqValueList.add(blastName); //51
			reqValueList.add(bnationality); //52
			reqValueList.add(bdateOfBirth); //53
			reqValueList.add(bcountryCode);  //54
			reqValueList.add(bmobileNoCountry); //55
			reqValueList.add(recvMobileNo); //56
			reqValueList.add(baddress1); //57
			reqValueList.add(baddress2); //58
			reqValueList.add(bcity); //59
			reqValueList.add(bstate); //60
			reqValueList.add(bpostcode); //61
			reqValueList.add(bcountryOfBirthCode); //62
			reqValueList.add(bemailAddress); //63
			reqValueList.add(boccupation);  //64
			reqValueList.add(bbeneficiaryFatherName); //65
			reqValueList.add(brelationship);  //66
			reqValueList.add(bsenderIdentifier); //67
				
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitCreateTransactions getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitCreateTransactions- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0		    	
			exrateData.add(userId);	//1    		
			exrateData.add(rgtn); //2 				
			exrateData.add(payoutCountryCode);//3		
			exrateData.add(payoutCurrencyCode);//4	
			exrateData.add(recvModeCode);//5		
			exrateData.add(bfirstName+" "+blastName);//6
			exrateData.add(payInAmount);//7
			exrateData.add(payoutAmount);//8			
			exrateData.add(api.getRequestBody());//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
			exrateData.add(api.getReqMethod());//11				
			exrateData.add(api.getApiUrl());//12
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitCreateTransaction- Error in calling insertEzRemitGetQuote()", "EzRemitIntegration.java", "EzRemitCreateTransactions", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitCreateTransaction- "+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitCreateTransactions- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO,groupId);	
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
						Logger.log("EzRemitCreateTransactions Response- Error in read Error Response", "EzRemitIntegration.java", "EzRemitCreateTransactions", t, Logger.CRITICAL, groupId);
					}
					Logger.log("EzRemitCreateTransactions parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO,groupId);	
					
					errorCode 			= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 			= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
					responseCode 			= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					message 			= resultHM.get("message") == null ? "" : resultHM.get("message");
					transactionId 		= resultHM.get("transactionId") == null ? "" : resultHM.get("transactionId");
					securityCode 		= resultHM.get("securityCode") == null ? "" : resultHM.get("securityCode");
					
					
					if (transactionId !=null && !"".equalsIgnoreCase(transactionId) && securityCode !=null && !"".equalsIgnoreCase(securityCode))
					{
						status="S";
					}
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("transactionId", transactionId);
					respResult.put("securityCode", securityCode);
					respResult.put("message", message);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("EzRemitCreateTransactions API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO,groupId);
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
					exrateData.add(transactionId);	//5
					exrateData.add(responseCode);	//6
					exrateData.add(message);		//7
					exrateData.add(errorCode);		//8
					exrateData.add(errorMsg);		//9
					exrateData.add("Y");		//10 isactive
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = mgCnt.updateEzRemitCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("EzRemitCreateTransactions- Error while calling updateEzRemitCreateTransaction exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitCreateTransactions", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EzRemitCreateTransactions Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EzRemitCreateTransactions Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitCreateTransactions", null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> EzRemitConfirmOrRejectTransaction(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName			= "EZREMIT_CONFIRM_OR_REJECT_TRANSACTIONS";
		String status 			= "F";
		String groupId 			= exData.get(0) == null ? "" : exData.get(0);
		String userId 			= exData.get(1) == null ? "" : exData.get(1);
		String rgtn 			= exData.get(2) == null ? "" : exData.get(2);
		String ezRemitRefNo		= exData.get(3) == null ? "" : exData.get(3);
		String recvModeCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvNickName		= exData.get(5) == null ? "" : exData.get(5);
		String apiRequestType 	= exData.get(6) == null ? "" : exData.get(6);
		
		String res = "";
		String message="",typeOfTransaction="",transactionId ="", responseCode="",securityCode=""; 	
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String sendAmount="",actualReceiveAmount="",fxRate="",errorCode="",errorMsg="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitConfirmOrRejectTransaction", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitConfirmOrRejectTransaction  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.DEBUG, groupId);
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
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1			
			reqValueList.add(ezRemitRefNo); //2
			reqValueList.add(apiRequestType); //3
			reqValueList.add(apiRequestType); // 4
			reqValueList.add(apiRequestType); // 5
			reqValueList.add(typeOfTransaction); // 6 
				
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitConfirmOrRejectTransaction getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitConfirmOrRejectTransaction- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exTxnData = new ArrayList<String>();

			exTxnData.add(groupId);//0		    	
			exTxnData.add(userId);	//1  
			exTxnData.add(rgtn); //2 	 	  		
			exTxnData.add(ezRemitRefNo); //3
			exTxnData.add(recvModeCode); // 4 
			exTxnData.add(recvNickName); //5
			exTxnData.add(apiRequestType); //6
			exTxnData.add(api.getRequestBody());//7
			exTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			exTxnData.add(api.getReqMethod());//9			
			exTxnData.add(api.getApiUrl());//10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitAuthoriseOrRejectTxn(exTxnData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitAuthoriseOrRejectTxn- Error in calling insertEzRemitAuthoriseOrRejectTxn()", "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitAuthoriseOrRejectTxn- "+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitConfirmOrRejectTransaction- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO,groupId);	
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
						Logger.log("EzRemitConfirmOrRejectTransaction Response- Error in read Error Response", "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", t, Logger.CRITICAL, groupId);
					}
					Logger.log("EzRemitConfirmOrRejectTransaction parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO,groupId);	
					
					errorCode 			= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 			= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
					responseCode 		= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					message 			= resultHM.get("message") == null ? "" : resultHM.get("message");
					transactionId 		= resultHM.get("transactionId") == null ? "" : resultHM.get("transactionId");
					securityCode 		= resultHM.get("securityCode") == null ? "" : resultHM.get("securityCode");
					
					
					if (transactionId !=null && !"".equalsIgnoreCase(transactionId) && securityCode !=null && !"".equalsIgnoreCase(securityCode))
					{
						status="S";
					}
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("transactionId", transactionId);
					respResult.put("securityCode", securityCode);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
					respResult.put("responseCode", responseCode);
					respResult.put("message", message);
					
				}
				else
				{
					Logger.log("EzRemitConfirmOrRejectTransaction API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exTxnData = new ArrayList<String>();
					exTxnData.add(groupId);		//0
					exTxnData.add(userId);   		//1
					exTxnData.add(""+insertResult);//2
					exTxnData.add(res);			//3
					exTxnData.add(status);			//4	
					exTxnData.add(responseCode);	//5
					exTxnData.add(message);		//6
					exTxnData.add(errorCode);		//7
					exTxnData.add(errorMsg);		//8
					exTxnData.add("Y");		//9 isactive
					exTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = mgCnt.updateEzRemitAuthoriseOrRejectTxn(exTxnData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitAuthoriseOrRejectTxn- Error while calling updateEzRemitAuthoriseOrRejectTxn exTxnData : " + exTxnData, "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EzRemitConfirmOrRejectTransaction Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EzRemitConfirmOrRejectTransaction Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitConfirmOrRejectTransaction", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> EzRemitIndicativeRate(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>();
	
		String apiName				= "EZREMIT_INDICATIVE_RATE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode  		= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode		= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String rate="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitIndicativeRate", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitIndicativeRate  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),typeOfTransaction,sendCurrencyCode,recvCountryCode,recvCurrencyCode));
	
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitIndicativeRate getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitIndicativeRate- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();
	
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvModeCode);//2
			exrateData.add(sendCurrencyCode);//3
			exrateData.add(recvCountryCode);//4
			exrateData.add(recvCurrencyCode);//5
			exrateData.add(api.getRequestBody());//6
			exrateData.add(status);	//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			exrateData.add(api.getReqMethod());//9
			exrateData.add(api.getApiUrl());//10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitIndicativeRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitIndicativeRate- Error in calling insertEzRemitIndicativeRate()", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitIndicativeRate- "+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitIndicativeRate-  stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					double conversionRate= 0;
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log("EzRemitIndicativeRate- Error in read Error Response", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log("EzRemitIndicativeRate parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
	
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						try
						{
							conversionRate = Double.parseDouble(res);	// parse json into hashmap
						}
						catch(Throwable t)
						{
							Logger.log("EzRemitIndicativeRate-Error Convert Response in double", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
						}
						Logger.log("EzRemitIndicativeRate convert in double : " + conversionRate , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
						
						if (conversionRate>0)
						{
							status="S";
							rate=res;
						}
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("rate", rate);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("EzRemitIndicativeRate API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);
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
					exrateData.add(rate);				//5
					exrateData.add(errorCode);			//6
					exrateData.add(errorMsg);			//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = mgCnt.updateEzRemitIndicativeRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitIndicativeRate- Error while calling updateEzRemitIndicativeRate exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EzRemitIndicativeRate Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EzRemitIndicativeRate Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> EzRemitRecvCountryList(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_COUNTRY_LIST";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCurrencyCode		= exData.get(2) == null ? "" : exData.get(2);
		String recvModeCode			= exData.get(3) == null ? "" : exData.get(3);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String transactionStatus="",transactionStatusMsg="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitCatalogDetails", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitCatalogDetails  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), sendCurrencyCode, typeOfTransaction));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitCatalogDetails getURl() :" + apiName +":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);

			Logger.log("EzRemitCatalogDetails getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitCatalogDetails- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(apiName);//2
			exrateData.add(recvModeCode);//3					
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);	//5	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
			exrateData.add(api.getReqMethod());//7			
			exrateData.add(api.getApiUrl());//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitCatalogDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitCatalogDetails- Error in calling insertEzRemitCatalogDetails()", "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitCatalogDetails-"+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitCatalogDetails- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);	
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
						Logger.log(""+apiName+" Error in read Error Response", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log(""+apiName+" api parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
	
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("response", res);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log(""+apiName+"  API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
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
					exrateData.add(errorCode);			//5
					exrateData.add(errorMsg);			//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateEzRemitCatalogDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitCatalogDetails- Error while calling updateEzRemitCatalogDetails exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(""+apiName+"  Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		}	
		
		Logger.log(""+apiName+"  Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> EzRemitRecvCurrencyList(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_CURRENCY_LIST";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCurrencyCode		= exData.get(2) == null ? "" : exData.get(2);
		String recvModeCode			= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String transactionStatus="",transactionStatusMsg="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitCatalogDetails", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitCatalogDetails  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), typeOfTransaction, sendCurrencyCode, recvCountryCode));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitCatalogDetails getURl() :" + apiName +":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);

			Logger.log("EzRemitCatalogDetails getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitCatalogDetails- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(apiName);//2
			exrateData.add(recvModeCode);//3					
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);	//5	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
			exrateData.add(api.getReqMethod());//7			
			exrateData.add(api.getApiUrl());//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitCatalogDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitCatalogDetails- Error in calling insertEzRemitCatalogDetails()", "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitCatalogDetails-"+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitCatalogDetails- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);	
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
						Logger.log(""+apiName+" Error in read Error Response", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log(""+apiName+" api parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
	
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("response", res);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log(""+apiName+"  API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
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
					exrateData.add(errorCode);			//5
					exrateData.add(errorMsg);			//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateEzRemitCatalogDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitCatalogDetails- Error while calling updateEzRemitCatalogDetails exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(""+apiName+"  Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		}	
		
		Logger.log(""+apiName+"  Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> EzRemitPayoutAgentList(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_PAYOUT_AGENT_LIST";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCurrencyCode		= exData.get(2) == null ? "" : exData.get(2);
		String recvModeCode			= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String transactionStatus="",transactionStatusMsg="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitCatalogDetails", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitCatalogDetails  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), typeOfTransaction, recvCountryCode,recvCurrencyCode,sendCurrencyCode));
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitCatalogDetails getURl() :" + apiName +":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);

			Logger.log("EzRemitCatalogDetails getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitCatalogDetails- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(apiName);//2
			exrateData.add(recvModeCode);//3					
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);	//5	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
			exrateData.add(api.getReqMethod());//7			
			exrateData.add(api.getApiUrl());//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitCatalogDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitCatalogDetails- Error in calling insertEzRemitCatalogDetails()", "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitCatalogDetails-"+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitCatalogDetails- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);	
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
						Logger.log(""+apiName+" Error in read Error Response", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log(""+apiName+" api parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
	
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("response", res);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log(""+apiName+"  API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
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
					exrateData.add(errorCode);			//5
					exrateData.add(errorMsg);			//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateEzRemitCatalogDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitCatalogDetails- Error while calling updateEzRemitCatalogDetails exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(""+apiName+"  Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		}	
		
		Logger.log(""+apiName+"  Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		
		return respResult;
	}
	public HashMap<String, String> EzRemitPayoutAgentBranchList(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_PAYOUT_BRANCH_LIST";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCurrencyCode		= exData.get(2) == null ? "" : exData.get(2);
		String recvModeCode			= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String payoutAgent			= exData.get(6) == null ? "" : exData.get(6);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String transactionStatus="",transactionStatusMsg="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitCatalogDetails", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitCatalogDetails  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), payoutAgent,typeOfTransaction));
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitCatalogDetails getURl() :" + apiName +":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);

			Logger.log("EzRemitCatalogDetails getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitCatalogDetails- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(apiName);//2
			exrateData.add(recvModeCode);//3					
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);	//5	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
			exrateData.add(api.getReqMethod());//7			
			exrateData.add(api.getApiUrl());//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitCatalogDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitCatalogDetails- Error in calling insertEzRemitCatalogDetails()", "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitCatalogDetails-"+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitCatalogDetails- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);	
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
						Logger.log(""+apiName+" Error in read Error Response", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log(""+apiName+" api parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
	
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("response", res);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log(""+apiName+"  API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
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
					exrateData.add(errorCode);			//5
					exrateData.add(errorMsg);			//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateEzRemitCatalogDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitCatalogDetails- Error while calling updateEzRemitCatalogDetails exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(""+apiName+"  Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		}	
		
		Logger.log(""+apiName+"  Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> EzRemitPartnerBankList(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_PARTNER_BANK_LIST";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCurrencyCode		= exData.get(2) == null ? "" : exData.get(2);
		String recvModeCode			= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String transactionStatus="",transactionStatusMsg="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitCatalogDetails", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitCatalogDetails  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), typeOfTransaction, recvCountryCode,recvCurrencyCode,sendCurrencyCode));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitCatalogDetails getURl() :" + apiName +":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);

			Logger.log("EzRemitCatalogDetails getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitCatalogDetails- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(apiName);//2
			exrateData.add(recvModeCode);//3					
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);	//5	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
			exrateData.add(api.getReqMethod());//7			
			exrateData.add(api.getApiUrl());//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitCatalogDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitCatalogDetails- Error in calling insertEzRemitCatalogDetails()", "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitCatalogDetails-"+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitCatalogDetails- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);	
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
						Logger.log(""+apiName+" Error in read Error Response", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log(""+apiName+" api parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
	
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("response", res);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log(""+apiName+"  API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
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
					exrateData.add(errorCode);			//5
					exrateData.add(errorMsg);			//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateEzRemitCatalogDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitCatalogDetails- Error while calling updateEzRemitCatalogDetails exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(""+apiName+"  Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		}	
		
		Logger.log(""+apiName+"  Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		
		return respResult;
	}
	public HashMap<String, String> EzRemitPartnerBranchList(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "EZREMIT_PARTNER_BRANCH_LIST";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendCurrencyCode		= exData.get(2) == null ? "" : exData.get(2);
		String recvModeCode			= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String partnerBankCode		= exData.get(6) == null ? "" : exData.get(6);
		String typeOfTransaction   		= "";
		String res 						= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String transactionStatus="",transactionStatusMsg="",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitCatalogDetails", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitCatalogDetails  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),typeOfTransaction,recvCountryCode,recvCurrencyCode,sendCurrencyCode,partnerBankCode));
			
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitCatalogDetails getURl() :" + apiName +":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);

			Logger.log("EzRemitCatalogDetails getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitCatalogDetails- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(apiName);//2
			exrateData.add(recvModeCode);//3					
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);	//5	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
			exrateData.add(api.getReqMethod());//7			
			exrateData.add(api.getApiUrl());//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitCatalogDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitCatalogDetails- Error in calling insertEzRemitCatalogDetails()", "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitCatalogDetails-"+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitCatalogDetails- Daemon is stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);	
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
						Logger.log(""+apiName+" Error in read Error Response", "EzRemitIntegration.java", "EzRemitIndicativeRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log(""+apiName+" api parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitIndicativeRate", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
	
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						status="S";
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("response", res);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log(""+apiName+"  API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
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
					exrateData.add(errorCode);			//5
					exrateData.add(errorMsg);			//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateEzRemitCatalogDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitCatalogDetails- Error while calling updateEzRemitCatalogDetails exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitCatalogDetails", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(""+apiName+"  Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		}	
		
		Logger.log(""+apiName+"  Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitCatalogDetails", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//EzRemitRelationshipList
	
	public HashMap<String, String> EzRemitRelationshipList(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>();
	
		String apiName				= "EZREMIT_RELATIONSHIP_LIST";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvModeCode  		= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode		= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode		= exData.get(5) == null ? "" : exData.get(5);
		String partnerIdentifier	= exData.get(6) == null ? "" : exData.get(6);
		String transferMode   		= exData.get(7) == null ? "" : exData.get(7);
		String payoutAgentIdentifier= exData.get(8) == null ? "" : exData.get(8);
		String typeOfTransaction   	= "";
		String res 					= "";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCREDIT";
			
		}
		else if("CP".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZCASH";
			
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			typeOfTransaction="EZWALLET";
		}
		
	
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String relationship="", id= "",errorCode="",errorMsg="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "EzRemitIntegration.java","EzRemitRelationshipList", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("EzRemitRelationshipList  Api  properties not found  for userId  :", "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),payoutAgentIdentifier,typeOfTransaction,recvCountryCode,recvCurrencyCode,transferMode ,partnerIdentifier ,sendCurrencyCode));
	
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);					//0
			reqValueList.add(password);					//1
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("EzRemitRelationshipList getURl() :" + api.getApiUrl()+":", "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.CONF,groupId);
			
			Logger.log("EzRemitRelationshipList- getRequestBody() :" + api.getRequestBody()+":", "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();
	
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvModeCode);//2
			exrateData.add(sendCurrencyCode);//3
			exrateData.add(recvCountryCode);//4
		   exrateData.add(recvCurrencyCode);//5
			exrateData.add(api.getRequestBody());//6
			exrateData.add(status);	//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
			exrateData.add(api.getReqMethod());//9
			exrateData.add(api.getApiUrl());//10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertEzRemitRelationshipList(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertEzRemitRelationshipList- Error in calling insertEzRemitRelationshipList()", "EzRemitIntegration.java", "EzRemitRelationshipList", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertEzRemitRelationshipList- "+userId+",insertResult:"+insertResult, "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("EzRemitRelationshipList-  stopped : " + api.toString() , "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO,groupId);	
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
						Logger.log("EzRemitRelationshipList- Error in read Error Response", "EzRemitIntegration.java", "EzRemitRelationshipList", t, Logger.CRITICAL, groupId);
					}
					Logger.log("EzRemitRelationshipList parsedResponse : " + resultHM , "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO,groupId);	
					
					errorCode 				= resultHM.get("errorCode") == null ? "" : resultHM.get("errorCode");
					errorMsg 				= resultHM.get("errorMessage") == null ? "" : resultHM.get("errorMessage");
					id 				        = resultHM.get("id") == null ? "" : resultHM.get("id");
					relationship 			= resultHM.get("relationship") == null ? "" : resultHM.get("relationship");
					
					
					
					if ((null != errorCode && !"".equalsIgnoreCase(errorCode)) || (null != errorMsg && !"".equalsIgnoreCase(errorMsg)))
					{
						status="F";
					}
					else
					{
						status="S";
					  
					}
					
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("relationships", res);
					respResult.put("errorCode", errorCode);
					respResult.put("errorMsg", errorMsg);
				}
				else
				{
					Logger.log("EzRemitRelationshipList API Response Blank: " + res, "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO,groupId);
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
					exrateData.add(errorCode);			//5
					exrateData.add(errorMsg);			//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateEzRemitRelationshipList(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateEzRemitRelationshipList- Error while calling updateEzRemitRelationshipList exrateData : " + exrateData, "EzRemitIntegration.java", "EzRemitRelationshipList", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("EzRemitRelationshipList Integration is stopped due to issues " + api.toString() , "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO,groupId);
		}	
		
		Logger.log("EzRemitRelationshipList Integration final feeResponse : " + respResult, "EzRemitIntegration.java", "EzRemitRelationshipList", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	
}

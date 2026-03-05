package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.webapi.entity.CrossPayIntegrationRequestDTO;

public class CrossPayIntegration {
	
	static String baseUrl				= "baseUrl";
	static String readTimedOut			= "readTimeOut";
	static String connectionTimedOut	= "connectionTimeOut";
	static String apiKey				= "apiKey";
	static String origin				= "origin";
	static String logName				= "_CrossPayIntegration";

	private String getPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			IntegrationsController intgCntrl = new IntegrationsController();
		
			HashMap<String,String> propMap = intgCntrl.getApiPropDetails(groupId,"GET_EXCHANGE_RATE");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails for getting propName :" + propName ,"CrossPayIntegration.java", "CrossPayIntegration", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}
	
	public Map<String, String> getExchangeRate(CrossPayIntegrationRequestDTO requestDto) 
	{
		String apiname = "GET_EXCHANGE_RATE", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", isPayin = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails method of getExchangeRate : " + api.toString(),"CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				isPayin = propMap.get("isPayin") == null ? "" : propMap.get("isPayin");
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n isPayin : " + isPayin ,"CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),baseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),apiKey));
			reqPropertyMap.put("Origin", getPropVal(requestDto.getGroupId(),origin));

			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getSendCurrencyCode());		//fromCurrency
			reqValueList.add(requestDto.getRecvCurrencyCode());		//toCurrency		
			reqValueList.add(requestDto.getAmount());				//amount
			reqValueList.add(isPayin);								//isPayin
			reqValueList.add(requestDto.getServiceType());			//serviceType
			reqValueList.add(requestDto.getSendCountry());			//fromCountryCode
			reqValueList.add(requestDto.getRecvCountryCode()); 		//toCountryCode			
			
			api.setReqValueList(reqValueList);
					
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
						
			
			intgCntrl 			= new IntegrationsController();	
			ArrayList intgData	= new ArrayList();
			
			intgData.add(requestDto.getGroupId());		// 0-groupId
			intgData.add(requestDto.getUserId());		// 1-userId/createdBy 
			intgData.add(apiname); 						// 2-requestType 
			intgData.add(api.setRequestBodyData());		// 3-apiRequest 
			intgData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertCrossPayDetails(intgData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("rate"))
					{
						String rate				= tempRespMap.containsKey("rate") ? String.valueOf(tempRespMap.get("rate")) : "";
						String charges			= tempRespMap.containsKey("charges") ? String.valueOf(tempRespMap.get("charges")) : "";
						String amount			= tempRespMap.containsKey("amount") ? String.valueOf(tempRespMap.get("amount")) : "";
						String amountType		= tempRespMap.containsKey("amountType") ? String.valueOf(tempRespMap.get("amountType")) : "";
						String totalPayInAmount	= tempRespMap.containsKey("totalPayInAmount") ? String.valueOf(tempRespMap.get("totalPayInAmount")) : "";
						
						respMap.put("rate", rate);
						respMap.put("charges", charges);
						respMap.put("amount", amount);
						respMap.put("amountType", amountType);
						respMap.put("totalPayInAmount", totalPayInAmount);
						
						status = "S";
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				intgData.add(res);				// 5-apiResponse
				intgData.add(status);			// 6-apiStatus
				intgData.add(""+insertResult); 	// 7-txnCPayid 
								
				int updateResult = -1;
				
				try
				{
					updateResult = intgCntrl.updateCrossPayDetails(intgData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> createTransaction(CrossPayIntegrationRequestDTO requestDto) 
	{
		String apiname = "CREATE_TRANSACTION", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", receiverType = "", serviceType = "", senderType = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails method of getExchangeRate : " + api.toString(),"CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				receiverType = propMap.get("receiverType") == null ? "" : propMap.get("receiverType");
				serviceType = propMap.get("serviceType") == null ? "" : propMap.get("serviceType");
				senderType = propMap.get("senderType") == null ? "" : propMap.get("senderType");
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),baseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),apiKey));
			reqPropertyMap.put("Origin", getPropVal(requestDto.getGroupId(),origin));

			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getPayinDate() == null ? "" : requestDto.getPayinDate());				//payinDate 0
			reqValueList.add(requestDto.getTpTransactionReferenceNumber() == null ? "" : requestDto.getTpTransactionReferenceNumber());		//tpTransactionReferenceNumber	 1	
			reqValueList.add(senderType);								//senderType 2
			reqValueList.add(requestDto.getSenderEntityName() == null ? "" : requestDto.getSenderEntityName());			//senderEntityName 3
			reqValueList.add(requestDto.getSenderFirstName() == null ? "" : requestDto.getSenderFirstName());			//senderFirstName 4
			reqValueList.add(requestDto.getSenderLastName() == null ? "" : requestDto.getSenderLastName()); 			//senderLastName 5		
			reqValueList.add(requestDto.getSenderAddress1() == null ? "" : requestDto.getSenderAddress1()); 			//senderAddress1 6	
			reqValueList.add(requestDto.getSenderContactNumber() == null ? "" : requestDto.getSenderContactNumber()); 		//senderContactNumber 7		
			reqValueList.add(requestDto.getSenderGender() == null ? "" : requestDto.getSenderGender()); 			//senderGender 8		
			reqValueList.add(requestDto.getSenderDateOfBirth() == null ? "" : requestDto.getSenderDateOfBirth()); 		//senderDateOfBirth 9		
			reqValueList.add(requestDto.getSenderContactEmail() == null ? "" : requestDto.getSenderContactEmail()); 		//senderContactEmail 10		
			reqValueList.add(requestDto.getSenderCountryCode() == null ? "" : requestDto.getSenderCountryCode()); 		//senderCountryCode 11		
			reqValueList.add(requestDto.getSenderNationality() == null ? "" : requestDto.getSenderNationality()); 		//senderNationality 12		
			reqValueList.add(requestDto.getFromCurrencyCode() == null ? "" : requestDto.getFromCurrencyCode()); 		//fromCurrencyCode 13		
			reqValueList.add(serviceType); 								//serviceType 14		
			reqValueList.add(requestDto.getReceiverType() == null ? "I" : requestDto.getReceiverType()); 					//receiverType 15		
			reqValueList.add(requestDto.getReceiverEntityName() == null ? "" : requestDto.getReceiverEntityName()); 		//receiverEntityName 16		
			reqValueList.add(requestDto.getReceiverFirstName() == null ? "" : requestDto.getReceiverFirstName()); 		//receiverFirstName 17		
			reqValueList.add(requestDto.getReceiverLastName() == null ? "" : requestDto.getReceiverLastName()); 		//receiverLastName 18		
			reqValueList.add(requestDto.getReceiverAddress1() == null ? "" : requestDto.getReceiverAddress1()); 		//receiverAddress1 19		
			reqValueList.add(requestDto.getReceiverAddress2() == null ? "" : requestDto.getReceiverAddress2()); 		//receiverAddress2 20 		
			reqValueList.add(requestDto.getReceiverCountryCode() == null ? "" : requestDto.getReceiverCountryCode()); 		//receiverCountryCode 21	
			reqValueList.add(requestDto.getSourceOfFunds() == null ? "" : requestDto.getSourceOfFunds()); 			//sourceOfFunds	22	
			reqValueList.add(requestDto.getPurposeOfTransfer() == null ? "" : requestDto.getPurposeOfTransfer()); 		//purposeOfTransfer 23		
			reqValueList.add(requestDto.getPayoutAmount() == null ? "" : requestDto.getPayoutAmount()); 			//payoutAmount	 24	
			reqValueList.add(requestDto.getBranchIdentifier() == null ? "" : requestDto.getBranchIdentifier()); 		//branchIdentifier	 25	
			reqValueList.add(requestDto.getReceiverAccountNumber() == null ? "" : requestDto.getReceiverAccountNumber()); 	//receiverAccountNumber	26	
			reqValueList.add(requestDto.getToCurrencyCode() == null ? "" : requestDto.getToCurrencyCode()); 			//toCurrencyCode 27		
		
			reqValueList.add(requestDto.getSenderMiddleName() == null ? "" : requestDto.getSenderMiddleName()); 		//senderMiddleName 28		
			reqValueList.add(requestDto.getSenderAddress2() == null ? "" : requestDto.getSenderAddress2()); 			//senderAddress2 29		
			reqValueList.add(requestDto.getSenderPinCode() == null ? "" : requestDto.getSenderPinCode()); 			//senderPinCode 30	
			reqValueList.add(requestDto.getSenderCity() == null ? "" : requestDto.getSenderCity()); 				//senderCity 31
			reqValueList.add(requestDto.getSenderState() == null ? "" : requestDto.getSenderState()); 				//senderState 32		
			reqValueList.add(requestDto.getSenderIDType() == null ? "" : requestDto.getSenderIDType()); 			//senderIDType 33		
			reqValueList.add(requestDto.getSenderIDNumber() == null ? "" : requestDto.getSenderIDNumber()); 			//senderIDNumber 34		
			reqValueList.add(requestDto.getReceiverMiddleName() == null ? "" : requestDto.getReceiverMiddleName()); 		//receiverMiddleName 35		
			reqValueList.add(requestDto.getReceiverCity() == null ? "" : requestDto.getReceiverCity()); 			//receiverCity 36		
			reqValueList.add(requestDto.getReceiverState() == null ? "" : requestDto.getReceiverState()); 			//receiverState 37		
			reqValueList.add(requestDto.getReceiverPinCode() == null ? "" : requestDto.getReceiverPinCode()); 			//receiverPinCode 38		
			reqValueList.add(requestDto.getReceiverNationality() == null ? "" : requestDto.getReceiverNationality()); 		//receiverNationality 39		
			reqValueList.add(requestDto.getReceiverDateOfBirth() == null ? "" : requestDto.getReceiverDateOfBirth()); 		//receiverDateOfBirth 40		
			reqValueList.add(requestDto.getReceiverGender() == null ? "" : requestDto.getReceiverGender()); 			//receiverGender 41		
			reqValueList.add(requestDto.getBankBranchName() == null ? "" : requestDto.getBankBranchName()); 			//bankBranchName 42		
			reqValueList.add(requestDto.getBankCode() == null ? "" : requestDto.getBankCode()); 				//bankCode 43		
			reqValueList.add(requestDto.getCashPickupAgentName() == null ? "" : requestDto.getCashPickupAgentName()); 		//cashPickupAgentName 44		
			reqValueList.add(requestDto.getWalletProviderName() == null ? "" : requestDto.getWalletProviderName()); 		//walletProviderName 45		
			reqValueList.add(requestDto.getReceiverMobileNumber() == null ? "" : requestDto.getReceiverMobileNumber()); 	//receiverMobileNumber 46		
						
			api.setReqValueList(reqValueList);
					
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
				
			intgCntrl 			= new IntegrationsController();	
			ArrayList intgData	= new ArrayList();
			
			intgData.add(requestDto.getGroupId());		// 0-groupId
			intgData.add(requestDto.getUserId());		// 1-userId/createdBy 
			intgData.add(apiname); 						// 2-requestType 
			intgData.add(api.setRequestBodyData());		// 3-apiRequest 
			intgData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertCrossPayDetails(intgData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap)
					{
						String code		= tempRespMap.containsKey("code") ? String.valueOf(tempRespMap.get("code")) : "";
						String message	= tempRespMap.containsKey("message") ? String.valueOf(tempRespMap.get("message")) : "";
						
						String transactionReferenceNumber = "", rate = "", commission = "";
						
						if("CP0000".equalsIgnoreCase(code))
						{
							status = "S";
							
							transactionReferenceNumber = tempRespMap.containsKey("transactionReferenceNumber") ? String.valueOf(tempRespMap.get("transactionReferenceNumber")) : "";
							rate = tempRespMap.containsKey("rate") ? String.valueOf(tempRespMap.get("rate")) : "";
							commission = tempRespMap.containsKey("commission") ? String.valueOf(tempRespMap.get("commission")) : "";
						}
						
						respMap.put("message", message);
						respMap.put("transactionReferenceNumber", transactionReferenceNumber);
						respMap.put("rate", rate);
						respMap.put("commission", commission);
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				intgData.add(res);						// 5-apiResponse
				intgData.add(status);					// 6-apiStatus
				intgData.add(""+insertResult); 			// 7-txnCPayid 
				intgData.add(requestDto.getRgtn()); 	// 8-rgtn
				intgData.add(respMap.get("message") == null ? "" : respMap.get("message")); 		// 9-apiResMessage 
				intgData.add(respMap.get("transactionReferenceNumber") == null ? "" : respMap.get("transactionReferenceNumber")); // 10-transactionRefNumber 
				intgData.add(respMap.get("rate") == null ? "" : respMap.get("rate")); 				// 11-rate 
				intgData.add(respMap.get("commission") == null ? "" : respMap.get("commission")); 	// 12-commission 
								
				int updateResult = -1;
				
				try
				{
					updateResult = intgCntrl.updateCrossPayDetails(intgData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> transactionEnquiry(CrossPayIntegrationRequestDTO requestDto) 
	{
		String apiname = "TRANSACTION_ENQUIRY", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails method of getExchangeRate : " + api.toString(),"CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),baseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),apiKey));
			reqPropertyMap.put("Origin", getPropVal(requestDto.getGroupId(),origin));

			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getTransactionReferenceNumber());		//transactionReferenceNumber	
			reqValueList.add(requestDto.getTpTransactionReferenceNumber());		//tpReferenceNumber	
						
			api.setReqValueList(reqValueList);
				
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
				
			intgCntrl 			= new IntegrationsController();	
			ArrayList intgData	= new ArrayList();
			
			intgData.add(requestDto.getGroupId());		// 0-groupId
			intgData.add(requestDto.getUserId());		// 1-userId/createdBy 
			intgData.add(apiname); 						// 2-requestType 
			intgData.add(api.setRequestBodyData());		// 3-apiRequest 
			intgData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertCrossPayDetails(intgData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap)
					{
						String code		= tempRespMap.containsKey("code") ? String.valueOf(tempRespMap.get("code")) : "";
						String message	= tempRespMap.containsKey("message") ? String.valueOf(tempRespMap.get("message")) : "";
						
						if(!"".equals(code))
							status = "S";
						
						respMap.put("message", message);
						respMap.put("code", code);
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				intgData.add(res);						// 5-apiResponse
				intgData.add(status);					// 6-apiStatus
				intgData.add(""+insertResult); 			// 7-txnCPayid 
				intgData.add(requestDto.getRgtn()); 	// 8-rgtn
				intgData.add(respMap.get("message") == null ? "" : respMap.get("message")); // 9-apiResMessage 
				intgData.add(""); 	// 10-transactionRefNumber 
				intgData.add(""); 	// 11-rate 
				intgData.add(""); 	// 12-commission 
								
				int updateResult = -1;
				
				try
				{
					updateResult = intgCntrl.updateCrossPayDetails(intgData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> transactionAuthorized(CrossPayIntegrationRequestDTO requestDto) 
	{
		String apiname = "TRANSACTION_AUTHORIZED", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails method of getExchangeRate : " + api.toString(),"CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),baseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),apiKey));
			reqPropertyMap.put("Origin", getPropVal(requestDto.getGroupId(),origin));

			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getTransactionReferenceNumber());		//transactionReferenceNumber	
			reqValueList.add(requestDto.getApproved());		//approved	
			reqValueList.add(requestDto.getDenied());		//denied	
						
			api.setReqValueList(reqValueList);
				
			api.setRequestBodyData();
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
				
			intgCntrl 			= new IntegrationsController();	
			ArrayList intgData	= new ArrayList();
			
			intgData.add(requestDto.getGroupId());		// 0-groupId
			intgData.add(requestDto.getUserId());		// 1-userId/createdBy 
			intgData.add(apiname); 						// 2-requestType 
			intgData.add(api.setRequestBodyData());		// 3-apiRequest 
			intgData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertCrossPayDetails(intgData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "CrossPayIntegration.java", apiname+logName, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap)
					{
						String code		= tempRespMap.containsKey("code") ? String.valueOf(tempRespMap.get("code")) : "";
						String message	= tempRespMap.containsKey("message") ? String.valueOf(tempRespMap.get("message")) : "";
						
						if("CP0000".equalsIgnoreCase(code))
							status = "S";
						
						respMap.put("message", message);
						respMap.put("code", code);
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				intgData.add(res);						// 5-apiResponse
				intgData.add(status);					// 6-apiStatus
				intgData.add(""+insertResult); 			// 7-txnCPayid 
				intgData.add(requestDto.getRgtn()); 	// 8-rgtn
				intgData.add(respMap.get("message") == null ? "" : respMap.get("message")); // 9-apiResMessage 
				intgData.add(""); 	// 10-transactionRefNumber 
				intgData.add(""); 	// 11-rate 
				intgData.add(""); 	// 12-commission 
								
				int updateResult = -1;
				
				try
				{
					updateResult = intgCntrl.updateCrossPayDetails(intgData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCrossPayDetails for api " + apiname , "CrossPayIntegration.java", apiname+logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "CrossPayIntegration.java", apiname+logName, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
}

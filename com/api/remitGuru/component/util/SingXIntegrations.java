package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.SingXIntegrationsController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.SingXAddSenderApiRequestDTO;
import com.api.remitGuru.webapi.entity.SingxApiRequestDTO;

public class SingXIntegrations 
{
	static String token = "token";
	static String readTimedOut = "readTimeOut";
	static String connectionTimedOut = "connectionTimeOut";
	static String basePath = "basePath";
	static String apiBaseUrl = "baseUrl";
	static String xApiKey = "xApiKey";
		
	private String getPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			IntegrationsController intCntrl = new IntegrationsController();
		
			HashMap<String,String> propMap = intCntrl.getApiPropDetails(groupId,"EXCHANGE_RATE");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails for getting propName :" + propName ,"SingXIntegrations.java", "SingXIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}
	
	public Map<String, String> checkExistingCustomer(SingxApiRequestDTO requestDto) 
	{
		String apiname = "CHECKEXISTINGCUSTOMER_"+requestDto.getSendCountry(), res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl	= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignout : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json, text/plain, */*");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("token", getPropVal(requestDto.getGroupId(),token));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<String>();

			if(null != requestDto.getDocumentType() && !"".equals(requestDto.getDocumentType()))
			{
				List<JSONObject> jsonReqObj = new ArrayList<JSONObject> (requestDto.getDocumentType().length); 
				  
				try
				{
					for (int i = 0; i < requestDto.getDocumentType().length; i++) 
					{
						JSONObject obj = new JSONObject();
						
						obj.put("documentType", requestDto.getDocumentType()[i]);
						obj.put(requestDto.getDocumentLabel()[i],requestDto.getDocumentNumber()[i]);
						    
						jsonReqObj.add(obj);
					}
					
					reqValueList.add(jsonReqObj.toString());	
					reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());	
				}
				catch(Throwable t)
				{
					Logger.log("Error while creating request for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				reqValueList.add(requestDto.getSendCountry() == null ? "" : requestDto.getSendCountry());	
				reqValueList.add(requestDto.getSenderId() == null ? "" : requestDto.getSenderId());	
				reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());	
			}
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")))
							status = "S";
						

						String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");
						
						if(!"".equals(errors))
							respMap.put("errors", errors);
						else
						{
							respMap.put("existingCustomer", (String)tempRespMap.get("existingCustomer") == null ? "" : (String)tempRespMap.get("existingCustomer"));
							respMap.put("customerId", (String)tempRespMap.get("customerId") == null ? "" : (String)tempRespMap.get("customerId"));
						}
						
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add((String)respMap.get("customerId") == null ? "" : (String)respMap.get("customerId"));	// 8-customerId 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
				singXData.add("");  //24-rgtn
				singXData.add("");  //25-transactionId
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}

	public Map<String, String> getExchangeRate(SingxApiRequestDTO requestDto) 
	{
		String apiname = "EXCHANGE_RATE", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),basePath)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+(getPropVal(requestDto.getGroupId(),token)));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getSendCurrency());		
			reqValueList.add(requestDto.getReceiverCurrency());		
			reqValueList.add(requestDto.getType());		
			reqValueList.add(requestDto.getAmount());		
			reqValueList.add(requestDto.getTxnFeeType());		
			reqValueList.add(requestDto.getProductType());		
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			if(!"PARTNERSBESTRATE".equalsIgnoreCase(requestDto.getRequestType()))
			{
				try
				{
					insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			
			if("PARTNERSBESTRATE".equalsIgnoreCase(requestDto.getRequestType()))
				insertResult = 1;
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						if(!"".equals((String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate")))
						{
							status = "S";
						
							respMap.put("corridorName", (String)tempRespMap.get("corridorName") == null ? "" : (String)tempRespMap.get("corridorName"));
							respMap.put("exchangeRate", (String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate"));
							respMap.put("singxFee", (String)tempRespMap.get("singxFee") == null ? "" : (String)tempRespMap.get("singxFee"));
							respMap.put("totalPayable", (String)tempRespMap.get("totalPayable") == null ? "" : (String)tempRespMap.get("totalPayable"));
							respMap.put("receiversingxFee", (String)tempRespMap.get("receiversingxFee") == null ? "" : (String)tempRespMap.get("receiversingxFee"));
							respMap.put("feeBourneBy", (String)tempRespMap.get("feeBourneBy") == null ? "" : (String)tempRespMap.get("feeBourneBy"));
							respMap.put("validUntil", (String)tempRespMap.get("validUntil") == null ? "" : (String)tempRespMap.get("validUntil"));
							respMap.put("quoteId", (String)tempRespMap.get("quoteId") == null ? "" : (String)tempRespMap.get("quoteId"));
							respMap.put("ceilingRate", (String)tempRespMap.get("ceilingRate") == null ? "" : (String)tempRespMap.get("ceilingRate"));
							respMap.put("exRateBeforeCeiling", (String)tempRespMap.get("exRateBeforeCeiling") == null ? "" : (String)tempRespMap.get("exRateBeforeCeiling"));
							respMap.put("deltaPercent", (String)tempRespMap.get("deltaPercent") == null ? "" : (String)tempRespMap.get("deltaPercent"));
							respMap.put("deltaFixed", (String)tempRespMap.get("deltaFixed") == null ? "" : (String)tempRespMap.get("deltaFixed"));
							respMap.put("baseRate", (String)tempRespMap.get("baseRate") == null ? "" : (String)tempRespMap.get("baseRate"));
							respMap.put("sendAmount", (String)tempRespMap.get("sendAmount") == null ? "" : (String)tempRespMap.get("sendAmount"));
							respMap.put("receiveAmount", (String)tempRespMap.get("receiveAmount") == null ? "" : (String)tempRespMap.get("receiveAmount"));
							respMap.put("totalReceiveAmount", (String)tempRespMap.get("totalReceiveAmount") == null ? "" : (String)tempRespMap.get("totalReceiveAmount"));
						}
						else
						{				
							String status1 = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
							
							if(!"200".equals(status1))
							{
								String errors = (String)tempRespMap.get("error") == null ? "" : (String)tempRespMap.get("error");
								
								if(!"".equals(errors))
									respMap.put("errors", errors);
							}
						}
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add((String)respMap.get("customerId") == null ? "" : (String)respMap.get("customerId"));				//8-customerId 
				singXData.add((String)respMap.get("corridorName") == null ? "" : (String)respMap.get("corridorName"));			//9-corridorName 
				singXData.add((String)respMap.get("exchangeRate") == null ? "" : (String)respMap.get("exchangeRate"));			//10-exchangeRate 
				singXData.add((String)respMap.get("singxFee") == null ? "" : (String)respMap.get("singxFee"));					//11-singxFee 
				singXData.add((String)respMap.get("totalPayable") == null ? "" : (String)respMap.get("totalPayable"));			//12-totalPayable 
				singXData.add((String)respMap.get("receiversingxFee") == null ? "" : (String)respMap.get("receiversingxFee"));	//13-receiversingxFee 
				singXData.add((String)respMap.get("feeBourneBy") == null ? "" : (String)respMap.get("feeBourneBy"));			//14-feeBourneBy 
				singXData.add((String)respMap.get("validUntil") == null ? "" : (String)respMap.get("validUntil"));				//15-validUntil 
				singXData.add((String)respMap.get("quoteId") == null ? "" : (String)respMap.get("quoteId"));					//16-quoteId 
				singXData.add((String)respMap.get("ceilingRate") == null ? "" : (String)respMap.get("ceilingRate"));			//17-ceilingRate 
				singXData.add((String)respMap.get("exRateBeforeCeiling") == null ? "" : (String)respMap.get("exRateBeforeCeiling"));	//18-exRateBeforeCeiling 
				singXData.add((String)respMap.get("deltaPercent") == null ? "" : (String)respMap.get("deltaPercent"));			//19-deltaPercent 
				singXData.add((String)respMap.get("deltaFixed") == null ? "" : (String)respMap.get("deltaFixed"));				//20-deltaFixed 
				singXData.add((String)respMap.get("baseRate") == null ? "" : (String)respMap.get("baseRate"));					//21-baseRate 
				singXData.add((String)respMap.get("sendAmount") == null ? "" : (String)respMap.get("sendAmount"));				//22-sendAmount 
				singXData.add((String)respMap.get("receiveAmount") == null ? "" : (String)respMap.get("receiveAmount"));		//23-receiveAmount 
								
				int updateResult = -1;
				
				if(!"PARTNERSBESTRATE".equalsIgnoreCase(requestDto.getRequestType()))
				{
					try
					{
						updateResult = singXIntgCntrl.updateSingXDetails(singXData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}

	public Map<String, String> addReceiver(SingxApiRequestDTO requestDto) 
	{
		String apiname = "ADD_RECEIVER", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
					
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),basePath)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+(getPropVal(requestDto.getGroupId(),token)));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			//truncate address into 36 characters
			String address = (requestDto.getAddress() == null ? "" : requestDto.getAddress()).replaceAll("\\s+", " ").trim();
			
			if(address.length() > 35)
			{
				address = (address.substring(0,35));
				requestDto.setAddress(address.replaceAll("\\s+", " ").trim());
			}
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getCountryId());		
			reqValueList.add(requestDto.getReceiverCurrency());		
			reqValueList.add(requestDto.getReceiverType());		
			reqValueList.add(requestDto.getEmail());		
			reqValueList.add(requestDto.getReceiverFirstName());		
			reqValueList.add(requestDto.getSenderRelationship());	
			reqValueList.add(requestDto.getReceiverLastName());	
			reqValueList.add(requestDto.getSenderId());	
			reqValueList.add(requestDto.getSenderIdOthers());	
			reqValueList.add(requestDto.getAccountNumber());	
			reqValueList.add(requestDto.getAddress());	
			reqValueList.add(requestDto.getIfsc());	
			reqValueList.add(requestDto.getReceiverId()+""+requestDto.getUserId());	
			reqValueList.add(requestDto.getAccountType());
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")))
						{
							status = "S";
						
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						}
						else
						{	
							String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");
							
							org.json.JSONArray arrJson = new org.json.JSONArray(errors);
								
							String error = "Receiver addition failed.";
							
							for(int i=0; i<arrJson.length(); i++)
							{
								error += (arrJson.getString(i) == null ? "" : arrJson.getString(i))+",";
							}
							
							if("".equals(error))
								error = "Receiver addition failed.";
							else if(error.endsWith(",")) 
								error = error.substring(0,error.length()-1);
							
							respMap.put("errors", error);
						}
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add(requestDto.getReceiverId());	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}

	public Map<String, String> createTransaction(SingxApiRequestDTO requestDto) 
	{
		String apiname = "CREATE_TRANSACTION", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),basePath)));
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
											
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+(getPropVal(requestDto.getGroupId(),token)));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getSenderId());		
			reqValueList.add(requestDto.getTransactionId());		
			reqValueList.add(requestDto.getReceiverId());		
			reqValueList.add(requestDto.getSendCurrency());		
			reqValueList.add(requestDto.getType());		
			reqValueList.add(requestDto.getReceiverCurrency());		
			reqValueList.add(requestDto.getAmount());		
			reqValueList.add(requestDto.getPurposeCode());		
			reqValueList.add(requestDto.getComments());	
			reqValueList.add(requestDto.getQuoteId());	
			reqValueList.add(requestDto.getTxnFeeType());
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")))
						{
							status = "S";
						
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
							respMap.put("id", (String)tempRespMap.get("id") == null ? "" : (String)tempRespMap.get("id"));
						}
						else if(!"".equals((String)tempRespMap.get("error") == null ? "" : (String)tempRespMap.get("error")))
						{
							String error = (String)tempRespMap.get("error") == null ? "" : (String)tempRespMap.get("error");
							respMap.put("errors", error);
						}
						else
						{	
							String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");
							
							org.json.JSONArray arrJson = new org.json.JSONArray(errors);
								
							String error = "Create transaction failed.";
							
							for(int i=0; i<arrJson.length(); i++)
							{
								error += (arrJson.getString(i) == null ? "" : arrJson.getString(i))+",";
							}
							
							if("".equals(error))
								error = "Create transaction failed.";
							else if(error.endsWith(",")) 
								error = error.substring(0,error.length()-1);
							
							respMap.put("errors", error);
						}
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add(requestDto.getSenderId());	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add(requestDto.getQuoteId());  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add(requestDto.getAmount());  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
				singXData.add(requestDto.getRgtn() == null ? "" : requestDto.getRgtn());  //24-rgtn
				singXData.add((String)respMap.get("id") == null ? "" : (String)respMap.get("id"));  //25-transactionId
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{	
				status = "F";
				respMap.put("status", status);
			}
			
			if("F".equalsIgnoreCase(status))
			{
				ArrayList<String> updTxnData = new ArrayList<String>();
				
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
				
				updTxnData.add(requestDto.getGroupId());//0 groupId
				updTxnData.add("301");//1 Status
				updTxnData.add("30101");//2 SubStatus
				updTxnData.add(requestDto.getRgtn());//3 rgtn
				try
				{
					int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}

	public Map<String, String> transactionHistory(SingxApiRequestDTO requestDto) 
	{
		String apiname = "TRANSACTION_HISTORY_BY_ID", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "", fableStatusCode = "";

		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			HashMap<String,String> propMap = new HashMap<>();
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),basePath),requestDto.getTransactionId()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+(getPropVal(requestDto.getGroupId(),token)));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
					
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getApiUrl());				// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						String content = ((String)tempRespMap.get("content") == null ? "" : (String)tempRespMap.get("content")).trim();
						
						if(!"".equals((String)tempRespMap.get("txnDate") == null ? "" : (String)tempRespMap.get("txnDate")))
						{
							status = "S";
						
							respMap.put("paymentStatus", (String)tempRespMap.get("paymentStatus") == null ? "" : (String)tempRespMap.get("paymentStatus"));
							respMap.put("txnStatus", (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status"));
							respMap.put("sendAmount", (String)tempRespMap.get("sendAmount") == null ? "" : (String)tempRespMap.get("sendAmount"));
							respMap.put("expiry", (String)tempRespMap.get("expiry") == null ? "" : (String)tempRespMap.get("expiry"));
							respMap.put("receiveAmount", (String)tempRespMap.get("receiveAmount") == null ? "" : (String)tempRespMap.get("receiveAmount"));
							respMap.put("exchangeRate", (String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate"));
							respMap.put("fee", (String)tempRespMap.get("fee") == null ? "" : (String)tempRespMap.get("fee"));
							respMap.put("totalPayable", (String)tempRespMap.get("totalPayable") == null ? "" : (String)tempRespMap.get("totalPayable"));
						}
						else
						{	
							String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");
							
							org.json.JSONArray arrJson = new org.json.JSONArray(errors);
								
							String error = "Get transaction history failed.";
							
							for(int i=0; i<arrJson.length(); i++)
							{
								error += (arrJson.getString(i) == null ? "" : arrJson.getString(i))+",";
							}
							
							if("".equals(error))
								error = "Get transaction history failed.";
							else if(error.endsWith(",")) 
								error = error.substring(0,error.length()-1);
							
							respMap.put("errors", error);
						}
					}
					
					respMap.put("status", status);
					
					if("S".equalsIgnoreCase(status))
					{
						String txnStatus = ((String)respMap.get("txnStatus") == null ? "" : (String)respMap.get("txnStatus")).replaceAll("\\s+","").toUpperCase().trim();
						
						if(txnStatus.indexOf("TRANSFERINITIATED") > -1)
							fableStatusCode = "101";
						else if("PROCESSINGPAYMENT/AMOUNTMATCHED".indexOf(txnStatus) > -1)
							fableStatusCode = "152";
						else if(txnStatus.indexOf("VALIDITYEXPIRED") > -1 || txnStatus.indexOf("CANCELLED") > -1) 
							fableStatusCode = "301";
						else if("FUNDSINTRANSIT/READYTOTRANSFER".indexOf(txnStatus) > -1)
							fableStatusCode = "202";
						else if("PAYMENTSUCCESSFUL/FUNDTRANSFERRED".indexOf(txnStatus) > -1)
							fableStatusCode = "203";
						else if("PAYMENTFAILED/UNABLETOCREDIT".indexOf(txnStatus) > -1)
							fableStatusCode = "307";
					}
					
					respMap.put("fableStatusCode", fableStatusCode);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add(requestDto.getSenderId());	//8-nickName 
				singXData.add("");  //9-corridorName  
				singXData.add((String)respMap.get("exchangeRate") == null ? "" : (String)respMap.get("exchangeRate"));  //10-exchangeRate 
				singXData.add((String)respMap.get("fee") == null ? "" : (String)respMap.get("fee"));  //11-singxFee 
				singXData.add((String)respMap.get("totalPayable") == null ? "" : (String)respMap.get("totalPayable"));  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy
				singXData.add((String)respMap.get("expiry") == null ? "" : (String)respMap.get("expiry"));  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add((String)respMap.get("sendAmount") == null ? "" : (String)respMap.get("sendAmount"));  //22-sendAmount 
				singXData.add((String)respMap.get("receiveAmount") == null ? "" : (String)respMap.get("receiveAmount"));  //23-receiveAmount 
				singXData.add(requestDto.getRgtn() == null ? "" : requestDto.getRgtn());  //24-rgtn
				singXData.add(requestDto.getTransactionId());  //25-transactionId
				singXData.add((String)respMap.get("txnStatus") == null ? "" : (String)respMap.get("txnStatus"));  //26-transactionStatus
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respMap : " + respMap, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> getCustomerdetails(SingxApiRequestDTO requestDto) 
	{
		String apiname = "CUSTOMERDETAILS", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		if("AU".equals(requestDto.getSendCountry()))
			apiname = "CUSTOMERDETAILS_AU";
			
		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
							
			try
			{
				propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl	= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignout : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
						
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("token", getPropVal(requestDto.getGroupId(),token));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();

			if("AU".equals(requestDto.getSendCountry()))
			{	
				reqValueList.add(requestDto.getFromDate());		
				reqValueList.add(requestDto.getToDate());	
				reqValueList.add(requestDto.getCustomerId());
			}
			else
			{
				reqValueList.add(requestDto.getSendCountry());
				reqValueList.add(requestDto.getFromDate());		
				reqValueList.add(requestDto.getToDate());	
				reqValueList.add(requestDto.getCustomerId());	
			}
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String idNumber = "", dob = "", address = "", firstName = "", middleName = "", lastName = "", postalCode = "", state = "", city = "", senderId = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					if(res.startsWith("["))
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(res.indexOf("firstName") > -1)
						{	
							status = "S";
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
								
								if("AU".equals(requestDto.getSendCountry()))
								{
									if(requestDto.getCustomerId().equalsIgnoreCase(String.valueOf((Object)jsonProductObject.get("customerId") == null ? "" : (Object)jsonProductObject.get("customerId")).trim()))
									{
										dob			= String.valueOf((Object)jsonProductObject.get("dob") == null ? "" : (Object)jsonProductObject.get("dob")).trim();
										address		= String.valueOf((Object)jsonProductObject.get("address") == null ? "" : (Object)jsonProductObject.get("address")).trim();									
										idNumber	= String.valueOf((Object)jsonProductObject.get("documents") == null ? "" : (Object)jsonProductObject.get("documents")).trim();
										firstName	= String.valueOf((Object)jsonProductObject.get("firstName") == null ? "" : (Object)jsonProductObject.get("firstName")).trim();
										middleName	= String.valueOf((Object)jsonProductObject.get("middleName") == null ? "" : (Object)jsonProductObject.get("middleName")).trim();
										lastName	= String.valueOf((Object)jsonProductObject.get("lastName") == null ? "" : (Object)jsonProductObject.get("lastName")).trim();
										senderId	= String.valueOf((Object)jsonProductObject.get("senderId") == null ? "" : (Object)jsonProductObject.get("senderId")).trim();
									}											
								}
								else
								{ 
									idNumber	= String.valueOf((Object)jsonProductObject.get("idNumber") == null ? "" : (Object)jsonProductObject.get("idNumber")).trim();
									dob			= String.valueOf((Object)jsonProductObject.get("dob") == null ? "" : (Object)jsonProductObject.get("dob")).trim();
									address		= String.valueOf((Object)jsonProductObject.get("address") == null ? "" : (Object)jsonProductObject.get("address")).trim();
									firstName	= String.valueOf((Object)jsonProductObject.get("firstName") == null ? "" : (Object)jsonProductObject.get("firstName")).trim();
									middleName	= String.valueOf((Object)jsonProductObject.get("middleName") == null ? "" : (Object)jsonProductObject.get("middleName")).trim();
									lastName	= String.valueOf((Object)jsonProductObject.get("lastName") == null ? "" : (Object)jsonProductObject.get("lastName")).trim();
									senderId	= String.valueOf((Object)jsonProductObject.get("senderId") == null ? "" : (Object)jsonProductObject.get("senderId")).trim();
								}
							}
						}
					}
					else
					{					
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap != null)
						{
							status = "F";							
							respMap.put("errors",String.valueOf((Object)tempRespMap.get("error") == null ? "" : (Object)tempRespMap.get("error")).trim());
						}
					}
					
					if(!"".equals(address))
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(address);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap != null)
						{						
							respMap.put("country",String.valueOf((Object)tempRespMap.get("country") == null ? "" : (Object)tempRespMap.get("country")).trim());
							
							String addressSx	= String.valueOf(tempRespMap.containsKey("address") ? (Object)tempRespMap.get("address") : "").trim();
							String streetName	= String.valueOf(tempRespMap.containsKey("streetName") ? (Object)tempRespMap.get("streetName") : "").trim();
							String buildingName = String.valueOf(tempRespMap.containsKey("buildingName") ? (Object)tempRespMap.get("buildingName") : "").trim();
							String unitNo = String.valueOf(tempRespMap.containsKey("unitNo") ? (Object)tempRespMap.get("unitNo") : "").trim();
							String blockNumber = String.valueOf(tempRespMap.containsKey("blockNumber") ? (Object)tempRespMap.get("blockNumber") : "").trim();
							postalCode = String.valueOf(tempRespMap.containsKey("postalCode") ? (Object)tempRespMap.get("postalCode") : "").trim();
							state = String.valueOf(tempRespMap.containsKey("state") ? (Object)tempRespMap.get("state") : "").trim();
														
							if("AU".equals(requestDto.getSendCountry()))
								city = String.valueOf(tempRespMap.containsKey("city") ? (Object)tempRespMap.get("city") : "").trim();
							else
								city = String.valueOf(tempRespMap.containsKey("district") ? (Object)tempRespMap.get("district") : "").trim();
														
							if("".equals(postalCode == null ? "" : postalCode) || "null".equalsIgnoreCase(postalCode == null ? "" : postalCode))
								postalCode = "";
							
							if("".equals(blockNumber == null ? "" : blockNumber) || "null".equalsIgnoreCase(blockNumber == null ? "" : blockNumber))
								blockNumber = "";
							
							if("".equals(unitNo == null ? "" : unitNo) || "null".equalsIgnoreCase(unitNo == null ? "" : unitNo))
								unitNo = "";
							
							if("".equals(buildingName == null ? "" : buildingName) || "null".equalsIgnoreCase(buildingName == null ? "" : buildingName))
								buildingName = "";
							
							if("".equals(streetName == null ? "" : streetName) || "null".equalsIgnoreCase(streetName == null ? "" : streetName))
								streetName = "";
							
							if("".equals(addressSx == null ? "" : addressSx) || "null".equalsIgnoreCase(addressSx == null ? "" : addressSx))
								addressSx = "";
							
							String addressS = ((!"".equals(addressSx == null ? "" : addressSx) ? (addressSx+", ") : "") + " " + (!"".equals(unitNo == null ? "" : unitNo) ? (unitNo+", ") : "") + " " + (!"".equals(blockNumber == null ? "" : blockNumber) ? (blockNumber+", ") : "") + " " + (!"".equals(streetName == null ? "" : streetName) ? (streetName+", ") : "") + " " + (!"".equals(buildingName == null ? "" : buildingName) ? buildingName : "")).replaceAll("\\s+", " ").trim();
							
							if(!"".equals(addressS) && addressS.endsWith(","))
								addressS = addressS.substring(0, addressS.length() - 1);
							
							respMap.put("address",addressS);
							
							if("".equals(state == null ? "" : state) || "null".equalsIgnoreCase(state == null ? "" : state))
								state = "NA";
							
							if("".equals(city == null ? "" : city) || "null".equalsIgnoreCase(city == null ? "" : city))
								city = "NA";
						}
					}
					
					respMap.put("status", status);
					respMap.put("idNumber", idNumber);
					respMap.put("dob", dob);
					respMap.put("firstName", firstName);
					respMap.put("middleName", middleName);
					respMap.put("lastName", lastName);
					respMap.put("postalCode", postalCode);
					respMap.put("state", state);
					respMap.put("city", city);
					respMap.put("senderId", senderId);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add(requestDto.getReceiverId());	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}

	public Map<String, String> cancelTransaction(SingxApiRequestDTO requestDto) 
	{
		String apiname = "SINGX_CANCEL_TRANSACTION", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			HashMap<String,String> propMap = new HashMap<>();
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),basePath),requestDto.getTransactionId()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+(getPropVal(requestDto.getGroupId(),token)));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);
										
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getApiUrl());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")))
							status = "S";
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add("");	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
				singXData.add(requestDto.getRgtn() == null ? "" : requestDto.getRgtn());  //24-rgtn
				singXData.add(requestDto.getTransactionId());  //25-transactionId
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> getAuthenticate(SingxApiRequestDTO requestDto)
	{
		String apiname = "SINGX_AUTHENTICATE", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		if("AU".equalsIgnoreCase(requestDto.getSendCountry()))
			apiname = "SINGX_AUTHENTICATE_AU";
		
		Map<String, String> respMap = new HashMap<>();
		Map<String, String> propMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl	= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignout : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json, text/plain, */*");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("token", getPropVal(requestDto.getGroupId(),token));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());	
			reqValueList.add(requestDto.getSendCountry() == null ? "" : requestDto.getSendCountry());
					
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
							
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")))
						{
							status = "S";
							respMap.put("token", (String)tempRespMap.get("token") == null ? "" : (String)tempRespMap.get("token"));
							respMap.put("senderId", (String)tempRespMap.get("senderId") == null ? "" : (String)tempRespMap.get("senderId"));
						}
						else
						{
							respMap.put("errors", "Token not generated.");
						}
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add("");	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
				singXData.add("");  //24-rgtn
				singXData.add("");  //25-transactionId
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> register(SingXAddSenderApiRequestDTO requestDto) 
	{
		String apiname = "SINGX_REGISTER", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", baseUrl = "";

		if("AU".equalsIgnoreCase(requestDto.getSource()))
			apiname = "SINGX_REGISTER_AU";
		
		Map<String, String> respMap = new HashMap<>();
		Map<String, String> propMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			try
			{
				propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl	= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
			}
			else
			{
				Logger.log( "Api  properties not found for register : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json, text/plain, */*");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("token", getPropVal(requestDto.getGroupId(),token));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<String>();
									
			if("AU".equalsIgnoreCase(requestDto.getSource()))
			{				
				reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());
				reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());
				reqValueList.add(requestDto.getSalutaion() == null ? "" : requestDto.getSalutaion());
				reqValueList.add(requestDto.getFirstName() == null ? "" : requestDto.getFirstName());
				reqValueList.add(requestDto.getMiddleName() == null ? "" : requestDto.getMiddleName());
				reqValueList.add(requestDto.getLastName() == null ? "" : requestDto.getLastName());
				reqValueList.add(requestDto.getDob() == null ? "" : requestDto.getDob());
				reqValueList.add(requestDto.getNationality() == null ? "" : requestDto.getNationality());
				reqValueList.add(requestDto.getResidenceType() == null ? "" : requestDto.getResidenceType());
				reqValueList.add(requestDto.getOccupation() == null ? "" : requestDto.getOccupation());
				reqValueList.add(requestDto.getOccupationOthers() == null ? "" : requestDto.getOccupationOthers());
				reqValueList.add(requestDto.getEmployer() == null ? "" : requestDto.getEmployer());
				reqValueList.add(requestDto.getEstimatedTxnamount() == null ? "" : requestDto.getEstimatedTxnamount());
				reqValueList.add(requestDto.getAnnualIncome() == null ? "" : requestDto.getAnnualIncome());
				reqValueList.add(requestDto.getPhoneCountryCode() == null ? "" : ("+"+requestDto.getPhoneCountryCode()));
				reqValueList.add(requestDto.getPhoneNumber() == null ? "" : requestDto.getPhoneNumber());
				reqValueList.add(requestDto.getAddress() == null ? "" : requestDto.getAddress());
				reqValueList.add(requestDto.getAddressLine1() == null ? "" : requestDto.getAddressLine1());
				reqValueList.add(requestDto.getAddressLine2() == null ? "" : requestDto.getAddressLine2());
				reqValueList.add(requestDto.getAddressLine3() == null ? "" : requestDto.getAddressLine3());
				reqValueList.add(requestDto.getAddressLine4() == null ? "" : requestDto.getAddressLine4());
				reqValueList.add(requestDto.getAddressLine5() == null ? "" : requestDto.getAddressLine5());
				reqValueList.add(requestDto.getCountry() == null ? "" : requestDto.getCountry());
				reqValueList.add(requestDto.getPostalCode() == null ? "" : requestDto.getPostalCode());
				reqValueList.add(requestDto.getCra() == null ? "" : requestDto.getCra());
				reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState());
				
				reqValueList.add(requestDto.getDocumenttype() == null ? "" : requestDto.getDocumenttype());
				reqValueList.add(requestDto.getDocumentnumber() == null ? "" : requestDto.getDocumentnumber());
				reqValueList.add(requestDto.getDateOfExpiry() == null ? "" : requestDto.getDateOfExpiry());
				reqValueList.add(requestDto.getMedicareNumber() == null ? "" : requestDto.getMedicareNumber());
			}
			else
			{
				reqValueList.add(requestDto.getSource() == null ? "" : requestDto.getSource());	
				reqValueList.add(requestDto.getEmail() == null ? "" : requestDto.getEmail());
				reqValueList.add(requestDto.getPhoneNumber() == null ? "" : requestDto.getPhoneNumber());
				reqValueList.add(requestDto.getPhoneCountryCode() == null ? "" : requestDto.getPhoneCountryCode());
				reqValueList.add(requestDto.getFirstName() == null ? "" : requestDto.getFirstName());
				reqValueList.add(requestDto.getMiddleName() == null ? "" : requestDto.getMiddleName());
				reqValueList.add(requestDto.getLastName() == null ? "" : requestDto.getLastName());
				reqValueList.add(requestDto.getOccupation() == null ? "" : requestDto.getOccupation());
				reqValueList.add(requestDto.getOccupationOthers() == null ? "" : requestDto.getOccupationOthers());
				reqValueList.add(requestDto.getResidentStatus() == null ? "" : requestDto.getResidentStatus());
				reqValueList.add(requestDto.getEmployerName() == null ? "" : requestDto.getEmployerName());
				reqValueList.add(requestDto.getUnitNo() == null ? "" : requestDto.getUnitNo());
				reqValueList.add(requestDto.getBlockNo() == null ? "" : requestDto.getBlockNo());
				reqValueList.add(requestDto.getStreetName() == null ? "" : requestDto.getStreetName());
				reqValueList.add(requestDto.getBuildingName() == null ? "" : requestDto.getBuildingName());
				reqValueList.add(requestDto.getCity() == null ? "" : requestDto.getCity());
				reqValueList.add(requestDto.getState() == null ? "" : requestDto.getState());
				reqValueList.add(requestDto.getPostalCode() == null ? "" : requestDto.getPostalCode());
				reqValueList.add(requestDto.getDob() == null ? "" : requestDto.getDob());
			}
					
			api.setReqValueList(reqValueList);
				
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();

			if("AU".equalsIgnoreCase(requestDto.getSource()) && "".equals(requestDto.getMedicareNumber() == null ? "" : requestDto.getMedicareNumber()))
			{			
				try
				{
					org.json.JSONObject jsonObject = new org.json.JSONObject(api.getRequestBody() == null ? "" : api.getRequestBody());
					
					JSONArray jsonarr = (JSONArray) jsonObject.get("documents");
					
					jsonarr.remove(1);
					
					if(null != jsonObject)
						api.setRequestBody(jsonObject.toString().trim());					
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling removing request data for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
							
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")))
						{
							status = "S";
							respMap.put("customerId", (String)tempRespMap.get("customerId") == null ? "" : (String)tempRespMap.get("customerId"));
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
							respMap.put("status", (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status"));
							
							if("AU".equalsIgnoreCase(requestDto.getSource()) && "".equals(respMap.get("customerId") == null ? "" : respMap.get("customerId")))
								respMap.put("customerId",(requestDto.getEmail() == null ? "" : requestDto.getEmail()));
						}
						else
						{
							status = "F";
							String errMsg = tempRespMap.containsKey("error") ? (String)tempRespMap.get("error") : "";
							
							if("".equals(errMsg == null ? "" : errMsg))
								errMsg = tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "";
								
							respMap.put("message",errMsg.trim());
						}
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add("");	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
				singXData.add("");  //24-rgtn
				singXData.add("");  //25-transactionId
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> generateOtp(SingxApiRequestDTO requestDto) 
	{
		String apiname = "SINGX_GENERATE_OTP", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		if("AU".equals(requestDto.getSendCountry()))
			apiname = "SINGX_GENERATE_OTP_"+requestDto.getSendCountry();
		
		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			if("AU".equals(requestDto.getSendCountry()))
				api.setReqMethod("GET");
			else
				api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl	= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignout : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			// set path parameters to API URL, example
			if("AU".equals(requestDto.getSendCountry()))
				api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl,requestDto.getCustomerId()));
			else
				api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json, text/plain, */*");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("token", getPropVal(requestDto.getGroupId(),token));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<String>();

			if(!"AU".equals(requestDto.getSendCountry()))		
			{
				reqValueList.add(requestDto.getSendCountry() == null ? "" : requestDto.getSendCountry());
				reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());
			}
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			
			if("AU".equals(requestDto.getSendCountry()))
				singXData.add(api.getApiUrl());			// 3-apiRequest 
			else
				singXData.add(api.getRequestBody());		// 3-apiRequest 
			
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")) || "200".equalsIgnoreCase((String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status")))
						{
							status = "S";
							respMap.put("message", ((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")));
						}						
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add("");	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
				singXData.add("");  //24-rgtn
				singXData.add("");  //25-transactionId
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}

	public Map<String, String> verifyOtp(SingxApiRequestDTO requestDto) 
	{
		String apiname = "SINGX_VERIFY_OTP", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		if("AU".equals(requestDto.getSendCountry()))
			apiname = "SINGX_VERIFY_OTP_"+requestDto.getSendCountry();
		
		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl	= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignout : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
				
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json, text/plain, */*");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("token", getPropVal(requestDto.getGroupId(),token));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<String>();

			if(!"AU".equals(requestDto.getSendCountry()))		
			{
				reqValueList.add(requestDto.getSendCountry() == null ? "" : requestDto.getSendCountry());
			}
			
			reqValueList.add(requestDto.getCustomerId() == null ? "" : requestDto.getCustomerId());
			reqValueList.add(requestDto.getOtp() == null ? "" : requestDto.getOtp());
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getRequestBody());		// 3-apiRequest 
			
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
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
						respMap.put("message", ((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")));
						
						if("true".equalsIgnoreCase((String)tempRespMap.get("success") == null ? "" : (String)tempRespMap.get("success")) || "OTP verified".equalsIgnoreCase((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")))
						{
							status = "S";
							
							if(tempRespMap.containsKey("senderid"))
								respMap.put("senderid",((String)tempRespMap.get("senderid") == null ? "" : (String)tempRespMap.get("senderid")));
						}
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add("");	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
				singXData.add("");  //24-rgtn
				singXData.add("");  //25-transactionId
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}
	
	public Map<String, Object> transactionHistoryByDate(SingxApiRequestDTO requestDto) 
	{
		String apiname = "TRANSACTION_HISTORY", res = "", status = "F", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<String, Object>();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			HashMap<String,String> propMap = new HashMap<>();
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss:SSS");
			Date currentdate1	= new Date();
			String currentDate	= sdf.format(currentdate1);
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),basePath),currentDate));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+(getPropVal(requestDto.getGroupId(),token)));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
					
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			int insertResult = 1;
						
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
				status = "S";
			else
				status = "F";
		}
		else
		{
			status = "F";
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		respMap.put("status", status);
		respMap.put("res", res);
		
		Logger.log("respMap : " + respMap, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
		
		return respMap;	
	}

	public Map<String, String> getCustomerStatus(SingxApiRequestDTO requestDto) 
	{
		String apiname = "CUSTOMER_STATUS", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "";

		if("AU".equals(requestDto.getSendCountry()))
			apiname = "CUSTOMER_STATUS_AU";
			
		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			if("AU".equals(requestDto.getSendCountry()))
				api.setReqMethod("GET");
			else
				api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<>();
							
			try
			{
				propMap = intCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl	= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignout : " + api.toString() ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			// set path parameters to API URL, example
			
			if("AU".equals(requestDto.getSendCountry()))
				api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl,requestDto.getCustomerId()));
			else
				api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
						
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("token", getPropVal(requestDto.getGroupId(),token));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
			
			api.setReqPropertyMap(reqPropertyMap);
						
			ArrayList<String> reqValueList = new ArrayList<String>();

			if(!"AU".equals(requestDto.getSendCountry()))
			{		
				reqValueList.add(requestDto.getSendCountry());	
				reqValueList.add(requestDto.getCustomerId());
			}
			
			api.setReqValueList(reqValueList);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			
			if("AU".equals(requestDto.getSendCountry()))
				singXData.add(api.getApiUrl());			// 3-apiRequest 
			else
				singXData.add(api.getRequestBody());		// 3-apiRequest 
			
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String onboardedStatus = "";
			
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
						if("200".equalsIgnoreCase(String.valueOf((Object)tempRespMap.get("success") == null ? "" : (Object)tempRespMap.get("success")).trim()) || "true".equalsIgnoreCase(String.valueOf((Object)tempRespMap.get("success") == null ? "" : (Object)tempRespMap.get("success")).trim()))
						{
							status = "S";
							onboardedStatus = String.valueOf((Object)tempRespMap.get("status") == null ? "" : (Object)tempRespMap.get("status")).trim();
						}
						else
						{
							respMap.put("message",String.valueOf((Object)tempRespMap.get("message") == null ? "" : (Object)tempRespMap.get("message")).trim());
						}
					}
					
					respMap.put("status", status);					
					respMap.put("onboardedStatus",onboardedStatus);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add("");	//8-nickName 
				singXData.add("");  //9-corridorName 
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy 
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;	
	}

	public Map<String, String> downloadPdf(SingxApiRequestDTO requestDto) 
	{
		String apiname = "DOWNLOAD_PDF", res = "", status = "F", baseUrl = "", readTimeOut = "", connectionTimeOut = "", fableStatusCode = "";

		Map<String, String> respMap = new HashMap<>();
		
		SingXIntegrationsController singXIntgCntrl = new SingXIntegrationsController();
		IntegrationsController intCntrl = new IntegrationsController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			HashMap<String,String> propMap = new HashMap<>();
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),basePath),requestDto.getTransactionId()));
			
			String rootPath = EnvProperties.getValue("KYCDOCPATH");
			String fileNameS = requestDto.getTransactionId()+"_receipt.pdf";
			
			rootPath = rootPath+fileNameS;
			api.setKeyStorePath(rootPath.trim());
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer "+(getPropVal(requestDto.getGroupId(),token)));
			reqPropertyMap.put("X-API-Key", getPropVal(requestDto.getGroupId(),xApiKey));
					
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				
			ArrayList singXData	= new ArrayList();
			
			singXData.add(requestDto.getGroupId());		// 0-groupId
			singXData.add(requestDto.getUserId());		// 1-userId/createdBy 
			singXData.add(apiname); 					// 2-requestType 
			singXData.add(api.getApiUrl());				// 3-apiRequest 
			singXData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = singXIntgCntrl.insertSingXDetails(singXData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSingXDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					if("Success".equalsIgnoreCase(res))
						status = "S";
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
					
				respMap.put("status", status);
				respMap.put("filePath", rootPath.trim());
				
				singXData.add(res);				// 5-viaResponse
				singXData.add(status);			// 6-viaApiStatus/api response
				singXData.add(""+insertResult);	// 7-txnViaId 
				singXData.add("");	//8-nickName 
				singXData.add("");  //9-corridorName  
				singXData.add("");  //10-exchangeRate 
				singXData.add("");  //11-singxFee 
				singXData.add("");  //12-totalPayable 
				singXData.add("");  //13-receiversingxFee 
				singXData.add("");  //14-feeBourneBy
				singXData.add("");  //15-validUntil 
				singXData.add("");  //16-quoteId 
				singXData.add("");  //17-ceilingRate 
				singXData.add("");  //18-exRateBeforeCeiling
				singXData.add("");  //19-deltaPercent 
				singXData.add("");  //20-deltaFixed 
				singXData.add("");  //21-baseRate 
				singXData.add("");  //22-sendAmount 
				singXData.add("");  //23-receiveAmount 
				singXData.add(requestDto.getRgtn() == null ? "" : requestDto.getRgtn());  //24-rgtn
				singXData.add(requestDto.getTransactionId());  //25-transactionId
				singXData.add("");  //26-transactionStatus
								
				int updateResult = -1;
				
				try
				{
					updateResult = singXIntgCntrl.updateSingXDetails(singXData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "SingXIntegrations.java", "SingXIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		Logger.log("respMap : " + respMap, "SingXIntegrations.java", "SingXIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
		
		return respMap;	
	}
}

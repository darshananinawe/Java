package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.web.controller.HelloPaisaIntegrationController;

public class HelloPaisaIntegration 
{
	static String propApiName ="HELLOPAISA_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	HelloPaisaIntegrationController mgCnt =new HelloPaisaIntegrationController();
	
	public HashMap<String, String> helloPaisaGetRate(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "HELLO_PAISA_GET_RATES";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String res 					= "";
		String apiResponseCode		= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegration.java","helloPaisaGetRate", t, Logger.CRITICAL, api.getGroupId());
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
				Logger.log("helloPaisaGetRate  Api  properties not found  for userId  :", "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(groupId);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("helloPaisaGetRate getURl() :" + api.getApiUrl()+":", "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.CONF,groupId);
			
			Logger.log("helloPaisaGetRate- getRequestBody() :" + api.getRequestBody()+":", "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(api.getRequestBody());	//2
			exrateData.add(status);					//3
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //4
			exrateData.add(api.getReqMethod());//5		
			exrateData.add(api.getApiUrl());//6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHelloPaisaGetRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertHelloPaisaGetRate- Error in calling inserthelloPaisaGetRate()", "HelloPaisaIntegration.java", "helloPaisaGetRate", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaGetRate- "+userId+",insertResult:"+insertResult, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("helloPaisaGetRate- Daemon is stopped : " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	
					}
					catch(Throwable t)
					{
						Logger.log("helloPaisaRateResponse- Error in read Error Response", "HelloPaisaIntegration.java", "helloPaisaGetRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log("helloPaisaRate parsedResponse : " + resultHM , "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);	
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					apiResponseCode = resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					
					if ("200".equalsIgnoreCase(apiResponseCode))
					{
						//Success Response
						status ="S";
						String receivingCurrency="";
						Double fxRate=0.0;
						
						String DcmResponse = resultHM.get("DcmResponse") == null ? "" : resultHM.get("DcmResponse");
						if(null != DcmResponse && !"".equals(DcmResponse))
						{
							try 
							{
								JSONArray ary = new JSONArray(DcmResponse);
								for (int i = 0; i < ary.length(); i++) 
								{
									JSONObject jsonobject = ary.getJSONObject(i);
									
									receivingCurrency 	= jsonobject.getString("Currency") == null ? "0": jsonobject.getString("Currency");
									fxRate				= jsonobject.getDouble("Rate");
									
									respResult.put(receivingCurrency, ""+fxRate);
								}
							} 
							catch (JSONException t) 
							{
								Logger.log("Error while calling parse ", "HelloPaisaIntegration.java", "helloPaisaGetRate", t, Logger.CRITICAL, groupId);
							}
						}
					}
					else
					{
						status ="F";
					}
					respResult.put("apiResponseCode", apiResponseCode);
					respResult.put("apiStatus", status);
				}
				else
				{
					Logger.log("helloPaisaGetRate API Response Blank: " + res, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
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
					exrateData.add(apiResponseCode);	//5
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//6
					
					try
					{
						updateResult = mgCnt.updateHelloPaisaGetRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatehelloPaisaGetRate- Error while calling updatehelloPaisaGetRate exrateData : " + exrateData, "HelloPaisaIntegration.java", "helloPaisaGetRate", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("helloPaisaGetRate Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
		}	
		
		Logger.log("helloPaisaGetRate Integration final feeResponse : " + respResult, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> helloPaisaCreateAndConfirmQuote(ArrayList <String> exData,String apiType) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "HELLO_PAISA_CREATE_CONFIRM_QUOTE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String txnRefNum			= exData.get(3) == null ? "" : exData.get(3);
		String recvModeCode			= exData.get(4) == null ? "" : exData.get(4);
		String sendCountry			= exData.get(5) == null ? "" : exData.get(5);
		String sendCurrency			= exData.get(6) == null ? "" : exData.get(6);
		String recvCountryCode		= exData.get(7) == null ? "" : exData.get(7);
		String recvCurrencyCode		= exData.get(8) == null ? "" : exData.get(8);
		String recvAmount			= exData.get(9) == null ? "" : exData.get(9);
		String recvNickName			= exData.get(10) == null ? "" : exData.get(10);
		String senderNationality	= exData.get(11) == null ? "" : exData.get(11);
		String sourceOfFund			= exData.get(12) == null ? "" : exData.get(12);
		String recvFirstName		= exData.get(13) == null ? "" : exData.get(13);
		String recvLastName			= exData.get(14) == null ? "" : exData.get(14); 
		String recvMobile			= exData.get(15) == null ? "" : exData.get(15); 
		String recvAccountNumber	= exData.get(16) == null ? "" : exData.get(16);
		String recvBranchCode		= exData.get(17) == null ? "" : exData.get(17);
		String recvBranchName		= exData.get(18) == null ? "" : exData.get(18);
		String recvState			= exData.get(19) == null ? "" : exData.get(19);
		String recvCity				= exData.get(20) == null ? "" : exData.get(20);
		String senderFirstName		= exData.get(21) == null ? "" : exData.get(21);
		String senderLastName		= exData.get(22) == null ? "" : exData.get(22);
		String senderMobile			= exData.get(23) == null ? "" : exData.get(23);
		String SenderAddress		= exData.get(24) == null ? "" : exData.get(24);
		String senderNationalityCountryISOCode	= exData.get(25) == null ? "" : exData.get(25);
		String senderAddressCountryName			= exData.get(26) == null ? "" : exData.get(26);
		String senderCountryIsoCode				= exData.get(27) == null ? "" : exData.get(27);
		String senderCity				= exData.get(28) == null ? "" : exData.get(28);
		String senderAddressZIP			= exData.get(29) == null ? "" : exData.get(29);
		String senderGender				= exData.get(30) == null ? "" : exData.get(30);
		String senderProvinceState		= exData.get(31) == null ? "" : exData.get(31);
		String senderIdNumber			= exData.get(32) == null ? "" : exData.get(32);
		String senderDateOfBirth		= exData.get(33) == null ? "" : exData.get(33);
		String senderIdExpiryDate		= exData.get(34) == null ? "" : exData.get(34);
		String senderIdIssueDate		= exData.get(35) == null ? "" : exData.get(35);
		String helloPaisaBranchName		= exData.get(36) == null ? "" : exData.get(36);
		String helloPaisaAccountTtile	= exData.get(37) == null ? "" : exData.get(37);
		String helloPaisaRoutingCode	= exData.get(38) == null ? "" : exData.get(38);
		String helloPaisaBankRoute		= exData.get(39) == null ? "" : exData.get(39);
		String txnPurpose				= exData.get(40) == null ? "" : exData.get(40);
		String recvCountryISOCode		= exData.get(41) == null ? "" : exData.get(41);
		String recvCountryName			= exData.get(42) == null ? "" : exData.get(42);
		String senderState				= exData.get(43) == null ? "" : exData.get(43);
		String payoutType				= exData.get(44) == null ? "" : exData.get(44);
		String recvEmailId				= exData.get(45) == null ? "" : exData.get(45);
		String res 						= "";
		String apiResponseCode			= "";
		String senderIdType				= "";
		String senderStreetNo			= "";
		String senderBuildingNo			= "";
		String customerIDType			= "";
		String defaultRecvMobileNumber	= "";
	
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="",helloPaisaUserId="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegration.java","helloPaisaIntegration"+apiType, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
				helloPaisaRoutingCode	= propMap.get("RoutingCode") == null ? "" : propMap.get("RoutingCode");
				senderIdIssueDate		= propMap.get("senderIdIssueDate") == null ? senderDateOfBirth : propMap.get("senderIdIssueDate");
				customerIDType			= propMap.get("customerIDType") == null ? "53" : propMap.get("customerIDType");
				senderIdType			= propMap.get("senderIdType") == null ? "2" : propMap.get("senderIdType");
				senderStreetNo			= propMap.get("senderStreetNo") == null ? "00" : propMap.get("senderStreetNo");
				senderBuildingNo		= propMap.get("senderBuildingNo") == null ? "00" : propMap.get("senderBuildingNo");
				defaultRecvMobileNumber	= propMap.get(recvCountryCode+"_RECV_MOBILE_NO") == null ? "00" : propMap.get(recvCountryCode+"_RECV_MOBILE_NO");
			}
			else
			{
				Logger.log("helloPaisaCreateQuote  Api  properties not found  for userId  :", "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//check and modify Address
			if (null != SenderAddress && !"".equalsIgnoreCase(SenderAddress))
			{
				SenderAddress=SenderAddress.replaceAll("[^a-zA-Z0-9-,. ]", "");
				
				if (SenderAddress.length()>35)
				{
					SenderAddress=SenderAddress.substring(0,34).trim();
				}
			}
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(payoutType);		//0
			reqValueList.add(apiType);			//1
			reqValueList.add(txnRefNum);
			reqValueList.add(recvCurrencyCode);
			reqValueList.add(recvAmount);
			reqValueList.add(txnPurpose);
			reqValueList.add(recvFirstName);	//6
			reqValueList.add(recvLastName);
			if ("DC".equalsIgnoreCase(recvModeCode) && "".equalsIgnoreCase(recvMobile))
			{
				reqValueList.add(defaultRecvMobileNumber);
			}
			else
			{
				reqValueList.add(recvMobile);
			}
			reqValueList.add(recvAccountNumber);
			reqValueList.add(recvBranchCode);	//10
			reqValueList.add(helloPaisaBranchName);	
			reqValueList.add(recvCountryISOCode);//12
			reqValueList.add(recvCountryName);
			reqValueList.add(senderFirstName);
			reqValueList.add(senderLastName);
			reqValueList.add(senderMobile);
			reqValueList.add(SenderAddress);
			reqValueList.add(SenderAddress);
			reqValueList.add(sendCountry);
			reqValueList.add(senderCity);//20
			reqValueList.add(senderNationalityCountryISOCode);
			reqValueList.add(senderAddressCountryName);
			reqValueList.add(sendCurrency);
			reqValueList.add(senderCountryIsoCode);
			reqValueList.add(senderCity);//25
			reqValueList.add(senderState);
			reqValueList.add(senderAddressZIP);
			reqValueList.add(senderGender);
			reqValueList.add(senderState);
			reqValueList.add(senderStreetNo);//StreetNo 30
			reqValueList.add(senderBuildingNo);//BuildingNo
			reqValueList.add(senderIdNumber);
			reqValueList.add(senderDateOfBirth);
			reqValueList.add(senderNationality);
			reqValueList.add(senderIdExpiryDate);//35
			reqValueList.add(senderIdIssueDate);	//issue date required -- Need to discuss
			reqValueList.add(senderCountryIsoCode);
			reqValueList.add(customerIDType);//customerIDType
			reqValueList.add(senderCity);
			reqValueList.add(sendCountry);//40
			reqValueList.add(sendCountry);
			reqValueList.add(senderIdType); //Need to discuss
			reqValueList.add(recvCountryCode);
			reqValueList.add(recvBranchCode);
			reqValueList.add(helloPaisaBranchName);//45
			reqValueList.add(helloPaisaAccountTtile);
			reqValueList.add(helloPaisaBankRoute);
			reqValueList.add(helloPaisaRoutingCode);
			reqValueList.add(helloPaisaUserId);//49
			reqValueList.add(recvEmailId);//50
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("helloPaisaCreateQuote getURl() :" + api.getApiUrl()+":", "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.CONF,groupId);
			
			Logger.log("helloPaisaCreateQuote- getRequestBody() :" + api.getRequestBody()+":", "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(apiType);				//2
			exrateData.add(rgtn);					//3
			exrateData.add(txnRefNum);				//4
			exrateData.add(recvNickName);			//5
			exrateData.add(recvCountryCode);		//6
			exrateData.add(recvCurrencyCode);		//7
			exrateData.add(recvModeCode);			//8
			exrateData.add(api.getRequestBody());	//9
			exrateData.add(status);					//10
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //011	
			exrateData.add(api.getReqMethod());//12	
			exrateData.add(api.getApiUrl());//13
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHelloPaisaCreateQuote(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("inserthelloPaisaCreateQuote- Error in calling inserthelloPaisaCreateQuote()", "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("inserthelloPaisaCreateQuote- "+userId+",insertResult:"+insertResult, "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("helloPaisaCreateQuote- Daemon is stopped : " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);	
				}
				
				String responseMessage="",payoutPartnerRef="",dCode="",payOutPartnerRefName="",payInPartnerRef="",dcmTransactionFee="",rate="";

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					HashMap<String, String> resultDcmResponseHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	
					}
					catch(Throwable t)
					{
						Logger.log("helloPaisaRateResponse- Error in read Error Response", "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, t, Logger.CRITICAL, groupId);
					}
					Logger.log("helloPaisaRate parsedResponse : " + resultHM , "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);	
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					
					
					if (resultHM != null && resultHM.size()>0)
					{
						String DcmResponse = resultHM.get("DcmResponse") == null ? "" : resultHM.get("DcmResponse");
						
						if (DcmResponse !=null && !"".equalsIgnoreCase(DcmResponse))
						{
							ArrayList<String> parseDcmResponse = new ArrayList<String>();
							parseDcmResponse.add(DcmResponse);
							
							try
							{
								resultDcmResponseHM = trjsonp.readJSONRequestData(parseDcmResponse);	
							}
							catch(Throwable t)
							{
								Logger.log("helloPaisaRateResponse- Error in read Error Response", "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, t, Logger.CRITICAL, groupId);
							}
							Logger.log("helloPaisaRate parsedResponse : " + resultDcmResponseHM , "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);	
						}
					}
					
					apiResponseCode 	= resultDcmResponseHM.get("responseCode") == null ? "" : resultDcmResponseHM.get("responseCode");
					responseMessage 	= resultDcmResponseHM.get("responseMessage") == null ? "" : resultDcmResponseHM.get("responseMessage");
					payoutPartnerRef 	= resultDcmResponseHM.get("payoutPartnerRef") == null ? "" : resultDcmResponseHM.get("payoutPartnerRef");
					dCode 				= resultDcmResponseHM.get("DCode") == null ? "" : resultDcmResponseHM.get("DCode");
					payOutPartnerRefName= resultDcmResponseHM.get("payOutPartnerRefName") == null ? "" : resultDcmResponseHM.get("payOutPartnerRefName");
					payInPartnerRef 	= resultDcmResponseHM.get("payInPartnerRef") == null ? "" : resultDcmResponseHM.get("payInPartnerRef");
					dcmTransactionFee	= resultDcmResponseHM.get("DcmTransactionFee") == null ? "" : resultDcmResponseHM.get("DcmTransactionFee");
					rate 				= resultDcmResponseHM.get("Rate") == null ? "" : resultDcmResponseHM.get("Rate");
					
					if ("GetQuote".equalsIgnoreCase(apiType))
					{
						String getQuoteSuccessResCodes = EnvProperties.getPropertyValue("HELLOPAISA_GETQUOTE_SUCCESS_CODES") == null ? "" : EnvProperties.getPropertyValue("HELLOPAISA_GETQUOTE_SUCCESS_CODES"); 
						if(getQuoteSuccessResCodes.indexOf(","+apiResponseCode+",") > -1)
						{
							status ="S";
						}
					}
					else if ("ConfirmQuote".equalsIgnoreCase(apiType))
					{
						String confirmQuoteSuccessResCodes = EnvProperties.getPropertyValue("HELLOPAISA_CONFIRMQUOTE_SUCCESS_CODES") == null ? "" : EnvProperties.getPropertyValue("HELLOPAISA_CONFIRMQUOTE_SUCCESS_CODES"); 

						if(confirmQuoteSuccessResCodes.indexOf(","+apiResponseCode+",") > -1)
						{
							status ="S";
						}
					}
					respResult.put("responseCode", apiResponseCode);
					respResult.put("apiStatus", status);
					respResult.put("responseMessage", responseMessage);
					respResult.put("payoutPartnerRef", payoutPartnerRef);
					respResult.put("dCode", dCode);
					respResult.put("payOutPartnerRefName", payOutPartnerRefName);
					respResult.put("payInPartnerRef", payInPartnerRef);
					respResult.put("dcmTransactionFee", dcmTransactionFee);
					respResult.put("rate", rate);
				}
				else
				{
					Logger.log("helloPaisaCreateQuote API Response Blank: " + res, "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(apiType);   			//2
					exrateData.add(""+insertResult);	//3
					exrateData.add(res);				//4
					exrateData.add(status);				//5
					exrateData.add(apiResponseCode);	//6
					exrateData.add(responseMessage);	//7
					exrateData.add(payoutPartnerRef);	//8
					exrateData.add(dCode);				//9
					exrateData.add(payOutPartnerRefName);//10
					exrateData.add(payInPartnerRef);	//11
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//12
					
					try
					{
						updateResult = mgCnt.updateHelloPaisaCreateQuote(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateHelloPaisaCreateQuote- Error while calling updatehelloPaisaCreateQuote exrateData : " + exrateData, "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("helloPaisaCreateQuote Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);
		}	
		
		Logger.log("helloPaisaCreateQuote Integration final feeResponse : " + respResult, "HelloPaisaIntegration.java", "helloPaisaIntegration"+apiType, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> helloPaisaTransactionStatus(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "HELLO_PAISA_TRANSACTION_STATUS";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String txnRefNum			= exData.get(3) == null ? "" : exData.get(3);
		String dCode				= exData.get(4) == null ? "" : exData.get(4);
		String helloPaisaBankRoute	= exData.get(5) == null ? "" : exData.get(5);
		String helloPaisaRoutingCode= exData.get(6) == null ? "" : exData.get(6);
		String res 						= "";
		String apiResponseCode			= "";
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "", username="", password="",helloPaisaUserId="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegration.java","helloPaisaTransactionStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				helloPaisaUserId		= propMap.get("userId") == null ? "" : propMap.get("userId");
				helloPaisaRoutingCode	= propMap.get("RoutingCode") == null ? "" : propMap.get("RoutingCode");
			}
			else
			{
				Logger.log("helloPaisaTransactionStatus  Api  properties not found  for userId  :", "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(txnRefNum);				//0
			reqValueList.add(dCode);					//1
			reqValueList.add(helloPaisaBankRoute);		//2
			reqValueList.add(helloPaisaRoutingCode);	//3
			reqValueList.add(helloPaisaUserId);					//4
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("helloPaisaTransactionStatus getURl() :" + api.getApiUrl()+":", "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.CONF,groupId);
			
			Logger.log("helloPaisaTransactionStatus- getRequestBody() :" + api.getRequestBody()+":", "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(rgtn);					//2
			exrateData.add(txnRefNum);				//3
			exrateData.add(dCode);					//4
			exrateData.add(helloPaisaBankRoute);	//5
			exrateData.add(helloPaisaRoutingCode);	//6
			exrateData.add(api.getRequestBody());	//7
			exrateData.add(status);					//8
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9	
			exrateData.add(api.getReqMethod());//10
			exrateData.add(api.getApiUrl());//11
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHelloPaisaTransactionStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("inserthelloPaisaTransactionStatus- Error in calling inserthelloPaisaTransactionStatus()", "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("inserthelloPaisaTransactionStatus for the  rgtn: "+rgtn+",insertResult:"+insertResult, "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("helloPaisaTransactionStatus- Daemon is stopped : " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);	
				}
				
				String responseMessage="",payoutPartnerRef="",dCode1="",payOutPartnerRefName="",payInPartnerRef="",rate="",dcmTransactionFee="";

				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					HashMap<String, String> resultDcmResponseHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	
					}
					catch(Throwable t)
					{
						Logger.log("helloPaisaTransactionStatusResponse- Error in read Error Response", "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", t, Logger.CRITICAL, groupId);
					}
					Logger.log("helloPaisaTransactionStatus parsedResponse : " + resultHM , "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);	
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					
					if (resultHM != null && resultHM.size()>0)
					{
						String DcmResponse = resultHM.get("DcmResponse") == null ? "" : resultHM.get("DcmResponse");
						
						if (DcmResponse !=null && !"".equalsIgnoreCase(DcmResponse))
						{
							ArrayList<String> parseDcmResponse = new ArrayList<String>();
							parseDcmResponse.add(DcmResponse);
							
							try
							{
								resultDcmResponseHM = trjsonp.readJSONRequestData(parseDcmResponse);	
							}
							catch(Throwable t)
							{
								Logger.log("helloPaisaTransactionStatusResponse- Error in read Error Response", "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", t, Logger.CRITICAL, groupId);
							}
							Logger.log("helloPaisaTransactionStatus parsedResponse (Inner Block): " + resultDcmResponseHM , "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);	
						}
					}
					
					apiResponseCode 	= resultDcmResponseHM.get("responseCode") == null ? "" : resultDcmResponseHM.get("responseCode");
					responseMessage 	= resultDcmResponseHM.get("responseMessage") == null ? "" : resultDcmResponseHM.get("responseMessage");
					
					/*
					payoutPartnerRef 	= resultDcmResponseHM.get("payoutPartnerRef") == null ? "" : resultDcmResponseHM.get("payoutPartnerRef");
					dCode1 				= resultDcmResponseHM.get("DCode") == null ? "" : resultDcmResponseHM.get("DCode");
					payOutPartnerRefName= resultDcmResponseHM.get("payOutPartnerRefName") == null ? "" : resultDcmResponseHM.get("payOutPartnerRefName");
					payInPartnerRef 	= resultDcmResponseHM.get("payInPartnerRef") == null ? "" : resultDcmResponseHM.get("payInPartnerRef");
					rate 				= resultDcmResponseHM.get("Rate") == null ? "" : resultDcmResponseHM.get("Rate");
					dcmTransactionFee	= resultDcmResponseHM.get("DcmTransactionFee") == null ? "" : resultDcmResponseHM.get("DcmTransactionFee");
					*/
					
					if ("200".equalsIgnoreCase(apiResponseCode))
					{
						status ="S";
					}
					respResult.put("responseCode", apiResponseCode);
					respResult.put("apiStatus", status);
					respResult.put("responseMessage", responseMessage);
					/*
					respResult.put("payoutPartnerRef", payoutPartnerRef);
					respResult.put("dCode", dCode1);
					respResult.put("payOutPartnerRefName", payOutPartnerRefName);
					respResult.put("payInPartnerRef", payInPartnerRef);
					*/
				}
				else
				{
					Logger.log("helloPaisaTransactionStatus API Response Blank: " + res, "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);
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
					exrateData.add(apiResponseCode);	//5
					exrateData.add(responseMessage);	//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateHelloPaisaTransactionStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateHelloPaisaTransactionStatus- Error while calling updatehelloPaisaTransactionStatus exrateData : " + exrateData, "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateHelloPaisaTransactionStatus updateResult :" + updateResult, "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("helloPaisaTransactionStatus Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);
		}	
		
		Logger.log("helloPaisaTransactionStatus Integration final feeResponse : " + respResult, "HelloPaisaIntegration.java", "helloPaisaTransactionStatus", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> helloPaisaGetRateV4(ArrayList <String> exData) 
	{

		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "HELLO_PAISA_GET_RATES_V4";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvCurrencyCode     = exData.get(2) == null ? "" : exData.get(2);
		String receiveCountryCode   = exData.get(3) == null ? "" : exData.get(3);

		String res 					= "";
		String apiResponseCode		= "", recvIsoCountryCode="";
		
		//get receiver ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
		try
		{
			countryDtls = countryCnt.getCountryDetails(receiveCountryCode,groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails()", "HelloPaisaIntegration.java",apiName, t, Logger.CRITICAL, groupId);
		}
		if(countryDtls != null && countryDtls.size() > 0)
		{
			String [] temp	= (String [])countryDtls.get(0);
			recvIsoCountryCode		= temp[2];
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="";
			String respRecvCuntCode="",respRecvCurrency="",respCurrencyCode="";
			Double dcFxRate=0.0,cpFxRate=0.0,mwFxRate=0.0,upiFxRate=0.0;
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HelloPaisaIntegration.java","helloPaisaGetRate", t, Logger.CRITICAL, api.getGroupId());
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
				Logger.log("helloPaisaGetRate  Api  properties not found  for userId  :", "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = username + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(recvIsoCountryCode);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("helloPaisaGetRate getURl() :" + api.getApiUrl()+":", "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.CONF,groupId);
			
			Logger.log("helloPaisaGetRate- getRequestBody() :" + api.getRequestBody()+":", "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(api.getRequestBody());	//2
			exrateData.add(status);					//3
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //4
			exrateData.add(api.getReqMethod());//5		
			exrateData.add(api.getApiUrl());//6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHelloPaisaGetRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertHelloPaisaGetRateV4- Error in calling insertHelloPaisaGetRateV4()", "HelloPaisaIntegration.java", "helloPaisaGetRate", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHelloPaisaGetRateV4- "+userId+",insertResult:"+insertResult, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("helloPaisaGetRate- Daemon is stopped : " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	
					}
					catch(Throwable t)
					{
						Logger.log("helloPaisaRateResponse- Error in read Error Response", "HelloPaisaIntegration.java", "helloPaisaGetRate", t, Logger.CRITICAL, groupId);
					}
					Logger.log("helloPaisaRate parsedResponse : " + resultHM , "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);	
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					apiResponseCode = resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					
					if ("200".equals(apiResponseCode))
					{
					    // Success Response
					    status = "S";
					    
					    String DcmResponse = resultHM.get("DcmResponse") == null ? "" : String.valueOf(resultHM.get("DcmResponse"));
					    if(null != DcmResponse && !"".equals(DcmResponse) && !"null".equalsIgnoreCase(DcmResponse))
					    {
					        try 
					        {
					            JSONArray ary = new JSONArray(DcmResponse);
					           
					            for (int i = 0; i < ary.length(); i++) 
					            {
					                JSONObject countryObj = ary.getJSONObject(i);
					                
					                respRecvCuntCode = countryObj.optString("CountryCode", "");
					                
					                if(recvIsoCountryCode.equals(respRecvCuntCode)) 
					                { 
					                    if (countryObj.has("Currency") && !countryObj.isNull("Currency"))
					                    {
					                        JSONArray currencyArray = countryObj.getJSONArray("Currency");
					                        	
					                    for (int j = 0; j < currencyArray.length(); j++) 
					                    {
					                        JSONObject currencyObj = currencyArray.getJSONObject(j);
					                        respCurrencyCode = currencyObj.optString("Currency", "").trim();
					                    
					                        if(respCurrencyCode.equals(recvCurrencyCode))
					                        {
					                            try 
					                            {
					                                dcFxRate 	= currencyObj.getDouble("BankAccount");
					                                cpFxRate 	= currencyObj.getDouble("COTC");
					                                mwFxRate 	= currencyObj.getDouble("Mobile Wallet");
					                                upiFxRate 	= currencyObj.getDouble("UPI");
					                                
					                            
					                                respResult.put("dcRate", String.valueOf(dcFxRate));
					                                respResult.put("cpRate", String.valueOf(cpFxRate));
					                                respResult.put("mwRate", String.valueOf(mwFxRate));
					                                respResult.put("upiRate", String.valueOf(upiFxRate));
					                                
					                            } 
					                            catch (JSONException e) 
					                            {
					                                Logger.log("Error getting rates for currency: " + respCurrencyCode,"HelloPaisaIntegration.java", "helloPaisaGetRate", e, Logger.ERROR, groupId);
					                            }
					                          
					                            break;
					                        }
				                         }
			                          }
		                           }
	                            }
		                    }
		                    catch (JSONException t) 
		                    {
			                 Logger.log("Error while parsing DcmResponse", "HelloPaisaIntegration.java","helloPaisaGetRate", t, Logger.CRITICAL, groupId);
		                    }
	                     }
					}
					else
					{
						status ="F";
					}
					respResult.put("apiResponseCode", apiResponseCode);
					respResult.put("apiStatus", status);
					
				}
				else
				{
					Logger.log("helloPaisaGetRate API Response Blank: " + res, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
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
					exrateData.add(apiResponseCode);	//5
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//6
					
					try
					{
						updateResult = mgCnt.updateHelloPaisaGetRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatehelloPaisaGetRate- Error while calling updatehelloPaisaGetRate exrateData : " + exrateData, "HelloPaisaIntegration.java", "helloPaisaGetRate", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("helloPaisaGetRate Integration is stopped due to issues " + api.toString() , "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
		}	
		
		Logger.log("helloPaisaGetRate Integration final feeResponse : " + respResult, "HelloPaisaIntegration.java", "helloPaisaGetRate", null, Logger.INFO,groupId);
		
		return respResult;
	}

}

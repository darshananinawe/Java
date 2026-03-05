package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.GroupPurposeController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.webapi.entity.BenefitPaymentRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

public class TransFastIntegrations {
	
	static String propApiName = "TRANSFAST_INTEGRATIONS";

	static String propReceiveApiName = "TRANSFAST_RECV_INTEGRATIONS";
	
	static String propSendApiName = "TRANSFAST_SEND_INTEGRATIONS";
	
	public HashMap<String, String> exchangeRateIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_EXCHANGERATE";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String recvCountry		= exData.get(2) == null ? "" : exData.get(2);
		String recvCurrency		= exData.get(3) == null ? "" : exData.get(3);
		String sentAmount		= exData.get(4) == null ? "" : exData.get(4);
		String sourceCurrency	= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode		= exData.get(6) == null ? "" : exData.get(6);
		
		String paymentModeId = "";
		if(!"".equals(recvModeCode))
		{
			if("DC".equals(recvModeCode))
			{
				paymentModeId ="C";
			}
			else if("CP".equals(recvModeCode))
			{
				paymentModeId ="2";
			}
			else if("MW".equals(recvModeCode))
			{
				paymentModeId ="G";
			}
			else
			{
				paymentModeId = recvModeCode;
			}
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","ExchangeRate_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountry);	
			reqValueList.add(paymentModeId);	
			reqValueList.add(recvCurrency);	
			reqValueList.add(sourceCurrency);	
			reqValueList.add(sentAmount);	
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TransFast_ExchangeRate getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);	
			exrateData.add("-7");	
			exrateData.add(recvCountry);
			exrateData.add(recvCurrency);
			exrateData.add(sentAmount);
			exrateData.add(paymentModeId);	
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("Y");	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFExchangeRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFExchangeRate()", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");

				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					String businessErrorDesc="", dataValidationErrorDesc="";
					
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
					}
				}
				else
				{
					respResult.put("TotalSentAmount",resultHM.get("TotalSentAmount") == null ? "" : resultHM.get("TotalSentAmount") );
					respResult.put("ServiceFee",resultHM.get("ServiceFee") == null ? "" :  resultHM.get("ServiceFee"));
					respResult.put("USDServiceFee",resultHM.get("USDServiceFee") == null ?  "" : resultHM.get("USDServiceFee"));
					respResult.put("HandlingAmount",resultHM.get("HandlingAmount") == null ?  "" : resultHM.get("HandlingAmount") );
					respResult.put("FeeRate",resultHM.get("FeeRate") == null ? "" : resultHM.get("FeeRate"));
					respResult.put("FormOfPaymentId",resultHM.get("FormOfPaymentId") == null ? "" : resultHM.get("FormOfPaymentId"));
					respResult.put("CashAmount",resultHM.get("CashAmount") == null ? "" : resultHM.get("CashAmount"));
					respResult.put("Payout",resultHM.get("Payout") == null ? "" : resultHM.get("Payout"));
					respResult.put("CreditAmount",resultHM.get("CreditAmount") == null ? "" : resultHM.get("CreditAmount"));
					respResult.put("ProductId",resultHM.get("ProductId") == null ? "" : resultHM.get("ProductId"));
					respResult.put("SentAmount",resultHM.get("SentAmount") == null ? "" : resultHM.get("SentAmount"));
					respResult.put("ReceiveAmount",resultHM.get("ReceiveAmount") == null ?  "" : resultHM.get("ReceiveAmount"));
					respResult.put("TransactionRate",resultHM.get("TransactionRate") == null ?  "" : resultHM.get("TransactionRate"));
					respResult.put("SettlementRate",resultHM.get("SettlementRate") == null ?  "" : resultHM.get("SettlementRate"));
					respResult.put("BackendServicesFee",resultHM.get("BackendServicesFee") == null ? "" : resultHM.get("BackendServicesFee"));
				}
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//0 userId
					exrateData.add(""+insertResult);//0 insertResult
					exrateData.add(res);
					exrateData.add(resultHM.get("TotalSentAmount"));
					exrateData.add(resultHM.get("ServiceFee"));
					exrateData.add(resultHM.get("USDServiceFee"));
					exrateData.add(resultHM.get("HandlingAmount"));
					exrateData.add(resultHM.get("FeeRate"));
					exrateData.add(resultHM.get("FormOfPaymentId"));
					exrateData.add(resultHM.get("CashAmount"));
					exrateData.add(resultHM.get("Payout"));
					exrateData.add(resultHM.get("CreditAmount"));
					exrateData.add(resultHM.get("ProductId"));
					exrateData.add(resultHM.get("SentAmount"));
					exrateData.add(resultHM.get("ReceiveAmount"));
					exrateData.add(resultHM.get("TransactionRate"));
					exrateData.add(resultHM.get("SettlementRate"));
					exrateData.add(resultHM.get("BackendServicesFee"));
					exrateData.add("S");
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateTFExchangeRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTFExchangeRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> createSenderIdIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_SENDERIDCREATION";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String senderName		= exData.get(2) == null ? "" : exData.get(2);
		String address			= exData.get(3) == null ? "" : exData.get(3);
		String zipcode			= exData.get(4) == null ? "" : exData.get(4);
		String phoneMobile		= exData.get(5) == null ? "" : exData.get(5);
		String isIndividual		= exData.get(6) == null ? "" : exData.get(6);
		String countryISOCode	= exData.get(7) == null ? "" : exData.get(7);
		String nationalityISOCode = exData.get(8) == null ? "" : exData.get(8);
		String stateId		= exData.get(9) == null ? "" : exData.get(9);
		String cityId		= exData.get(10) == null ? "" : exData.get(10);
		String typeOfId		= exData.get(11) == null ? "" : exData.get(11);
		String idNumber		= exData.get(12) == null ? "" : exData.get(12);
		String idExpiryDate	= exData.get(13) == null ? "" : exData.get(13);
		String dateOfBirth 	= exData.get(14) == null ? "" : exData.get(14);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();										
			reqValueList.add(senderName);	
			reqValueList.add(address);	
			reqValueList.add(zipcode);	
			reqValueList.add(phoneMobile);	
			reqValueList.add(isIndividual);	
			reqValueList.add(countryISOCode);	
			reqValueList.add(nationalityISOCode);	
			reqValueList.add(stateId);	
			reqValueList.add(cityId);	
			reqValueList.add(typeOfId);	
			reqValueList.add(idNumber);	
			reqValueList.add(idExpiryDate);	
			reqValueList.add(dateOfBirth);	
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_ExchangeRate getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.CONF,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);	
			exrateData.add(userId);	
			exrateData.add(senderName);
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("Y");
			exrateData.add("C");// create sender	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFSenderData(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFExchangeRate()", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("SenderId",resultHM.get("SenderId") == null ? "" : resultHM.get("SenderId"));
				respResult.put("Name",resultHM.get("Name") == null ? "" :  resultHM.get("Name"));
				
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 trsId
					exrateData.add(res); //3
					exrateData.add(resultHM.get("SenderId") == null ? "" : resultHM.get("SenderId"));//4
					exrateData.add("S");//5
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateTFSenderData(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTFExchangeRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String releaseTransactionIntegration(String groupId,String userId,String tfPin) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_RELEASETRANSACTION";
		String status 			= "P";
		
		String apiResponse = "FAIL";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ReleaseTransaction getApiPropDetails()  ", "API_TransFastIntegrations.java","ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				
			}
			else
			{
				Logger.log("TransFast_ReleaseTransaction  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_ReleaseTransaction :", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfPin);	
			
			api.setReqValueList(reqValueList);			
			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
			
			Logger.log("TransFast_ReleaseTransaction getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> relTxnData = new ArrayList<String>();

			relTxnData.add(groupId);	
			relTxnData.add(userId);
			relTxnData.add(tfPin);
			relTxnData.add(api.getRequestBody());	
			relTxnData.add(status);	
			relTxnData.add("Y");	
			relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFReleaseTransaction(relTxnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFReleaseTransaction ", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + api.getResponseType() , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
					apiResponse = "SUCCESS";
				}
				else
				{
					status = "F";
					apiResponse = "FAIL";
				}
					
				    relTxnData = new ArrayList<String>();
				    
				    relTxnData.add(groupId);//0 
				    relTxnData.add(userId);//1  
				    relTxnData.add(apiResponse);//2
				    relTxnData.add(status);//3
				    relTxnData.add(""+insertResult);//4
				    relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
						
					Logger.log("updateTFReleaseTransaction  relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO, groupId);
	
					try
					{
						updateResult = transIntCntrl.updateTFReleaseTransaction(relTxnData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTFReleaseTransaction relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
		
		return apiResponse;
	}
	
	public HashMap<String, String> invoiceTxnIntegration(ArrayList<String[]> txnDtlData) 
	{
		
		String[] temp = (String[]) txnDtlData.get(0);
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName				= "TRANSFAST_INVOICETXN";
		String status 				= "P";

		String groupId				= temp[0]   == null ? "" : temp[0]; 
		String userId				= temp[1]   == null ? "" : temp[1]; 
		
		String senderId				= temp[2]  == null ? "" : temp[2]; 
		String recvFirstName		= temp[3]  == null ? "" : temp[3]; 
		String recvMiddleName		= temp[4]  == null ? "" : temp[4]; 
		String recvLastName			= temp[5]  == null ? "" : temp[5]; 
		String recvMobileNo			= temp[6]  == null ? "" : temp[6]; 
		String recvNatIsoCode		= temp[7]  == null ? "" : temp[7]; 
		String recvcntrIsoCode		= temp[8]  == null ? "" : temp[8]; 
		String recvModeCode			= temp[9]  == null ? "" : temp[9]; 
		String paymentModeId		= "C"; 
		String recvCurIsoCode		= temp[10]  == null ? "" : temp[10];
		String purposeOfRemId		= temp[11]  == null ? "" : temp[11];
		String sOFId				= temp[12]  == null ? "" : temp[12];
		String refNumber			= temp[13]  == null ? "" : temp[13];
		String ifscCode				= temp[14]  == null ? "" : temp[14];
		String bankId				= "";
		String bankBranchId			= "";
		String account				= temp[15]  == null ? "" : temp[15];
		String accountType			= temp[16]  == null ? "" : temp[16];
		String accountTypeId		= "";
		String sourceCurIsoCode 	= temp[17]  == null ? "" : temp[17];
		String formOfPaymentId		= temp[18]  == null ? "" : temp[18];
		String recvAmount			= temp[19]  == null ? "" : temp[19];
		String mobileWalletName		= temp[20]  == null ? "" : temp[20];
		String sendMobileNo			= temp[21]  == null ? "" : temp[21]; 
		String recvBankName			= temp[22]  == null ? "" : temp[22]; 
		String address1				= temp[23]  == null ? "" : temp[23]; 
		String state				= temp[24]  == null ? "" : temp[24]; 
		String city					= temp[25]  == null ? "" : temp[25]; 
		String pinCode				= temp[26]  == null ? "" : temp[26]; 
		String swiftCode			= temp[27]  == null ? "" : temp[27]; 
		String receiverType			= temp[28]  == null ? "" : temp[28]; 
		String recvFullName			= temp[29]  == null ? "" : temp[29].trim(); 
		String payerId = "";
		String stateCode2 = "";
		String payingBranchId= "";
		String recvMobileCountryCode = "";
		String transPurposeId = "";
		String recvCompAddress = "";
		String recvIsIndividual= "true";
		
		// receiver Type
		if ("BUSINESS".equalsIgnoreCase(receiverType) || "CORPORATE".equalsIgnoreCase(receiverType))
		{
			recvIsIndividual="false";
		}
		
		GroupPurposeController grpPurPcntrl = new GroupPurposeController();
		ArrayList purposeData = new ArrayList<>();
		try
		{
			purposeData = grpPurPcntrl.getPurposeFromPurposeId(groupId, purposeOfRemId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in TransFast_ExchangeRate getPurposeFromPurposeId()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		if(null != purposeData && purposeData.size() > 0)
		{
			String [] temp1	= (String [])purposeData.get(0);	
			
			transPurposeId = temp1[1] == null ? "" : temp1[1];
			
			if(!"".equals(transPurposeId))
			{
				transPurposeId = ""+ Integer.parseInt(transPurposeId);
			}
		}
		
		BankController bankCntrl = new BankController();
		
		ArrayList bankResult = new ArrayList<>();
		
		try
		{
			bankResult  = bankCntrl.getBankDetailsforIFSCAndBankName(groupId,ifscCode,recvBankName);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getBankDetailsforIFSCAndBankName()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL,groupId);
		}

		if(bankResult != null && bankResult.size() > 0)
		{	
			String [] temp1	= (String [])bankResult.get(0);	
			
			bankId 		 = temp1[10] == null ? "" : temp1[10];
			
			bankBranchId = temp1[3] == null ? "" : temp1[3];
			
			if("PH".equals(recvcntrIsoCode))
			{
				bankBranchId = "";
			}
		}
		else
		{
			try
			{
				bankResult  = bankCntrl.getBankDetailsforTransfast(groupId,ifscCode,recvBankName,recvcntrIsoCode);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getBankDetailsforTransfast()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL,groupId);
			}
			
			if(bankResult != null && bankResult.size() > 0)
			{	
				String [] temp1	= (String [])bankResult.get(0);	
				
				bankId 		 = temp1[10] == null ? "" : temp1[10];
				
				bankBranchId = temp1[3] == null ? "" : temp1[3];
				
				if("PH".equals(recvcntrIsoCode))
				{
					bankBranchId = "";
				}
			}
		}
		
		try
		{
			if(recvMobileNo.indexOf("-") > -1)
			{	
				recvMobileCountryCode = recvMobileNo.split("-")[0];
				recvMobileNo = recvMobileNo.split("-")[1];
			}
		}
		catch(Throwable t)
		{
			//Logger.log("Error in User.java for Group Id : " + remitAPIReqDto.getGroupId() + " Login ID : " + remitAPIReqDto.getUserId() + " mobile : " + recvMobileNo, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		recvMobileNo = recvMobileCountryCode+""+recvMobileNo;
		
		if(null == recvMobileNo || "".equals(recvMobileNo))
		{
			try
			{
				if(sendMobileNo.indexOf("-") > -1)
				{	
					recvMobileCountryCode = sendMobileNo.split("-")[0];
					recvMobileNo = sendMobileNo.split("-")[1];
				}
			}
			catch(Throwable t)
			{
				//Logger.log("Error in User.java for Group Id : " + remitAPIReqDto.getGroupId() + " Login ID : " + remitAPIReqDto.getUserId() + " mobile : " + recvMobileNo, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
			}
	
			recvMobileNo = recvMobileCountryCode+""+recvMobileNo;
		}
		
		if(recvMobileNo.length() > 15)
		{
			recvMobileNo = recvMobileNo.substring(0,15);
		}
		
		if("IN".equals(recvcntrIsoCode))
		{
			if("".equals(address1) || "NA".equalsIgnoreCase(address1))
			{
				recvCompAddress =(state+","+city).trim();
				
				if (recvCompAddress.length()>60)
				{
					recvCompAddress=(recvCompAddress.substring(0,60)).trim();
				}
			}
			else
			{
				if (address1.length()>60)
				{
					recvCompAddress=(address1.substring(0,60)).trim();
				}
				else
				{
					recvCompAddress = address1.trim();
				}
			}
		}
		
		if("US".equals(recvcntrIsoCode))
		{
			if(null != state && !"".equals(state))
			{
				CountryController cntPcntrl = new CountryController();
	
				ArrayList stateData = new ArrayList<>();
				try
				{
					stateData = cntPcntrl.getStateDetails(recvcntrIsoCode, state,groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in TransFast_ExchangeRate getPurposeFromPurposeId()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				if(null != stateData && stateData.size() > 0)
				{
					String [] temp1	= (String [])stateData.get(0);	
					
					stateCode2 = temp1[4] == null ? "" : temp1[4];
				}
			}
			
			if(!"".equals(address1))
			{
				String finalAddress = "";
				
				if(address1.indexOf(",") > -1)
				{
					String[] address = address1.split(",");
					
					if(address.length == 2)
					{
						finalAddress = address1;
					}
					else if (address.length > 2)
					{
						finalAddress = address[0]+ ","+address[1];
					}
					else
					{
						finalAddress = address1;
					}
				}
				else
				{
					finalAddress = address1 + ",";
				}
				recvCompAddress = finalAddress;
			}
			if(!"".equals(city))
			{
				recvCompAddress = recvCompAddress  + ","+ city;
			}
			if(!"".equals(stateCode2))
			{
				recvCompAddress = recvCompAddress  + ","+ stateCode2;
			}
			if(!"".equals(pinCode))
			{
				recvCompAddress = recvCompAddress  + ","+ pinCode;
			}
			
			if("S".equalsIgnoreCase(accountType))
			{
				accountTypeId		= "P";
			}
			else
			{
				accountTypeId		= "C";
			}
				
			if(!"".equals(swiftCode))
			{
					bankBranchId = swiftCode + "|"+bankBranchId;
			}
		}
		else
		{
			pinCode = "";
		}
		
		
		if ("DTBK".equalsIgnoreCase(groupId) || "DTBT".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId))
		{
			sourceCurIsoCode="USD";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(senderId);
			reqValueList.add(recvFirstName);
			reqValueList.add(recvMiddleName);
			reqValueList.add(recvLastName);
			reqValueList.add(recvMobileNo);
			reqValueList.add(recvNatIsoCode);
			reqValueList.add(recvcntrIsoCode);
			reqValueList.add(paymentModeId);
			reqValueList.add(recvCurIsoCode);
			reqValueList.add(transPurposeId);
			reqValueList.add(sOFId);
			reqValueList.add(refNumber);
			reqValueList.add(bankId);
			reqValueList.add(bankBranchId);
			reqValueList.add(account);
			reqValueList.add(accountTypeId);
			reqValueList.add(payerId);
			reqValueList.add(payingBranchId);
			reqValueList.add(formOfPaymentId);
			reqValueList.add(sourceCurIsoCode);
			reqValueList.add(recvAmount);
			reqValueList.add(recvCompAddress);
			reqValueList.add(pinCode);
			reqValueList.add(recvIsIndividual);
			reqValueList.add(recvFullName);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_InvoiceTxn getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> txnData = new ArrayList<>();

			txnData.add(groupId);	
			txnData.add(userId);
			txnData.add(senderId);
			txnData.add(recvFirstName+" "+recvLastName);
			txnData.add(recvCurIsoCode);
			txnData.add(sourceCurIsoCode);
			txnData.add(recvAmount);
			txnData.add("BANKTRANSFER");
			txnData.add(api.getRequestBody());	
			txnData.add(status);	
			txnData.add(refNumber);
			txnData.add("Y");
			txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //12 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFInvoiceTxn(txnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFInvoiceTxn()", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);	
						
				String statusName = "",statusId = "", tfPIN = "",transactionDate = "";
				
				statusName 	= resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName");
				statusId 	= resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId");
				tfPIN 		= resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin");
				transactionDate = resultHM.get("TransactionDate") == null ? "" : resultHM.get("TransactionDate");
				
				int updateResult = -1;
					
				if("R".equals(statusId))
					status = "S";
				else
					status = "F";
				

				//Failure Response Parsing
				String businessErrors = resultHM.get("BusinessErrors")  == null ?  "" : resultHM.get("BusinessErrors");
				String dataValidationErrors = resultHM.get("DataValidationErrors")  == null ?  "" : resultHM.get("DataValidationErrors");

				if(null != businessErrors && !"".equals(businessErrors))
				{
					try 
					{
						JSONArray ary = new JSONArray(businessErrors);
												
						for (int i = 0; i < 1; i++) 
						{
							JSONObject jsonobject = ary.getJSONObject(0);
							respResult.put("errorCode", jsonobject.getString("ErrorCode").toUpperCase());
							respResult.put("errorDescription", jsonobject.getString("Message"));
						}
					} 
					catch (JSONException t) 
					{
						Logger.log("Error while calling parseTUResponse debitParty", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				else if (null != dataValidationErrors && !"".equals(dataValidationErrors))
				{
					try 
					{
						JSONArray ary = new JSONArray(dataValidationErrors);
												
						for (int i = 0; i < 1; i++) 
						{
							JSONObject jsonobject = ary.getJSONObject(0);
							respResult.put("errorCode", jsonobject.getString("ErrorCode").toUpperCase());
							respResult.put("errorDescription", jsonobject.getString("Message"));
						}
					} 
					catch (JSONException t) 
					{
						Logger.log("transfastBankDeposite- Error in read Error Response", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				txnData = new ArrayList<String>();
	
				txnData.add(groupId);//0 strGroupId
				txnData.add(userId);//1 userId
				txnData.add(""+insertResult);//2 trsId
				txnData.add(res); //3
				txnData.add(resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName"));//4
				txnData.add(resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId"));//5
				txnData.add(resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin"));//6
				txnData.add(status);//7
				txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateTFInvoiceTxn(txnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFInvoiceTxn txnData : " + txnData, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("StatusName",statusName);
				respResult.put("StatusId",statusId);
				respResult.put("TfPin",tfPIN);
				respResult.put("status",status);
				respResult.put("TransactionDate",transactionDate);
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String cancelTransactionIntegration(String groupId,String userId,String tfPin,String reasonId) 
	{
		String apiName			= "TRANSFAST_CANCELTRANSACTION";
		String status 			= "P";
		
		String apiResponse = "FAIL";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_CancelTransaction getApiPropDetails()  ", "API_TransFastIntegrations.java","CancelTransaction_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_CancelTransaction  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_CancelTransaction :", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfPin);
			reqValueList.add(reasonId);

			api.setReqValueList(reqValueList);			
			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_CancelTransaction getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> relTxnData = new ArrayList<String>();

			relTxnData.add(groupId);	
			relTxnData.add(userId);
			relTxnData.add(tfPin);
			relTxnData.add(reasonId);
			relTxnData.add(api.getRequestBody());	
			relTxnData.add(status);	
			relTxnData.add("Y");	
			relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFCancelTransaction(relTxnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFCancelTransaction ", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + api.getResponseType() , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
					apiResponse = "SUCCESS";
				}
				else
				{
					status = "F";
					apiResponse = "FAIL";
				}
				
				int updateResult = -1;
					
			    relTxnData = new ArrayList<String>();
			    
			    relTxnData.add(groupId);//0 
			    relTxnData.add(userId);//1  
			    relTxnData.add(apiResponse);//2
			    relTxnData.add(status);//3
			    relTxnData.add(""+insertResult);//4
			    relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
					
				Logger.log("updateTFCancelTransaction  relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO, groupId);

				try
				{
					updateResult = transIntCntrl.updateTFReleaseTransaction(relTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFReleaseTransaction relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
				
				if(updateResult > 0)
				{
					HashMap<String,String> respResult =new HashMap<String,String>();
					
					try
					{
						respResult = transfastStatusApi(groupId, tfPin);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling transfastStatusApi relTxnData : " + tfPin, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("transfast status respResult : " + respResult, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
				}
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response apiResponse : " + apiResponse, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
		
		return apiResponse;
	}

	public Map<String, String> rateFetchIntegration(String groupId, String userId, String date)
	{
		String apiName			= "RATE_FETCH_INTEGRATION";
		String status 			= "F";
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Map<String,String> resultHM = null;
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", secret="";			

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in RATE_FETCH_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","RATE_FETCH_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("propMap : " + propMap , "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");   ///These values are comes from UI tool reqResDtls tool.
				username		  = propMap.get("username") == null ? "" : propMap.get("username");
				secret		  	  = propMap.get("secret") == null ? "" : propMap.get("secret");
			}
			else
			{
				Logger.log("RATE_FETCH_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("username", username);
			reqPropertyMap.put("secret", secret);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(date);	
	
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String>	rateData = new ArrayList<String>();

			rateData.add(groupId);	//0
			rateData.add("-7");	//1
			rateData.add(date);		//2
			rateData.add(api.getRequestBody());  //3	
			rateData.add(status);	//4
			rateData.add("Y");	//5
			rateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertRateFetchIntegration(rateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFExchangeRate()", "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO,groupId);
				
				resultHM = parseForexResponse(res);	
				
				//resultHM.put("response", res);
								
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO,groupId);	
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
					status = "S";
				else 
					status = "F";
					
				rateData = new ArrayList<String>();
	
				rateData.add(groupId);//0 strGroupId
				rateData.add("-7");//1 userId
				rateData.add("NA");//2
				rateData.add("NA");//3
				rateData.add("NA");//4
				rateData.add(res); //5
				rateData.add("S");//6
				rateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 7 updatedUlId
				rateData.add(""+insertResult);//0 insertResult

				try
				{
					updateResult = transIntCntrl.updateRateFetchIntegration(rateData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateRateFetchIntegration rateData : " + rateData, "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO,groupId);
		}
		
		Logger.log("final response respResult : " + resultHM, "API_TransFastIntegrations.java", "RATE_FETCH_INTEGRATION", null, Logger.INFO,groupId);
		
		return resultHM;
	}
	
	public HashMap<String, String> cashPickUpTFIntegrations(ArrayList<String[]> txnDtlData) 
	{
		String[] temp = (String[]) txnDtlData.get(0);
		
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName				= "TRANSFAST_CASHPICKUP";
		String status 				= "P";

		String groupId				= temp[0]   == null ? "" : temp[0]; 
		String userId				= temp[1]   == null ? "" : temp[1]; 
		
		String senderId				= temp[2]  == null ? "" : temp[2]; 
		String recvFirstName		= temp[3]  == null ? "" : temp[3]; 
		String recvMiddleName		= temp[4]  == null ? "" : temp[4]; 
		String recvLastName			= temp[5]  == null ? "" : temp[5]; 
		String recvMobileNo			= temp[6]  == null ? "" : temp[6]; 
		String recvNatIsoCode		= temp[7]  == null ? "" : temp[7]; 
		String recvcntrIsoCode		= temp[8]  == null ? "" : temp[8]; 
		String recvModeCode			= temp[9]  == null ? "" : temp[9]; 
		String paymentModeId		= "2"; 
		String recvCurIsoCode		= temp[10]  == null ? "" : temp[10];
		String purposeOfRemId		= temp[11]  == null ? "" : temp[11];
		String sOFId				= temp[12]  == null ? "" : temp[12];
		String refNumber			= temp[13]  == null ? "" : temp[13];
		String ifscCode				= temp[14]  == null ? "" : temp[14];
		String bankId				= "";
		String bankBranchId			= "";
		String account				= temp[15]  == null ? "" : temp[15];
		String accountType			= temp[16]  == null ? "" : temp[16];
		String accountTypeId		= "";
		String sourceCurIsoCode 	= temp[17]  == null ? "" : temp[17];
		String formOfPaymentId		= temp[18]  == null ? "" : temp[18];
		String recvAmount			= temp[19]  == null ? "" : temp[19];
		String mobileWalletName		= temp[20]  == null ? "" : temp[20];
		String receiverType			= temp[28]  == null ? "" : temp[28]; 
		String recvFullName			= temp[29]  == null ? "" : temp[29].trim(); 
		
		String payerId = "";
		String payingBranchId= "";
		String transPurposeId = "";
		String recvIsIndividual= "true";
		
		// receiver Type
		if ("BUSINESS".equalsIgnoreCase(receiverType) || "CORPORATE".equalsIgnoreCase(receiverType))
		{
			recvIsIndividual="false";
		}
		
		GroupPurposeController grpPurPcntrl = new GroupPurposeController();

		ArrayList purposeData = new ArrayList<>();
		try
		{
			purposeData = grpPurPcntrl.getPurposeFromPurposeId(groupId, purposeOfRemId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in TransFast_ExchangeRate getPurposeFromPurposeId()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		if(null != purposeData && purposeData.size() > 0)
		{
			String [] temp1	= (String [])purposeData.get(0);	
			
			transPurposeId = temp1[1] == null ? "" : temp1[1];
			
			if(!"".equals(transPurposeId))
			{
				transPurposeId = ""+ Integer.parseInt(transPurposeId);
			}
		}
		
		String recvMobileCountryCode = "";
		try
		{
			if(recvMobileNo.indexOf("-") > -1)
			{	
				recvMobileCountryCode = recvMobileNo.split("-")[0];
				recvMobileNo = recvMobileNo.split("-")[1];
			}
		}
		catch(Throwable t)
		{
			//Logger.log("Error in User.java for Group Id : " + remitAPIReqDto.getGroupId() + " Login ID : " + remitAPIReqDto.getUserId() + " mobile : " + recvMobileNo, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		recvMobileNo = recvMobileCountryCode+""+recvMobileNo;
		
		if(recvMobileNo.length() > 15)
		{
			recvMobileNo = recvMobileNo.substring(0,15);
		}
		
		String procType="";
		if ("DTBK".equalsIgnoreCase(groupId) || "DTBT".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId))
		{
			procType="MASTERCARD";
			sourceCurIsoCode="USD";
		}
		else 
		{
			procType="BATELCO";
		}
		
		//getPayerDtls
		TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
		ArrayList result = new ArrayList<>();			
		
		try
		{
			result = transIntCntrl.getPayerIdDtls(groupId,recvNatIsoCode, recvCurIsoCode, recvModeCode, "",procType);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in TransFast_CashPickUp getApiPropDetails()  ", "API_TransFastIntegrations.java","CashPickUp_TFIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		if(null != result && result.size() > 0)
		{
			String temp1[] = (String[])result.get(0);
			
			payerId = temp1[0] == null ? "" : temp1[0];
			payingBranchId = temp1[1] == null ? "" : temp1[1];
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//api.setPostQueryParamFlag(true);

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_CashPickUp getApiPropDetails()  ", "API_TransFastIntegrations.java","CashPickUp_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_CashPickUp  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for TransFast_CashPickUp :", "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(senderId);
			reqValueList.add(recvFirstName);
			reqValueList.add(recvMiddleName);
			reqValueList.add(recvLastName);
			reqValueList.add(recvMobileNo);
			reqValueList.add(recvNatIsoCode);
			reqValueList.add(recvcntrIsoCode);
			reqValueList.add(paymentModeId);
			reqValueList.add(recvCurIsoCode);
			reqValueList.add(transPurposeId);
			reqValueList.add(refNumber);
			reqValueList.add(payerId);
			reqValueList.add(payingBranchId);
			reqValueList.add(sourceCurIsoCode);			
			reqValueList.add(formOfPaymentId);
			reqValueList.add(recvAmount);
			reqValueList.add(sOFId);
			reqValueList.add(recvIsIndividual);
			reqValueList.add(recvFullName);

			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_InvoiceTxn getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> cashData = new ArrayList<String>();

			cashData.add(groupId);	
			cashData.add(userId);
			cashData.add(senderId);
			cashData.add(recvFirstName+" "+recvLastName);
			cashData.add(recvCurIsoCode);
			cashData.add(sourceCurIsoCode);
			cashData.add(recvAmount);
			cashData.add("CASHPICKUP");
			cashData.add(api.getRequestBody());	
			cashData.add(status);	
			cashData.add(refNumber);
			cashData.add("Y");	
			cashData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFInvoiceTxn(cashData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFInvoiceTxn()", "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO,groupId);	
						
				String statusName = "",statusId = "", tfPIN = "",transactionDate = "";
				
				statusName 	= resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName");
				statusId 	= resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId");
				tfPIN 		= resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin");
				transactionDate =  resultHM.get("TransactionDate") == null ? "" : resultHM.get("TransactionDate");
				
				int updateResult = -1;
					
				if("R".equals(statusId))
					status = "S";
				else
					status = "F";
				
				//Failure Response Parsing
				String businessErrors = resultHM.get("BusinessErrors")  == null ?  "" : resultHM.get("BusinessErrors");
				String dataValidationErrors = resultHM.get("DataValidationErrors")  == null ?  "" : resultHM.get("DataValidationErrors");

				if(null != businessErrors && !"".equals(businessErrors))
				{
					try 
					{
						JSONArray ary = new JSONArray(businessErrors);
												
						for (int i = 0; i < 1; i++) 
						{
							JSONObject jsonobject = ary.getJSONObject(0);
							respResult.put("errorCode", jsonobject.getString("ErrorCode").toUpperCase());
							respResult.put("errorDescription", jsonobject.getString("Message"));
						}
					} 
					catch (JSONException t) 
					{
						Logger.log("Error while calling parseTUResponse debitParty", "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				else if (null != dataValidationErrors && !"".equals(dataValidationErrors))
				{
					try 
					{
						JSONArray ary = new JSONArray(dataValidationErrors);
												
						for (int i = 0; i < 1; i++) 
						{
							JSONObject jsonobject = ary.getJSONObject(0);
							respResult.put("errorCode", jsonobject.getString("ErrorCode").toUpperCase());
							respResult.put("errorDescription", jsonobject.getString("Message"));
						}
					} 
					catch (JSONException t) 
					{
						Logger.log("Error while calling parseTUResponse debitParty", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				
				cashData = new ArrayList<String>();
	
				cashData.add(groupId);//0 strGroupId
				cashData.add(userId);//1 userId
				cashData.add(""+insertResult);//2 trsId
				cashData.add(res); //3
				cashData.add(resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName"));//4
				cashData.add(resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId"));//5
				cashData.add(resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin"));//6
				cashData.add(status);//7
				cashData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateTFInvoiceTxn(cashData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFInvoiceTxn txnData : " + cashData, "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("StatusName",statusName);
				respResult.put("StatusId",statusId);
				respResult.put("TfPin",tfPIN);
				respResult.put("status",status);
				respResult.put("TransactionDate",transactionDate);
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "CashPickUp_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> mobileWalletTFIntegrations(ArrayList<String[]> txnDtlData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName				= "TRANSFAST_MOBILEWALLET";
		String status 				= "P";

		String[] temp = (String[]) txnDtlData.get(0);

		String groupId				= temp[0]   == null ? "" : temp[0]; 
		String userId				= temp[1]   == null ? "" : temp[1]; 
		
		String senderId				= temp[2]  == null ? "" : temp[2]; 
		String recvFirstName		= temp[3]  == null ? "" : temp[3]; 
		String recvMiddleName		= temp[4]  == null ? "" : temp[4]; 
		String recvLastName			= temp[5]  == null ? "" : temp[5]; 
		String recvMobileNo			= temp[6]  == null ? "" : temp[6]; 
		String recvNatIsoCode		= temp[7]  == null ? "" : temp[7]; 
		String recvcntrIsoCode		= temp[8]  == null ? "" : temp[8]; 
		String recvModeCode			= temp[9]  == null ? "" : temp[9]; 
		String paymentModeId		= "G"; 
		String recvCurIsoCode		= temp[10]  == null ? "" : temp[10];
		String purposeOfRemId		= temp[11]  == null ? "" : temp[11];
		String sOFId				= temp[12]  == null ? "" : temp[12];
		String refNumber			= temp[13]  == null ? "" : temp[13];
		String ifscCode				= temp[14]  == null ? "" : temp[14];
		String bankId				= "";
		String bankBranchId			= "";
		String account				= temp[15]  == null ? "" : temp[15];
		String accountType			= temp[16]  == null ? "" : temp[16];
		String accountTypeId		= "";
		String sourceCurIsoCode 	= temp[17]  == null ? "" : temp[17];
		String formOfPaymentId		= temp[18]  == null ? "" : temp[18];
		String recvAmount			= temp[19]  == null ? "" : temp[19];
		String mobileWalletName		= temp[20]  == null ? "" : temp[20];
		String receiverType			= temp[28]  == null ? "" : temp[28]; 
		String recvFullName			= temp[29]  == null ? "" : temp[29].trim(); 
		String payerId = "";
		String payingBranchId= "";
		String transPurposeId = "";
		String recvIsIndividual= "true";
		
		// receiver Type
		if ("BUSINESS".equalsIgnoreCase(receiverType) || "CORPORATE".equalsIgnoreCase(receiverType))
		{
			recvIsIndividual="false";
		}
		
		GroupPurposeController grpPurPcntrl = new GroupPurposeController();

		ArrayList purposeData = new ArrayList<>();
		try
		{
			purposeData = grpPurPcntrl.getPurposeFromPurposeId(groupId, purposeOfRemId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in TransFast_ExchangeRate getPurposeFromPurposeId()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		if(null != purposeData && purposeData.size() > 0)
		{
			String [] temp1	= (String [])purposeData.get(0);	
			
			transPurposeId = temp1[1] == null ? "" : temp1[1];
			
			if(!"".equals(transPurposeId))
			{
				transPurposeId = ""+ Integer.parseInt(transPurposeId);
			}
		}
		
		String recvMobileCountryCode = "";
		try
		{
			if(recvMobileNo.indexOf("-") > -1)
			{	
				recvMobileCountryCode = recvMobileNo.split("-")[0];
				recvMobileNo = recvMobileNo.split("-")[1];
			}
		}
		catch(Throwable t)
		{
			//Logger.log("Error in User.java for Group Id : " + remitAPIReqDto.getGroupId() + " Login ID : " + remitAPIReqDto.getUserId() + " mobile : " + recvMobileNo, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, remitAPIReqDto.getGroupId());
		}

		//for mobile wallet only mobile number is required in the request in case of PH
		
		if(!"PH".equals(recvcntrIsoCode))
		{
			recvMobileNo = recvMobileCountryCode+""+recvMobileNo;
		}
		
		if("KE".equals(recvcntrIsoCode))
		{
			paymentModeId		= "8"; 
		}
		
		if(recvMobileNo.length() > 15)
		{
			recvMobileNo = recvMobileNo.substring(0,15);
		}
			
		TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
		String procType="";
		
		if ("DTBK".equalsIgnoreCase(groupId) || "DTBT".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId))
		{
			procType="MASTERCARD";
			sourceCurIsoCode="USD";
		}
		else 
		{
			procType="BATELCO";
		}
		
		
		ArrayList result = new ArrayList<>();			
		
		try
		{
			result = transIntCntrl.getPayerIdDtls(groupId, recvNatIsoCode, recvCurIsoCode, recvModeCode, mobileWalletName,procType);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in TransFast_CashPickUp getApiPropDetails()  ", "API_TransFastIntegrations.java","CashPickUp_TFIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		if(null != result && result.size() > 0)
		{
			String temp1[] = (String[])result.get(0);
			
			payerId = temp1[0] == null ? "" : temp1[0];
			payingBranchId = temp1[1] == null ? "" : temp1[1];
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//api.setPostQueryParamFlag(true);

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_CashPickUp getApiPropDetails()  ", "API_TransFastIntegrations.java","MobileWallet_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_CashPickUp  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for TransFast_CashPickUp :", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(senderId);
			reqValueList.add(recvFirstName);
			reqValueList.add(recvMiddleName);
			reqValueList.add(recvLastName);
			reqValueList.add(recvMobileNo);
			reqValueList.add(recvNatIsoCode);
			reqValueList.add(recvcntrIsoCode);
			reqValueList.add(paymentModeId);
			reqValueList.add(recvCurIsoCode);
			reqValueList.add(transPurposeId);
			reqValueList.add(refNumber);
			reqValueList.add(payerId);
			reqValueList.add(payingBranchId);
			reqValueList.add(sourceCurIsoCode);			
			reqValueList.add(formOfPaymentId);
			reqValueList.add(recvAmount);
			reqValueList.add(sOFId);
			reqValueList.add(recvIsIndividual);
			reqValueList.add(recvFullName);

			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO,groupId);
			
			Logger.log("TransFast_InvoiceTxn getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> cashData = new ArrayList<String>();

			cashData.add(groupId);	
			cashData.add(userId);
			cashData.add(senderId);
			cashData.add(recvFirstName+" "+recvLastName);
			cashData.add(recvCurIsoCode);
			cashData.add(sourceCurIsoCode);
			cashData.add(recvAmount);
			cashData.add("MOBILEWALLET");
			cashData.add(api.getRequestBody());	
			cashData.add(status);	
			cashData.add(refNumber);
			cashData.add("Y");	
			cashData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFInvoiceTxn(cashData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFInvoiceTxn()", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO,groupId);	
						
				String statusName = "",statusId = "", tfPIN = "",transactionDate = "";
				
				statusName 		= resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName");
				statusId 		= resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId");
				tfPIN 			= resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin");
				transactionDate = resultHM.get("TransactionDate") == null ? "" : resultHM.get("TransactionDate");
				
				int updateResult = -1;
					
				if("R".equals(statusId))
					status = "S";
				else
					status = "F";
				
				//Failure Response Parsing
				String businessErrors = resultHM.get("BusinessErrors")  == null ?  "" : resultHM.get("BusinessErrors");
				String dataValidationErrors = resultHM.get("DataValidationErrors")  == null ?  "" : resultHM.get("DataValidationErrors");

				if(null != businessErrors && !"".equals(businessErrors))
				{
					try 
					{
						JSONArray ary = new JSONArray(businessErrors);
												
						for (int i = 0; i < 1; i++) 
						{
							JSONObject jsonobject = ary.getJSONObject(0);
							respResult.put("errorCode", jsonobject.getString("ErrorCode").toUpperCase());
							respResult.put("errorDescription", jsonobject.getString("Message"));
						}
					} 
					catch (JSONException t) 
					{
						Logger.log("Error while calling parseTUResponse debitParty", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				else if (null != dataValidationErrors && !"".equals(dataValidationErrors))
				{
					try 
					{
						JSONArray ary = new JSONArray(dataValidationErrors);
												
						for (int i = 0; i < 1; i++) 
						{
							JSONObject jsonobject = ary.getJSONObject(0);
							respResult.put("errorCode", jsonobject.getString("ErrorCode").toUpperCase());
							respResult.put("errorDescription", jsonobject.getString("Message"));
						}
					} 
					catch (JSONException t) 
					{
						Logger.log("Error while calling parseTUResponse debitParty", "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				//update response in table
				if (null !=res && !"".equalsIgnoreCase(res))
				{
					cashData = new ArrayList<String>();
					
					cashData.add(groupId);//0 strGroupId
					cashData.add(userId);//1 userId
					cashData.add(""+insertResult);//2 trsId
					cashData.add(res); //3
					cashData.add(resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName"));//4
					cashData.add(resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId"));//5
					cashData.add(resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin"));//6
					cashData.add(status);//7
					cashData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
					
					try
					{
						updateResult = transIntCntrl.updateTFInvoiceTxn(cashData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTFInvoiceTxn txnData : " + cashData, "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("StatusName",statusName);
				respResult.put("StatusId",statusId);
				respResult.put("TfPin",tfPIN);
				respResult.put("status",status);
				respResult.put("TransactionDate",transactionDate);
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "MobileWallet_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public static HashMap parseForexResponse(String res)
	{
		HashMap<String, String> requestDataHm	= new HashMap<String, String>();
		
		String source = "";
	 	try
	 	{
	 		if(null != res && !"".equals(res))
	 		{
		 		JSONArray ary = new JSONArray(res);
		 		
				for (int i = 0; i < ary.length(); i++) 
				{
				    JSONObject jsonobject = ary.getJSONObject(i);
				    
				    /*requestDataHm.put("forex"+i, jsonobject.getString("forex"));
				    requestDataHm.put("competitor"+i, jsonobject.getString("competitor"));
				    requestDataHm.put("date"+i, jsonobject.getString("date"));
				    requestDataHm.put("buy"+i, ""+jsonobject.getDouble("buy"));
				    requestDataHm.put("sell"+i,""+jsonobject.getDouble("sell"));*/
				    source = "";
					source = jsonobject.getString("source");
				    
				    if(source.contains("bfc.com.bh") || source.contains("bfcsmartmoney.com") ||source.contains("nec.bh"))
				    {
					    requestDataHm.put("currencyFrom"+i, jsonobject.getString("currencyFrom"));
					    requestDataHm.put("currencyTo"+i, jsonobject.getString("currencyTo"));
					    requestDataHm.put("date"+i, jsonobject.getString("date"));
					    requestDataHm.put("typology"+i, ""+jsonobject.getString("typology"));
					    requestDataHm.put("source"+i,""+jsonobject.getString("source"));
					    requestDataHm.put("currency"+i, ""+jsonobject.getString("currency"));
					    requestDataHm.put("fee"+i,""+jsonobject.getDouble("fee"));
					    requestDataHm.put("exchangeRate"+i,""+jsonobject.getDouble("exchangeRate"));
				    }
				}
	 		}
		}
	 	catch(Exception e)
		{
	 		Logger.log("Error in readJSONRequestData response  :" + res, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
	public static HashMap<String,String> parseBenfitResponse(String res)
	{
		HashMap<String, String> requestDataHm	= new HashMap<String, String>();
		
	 	try
	 	{
	 		JSONArray ary = new JSONArray(res);
	 		
			for (int i = 0; i < ary.length(); i++) 
			{
			    JSONObject jsonobject = ary.getJSONObject(i);
			    
			    requestDataHm.put("status", jsonobject.getString("status"));
			    if(null != requestDataHm.get("status") && !"".equals(requestDataHm.get("status")))
			    {
			    	if("1".equals(requestDataHm.get("status")))
			    	{
			    		requestDataHm.put("result", jsonobject.getString("result"));
			    		
			    		String  result = jsonobject.getString("result");
			    		
			    		String[] data = result.split("=");
			    		if(data.length > 0)
			    		{
			    			requestDataHm.put("paymentId", ""+data[1]);
			    		}
			    	}
			    	else
			    	{
		    		   requestDataHm.put("error", jsonobject.getString("error"));
					   requestDataHm.put("errorText", ""+jsonobject.getString("errorText"));
			    	}
			    }
			    else
			    {
			    	requestDataHm.put("result", "");
	    		    requestDataHm.put("error", "");
	    		    requestDataHm.put("errorText", "");
			    }
			  
			}			
		}
	 	catch(Exception e)
		{
	 		Logger.log("Error in readJSONRequestData response  :" + res, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}

	public HashMap<String,String> i2c_debitFundIntegration(ArrayList debitFundData)
	{
		String groupId 			= (String)debitFundData.get(0);
		String cardReferenceId  = (String)debitFundData.get(1);
		String amount 			= (String)debitFundData.get(2);
		String rgtn 			= (String)debitFundData.get(3);
		String customerUserId	= (String)debitFundData.get(4);
		String txnRefNo			= (String)debitFundData.get(5);
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String apiName			= "I2C_DEBIT_FUND";
		String status 			= "F";
		
		String responseCode = "",responseDesc = "",i2cTransId = "",i2cCustomerId = "";
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", id = "", userId = "", password = "";	

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in I2C_DEBIT_FUND getApiPropDetails()  ", "API_TransFastIntegrations.java","I2C_DEBIT_FUND", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("propMap : " + propMap , "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") 		 == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");   ///These values are comes from UI tool reqResDtls tool.
				id 				  = propMap.get("id") 				 == null ? "" : propMap.get("id"); 
	            userId 			  = propMap.get("userId") 			 == null ? "" : propMap.get("userId");
	            password 		  = propMap.get("password") 		 == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("I2C_DEBIT_FUND  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
					
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(id);	
			reqValueList.add(userId);	
			reqValueList.add(password);	
			reqValueList.add(cardReferenceId);	
			reqValueList.add(amount);
			reqValueList.add(txnRefNo);
	
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.INFO,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.CONF,groupId);
				
			// insert integration debitData
			ArrayList<String>	debitData = new ArrayList<String>();

			debitData.add(groupId);	//0
			debitData.add(customerUserId);	//1
			debitData.add(cardReferenceId);		//2
			debitData.add(amount);//3
			debitData.add(rgtn);//4
			debitData.add(api.getRequestBody());  //5
			debitData.add(status);	//6
			debitData.add("Y");	//7 isActive
			debitData.add("D");	//8 debit
			debitData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;
			
			try
			{
				insertResult = transIntCntrl.insertI2CDebitFund(debitData); 
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertI2CDebitFund()", "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.INFO,groupId);	
				}
				
				Logger.log("response :" + res, "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					String debitFundsResponse =  resultHM.get("debitFundsResponse");
			
					if(null != debitFundsResponse  && !"".equals(debitFundsResponse))
					{
						reqData = new ArrayList<String>();
						reqData.add(debitFundsResponse);
				
						Map<String,String> extraParamHm = trjsonp.readJSONRequestData(reqData);
				
					if(null != extraParamHm && extraParamHm.size() > 0)
						resultHM.putAll(extraParamHm);
					}
						
					responseCode	= resultHM.get("responseCode") == null ? "" : (String)resultHM.get("responseCode");		
					responseDesc	= resultHM.get("responseDesc") == null ? "" : (String)resultHM.get("responseDesc");
					
					if(!"".equals(responseCode) && "00".equals(responseCode))
					{
						i2cTransId		= resultHM.get("transId") == null ? "" : (String)resultHM.get("transId");		
						i2cCustomerId	= resultHM.get("customerId") == null ? "" : (String)resultHM.get("customerId");		
					}
				}
				
				Logger.log("parsedResponse responseCode :" + responseCode +"  responseDesc:"+responseDesc +":", "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.INFO,groupId);	

				int updateResult = -1;
					
				if("00".equals(responseCode))
					status = "S";
				else
					status = "F";
				
				debitData = new ArrayList<String>();
	
				debitData.add(groupId);//0 strGroupId
				debitData.add(customerUserId);//1 userId
				debitData.add(""+insertResult);//2 
				debitData.add(res); //3
				debitData.add(responseCode);//4
				debitData.add(responseDesc);//5
				debitData.add(status);//6
				debitData.add(i2cTransId);//7
				debitData.add(i2cCustomerId);//8
				debitData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 9 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateI2CDebitFund(debitData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateI2CDebitFund debitData : " + debitData, "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", t, Logger.CRITICAL, groupId);
				}
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "I2C_DEBIT_FUND", null, Logger.INFO,groupId);
		}
		
		respResult.put("responseCode",responseCode);	
		respResult.put("responseDesc",responseDesc);
		respResult.put("i2cTransId",i2cTransId);
		respResult.put("i2cCustomerId",i2cCustomerId);
		respResult.put("status",status);
		
		return respResult;
	}
	
	public HashMap<String,String> i2c_ReversalIntegration(ArrayList reversalData)
	{
		String groupId 			= (String)reversalData.get(0);
		String cardReferenceId  = (String)reversalData.get(1);
		String amount 			= (String)reversalData.get(2);
		String rgtn 			= (String)reversalData.get(3);
		String customerUserId	= (String)reversalData.get(4);
		String transId 			= (String)reversalData.get(5);
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String apiName			= "I2C_REVERSAL";
		String status 			= "F";
		
		String responseCode = "",responseDesc = "",i2cTransId = "",i2cCustomerId = "";
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", id = "", userId = "", password = "";	

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in I2C_DEBIT_FUND getApiPropDetails()  ", "API_TransFastIntegrations.java","I2C_REVERSAL", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("propMap : " + propMap , "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") 		 == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");   ///These values are comes from UI tool reqResDtls tool.
				id 				  = propMap.get("id") 				 == null ? "" : propMap.get("id"); 
	            userId 			  = propMap.get("userId") 			 == null ? "" : propMap.get("userId");
	            password 		  = propMap.get("password") 		 == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("I2C_DEBIT_FUND  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
					
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(id);	
			reqValueList.add(userId);	
			reqValueList.add(password);	
			reqValueList.add(cardReferenceId);	
			reqValueList.add(transId);
	
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.INFO,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.CONF,groupId);
				
			// insert integration debitData
			ArrayList<String>	debitData = new ArrayList<String>();

			debitData.add(groupId);	//0
			debitData.add(customerUserId);	//1
			debitData.add(cardReferenceId);		//2
			debitData.add(amount);//3
			debitData.add(rgtn);//4
			debitData.add(api.getRequestBody());  //5
			debitData.add(status);	//6
			debitData.add("Y");	//7 isActive
			debitData.add("R");	//8 debit
			debitData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;
			
			try
			{
				insertResult = transIntCntrl.insertI2CDebitFund(debitData); 
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertI2CDebitFund()", "API_TransFastIntegrations.java", "I2C_REVERSAL", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.INFO,groupId);	
				}
				
				Logger.log("response :" + res, "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					String debitFundsResponse =  resultHM.get("reversalResponse");
			
					if(null != debitFundsResponse  && !"".equals(debitFundsResponse))
					{
						reqData = new ArrayList<String>();
						reqData.add(debitFundsResponse);
				
						Map<String,String> extraParamHm = trjsonp.readJSONRequestData(reqData);
				
					if(null != extraParamHm && extraParamHm.size() > 0)
						resultHM.putAll(extraParamHm);
					}
						
					responseCode	= resultHM.get("responseCode") == null ? "" : (String)resultHM.get("responseCode");		
					responseDesc	= resultHM.get("responseDesc") == null ? "" : (String)resultHM.get("responseDesc");
					
					if(!"".equals(responseCode) && "00".equals(responseCode))
					{
						i2cTransId		= resultHM.get("transId") == null ? "" : (String)resultHM.get("transId");		
					}
				}
				
				Logger.log("parsedResponse responseCode :" + responseCode +"  responseDesc:"+responseDesc +":", "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.INFO,groupId);	

				int updateResult = -1;
					
				if("00".equals(responseCode))
					status = "S";
				else
					status = "F";
				
				debitData = new ArrayList<String>();
	
				debitData.add(groupId);//0 strGroupId
				debitData.add(customerUserId);//1 userId
				debitData.add(""+insertResult);//2 
				debitData.add(res); //3
				debitData.add(responseCode);//4
				debitData.add(responseDesc);//5
				debitData.add(status);//6
				debitData.add(i2cTransId);//7
				debitData.add(i2cCustomerId);//8
				debitData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 9 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateI2CDebitFund(debitData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateI2CDebitFund debitData : " + debitData, "API_TransFastIntegrations.java", "I2C_REVERSAL", t, Logger.CRITICAL, groupId);
				}
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "I2C_REVERSAL", null, Logger.INFO,groupId);
		}
		
		respResult.put("responseCode",responseCode);	
		respResult.put("responseDesc",responseDesc);
		respResult.put("i2cTransId",i2cTransId);
		respResult.put("status",status);
		
		return respResult;
	}

	public HashMap<String,String> benefitIntegration(ArrayList debitFundData)
	{
		String groupId 			= (String)debitFundData.get(0);
		String userId 			= (String)debitFundData.get(1);
		String amount  			= (String)debitFundData.get(2);
		String trackId 			= (String)debitFundData.get(3);
		String currencyCode 	= (String)debitFundData.get(4);
		String rgtn 			= (String)debitFundData.get(5);
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String apiName			= "BENIFIT_PAY";
		String status 			= "F";
		String benefitToken		="";
		
		String  trandata = "";
		//String TerminalResourcekey = "02644502497202644502497202644502";
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", id = "", action = "", password = "",terminalResourcekey = "" , responseURL = "", errorURL = "";	

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in I2C_DEBIT_FUND getApiPropDetails()  ", "API_TransFastIntegrations.java","BENIFIT_PAY_Integration", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("propMap : " + propMap , "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") 		 == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");   ///These values are comes from UI tool reqResDtls tool.
				id 				  = propMap.get("id") 				 == null ? "" : propMap.get("id"); 
				action 			  = propMap.get("action") 			 == null ? "" : propMap.get("action");
	            password 		  = propMap.get("password") 		 == null ? "" : propMap.get("password");
	            terminalResourcekey = propMap.get("terminalResourcekey") 		 == null ? "" : propMap.get("terminalResourcekey");
	            responseURL 	  = propMap.get("responseURL") 		 == null ? "" : propMap.get("responseURL");
	            errorURL 		  = propMap.get("errorURL") 		 == null ? "" : propMap.get("errorURL");
			}
			else
			{
				Logger.log("BENIFIT_PAY_Integration  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
					
			api.setReqPropertyMap(reqPropertyMap);	
			
			if (null != userId && !"".equals(userId))
			{
				try
				{
					benefitToken = transIntCntrl.getBenefitToken(groupId,userId);
				}
				catch(Throwable t)
				{	
					Logger.log("benefitToken: for userid "+userId+",rgtn-"+rgtn+",token-"+ benefitToken,"API_Transactions.java", "Transactions", t, Logger.CRITICAL,groupId);
				}
			}
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(amount);
			reqValueList.add(action);
			reqValueList.add(password);	
			reqValueList.add(id);	
			reqValueList.add(currencyCode);
			reqValueList.add(trackId);	
			reqValueList.add(responseURL);
			reqValueList.add(errorURL);
			if (null !=benefitToken && !"".equals(benefitToken) && !"null".equalsIgnoreCase(benefitToken))
			{
				reqValueList.add(benefitToken);//8
				reqValueList.add("FC");//9
			}
			else 
			{
				reqValueList.add("");//8
				reqValueList.add("");//9
			}
	
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.INFO,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.CONF,groupId);
			
			String encTransData = "";
			//encryption and json packet login
			BenefitPaymentRequestDTO bfpaymentDto = new BenefitPaymentRequestDTO();
			List<BenefitPaymentRequestDTO> payload = new ArrayList<>();
			bfpaymentDto.setId(id);
			try {
				
				encTransData = CryptoUtils.encryptBenefitAES(groupId, terminalResourcekey, api.getRequestBody());
			} 
			catch(Throwable t)
			{
				Logger.log("Error  while encrypting packet", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", t, Logger.CRITICAL, groupId);
			}
			
			bfpaymentDto.setTrandata(encTransData);
			payload.add(bfpaymentDto);
			
			ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
			String payloadAsStr ="";
			
			try 
			{
				 payloadAsStr = ow.writeValueAsString(payload);
			} 
			catch(Throwable t)
			{
				Logger.log("Error while converting json", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("latest : payloadAsStr :" + payloadAsStr+":", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.CONF,groupId);
			
			if(null != payloadAsStr && !"".equals(payloadAsStr))
				api.setRequestBody(payloadAsStr.toString().trim());
			
			Logger.log("latest : getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.CONF,groupId);
			
			// insert integration debitData
			ArrayList<String> txnData = new ArrayList<String>();

			txnData.add(groupId);	//0
			txnData.add(userId);	//1
			txnData.add(trackId);		//2
			txnData.add(amount);//3
			txnData.add(rgtn);//4
			txnData.add(api.getRequestBody());  //5
			txnData.add(status);	//6
			txnData.add("Y");	//7 isActive
			txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;
			
			try
			{
				insertResult = transIntCntrl.insertBenefitPay(txnData); 
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertBenefitPay()", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.INFO,groupId);	
				}
				
				Logger.log("response :" + res, "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{
					respResult = parseBenfitResponse(res);	
				}
				
				Logger.log("parsedResponse  resultHM:" +respResult+":", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.INFO,groupId);	
				
				String responseStatus = respResult.get("status") == null ? "" : respResult.get("status");
				
				String paymentId = "";
				if("1".equals(responseStatus))
				{
					paymentId = respResult.get("paymentId") == null ? "" : respResult.get("paymentId") ;
				}
				
				int updateResult = -1;
					
				if("1".equals(responseStatus))
					status = "S";
				else
					status = "F";
				
				txnData = new ArrayList<String>();
	
				txnData.add(groupId);//0 strGroupId
				txnData.add(userId);//1 userId
				txnData.add(""+insertResult);//2 
				txnData.add(res); //3
				txnData.add(paymentId);//4
				txnData.add(status);//5
				txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateBenefitPay(txnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateBenefitPay txnData : " + txnData, "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateResult:" +updateResult+":", "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.INFO,groupId);	

			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "BENIFIT_PAY_Integration", null, Logger.INFO,groupId);
		}
		
		return respResult;
	}
	
	
	public String benefitStatusIntegration(ArrayList debitFundData)
	{
		String groupId 			= (String)debitFundData.get(0);
		String userId 			= (String)debitFundData.get(1);
		String amount  			= (String)debitFundData.get(2);
		String trackId 			= (String)debitFundData.get(3);
		String currencyCode 	= (String)debitFundData.get(4);
		String rgtn 			= (String)debitFundData.get(5);
		String paymentId 		= (String)debitFundData.get(6);
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String apiName			= "BENEFIT_PAY_ENQUIRY";
		String status 			= "F";
		
		String  trandata = "";
		
		String res = "";
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
	
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", id = "", action = "", password = "",terminalResourcekey = "" , responseURL = "", errorURL = "";	
	
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in I2C_DEBIT_FUND getApiPropDetails()  ", "API_TransFastIntegrations.java","benefitStatusIntegration", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("propMap : " + propMap , "API_TransFastIntegrations.java", "benefitStatusPoc", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") 		 == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");  
				id 				  = propMap.get("id") 				 == null ? "" : propMap.get("id"); 
				action 			  = propMap.get("action") 			 == null ? "" : propMap.get("action");
				password 		  = propMap.get("password") 		 == null ? "" : propMap.get("password");
				terminalResourcekey = propMap.get("terminalResourcekey") 		 == null ? "" : propMap.get("terminalResourcekey");
			}
			else
			{
				Logger.log("benefitStatusPoc  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
					
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(amount);
			reqValueList.add(action);
			reqValueList.add(password);	
			reqValueList.add(id);	
			reqValueList.add(currencyCode);
			reqValueList.add(trackId);	
			reqValueList.add(paymentId);
	
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.INFO,groupId);
	
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.CONF,groupId);
			
			String encTransData = "";
			//encryption and json packet login
			com.api.remitGuru.webapi.entity.BenefitPaymentRequestDTO bfpaymentDto = new com.api.remitGuru.webapi.entity.BenefitPaymentRequestDTO();
			List<com.api.remitGuru.webapi.entity.BenefitPaymentRequestDTO> payload = new ArrayList<>();
			bfpaymentDto.setId(id);
			try {
				
				encTransData = CryptoUtils.encryptBenefitAES(groupId, terminalResourcekey, api.getRequestBody());
			} 
			catch(Throwable t)
			{
				Logger.log("Error  while encrypting packet", "API_TransFastIntegrations.java", "benefitStatusIntegration", t, Logger.CRITICAL, groupId);
			}
			
			bfpaymentDto.setTrandata(encTransData);
			payload.add(bfpaymentDto);
			
			ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
			String payloadAsStr ="";
			
			try 
			{
				 payloadAsStr = ow.writeValueAsString(payload);
			} 
			catch(Throwable t)
			{
				Logger.log("Error while converting json", "API_TransFastIntegrations.java", "benefitStatusIntegration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("latest : payloadAsStr :" + payloadAsStr+":", "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.CONF,groupId);
			
			if(null != payloadAsStr && !"".equals(payloadAsStr))
				api.setRequestBody(payloadAsStr.toString().trim());
			
			Logger.log("latest : getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.CONF,groupId);
			
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.INFO,groupId);	
			}
			
			Logger.log("response :" + res, "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.INFO,groupId);
			
			/*if(null != res && !"".equals(res))
			{
				try
				{
					res = RGUtil.decryptBenefitAES(terminalResourcekey, trandata);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in decryptBenefitAES  ", "benefitStatusIntegration.java","benefitStatusIntegration", t, Logger.CRITICAL, groupId);
				}
			}*/
			
			Logger.log("decrypted response :" + res, "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.INFO,groupId);	
			int updateResult = -1;
			ArrayList txnData = new ArrayList<String>();

			txnData.add(groupId);//0 strGroupId
			txnData.add(rgtn);//1
			txnData.add(paymentId);//2 
			txnData.add(payloadAsStr.toString().trim());//3
			txnData.add(res); //4
			txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
			
			try
			{
				updateResult = transIntCntrl.updateBenefitPayStatusResponse(txnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateBenefitPay txnData : " + txnData, "API_TransFastIntegrations.java", "benefitStatusIntegration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("updateResult:" +updateResult+":", "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.INFO,groupId);	
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "benefitStatusIntegration", null, Logger.INFO,groupId);
		}
		
		return res;
	}

	public HashMap<String,String> transfastStatusApi(String groupId,String tfPIN) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName	= "TRANSFAST_STATUS_INTEGRATION";
		
		String statusName = "", statusId ="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_STATUS_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_STATUS_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_STATUS_INTEGRATION   Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_STATUS_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfPIN);	
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_STATUS_INTEGRATION getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(res);
				
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);	
					
			statusName 	= resultHM.get("StatusName") == null ? "" :resultHM.get("StatusName");
			statusId 	= resultHM.get("StatusId") == null ? "" :resultHM.get("StatusId");
			
			Logger.log("statusName :" + statusName+ " statusId :" + statusId , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);	
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{
				ArrayList<String> tfData = new ArrayList<String>();
				
				tfData.add(groupId);//0 strGroupId
				tfData.add(tfPIN);//1
				tfData.add(res);//2
				tfData.add(statusId);//3
				tfData.add(statusName);//4

				try
				{
					updateResult = transIntCntrl.updateTransFastStatusRes(tfData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransFastStatusRes tfData : " + tfData, "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", t, Logger.CRITICAL, groupId);
				}
			}
			
			respResult.put("response",res);

			Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
		}		
		
		respResult.put("statusName", statusName);
		respResult.put("statusId", statusId);
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> transfastSendStatusApi(String groupId,String tfPIN,String sendCountryCode,String tfcustType) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName	= "TRANSFAST_STATUS_INTEGRATION";
		
		String statusName = "", statusId ="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_STATUS_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_STATUS_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_STATUS_INTEGRATION   Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if("INDIVIDUAL".equals(tfcustType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_P2P_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_STATUS_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfPIN);	
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add("-7");//1
			exrateData.add(tfPIN);//2
			exrateData.add(api.getRequestBody());//3
			exrateData.add("F");	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertInvoiceStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertInvoiceStatus()", "API_TransFastIntegrations.java", "transfastInvoiceStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertInvoiceStatus-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO, groupId);
			
			Logger.log("TRANSFAST_STATUS_INTEGRATION getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
				
			
			if(insertResult > 0)
			{
				
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
					
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				String invoiceStatus = "";
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);	
						
				statusName 	= resultHM.get("StatusName") == null ? "" :resultHM.get("StatusName");
				statusId 	= resultHM.get("StatusId") == null ? "" :resultHM.get("StatusId");
				respResult.put("Status",resultHM.get("StatusId") == null ? "" :  resultHM.get("StatusId"));
				respResult.put("StatusName",resultHM.get("StatusName") == null ? "" :  resultHM.get("StatusName"));
				invoiceStatus = resultHM.get("StatusName") == null ? "" :  resultHM.get("StatusName");
				
				Logger.log("statusName :" + statusName+ " statusId :" + statusId , "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);	
						
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(invoiceStatus);//5
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateInvoiceStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateInvoiceStatus: " + exrateData, "API_TransFastIntegrations.java", "transfastInvoiceStatus", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateInvoiceStatus - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);
	
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
			}
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "TRANSFAST_STATUS_INTEGRATION", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String transfastBankIntegration(String groupId,String recvCountryCode) 
	{
		String apiName	= "TRANSFAST_BANK_INTEGRATION";
		
		String res = "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_BANK_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_BANK_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_BANK_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_BANK_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);	
			
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.INFO,groupId);	
			}
					
			Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.INFO,groupId);
		}	
		
		return res;
	}
	
	public String transfastBankListTypeWiseIntegration(ArrayList<String> data) 
	{
		String apiName	= "TRANSFAST_BANK_INTEGRATION";
		
		String res = "";
		
		String groupId						= data.get(0) == null ? "" : data.get(0);
		String sendCountryCode				= data.get(1) == null ? "" : data.get(1);
		String recvCountryCode				= data.get(2) == null ? "" : data.get(2);
		String custType						= data.get(3) == null ? "" : data.get(3);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_BANK_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_BANK_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_BANK_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			try 
			{
				if("INDIVIDUAL".equals(custType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_P2P_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);	
			
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.INFO,groupId);	
			}
					
			Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_BANK_INTEGRATION", null, Logger.INFO,groupId);
		}	
		
		return res;
	}
	
	public String transFastCountryRateIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_GETRATES";
		String status 			= "F";
		String res = "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode	= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode	= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode	= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode	= exData.get(5) == null ? "" : exData.get(5);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GETRATES getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GETRATES  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GETRATES :", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);	
			reqValueList.add(sendCurrencyCode);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GETRATES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);	
			exrateData.add(sendCountryCode);
			exrateData.add(sendCurrencyCode);
			exrateData.add(recvCountryCode);
			exrateData.add(recvCurrencyCode);	
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("Y");	
			exrateData.add("-7");
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTrasnfastGetRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTrasnfastGetRate()", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//0 userId
					exrateData.add(""+insertResult);//0 insertResult
					exrateData.add(res);
					exrateData.add("S");
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateTrasnfastGetRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTrasnfastGetRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
		}		
		
		return res;
	}
	
	public String transfastBankBranchIntegration(String groupId,String bankId) 
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_BANK_BRANCH_INTEGRATION";
		
		String statusName = "", statusId ="",res="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_BANK_BRANCH_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_BANK_BRANCH_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_BANK_BRANCH_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_BANK_BRANCH_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_BANK_BRANCH_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_BANK_BRANCH_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_BANK_BRANCH_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(bankId);	
			
			api.setReqValueList(reqValueList);			
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TransFast_ExchangeRate getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_BANK_BRANCH_INTEGRATION", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_BANK_BRANCH_INTEGRATION", null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_BANK_BRANCH_INTEGRATION", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_BANK_BRANCH_INTEGRATION", null, Logger.INFO,groupId);
		}			
		return res;
	}
	
	public String transfastStateIntegration(String groupId,String recvCountryCode) 
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_STATE_INTEGRATION";
		
		String statusName = "", statusId ="",res="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_STATE_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_STATE_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_STATE_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_STATE_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvCountryCode);
			
			api.setReqValueList(reqValueList);
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_STATE_INTEGRATION getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);
			}
			
			Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);
		}
		return res;
	}
	
	public String transfastCitiesIntegration(String groupId,String recvCountryCode ,String stateId)
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_CITY_INTEGRATION";
		
		String statusName = "", statusId ="",res="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_CITY_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_CITY_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_CITY_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_CITY_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_CITY_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_CITY_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_CITY_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvCountryCode);
			reqValueList.add(stateId);
			
			api.setReqValueList(reqValueList);
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_CITY_INTEGRATION getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_CITY_INTEGRATION", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_CITY_INTEGRATION", null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_CITY_INTEGRATION", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_CITY_INTEGRATION", null, Logger.INFO,groupId);
		}
		return res;
	}
	
	public HashMap<String, String> modifySenderIdIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_SENDER_UPDATE";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String senderName		= exData.get(2) == null ? "" : exData.get(2);
		String address			= exData.get(3) == null ? "" : exData.get(3);
		String zipcode			= exData.get(4) == null ? "" : exData.get(4);
		String phoneMobile		= exData.get(5) == null ? "" : exData.get(5);
		String isIndividual		= exData.get(6) == null ? "" : exData.get(6);
		String countryISOCode	= exData.get(7) == null ? "" : exData.get(7);
		String nationalityISOCode = exData.get(8) == null ? "" : exData.get(8);
		String stateId			= exData.get(9) == null ? "" : exData.get(9);
		String cityId			= exData.get(10) == null ? "" : exData.get(10);
		String typeOfId			= exData.get(11) == null ? "" : exData.get(11);
		String idNumber			= exData.get(12) == null ? "" : exData.get(12);
		String idExpiryDate		= exData.get(13) == null ? "" : exData.get(13);
		String dateOfBirth 		= exData.get(14) == null ? "" : exData.get(14);
		String senderId			=exData.get(15) == null ? "" : exData.get(15);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","modifySenderIdIntegration", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", "modifySenderIdIntegration", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();										
			reqValueList.add(senderName);	
			reqValueList.add(address);	
			reqValueList.add(zipcode);	
			reqValueList.add(phoneMobile);	
			reqValueList.add(isIndividual);	
			reqValueList.add(countryISOCode);	
			reqValueList.add(nationalityISOCode);	
			reqValueList.add(stateId);	
			reqValueList.add(cityId);	
			reqValueList.add(typeOfId);	
			reqValueList.add(idNumber);	
			reqValueList.add(idExpiryDate);	
			reqValueList.add(dateOfBirth);
			reqValueList.add(senderId);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO,groupId);

			Logger.log("TransFast_ExchangeRate getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.CONF,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);	
			exrateData.add(userId);	
			exrateData.add(senderName);
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("Y");
			exrateData.add("M");// modify sender	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFSenderData(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFExchangeRate()", "API_TransFastIntegrations.java", "modifySenderIdIntegration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("SenderId",resultHM.get("SenderId") == null ? "" : resultHM.get("SenderId"));
				respResult.put("Name",resultHM.get("Name") == null ? "" :  resultHM.get("Name"));
				
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 trsId
					exrateData.add(res); //3
					exrateData.add(resultHM.get("SenderId") == null ? "" : resultHM.get("SenderId"));//4
					exrateData.add("S");//5
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateTFSenderData(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTFExchangeRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "modifySenderIdIntegration", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "modifySenderIdIntegration", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> validateCustomerNumberIntegration(String groupId, String userId, String mobileNo) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "VALIDATE_CUSTOMER_NUMBER";
		String status 			= "F";
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
						
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",userName ="",password ="", authToken="",clientId = "";			

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in VALIDATE_CUSTOMER_NUMBER getApiPropDetails()  ", "API_TransFastIntegrations.java","validateCustomerNumberIntegration", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
				clientId = propMap.get("clientId") == null ? "" : propMap.get("clientId");
			}
			else
			{
				Logger.log("VALIDATE_CUSTOMER_NUMBER  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = userName + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Authorization", "Basic "+ basicAuth);
			reqPropertyMap.put("X-IBM-Client-Id", clientId);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();										
			reqValueList.add(mobileNo);	// msisdnId
		
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO,groupId);

			Logger.log("VALIDATE_CUSTOMER_NUMBER getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.CONF,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.CONF,groupId);
				
			// insert integration  data 
			ArrayList<String> custData = new ArrayList<String>();

			custData.add(groupId);	
			custData.add(userId);	
			custData.add(mobileNo);
			custData.add(api.getRequestBody());	
			custData.add(status);	
			custData.add("Y");
			custData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertValidateCustomerNumberData(custData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertValidateCustomerNumberData()", "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("type",resultHM.get("type") == null ? "" : resultHM.get("type"));
				respResult.put("cpr",resultHM.get("cpr") == null ? "" :  resultHM.get("cpr"));
				respResult.put("responseCode",resultHM.get("responseCode") == null ? "" :  resultHM.get("responseCode"));
				respResult.put("responseMessage",resultHM.get("responseMessage") == null ? "" :  resultHM.get("responseMessage"));			
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
					custData = new ArrayList<String>();
		
					custData.add(groupId);//0 strGroupId
					custData.add(userId);//1 userId
					custData.add(mobileNo);//2 mobileNo
					custData.add(""+insertResult);//3 vdCustId
					custData.add(res); //4
					custData.add(resultHM.get("type") == null ? "" : resultHM.get("type"));//5
					custData.add(resultHM.get("cpr") == null ? "" : resultHM.get("cpr"));//6
					custData.add(resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode"));//7
					custData.add(resultHM.get("responseMessage") == null ? "" : resultHM.get("responseMessage"));//8
					custData.add("S");//9
					custData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateValidateCustomerNumberData(custData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateValidateCustomerNumberData exrateData : " + custData, "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "validateCustomerNumberIntegration", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	public HashMap<String, String> getPayInvoiceIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_GET_PAYINVOICE";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String tfpin			= exData.get(2) == null ? "" : exData.get(2);
		String recvCountryCode	= exData.get(3) == null ? "" : exData.get(3);
		String paymentMode		= exData.get(4) == null ? "" : exData.get(4);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="",cashPickUpNameMatchPer="0";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastGetPayInvoice", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				cashPickUpNameMatchPer 	= propMap.get("cashPickUpNameMatchPer") == null ? "0.0" : propMap.get("cashPickUpNameMatchPer");
			}
			else
			{
				Logger.log("getPayInvoiceIntegration  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if(!"".equals(recvCountryCode) && !"".equals(paymentMode))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentMode+ "_"+propReceiveApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for getPayInvoiceIntegration :", "API_TransFastIntegrations.java", "transfastGetPayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfpin);	
					
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getPayInvoiceIntegration getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(tfpin);//2
			exrateData.add("GET");//3
			exrateData.add(api.getRequestBody());//4
			exrateData.add(status);	//5
			exrateData.add("-7");	//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertgetPayInvoice(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertgetPayInvoice()", "API_TransFastIntegrations.java", "transfastGetPayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);	
				}
				
				Logger.log("getPayInvoiceIntegration Response :" + res, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
				
				if (null !=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);	
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					
					String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
					String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");

					if (!"".equals(businessError) || !"".equals(dataValidationError))
					{
						String businessErrorDesc="", dataValidationErrorDesc="";
						
						if(!"".equals(businessError))
						{
							try 
							{
								JSONArray ary = new JSONArray(businessError);
							
								for (int i = 0; i < ary.length(); i++) 
								{
									JSONObject jsonobject = ary.getJSONObject(0);
									
									ArrayList<String> reqJsonData = new ArrayList<String>();
									
									reqJsonData.add(jsonobject.toString());
								
									com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
									Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
												
									Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
									
									businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
								
									respResult.put("businessError",businessErrorDesc);
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastGetPayInvoice", t, Logger.CRITICAL, groupId);
							}
						
							Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);

						}
						
						if(!"".equals(dataValidationError))
						{
							try 
							{
								JSONArray ary = new JSONArray(dataValidationError);
							
								for (int i = 0; i < ary.length(); i++) 
								{
									JSONObject jsonobject = ary.getJSONObject(0);
									
									ArrayList<String> reqJsonData = new ArrayList<String>();
									
									reqJsonData.add(jsonobject.toString());
								
									com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
									Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
												
									Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
									
									dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
								
									respResult.put("dataValidationError",dataValidationErrorDesc);
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastGetPayInvoice", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
						}
					}
					else
					{
						respResult.put("TfPin",resultHM.get("TfPin") == null ? "" :resultHM.get("TfPin") );
						respResult.put("AgentBranchId",resultHM.get("AgentBranchId")== null ? "" :resultHM.get("AgentBranchId") );
						respResult.put("Status",resultHM.get("Status")== null ? "" :resultHM.get("Status") );
						respResult.put("StatusName",resultHM.get("StatusName")== null ? "" :resultHM.get("StatusName") );
						respResult.put("TransactionDate",resultHM.get("TransactionDate")== null ? "" :resultHM.get("TransactionDate") );
						respResult.put("ReceiveCurrencyIsoCode",resultHM.get("ReceiveCurrencyIsoCode")== null ? "" :resultHM.get("ReceiveCurrencyIsoCode") );
						respResult.put("ReceiveAmount",resultHM.get("ReceiveAmount")== null ? "" :resultHM.get("ReceiveAmount"));
						respResult.put("SendAmount",resultHM.get("SendAmount")== null ? "" :resultHM.get("SendAmount"));
						respResult.put("PayoutBranchId",resultHM.get("PayoutBranchId")== null ? "" :resultHM.get("PayoutBranchId") );
						respResult.put("ExchangeRate",resultHM.get("ExchangeRate")== null ? "" :resultHM.get("ExchangeRate"));//10
						respResult.put("PaymentModeId",resultHM.get("PaymentModeId")== null ? "" :resultHM.get("PaymentModeId") );
						respResult.put("PaymentModeName",resultHM.get("PaymentModeName")== null ? "" :resultHM.get("PaymentModeName") );
						respResult.put("AccountNumber",resultHM.get("AccountNumber")== null ? "" :resultHM.get("AccountNumber") );
						respResult.put("BankName",resultHM.get("BankName")== null ? "" :resultHM.get("BankName") );
						respResult.put("BankBranch",resultHM.get("BankBranch")== null ? "" :resultHM.get("BankBranch") );
						respResult.put("SenderFullName",resultHM.get("SenderFullName")== null ? "" :resultHM.get("SenderFullName") );
						respResult.put("SenderId",resultHM.get("SenderId") == null ? "" :resultHM.get("SenderId") );
						respResult.put("SenderIDNumber",resultHM.get("SenderIDNumber")== null ? "" :resultHM.get("SenderIDNumber") );
						respResult.put("SenderIDType",resultHM.get("SenderIDType")== null ? "" :resultHM.get("SenderIDType") );
						respResult.put("SenderAddress",resultHM.get("SenderAddress")== null ? "" :resultHM.get("SenderAddress") );//20
						respResult.put("SenderIDDateExpiry",resultHM.get("SenderIDDateExpiry")== null ? "" :resultHM.get("SenderIDDateExpiry") );
						respResult.put("SenderDateofBirth",resultHM.get("SenderDateofBirth")== null ? "" :resultHM.get("SenderDateofBirth") );
						respResult.put("SenderCityId",resultHM.get("SenderCityId")== null ? "" :resultHM.get("SenderCityId"));
						respResult.put("SenderCityName",resultHM.get("SenderCityName")== null ? "" :resultHM.get("SenderCityName") );
						respResult.put("SenderStateId",resultHM.get("SenderStateId")== null ? "" :resultHM.get("SenderStateId") );
						respResult.put("TfPSenderStateNamein",resultHM.get("TfPSenderStateNamein")== null ? "" :resultHM.get("SenderStateName") );
						respResult.put("SenderCountryIsoCode",resultHM.get("SenderCountryIsoCode")== null ? "" :resultHM.get("SenderCountryIsoCode") );
						respResult.put("SenderCountryName",resultHM.get("SenderCountryName")== null ? "" :resultHM.get("SenderCountryName") );
						respResult.put("SenderPhoneMobile",resultHM.get("SenderPhoneMobile")== null ? "" :resultHM.get("SenderPhoneMobile") );
						respResult.put("ReceiverFullName",resultHM.get("ReceiverFullName")== null ? "" :resultHM.get("ReceiverFullName") );//30
						respResult.put("ReceiverCountryIsoCode",resultHM.get("ReceiverCountryIsoCode")== null ? "" :resultHM.get("ReceiverCountryIsoCode") );
						respResult.put("ReceiverCountryName",resultHM.get("ReceiverCountryName")== null ? "" :resultHM.get("ReceiverCountryName") );
						respResult.put("ReceiverStateId",resultHM.get("ReceiverStateId")== null ? "" :resultHM.get("ReceiverStateId") );
						respResult.put("ReceiverStateName",resultHM.get("ReceiverStateName")== null ? "" :resultHM.get("ReceiverStateName") );
						respResult.put("ReceiverCityId",resultHM.get("ReceiverCityId")== null ? "" :(resultHM.get("ReceiverCityId")) );
						respResult.put("ReceiverCityName",resultHM.get("ReceiverCityName")== null ? "" :resultHM.get("ReceiverCityName") );
						respResult.put("ReceiverAddress",resultHM.get("ReceiverAddress")== null ? "" :resultHM.get("ReceiverAddress") );
						respResult.put("ReceiverPhoneMobile",resultHM.get("ReceiverPhoneMobile")== null ? "" :resultHM.get("ReceiverPhoneMobile") );
						respResult.put("ReceiverPhoneHome",resultHM.get("ReceiverPhoneHome")== null ? "" :resultHM.get("ReceiverPhoneHome") );
						respResult.put("PurposeOfRemittanceId",resultHM.get("PurposeOfRemittanceId")== null ? "" :resultHM.get("PurposeOfRemittanceId") );//40
						respResult.put("PurposeOfRemittanceDesc",resultHM.get("PurposeOfRemittanceDesc")== null ? "" :resultHM.get("PurposeOfRemittanceDesc") );//41
						respResult.put("SourceOfFunds",resultHM.get("SourceOfFunds")== null ? "" :resultHM.get("SourceOfFunds") );
						respResult.put("ReceiverNationalityIsoCode",resultHM.get("ReceiverNationalityIsoCode")== null ? "" :resultHM.get("ReceiverNationalityIsoCode") );
						respResult.put("CommAmountLocal",resultHM.get("CommAmountLocal")== null ? "" :resultHM.get("CommAmountLocal") );
						respResult.put("ReceiverIsIndividual",resultHM.get("ReceiverIsIndividual")== null ? "" :resultHM.get("ReceiverIsIndividual") );
						respResult.put("SenderIsIndividual",resultHM.get("SenderIsIndividual")== null ? "" :resultHM.get("SenderIsIndividual") );
						respResult.put("SenderNationalityIsoCode",resultHM.get("SenderNationalityIsoCode")== null ? "" :resultHM.get("SenderNationalityIsoCode") );
						respResult.put("SenderStateName",resultHM.get("SenderStateName")== null ? "" :resultHM.get("SenderStateName") );

					}
					
					String txnStatus=resultHM.get("StatusName") == null ? "" :  resultHM.get("StatusName");
					status = "S";
					int updateResult = -1;
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(txnStatus);
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updategetPayInvoice(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTFExchangeRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "transfastGetPayInvoice", t, Logger.CRITICAL, groupId);
					}
					
					if ("DTBK".equalsIgnoreCase(groupId) || "BCP".equalsIgnoreCase(groupId))
					{
						String recvFullName = resultHM.get("ReceiverFullName")== null ? "" :resultHM.get("ReceiverFullName");
						
						if (null != recvFullName && !"".equalsIgnoreCase(recvFullName))
						{
							//get Registered Customer Name 
							ArrayList<String[]> senderDtls = new ArrayList<String[]>();
							RGUserController usrCntrl = new RGUserController();
							String senderName="";
							
							try
							{
								senderDtls  = usrCntrl.getSenderDetails(groupId, "", userId);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getSenderDetails()  ", "API_Transactions.java","transfastGetPayInvoice", t, Logger.CRITICAL, groupId);
							}
							
							if(senderDtls != null && senderDtls.size() > 0)
							{	
								String [] temp	= (String [])senderDtls.get(0);	
								senderName 	= temp[0]+ " " +temp[2];
							}
							
							double matchThreshHold = Double.parseDouble(cashPickUpNameMatchPer);
							double matchPercent = 0.0;
							
							try
							{
								matchPercent = com.api.remitGuru.component.util.NameMatch.getMaxPercentMatch(recvFullName,senderName);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getMaxPercentMatch()  ", "API_Transactions.java","transfastGetPayInvoice", t, Logger.CRITICAL, groupId);
							}
							
							if (matchPercent<matchThreshHold)
							{
								respResult.put("nameMatch","false");
							}
							else
							{
								respResult.put("nameMatch","true");
							}
						}
					}
					
					Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
				}
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastGetPayInvoice", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	public HashMap<String, String> downloadedInvoices (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_DOWNLOAD_INVOICES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String paymentMode					= exData.get(2) == null ? "" : exData.get(2).trim();
		String asExcelFile					= exData.get(3) == null ? "" : exData.get(3);
		String includeDownloadedInvoices	= exData.get(4) == null ? "" : exData.get(4);
		String invoicesDownloadLimit 		= exData.get(5) == null ? "" : exData.get(5);
		String recvCountryCode 				= exData.get(6) == null ? "" : exData.get(6);
		String paymentName	 				= exData.get(7) == null ? "" : exData.get(7);
		String downloadType					= "PUT";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(true);
			api.setOutputStreamRequired(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_DOWNLOAD_INVOICES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastdownloadedInvoices", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_DOWNLOAD_INVOICES Api  properties not found", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if(!"".equals(recvCountryCode) && !"".equals(paymentName))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentName+ "_"+propReceiveApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
				}
				
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_PUT_PAYINVOICE :", "API_TransFastIntegrations.java", "transfastPutPayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(includeDownloadedInvoices);
			if ("C2".equalsIgnoreCase(paymentMode))
			{
				reqValueList.add("C");
			}
			else
			{
				reqValueList.add(paymentMode);
			}
			reqValueList.add(invoicesDownloadLimit);
					
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			reqPropertyMap.put("Content-Length", ""+api.getRequestBody().getBytes().length);
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(paymentMode);//2
			exrateData.add(includeDownloadedInvoices);//3
			exrateData.add(invoicesDownloadLimit);//4
			exrateData.add(api.getRequestBody());//5
			exrateData.add(status);	//6
			exrateData.add(downloadType);	//7
			exrateData.add(recvCountryCode);	//8 recvCountryCode
			exrateData.add(paymentName);	//9 paymentName
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertDownloadedInvoices(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertDownloadedInvoices()", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertDownloadedInvoices-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_DOWNLOAD_INVOICES - Res :" + res, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("Invoices",resultHM.get("Invoices") == null ? "" : resultHM.get("Invoices") );
				respResult.put("NoOfDownloadedTransactions",resultHM.get("NoOfDownloadedTransactions") == null ? "0" : resultHM.get("NoOfDownloadedTransactions") );
				respResult.put("NoOfRemainingTransactions",resultHM.get("NoOfRemainingTransactions") == null ? "0" :  resultHM.get("NoOfRemainingTransactions"));
				
				
				String noOfDownloadedTransactions	=resultHM.get("NoOfDownloadedTransactions") == null ? "0" : resultHM.get("NoOfDownloadedTransactions");
				String noOfRemainingTransactions	=resultHM.get("NoOfRemainingTransactions") == null ? "0" :  resultHM.get("NoOfRemainingTransactions");
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(noOfDownloadedTransactions);//5
					exrateData.add(noOfRemainingTransactions);//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateDownloadedInvoices(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateDownloadedInvoices: " + exrateData, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateDownloadedInvoices - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_DOWNLOAD_INVOICES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> customercareComplaintsIntegration (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_CUSTOMERCARE_COMPLAINTS";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String tfPin						= exData.get(2) == null ? "" : exData.get(2);
		String description					= exData.get(3) == null ? "" : exData.get(3);
		String errorCode					= exData.get(4) == null ? "" : exData.get(4);
		String transferType					= exData.get(5) == null ? "" : exData.get(5);
		String sendCountryCode				= exData.get(6) == null ? "" : exData.get(6);
		String recvCountryCode				= exData.get(7) == null ? "" : exData.get(7);
		String paymentMode					= exData.get(8) == null ? "" : exData.get(8);
		
		if("SEND".equals(transferType))
		{
			apiName						= "TRANSFAST_SEND_CUSTOMERCARE_COMPLAINTS";
		}
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_CUSTOMERCARE_COMPLAINTS getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastCustomercareComplaints", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_CUSTOMERCARE_COMPLAINTS Api  properties not found", "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				
				if("SEND".equals(transferType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
				}
				else
				{
					
					if(!"".equals(recvCountryCode) && !"".equals(paymentMode))
					{
						authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentMode+ "_"+propReceiveApiName);
					}
					else
					{
						authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
					}
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_CUSTOMERCARE_COMPLAINTS :", "API_TransFastIntegrations.java", "transfastCustomercareComplaints", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfPin);
			reqValueList.add(description);
			reqValueList.add(errorCode);
					
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_CUSTOMERCARE_COMPLAINTS getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_CUSTOMERCARE_COMPLAINTS getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_CUSTOMERCARE_COMPLAINTS getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(tfPin);//2
			exrateData.add(description);//3
			exrateData.add(errorCode);//4
			exrateData.add(api.getRequestBody());//5
			exrateData.add(status);	//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			exrateData.add(transferType);	//6
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertCustomercareComplaints(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertCustomercareComplaints()", "API_TransFastIntegrations.java", "transfastCustomercareComplaints", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertCustomercareComplaints - insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_CUSTOMERCARE_COMPLAINTS - Res :" + res, "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("TRANSFAST_CUSTOMERCARE_COMPLAINTS - ParsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO,groupId);	
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
					}
				}
				else
				{
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					respResult.put("AgencyId",resultHM.get("AgencyId") == null ? "" : resultHM.get("AgencyId") );
					respResult.put("ReceiverId",resultHM.get("ReceiverId") == null ? "" : resultHM.get("ReceiverId") );
					respResult.put("CreationDate",resultHM.get("CreationDate") == null ? "" :  resultHM.get("CreationDate"));
					respResult.put("CashierId",resultHM.get("CashierId") == null ? "" : resultHM.get("CashierId") );
					respResult.put("Description",resultHM.get("Description") == null ? "" :  resultHM.get("Description"));
					respResult.put("TransmitFlag",resultHM.get("TransmitFlag") == null ? "" : resultHM.get("TransmitFlag") );
					respResult.put("Id",resultHM.get("Id") == null ? "" :  resultHM.get("Id"));
					respResult.put("PetitionType",resultHM.get("PetitionType") == null ? "" : resultHM.get("PetitionType") );
					respResult.put("TfPin",resultHM.get("TfPin") == null ? "" :  resultHM.get("TfPin"));
				}
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateCustomercareComplaints(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateCustomercareComplaints: " + exrateData, "API_TransFastIntegrations.java", "transfastCustomercareComplaints", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateCustomercareComplaints - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_CUSTOMERCARE_COMPLAINTS - final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastCustomercareComplaints", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getdownloadedInvoices (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_DOWNLOAD_INVOICES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String modeOfPayment				= exData.get(2) == null ? "" : exData.get(2);
		String downloadType 				= "GET";
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_DOWNLOAD_INVOICES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastdownloadedInvoices", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_DOWNLOAD_INVOICES Api  properties not found", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_DOWNLOAD_INVOICES :", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(modeOfPayment);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_DOWNLOAD_INVOICES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_GET_DOWNLOAD_INVOICES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_DOWNLOAD_INVOICES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(modeOfPayment);//2
			exrateData.add("");//3-includeDownloadedInvoices
			exrateData.add("");//4-invoicesDownloadLimit
			exrateData.add(api.getRequestBody());//5
			exrateData.add(status);	//6
			exrateData.add(downloadType);	//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertDownloadedInvoices(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertDownloadedInvoices()", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertDownloadedInvoices-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_GET_DOWNLOAD_INVOICES - Res :" + res, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("Invoices",resultHM.get("Invoices") == null ? "" : resultHM.get("Invoices") );
				respResult.put("NoOfDownloadedTransactions",resultHM.get("NoOfDownloadedTransactions") == null ? "" : resultHM.get("NoOfDownloadedTransactions") );
				respResult.put("NoOfRemainingTransactions",resultHM.get("NoOfRemainingTransactions") == null ? "" :  resultHM.get("NoOfRemainingTransactions"));
				
				
				String noOfDownloadedTransactions	=resultHM.get("NoOfDownloadedTransactions") == null ? "" : resultHM.get("NoOfDownloadedTransactions");
				String noOfRemainingTransactions	=resultHM.get("NoOfRemainingTransactions") == null ? "" :  resultHM.get("NoOfRemainingTransactions");
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(noOfDownloadedTransactions);//5 - Blank for DownloadType-GET
					exrateData.add(noOfRemainingTransactions);//6 Blank for DownloadType-GET
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateDownloadedInvoices(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateDownloadedInvoices: " + exrateData, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateDownloadedInvoices - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_DOWNLOAD_INVOICES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getInvoiceStatus (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_INVOICE_STATUS";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String tfpin						= exData.get(2) == null ? "" : exData.get(2);
		String recvCountryCode				= exData.get(3) == null ? "" : exData.get(3);
		String paymentMode					= exData.get(4) == null ? "" : exData.get(4);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_INVOICE_STATUS getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastInvoiceStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_INVOICE_STATUS Api  properties not found", "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				
				if(!"".equals(recvCountryCode) && !"".equals(paymentMode))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentMode+ "_"+propReceiveApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_INVOICE_STATUS :", "API_TransFastIntegrations.java", "transfastInvoiceStatus", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfpin);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_INVOICE_STATUS getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_GET_INVOICE_STATUS getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_INVOICE_STATUS getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(tfpin);//2
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertInvoiceStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertInvoiceStatus()", "API_TransFastIntegrations.java", "transfastInvoiceStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertInvoiceStatus-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_GET_INVOICE_STATUS - Res :" + res, "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				
				respResult.put("Invoice",resultHM.get("Invoice") == null ? "" : resultHM.get("Invoice") );
				respResult.put("OutStatus",resultHM.get("Status") == null ? "" : resultHM.get("Status") );
				
				String invoiceStatus = "";
				String invoice = resultHM.get("Invoice") == null ? "" : resultHM.get("Invoice");
				
				if(!"".equals(invoice))
				{
					reqData = new ArrayList<String>();
					
					reqData.add(invoice);
					
					resultHM = trjsonp.readJSONRequestData(reqData);
					
					respResult.put("TfPin",resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin") );
					respResult.put("Status",resultHM.get("Status") == null ? "" :  resultHM.get("Status"));
					respResult.put("StatusName",resultHM.get("StatusName") == null ? "" :  resultHM.get("StatusName"));
					invoiceStatus = resultHM.get("StatusName") == null ? "" :  resultHM.get("StatusName");
				}
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(invoiceStatus);//5
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateInvoiceStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateInvoiceStatus: " + exrateData, "API_TransFastIntegrations.java", "transfastInvoiceStatus", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateInvoiceStatus - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_INVOICE_STATUS- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastInvoiceStatus", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> putPayInvoiceIntegration (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_PUT_PAYINVOICE";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String tfpin						= exData.get(2) == null ? "" : exData.get(2);
		String recvCountryCode				= exData.get(3) == null ? "" : exData.get(3);
		String recvCurrencyCode				= exData.get(4) == null ? "" : exData.get(4);
		String recvModeCode					= exData.get(5) == null ? "" : exData.get(5);
		String paymentMode					= exData.get(6) == null ? "" : exData.get(6);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_PUT_PAYINVOICE getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastPutPayInvoice", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_PUT_PAYINVOICE Api  properties not found", "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if(!"".equals(recvCountryCode) && !"".equals(paymentMode))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentMode+ "_"+propReceiveApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_PUT_PAYINVOICE :", "API_TransFastIntegrations.java", "transfastPutPayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			if ("DC".equalsIgnoreCase(recvModeCode) || "MW".equalsIgnoreCase(recvModeCode))
			{
				reqValueList.add(tfpin);
				reqValueList.add(recvCurrencyCode);
				reqValueList.add(recvCountryCode);
			}
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_PUT_PAYINVOICE getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_PUT_PAYINVOICE getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_PUT_PAYINVOICE getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); 				//0	
			exrateData.add(userId);					//1
			exrateData.add(tfpin);					//2
			exrateData.add(recvCurrencyCode);		//3
			exrateData.add(recvCountryCode);		//4
			exrateData.add(recvModeCode);			//5
			exrateData.add(api.getRequestBody());	//6
			exrateData.add(status);					//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertPutPayInvoice(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertPutPayInvoice()", "API_TransFastIntegrations.java", "transfastPutPayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertPutPayInvoice-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_GET_INVOICE_STATUS - Res :" + res, "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO,groupId);	
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					respResult.put("apiResponse",res);
					
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updatePutPayInvoice(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updatePutPayInvoice: " + exrateData, "API_TransFastIntegrations.java", "transfastPutPayInvoice", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updatePutPayInvoice - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_PUT_PAYINVOICE- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public int updateTransfastReceiveInvoice (String groupId,String res,String credentialMode)
	{
		TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
		int updateResult=-1;
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				JSONArray ary = new JSONArray(res);
										
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(jsonobject.toString());
				
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
								
					Logger.log("parsed map : " + resultHM, "API_TransFastIntegrations.java", "transfastReceivePutInvoiceDownload", null, Logger.INFO,groupId);
					
					ArrayList txnData = new ArrayList();
					
					updateResult=-1;
					
					String 	tfpin = resultHM.get("TfPin")== null ? "" : resultHM.get("TfPin");
					String paymentModeId = resultHM.get("PaymentModeId") == null ? "" : resultHM.get("PaymentModeId").trim();
					
					if(!"2".equals(paymentModeId))
					{
						ArrayList tfpinExists=new ArrayList();
						
						TransFastIntegrationsController tfCnt= new TransFastIntegrationsController();
						
						try
						{
							tfpinExists = tfCnt.checkTransfastReceiveTxnExist(groupId, tfpin);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling checkTransfastReceiveTxnExist: " + txnData, "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL, groupId);
						}
						
						if(null != tfpinExists && tfpinExists.size() > 0)
						{
							Logger.log("Transction already Exist tfpin : " + tfpin+ " paymentModeId :"+paymentModeId, "API_TransFastIntegrations.java", "transfastReceivePutInvoiceDownload", null, Logger.INFO,groupId);
							continue;
						}
					}
					
					txnData.add(groupId);
					txnData.add(tfpin);
					txnData.add(resultHM.get("AgentBranchId")			== null ? "" : resultHM.get("AgentBranchId") );
					txnData.add(resultHM.get("Status")					== null ? "" : resultHM.get("Status") );
					txnData.add(resultHM.get("StatusName")				== null ? "" : resultHM.get("StatusName") );
					txnData.add(resultHM.get("TransactionDate")			== null ? "" : resultHM.get("TransactionDate") );
					txnData.add(resultHM.get("ReceiveCurrencyIsoCode")	== null ? "" : resultHM.get("ReceiveCurrencyIsoCode") );
					txnData.add(resultHM.get("ReceiveAmount")			== null ? "" : resultHM.get("ReceiveAmount"));
					txnData.add(resultHM.get("SendAmount")				== null ? "" : resultHM.get("SendAmount") );
					txnData.add(resultHM.get("PayoutBranchId")			== null ? "" : resultHM.get("PayoutBranchId") );
					txnData.add(resultHM.get("ExchangeRate")			== null ? "" : resultHM.get("ExchangeRate") );//10
					txnData.add(resultHM.get("PaymentModeId")			== null ? "" : resultHM.get("PaymentModeId") );
					txnData.add(resultHM.get("PaymentModeName")			== null ? "" : resultHM.get("PaymentModeName") );
					txnData.add(resultHM.get("AccountNumber")			== null ? "" : resultHM.get("AccountNumber") );
					txnData.add(resultHM.get("BankName")				== null ? "" : resultHM.get("BankName") );
					txnData.add(resultHM.get("BankBranch")				== null ? "" : resultHM.get("BankBranch") );
					txnData.add(resultHM.get("SenderFullName")			== null ? "" : resultHM.get("SenderFullName") );
					txnData.add(resultHM.get("SenderId") 				== null ? "" : resultHM.get("SenderId") );
					txnData.add(resultHM.get("SenderIDNumber")			== null ? "" : resultHM.get("SenderIDNumber") );
					txnData.add(resultHM.get("SenderIDType")			== null ? "" : resultHM.get("SenderIDType") );
					txnData.add(resultHM.get("SenderAddress")			== null ? "" : resultHM.get("SenderAddress") );//20
					txnData.add(resultHM.get("SenderIDDateExpiry")		== null ? "" : resultHM.get("SenderIDDateExpiry") );
					txnData.add(resultHM.get("SenderDateofBirth")		== null ? "" : resultHM.get("SenderDateofBirth") );
					txnData.add(resultHM.get("SenderCityId")			== null ? "" : resultHM.get("SenderCityId") );
					txnData.add(resultHM.get("SenderCityName")			== null ? "" : resultHM.get("SenderCityName") );
					txnData.add(resultHM.get("SenderStateId")			== null ? "" : resultHM.get("SenderStateId") );
					txnData.add(resultHM.get("SenderStateName")			== null ? "" : resultHM.get("SenderStateName") );
					txnData.add(resultHM.get("SenderCountryIsoCode")	== null ? "" : resultHM.get("SenderCountryIsoCode") );
					txnData.add(resultHM.get("SenderCountryName")		== null ? "" : resultHM.get("SenderCountryName") );
					txnData.add(resultHM.get("SenderPhoneMobile")		== null ? "" : resultHM.get("SenderPhoneMobile") );
					txnData.add(resultHM.get("ReceiverFullName")		== null ? "" : resultHM.get("ReceiverFullName") );//30
					txnData.add(resultHM.get("ReceiverCountryIsoCode")	== null ? "" : resultHM.get("ReceiverCountryIsoCode") );
					txnData.add(resultHM.get("ReceiverCountryName")		== null ? "" : resultHM.get("ReceiverCountryName") );
					txnData.add(resultHM.get("ReceiverStateId")			== null ? "" : resultHM.get("ReceiverStateId") );
					txnData.add(resultHM.get("ReceiverStateName")		== null ? "" : resultHM.get("ReceiverStateName") );
					txnData.add(resultHM.get("ReceiverCityId")			== null ? "" : resultHM.get("ReceiverCityId") );
					txnData.add(resultHM.get("ReceiverCityName")		== null ? "" : resultHM.get("ReceiverCityName") );
					txnData.add(resultHM.get("ReceiverAddress")			== null ? "" : resultHM.get("ReceiverAddress") );
					txnData.add(resultHM.get("ReceiverPhoneMobile")		== null ? "" : resultHM.get("ReceiverPhoneMobile") );
					txnData.add(resultHM.get("ReceiverPhoneHome")		== null ? "" : resultHM.get("ReceiverPhoneHome") );
					txnData.add(resultHM.get("PurposeOfRemittanceId")	== null ? "" : resultHM.get("PurposeOfRemittanceId") );//40
					txnData.add(resultHM.get("PurposeOfRemittanceDesc")	== null ? "" : resultHM.get("PurposeOfRemittanceDesc") );//41
					txnData.add(resultHM.get("SourceOfFunds")			== null ? "" : resultHM.get("SourceOfFunds") );
					txnData.add(resultHM.get("SenderIsIndividual")		== null ? "" : resultHM.get("SenderIsIndividual") );
					txnData.add(resultHM.get("ReceiverIsIndividual")	== null ? "" : resultHM.get("ReceiverIsIndividual") );
					txnData.add(resultHM.get("PayeeBankID")				== null ? "" : resultHM.get("PayeeBankID") );//45
					txnData.add("-7");//46
					txnData.add(credentialMode);//47
					txnData.add(resultHM.get("SenderNationalityIsoCode")== null ? "" : resultHM.get("SenderNationalityIsoCode") );//48
					txnData.add(resultHM.get("CommAmountLocal")== null ? "" : resultHM.get("CommAmountLocal") );//49
					txnData.add(resultHM.get("ReceiverNationalityIsoCode")== null ? "" : resultHM.get("ReceiverNationalityIsoCode") );//50
					txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //51
					
					try
					{
						updateResult = transIntCntrl.updateTransfastReceiveInvoiceTransactions(txnData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransfastReceiveInvoiceTransactions: " + txnData, "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL, groupId);
					}	
					
					Logger.log("TFPIN:" + tfpin+",UpdateStatus:"+updateResult, "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", null, Logger.INFO,groupId);
					
					//Acknowledge the download 
					if (updateResult>0 && ("C".equalsIgnoreCase(paymentModeId) || "G".equalsIgnoreCase(paymentModeId)))
					{
						ArrayList<String> tpData = new ArrayList<String>();
						
						HashMap<String, String> rateResponse = new HashMap<>();
						String recvCountryCode	=resultHM.get("ReceiverCountryIsoCode")	== null ? "" : (resultHM.get("ReceiverCountryIsoCode")).trim();
						String paymentMode		=resultHM.get("PaymentModeId")			== null ? "" : (resultHM.get("PaymentModeId")).trim();
						
						tpData.add(groupId); //0
						tpData.add("-7");//1
						tpData.add(tfpin);//2
						tpData.add("Request in process");//3
						tpData.add("ER051");//4
						tpData.add("RECV");//5
						tpData.add("");//6 sendCountryCode
						tpData.add(recvCountryCode);//7 recvCountryCode,
						tpData.add(credentialMode);//8 paymentMode
						
						try
						{
							rateResponse = customercareComplaintsIntegration(tpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling customercareComplaintsIntegration " , "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL,groupId);
						}
						Logger.log("Acknowledge : "+tfpin+""+rateResponse, "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", null, Logger.INFO,groupId);
					
						String complaintId= rateResponse.get("Id") == null ? "" : rateResponse.get("Id");
						
						if (null != complaintId && !"".equalsIgnoreCase(complaintId))
						{
							ArrayList ackonwleadgeData = new ArrayList();
							int  IsAcknowledged=-1; 
							ackonwleadgeData.add(groupId);
							ackonwleadgeData.add("-7");
							ackonwleadgeData.add(tfpin);
							ackonwleadgeData.add("Y");
							ackonwleadgeData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
							try
							{
								IsAcknowledged = transIntCntrl.updateIsAcknowledged(ackonwleadgeData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling customercareComplaintsIntegration " , "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL,groupId);
							}
							Logger.log("IsAcknowledged : "+IsAcknowledged, "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", null, Logger.INFO,groupId);
						}
					}
				}
			} 
			catch (JSONException t) 
			{
				Logger.log("Error while calling parse ", "API_TransFastIntegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL, groupId);
			}
		}
		
		return updateResult;
	}
	
	public HashMap<String, String> invoiceBusinessTxnIntegration(ArrayList<String> txnDtlData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName				= "TRANSFAST_BUSINESS_INVOICETXN";
		String status 				= "P";

		String groupId			= txnDtlData.get(0)  == null ? "" : txnDtlData.get(0); 
		String senderName		= txnDtlData.get(1)  == null ? "" : txnDtlData.get(1);
		String senderAddress	= txnDtlData.get(2)  == null ? "" : txnDtlData.get(2);
		String senderZipCode	= txnDtlData.get(3)  == null ? "" : txnDtlData.get(3);
		String senderPhoneMobile= txnDtlData.get(4)  == null ? "" : txnDtlData.get(4);
		String senderCountryCode= txnDtlData.get(5)  == null ? "" : txnDtlData.get(5);
		String nationality		= txnDtlData.get(6)  == null ? "" : txnDtlData.get(6);
		String state			= txnDtlData.get(7)  == null ? "" : txnDtlData.get(7);
		String city				= txnDtlData.get(8)  == null ? "" : txnDtlData.get(8);
		String idType			= txnDtlData.get(9)  == null ? "" : txnDtlData.get(9);
		String idNumber			= txnDtlData.get(10)  == null ? "" : txnDtlData.get(10);
		String idExpiryDate		= txnDtlData.get(11)  == null ? "" : txnDtlData.get(11);
		String dob				= txnDtlData.get(12)  == null ? "" : txnDtlData.get(12);
		String recvName			= txnDtlData.get(13)  == null ? "" : txnDtlData.get(13);
		String recvMobileNo		= txnDtlData.get(14)  == null ? "" : txnDtlData.get(14);
		String recvCountryCode	= txnDtlData.get(15)  == null ? "" : txnDtlData.get(15); 
		String recvAddress		= txnDtlData.get(16)  == null ? "" : txnDtlData.get(16); 
		String recvZipCode		= txnDtlData.get(17)  == null ? "" : txnDtlData.get(17); 
		String recvCurrencyCode	= txnDtlData.get(18)  == null ? "" : txnDtlData.get(18);
		String refNo			= txnDtlData.get(19)  == null ? "" : txnDtlData.get(19); 		
		String purpose			= txnDtlData.get(20)  == null ? "" : txnDtlData.get(20); 
		String sourceOfFund		= txnDtlData.get(21)  == null ? "" : txnDtlData.get(21);
		String bankId			= txnDtlData.get(22)  == null ? "" : txnDtlData.get(22);
		String bankBranchId		= txnDtlData.get(23)  == null ? "" : txnDtlData.get(23);
		String recvAccNo		= txnDtlData.get(24)  == null ? "" : txnDtlData.get(24); 
		String recvAccType		= txnDtlData.get(25)  == null ? "" : txnDtlData.get(25); 
		String recvAmount		= txnDtlData.get(26)  == null ? "" : txnDtlData.get(26);
		String fee				= txnDtlData.get(27)  == null ? "" : txnDtlData.get(27);
		String recvModeCode		= txnDtlData.get(28)  == null ? "" : txnDtlData.get(28);
		String custType			= txnDtlData.get(29)  == null ? "" : txnDtlData.get(29);
		String recvCustType		= txnDtlData.get(30)  == null ? "" : txnDtlData.get(30);
		String mobileWalletName	= txnDtlData.get(35)  == null ? "" : txnDtlData.get(35);
		String recvIdType		= txnDtlData.get(36)  == null ? "" : txnDtlData.get(36);
		String recvIdNumber		= txnDtlData.get(37)  == null ? "" : txnDtlData.get(37);
		String recvIdExpiryDate	= txnDtlData.get(38)  == null ? "" : txnDtlData.get(38);
		String senderCurrencyCode	= txnDtlData.get(39)  == null ? "" : txnDtlData.get(39);
		String emailId				= txnDtlData.get(40)  == null ? "" : txnDtlData.get(40);
		String recvEmailId			= txnDtlData.get(41)  == null ? "" : txnDtlData.get(41);
		
		String paymentModeId = "",payerId="",payingBranchId="";
		if(!"".equals(recvModeCode))
		{
			if("DC".equals(recvModeCode))
			{
				paymentModeId ="C";
			}
			else if("CP".equals(recvModeCode))
			{
				paymentModeId ="2";
			}
			else if("MW".equals(recvModeCode))
			{
				paymentModeId ="G";
			}
			else
			{
				paymentModeId = recvModeCode;
			}
		}
		
		if(!"C".equals(paymentModeId))
		{
			bankId = "";
			bankBranchId = "";
			recvAccNo = "";
			recvAccType = "";
		}
		
		TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
		
		if("G".equalsIgnoreCase(paymentModeId) || "2".equalsIgnoreCase(paymentModeId))
		{
			ArrayList result = new ArrayList<>();			
			try
			{
				result = transIntCntrl.getPayerIdDtls(groupId, recvCountryCode, recvCurrencyCode, paymentModeId, mobileWalletName,"TRANSFAST");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_CashPickUp getApiPropDetails()  ", "API_TransFastIntegrations.java","CashPickUp_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			if(null != result && result.size() > 0)
			{
				String temp1[] = (String[])result.get(0);
				
				payerId = temp1[0] == null ? "" : temp1[0];
				payingBranchId = temp1[1] == null ? "" : temp1[1];
			}
			
			Logger.log("payerId & payingBranchId "+refNo+","+ payerId+","+payingBranchId , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.DEBUG,groupId);
		}
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if("INDIVIDUAL".equals(custType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),senderCountryCode+"_P2P_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),senderCountryCode+"_"+propSendApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(senderName);//0
			reqValueList.add(senderAddress);//1
			reqValueList.add(senderZipCode);//2
			reqValueList.add(senderPhoneMobile);//3
			reqValueList.add(senderCountryCode);//4
			reqValueList.add(nationality);//5
			reqValueList.add(state);//6
			reqValueList.add(city);//7
			reqValueList.add(idType);//8
			reqValueList.add(idNumber);//9
			reqValueList.add(idExpiryDate);//10
			reqValueList.add(dob);//11
			reqValueList.add(recvName);//12
			reqValueList.add(recvMobileNo);//13
			reqValueList.add(recvCountryCode);//14
			reqValueList.add(recvCountryCode);//15
			reqValueList.add(recvAddress);//16
			reqValueList.add(recvZipCode);//17
			reqValueList.add(recvCurrencyCode);//18
			reqValueList.add(purpose);//19
			reqValueList.add(sourceOfFund);//20
			reqValueList.add(refNo);//21
			reqValueList.add(fee);//22
			reqValueList.add(bankId);//23
			reqValueList.add(bankBranchId.equalsIgnoreCase(bankId) ? "" :bankBranchId);//24
			reqValueList.add(recvAccNo);//25
			reqValueList.add(recvAccType);//26
			reqValueList.add(recvCurrencyCode);//27
			reqValueList.add(recvAmount);//28
			reqValueList.add(paymentModeId);//29
			if("INDIVIDUAL".equals(custType))
			{
				reqValueList.add("true");//30
			}
			else
			{
				reqValueList.add("false");//30
			}
			
			if("INDIVIDUAL".equals(recvCustType))
			{
				reqValueList.add("true");//31
				if(recvName.indexOf(" ") > -1)
				{
					String name[]  = recvName.split(" ");
					reqValueList.add(recvName.substring(0,recvName.indexOf(" ")));//32
					reqValueList.add(recvName.substring(recvName.indexOf(" ")+1,recvName.length()));//33
				}
				else
				{
					reqValueList.add(recvName);//32
					reqValueList.add(recvName);//33
				}
			}
			else
			{
				reqValueList.add("false");//31
				reqValueList.add("");//32
				reqValueList.add("");//33
			}
			
			reqValueList.add(payerId);//34
			reqValueList.add(payingBranchId);//35
			reqValueList.add(recvIdType);//36
			reqValueList.add(recvIdNumber);//37
			reqValueList.add(recvIdExpiryDate);//38
			
			if (null != emailId && !"".equalsIgnoreCase(emailId))
			{
				reqValueList.add(",\"Email\":\""+emailId+"\"");//39
			}
			else
			{
				reqValueList.add("");//39
			}
			
			if (null != recvEmailId && !"".equalsIgnoreCase(recvEmailId))
			{
				reqValueList.add(",\"Email\":\""+recvEmailId+"\"");//40
			}
			else
			{
				reqValueList.add("");//40
			}
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_InvoiceTxn getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> txnData = new ArrayList<>();

			txnData.add(groupId);	
			txnData.add("-7");
			txnData.add(senderName);
			txnData.add(recvName);
			txnData.add(paymentModeId);//29
			txnData.add(senderCountryCode);
			txnData.add(senderCurrencyCode);
			txnData.add(recvCurrencyCode);
			txnData.add(recvAmount);
			txnData.add(bankId);
			txnData.add(payerId);
			txnData.add(api.getRequestBody());	
			txnData.add(status);	
			txnData.add(refNo);
			txnData.add("Y");
			txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //12 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFBusinessInvoiceTxn(txnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFInvoiceTxn()", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);	
						
				String statusName = "",statusId = "", tfPIN = "",transactionDate = "",transactionInfo="";
				
				statusName 	= resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName");
				statusId 	= resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId");
				tfPIN 		= resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin");
				transactionDate =  resultHM.get("TransactionDate") == null ? "" : resultHM.get("TransactionDate");
				transactionInfo =  resultHM.get("TransactionInfo") == null ? "" : resultHM.get("TransactionInfo");
				
				if(!"".equals(transactionInfo))
				{
					try 
					{
						JSONObject jsonobject = new JSONObject(transactionInfo);															
					
						respResult.put("Rate",String.valueOf(jsonobject.getDouble("Rate")));
						respResult.put("FeeRate",String.valueOf(jsonobject.getDouble("FeeRate")));
						respResult.put("SettlementRate",String.valueOf(jsonobject.getDouble("SettlementRate")));
						
						Logger.log("rate :" + String.valueOf(jsonobject.getDouble("Rate")) +"feeRate :"+ String.valueOf(jsonobject.getDouble("FeeRate")) + "settlementRate :"+String.valueOf(jsonobject.getDouble("SettlementRate")), "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);

					}
					catch(Throwable t)
					{
						Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				//erorr parsing
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastReceiverId", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastReceiverId", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
					}
				}
				
				int updateResult = -1;
					
				if("R".equals(statusId))
					status = "S";
				else
					status = "F";
				
				txnData = new ArrayList<String>();
	
				txnData.add(groupId);//0 strGroupId
				txnData.add("-7");//1 userId
				txnData.add(""+insertResult);//2 trsId
				txnData.add(res); //3
				txnData.add(resultHM.get("StatusName") == null ? "" : resultHM.get("StatusName"));//4
				txnData.add(resultHM.get("StatusId") == null ? "" : resultHM.get("StatusId"));//5
				txnData.add(resultHM.get("TfPin") == null ? "" : resultHM.get("TfPin"));//6
				txnData.add(status);//7
				txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateTFBusinessInvoiceTxn(txnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFInvoiceTxn txnData : " + txnData, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("StatusName",statusName);
				respResult.put("StatusId",statusId);
				respResult.put("TfPin",tfPIN);
				respResult.put("status",status);
				respResult.put("TransactionDate",transactionDate);
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "InvoiceTxn_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> putPayInvoiceCashPickupIntegration (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_PUT_PAYINVOICE_CASHPICKUP";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String tfpin						= exData.get(2) == null ? "" : exData.get(2);
		String idNumber						= exData.get(3) == null ? "" : exData.get(3);
		String idType						= exData.get(4) == null ? "" : exData.get(4);
		String idTypeStringReplacement		= exData.get(5) == null ? "" : exData.get(5);
		String idExpirationDate				= exData.get(6) == null ? "" : exData.get(6);
		String idDateOfIssue				= exData.get(7) == null ? "" : exData.get(7);
		String idIssuedBy					= exData.get(8) == null ? "" : exData.get(8);
		String idPlaceofIssue				= exData.get(9) == null ? "" : exData.get(9);
		String receiverAddress				= exData.get(10) == null ? "" : exData.get(10);
		String receiverOccupationId			= exData.get(11) == null ? "" : exData.get(11);
		String remittanceReasonId			= exData.get(12) == null ? "" : exData.get(12);
		String receiverCountryIsoCode		= exData.get(13) == null ? "" : exData.get(13);
		String receiverStateId				= exData.get(14) == null ? "" : exData.get(14);
		String receiverCityId				= exData.get(15) == null ? "" : exData.get(15);
		String receiverPhoneHome			= exData.get(16) == null ? "" : exData.get(16);
		String receiverDoB					= exData.get(17) == null ? "" : exData.get(17);
		String receiverNationalityIsoCode	= exData.get(18) == null ? "" : exData.get(18);
		String receiverGender				= exData.get(19) == null ? "" : exData.get(19);
		String receiverRelationToSender		= exData.get(20) == null ? "" : exData.get(20);
		String formOfPaymentId				= exData.get(21) == null ? "" : exData.get(21);
		String proofOfAddressCollected		= exData.get(22) == null ? "" : exData.get(22);
		String kycVerified					= exData.get(23) == null ? "" : exData.get(23);
		String receiverCurrencyIsoCode		= exData.get(24) == null ? "" : exData.get(24);
		String paymentMode					= exData.get(25) == null ? "" : exData.get(25);
		
		String apiResponse					="FAILED";
		String res="";
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_PUT_PAYINVOICE_CASHPICKUP getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastPutPayInvoiceCP", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastPutPayInvoice", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_PUT_PAYINVOICE_CASHPICKUP Api  properties not found", "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				
				if(!"".equals(receiverCountryIsoCode) && !"".equals(paymentMode))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),receiverCountryIsoCode + "_"+paymentMode+ "_"+propReceiveApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_PUT_PAYINVOICE_CASHPICKUP :", "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfpin);
			reqValueList.add(idNumber);
			reqValueList.add(idType);
			reqValueList.add(idTypeStringReplacement);
			reqValueList.add(idExpirationDate);
			reqValueList.add(idDateOfIssue);
			reqValueList.add(idIssuedBy);
			reqValueList.add(idPlaceofIssue);
			reqValueList.add(receiverAddress);
			reqValueList.add(receiverOccupationId);
			reqValueList.add(remittanceReasonId);
			reqValueList.add(receiverCountryIsoCode);
			reqValueList.add(receiverStateId);
			reqValueList.add(receiverCityId);
			reqValueList.add(receiverPhoneHome);
			reqValueList.add(receiverDoB);
			reqValueList.add(receiverNationalityIsoCode);
			reqValueList.add(receiverGender);
			reqValueList.add(receiverRelationToSender);
			reqValueList.add(formOfPaymentId);
			reqValueList.add(proofOfAddressCollected);
			reqValueList.add(kycVerified);
			
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_PUT_PAYINVOICE_CASHPICKUP getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_PUT_PAYINVOICE_CASHPICKUP getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_PUT_PAYINVOICE_CASHPICKUP getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); 				//0	
			exrateData.add(userId);					//1
			exrateData.add(tfpin);					//2
			exrateData.add(receiverCurrencyIsoCode);		//3
			exrateData.add(receiverCountryIsoCode);		//4
			exrateData.add("CP");			//5
			exrateData.add(api.getRequestBody());	//6
			exrateData.add(status);					//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertPutPayInvoice(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertPutPayInvoice()", "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertPutPayInvoice-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_PUT_PAYINVOICE_CASHPICKUP - Res :" + res, "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="",dataValidationfieldReq="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message").trim();
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message").trim();
							
								dataValidationfieldReq = resultParseHM.get("FieldName") == null ? "" :  resultParseHM.get("FieldName").trim();

								if (!"".equalsIgnoreCase(dataValidationfieldReq))
								{
									respResult.put("dataValidationError",dataValidationErrorDesc+":"+dataValidationfieldReq);
								}
								else
								{
									respResult.put("dataValidationError",dataValidationErrorDesc);
								}
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
					}
				}
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					if(!"".equals(businessError) || !"".equals(dataValidationError))
					{
						status = "F";
						apiResponse="FAILED";
					}
					else
					{
						status = "S";
						apiResponse="SUCCESS";
					}
					
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add(status);//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updatePutPayInvoice(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updatePutPayInvoiceCP: " + exrateData, "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", t, Logger.CRITICAL, groupId);
					}
				}
				
				respResult.put("apiStatus",status);
				respResult.put("apiResponse",apiResponse);
				
				Logger.log("updatePutPayInvoiceCP - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_PUT_PAYINVOICE_CASHPICKUP- final response respResult : " + apiResponse, "API_TransFastIntegrations.java", "transfastPutPayInvoiceCP", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String releaseTransfastTxnIntegration(String groupId,String userId,String tfPin,String sendCountyCode,String custType) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_RELEASETRANSACTION";
		String status 			= "P";
		
		String apiResponse = "FAIL";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ReleaseTransaction getApiPropDetails()  ", "API_TransFastIntegrations.java","ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				
			}
			else
			{
				Logger.log("TransFast_ReleaseTransaction  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if("INDIVIDUAL".equals(custType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountyCode+"_P2P_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountyCode+"_"+propSendApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_ReleaseTransaction :", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfPin);	
			
			api.setReqValueList(reqValueList);			
			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
			
			Logger.log("TransFast_ReleaseTransaction getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> relTxnData = new ArrayList<String>();

			relTxnData.add(groupId);	
			relTxnData.add(userId);
			relTxnData.add(tfPin);
			relTxnData.add(api.getRequestBody());	
			relTxnData.add(status);	
			relTxnData.add("Y");	
			relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFReleaseTransaction(relTxnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFReleaseTransaction ", "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + api.getResponseType() , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
					apiResponse = "SUCCESS";
				}
				else
				{
					status = "F";
					apiResponse = "FAIL";
				}
					
			    relTxnData = new ArrayList<String>();
			    
			    relTxnData.add(groupId);//0 
			    relTxnData.add(userId);//1  
			    relTxnData.add(apiResponse);//2
			    relTxnData.add(status);//3
			    relTxnData.add(""+insertResult);//4
			    relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
					
				Logger.log("updateTFReleaseTransaction  relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO, groupId);

				try
				{
					updateResult = transIntCntrl.updateTFReleaseTransaction(relTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFReleaseTransaction relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "ExchangeRate_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "ReleaseTransaction_TFIntegrations", null, Logger.INFO,groupId);
		
		return apiResponse;
	}
	
	public HashMap<String, String> deletePayInvoice(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_DELETE_PAYINVOICE";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String tfpin						= exData.get(2) == null ? "" : exData.get(2);
		String recvCountryCode				= exData.get(3) == null ? "" : exData.get(3);
		String paymentMode					= exData.get(4) == null ? "" : exData.get(4);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("DELETE");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_DELETE_PAYINVOICE getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastDeletePayInvoice", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_DELETE_PAYINVOICE Api  properties not found", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				
				if(!"".equals(recvCountryCode) && !"".equals(paymentMode))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentMode+ "_"+propReceiveApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_DELETE_PAYINVOICE :", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfpin);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_DELETE_PAYINVOICE getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_DELETE_PAYINVOICE getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_DELETE_PAYINVOICE getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(tfpin);//2
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertDeletePayInvoice(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertInvoiceStatus()", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertInvoiceStatus-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_DELETE_PAYINVOICE - Res :" + res, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	

				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
					}
				}
				
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add(status);//4
					exrateData.add(businessErrorDesc);//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateDeletePayInvoice(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateDeletePayInvoice: " + exrateData, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateDeletePayInvoice - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TRANSFAST_DELETE_PAYINVOICE Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_DELETE_PAYINVOICE- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastDeletePayInvoice", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String transFastCountryRateIntegrationCountryWise(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String startRate = "",endRate = "";

		String apiName			= "TRANSFAST_GETRATES";
		String status 			= "F";
		String res = "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode	= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode	= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode	= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode	= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode		= exData.get(6) == null ? "" : exData.get(6);
		String sendCustType		= exData.get(7) == null ? "" : exData.get(7);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GETRATES getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GETRATES  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if("INDIVIDUAL".equals(sendCustType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_P2P_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GETRATES :", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);	
			reqValueList.add(sendCurrencyCode);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GETRATES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);	
			exrateData.add(sendCountryCode);
			exrateData.add(sendCurrencyCode);
			exrateData.add(recvCountryCode);
			exrateData.add(recvCurrencyCode);	
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("Y");	
			exrateData.add("-7");
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTrasnfastGetRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTrasnfastGetRate()", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
				
				respResult = new HashMap<String, String>();
				
				if(null != res && !"".equals(res))
				{
					try
					{
						respResult = parseTransfastRateResponse(res,recvCountryCode,recvCurrencyCode);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in parseTransfastRateResponse for ref no : " , "transfastRateDaemon.java", "transfastRateDaemon", t, Logger.CRITICAL,groupId);
					}
				}
				else
				{
					startRate = "-1";
				}
					
				String paymentModeId = "";
				if(!"".equals(recvModeCode))
				{
					if("DC".equals(recvModeCode))
					{
						paymentModeId ="C";
					}
					else if("CP".equals(recvModeCode))
					{
						paymentModeId ="2";
					}
					else if("MW".equals(recvModeCode))
					{
						paymentModeId ="G";
					}
					else
					{
						paymentModeId = recvModeCode;
					}
				}

				if(null != respResult && respResult.size() > 0)
				{	
					startRate = respResult.get("StartRate_"+paymentModeId) == null ? "" : respResult.get("StartRate_"+paymentModeId);
					endRate =  respResult.get("EndRate_"+paymentModeId) == null ? "" : respResult.get("EndRate_"+paymentModeId);
				}
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//0 userId
					exrateData.add(""+insertResult);//0 insertResult
					exrateData.add(res);
					exrateData.add("S");
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateTrasnfastGetRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTrasnfastGetRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.INFO,groupId);
		}		
		
		return startRate;
	}
	
	
	public String transFastCountryFeeIntegrationCountryWise(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		
		String SvcFeeFixed = "";

		String apiName			= "TRANSFAST_GETFEES";
		String status 			= "F";
		String res = "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String sendAmount		= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode	= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode	= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode	= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode	= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode		= exData.get(6) == null ? "" : exData.get(6);
		String sendCustType		= exData.get(7) == null ? "" : exData.get(7);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GETFEES getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_GETRATES_Integrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GETRATES  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_GETRATES_Integrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if("INDIVIDUAL".equals(sendCustType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_P2P_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GETFEES :", "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);	
			reqValueList.add(sendCurrencyCode);	
		
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GETFEES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO,groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);	
			exrateData.add(sendCountryCode);
			exrateData.add(sendCurrencyCode);
			exrateData.add(recvCountryCode);
			exrateData.add(recvCurrencyCode);	
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("Y");	
			exrateData.add("-7");
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTrasnfastGetRate(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTrasnfastGetRate()", "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO,groupId);
				
				respResult = new HashMap<String, String>();
				
				/*{  "Commissions": [    {      "Id": 1,      "PayerId": "ID98",      "ReceiveCountryIsoCode": "IN",      "ReceiveCountryName": "INDIA",     
				 *  "ReceiveCurrencyIsoCode": "INR",      "SourceCurrencyIsoCode": "USD",     
				 *   "RangeBegin": 0.0001,      "RangeEnd": 25000.0000,      "SvcFeePercentage": 0.0000,    
				 *     "SvcFeeFixed": 3.0000,      "ModeOfPaymentId": "C",      "ModeOfPaymentName": "BANK DEPOSIT"    }  ],  "TotalCount": 1}*/
				
				if(null != res && !"".equals(res))
				{
					try
					{
						respResult = parseTransfastFeeResponse(res,recvCountryCode,recvCurrencyCode,Double.parseDouble(sendAmount));
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in parseTransfastRateResponse for ref no : " , "transfastRateDaemon.java", "transfastRateDaemon", t, Logger.CRITICAL,groupId);
					}
				}
				else
				{
					SvcFeeFixed = "-1";
				}
				
				Logger.log("respResult :" + respResult, "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO,groupId);

				String paymentModeId = "";
				if(!"".equals(recvModeCode))
				{
					if("DC".equals(recvModeCode))
					{
						paymentModeId ="C";
					}
					else if("CP".equals(recvModeCode))
					{
						paymentModeId ="2";
					}
					else if("MW".equals(recvModeCode))
					{
						paymentModeId ="G";
					}
					else
					{
						paymentModeId = recvModeCode;
					}
				}

				if(null != respResult && respResult.size() > 0)
				{	
					SvcFeeFixed = respResult.get("SvcFeeFixed_"+paymentModeId) == null ? "" : respResult.get("SvcFeeFixed_"+paymentModeId);
				}
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//0 userId
					exrateData.add(""+insertResult);//0 insertResult
					exrateData.add(res);
					exrateData.add("S");
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //19 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateTrasnfastGetRate(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTrasnfastGetRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO,groupId);
		}		
		
		return SvcFeeFixed;
	}
	
	public  HashMap<String, String> parseTransfastRateResponse(String res,String recvCountryCode,String recvCurrencyCode)
	{
		HashMap<String, String> requestDataHm	= new HashMap<String, String>();
		
		try
		{
			if(null != res && !"".equals(res))
			{
				JSONObject jsonobject1 =  new JSONObject(res);
				
				JSONArray ary = jsonobject1.getJSONArray("Rates");
				
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
				   
					if(recvCountryCode.equals(jsonobject.getString("ReceiveCountryIsoCode")) && recvCurrencyCode.equals(jsonobject.getString("ReceiveCurrencyIsoCode")))
					{
						requestDataHm.put("ModeOfPaymentId", jsonobject.getString("ModeOfPaymentId"));
						requestDataHm.put("StartRate_"+jsonobject.getString("ModeOfPaymentId"), ""+jsonobject.getDouble("StartRate"));
						requestDataHm.put("EndRate_"+jsonobject.getString("ModeOfPaymentId"), ""+jsonobject.getDouble("EndRate"));
					}
				}
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in parseTransfastRateResponse response  :" + res, "TransfastIntegrations", "TransfastIntegrations", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
	public  HashMap<String, String> parseTransfastFeeResponse(String res,String recvCountryCode,String recvCurrencyCode,double amount)
	{
		HashMap<String, String> requestDataHm	= new HashMap<String, String>();
		
		try
		{
			if(null != res && !"".equals(res))
			{
				JSONObject jsonobject1 =  new JSONObject(res);
				
				JSONArray ary = jsonobject1.getJSONArray("Commissions");
				
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
				   
					if(recvCountryCode.equals(jsonobject.getString("ReceiveCountryIsoCode")) && recvCurrencyCode.equals(jsonobject.getString("ReceiveCurrencyIsoCode")))
					{
						double rangeBegin = jsonobject.getDouble("RangeBegin");
						double rangeEnd = jsonobject.getDouble("RangeEnd");
						
						Logger.log("rangeBegin :" + rangeBegin+ " rangeEnd :"+ rangeEnd+ " amount :"+amount  , "API_TransFastIntegrations.java", "TRANSFAST_GETFEES_Integrations", null, Logger.INFO,"FOL");

						if(amount >= rangeBegin && amount<= rangeEnd)
						{
							requestDataHm.put("ModeOfPaymentId", jsonobject.getString("ModeOfPaymentId"));
							requestDataHm.put("SvcFeeFixed_"+jsonobject.getString("ModeOfPaymentId"), ""+jsonobject.getDouble("SvcFeeFixed"));
						}
					}
				}
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in parseTransfastFeeResponse response  :" + res, "TransfastIntegrations", "TransfastIntegrations", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
	public HashMap<String, String> getReceiverIds(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_RECEIVER_IDS";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String senderCountryCode			= exData.get(1) == null ? "" : exData.get(1);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_RECEIVER_IDS getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastReceiverId", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_RECEIVER_IDS Api  properties not found", "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_RECEIVER_IDS :", "API_TransFastIntegrations.java", "transfastReceiverId", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(senderCountryCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_RECEIVER_IDS getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_GET_RECEIVER_IDS getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_RECEIVER_IDS getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add("-7");//1
			exrateData.add(senderCountryCode);//2
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertReceiverId(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertReceiverId()", "API_TransFastIntegrations.java", "transfastReceiverId", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertReceiverId-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_GET_RECEIVER_IDS - Res :" + res, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("ReceiverTypeOfIds",resultHM.get("ReceiverTypeOfIds") == null ? "" : resultHM.get("ReceiverTypeOfIds"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastReceiverId", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastReceiverId", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
					}
				}
				
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add(status);//4
					exrateData.add(businessErrorDesc);//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateReceiverId(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateReceiverId: " + exrateData, "API_TransFastIntegrations.java", "transfastReceiverId", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateReceiverId - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_RECEIVER_IDS Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_RECEIVER_IDS- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastReceiverId", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getRemittanceIds(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_REMITTANCE_IDS";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String countryIsoCode				= exData.get(1) == null ? "" : exData.get(1);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_REMITTANCE_IDS getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastRemittanceId", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_REMITTANCE_IDS Api  properties not found", "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_REMITTANCE_IDS :", "API_TransFastIntegrations.java", "transfastRemittanceId", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(countryIsoCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_REMITTANCE_IDS getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_GET_REMITTANCE_IDS getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_REMITTANCE_IDS getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add("-7");//1
			exrateData.add(countryIsoCode);//2
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertRemittanceId(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertRemittanceId()", "API_TransFastIntegrations.java", "transfastRemittanceId", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertReceiverId-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_GET_REMITTANCE_IDS - Res :" + res, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("RemittancePurposes",resultHM.get("RemittancePurposes") == null ? "" : resultHM.get("RemittancePurposes"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastRemittanceId", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastRemittanceId", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
					}
				}
				
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add(status);//4
					exrateData.add(businessErrorDesc);//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateRemittanceId(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateReceiverId: " + exrateData, "API_TransFastIntegrations.java", "transfastRemittanceId", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateReceiverId - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_REMITTANCE_IDS Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_REMITTANCE_IDS- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastRemittanceId", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getOccupationIds(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_OCCUPATION_IDS";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_OCCUPATION_IDS getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastOccupationId", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_OCCUPATION_IDS Api  properties not found", "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_OCCUPATION_IDS :", "API_TransFastIntegrations.java", "transfastOccupationId", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(groupId);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_OCCUPATION_IDS getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_GET_OCCUPATION_IDS getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_OCCUPATION_IDS getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add("-7");//1
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertOccupationId(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertOccupationId()", "API_TransFastIntegrations.java", "transfastOccupationId", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertOccupationId-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_GET_OCCUPATION_IDS - Res :" + res, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("Occupations",resultHM.get("Occupations") == null ? "" : resultHM.get("Occupations"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastOccupationId", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastOccupationId", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
					}
				}
				
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add(status);//4
					exrateData.add(businessErrorDesc);//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateOccupationId(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateOccupationId: " + exrateData, "API_TransFastIntegrations.java", "transfastOccupationId", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateOccupationId - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_OCCUPATION_IDS Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_OCCUPATION_IDS- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastOccupationId", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getComplaintCodes(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_COMPLAINT_CODES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String transferType					= exData.get(1) == null ? "" : exData.get(1);
		
		String sendCountryCode = "BW";
		if("SEND".equals(transferType))
		{
			apiName						= "TRANSFAST_SEND_GET_COMPLAINT_CODES";
		}
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_COMPLAINT_CODES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastComplaintCodes", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_COMPLAINT_CODES Api  properties not found", "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if("SEND".equals(transferType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propReceiveApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_COMPLAINT_CODES :", "API_TransFastIntegrations.java", "transfastComplaintCodes", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(groupId);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_COMPLAINT_CODES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.CONF,groupId);

			Logger.log("TRANSFAST_GET_COMPLAINT_CODES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_COMPLAINT_CODES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add("-7");//1
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);	//4
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			exrateData.add(transferType);	//5
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertComplaintCodes(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertComplaintCodes()", "API_TransFastIntegrations.java", "transfastComplaintCodes", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertComplaintCodes-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_GET_COMPLAINT_CODES - Res :" + res, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("apiResponse",res == null ? "" : res);
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastComplaintCodes", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastComplaintCodes", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
					}
				}
				
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add("-7");//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add(status);//4
					exrateData.add(businessErrorDesc);//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateComplaintCodes(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateComplaintCodes: " + exrateData, "API_TransFastIntegrations.java", "transfastComplaintCodes", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateComplaintCodes - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_COMPLAINT_CODES Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_COMPLAINT_CODES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastComplaintCodes", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getTransfastReceiveCurrencies(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_RECEIVE_CURRENCIES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
		String recvCountryCode				= exData.get(2) == null ? "" : exData.get(2);
		String paymentModeId				= exData.get(3) == null ? "" : exData.get(3);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_RECEIVE_CURRENCIES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastRecvCurrencyCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_RECEIVE_CURRENCIES Api  properties not found", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_RECEIVE_CURRENCIES :", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);
			reqValueList.add(paymentModeId);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_RECEIVE_CURRENCIES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_RECEIVE_CURRENCIES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_RECEIVE_CURRENCIES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.CONF,groupId);
			

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);	
			}
			
			Logger.log("TRANSFAST_GET_RECEIVE_CURRENCIES - Res :" + res, "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);
			
			
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_RECEIVE_CURRENCIES response:", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);	
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("Currencies",resultHM.get("Currencies") == null ? "" : resultHM.get("Currencies"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_RECEIVE_CURRENCIES Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_RECEIVE_CURRENCIES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastRecvCurrencyCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getTransfastPaymentModes(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_PAYMENT_MODES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
		String recvCountryCode				= exData.get(2) == null ? "" : exData.get(2);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_PAYMENT_MODES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastPaymentModeCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_PAYMENT_MODES Api  properties not found", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_PAYMENT_MODES :", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_PAYMENT_MODES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_PAYMENT_MODES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_PAYMENT_MODES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.CONF,groupId);
			

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);	
			}
			
			Logger.log("TRANSFAST_GET_PAYMENT_MODES - Res :" + res, "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);
			
			
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_PAYMENT_MODES response:", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);	
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("PaymentModes",resultHM.get("PaymentModes") == null ? "" : resultHM.get("PaymentModes"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_PAYMENT_MODES Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_PAYMENT_MODES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastPaymentModeCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getTransfastPayoutLimit(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_PAYOUT_LIMIT";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
		String recvCountryCode				= exData.get(2) == null ? "" : exData.get(2);
		String recvCurrencyCode				= exData.get(3) == null ? "" : exData.get(3);
		String payerId						= exData.get(4) == null ? "" : exData.get(4);
		String paymentModeId				= exData.get(5) == null ? "" : exData.get(5);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_PAYOUT_LIMIT getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastPayoutLimitCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_PAYOUT_LIMIT Api  properties not found", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_PAYOUT_LIMIT :", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);
			reqValueList.add(recvCurrencyCode);
			reqValueList.add(payerId);
			reqValueList.add(paymentModeId);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_PAYOUT_LIMIT getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_PAYOUT_LIMIT getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_PAYOUT_LIMIT getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.CONF,groupId);
			

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);	
			}
			
			Logger.log("TRANSFAST_GET_PAYOUT_LIMIT - Res :" + res, "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);
			
			
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_PAYOUT_LIMIT response:", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);	
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("Results",resultHM.get("Results") == null ? "" : resultHM.get("Results"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_PAYOUT_LIMIT Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_PAYOUT_LIMIT- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastPayoutLimitCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getTransfastAccountTypes(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_ACCOUNT_TYPES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
		String recvCountryCode				= exData.get(2) == null ? "" : exData.get(2);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_ACCOUNT_TYPES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastAccountTypeCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_ACCOUNT_TYPES Api  properties not found", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_ACCOUNT_TYPES :", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_ACCOUNT_TYPES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_ACCOUNT_TYPES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_ACCOUNT_TYPES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.CONF,groupId);
			

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);	
			}
			
			Logger.log("TRANSFAST_GET_ACCOUNT_TYPES - Res :" + res, "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);
			
			
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_ACCOUNT_TYPES response:", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);	
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("AccountTypes",resultHM.get("AccountTypes") == null ? "" : resultHM.get("AccountTypes"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_ACCOUNT_TYPES Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_ACCOUNT_TYPES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastAccountTypeCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getTransfastPurposeList(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_PURPOSE_LIST";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
		String recvCountryCode				= exData.get(2) == null ? "" : exData.get(2);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_PURPOSE_LIST getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastPurposeListCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_PURPOSE_LIST Api  properties not found", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_PURPOSE_LIST :", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_PURPOSE_LIST getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_PURPOSE_LIST getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_PURPOSE_LIST getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.CONF,groupId);
			

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);	
			}
			
			Logger.log("TRANSFAST_GET_PURPOSE_LIST - Res :" + res, "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);
			
			
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_PURPOSE_LIST response:", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);	
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("RemittancePurposes",resultHM.get("RemittancePurposes") == null ? "" : resultHM.get("RemittancePurposes"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_PURPOSE_LIST Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_PURPOSE_LIST- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastPurposeListCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getTransfastSenderIdTypes(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_SENDER_ID_TYPES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_SENDER_ID_TYPES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastSenderIdTypesCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_SENDER_ID_TYPES Api  properties not found", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_SENDER_ID_TYPES :", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(sendCountryCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_SENDER_ID_TYPES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_SENDER_ID_TYPES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_SENDER_ID_TYPES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.CONF,groupId);
			

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);	
			}
			
			Logger.log("TRANSFAST_GET_SENDER_ID_TYPES - Res :" + res, "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);
			
			
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_SENDER_ID_TYPES response:", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);	
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("SenderTypeOfIds",resultHM.get("SenderTypeOfIds") == null ? "" : resultHM.get("SenderTypeOfIds"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_SENDER_ID_TYPES Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_SENDER_ID_TYPES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastSenderIdTypesCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> getTransfastCancelReasonIds(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_GET_CANCEL_REASON_IDS";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_CANCEL_REASON_IDS getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastCancelReasonCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_CANCEL_REASON_IDS Api  properties not found", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_CANCEL_REASON_IDS :", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(sendCountryCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_CANCEL_REASON_IDS getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_CANCEL_REASON_IDS getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_CANCEL_REASON_IDS getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.CONF,groupId);
			

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);	
			}
			
			Logger.log("TRANSFAST_GET_CANCEL_REASON_IDS - Res :" + res, "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);
			
			
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_CANCEL_REASON_IDS response:", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);	
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("CancelReasons",resultHM.get("CancelReasons") == null ? "" : resultHM.get("CancelReasons"));
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				String businessErrorDesc="", dataValidationErrorDesc="";
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);
								
								businessErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("businessError",businessErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + businessErrorDesc, "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);
								
								dataValidationErrorDesc = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("dataValidationError",dataValidationErrorDesc);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + dataValidationErrorDesc, "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
		}	
		else
		{
			Logger.log("TRANSFAST_GET_CANCEL_REASON_IDS Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_CANCEL_REASON_IDS- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastCancelReasonCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String transfastCancelTransaction(ArrayList <String> exData) 
	{
		String apiName						= "TRANSFAST_CANCELTRANSACTION";
		String status 						= "P";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String sendCountryCode				= exData.get(1) == null ? "" : exData.get(1);
		String tfpin						= exData.get(2) == null ? "" : exData.get(2);
		String cancelReasonId				= exData.get(3) == null ? "" : exData.get(3);
		String userId						= "-7";
		
		String apiResponse = "FAIL";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_CancelTransaction getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastCancelTransaction", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_CancelTransaction  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_CancelTransaction :", "API_TransFastIntegrations.java", "transfastCancelTransaction", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfpin);
			reqValueList.add(cancelReasonId);

			api.setReqValueList(reqValueList);			
			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO,groupId);

			Logger.log("TransFast_CancelTransaction getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> relTxnData = new ArrayList<String>();

			relTxnData.add(groupId);	
			relTxnData.add(userId);
			relTxnData.add(tfpin);
			relTxnData.add(cancelReasonId);
			relTxnData.add(api.getRequestBody());	
			relTxnData.add(status);	
			relTxnData.add("Y");	
			relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFCancelTransaction(relTxnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFCancelTransaction ", "API_TransFastIntegrations.java", "transfastCancelTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + api.getResponseType() , "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO,groupId);
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
					apiResponse = "SUCCESS";
				}
				else
				{
					status = "F";
					apiResponse = "FAIL";
				}
				
				int updateResult = -1;
					
			    relTxnData = new ArrayList<String>();
			    
			    relTxnData.add(groupId);//0 
			    relTxnData.add(userId);//1  
			    relTxnData.add(apiResponse);//2
			    relTxnData.add(status);//3
			    relTxnData.add(""+insertResult);//4
			    relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
					
				Logger.log("updateTFCancelTransaction  relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO, groupId);

				try
				{
					updateResult = transIntCntrl.updateTFReleaseTransaction(relTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFReleaseTransaction relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "transfastCancelTransaction", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response apiResponse : " + apiResponse, "API_TransFastIntegrations.java", "transfastCancelTransaction", null, Logger.INFO,groupId);
		
		return apiResponse;
	}
	
	public String transfastTownsIntegration(String groupId,String recvCountryCode ,String stateId,String cityId)
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_TOWNS_INTEGRATION";
		
		String statusName = "", statusId ="",res="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_TOWN_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_TOWN_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_TOWN_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_TOWN_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_TOWN_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_TOWN_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_TOWN_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvCountryCode);
			reqValueList.add(stateId);
			reqValueList.add(cityId);
			
			api.setReqValueList(reqValueList);
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_TOWN_INTEGRATION getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_TOWN_INTEGRATION", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_TOWN_INTEGRATION", null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_TOWN_INTEGRATION", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_TOWN_INTEGRATION", null, Logger.INFO,groupId);
		}
		return res;
	}
	
	public HashMap<String, String> amendBusinessTxnIntegration(ArrayList<String> txnDtlData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName				= "TRANSFAST_AMEND_BUSINESS_INVOICETXN";
		String status 				= "F";

		String groupId			= txnDtlData.get(0)  == null ? "" : txnDtlData.get(0); 
		String senderName		= txnDtlData.get(1)  == null ? "" : txnDtlData.get(1);
		String senderAddress	= txnDtlData.get(2)  == null ? "" : txnDtlData.get(2);
		String senderZipCode	= txnDtlData.get(3)  == null ? "" : txnDtlData.get(3);
		String senderPhoneMobile= txnDtlData.get(4)  == null ? "" : txnDtlData.get(4);
		String senderCountryCode= txnDtlData.get(5)  == null ? "" : txnDtlData.get(5);
		String nationality		= txnDtlData.get(6)  == null ? "" : txnDtlData.get(6);
		String state			= txnDtlData.get(7)  == null ? "" : txnDtlData.get(7);
		String city				= txnDtlData.get(8)  == null ? "" : txnDtlData.get(8);
		String idType			= txnDtlData.get(9)  == null ? "" : txnDtlData.get(9);
		String idNumber			= txnDtlData.get(10)  == null ? "" : txnDtlData.get(10);
		String idExpiryDate		= txnDtlData.get(11)  == null ? "" : txnDtlData.get(11);
		String dob				= txnDtlData.get(12)  == null ? "" : txnDtlData.get(12);
		String recvName			= txnDtlData.get(13)  == null ? "" : txnDtlData.get(13);
		String recvMobileNo		= txnDtlData.get(14)  == null ? "" : txnDtlData.get(14);
		String recvCountryCode	= txnDtlData.get(15)  == null ? "" : txnDtlData.get(15); 
		String recvAddress		= txnDtlData.get(16)  == null ? "" : txnDtlData.get(16); 
		String recvZipCode		= txnDtlData.get(17)  == null ? "" : txnDtlData.get(17); 
		String recvCurrencyCode	= txnDtlData.get(18)  == null ? "" : txnDtlData.get(18);
		String refNo			= txnDtlData.get(19)  == null ? "" : txnDtlData.get(19); 		
		String purpose			= txnDtlData.get(20)  == null ? "" : txnDtlData.get(20); 
		String sourceOfFund		= txnDtlData.get(21)  == null ? "" : txnDtlData.get(21);
		String bankId			= txnDtlData.get(22)  == null ? "" : txnDtlData.get(22);
		String bankBranchId		= txnDtlData.get(23)  == null ? "" : txnDtlData.get(23);
		String recvAccNo		= txnDtlData.get(24)  == null ? "" : txnDtlData.get(24); 
		String recvAccType		= txnDtlData.get(25)  == null ? "" : txnDtlData.get(25); 
		String recvAmount		= txnDtlData.get(26)  == null ? "" : txnDtlData.get(26);
		String fee				= txnDtlData.get(27)  == null ? "" : txnDtlData.get(27);
		String recvModeCode		= txnDtlData.get(28)  == null ? "" : txnDtlData.get(28);
		String custType			= txnDtlData.get(29)  == null ? "" : txnDtlData.get(29);
		String recvCustType		= txnDtlData.get(30)  == null ? "" : txnDtlData.get(30);
		String tfpin			= txnDtlData.get(31)  == null ? "" : txnDtlData.get(31);
		String apiResponse		="FAIL";
		
		String paymentModeId = recvModeCode;
				
		if(!"C".equals(paymentModeId))
		{
			bankId 			= "";
			bankBranchId 	= "";
			recvAccNo 		= "";
			recvAccType 	= "";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails()  ", "API_TransFastIntegrations.java","Amend_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("Transfast Amend Api  properties not found:", "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if("INDIVIDUAL".equals(custType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),senderCountryCode+"_P2P_"+propSendApiName);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),senderCountryCode+"_"+propSendApiName);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for Amend_TFIntegrations :", "API_TransFastIntegrations.java", "Amend_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(senderName);//0
			reqValueList.add(senderAddress);//1
			reqValueList.add(senderZipCode);//2
			reqValueList.add(senderPhoneMobile);//3
			reqValueList.add(senderCountryCode);//4
			reqValueList.add(nationality);//5
			reqValueList.add(state);//6
			reqValueList.add(city);//7
			reqValueList.add(idType);//8
			reqValueList.add(idNumber);//9
			reqValueList.add(idExpiryDate);//10
			reqValueList.add(dob);//11
			reqValueList.add(recvName);//12
			reqValueList.add(recvMobileNo);//13
			reqValueList.add(recvCountryCode);//14
			reqValueList.add(recvCountryCode);//15
			reqValueList.add(recvAddress);//16
			reqValueList.add(recvZipCode);//17
			reqValueList.add(recvCurrencyCode);//18
			reqValueList.add(purpose);//19
			reqValueList.add(sourceOfFund);//20
			reqValueList.add(refNo);//21
			reqValueList.add(fee);//22
			reqValueList.add(bankId);//23
			reqValueList.add(bankBranchId);//24
			reqValueList.add(recvAccNo);//25
			reqValueList.add(recvAccType);//26
			reqValueList.add(recvCurrencyCode);//27
			reqValueList.add(recvAmount);//28
			reqValueList.add(paymentModeId);//29
			if("INDIVIDUAL".equals(custType))
			{
				reqValueList.add("true");//30
			}
			else
			{
				reqValueList.add("false");//30
			}
			
			if("INDIVIDUAL".equals(recvCustType))
			{
				reqValueList.add("true");//31
				if(recvName.indexOf(" ") > -1)
				{
					String name[]  = recvName.split(" ");
					reqValueList.add(recvName.substring(0,recvName.indexOf(" ")));//32
					reqValueList.add(recvName.substring(recvName.indexOf(" ")+1,recvName.length()));//33
				}
				else
				{
					reqValueList.add(recvName);//32
					reqValueList.add(recvName);//33
				}
			}
			else
			{
				reqValueList.add("false");//31
				reqValueList.add("");//32
				reqValueList.add("");//33
			}
			reqValueList.add(tfpin);//34
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_InvoiceTxn getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> txnData = new ArrayList<>();

			txnData.add(groupId);	
			txnData.add("-7");
			txnData.add(senderName);
			txnData.add(recvName);
			txnData.add(senderCountryCode);
			txnData.add(recvCurrencyCode);
			txnData.add(tfpin);
			txnData.add(api.getRequestBody());	
			txnData.add(status);	
			txnData.add(refNo);
			txnData.add("Y");
			txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //12 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFAmendBusinessInvoiceTxn(txnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFAmendBusinessInvoiceTxn()", "API_TransFastIntegrations.java", "Amend_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertTFAmendBusinessInvoiceTxn() insertResult : "+insertResult, "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("Amend_TFIntegrations Res :" + res, "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.INFO,groupId);
				
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
					apiResponse = "SUCCESS";
				}
				else
				{
					status = "F";
					apiResponse = "FAIL";
				}
				
				int updateResult = -1;
				txnData = new ArrayList<String>();
	
				txnData.add(groupId);//0 strGroupId
				txnData.add("-7");//1 userId
				txnData.add(""+insertResult);//2 trsId
				txnData.add(apiResponse); //3
				txnData.add(status);//4
				txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateTFAmendBusinessInvoiceTxn(txnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFInvoiceTxn txnData : " + txnData, "API_TransFastIntegrations.java", "Amend_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("apiResponse",apiResponse);
				respResult.put("TfPin",tfpin);
				respResult.put("status",status);
				
				Logger.log("updateTFAmendBusinessInvoiceTxn() updateResult :" + updateResult, "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "Amend_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> debitTransactionIntegration(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName				= "DEBIT_TRANSACTION";
		String status 				= "F";

		String groupId							= exData.get(0) == null ? "" : exData.get(0);
		String userId							= exData.get(1) == null ? "" : exData.get(1); 
		String rgtn								= exData.get(2) == null ? "" : exData.get(2);
		String customerDebitAmount				= exData.get(3) == null ? "" : exData.get(3);
		String referenceCode					= exData.get(4) == null ? "" : exData.get(4);
		String branchsolId						= exData.get(5) == null ? "" : exData.get(5);
		String processorUserId					= exData.get(6) == null ? "" : exData.get(6);
		String custDebitAcctId					= exData.get(7) == null ? "" : exData.get(7);
		String recvIsoCountryCode				= exData.get(8) == null ? "" : exData.get(8);
		String recvCurrencyCode					= exData.get(9) == null ? "" : exData.get(9);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="",username = "",password = "";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in DEBIT_TRANSACTION getApiPropDetails()  ", "API_TransFastIntegrations.java","debit_transaction", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username 		  = propMap.get("username") == null ? "" : propMap.get("username");
				password 		  = propMap.get("password") == null ? "" : propMap.get("password");
				//solId 			  = propMap.get("solId") == null ? "" : propMap.get("solId");
				//processorUserId   = propMap.get("processorUserId") == null ? "" : propMap.get("processorUserId");
				//custDebitAcctId   = propMap.get("custDebitAcctId") == null ? "" : propMap.get("custDebitAcctId");
			}
			else
			{
				Logger.log("DEBIT_TRANSACTION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = getdebitAcessToken(exData);
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for DEBIT_TRANSACTION :", "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
			}
			
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
	    	String nonce = (UUID.randomUUID().toString()).replaceAll("-", "");

	    	String signatureData = nonce+":"+timeStamp+":"+username+":"+password;
	    	
	    	String strSHAValue =  RGUtil.generateSHA512HashValueFDB(signatureData);
	    	
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Nonce", nonce);
			reqPropertyMap.put("Timestamp", timeStamp);
			reqPropertyMap.put("Signature", strSHAValue);
			reqPropertyMap.put("Authorization", "Bearer "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
		
			reqValueList.add(branchsolId);	
			reqValueList.add(referenceCode);
			reqValueList.add(processorUserId);
			reqValueList.add(custDebitAcctId);
			reqValueList.add(customerDebitAmount);
			reqValueList.add(recvIsoCountryCode);
			reqValueList.add(recvCurrencyCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("DEBIT_TRANSACTION getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);

			Logger.log("DEBIT_TRANSACTION getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.CONF,groupId);

			Logger.log("DEBIT_TRANSACTION getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.CONF,groupId);
			
			// insert integration Experian data 
			ArrayList<String> txnData = new ArrayList<>();
			
			txnData.add(groupId); //0	
			txnData.add(userId);
			txnData.add(rgtn);
			txnData.add(branchsolId);
			txnData.add(referenceCode);//4
			txnData.add(processorUserId);
			txnData.add(custDebitAcctId);
			txnData.add(customerDebitAmount);
			txnData.add(api.getRequestBody());	
			txnData.add(status);	
			txnData.add("Y");
			txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertDebitTransaction(txnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertDebitTransaction()", "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertDebitTransaction: insertResult : "+insertResult, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO, groupId);
			
			
			String encryptData = "";
			try
			{
				encryptData = CryptoUtils.fdbDebitAESEncrypt(groupId, api.getRequestBody());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling fdbDebitAESEncrypt txnData : " + api.getRequestBody(), "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
			}
			
			JSONObject data = new JSONObject();
			try
			{
				data.put("data", encryptData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling fdbDebitAESDecrypt txnData : " +res, "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
			}
			
			api.setRequestBody(data.toString());
			
			Logger.log("DEBIT_TRANSACTION getRequestBody() encrypted :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.CONF,groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("DEBIT_TRANSACTION is stopped : " + api.toString() , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);	
				}
				
				Logger.log("DEBIT_TRANSACTION res :" + res, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
				
				String decryptedResponse = "";
				
				if(null != res && !"".equals(res))
				{
					if(!("Y".equals(api.getApiSimulatorFlag()) && "Y".equals(api.getApiSimulatorFlagDB())))
					{
						res = res.replaceAll("\"", "").trim();
					}
					
					if(!("Y".equals(api.getApiSimulatorFlagDB())))
					{
						try
						{
							decryptedResponse = CryptoUtils.fdbDebitAESDecrypt(groupId, res);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling fdbDebitAESDecrypt txnData : " +res, "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
						}
					}
				}
				
				Logger.log("DEBIT_TRANSACTION decryptedResponse :" + decryptedResponse, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);

				if(decryptedResponse == null || "".equals(decryptedResponse))
				{
					if("Y".equals(api.getApiSimulatorFlag()) && "Y".equals(api.getApiSimulatorFlagDB()))
					{	
						decryptedResponse = res;
					}
				}
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(decryptedResponse);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);	
				
				//String statusName = "",statusId = "", tfPIN = "",transactionDate = "";
				String responseMessage = "",responseCode = "", responseData = "";
				String transactionID = "",transactionStatus = "", transactionDate = "";
				
				responseMessage 	= resultHM.get("ResponseMessage") == null ? "" : resultHM.get("ResponseMessage").trim();
				responseCode 		= resultHM.get("ResponseCode") == null ? "" : resultHM.get("ResponseCode").trim();
				responseData 		= resultHM.get("Data") == null ? "" : resultHM.get("Data").trim();
				
				if(null != responseCode && !"".equals(responseCode) && "00".equalsIgnoreCase(responseCode))
				{
					status="S";
					if(null != responseData  && !"".equals(responseData))
					{
						reqData = new ArrayList<String>();
						reqData.add(responseData);
				
						Map<String,String> extraParamHm = trjsonp.readJSONRequestData(reqData);
				
					if(null != extraParamHm && extraParamHm.size() > 0)
						resultHM.putAll(extraParamHm);
					}
				}
				
				transactionID 			= resultHM.get("TransactionID") == null ? "" : resultHM.get("TransactionID").trim();
				transactionStatus 		= resultHM.get("TransactionStatus") == null ? "" : resultHM.get("TransactionStatus").trim();
				transactionDate 		= resultHM.get("TransactionDate") == null ? "" : resultHM.get("TransactionDate").trim();
				
				if(null != resultHM && resultHM.size() > 0)
					respResult.putAll(resultHM);
				
				txnData = new ArrayList<String>();
				int updateResult=-1;
	
				txnData.add(groupId);			//0 strGroupId
				txnData.add(userId);			//1 userId
				txnData.add(rgtn);				//2 rgtn
				txnData.add(""+insertResult);	//3
				txnData.add(decryptedResponse); 				//4
				txnData.add(status);			//5
				txnData.add(responseCode);		//6
				txnData.add(responseMessage);	//7
				txnData.add(transactionID);		//8
				txnData.add(transactionStatus);	//9
				txnData.add(transactionDate);	//10
				txnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 11 updatedUlId
				
				try
				{
					updateResult = transIntCntrl.updateDebitTransaction(txnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateDebitTransaction txnData : " + txnData, "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateDebitTransaction: updateResult :" + updateResult, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
		
		return respResult;
	}

	public String getdebitAcessToken(ArrayList<String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName				= "GET_DEBIT_ACCESS_TOKEN";
		String status 				= "F";
		String authToken="";

		String groupId							= exData.get(0) == null ? "" : exData.get(0);
		String userId							= exData.get(1) == null ? "" : exData.get(1); 
		String rgtn								= exData.get(2) == null ? "" : exData.get(2);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",username = "",password = "",reqUserName = "",reqPassword = "";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in GET_DEBIT_ACCESS_TOKEN getApiPropDetails()  ", "API_TransFastIntegrations.java","debit_transaction", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username = propMap.get("username") == null ? "" : propMap.get("username");
				password = propMap.get("password") == null ? "" : propMap.get("password");
				reqUserName = propMap.get("reqUserName") == null ? "" : propMap.get("reqUserName");
				reqPassword = propMap.get("reqPassword") == null ? "" : propMap.get("reqPassword");
			}
			else
			{
				Logger.log("GET_DEBIT_ACCESS_TOKEN  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
	    	String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
	    	String nonce = (UUID.randomUUID().toString()).replaceAll("-", "");

	    	String signatureData = nonce+":"+timeStamp+":"+username+":"+password;
	    	
	    	String strSHAValue =  RGUtil.generateSHA512HashValueFDB(signatureData);
	    	
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Nonce", nonce);
			reqPropertyMap.put("Timestamp", timeStamp);
			reqPropertyMap.put("Signature", strSHAValue);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(reqUserName);
			reqValueList.add(reqPassword);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("GET_DEBIT_ACCESS_TOKEN getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);

			Logger.log("GET_DEBIT_ACCESS_TOKEN getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.CONF,groupId);

			Logger.log("GET_DEBIT_ACCESS_TOKEN getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.CONF,groupId);
			
			String encryptData = "";
			try
			{
				encryptData = CryptoUtils.fdbDebitAESEncrypt(groupId, api.getRequestBody());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling fdbDebitAESEncrypt txnData : " + api.getRequestBody(), "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
			}
			
			JSONObject data = new JSONObject();
			try
			{
				data.put("data", encryptData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling fdbDebitAESDecrypt txnData : " +res, "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
			}
			
			api.setRequestBody(data.toString());
			
			Logger.log("GET_DEBIT_ACCESS_TOKEN getRequestBody() encrypted :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "debit_transaction", null, Logger.CONF,groupId);

			// insert integration Experian data 
			
			String token = "",tokenExpireTime = "", transactionDate = "";
	
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("GET_DEBIT_ACCESS_TOKEN is stopped : " + api.toString() , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);	
			}
			
			Logger.log("GET_DEBIT_ACCESS_TOKEN res :" + res, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
			
			String decryptedResponse = "";
			
			if(null != res && !"".equals(res))
			{
				
				res = res.replaceAll("\"", "").trim();
				try
				{
					decryptedResponse = CryptoUtils.fdbDebitAESDecrypt(groupId, res);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling fdbDebitAESDecrypt txnData : " +res, "API_TransFastIntegrations.java", "debit_transaction", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("GET_DEBIT_ACCESS_TOKEN decryptedResponse :" + decryptedResponse, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
			
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
			ArrayList<String> reqData = new ArrayList<String>();
			
			reqData.add(decryptedResponse);
			
			Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
			
			Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);	
					
			//String statusName = "",statusId = "", tfPIN = "",transactionDate = "";
			
			String responseMessage = "",responseCode = "", responseData = "";
			
			responseMessage 	= resultHM.get("ResponseMessage") == null ? "" : resultHM.get("ResponseMessage");
			responseCode 		= resultHM.get("ResponseCode") == null ? "" : resultHM.get("ResponseCode").trim();
			responseData 		= resultHM.get("Data") == null ? "" : resultHM.get("Data");
			
			if(null != responseCode && !"".equals(responseCode) && "200".equalsIgnoreCase(responseCode))
			{
				status="S";
				if(null != responseData  && !"".equals(responseData))
				{
					reqData = new ArrayList<String>();
					reqData.add(responseData);
			
					Map<String,String> extraParamHm = trjsonp.readJSONRequestData(reqData);
			
				if(null != extraParamHm && extraParamHm.size() > 0)
					resultHM.putAll(extraParamHm);
				}
			}
			token 			= resultHM.get("token") == null ? "" : resultHM.get("token");
			tokenExpireTime 		= resultHM.get("TokenExpireTime") == null ? "" : resultHM.get("TokenExpireTime");
			
			authToken = token;
			Logger.log("final response token : " + token+ " tokenExpireTime :"+tokenExpireTime , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
			
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + authToken, "API_TransFastIntegrations.java", "debit_transaction", null, Logger.INFO,groupId);
		
		return authToken;
	}
	public HashMap<String, String> getTransfastPayers(ArrayList <String> exData)
	{

		HashMap<String,String> respResult =new HashMap<String,String>();
		

		String apiName						= "TRANSFAST_GET_PAYERS_LIST";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String sendCountryCode				= exData.get(2) == null ? "" : exData.get(2);
		String sendCurrencyCode				= exData.get(3) == null ? "" : exData.get(3);
		String recvCountryCode				= exData.get(4) == null ? "" : exData.get(4);
		String recvCurrencyCode				= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode					= exData.get(6) == null ? "" : exData.get(6);
		String paymentModeId="";					
		
		if("CP".equalsIgnoreCase(recvModeCode))
		{
			paymentModeId="2";
		}
		else if("MW".equalsIgnoreCase(recvModeCode))
		{
			paymentModeId="G";
		}
		else if("DC".equalsIgnoreCase(recvModeCode))
		{
			paymentModeId="C";
		}
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_GET_PAYERS_LIST getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastPayersListCatalogs", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_GET_PAYERS_LIST Api  properties not found", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_PAYERS_LIST :", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode);
			reqValueList.add(paymentModeId);
			reqValueList.add(sendCurrencyCode);
			reqValueList.add(recvCurrencyCode);
			
			api.setReqValueList(reqValueList);			
			
			String res = "",totalCount="",masterPayerResults="",errorCode="",errorMsg="";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_GET_PAYERS_LIST getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_GET_PAYERS_LIST getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_GET_PAYERS_LIST getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.CONF,groupId);
			

			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvModeCode);//2				
			exrateData.add(sendCurrencyCode);//3			
			exrateData.add(recvCountryCode);//4
			exrateData.add(recvCurrencyCode);	//5			
			exrateData.add(api.getRequestBody());	//6
			exrateData.add(status);	//7				
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 
			exrateData.add(api.getReqMethod());//9			
			exrateData.add(api.getApiUrl());//10	
									
			int insertResult	= -1;
						
			try
			{
				insertResult = transIntCntrl.insertTransfastGetPayers(exrateData);
			}
			catch(Throwable t)
			{
				 Logger.log("insertTransfastGetPayers- Error in calling insertTransfastGetPayers()", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", t, Logger.CRITICAL, groupId);
			}
						
			Logger.log("insertTransfastGetPayers- "+userId+",insertResult:"+insertResult, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO, groupId);
									
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);	
				}
			
			 Logger.log("TRANSFAST_GET_PAYERS_LIST - Res :" + res, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
			
			}
			if (null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_PAYERS_LIST response:", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);	
				
				totalCount 			= resultHM.get("TotalCount") == null ? "" : resultHM.get("TotalCount");
				masterPayerResults  = resultHM.get("MasterPayerResults") == null ? "" : resultHM.get("MasterPayerResults");
				
				/*
				if (!"".equals(masterPayerResults) )
				{
						try 
						{
							JSONArray ary = new JSONArray(masterPayerResults);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
								
								payerInternalCode   = resultParseHM.get("PayerInternalCode") == null ? "" :  resultParseHM.get("PayerInternalCode");
								payerName			= resultParseHM.get("PayerName") == null ? "" :  resultParseHM.get("PayerName");
								payerDetailsResults = resultParseHM.get("PayerDetailsResults") == null ? "" : resultParseHM.get("PayerDetailsResults");
	
								respResult.put("payerInternalCode", payerInternalCode);
								respResult.put("payerName", payerName);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing masterPayerResults block ", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("payerInternalCode :" + payerInternalCode, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
				}*/
				
				if (totalCount !=null && !totalCount.equalsIgnoreCase(""))
				{
					status="S";
				}
				
				//return Hashmap
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				respResult.put("apiStatus", status);
				
				String businessError = resultHM.get("BusinessErrors") == null ? "" : resultHM.get("BusinessErrors");
				String dataValidationError = resultHM.get("DataValidationErrors") == null ? "" : resultHM.get("DataValidationErrors");
				
				if (!"".equals(businessError) || !"".equals(dataValidationError))
				{
					if(!"".equals(businessError))
					{
						try 
						{
							JSONArray ary = new JSONArray(businessError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
								
								errorCode = resultParseHM.get("ErrorCode") == null ? "" :  resultParseHM.get("ErrorCode");
								errorMsg = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("errorCode", errorCode);
								respResult.put("errorMsg", errorMsg);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block ", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", t, Logger.CRITICAL, groupId);
						}
					
						Logger.log("businessError :" + errorMsg, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);

					}
					
					if(!"".equals(dataValidationError))
					{
						try 
						{
							JSONArray ary = new JSONArray(dataValidationError);
						
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(0);
								
								ArrayList<String> reqJsonData = new ArrayList<String>();
								
								reqJsonData.add(jsonobject.toString());
							
								com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser jsonParser = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
								Map<String,String> resultParseHM = jsonParser.readJSONRequestData(reqJsonData);	
											
								Logger.log("parsed map : " + resultParseHM, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
								
								errorCode = resultParseHM.get("ErrorCode") == null ? "" :  resultParseHM.get("ErrorCode");
								errorMsg = resultParseHM.get("Message") == null ? "" :  resultParseHM.get("Message");
							
								respResult.put("errorCode",errorCode);
								respResult.put("errorMsg",errorMsg);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in parsing error block", "API_TransFastIntegrations.java", "transfastPayersListCatalogs", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("dataValidationError :" + errorMsg, "TRANSFAST_GET_PAYERS_LIST.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
					}
				}
			}
			else
			{
				Logger.log("TRANSFAST_GET_PAYERS_LIST API Response Blank: " + res, "TRANSFAST_GET_PAYERS_LIST.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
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
					updateResult = transIntCntrl.updateTransfastGetPayers(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log("updateTransfastGetPayers- Error while calling updateTransfastGetPayers exrateData : " + exrateData, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateTransfastGetPayers :" + updateResult, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
		
		}	
		else
		{
			Logger.log("TRANSFAST_GET_PAYERS_LIST Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_GET_PAYERS_LIST- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> transfastGetOccupation(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName				= "TRANSFAST_GET_OCCUPATION";
		String status 				= "F";	
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String res = "";
	

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) 
		{
		api.setReqMethod("GET");

		api.setPostQueryParamFlag(false);

		TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

		HashMap<String, String> propMap = new HashMap<String, String>();

		String readTimeOut = "", connectionTimeOut = "", authToken = "";

		try 
		{
			propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
		} 
		catch (Throwable t) 
		{
			Logger.log("4003 Error in TRANSFAST_GET_OCCUPATION getApiPropDetails()  ","API_TransFastIntegrations.java", "TRANSFAST_GET_OCCUPATION", t, Logger.CRITICAL,
			api.getGroupId());
		}

		Logger.log("Inside propMap not null : " + propMap, "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.DEBUG, groupId);

		if (null != propMap && propMap.size() > 0) 
		{
			readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
			connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
		} 
		else
		{
			Logger.log("TRANSFAST_GET_OCCUPATION Api  properties not found  for userId  :","API_TransFastIntegrations.java", "TRANSFAST_GET_OCCUPATION", null, Logger.DEBUG, groupId);
		}

		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
		
		try 
		{
			authToken = transIntCntrl.getAuthDetails(api.getGroupId(), propApiName);
		}
		catch (Throwable t) 
		{
			Logger.log("Erro while getting authtoken for TRANSFAST_GET_OCCUPATION :","API_TransFastIntegrations.java", "TRANSFAST_GET_OCCUPATION", t, Logger.CRITICAL, groupId);
		}

		HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
		reqPropertyMap.put("Accept", "application/json");
		reqPropertyMap.put("Content-Type", "application/json");
		reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
		reqPropertyMap.put("Authorization", "Credentials " + authToken);

		api.setReqPropertyMap(reqPropertyMap);
				
		ArrayList<String> reqValueList = new ArrayList<String>();

		reqValueList.add(api.getApiUrl());//URL

		api.setReqValueList(reqValueList);
	
		api.setRequestBodyData();
	
		Logger.log("getIntegrationDetails() :" + api.toString() + ":", "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.INFO, groupId);
		
		int insertResult	= -1;
		
		ArrayList<String> catalogReqData = new ArrayList<String>(); 
		
		catalogReqData.add(groupId);//0			
		catalogReqData.add("-7");	//1
		catalogReqData.add("OCCUPATION");//2
		catalogReqData.add(api.getRequestBody()+"senderOccupation");//3
		catalogReqData.add("F");	//4
		catalogReqData.add(api.getReqMethod());//5
		catalogReqData.add(api.getApiUrl());//6
		catalogReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
					
		try
		{
			insertResult = transIntCntrl.insertTransfastCatalog(catalogReqData);
		}
		catch(Throwable t)
		{
			Logger.log(apiName+ "Error in calling insertTransfastCatalog()", "TRANSFAST_GET_OCCUPATION.java", "TRANSFAST_GET_OCCUPATION", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("insertResult : " + insertResult, "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.INFO, groupId);

		String id="",name="";
		if (insertResult > 0) 
		{
			if ("N".equals(api.getStopFlag())) 
			{
				res = api.executeApi();
			}
			else 
			{
				Logger.log("Daemon is stopped : " + api.toString(), "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.INFO, groupId);
			}

			Logger.log("res :" + api.getResponseType(), "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.INFO, groupId);

			if(null!=res && !"".equals(res)) 
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				HashMap<String, String> resultHM = new HashMap<>();
				
				reqData.add(res);
				try 
				{
					resultHM = trjsonp.readJSONRequestData(reqData);
				} 
				catch (Throwable t)
				{
					Logger.log("Errro while parsing TRANSFAST_GET_OCCUPATION response:", "API_TransFastIntegrations.java", "transfastGetOccupation", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastGetOccupation", null, Logger.INFO,groupId);	
				
				String totalCount 			= resultHM.get("TotalCount") == null ? "" : resultHM.get("TotalCount");
				String senderOccupation     = resultHM.get("SenderOccupation") == null ? "" : resultHM.get("SenderOccupation");
				
				if (null != totalCount && !"".equalsIgnoreCase(totalCount))
				{
					status="S";
				}
				
				//return Hashmap
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				respResult.put("apiStatus", status);
				respResult.put("totalCount",totalCount);
				respResult.put("senderOccupation", senderOccupation);
			}
			else
			{
				Logger.log("TRANSFAST_GET_OCCUPATION API Response Blank: " + res, "TRANSFAST_GET_OCCUPATION.java", "transfastGetOccupation", null, Logger.INFO,groupId);
			}

			int updateResult = -1;
			
			if (null!=res && !"".equalsIgnoreCase(res))
			{
				catalogReqData = new ArrayList<String>(); 
				
				catalogReqData.add(groupId);//0			
				catalogReqData.add("-7");	//1
				catalogReqData.add(res);	//2
				catalogReqData.add("S");	//3
				catalogReqData.add(""+insertResult);//4
				catalogReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
							
				try
				{
					updateResult = transIntCntrl.updateTransfastCatalog(catalogReqData);
				}
				catch(Throwable t)
				{
					Logger.log(apiName+ "Error in calling insertSwiftXCreateQuote()", "TRANSFAST_GET_OCCUPATION.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.INFO, groupId);
		}
	} 
	else 
	{
		Logger.log("Integration is stopped due to issues " + api.toString(), "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.INFO, groupId);
	}

	Logger.log("final response apiResponse : " + respResult, "API_TransFastIntegrations.java","TRANSFAST_GET_OCCUPATION", null, Logger.INFO, groupId);

	return respResult;
	}

	public HashMap<String,String> transfastGetSourceOfFunds(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
			
		String apiName				= "TRANSFAST_GET_SOURCE_OF_FUNDS";
		String status 				= "F";	
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String res = "";	
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("GET");
	
			api.setPostQueryParamFlag(false);
	
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
	
			HashMap<String, String> propMap = new HashMap<String, String>();
	
			String readTimeOut = "", connectionTimeOut = "", authToken = "";
	
			try 
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t) 
			{
				Logger.log("4003 Error in TRANSFAST_GET_OCCUPATION getApiPropDetails()  ","API_TransFastIntegrations.java", "TRANSFAST_GET_SOURCE_OF_FUNDS", t, Logger.CRITICAL,api.getGroupId());
			}
	
			Logger.log("Inside propMap not null : " + propMap, "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.DEBUG, groupId);
	
			if (null != propMap && propMap.size() > 0) 
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} 
			else
			{
				Logger.log("TRANSFAST_GET_OCCUPATION Api  properties not found  for userId  :","API_TransFastIntegrations.java", "TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.DEBUG, groupId);
			}
	
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
		
			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(), propApiName);
			}
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_GET_SOURCE_OF_FUNDS :","API_TransFastIntegrations.java", "TRANSFAST_GET_SOURCE_OF_FUNDS", t, Logger.CRITICAL, groupId);
			}
	
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials " + authToken);
	
	        api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
	
			reqValueList.add(api.getApiUrl());
	
			api.setReqValueList(reqValueList);
	
			api.setRequestBodyData();
	
			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.INFO, groupId);
	
			// insert integration Experian data
			int insertResult=-1;
			ArrayList<String> catalogReqData = new ArrayList<String>(); 
			
			catalogReqData.add(groupId);//0			
			catalogReqData.add("-7");	//1
			catalogReqData.add("SOURCEOFFUND");//2
			catalogReqData.add(api.getRequestBody());//3
			catalogReqData.add("F");	//4
			catalogReqData.add(api.getReqMethod());//5
			catalogReqData.add(api.getApiUrl());//6
			catalogReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
						
			try
			{
				insertResult = transIntCntrl.insertTransfastCatalog(catalogReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertTransfastCatalog()", "TRANSFAST_GET_OCCUPATION.java", "TRANSFAST_GET_OCCUPATION", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : " + insertResult, "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.INFO, groupId);
	
			if (insertResult > 0) 
			{
				if ("N".equals(api.getStopFlag())) 
				{
					res = api.executeApi();
				}
				else 
				{
					Logger.log("Daemon is stopped : " + api.toString(), "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.INFO, groupId);
				}
	
				Logger.log("res :" + res, "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.INFO, groupId);
	
				String totalCount="",sourceOfFunds="";
				
				if(null!=res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					HashMap<String, String> resultHM = new HashMap<>();
					
					reqData.add(res);
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData);
					} 
					catch (Throwable t)
					{
						Logger.log("Errro while parsing TRANSFAST_GET_SOURCE_OF_FUNDS response:", "API_TransFastIntegrations.java", "transfastSourceOfFunds", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastSourceOfFunds", null, Logger.INFO,groupId);	
					
					totalCount 			= resultHM.get("TotalCount") == null ? "" : resultHM.get("TotalCount");
					sourceOfFunds     = resultHM.get("SourcesOfFunds") == null ? "" : resultHM.get("SourcesOfFunds");
					
					if (totalCount !=null && !totalCount.equalsIgnoreCase(""))
					{
						status="S";
					}
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("totalCount", totalCount);
					respResult.put("sourceOfFunds", sourceOfFunds);
				}
				else
				{
					Logger.log("TRANSFAST_GET_SOURCE_OF_FUNDS API Response Blank: " + res, "TRANSFAST_GET_SOURCE_OF_FUNDS.java", "transfastPayersListCatalogs", null, Logger.INFO,groupId);
				}
	
				int updateResult = -1;
				
				if (null!=res && !"".equalsIgnoreCase(res))
				{
					catalogReqData = new ArrayList<String>(); 
					
					catalogReqData.add(groupId);//0			
					catalogReqData.add("-7");	//1
					catalogReqData.add(res);	//2
					catalogReqData.add("S");	//3
					catalogReqData.add(""+insertResult);//4
					catalogReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
								
					try
					{
						updateResult = transIntCntrl.updateTransfastCatalog(catalogReqData);
					}
					catch(Throwable t)
					{
						Logger.log(apiName+ "Error in calling updateTransfastCatalog()", "TransfastIntegration.java", "TRANSFAST_GET_SOURCE_OF_FUNDS", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.INFO, groupId);
			}
		} 
		else 
		{
			Logger.log("Integration is stopped due to issues " + api.toString(), "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.INFO, groupId);
		}
	
		Logger.log("final response apiResponse : " + respResult, "API_TransFastIntegrations.java","TRANSFAST_GET_SOURCE_OF_FUNDS", null, Logger.INFO, groupId);
	
		return respResult;
	}
	
	public HashMap<String, String> createTFSenderWithOccupation(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TRANSFAST_SENDERIDCREATION_WITH_OCC";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String senderName		= exData.get(2) == null ? "" : exData.get(2);
		String address			= exData.get(3) == null ? "" : exData.get(3);
		String zipcode			= exData.get(4) == null ? "" : exData.get(4);
		String phoneMobile		= exData.get(5) == null ? "" : exData.get(5);
		String isIndividual		= exData.get(6) == null ? "" : exData.get(6);
		String countryISOCode	= exData.get(7) == null ? "" : exData.get(7);
		String nationalityISOCode = exData.get(8) == null ? "" : exData.get(8);
		String stateId		= exData.get(9) == null ? "" : exData.get(9);
		String cityId		= exData.get(10) == null ? "" : exData.get(10);
		String typeOfId		= exData.get(11) == null ? "" : exData.get(11);
		String idNumber		= exData.get(12) == null ? "" : exData.get(12);
		String idExpiryDate	= exData.get(13) == null ? "" : exData.get(13);
		String dateOfBirth 	= exData.get(14) == null ? "" : exData.get(14);
		String occupation 	= exData.get(16) == null ? "" : exData.get(16);
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();										
			reqValueList.add(senderName);	
			reqValueList.add(address);	
			reqValueList.add(zipcode);	
			reqValueList.add(phoneMobile);	
			reqValueList.add(isIndividual);	
			reqValueList.add(countryISOCode);	
			reqValueList.add(nationalityISOCode);	
			reqValueList.add(stateId);	
			reqValueList.add(cityId);	
			reqValueList.add(typeOfId);	
			reqValueList.add(idNumber);	
			reqValueList.add(idExpiryDate);	
			reqValueList.add(dateOfBirth);	
			reqValueList.add(occupation);
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_ExchangeRate getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.CONF,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);	
			exrateData.add(userId);	
			exrateData.add(senderName);
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("Y");
			exrateData.add("C");// create sender	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFSenderData(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFExchangeRate()", "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("SenderId",resultHM.get("SenderId") == null ? "" : resultHM.get("SenderId"));
				respResult.put("Name",resultHM.get("Name") == null ? "" :  resultHM.get("Name"));
				
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 trsId
					exrateData.add(res); //3
					exrateData.add(resultHM.get("SenderId") == null ? "" : resultHM.get("SenderId"));//4
					exrateData.add("S");//5
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateTFSenderData(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTFExchangeRate exrateData : " + exrateData, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response respResult : " + respResult, "API_TransFastIntegrations.java", "SenderIdCreations_TFIntegrations", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String transfastPurposeListTypeWiseIntegration(ArrayList<String> data) 
	{
		String apiName	= "TRANSFAST_GET_PURPOSE_LIST";
		String res = "";
		
		String groupId						= data.get(0) == null ? "" : data.get(0);
		String sendCountryCode				= data.get(1) == null ? "" : data.get(1);
		String recvCountryCode				= data.get(2) == null ? "" : data.get(2);
		String custType						= data.get(3) == null ? "" : data.get(3);
		String recvType						= data.get(4) == null ? "" : data.get(4);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_PURPOSE_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", apiName, null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_PURPOSE_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));
			
			Logger.log("TRANSFAST_PURPOSE_INTEGRATION for Recv Country " + recvCountryCode+",custType-"+custType+",recvType-"+recvType, "API_TransFastIntegrations.java", apiName, null, Logger.INFO,groupId);

			try 
			{
				if("INDIVIDUAL".equals(custType))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_P2P_"+propSendApiName);
					
					Logger.log("TRANSFAST_PURPOSE_INTEGRATION credentials used "+ sendCountryCode+"_P2P_"+propSendApiName, "API_TransFastIntegrations.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),sendCountryCode+"_"+propSendApiName);
					Logger.log("TRANSFAST_PURPOSE_INTEGRATION credentials used "+ sendCountryCode+"_"+propSendApiName, "API_TransFastIntegrations.java", apiName, null, Logger.INFO,groupId);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Error while getting authtoken for TransFast_ExchangeRate :", "API_TransFastIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}

			String senderIsIndividual= "TRUE", receiverIsIndividual="TRUE"; 
			
			if ("BUSINESS".equalsIgnoreCase(custType))
			{
				senderIsIndividual="FALSE";
			}
			if ("BUSINESS".equalsIgnoreCase(recvType))
			{
				receiverIsIndividual="FALSE";
			}	
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(recvCountryCode+"&senderIsIndividual="+senderIsIndividual+"&receiverIsIndividual="+receiverIsIndividual);	
			
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", apiName, null, Logger.INFO,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
				
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", apiName, null, Logger.INFO,groupId);	
			}
					
			Logger.log("res :" + res, "API_TransFastIntegrations.java", apiName, null, Logger.INFO,groupId);
		}	
		return res;
	}
	
	public HashMap<String, String> downloadedInvoicesV1 (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_DOWNLOAD_INVOICES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String paymentMode					= exData.get(2) == null ? "" : exData.get(2).trim();
		String asExcelFile					= exData.get(3) == null ? "" : exData.get(3);
		String includeDownloadedInvoices	= exData.get(4) == null ? "" : exData.get(4);
		String invoicesDownloadLimit 		= exData.get(5) == null ? "" : exData.get(5);
		String recvCountryCode 				= exData.get(6) == null ? "" : exData.get(6);
		String paymentName	 				= exData.get(7) == null ? "" : exData.get(7);
		String downloadType					= "PUT";
		
		com.api.remitGuru.component.util.APIHandler api = new com.api.remitGuru.component.util.APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			api.setOutputStreamRequired(false);
			
			com.api.remitGuru.web.controller.TransFastIntegrationsController transIntCntrl = new com.api.remitGuru.web.controller.TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			String includeDownloadedInvoicesDB="", invoicesDownloadLimitDB="";
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),propReceiveApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_DOWNLOAD_INVOICES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastdownloadedInvoices", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				includeDownloadedInvoicesDB  = propMap.get("IncludeDownloadedInvoices") == null ? "True" : propMap.get("IncludeDownloadedInvoices");
				invoicesDownloadLimitDB 		= propMap.get("InvoicesDownloadLimit") == null ? "50" : propMap.get("InvoicesDownloadLimit");
			
			}
			else
			{
				Logger.log("TRANSFAST_DOWNLOAD_INVOICES Api  properties not found", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if(!"".equals(recvCountryCode) && !"".equals(paymentName))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentName+ "_"+"TRANSFAST_RECV_INTEGRATIONS");
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),"TRANSFAST_RECV_INTEGRATIONS");
				}
				
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_PUT_PAYINVOICE :", "API_TransFastIntegrations.java", "transfastPutPayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			if ("C2".equalsIgnoreCase(paymentMode))
			{
				paymentMode="C";
			}
					
			String res = "";
			
			api.setRequestBodyData();
			
			api.setReqPropertyMap(reqPropertyMap);
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), includeDownloadedInvoicesDB,paymentMode));

			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(paymentMode);//2
			exrateData.add(includeDownloadedInvoices);//3
			exrateData.add(invoicesDownloadLimit);//4
			exrateData.add(api.getApiUrl());//5
			exrateData.add(status);	//6
			exrateData.add(downloadType);	//7
			exrateData.add(recvCountryCode);	//8 recvCountryCode
			exrateData.add(paymentName);	//9 paymentName
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertDownloadedInvoices(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertDownloadedInvoices()", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertDownloadedInvoices-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_DOWNLOAD_INVOICES - Res :" + res, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("Invoices",resultHM.get("Invoices") == null ? "" : resultHM.get("Invoices") );
				respResult.put("NoOfDownloadedTransactions",resultHM.get("NoOfDownloadedTransactions") == null ? "0" : resultHM.get("NoOfDownloadedTransactions") );
				respResult.put("NoOfRemainingTransactions",resultHM.get("NoOfRemainingTransactions") == null ? "0" :  resultHM.get("NoOfRemainingTransactions"));
				
				
				String noOfDownloadedTransactions	=resultHM.get("NoOfDownloadedTransactions") == null ? "0" : resultHM.get("NoOfDownloadedTransactions");
				String noOfRemainingTransactions	=resultHM.get("NoOfRemainingTransactions") == null ? "0" :  resultHM.get("NoOfRemainingTransactions");
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(noOfDownloadedTransactions);//5
					exrateData.add(noOfRemainingTransactions);//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateDownloadedInvoices(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateDownloadedInvoices: " + exrateData, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateDownloadedInvoices - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_DOWNLOAD_INVOICES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> downloadedInvoicesGetService (ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName						= "TRANSFAST_DOWNLOAD_INVOICES";
		String status 						= "F";
		String groupId						= exData.get(0) == null ? "" : exData.get(0);
		String userId						= exData.get(1) == null ? "" : exData.get(1);
		String paymentMode					= exData.get(2) == null ? "" : exData.get(2).trim();
		String asExcelFile					= exData.get(3) == null ? "" : exData.get(3);
		String includeDownloadedInvoices	= exData.get(4) == null ? "" : exData.get(4);
		String invoicesDownloadLimit 		= exData.get(5) == null ? "" : exData.get(5);
		String recvCountryCode 				= exData.get(6) == null ? "" : exData.get(6);
		String paymentName	 				= exData.get(7) == null ? "" : exData.get(7);
		String downloadType					= "GET";
		
		com.api.remitGuru.component.util.APIHandler api = new com.api.remitGuru.component.util.APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(false);
			api.setOutputStreamRequired(false);
			
			com.api.remitGuru.web.controller.TransFastIntegrationsController transIntCntrl = new com.api.remitGuru.web.controller.TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			String includeDownloadedInvoicesDB="", invoicesDownloadLimitDB="";
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),propReceiveApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_DOWNLOAD_INVOICES getApiPropDetails()  ", "API_TransFastIntegrations.java","transfastdownloadedInvoices", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				includeDownloadedInvoicesDB  = propMap.get("IncludeDownloadedInvoices") == null ? "True" : propMap.get("IncludeDownloadedInvoices");
				invoicesDownloadLimitDB 		= propMap.get("InvoicesDownloadLimit") == null ? "50" : propMap.get("InvoicesDownloadLimit");
			
			}
			else
			{
				Logger.log("TRANSFAST_DOWNLOAD_INVOICES Api  properties not found", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				if(!"".equals(recvCountryCode) && !"".equals(paymentName))
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),recvCountryCode + "_"+paymentName+ "_"+"TRANSFAST_RECV_INTEGRATIONS");
				}
				else
				{
					authToken = transIntCntrl.getAuthDetails(api.getGroupId(),"TRANSFAST_RECV_INTEGRATIONS");
				}
				
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_PUT_PAYINVOICE :", "API_TransFastIntegrations.java", "transfastPutPayInvoice", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			
			if ("C2".equalsIgnoreCase(paymentMode))
			{
				paymentMode="C";
			}
					
			String res = "";
			
			api.setRequestBodyData();
			
			api.setReqPropertyMap(reqPropertyMap);
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), includeDownloadedInvoicesDB,paymentMode));

			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);
			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			Logger.log("TRANSFAST_DOWNLOAD_INVOICES getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId); //0	
			exrateData.add(userId);//1
			exrateData.add(paymentMode);//2
			exrateData.add(includeDownloadedInvoices);//3
			exrateData.add(invoicesDownloadLimit);//4
			exrateData.add(api.getApiUrl());//5
			exrateData.add(status);	//6
			exrateData.add(downloadType);	//7
			exrateData.add(recvCountryCode);	//8 recvCountryCode
			exrateData.add(paymentName);	//9 paymentName
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertDownloadedInvoices(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertDownloadedInvoices()", "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertDownloadedInvoices-insertResult : "+insertResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
				}
				
				Logger.log("TRANSFAST_DOWNLOAD_INVOICES - Res :" + res, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
				
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				
				Logger.log("parsedResponse resultHM : " + resultHM , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);	
						
				respResult.put("apiCallFlag",api.getIntgCallFlag());	
				respResult.put("Invoices",resultHM.get("Invoices") == null ? "" : resultHM.get("Invoices") );
				respResult.put("NoOfDownloadedTransactions",resultHM.get("NoOfDownloadedTransactions") == null ? "0" : resultHM.get("NoOfDownloadedTransactions") );
				respResult.put("NoOfRemainingTransactions",resultHM.get("NoOfRemainingTransactions") == null ? "0" :  resultHM.get("NoOfRemainingTransactions"));
				
				
				String noOfDownloadedTransactions	=resultHM.get("NoOfDownloadedTransactions") == null ? "0" : resultHM.get("NoOfDownloadedTransactions");
				String noOfRemainingTransactions	=resultHM.get("NoOfRemainingTransactions") == null ? "0" :  resultHM.get("NoOfRemainingTransactions");
			
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
				    exrateData = new ArrayList<String>();
		
					exrateData.add(groupId);//0 strGroupId
					exrateData.add(userId);//1 userId
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);//3
					exrateData.add("S");//4
					exrateData.add(noOfDownloadedTransactions);//5
					exrateData.add(noOfRemainingTransactions);//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7 updatedUlId
	
					try
					{
						updateResult = transIntCntrl.updateDownloadedInvoices(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateDownloadedInvoices: " + exrateData, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateDownloadedInvoices - updateResult :" + updateResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		}		
		
		Logger.log("TRANSFAST_DOWNLOAD_INVOICES- final response respResult : " + respResult, "API_TransFastIntegrations.java", "transfastdownloadedInvoices", null, Logger.INFO,groupId);
		
		return respResult;
	}

	public String getMintAuthToken(ArrayList<String> exData)
	{
		String apiName			= "MINT_GENERATE_TOKEN";
		String status 			= "F";
		String res 				= "";
		String token 			= "";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");

			api.setPostQueryParamFlag(false);

			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", clientId = "", xDeviceOs = "", xBundleId = "", basicAuth = "", grantType = "", scope = "";

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in MINT_GENERATE_TOKEN getApiPropDetails()", "API_TransFastIntegrations.java", "mintGenerateToken", t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.DEBUG, groupId);

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				clientId			= propMap.get("client_id") == null ? "" : propMap.get("client_id");
				xDeviceOs			= propMap.get("x_device_os") == null ? "" : propMap.get("x_device_os");
				xBundleId			= propMap.get("x_bundle_id") == null ? "" : propMap.get("x_bundle_id");
				basicAuth			= propMap.get("basic_auth") == null ? "" : propMap.get("basic_auth");
				grantType			= propMap.get("grant_type") == null ? "" : propMap.get("grant_type");
				scope				= propMap.get("scope") == null ? "" : propMap.get("scope");
			}
			else
			{
				Logger.log("MINT_GENERATE_TOKEN Api properties not found for groupId : " + groupId, "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "*/*");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("client-id", clientId);
			reqPropertyMap.put("x-device-os", xDeviceOs);
			reqPropertyMap.put("x-bundle-id", xBundleId);
			reqPropertyMap.put("Authorization", "Basic " + basicAuth);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");

			api.setReqPropertyMap(reqPropertyMap);

			// Request body parameters (form-urlencoded)
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(grantType);
			reqValueList.add(scope);

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log("MINT_GENERATE_TOKEN getURl() :" + api.getApiUrl() + ":", "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.CONF, groupId);
			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.INFO, groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody() + ":", "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.CONF, groupId);

			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString(), "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.INFO, groupId);
			}

			Logger.log("res :" + res, "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.INFO, groupId);

			if(null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);

				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);

				Logger.log("parsedResponse resultHM : " + resultHM, "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.INFO, groupId);

				if(null != resultHM && resultHM.size() > 0)
				{
					token = resultHM.get("access_token") == null ? "" : resultHM.get("access_token");
				}
			}
		}
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString(), "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.INFO, groupId);
		}

		Logger.log("MINT_GENERATE_TOKEN - final response token : " + (!"".equals(token) ? "TOKEN_RECEIVED" : "NO_TOKEN"), "API_TransFastIntegrations.java", "mintGenerateToken", null, Logger.INFO, groupId);

		return token;
	}

	public HashMap<String, String> mintStatusUpdate(ArrayList<String> exData)
	{
		HashMap<String,String> respResult = new HashMap<String,String>();

		String apiName				= "MINT_STATUS_UPDATE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String body					= exData.get(3) == null ? "" : exData.get(3);

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");

			api.setPostQueryParamFlag(false);

			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "";

			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{
				Logger.log("4003 Error in MINT_STATUS_UPDATE getApiPropDetails()", "API_TransFastIntegrations.java", "mintStatusUpdate", t, Logger.CRITICAL, api.getGroupId());
			}

			Logger.log("Inside propMap not null : " + propMap, "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.DEBUG, groupId);

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("MINT_STATUS_UPDATE Api properties not found for groupId : " + groupId, "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			// Get fresh auth token
			String authToken = "";
			try
			{
				ArrayList<String> tokenData = new ArrayList<String>();
				tokenData.add(groupId);
				tokenData.add(userId);
				authToken = getMintAuthToken(tokenData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while getting authtoken for MINT_STATUS_UPDATE :", "API_TransFastIntegrations.java", "mintStatusUpdate", t, Logger.CRITICAL, groupId);
			}

			if("".equals(authToken))
			{
				Logger.log("MINT_STATUS_UPDATE - Failed to get auth token", "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.CRITICAL, groupId);
				respResult.put("apiCallFlag", api.getIntgCallFlag());
				respResult.put("status", "F");
				respResult.put("errorMessage", "Failed to get auth token");
				return respResult;
			}

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + authToken);
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");

			api.setReqPropertyMap(reqPropertyMap);

			// Request body parameters (JSON)
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(body);

			api.setReqValueList(reqValueList);

			String res = "";

			api.setRequestBodyData();

			Logger.log("MINT_STATUS_UPDATE getURl() :" + api.getApiUrl() + ":", "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.CONF, groupId);
			Logger.log("getIntegrationDetails() :" + api.toString() + ":", "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);
			Logger.log("getRequestBody() :" + api.getRequestBody() + ":", "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.CONF, groupId);

			// Insert request details into DB before API call
			ArrayList<String> insData = new ArrayList<String>();
			insData.add(groupId);           // 0
			insData.add(userId);            // 1
			insData.add(api.getRequestBody()); // 2 apiRequest
			insData.add("F");               // 3 apiStatus (pending)
			insData.add(rgtn);          	// 4 extTxnId
			insData.add("");        		 // 5 txnStatus
			insData.add("");     			// 6 statusMessage
			insData.add(rgtn);              // 7 rgtn
			insData.add(api.getReqMethod()); // 8 apiMethodType
			insData.add(api.getApiUrl());   // 9 apiURL
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 10 createdUlId

			int insertResult = -1;
			try
			{
				insertResult = transIntCntrl.insertMintStatusUpdate(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertMintStatusUpdate()", "API_TransFastIntegrations.java", "mintStatusUpdate", t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertMintStatusUpdate - insertResult : " + insertResult, "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);

			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString(), "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);
				}

				Logger.log("res :" + res, "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);

				String error = "";
				String errorDescription = "";

				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);

					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);

					Logger.log("parsedResponse resultHM : " + resultHM, "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);

					respResult.put("apiCallFlag", api.getIntgCallFlag());
					respResult.put("responseData", res);

					if(null != resultHM && resultHM.size() > 0)
					{
						// Check for error in response
						error = resultHM.get("error") == null ? "" : resultHM.get("error");
						errorDescription = resultHM.get("error_description") == null ? "" : resultHM.get("error_description");

						if("".equals(error))
						{
							status = "S";
							respResult.put("status", status);
						}
						else
						{
							status = "F";
							respResult.put("status", "F");
							respResult.put("errorMessage", errorDescription);
						}
					}
					else
					{
						respResult.put("status", "F");
						respResult.put("errorMessage", "Empty or invalid response");
						error = "PARSE_ERROR";
						errorDescription = "Empty or invalid response";
					}
				}
				else
				{
					respResult.put("apiCallFlag", api.getIntgCallFlag());
					respResult.put("status", "F");
					respResult.put("errorMessage", "No response from API");
					error = "NO_RESPONSE";
					errorDescription = "No response from API";
				}

				// Update response details in DB after API call
				ArrayList<String> updData = new ArrayList<String>();
				updData.add(groupId);           // 0
				updData.add(res);               // 1 apiResponse
				updData.add(status);            // 2 apiStatus
				updData.add(error);             // 3 error
				updData.add(errorDescription);  // 4 errorDescription
				updData.add(userId);            // 5 updatedBy
				updData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 6 updatedUlId
				updData.add(""+insertResult);   // 7 mintId

				int updateResult = -1;
				try
				{
					updateResult = transIntCntrl.updateMintStatusUpdate(updData);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateMintStatusUpdate()", "API_TransFastIntegrations.java", "mintStatusUpdate", t, Logger.CRITICAL, groupId);
				}

				Logger.log("updateMintStatusUpdate - updateResult : " + updateResult, "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);
			}
			else
			{
				respResult.put("apiCallFlag", api.getIntgCallFlag());
				respResult.put("status", "F");
				respResult.put("errorMessage", "Failed to insert request details");
			}
		}
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString(), "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);
			respResult.put("apiCallFlag", "N");
			respResult.put("status", "F");
			respResult.put("errorMessage", "Integration disabled");
		}

		Logger.log("MINT_STATUS_UPDATE - final response respResult : " + respResult, "API_TransFastIntegrations.java", "mintStatusUpdate", null, Logger.INFO, groupId);

		return respResult;
	}
	
	public String transfastStateIntegrationEncrypted(String groupId,String recvCountryCode) 
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_STATE_INTEGRATION";
		
		String statusName = "", statusId ="",res="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_STATE_INTEGRATION getApiPropDetails()  ", "API_TransFastIntegrations.java","TRANSFAST_STATE_INTEGRATION", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_STATE_INTEGRATION  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_STATE_INTEGRATION :", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvCountryCode);
			
			api.setReqValueList(reqValueList);
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_STATE_INTEGRATION getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);

			/*if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);
			}*/
			boolean encryptedPayLoadFlag = false;

			MCBPaymentApiClient mcbIntegrationUtilclient = new MCBPaymentApiClient();
			String headers = "{"
				      + " \"Content-Type\": \"application/json\","
					    + " \"Partner-ID\": \"BHBR0101\","
				      + " \"User-Agent\": \"Avenues ORP/1.0.0\","
				      + " \"x-encrypted\": \"true\"," 
				      + " \"Accept\": \"application/json\""
				      + "}";
			//String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";

			if("N".equals(api.getStopFlag()))
			{
				res = mcbIntegrationUtilclient.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
			}
			else
			{					
				Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);	
			}
		
			Logger.log("Transfast state encrypted  response() : " + res , "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);	
			
			if(null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				
				Map tempRespMap = new HashMap();
				Map tempAdditionalDataRespMap = new HashMap();
				Map tempRateRespMap = new HashMap();					
				
				try
				{
					ArrayList reqData = new ArrayList();
			        reqData.add(res);

			        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
			        String code = "";
			        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
			        Logger.log("Code: " + code , "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);
			        
			        if("200".equals(code))
			        {
			        	String states = (String)tempRespMap.get("States") == null ? "" : (String)tempRespMap.get("States");

						Logger.log("States :" + states, "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);
			        } 
			
			        Logger.log("res :" + res, "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", null, Logger.INFO,groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Transfast state encrypted Response", "API_TransFastIntegrations.java", "TRANSFAST_STATE_INTEGRATION", t, Logger.CRITICAL,groupId);
				}
			}
		}
		return res;
	}
	
	public String cancelTransactionIntegrationEncrypted(String groupId,String userId,String tfPin,String reasonId) 
	{
		String apiName			= "TRANSFAST_CANCELTRANSACTION";
		String status 			= "P";
		
		String apiResponse = "FAIL";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			api.setPostQueryParamFlag(false);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="",partnerId = "";			
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TransFast_CancelTransaction getApiPropDetails()  ", "API_TransFastIntegrations.java","CancelTransaction_TFIntegrations", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");	
			}
			else
			{
				Logger.log("TransFast_CancelTransaction  Api  properties not found  for userId  :", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "15000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "15000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TransFast_CancelTransaction :", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "FABLE ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(tfPin);
			reqValueList.add(reasonId);

			api.setReqValueList(reqValueList);			
			
			
			String res = "";
			
			api.setRequestBodyData();
			
			String apiUrl = api.getApiUrl();
			apiUrl = apiUrl.replace("{partnerId}", partnerId);
			api.setApiUrl(apiUrl);
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);

			Logger.log("TransFast_CancelTransaction getURl() :" + api.getApiUrl()+":", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.CONF,groupId);

			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> relTxnData = new ArrayList<String>();

			relTxnData.add(groupId);	
			relTxnData.add(userId);
			relTxnData.add(tfPin);
			relTxnData.add(reasonId);
			relTxnData.add(api.getRequestBody());	
			relTxnData.add(status);	
			relTxnData.add("Y");	
			relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); 
			
			int insertResult	= -1;

			try
			{
				insertResult = transIntCntrl.insertTFCancelTransaction(relTxnData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertTFCancelTransaction ", "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				/*if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + api.getResponseType() , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
				*/
				boolean encryptedPayLoadFlag = false;

				MCBPaymentApiClient mcbIntegrationUtilclient = new MCBPaymentApiClient();
				String headers = "{"
					      + " \"Content-Type\": \"application/json\","
						    + " \"Partner-ID\": \"BHBR0101\","
					      + " \"User-Agent\": \"Avenues ORP/1.0.0\","
					      + " \"x-encrypted\": \"true\"," 
					      + " \"Accept\": \"application/json\""
					      + "}";
				//String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";

				if("N".equals(api.getStopFlag()))
				{
					res = mcbIntegrationUtilclient.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{					
					Logger.log("Daemon is stopped : " + api.toString() , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);	
				}
			
				Logger.log("Transfast state encrypted  response() : " + res , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);	
				
				
				if(null != res && !"".equals(res))
				{	
					status = "S";
					apiResponse = "SUCCESS";
				}
				else
				{
					status = "F";
					apiResponse = "FAIL";
				}
				
				int updateResult = -1;
					
			    relTxnData = new ArrayList<String>();
			    
			    relTxnData.add(groupId);//0 
			    relTxnData.add(userId);//1  
			    relTxnData.add(apiResponse);//2
			    relTxnData.add(status);//3
			    relTxnData.add(""+insertResult);//4
			    relTxnData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
					
				Logger.log("updateTFCancelTransaction  relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO, groupId);

				try
				{
					updateResult = transIntCntrl.updateTFReleaseTransaction(relTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTFReleaseTransaction relTxnData : " + relTxnData, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateResult :" + updateResult, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
		}		
		
		Logger.log("final response apiResponse : " + apiResponse, "API_TransFastIntegrations.java", "CancelTransaction_TFIntegrations", null, Logger.INFO,groupId);
		
		return apiResponse;
	}
}

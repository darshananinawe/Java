package com.api.remitGuru.component.util;

import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.TerrapayIntegrationController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class TerrapayIntegration {
	
static String propApiName ="TERRAPAY_INTEGRATIONS";

DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");  
LocalDateTime now = LocalDateTime.now();
String requestDate =dtf.format(now);
	
	public HashMap<String, String> viewAccountStatusMW(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));

		String apiName			= "TERRAPAY_VIEW_ACC_STATUS_MW";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String msisdn			= exData.get(2) == null ? "" : exData.get(2);
		String beneName			= exData.get(3) == null ? "" : exData.get(3);
		String provider			= exData.get(4) == null ? "" : exData.get(4);
		String nickname			= exData.get(5) == null ? "" : exData.get(5);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TERRAPAY_VIEW_ACC_STATUS_MW at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("TERRAPAY_VIEW_ACC_STATUS_MW  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			try 
			{
				beneName = URLEncoder.encode(beneName, "UTF-8");
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
	    	}
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(msisdn);	
			reqValueList.add(beneName);
			reqValueList.add(provider);
		
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TERRAPAY_VIEW_ACC_STATUS_MW getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);
			exrateData.add(userId);
			exrateData.add(nickname);
			exrateData.add("MOBILEWALLET");
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = terraIntCntrl.insertAccountStatus(exrateData);//.
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertAccountStatusMW()", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("viewAccountStatusBank- Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
				
				String resStatus="", subStatus="", errorCategory="",errorCode ="", errorDescription="", errorDateTime="";
				
				if(null!=res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						Logger.log("viewAccountStatusBank parsedResponse : " + resultHM , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);	
						resStatus=resultHM.get("status") == null ? "" : resultHM.get("status") ;
						subStatus=resultHM.get("subStatus") == null ? "" :  resultHM.get("subStatus") ;
						respResult.put("status",resStatus);
						respResult.put("subStatus",subStatus);
						
						if (null !=resStatus && !"".equalsIgnoreCase(resStatus))
						{
							status="S";
						}
										
						if (null !=resultHM.get("error") && !"".equals(resultHM.get("error")))
						{
							status="F";
							ArrayList<String> errorBlockData = new ArrayList<String>();
							errorBlockData.add(resultHM.get("error"));
							try
							{
							Map<String,String> errorResultHM = trjsonp.readJSONRequestData(errorBlockData);
							Logger.log("viewAccountStatusBank parsedResponse ErrorBlock : " + errorResultHM , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
							
							errorCategory	=errorResultHM.get("errorCategory") == null ?  "" : errorResultHM.get("errorCategory");
							errorCode		=errorResultHM.get("errorCode") == null ?  "" : errorResultHM.get("errorCode");
							errorDescription=errorResultHM.get("errorDescription") == null ?  "" : errorResultHM.get("errorDescription");
							errorDateTime	=errorResultHM.get("errorDateTime") == null ?  "" : errorResultHM.get("errorDateTime");
							
							respResult.put("errorCategory",errorCategory);
							respResult.put("errorCode",errorCode);
							respResult.put("errorDescription",errorDescription);
							respResult.put("errorDateTime",errorDateTime);
							}
							catch(Throwable t)
							{
								Logger.log("viewAccountStatusBank- Error in read Error Response", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
							}
						}
						respResult.put("resonseStatus",status);
						
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: viewAccountStatusBank- in read response", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
					}
					
				}
					
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					
					exrateData.add(groupId);
					exrateData.add(userId);	
					exrateData.add(""+insertResult);//0 insertResult
					exrateData.add(res);	//api response
					exrateData.add(status);	//api status F or S
					exrateData.add(resStatus);//res status		
					exrateData.add(subStatus);//res substatus
					exrateData.add(errorCategory);
					exrateData.add(errorCode);
					exrateData.add(errorDescription);
					exrateData.add(errorDateTime);
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = terraIntCntrl.updateAccountStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("viewAccountStatusBank- Error while calling updateAccountStatus exrateData : " + exrateData, "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("viewAccountStatusMW Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
		}		
		
		Logger.log("viewAccountStatusMW Integration esponse respResult : " + respResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
		
		return respResult;
	}

	
	public HashMap<String, String> viewAccountStatusBank(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();

		String apiName			= "TERRAPAY_VIEW_ACC_STATUS_BANK";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String accountNum		= exData.get(2) == null ? "" : exData.get(2);
		String beneName			= exData.get(3) == null ? "" : exData.get(3);
		String bankName			= exData.get(4) == null ? "" : exData.get(4);
		String bankCode			= exData.get(5) == null ? "" : exData.get(5);
		String countryCode		= exData.get(6) == null ? "" : exData.get(6);
		String nickName			= exData.get(7) == null ? "" : exData.get(7);
		String tpBankProviderCode	= exData.get(8) == null ? "" : exData.get(8);
		String bankSubCode			= exData.get(9) == null ? "" : exData.get(9);
		String msisdn			= exData.get(10) == null ? "" : exData.get(10);
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			String bankSubCodeRequired = EnvProperties.getPropertyValue("TERRAPAY_BANK_SUBCODE_REQUIRED") == null ? "" : EnvProperties.getPropertyValue("TERRAPAY_BANK_SUBCODE_REQUIRED"); 
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in viewAccountStatusBank at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("viewAccountStatusBank  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
					
			try 
			{
				beneName = URLEncoder.encode(beneName, "UTF-8");
				bankCode = URLEncoder.encode(bankCode, "UTF-8");
				bankName = URLEncoder.encode(bankName, "UTF-8");
	    	} 
			catch (Throwable t) 
			{
				Logger.log("Error in encoding API URL", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
	    	}
			
			reqValueList.add(accountNum);
			reqValueList.add(beneName);
			reqValueList.add(bankCode);//ifsc
			reqValueList.add(bankName);	
			reqValueList.add(countryCode);
			reqValueList.add(tpBankProviderCode); //tpBankProviderCode
			
			if(bankSubCodeRequired.indexOf(","+countryCode+",") > -1)
			{
				reqValueList.add(bankSubCode);//ifsc
			}
			else
			{
				reqValueList.add("");
			}
					
			reqValueList.add(msisdn);
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("viewAccountStatusBank getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.CONF,groupId);

			Logger.log("viewAccountStatusBank - getIntegrationDetails() :" + api.toString()+":", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
			
			Logger.log("viewAccountStatusBank- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);
			exrateData.add(userId);
			exrateData.add(nickName);
			exrateData.add("BANKTRANSFER");
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = terraIntCntrl.insertAccountStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("viewAccountStatusBank- Error in calling insertAccountStatus()", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("viewAccountStatusBank- Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
				
				String resStatus="", subStatus="", errorCategory="",errorCode ="", errorDescription="", errorDateTime="";
				
				if(null!=res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						Logger.log("viewAccountStatusBank parsedResponse : " + resultHM , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);	
						resStatus=resultHM.get("status") == null ? "" : resultHM.get("status") ;
						subStatus=resultHM.get("subStatus") == null ? "" :  resultHM.get("subStatus") ;
						respResult.put("status",resStatus);
						respResult.put("subStatus",subStatus);
						
						if (null !=resStatus && !"".equalsIgnoreCase(resStatus))
						{
							status="S";
						}
										
						if (null !=resultHM.get("error") && !"".equals(resultHM.get("error")))
						{
							status="F";
							ArrayList<String> errorBlockData = new ArrayList<String>();
							errorBlockData.add(resultHM.get("error"));
							try
							{
							Map<String,String> errorResultHM = trjsonp.readJSONRequestData(errorBlockData);
							Logger.log("viewAccountStatusBank parsedResponse ErrorBlock : " + errorResultHM , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
							
							errorCategory	=errorResultHM.get("errorCategory") == null ?  "" : errorResultHM.get("errorCategory");
							errorCode		=errorResultHM.get("errorCode") == null ?  "" : errorResultHM.get("errorCode");
							errorDescription=errorResultHM.get("errorDescription") == null ?  "" : errorResultHM.get("errorDescription");
							errorDateTime	=errorResultHM.get("errorDateTime") == null ?  "" : errorResultHM.get("errorDateTime");
							
							respResult.put("errorCategory",errorCategory);
							respResult.put("errorCode",errorCode);
							respResult.put("errorDescription",errorDescription);
							respResult.put("errorDateTime",errorDateTime);
							}
							catch(Throwable t)
							{
								Logger.log("viewAccountStatusBank- Error in read Error Response", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
							}
						}
						respResult.put("resonseStatus",status);
						
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: viewAccountStatusBank- in read response", "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
					}
					
				}
					
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					
					exrateData.add(groupId);
					exrateData.add(userId);	
					exrateData.add(""+insertResult);//0 insertResult
					exrateData.add(res);	//api response
					exrateData.add(status);	//api status F or S
					exrateData.add(resStatus);//res status		
					exrateData.add(subStatus);//res substatus
					exrateData.add(errorCategory);
					exrateData.add(errorCode);
					exrateData.add(errorDescription);
					exrateData.add(errorDateTime);
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = terraIntCntrl.updateAccountStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("viewAccountStatusBank- Error while calling updateAccountStatus exrateData : " + exrateData, "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("viewAccountStatusBank Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
		}		
		
		Logger.log("viewAccountStatusBank Integration response respResult : " + respResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> terrapayCreateQuote(ArrayList<String[]> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		//DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		//LocalDateTime now = LocalDateTime.now();  
		String[] temp = (String[]) exData.get(0);
			
		String apiName				= "TERRAPAY_CREATE_QUOTE";
		String status 				= "F";
		String groupId				= temp[0]   == null ? "" : temp[0]; 
		String userId				= temp[1]   == null ? "" : temp[1]; 
		String quoteReqDate			= dtf.format(now);
		String quoteReqAmount		= temp[4]   == null ? "" : temp[4]; 
		String quoteReqCurrency		= temp[5]   == null ? "" : temp[5]; 
		String reqMode				= ""; //msisdn or bankaccountno 	
		String mobile				=temp[12]   == null ? "" : temp[12];
		String revMobile			= "+"+mobile.replace("-", ""); 
		String bankaccountno		= temp[8]   == null ? "" : temp[8];
		String receivingCountry		= temp[28]   == null ? "" : temp[28];
		String sendingCurrency		= temp[33] == null ? "" : temp[33];
		String receivingCurrency	= temp[5]   == null ? "" : temp[5]; 
		String nickName				= temp[24]   == null ? "" : temp[24];
		String rgtn					= temp[2]   == null ? "" : temp[2];

		if ("MW".equals(temp[3]))
		{
			reqMode="msisdn";
		}
		else if("DC".equals(temp[3]))
		{
			reqMode="bankaccountno";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in terrapayCreateQuote at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("terrapayCreateQuote  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(quoteReqDate);
			reqValueList.add(reqMode);
			if (reqMode=="msisdn")
			{
				reqValueList.add(revMobile);
			}
			else
			{
				reqValueList.add(bankaccountno);
			}
			reqValueList.add(receivingCountry);
			reqValueList.add(quoteReqAmount);
			reqValueList.add(quoteReqCurrency);			
			reqValueList.add(sendingCurrency);	
			reqValueList.add(receivingCurrency);	
		
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("terrapayCreateQuote getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.CONF,groupId);

			Logger.log("terrapayCreateQuote- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);
			exrateData.add(userId);
			exrateData.add(nickName);
			if (reqMode=="msisdn")
			{
				exrateData.add("MOBILEWALLET");
			}
			else
			{
				exrateData.add("BANKTRANSFER");
			}
			exrateData.add(sendingCurrency);
			exrateData.add(receivingCurrency);
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);
			exrateData.add(rgtn); //8
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = terraIntCntrl.insertQuoteDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("terrapayCreateQuote- Error in calling insertQuoteDetails()", "TerrapayIntegrations.java", "terrapayCreateQuote", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("terrapayCreateQuote- Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO,groupId);	
				}
				Logger.log("res :" + res, "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO,groupId);
				
				String resStatus="", subStatus="", errorCategory="",errorCode ="", errorDescription="", errorDateTime="";
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					try
					{
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					Logger.log("terrapayCreateQuote parsedResponse : " + resultHM , "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO,groupId);	
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					respResult.put("requestDate",resultHM.get("requestDate") == null ? "" : resultHM.get("requestDate"));
						
						//Success Response
						String quotes = resultHM.get("quotes");
						if(null != quotes && !"".equals(quotes))
						{
							status="S";
							try 
							{
								JSONArray ary = new JSONArray(quotes);
														
								for (int i = 0; i < ary.length(); i++) 
								{
									JSONObject jsonobject = ary.getJSONObject(i);
									respResult.put("quoteId", jsonobject.getString("quoteId"));
									respResult.put("quoteExpiryTime", jsonobject.getString("quoteExpiryTime"));
									respResult.put("sendingAmount", jsonobject.getString("sendingAmount"));
									respResult.put("sendingCurrency", jsonobject.getString("sendingCurrency"));
									respResult.put("receivingAmount", jsonobject.getString("receivingAmount"));
									respResult.put("receivingCurrency", jsonobject.getString("receivingCurrency"));
									respResult.put("fxRate", jsonobject.getString("fxRate"));
								}
							} 
							catch (JSONException t) 
							{
								Logger.log("Error while calling parseTUResponse debitParty", "TerrapayIntegrations.java", "terrapayCreateQuote", t, Logger.CRITICAL, groupId);
							}
						}
						respResult.put("quotationReference",resultHM.get("quotationReference") == null ? "" : resultHM.get("quotationReference") );
						respResult.put("quotationStatus",resultHM.get("quotationStatus") == null ? "" : resultHM.get("quotationStatus") );
					
						//Failure Response
						if (null !=resultHM.get("error") && !"".equals(resultHM.get("error")))
						{
							status ="F";
							Logger.log("terrapayCreateQuote parsed Response ErrorBlock : " + (resultHM.get("error")) , "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO,groupId);
							ArrayList<String> errorBlockData = new ArrayList<String>();
							errorBlockData.add(resultHM.get("error"));
							try
							{
							Map<String,String> errorResultHM = trjsonp.readJSONRequestData(errorBlockData);
							Logger.log("terrapayCreateQuote parsedResponse ErrorBlock : " + errorResultHM , "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO,groupId);
							
							respResult.put("errorCategory",errorResultHM.get("errorCategory") == null ?  "" : errorResultHM.get("errorCategory"));
							respResult.put("errorCode",errorResultHM.get("errorCode") == null ?  "" : errorResultHM.get("errorCode"));
							respResult.put("errorDescription",errorResultHM.get("errorDescription") == null ?  "" : errorResultHM.get("errorDescription"));
							respResult.put("errorDateTime",errorResultHM.get("errorDateTime") == null ?  "" : errorResultHM.get("errorDateTime"));
							}
							catch(Throwable t)
							{
								Logger.log("terrapayCreateQuote- Error in read Error Response", "TerrapayIntegrations.java", "terrapayCreateQuote", t, Logger.CRITICAL, groupId);
							}
						
						}
					}
					catch(Throwable t)
					{
						Logger.log("terrapayCreateQuote- Error in read Response", "TerrapayIntegrations.java", "terrapayCreateQuote", t, Logger.CRITICAL, groupId);
					}
				}
					
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					
					exrateData.add(groupId);
					exrateData.add(userId);	
					exrateData.add(""+insertResult);//0 insertResult
					exrateData.add(res);	//api response
					exrateData.add(status);	//api status F or S
					exrateData.add(respResult.get("quoteId") == null ? "" : respResult.get("quoteId"));//5
					exrateData.add(respResult.get("quoteExpiryTime") == null ? "" : respResult.get("quoteExpiryTime"));	//6	
					exrateData.add(respResult.get("sendingAmount") == null ? "" : respResult.get("sendingAmount"));//7
					exrateData.add(respResult.get("receivingAmount") == null ? "" : respResult.get("receivingAmount"));	//8
					exrateData.add(respResult.get("fxRate") == null ? "" : respResult.get("fxRate"));//9
					exrateData.add(respResult.get("errorCategory") == null ? "" : respResult.get("errorCategory"));
					exrateData.add(respResult.get("errorCode") == null ? "" : respResult.get("errorCode"));
					exrateData.add(respResult.get("errorDescription") == null ? "" : respResult.get("errorDescription"));
					exrateData.add(respResult.get("errorDateTime") == null ? "" : respResult.get("errorDateTime"));
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//14
					
					try
					{
						updateResult = terraIntCntrl.updateQuoteDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("terrapayCreateQuote- Error while calling updateAccountStatus exrateData : " + exrateData, "TerrapayIntegrations.java", "TerrapayViewAccStatus", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("terrapayCreateQuote Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
		}		
		
		Logger.log("terrapayCreateQuote Integration response respResult : " + respResult, "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> terrapayCreateTransaction(ArrayList <String[]> exData,String TpQuoteId) 
	{

		HashMap<String,String> respResult =new HashMap<String,String>();
		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		//DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		//LocalDateTime now = LocalDateTime.now();
		String[] temp = (String[]) exData.get(0);
		String revMobile="",senderMobile="";

		String apiName					= "TERRAPAY_CREATE_TRANSACTION";
		String status 					= "F";
		String groupId					= temp[0]   == null ? "" : temp[0];
		String userId					= temp[1]   == null ? "" : temp[1];
		String nickName					= temp[24]   == null ? "" : temp[24];
		String amount					= temp[4]   == null ? "" : temp[4];
		String currency					= temp[5]   == null ? "" : temp[5];
		//String requestDate				= dtf.format(now);	
		String reqOrgTranRef			= temp[6]   == null ? "" : temp[6];
		String tempSenderMobile			= temp[7]   == null ? "" : temp[7];
		String recvBankAccountNo		= temp[8]   == null ? "" : temp[8];
		String recvAccounttype			= "";//temp[9]   == null ? "" : temp[9];
		String recvBankCode				= temp[11]   == null ? "" : temp[11];
		String recvBankName				= temp[10]   == null ? "" : temp[10];
		String recvBranchCode			= temp[11]   == null ? "" : temp[11];
		String mobile					= temp[12]   == null ? "" : temp[12];
		String senderNationality		= temp[14]   == null ? "" : temp[14];
		String senderDateOfBirth		= temp[13]   == null ? "" : temp[13];
		String senderIdType				= temp[15]   == null ? "" : temp[15];
		String senderIdNumber			= temp[16]   == null ? "" : temp[16];
		String senderIdCountry			= temp[19]   == null ? "" : temp[19] ;
		String senderAddressLine		= temp[17]   == null ? "" : temp[17];
		String senderCity				= temp[18]   == null ? "" : temp[18];
		String senderCountry			= temp[19]   == null ? "" : temp[19];
		String senderFName				= temp[20]   == null ? "" : temp[20];
		String senderLname				= temp[21]   == null ? "" : temp[21];
		String senderFullName			= senderFName+" "+senderLname;
		String recvFName				= temp[22]   == null ? "" : temp[22];
		String recvLname				= temp[23]   == null ? "" : temp[23];
		String recvFullName				= recvFName+" "+recvLname;
		String quoteId					= TpQuoteId;
		String receivingCountry			= temp[28]   == null ? "" : temp[28];
		String remittancePurpose		= temp[25]   == null ? "" : temp[25];
		String sourceOfFunds			= temp[26]   == null ? "Others" : temp[26];//"Savings";
		String relationshipSender		= temp[27]   == null ? "" : temp[27];//"Father";//
		String dateOfExpiry				= temp[29]   == null ? "" : temp[29];
		String receiveModeCode			= temp[3]  	 == null ? "" : temp[3];
		String sendAmount				= temp[31]   == null ? "" : temp[31];
		String recvWalletName			= temp[32]   == null ? "" : temp[32];
		String recvAddress				= temp[34]   == null ? "" : temp[34];
		String recvState				= temp[35]   == null ? "" : temp[35];
		String recvcity					= temp[36]   == null ? "" : temp[36];
		String recvPinCode				= temp[37]   == null ? "" : temp[37];
		String recvCountry				= temp[38]   == null ? "" : temp[38];
		
		String tpBankName="",tpBankCode="",tpBankProviderCode="",mwProviderCode="";
		
		if(null !=senderAddressLine && !"".equals(senderAddressLine) && senderAddressLine.length() > 20)
		{
			senderAddressLine=senderAddressLine.substring(0,20).trim();
		}
		
		senderAddressLine=senderAddressLine.replaceAll("[^a-zA-Z0-9-,. ]", "");
		
		if(null !=mobile && !"".equals(mobile))
		{
			revMobile				= "+"+mobile.replace("-", "");
		}
		if(null !=tempSenderMobile && !"".equals(tempSenderMobile))
		{
			senderMobile			= "+"+tempSenderMobile.replace("-", "");
		}
		if("NA".equals(recvBankCode))
		{
			recvBankCode="";
		}
		if("MW".equals(receiveModeCode))
		{
			recvBankAccountNo		= "";
			recvAccounttype			= "";
			recvBankCode			= "";
			recvBankName			= "";
			recvBranchCode			= "";
		}
		
		//get terrapaybankDetails
		String pkpri	= EnvProperties.getPropertyValue("PKPRI_AMOUNT") == null ? "0" : EnvProperties.getPropertyValue("PKPRI_AMOUNT");
		double pkpriAmount = Double.parseDouble(pkpri);			

		if("DC".equalsIgnoreCase(receiveModeCode))
		{
			BankController bankCnt=new BankController();
			ArrayList terraBankReqData = new ArrayList();
			ArrayList terraBankResult= new ArrayList();
			
			
			terraBankReqData.add(groupId);
			terraBankReqData.add(receivingCountry);
			terraBankReqData.add(recvBankName);
			terraBankReqData.add(recvBranchCode);
			try
			{
				terraBankResult  = bankCnt.getTerrapayBankDtls(terraBankReqData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTerrapayBankDts in checkTerraPayViewAccountStatus()  ", "API_Receiver.java","tpAccountStatus", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("INFO: getTerrapayBankDtls for userId : "+userId+":"+terraBankResult, "API_Transactions.java", "tpAccountStatus", null, Logger.INFO,groupId);

			if(terraBankResult != null && terraBankResult.size() > 0)
			{
				String [] temp1	= (String []) terraBankResult.get(0);
				tpBankName  		= temp1[0] 	== null ? "" : temp1[0];
				tpBankCode			= temp1[1]  == null ? "" : temp1[1];
				tpBankProviderCode	= temp1[2]  == null ? "" : temp1[2];
			}
			
			if ("PK".equalsIgnoreCase(receivingCountry) &&  Double.parseDouble(sendAmount) > pkpriAmount)
			{
				tpBankProviderCode="PKPRI"; //tpBankProviderCode
			}
		}
		else if("MW".equalsIgnoreCase(receiveModeCode))
		{
			ArrayList payerIdResult = new ArrayList<>();
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
			try
			{
				payerIdResult = transIntCntrl.getPayerIdDtls(groupId, receivingCountry,currency, receiveModeCode, recvWalletName,"TERRAPAY");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getPayerIdDtls()  ", "API_TransFastIntegrations.java","tpAccountStatus", t, Logger.CRITICAL, groupId);
			}
			
			if(null != payerIdResult && payerIdResult.size() > 0)
			{
				String temp1[] = (String[])payerIdResult.get(0);
				mwProviderCode = temp1[1] == null ? "" : temp1[1];
				
				if (null != mwProviderCode && !"".equalsIgnoreCase(mwProviderCode) && "PK".equalsIgnoreCase(receivingCountry))
				{
					String pkpriActivateMW	= EnvProperties.getPropertyValue("PKPRI_ACTIVATE_MW") == null ? "False" : EnvProperties.getPropertyValue("PKPRI_ACTIVATE_MW");
					Logger.log("INFO: pkpriActivateMW for userId : "+userId+nickName+"pkpriActivateMW:"+pkpriActivateMW, "API_Transactions.java", "tpAccountStatus", null, Logger.INFO,groupId);

					if ("PK".equalsIgnoreCase(receivingCountry) &&  Double.parseDouble(sendAmount) > pkpriAmount && "True".equalsIgnoreCase(pkpriActivateMW))
					{
						mwProviderCode=mwProviderCode+"_PKPRI";
					}
				}
				Logger.log("INFO: getPayerIdDtls for userId : "+userId+nickName+"final mwProviderCode:"+mwProviderCode, "API_Transactions.java", "tpAccountStatus", null, Logger.INFO,groupId);
			}
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String bankSubCodeRequired = EnvProperties.getPropertyValue("TERRAPAY_BANK_SUBCODE_REQUIRED") == null ? "" : EnvProperties.getPropertyValue("TERRAPAY_BANK_SUBCODE_REQUIRED"); 
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in terrapayCreateTransaction at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("terrapayCreateTransaction  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
				
			reqValueList.add(amount);//0
			reqValueList.add(currency);
			reqValueList.add(requestDate);
			reqValueList.add(reqOrgTranRef);
			reqValueList.add(senderMobile);
			reqValueList.add(recvBankAccountNo);
			reqValueList.add(recvAccounttype);//6
			reqValueList.add(tpBankCode);//7
			reqValueList.add(tpBankName);//8
			if(bankSubCodeRequired.indexOf(","+receivingCountry+",") > -1)
			{
				reqValueList.add(recvBranchCode);//ifsc
			}
			else
			{
				reqValueList.add("");
			}
			reqValueList.add(revMobile);//10
			reqValueList.add(senderNationality);//11
			reqValueList.add(senderDateOfBirth);//12
			reqValueList.add(senderIdType);//13
			reqValueList.add(senderIdNumber);//14
			reqValueList.add(senderIdCountry);//15
			reqValueList.add(senderAddressLine);//16
			reqValueList.add(senderCity);//17
			reqValueList.add(senderCountry);//18
			reqValueList.add(senderFName);//19
			reqValueList.add(senderLname);//20
			reqValueList.add(senderFullName);//21
			reqValueList.add(recvFName);//22
			reqValueList.add(recvLname);//23
			reqValueList.add(recvFullName);//24
			reqValueList.add(quoteId);//25
			reqValueList.add(receivingCountry);//26
			reqValueList.add(remittancePurpose);//27
			reqValueList.add(sourceOfFunds);//28
			reqValueList.add(relationshipSender);//29
			reqValueList.add(dateOfExpiry);//30
			
			if ("DC".equalsIgnoreCase(receiveModeCode))
			{
				reqValueList.add(tpBankProviderCode);//tpBankProviderCode 31
			}
			else if ("MW".equalsIgnoreCase(receiveModeCode))
			{
				reqValueList.add(mwProviderCode);//mwProviderCode 31
			}
			if ("".equalsIgnoreCase(recvAddress) ||"NA".equalsIgnoreCase(recvAddress))
			{
				reqValueList.add(recvcity+" "+recvState);//32
			}
			else
			{
				reqValueList.add(recvAddress);//32
			}
			
			reqValueList.add(recvcity);//33
			reqValueList.add(recvState);//34
			reqValueList.add(recvPinCode);//35
			reqValueList.add(recvCountry);//36
			
			api.setReqValueList(reqValueList);		
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("terrapayCreateTransaction getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.CONF,groupId);
			Logger.log("terrapayCreateTransaction- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);
			exrateData.add(userId);
			exrateData.add(nickName);
			exrateData.add(receiveModeCode);
			exrateData.add(amount);
			exrateData.add(currency);
			exrateData.add(reqOrgTranRef);
			exrateData.add(quoteId);
			exrateData.add(receivingCountry);
			exrateData.add(remittancePurpose);
			exrateData.add(sourceOfFunds);
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = terraIntCntrl.insertTransactionDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("terrapayCreateTransaction- Error in calling insert()", "TerrapayIntegrations.java", "terrapayCreateTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("terrapayCreateTransaction- Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);	
				}
				
				Logger.log("res :" + res, "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
			
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						Logger.log("terrapayCreateTransaction parsedResponse : " + resultHM , "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);	
								
						respResult.put("apiCallFlag",api.getIntgCallFlag());	
						respResult.put("transactionStatus",resultHM.get("transactionStatus") == null ? "" : resultHM.get("transactionStatus") );
						respResult.put("transactionReference",resultHM.get("transactionReference") == null ? "" : resultHM.get("transactionReference") );
						
						if (null != resultHM.get("transactionReference") && !"".equalsIgnoreCase(resultHM.get("transactionReference")))
						{
							status ="S";
						}
						//Failure Response
						if (null !=resultHM.get("error") && !"".equals(resultHM.get("error")))
						{
							status ="F";
							Logger.log("terrapayCreateTransaction parsed Response ErrorBlock : " + (resultHM.get("error")) , "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
							ArrayList<String> errorBlockData = new ArrayList<String>();
							errorBlockData.add(resultHM.get("error"));
							try
							{
							Map<String,String> errorResultHM = trjsonp.readJSONRequestData(errorBlockData);
							Logger.log("terrapayCreateTransaction parsedResponse ErrorBlock : " + errorResultHM , "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
							
							respResult.put("errorCategory",errorResultHM.get("errorCategory") == null ?  "" : errorResultHM.get("errorCategory"));
							respResult.put("errorCode",errorResultHM.get("errorCode") == null ?  "" : errorResultHM.get("errorCode"));
							respResult.put("errorDescription",errorResultHM.get("errorDescription") == null ?  "" : errorResultHM.get("errorDescription"));
							respResult.put("errorDateTime",errorResultHM.get("errorDateTime") == null ?  "" : errorResultHM.get("errorDateTime"));
							}
							catch(Throwable t)
							{
								Logger.log("terrapayCreateTransaction- Error in read Error Response", "TerrapayIntegrations.java", "terrapayCreateTransaction", t, Logger.CRITICAL, groupId);
							}
						
						}
					}
					catch (Throwable t)
					{
						Logger.log("terrapayCreateTransaction- Error in read Response", "TerrapayIntegrations.java", "terrapayCreateTransaction", t, Logger.CRITICAL, groupId);
					}
					
					int updateResult = -1;
					
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);
					exrateData.add(userId);	
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(res);	//api response
					exrateData.add(status);	//api status F or S
					exrateData.add(respResult.get("transactionStatus") == null ? "" : respResult.get("transactionStatus"));//5
					exrateData.add(respResult.get("transactionReference") == null ? "" : respResult.get("transactionReference"));	//6	
					exrateData.add(respResult.get("errorCategory") == null ? "" : respResult.get("errorCategory"));//7
					exrateData.add(respResult.get("errorCode") == null ? "" : respResult.get("errorCode"));//8
					exrateData.add(respResult.get("errorDescription") == null ? "" : respResult.get("errorDescription"));//9
					exrateData.add(respResult.get("errorDateTime") == null ? "" : respResult.get("errorDateTime"));//10
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = terraIntCntrl.updateTransactionDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("terrapayCreateTransaction- Error while calling updateAccountStatus exrateData : " + exrateData, "TerrapayIntegrations.java", "terrapayCreateTransaction", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("terrapayCreateTransaction Response Update Result :" + updateResult, "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("terrapayCreateTransaction Response blank :" + res, "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
				}
				
			}
		}	
		else
		{
			Logger.log("terrapayCreateTransaction Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
		}		
		
		Logger.log("terrapayCreateTransaction Integration Response respResult : " + respResult, "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> viewTransactionStatus(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));

		String apiName			= "TERRAPAY_VIEW_TRANSACTION";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String terrapayTxnRefNo	= exData.get(2) == null ? "" : exData.get(2);
	
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in viewTransactionStatus at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("viewTransactionStatus  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(terrapayTxnRefNo);	
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("ViewTransactionStatus getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.CONF,groupId);
			Logger.log("ViewTransactionStatus- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.CONF,groupId);
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
				Logger.log("res :" + res, "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);	
			}
			
			if(null!=res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				ArrayList<String> reqData = new ArrayList<String>();
				
				reqData.add(res);
				
				try
				{
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					Logger.log("ViewTransactionStatus parsedResponse : " + resultHM , "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);	
							
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					respResult.put("transactionStatus",resultHM.get("transactionStatus") == null ? "" : resultHM.get("transactionStatus") );
					respResult.put("transactionReference",resultHM.get("transactionReference") == null ? "" : resultHM.get("transactionReference") );
					
					if (null != resultHM.get("transactionReference") && !"".equalsIgnoreCase(resultHM.get("transactionReference")))
					{
						status="S";
					}
					//Failure Response
					if (null !=resultHM.get("error") && !"".equals(resultHM.get("error")))
					{
						status ="F";
						Logger.log("ViewTransactionStatus parsed Response ErrorBlock : " + (resultHM.get("error")) , "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);
						ArrayList<String> errorBlockData = new ArrayList<String>();
						errorBlockData.add(resultHM.get("error"));
						try
						{
						Map<String,String> errorResultHM = trjsonp.readJSONRequestData(errorBlockData);
						Logger.log("ViewTransactionStatus parsedResponse ErrorBlock : " + errorResultHM , "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);
						
						respResult.put("errorCategory",errorResultHM.get("errorCategory") == null ?  "" : errorResultHM.get("errorCategory"));
						respResult.put("errorCode",errorResultHM.get("errorCode") == null ?  "" : errorResultHM.get("errorCode"));
						respResult.put("errorDescription",errorResultHM.get("errorDescription") == null ?  "" : errorResultHM.get("errorDescription"));
						respResult.put("errorDateTime",errorResultHM.get("errorDateTime") == null ?  "" : errorResultHM.get("errorDateTime"));
						}
						catch(Throwable t)
						{
							Logger.log("ViewTransactionStatus- Error in read Error Response", "TerrapayIntegrations.java", "ViewTransactionStatus", t, Logger.CRITICAL, groupId);
						}
					
					}
				}
				catch (Throwable t)
				{
					Logger.log("ViewTransactionStatus- Error in read Response", "TerrapayIntegrations.java", "ViewTransactionStatus", t, Logger.CRITICAL, groupId);
				}
				
				int updateResult = -1;
				
				ArrayList<String> exrateData = new ArrayList<String>();
				
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);
					exrateData.add(userId);	
					exrateData.add(terrapayTxnRefNo);//
					exrateData.add(res);	//api response
					exrateData.add(status);	//api status F or S
					exrateData.add(respResult.get("transactionStatus") == null ? "" : respResult.get("transactionStatus"));//5
					exrateData.add(respResult.get("errorCategssory") == null ? "" : respResult.get("errorCategory"));//7
					exrateData.add(respResult.get("errorCode") == null ? "" : respResult.get("errorCode"));//8
					exrateData.add(respResult.get("errorDescription") == null ? "" : respResult.get("errorDescription"));//9
					exrateData.add(respResult.get("errorDateTime") == null ? "" : respResult.get("errorDateTime"));//10
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = terraIntCntrl.updateViewTransactionDetails(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("ViewTransactionStatus- Error while calling updateAccountStatus exrateData : " + exrateData, "TerrapayIntegrations.java", "ViewTransactionStatus", t, Logger.CRITICAL, groupId);
					}
					Logger.log("ViewTransactionStatus Response Update Result :" + updateResult, "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);
				}
			}
			else
			{
				Logger.log("ViewTransactionStatus Response blank :" + res, "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("ViewTransactionStatus Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "ViewTransactionStatus", null, Logger.INFO,groupId);
		}		
		Logger.log("ViewTransactionStatus Integration Response respResult : " + respResult, "TerrapayIntegrations.java", "terrapayCreateTransaction", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> cancelTransaction(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		//DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		//LocalDateTime now = LocalDateTime.now(); 

		String apiName			= "TERRAPAY_CANCEL_TRANSACTION";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String transRef			= exData.get(2) == null ? "" : exData.get(2);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in cancelTransaction at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("cancelTransaction  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(transRef);	
				
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("cancelTransaction getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "cancelTransaction", null, Logger.CONF,groupId);

			Logger.log("cancelTransaction- getIntegrationDetails() :" + api.toString()+":", "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
			
			Logger.log("cancelTransaction- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "cancelTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(transRef);//2
			exrateData.add(api.getRequestBody());//3	
			exrateData.add(status);//4	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = terraIntCntrl.insertCancelTxnReqDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertCancelTxnReqDetails()", "TerrapayIntegrations.java", "cancelTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);	
				}
				
				
				if (null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					try
					{
						status="S";
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						Logger.log("cancelTransaction parsedResponse : " + resultHM , "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);	
					
						respResult.put("apiCallFlag",api.getIntgCallFlag());	
						respResult.put("responseMessage",resultHM.get("responseMessage") == null ? "" : resultHM.get("responseMessage") );
						respResult.put("statusCode",resultHM.get("statusCode") == null ? "" :  resultHM.get("statusCode"));
						
						
					}
					catch (Throwable t) 
					{
						Logger.log("terrapayCancelTransactionStatus- Error in read Response", "TerrapayIntegrations.java", "cancelTransaction", t, Logger.CRITICAL, groupId);
					}
					
					int updateResult = -1;
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);	//1
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(transRef);//3				
					exrateData.add(res);	//api response//4
					exrateData.add(status);	//api status F or S//5
					exrateData.add(respResult.get("statusCode") == null ? "" : respResult.get("statusCode"));//7
					exrateData.add(respResult.get("responseMessage") == null ? "" : respResult.get("responseMessage"));//6					
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = terraIntCntrl.updateCancelTxnReqDetails(exrateData);//.
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateCancelTxnReqDetails exrateData : " + exrateData, "TerrapayIntegrations.java", "cancelTransaction", t, Logger.CRITICAL, groupId);
					}
					Logger.log("updateResult :" + updateResult, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("terrapaycancelTransaction Response blank :" + res, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
				}
			}
		}	
		else
		{
			Logger.log("cancelTransaction Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
		}		
		
		Logger.log("cancelTransaction Integration esponse respResult : " + respResult, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String terrapayBankList(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));

		String apiName				= "TERRAPAY_BANK_LIST";
		String status 				= "S";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String countryCode			= exData.get(1) == null ? "" : exData.get(1);
		String res = "";

		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in terrapayBankList at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("terrapayBankList  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(countryCode);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("TerrapayBankList getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "TerrapayBankList", null, Logger.CONF,groupId);
			Logger.log("TerrapayBankList- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "TerrapayBankList", null, Logger.CONF,groupId);
				
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
				Logger.log("res :" + res, "TerrapayIntegrations.java", "TerrapayBankList", null, Logger.INFO,groupId);
			}
			else
			{
				Logger.log("TerrapayBankList- Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "TerrapayBankList", null, Logger.INFO,groupId);	
			}
			
			if(null!=res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				//need to parse
			}
			else
			{
				Logger.log("TerrapayBankList Response Blank: " + res, "TerrapayIntegrations.java", "TerrapayBankList", null, Logger.INFO,groupId);

			}
		}	
		else
		{
			Logger.log("TerrapayBankList Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "TerrapayBankList", null, Logger.INFO,groupId);
		}		
		Logger.log("TerrapayBankList Integration response : " + res, "TerrapayIntegrations.java", "TerrapayBankList", null, Logger.INFO,groupId);
		
		return res;
	}

	
	public HashMap<String, String> terrapayFetchRate(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));

		String apiName				= "TERRAPAY_FETCH_EXRATE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String reqCurrencyCode		= exData.get(1) == null ? "" : exData.get(1);
		String res = "";

		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in terrapayFetchRate at getApiPropDetails()  ", "TerrapayIntegrations.java","terrapayFetchRate", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("terrapayFetchRate  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(reqCurrencyCode);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("terrapayFetchRate getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.CONF,groupId);
			Logger.log("terrapayFetchRate- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);
			exrateData.add(reqCurrencyCode);
			exrateData.add(api.getRequestBody());	
			exrateData.add(status);	
			exrateData.add("00");//createdBy	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
						
			int insertResult	= -1;

			try
			{
				insertResult = terraIntCntrl.insertTerrapayFetchRateDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("terrapayCreateQuote- Error in calling insertQuoteDetails()", "TerrapayIntegrations.java", "terrapayCreateQuote", t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertResult : "+insertResult, "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("terrapayFetchRate- Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					String receivingCurrency="",fxRate="",receivingCountry="";
					
					try
					{
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					Logger.log("terrapayCreateQuote parsedResponse : " + resultHM , "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.INFO,groupId);	
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());	
					respResult.put("requestDate",resultHM.get("requestDate") == null ? "" : resultHM.get("requestDate"));
					
					//Success Response
					String quotes = resultHM.get("quotes");
					if(null != quotes && !"".equals(quotes))
					{
						status ="S";
						try 
						{
							JSONArray ary = new JSONArray(quotes);
													
							for (int i = 0; i < ary.length(); i++) 
							{
								JSONObject jsonobject = ary.getJSONObject(i);
								
								receivingCountry	= jsonobject.getString("receivingServiceProvider");
								receivingCurrency 	= jsonobject.getString("receivingCurrency");
								fxRate				= jsonobject.getString("fxRate");
								respResult.put(receivingCountry+"-"+receivingCurrency, fxRate);
							}
						} 
						catch (JSONException t) 
						{
							Logger.log("Error while calling parse ", "TerrapayIntegrations.java", "terrapayFetchRate", t, Logger.CRITICAL, groupId);
						}
					}	
					
					//Failure Response
						if (null !=resultHM.get("error") && !"".equals(resultHM.get("error")))
						{
							status ="F";
							Logger.log("terrapayCreateQuote parsed Response ErrorBlock : " + (resultHM.get("error")) , "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO,groupId);
							ArrayList<String> errorBlockData = new ArrayList<String>();
							errorBlockData.add(resultHM.get("error"));
							try
							{
							Map<String,String> errorResultHM = trjsonp.readJSONRequestData(errorBlockData);
							Logger.log("terrapayCreateQuote parsedResponse ErrorBlock : " + errorResultHM , "TerrapayIntegrations.java", "terrapayCreateQuote", null, Logger.INFO,groupId);
							
							respResult.put("errorCategory",errorResultHM.get("errorCategory") == null ?  "" : errorResultHM.get("errorCategory"));
							respResult.put("errorCode",errorResultHM.get("errorCode") == null ?  "" : errorResultHM.get("errorCode"));
							respResult.put("errorDescription",errorResultHM.get("errorDescription") == null ?  "" : errorResultHM.get("errorDescription"));
							respResult.put("errorDateTime",errorResultHM.get("errorDateTime") == null ?  "" : errorResultHM.get("errorDateTime"));
							}
							catch(Throwable t)
							{
								Logger.log("terrapayCreateQuote- Error in read Error Response", "TerrapayIntegrations.java", "terrapayCreateQuote", t, Logger.CRITICAL, groupId);
							}
						
						}
					
					}
					catch(Throwable t)
					{
						Logger.log("terrapayFetchRate- Error in read Error Response", "TerrapayIntegrations.java", "terrapayFetchRate", t, Logger.CRITICAL, groupId);
					}
					
				}
				else
				{
					Logger.log("terrapayFetchRate Response Blank: " + res, "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.INFO,groupId);

				}
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					
					exrateData.add(groupId);//0
					exrateData.add(""+insertResult); //1 insertResult
					exrateData.add(res);	//api response 2
					exrateData.add(status);	//api status F or S 3
					exrateData.add("00");	//updatedBy
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
					
					try
					{
						updateResult = terraIntCntrl.updateTerrapayFetchRateDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("terrapayCreateQuote- Error while calling updateAccountStatus exrateData : " + exrateData, "TerrapayIntegrations.java", "terrapayFetchRate", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.INFO,groupId);
				
			}
		}	
		else
		{
			Logger.log("terrapayFetchRate Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.INFO,groupId);
		}	
		
		Logger.log("terrapayFetchRate Integration response : " + respResult, "TerrapayIntegrations.java", "terrapayFetchRate", null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> reverseTransaction(ArrayList <String> exData) 
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		LocalDateTime now = LocalDateTime.now(); 

		String apiName			= "TERRAPAY_REVERSE_TRANSACTION";
		String status 			= "F";
		String groupId			= exData.get(0) == null ? "" : exData.get(0);
		String userId			= exData.get(1) == null ? "" : exData.get(1);
		String transRef			= exData.get(2) == null ? "" : exData.get(2);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			TerrapayIntegrationController terraIntCntrl = new TerrapayIntegrationController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			
			try
			{
				propMap = terraIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in cancelTransaction at getApiPropDetails()  ", "TerrapayIntegrations.java","TerrapayViewAccStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("cancelTransaction  Api  properties not found  for userId  :", "TerrapayIntegrations.java", "TerrapayViewAccStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/json");
			reqPropertyMap.put("Content-Type", "text/json");
			reqPropertyMap.put("charset", "UTF-8");
			reqPropertyMap.put("X-USERNAME", tpUserName);
			reqPropertyMap.put("X-PASSWORD", tpPassword);
			reqPropertyMap.put("X-ORIGINCOUNTRY", tpOriginCountry);			
			reqPropertyMap.put("X-DATE", requestDate);
			reqPropertyMap.put("User-Agent", tpUserAgent);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(transRef);	
				
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("cancelTransaction getURl() :" + api.getApiUrl()+":", "TerrapayIntegrations.java", "cancelTransaction", null, Logger.CONF,groupId);

			Logger.log("cancelTransaction- getIntegrationDetails() :" + api.toString()+":", "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
			
			Logger.log("cancelTransaction- getRequestBody() :" + api.getRequestBody()+":", "TerrapayIntegrations.java", "cancelTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(transRef);//2
			exrateData.add(api.getRequestBody());//3	
			exrateData.add(status);//4	
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5 updatedUlId	
			
			int insertResult	= -1;

			try
			{
				insertResult = terraIntCntrl.insertCancelTxnReqDetails(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling insertCancelTxnReqDetails()", "TerrapayIntegrations.java", "cancelTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO, groupId);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);	
				}
				
				
				if (null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					try
					{
						Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
						Logger.log("cancelTransaction parsedResponse : " + resultHM , "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);	
					
						respResult.put("apiCallFlag",api.getIntgCallFlag());	
						respResult.put("responseMessage",resultHM.get("responseMessage") == null ? "" : resultHM.get("responseMessage") );
						respResult.put("responseCode",resultHM.get("responseCode") == null ? "" :  resultHM.get("responseCode"));
						respResult.put("txnId",resultHM.get("txnId") == null ? "" :  resultHM.get("txnId"));
					}
					catch (Throwable t) 
					{
						Logger.log("terrapayCancelTransactionStatus- Error in read Response", "TerrapayIntegrations.java", "cancelTransaction", t, Logger.CRITICAL, groupId);
					}
					
					int updateResult = -1;
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);	//1
					exrateData.add(""+insertResult);//2 insertResult
					exrateData.add(transRef);//3				
					exrateData.add(res);	//api response//4
					exrateData.add(status);	//api status F or S//5
					exrateData.add(respResult.get("statusCode") == null ? "" : respResult.get("statusCode"));//7
					exrateData.add(respResult.get("responseMessage") == null ? "" : respResult.get("responseMessage"));//6					
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = terraIntCntrl.updateCancelTxnReqDetails(exrateData);//.
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateCancelTxnReqDetails exrateData : " + exrateData, "TerrapayIntegrations.java", "cancelTransaction", t, Logger.CRITICAL, groupId);
					}
					Logger.log("updateResult :" + updateResult, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("terrapaycancelTransaction Response blank :" + res, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
				}
			}
		}	
		else
		{
			Logger.log("cancelTransaction Integration is stopped due to issues " + api.toString() , "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
		}		
		
		Logger.log("cancelTransaction Integration esponse respResult : " + respResult, "TerrapayIntegrations.java", "cancelTransaction", null, Logger.INFO,groupId);
		
		return respResult;
	}
}

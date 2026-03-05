package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;

import com.api.remitGuru.web.controller.IntegrationsController;

public class MoneyGramIntegrations {
	
	public String feeLookUpIntegration(ArrayList userData)
	{
		String apiName = "MONEGRAM_FEELOOKUP" ;
		
		String groupId       	  = (String)userData.get(0);
		String amountExcludingFee = (String)userData.get(1);
		String receiveCountry     = (String)userData.get(2);
		String deliveryOption     = (String)userData.get(3);
		String receiveCurrency    = (String)userData.get(4);
		String sendCurrency   	  = (String)userData.get(5);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Logger.log(api.toString(), "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
		
		String success = "",success_msg = "",apiStatus ="";
		String status = "F";
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			IntegrationsController intgCntrl = new IntegrationsController();
			
			String readTimeOut = "", connectionTimeOut = "", channelId ="", bankId = "";
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			try
			{
				propMap = intgCntrl.getApiPropDetails(groupId,apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in iCore_DNCFlag_Update getApiPropDetails()   :", "API_Integrations.java","iCore_DNCFlagUpdate_Integrations", t, Logger.CRITICAL, groupId);
			}
						
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") 		 == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				channelId 		  = propMap.get("channelType")		 == null ? "" : propMap.get("channelType");
				bankId 			  = propMap.get("BankId") 			 == null ? "" : propMap.get("BankId");
				
			}
			else
			{
				Logger.log(" Api  properties not found iCore_DNCFlag_Update : " , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
			}
			
			Logger.log("readTimeOut :" +readTimeOut +" connectionTimeOut :" +connectionTimeOut + " channelId :" + channelId +" bankId :" +bankId, "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
			
			api.setReqMethod("POST");
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			//reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/soap+xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Content-Language", "en-US");
			
			api.setReqPropertyMap(reqPropertyMap);		

			String requestUUID = (UUID.randomUUID()).toString();
			String messageDateTime = RGUtil.getFomattedDate("yyyy-MM-dd'T'HH:mm:ss.SSS", new Date());
			
			ArrayList<String> reqValueList = new ArrayList<String>();
	
			reqValueList.add(requestUUID); // RequestUUID        0
			reqValueList.add(channelId); // ChannelId            1
			reqValueList.add(bankId);//BankId                    2
			reqValueList.add(messageDateTime);//MessageDateTime  3
			
			api.setReqValueList(reqValueList);
			
			Logger.log("iCore_Profile_Inquiry getIntegrationDetails() :" + api.toString()+":", "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
			
			String res = "",userId = "",custId = "",DNCFlag = "";
			
			api.setRequestBodyData();
				
			Logger.log("iCore_DNCFlag_Update requestBody :"+api.getRequestBody()+":", "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
			
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList<String> icoreData = new ArrayList<String>();
			
			icoreData.add(groupId); //groupId 0
			icoreData.add(userId); //userId 1
			icoreData.add(custId); //custId 2
			icoreData.add("DNCFLAGUPDATE"); //ReqType 3
			icoreData.add(api.getRequestBody()); //apiRequest 4
			icoreData.add("P"); //status 5
			icoreData.add("Y"); //iaActive 6
			icoreData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 8
			icoreData.add(DNCFlag); //DNCFlag 
			icoreData.add("");
			icoreData.add("");
			icoreData.add("");
			icoreData.add("");
			icoreData.add("");
			icoreData.add("");
			
			int insertResult = -1;
			try
			{
				insertResult = integContrl.insertICoreIntegration(icoreData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertICoreIntegration", "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : " + insertResult , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
			
			// insert integration iCore_Profile_Inquiry data end
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);	
				}
				
				Logger.log("executeApi response() iCore_DNCFlag_Update: " + res , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
				
				//parse the response
						
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null != res && !"".equals(res))
				{
					try 
					{
						//parsedResponse = convertXMLToHashMap(res, groupId, "iCore_DNCFlag_Update");
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing iCore_DNCFlag_Update response", "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("parsedResponse iCore_DNCFlag_Update : " +parsedResponse  + " length :"+parsedResponse.size() , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
				
				if(null != parsedResponse && parsedResponse.size() > 0)
				{
					status 	     = parsedResponse.get("Status") 		== null ? ""  : parsedResponse.get("Status").trim();
					success      = parsedResponse.get("Success") 		== null ? ""  : parsedResponse.get("Success").trim();
					success_msg  = parsedResponse.get("SUCCESS_MSG")		== null ? ""  : parsedResponse.get("SUCCESS_MSG").trim();
				}
				
				icoreData = new ArrayList();
				
				icoreData.add(groupId); //groupId 0
				icoreData.add(""+insertResult); //Id 1
				icoreData.add(res); //response 2
				icoreData.add(success); //success 3
				icoreData.add(success_msg); //success_msg 4
				
				if(!"".equals(res))
				{	
					icoreData.add("S"); // update based on response 5
					status = "SUCCESS";
				}
				else
				{
					icoreData.add("F");  //  5
					status = "FAIL"; 
				}
				icoreData.add(status); //apiStatus 6
				icoreData.add(userId); //updatedBy 7
				icoreData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId 8
				
				int updateResult = -1;
				try
				{
					updateResult = integContrl.updateICoreDNCFlagUpdIntegration(icoreData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateICoreDNCFlagUpdIntegration", "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("updateResult iCore_DNCFlag_Update :" + updateResult+ " responseType :"+api.getResponseType() , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
				
			}
		}
		else
		{
			Logger.log(" iCore_DNCFlag_Update Integration is stopped due to issues " + api.toString() , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
		}
		
		Logger.log("iCore_DNCFlag_Update final response :" + api.getIntgCallFlag() + "~"+status , "API_Integrations.java", "iCore_DNCFlagUpdate_Integrations", null, Logger.INFO,groupId);
		
		return api.getIntgCallFlag() + "~"+status ;
	}
}

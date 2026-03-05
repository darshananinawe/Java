package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONArray;
import org.json.JSONObject;
import com.api.remitGuru.component.domain.TransactionQueries;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.MastercardPaymentRequestDTO;

public class MCBIntegrations {
	
	public HashMap<String, String> CardRatePull(List cardRateList)
	{	
		APIHandler api = new APIHandler((String)cardRateList.get(0), "MCB_CARD_RATE_PULL");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		RGUtil rgUtil = new RGUtil();
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = false;
		
		String partnerId = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", apiSimFlag= "", res = "";
		
		String code = "", status = "", resp_from_currency_code = "", resp_to_currency_code = "", resp_valid_from = "", resp_valid_to = "", 
				resp_bid_rate = "", resp_rate_id = "", bid_rate = "", rate_id = "", apiUrl = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails((String)cardRateList.get(0),"MCB_CARD_RATE_PULL");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Card Rate Pull   ", "MCB_Integrations.java","CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");
				eventType   		=  propMap.get("event_type") == null ? "" :  propMap.get("event_type");
				type 				=  propMap.get("type") == null ? "" :  propMap.get("type");
				use    				= propMap.get("use") == null ? "" :  propMap.get("use");
			}
			else
			{
				Logger.log(" Api  properties not found Card Rate Pull  : " , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			}
			
			Logger.log(" partnerId"+ partnerId+" eventType"+ eventType+" type"+ type+" use"+ use , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			
			String tokenExpiryTime = cardRateList.get(3).toString() == null ? "15" : cardRateList.get(3).toString();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			Date d1 = new Date();
			Date d2 = rgUtil.addMinutesToDate(Integer.parseInt(tokenExpiryTime),d1);
			
			reqValueList.add((String)cardRateList.get(1)); //From Currency Code //0
			reqValueList.add((String)cardRateList.get(2)); //To Currency Code //1
			reqValueList.add(rgUtil.getFomattedDate("yyyy-MM-dd'T'hh:mm:ssz",d1)); //valid_from //3
			reqValueList.add(rgUtil.getFomattedDate("yyyy-MM-dd'T'hh:mm:ssz",d2)); //valid_to //4
			reqValueList.add(partnerId); // account_type //5			
			
			api.setReqValueList(reqValueList);
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/rates";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Card Rate Pull Request:" + api.getApiUrl()+":For GroupId:"+(String)cardRateList.get(0), "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList cardRatePullData = new ArrayList();
			
			cardRatePullData.add((String)cardRateList.get(0)); //groupId  0			
			cardRatePullData.add("CARD_RATE_PULL"); //apiName //1
			cardRatePullData.add(api.getRequestBody());//apiRequest 2
			cardRatePullData.add("P"); //status //3
			cardRatePullData.add("ADMIN"); //createdBy //4
			cardRatePullData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBCardRatePullData(cardRatePullData);//insertMCBData
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCardRatePullAPI", "MCB_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
			}
			
			Logger.log("insertCardRatePullAPI insertResult: " + insertResult , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				
				Logger.log("Card Rate Pull API Request:" + api.getRequestBody(), "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				
				else if("N".equals(api.getStopFlag()))
				{
					res = mcbIntegrationUtil.executeAPI((String)cardRateList.get(0), api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{					
					Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));	
				}
			
				Logger.log("Mastercard Card Rate Pull API response() : " + res , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));	
				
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
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        Logger.log("Code: " + code , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				        
				        if("200".equals(code))
				        {
				        	String rates = (String)tempRespMap.get("rates") == null ? "" : (String)tempRespMap.get("rates");

				            reqData = new ArrayList();
				 	        reqData.add(rates);
				             
				            tempAdditionalDataRespMap = trjsonp.readJSONRequestData(reqData);
				 	        
				 	        String rate = (String)tempAdditionalDataRespMap.get("rate") == null ? "" : (String)tempAdditionalDataRespMap.get("rate"); 
				 	        

				            org.json.JSONArray arrJson;
				            try
				            {
				            	arrJson = new org.json.JSONArray(rate);
				                for (int i=0; i<arrJson.length(); i++) //arrJson.length()
				                {
				                    org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

				                    resp_from_currency_code = ""+jsonProductObject.get("from_currency_code") == null ? "" : ""+jsonProductObject.get("from_currency_code");
				                    resp_to_currency_code = ""+jsonProductObject.get("to_currency_code") == null ? "" : ""+jsonProductObject.get("to_currency_code");
				                     
				                    Logger.log("resp_from_currency_code:"+resp_from_currency_code+":From Currency:"+(String)cardRateList.get(1)+":resp_to_currency_code:"+resp_to_currency_code+":To Curency:"+(String)cardRateList.get(2) , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				                     
				                    if(resp_from_currency_code.equalsIgnoreCase((String)cardRateList.get(1)) && resp_to_currency_code.equalsIgnoreCase((String)cardRateList.get(2)))
						            {
				                    	resp_valid_from = ""+jsonProductObject.get("valid_from") == null ? "" : ""+jsonProductObject.get("valid_from");
						            	resp_valid_to = ""+jsonProductObject.get("valid_to") == null ? "" : ""+jsonProductObject.get("valid_to");
						            	
						            	Logger.log("resp_valid_from:"+resp_valid_from+":resp_valid_to:"+resp_valid_to , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
						            	 
						            	String tiers = ""+jsonProductObject.get("tiers") == null ? "" : ""+jsonProductObject.get("tiers");

							            reqData = new ArrayList();
							 	        reqData.add(tiers);
							             
							 	        tempRateRespMap = trjsonp.readJSONRequestData(reqData);
							 	        
							 	        String tier = (String)tempRateRespMap.get("tier") == null ? "" : (String)tempRateRespMap.get("tier"); 
							 	        

							            org.json.JSONArray arrJsonVal;
							            try
							            {
							            	arrJsonVal = new org.json.JSONArray(tier);
							                for (int j=0; j<arrJsonVal.length(); j++) //arrJson.length()
							                {
							                    org.json.JSONObject jsonProductObject1 = arrJsonVal.getJSONObject(j);

							                    resp_bid_rate = ""+jsonProductObject1.get("bid_rate") == null ? "" : ""+jsonProductObject1.get("bid_rate");
							                    resp_rate_id = ""+jsonProductObject1.get("rate_id") == null ? "" : ""+jsonProductObject1.get("rate_id");
							                    
							                    Logger.log("resp_bid_rate:"+resp_bid_rate+":resp_rate_id:"+resp_rate_id , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
							                }
							            }
							            catch(Exception ex)
							            {
											Logger.log("Error in Exception : ", "MCBIntegrations.java", "MCBIntegrations", ex, Logger.CRITICAL);
							            }							            
						             }
				                    else
				                    {
				                    	Logger.log("Currency Code not Match with response" , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				                    }
				                 }
				             }
				             catch (Throwable t) 
							 {
								 Logger.log("Error while parsing MCB response", "API_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
							 }
				            
				        }
				        else
				        {
				        	Logger.log("Error Response Code: " + code , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				        }
				        
				        // update Quote Integration data
					      mcbList = new ArrayList();
							
					      mcbList.add((String)cardRateList.get(0)); //groupId //0
						  mcbList.add(""+insertResult); //apiId //1
						  mcbList.add(res); //response //2
						  mcbList.add(code); //actCode //3
						    
						  if("200".equals(code))
						  {
							  status = "S";
						  }
						  else
						  {
							  status = "F";
						  }
													
						  mcbList.add(status); //status //4
						  mcbList.add("ADMIN"); //updatedBy //5
						  mcbList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId 6
						
						  int updateResult = -1;
							
					      try
					      {
					    	  updateResult = integContrl.updateMCBCardRatePullAPIData(mcbList);
					      }
					      catch(Throwable t)
					      {
					    	  Logger.log("Error while calling updateMCBCardRatePullAPIData", "API_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
					      }
							
					      Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Card Rate Pull Response", "API_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
					}
				}
				else
				{
					Logger.log("Card Rate Pull Response is NULL" + res , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
		}
		
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("status", status);
		map.put("actCode", code);
		map.put("conversionRate", resp_bid_rate);
		map.put("resRateId", resp_rate_id);
		
		return map;
	}
	
	public HashMap<String, String> CardRatePush(List cardRateList)
	{	
		APIHandler api = new APIHandler((String)cardRateList.get(0), "MCB_CARD_RATE_PULL");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		RGUtil rgUtil = new RGUtil();
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = false;
		
		String partnerId = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", apiSimFlag= "", res = "";
		
		String code = "", status = "", resp_from_currency_code = "", resp_to_currency_code = "", resp_valid_from = "", resp_valid_to = "", resp_bid_rate = "", resp_rate_id = "", bid_rate = "", rate_id = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");			
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails((String)cardRateList.get(0),"MCB_CARD_RATE_PULL");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Card Rate Push   ", "MCB_Integrations.java","CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");
				eventType   		=  propMap.get("event_type") == null ? "" :  propMap.get("event_type");
				type 				=  propMap.get("type") == null ? "" :  propMap.get("type");
				use    				= propMap.get("use") == null ? "" :  propMap.get("use");
			}
			else
			{
				Logger.log(" Api  properties not found Card Rate Pull  : " , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			}
			
			Logger.log(" partnerId"+ partnerId+" eventType"+ eventType+" type"+ type+" use"+ use , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			
			String tokenExpiryTime = (String)cardRateList.get(10);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			Date d1 = new Date();
			Date d2 = rgUtil.addMinutesToDate(Integer.parseInt(tokenExpiryTime),d1);
		
			reqValueList.add(partnerId); //partnerId //0
			reqValueList.add(eventType); //eventType //1
			reqValueList.add(type); //type //2
			reqValueList.add(use); //use //3
			reqValueList.add((String)cardRateList.get(2)); //from_currency_code //4
			reqValueList.add((String)cardRateList.get(3)); //to_currency_code //5
			reqValueList.add(rgUtil.getFomattedDate("yyyy-MM-dd'T'hh:mm:ssz",d1)); //valid_from //6
			reqValueList.add(rgUtil.getFomattedDate("yyyy-MM-dd'T'hh:mm:ssz",d2)); //valid_to //7
			reqValueList.add((String)cardRateList.get(4)); // account_type //8			
			reqValueList.add((String)cardRateList.get(5)); //from_amount //10
			reqValueList.add((String)cardRateList.get(6)); //rate_id //11
			reqValueList.add((String)cardRateList.get(7)); //ask_rate //12
			reqValueList.add((String)cardRateList.get(8)); //mid_rate //13
			reqValueList.add((String)cardRateList.get(9)); //bid_rate //14	
					
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList cardRatePullData = new ArrayList();
			
			cardRatePullData.add((String)cardRateList.get(0)); //groupId
			cardRatePullData.add((String)cardRateList.get(1)); //userId
			cardRatePullData.add("CARD_RATE_PUSH"); //apiName //2
			cardRatePullData.add(api.getRequestBody());//apiRequest 3
			cardRatePullData.add("P"); //status //4
			cardRatePullData.add((String)cardRateList.get(6)); //card_rateId //5
			cardRatePullData.add((String)cardRateList.get(4)); //account_type //6
			cardRatePullData.add((String)cardRateList.get(1)); //createdBy //7
			//cardRatePullData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBData(cardRatePullData);//insertMCBData
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCardRatePushAPI", "MCB_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
			}
			
			Logger.log("insertCardRatePushAPI insertResult: " + insertResult , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				
				else if("N".equals(api.getStopFlag()))
				{
					res = mcbIntegrationUtil.executeAPI((String)cardRateList.get(0), api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);
					
				}
				else
				{
					//status = "U";
					
					Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));	
				}
			
				Logger.log("executeApi response() : " + res , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));	
				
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
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        Logger.log("Code: " + code , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				        
				        if("200".equals(code))
				        {
				        	String rates = (String)tempRespMap.get("rates") == null ? "" : (String)tempRespMap.get("rates");

				            reqData = new ArrayList();
				 	        reqData.add(rates);
				             
				            tempAdditionalDataRespMap = trjsonp.readJSONRequestData(reqData);
				 	        
				 	        String rate = (String)tempAdditionalDataRespMap.get("rate") == null ? "" : (String)tempAdditionalDataRespMap.get("rate"); 
				 	        

				            org.json.JSONArray arrJson;
				            try
				            {
				            	arrJson = new org.json.JSONArray(rate);
				                for (int i=0; i<arrJson.length(); i++) //arrJson.length()
				                {
				                    org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

				                    resp_from_currency_code = ""+jsonProductObject.get("from_currency_code") == null ? "" : ""+jsonProductObject.get("from_currency_code");
				                    resp_to_currency_code = ""+jsonProductObject.get("to_currency_code") == null ? "" : ""+jsonProductObject.get("to_currency_code");
				                     
				                    Logger.log("resp_from_currency_code:"+resp_from_currency_code+":resp_to_currency_code:"+resp_to_currency_code , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				                     
				                    if(resp_from_currency_code.equalsIgnoreCase((String)cardRateList.get(2)) && resp_to_currency_code.equalsIgnoreCase((String)cardRateList.get(3)))
						            {
				                    	resp_valid_from = ""+jsonProductObject.get("valid_from") == null ? "" : ""+jsonProductObject.get("valid_from");
						            	resp_valid_to = ""+jsonProductObject.get("valid_to") == null ? "" : ""+jsonProductObject.get("valid_to");
						            	
						            	Logger.log("resp_valid_from:"+resp_valid_from+":resp_valid_to:"+resp_valid_to , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
						            	 
						            	String tiers = ""+jsonProductObject.get("tiers") == null ? "" : ""+jsonProductObject.get("tiers");

							            reqData = new ArrayList();
							 	        reqData.add(tiers);
							             
							 	        tempRateRespMap = trjsonp.readJSONRequestData(reqData);
							 	        
							 	        String tier = (String)tempRateRespMap.get("tier") == null ? "" : (String)tempRateRespMap.get("tier"); 
							 	        

							            org.json.JSONArray arrJsonVal;
							            try
							            {
							            	arrJsonVal = new org.json.JSONArray(tier);
							                for (int j=0; j<arrJsonVal.length(); j++) //arrJson.length()
							                {
							                    org.json.JSONObject jsonProductObject1 = arrJsonVal.getJSONObject(j);

							                    resp_bid_rate = ""+jsonProductObject1.get("bid_rate") == null ? "" : ""+jsonProductObject1.get("bid_rate");
							                    resp_rate_id = ""+jsonProductObject1.get("rate_id") == null ? "" : ""+jsonProductObject1.get("rate_id");
							                    
							                    Logger.log("resp_bid_rate:"+resp_bid_rate+":resp_rate_id:"+resp_rate_id , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
							                }
							            }
							            catch(Exception ex)
							            {
											Logger.log("Error in Exception : ", "MCBIntegrations.java", "MCBIntegrations", ex, Logger.CRITICAL);
							            }
						             }
				                    else
				                    {
				                    	Logger.log("Currency Code not Match with response" , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				                    }
				                 }
				             }
				             catch (Throwable t) 
							 {
								 Logger.log("Error while parsing MCB response", "API_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
							 }
				            
					         // update Quote Integration data
						      mcbList = new ArrayList();
								
						      mcbList.add((String)cardRateList.get(0)); //groupId //0
						      mcbList.add((String)cardRateList.get(1)); //userId //1
						      mcbList.add("CARD_RATE_PUSH"); //apiName //2
						      mcbList.add(""+insertResult); //mcbapiId //3
						      mcbList.add(res); //response //4
						      mcbList.add(code); //actCode //5
						      mcbList.add(resp_valid_from); //resp_valid_from //6
						      mcbList.add(resp_valid_to); //resp_valid_to //7
						      mcbList.add(resp_bid_rate); //resp_bid_rate //8
						      mcbList.add(resp_rate_id); //resp_card_rate_id //9
							
						      if("200".equals(code))
						      {
						    	  //mcbList.add("S"); //status // update based on response
						    	  status = "S";
						      }
						      else
						      {
						    	  //mcbList.add("F");
						    	  status = "F";
						      }
													
						      //quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
						      mcbList.add(status); //status //10
								
						      int updateResult = -1;
								
						      try
						      {
						    	  updateResult = integContrl.updateMCBAPIData(mcbList);
						      }
						      catch(Throwable t)
						      {
						    	  Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
						      }
								
						      Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));								
				        }
				        else
				        {
				        	Logger.log("Error Response Code: " + code , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				        }
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Card Rate Pull Response", "API_Integrations.java", "CardRatePull_Integrations", t, Logger.CRITICAL, (String)cardRateList.get(0));
					}
				}
				else
				{
					Logger.log("Card Rate Pull Response is NULL" + res , "API_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "MCB_Integrations.java", "CardRatePull_Integrations", null, Logger.INFO,(String)cardRateList.get(0));
		}
		
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("status", status);
		map.put("actCode", code);
		
		return map;
	}
	
	public HashMap<String, String> QuoteApi(List QuoteList)
	{	
		APIHandler api = new APIHandler((String)QuoteList.get(0), "MCB_QUOTE");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String code = "", proposalId = "", quote_fx_rate = "", expiration_date = "", transaction_reference = "", apiSimFlag = "", apiUrl = "", partnerId = "";
		
		String res = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add((String)QuoteList.get(6)); //transaction_reference //0
			reqValueList.add((String)QuoteList.get(8)); //sender_account_uri //1
			reqValueList.add((String)QuoteList.get(20)); //recipient_account_uri //2
			reqValueList.add((String)QuoteList.get(26)); //paymentAmount //3
			reqValueList.add((String)QuoteList.get(27)); //PaymentCurrency //4
			//reqValueList.add((String)QuoteList.get(28)); //payment_origination_country //5
			reqValueList.add((String)QuoteList.get(3)); // payment_type //5
			//reqValueList.add((String)QuoteList.get(29)); //sender_currencyCode //7
			reqValueList.add((String)QuoteList.get(31)); // value[701] recvISOCountryCode//6
			reqValueList.add((String)QuoteList.get(33)); //value[1200] //7	DestinationTag	
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			
			try
			{
				propMap = intgCntrl.getApiPropDetails((String)QuoteList.get(0),"MCB_QUOTE");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","MCBQuote_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+(String)QuoteList.get(0), "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add((String)QuoteList.get(0)); //groupId //0
			QuoteData.add((String)QuoteList.get(1)); //userId //1
			QuoteData.add("QUOTE"); //apiName //2			
			QuoteData.add(api.getRequestBody()); //apiRequest 3
			QuoteData.add("P"); //status //4
			QuoteData.add((String)QuoteList.get(6)); //transaction_reference //5 
			QuoteData.add((String)QuoteList.get(3)); //payment_type //6
			//QuoteData.add((String)QuoteList.get(1)); //createdBy //6
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBData(QuoteData);//insertCardRatePushAPI
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBQuoteData", "MCB_Integrations.java", "MCBQuote_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
			}
			
			Logger.log("insertMCBQuoteData insertResult: " + insertResult , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
					res = mcbIntegrationUtil.executeAPI((String)QuoteList.get(0), api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();					
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        Logger.log("Code: " + code , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				        
				        if("200".equals(code))
				        {
				        	String body = (String)tempRespMap.get("quote") == null ? "" : (String)tempRespMap.get("quote");

				            reqData = new ArrayList();
				            reqData.add(body);

				            tempRespMap = trjsonp.readJSONRequestData(reqData);

				            String proposals = (String)tempRespMap.get("proposals") == null ? "" : (String)tempRespMap.get("proposals");
				            reqData = new ArrayList();
				            reqData.add(proposals);

				            tempRespMap = trjsonp.readJSONRequestData(reqData);

				            String proposal = (String)tempRespMap.get("proposal") == null ? "" : (String)tempRespMap.get("proposal");
				            
				            org.json.JSONArray arrJson;
				            String[] jsonArr = null;
				            try
				            {
				                arrJson = new org.json.JSONArray(proposal);
				                for (int i=0; i<arrJson.length(); i++) //arrJson.length()
				                {
				                    org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

				                    proposalId = ""+jsonProductObject.get("id") == null ? "" : ""+jsonProductObject.get("id");
				                    quote_fx_rate = ""+jsonProductObject.get("quote_fx_rate") == null ? "" : ""+jsonProductObject.get("quote_fx_rate");
				                    expiration_date = ""+jsonProductObject.get("expiration_date") == null ? "" : ""+jsonProductObject.get("expiration_date");
				                 
				                    Logger.log("proposalId:"+proposalId + ":quote_fx_rate:" + quote_fx_rate+":expiration_date:"+expiration_date , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				                }
				            }
				            catch (JSONException e1)
				            {
								Logger.log("Error in JSONException : ", "MCBIntegrations.java", "MCBIntegrations", e1, Logger.CRITICAL);
				            } 
				            
				            // update Quote Integration data
					        mcbList = new ArrayList();
							
					        mcbList.add((String)QuoteList.get(0)); //groupId //0
					        mcbList.add((String)QuoteList.get(1)); //userId //1
					        mcbList.add("QUOTE"); //apiName //2
					        mcbList.add(""+insertResult); //mcbapiId //3
					        mcbList.add(res); //response //4
					        mcbList.add(code); //actCode //5			       
					        mcbList.add(proposalId); //proposalId //6
					        mcbList.add(quote_fx_rate); //quote_fx_rate //7
					        mcbList.add(expiration_date); //expiration_date //8
							
							if("200".equals(code))
							{	
								//mcbList.add("S"); //status // update based on response
								status = "S";
							}
							else
							{
								//mcbList.add("F");
								status = "F";
							}
												
							//quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
							mcbList.add(status); //status //9
							
							int updateResult = -1;
							
							try
							{
								updateResult = integContrl.updateMCBAPIData(mcbList);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", "MCBQuote_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
							}
							
							Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));				
				        }
				        else
				        {
				        	Logger.log("Response Code is: " + code , "MCB_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				        }
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "MCBQuote_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "MCBQuote_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("status", status);
		map.put("actCode", code);
		map.put("quoteFxRate", quote_fx_rate);
		map.put("proposalId", proposalId);
		map.put("expirationDate", expiration_date);
		
		return map;
	}
	
	public HashMap<String, String> QuoteConfirmOrCancelApi(List QuoteList)
	{	
		String apiName = (String)QuoteList.get(4);
		APIHandler api = new APIHandler((String)QuoteList.get(0), apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String code = "", proposalId = "", quote_fx_rate = "", expiration_date = "", transaction_reference = "", apiSimFlag = "", apiUrl = "", partnerId = "";
		
		String res = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add((String)QuoteList.get(2)); //transaction_reference //0
			reqValueList.add((String)QuoteList.get(3)); //proposal_id //1
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			
			try
			{
				propMap = intgCntrl.getApiPropDetails((String)QuoteList.get(0),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","MCBQuoteConfirmOrCancel_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+(String)QuoteList.get(0), "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add((String)QuoteList.get(0)); //groupId //0
			QuoteData.add((String)QuoteList.get(1)); //userId //1
			QuoteData.add(apiName); //apiName //2			
			QuoteData.add(api.getRequestBody()); //apiRequest 3
			QuoteData.add("P"); //status //4
			QuoteData.add((String)QuoteList.get(2)); //transaction_reference //5 
			QuoteData.add((String)QuoteList.get(3)); //payment_type //6
			//QuoteData.add((String)QuoteList.get(1)); //createdBy //6
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBData(QuoteData);//insertCardRatePushAPI
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBQuoteData", "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
			}
			
			Logger.log("insertMCBQuoteData insertResult: " + insertResult , "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
					res = mcbIntegrationUtil.executeAPI((String)QuoteList.get(0), api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						String resStatus = "",paymentSubmissionExpiryTime = "",stage = "";
						String requestId = "", reasonCode = "", source = "", reasonDesc = "",respStatus = "";

						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        Logger.log("Response Code: " + code , "MCB_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				        
				        if("200".equals(code))
				        {
				        	resStatus = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
				        	paymentSubmissionExpiryTime = (String)tempRespMap.get("paymentSubmissionExpiryTime") == null ? "" : (String)tempRespMap.get("paymentSubmissionExpiryTime");
				        	stage = (String)tempRespMap.get("stage") == null ? "" : (String)tempRespMap.get("stage");
				        	proposalId = (String)tempRespMap.get("proposalId") == null ? "" : (String)tempRespMap.get("proposalId");
				        	 
				        	map.put("resStatus", resStatus);
					        map.put("paymentSubmissionExpiryTime", paymentSubmissionExpiryTime);
					        map.put("stage", stage);
				        }
				        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            status = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				            map.put("status", status);	
				            
				            proposalId =(String)QuoteList.get(3);
				        
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add((String)QuoteList.get(0)); //groupId //0
				        mcbList.add((String)QuoteList.get(1)); //userId //1
				        mcbList.add(apiName); //apiName //2
				        mcbList.add(""+insertResult); //mcbapiId //3
				        mcbList.add(res); //response //4
				        mcbList.add(code); //actCode //5			       
				        mcbList.add(proposalId); //proposalId //6
				        mcbList.add(""); //quote_fx_rate //7
				        mcbList.add(paymentSubmissionExpiryTime); //expiration_date //8
						
						if("200".equals(code))
						{	
							//mcbList.add("S"); //status // update based on response
							status = "S";
						}
						else
						{
							//mcbList.add("F");
							status = "F";
						}
											
						//quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
						mcbList.add(status); //status //9
						
						int updateResult = -1;
						
						try
						{
							updateResult = integContrl.updateMCBAPIData(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", t, Logger.CRITICAL, (String)QuoteList.get(0));
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "MCBQuoteConfirmOrCancel_Integrations", null, Logger.INFO,(String)QuoteList.get(0));
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("status", status);
		map.put("actCode", code);
		
		return map;
	}
	
	public HashMap<String, String> PaymentApi(List paymentList)
	{	
		APIHandler api = new APIHandler((String)paymentList.get(0), "MCB_PAYMENT");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String code = "", proposal_id = "", payment_id = "", fx_rate = "", transaction_reference = "",fees_currency = "", fees_amount = "", charged_currency = "", charged_amount = "",credited_currency = "", credited_amount = "", principle_currency = "",principle_amount = "",payment_currency = "",payment_amount = "", apiSimFlag = "", res = "", settlement_currency = "", settlement_amount = "", data_field_name = "", data_field_value = "", status_timestamp = "", status_pending_stage = "",payment_origination_country = "", sender_account_uri = "",recipient_account_uri = "",send_processed_date_time = "", notification_id = "", statusTo = "";
		
		String requestId = "", reasonCode = "", source = "", partnerId = "", apiUrl = "",reasonDesc = "",respStatus = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add((String)paymentList.get(6)); //transaction_reference //6
			reqValueList.add((String)paymentList.get(7)); //purpose_of_payment //7
			reqValueList.add((String)paymentList.get(8)); //sender_account_uri //8
			reqValueList.add((String)paymentList.get(9)); //sender_account_Number //9
			reqValueList.add((String)paymentList.get(10)); //receiving_bank_name //10
			reqValueList.add((String)paymentList.get(11)); //sender first_name //11
			reqValueList.add((String)paymentList.get(12)); //sender middle_name //12
			reqValueList.add((String)paymentList.get(13)); //sender last_name //13
			reqValueList.add((String)paymentList.get(14)); //date_of_birth //14
			reqValueList.add((String)paymentList.get(15)); //sender nationality //15
			reqValueList.add((String)paymentList.get(16)); //sender line1 //16
			reqValueList.add((String)paymentList.get(17)); //sender city //17
			reqValueList.add((String)paymentList.get(18)); //sender country //18
			reqValueList.add((String)paymentList.get(19)); //sender postal_code //19
			reqValueList.add((String)paymentList.get(20)); //recipient_account_uri //20
			reqValueList.add((String)paymentList.get(5)); //organization_name //17
			reqValueList.add((String)paymentList.get(21)); //recv line1 //21
			reqValueList.add((String)paymentList.get(22)); //recv city //22
			reqValueList.add((String)paymentList.get(23)); //recv country_subdivision //23
			reqValueList.add((String)paymentList.get(24)); // recv country //24
			reqValueList.add((String)paymentList.get(25)); //recv postal_code //25
			reqValueList.add((String)paymentList.get(26)); // Payment amount //26
			reqValueList.add((String)paymentList.get(27)); //Payment currency//27
			reqValueList.add((String)paymentList.get(28)); //payment_origination_country//28
			reqValueList.add((String)paymentList.get(3)); //payment_type//29
			reqValueList.add((String)paymentList.get(29)); //senderCurrencyCode//30
			reqValueList.add((String)paymentList.get(30)); //recvCurrencyCode//31
			
	
			//reqValueList.add(RGUtil.getFomattedDate("yyyyMMddHHmmss", new Date()));//Transaction Date
			
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			api.setRequestBodyData();
			
			String paymentRequest = generateDynamicJsonRequest(paymentList);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":paymentRequest:"+paymentRequest, "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList paymentData = new ArrayList();
			
			paymentData.add((String)paymentList.get(0)); //groupId //0
			paymentData.add((String)paymentList.get(1)); //userId //1
			paymentData.add("PAYMENT"); //apiName //2			
			paymentData.add(api.getRequestBody()); //apiRequest 3
			paymentData.add("P"); //status //4
			paymentData.add((String)paymentList.get(6)); //transaction_reference //5 
			paymentData.add((String)paymentList.get(3)); //payment_type //6
			
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			try
			{
				propMap = intgCntrl.getApiPropDetails((String)paymentList.get(0),"MCB_PAYMENT");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Payment API   ", "MCB_Integrations.java","MCBPayment_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Payment API  : " , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/payment";
			apiUrl = api.getApiUrl();			
			api.setApiUrl(apiUrl);
			
			Logger.log("Payment Request:" + api.getApiUrl()+":For GroupId:"+(String)paymentList.get(0), "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBPaymentData(paymentData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBPaymentData() method", "MCB_Integrations.java", "MCBPayment_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
			}
			
			Logger.log("insertMCBPaymentData insertResult: " + insertResult , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				 
				else if("N".equals(api.getStopFlag()))
				{	 
					res = mcbIntegrationUtil.executeAPI((String)paymentList.get(0), paymentRequest, api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{	
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				}
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempFeeRespMap = new HashMap();
					Map tempChargeRespMap = new HashMap();
					Map tempCreditedRespMap = new HashMap();
					Map tempPrincipleRespMap = new HashMap();
					Map tempPaymentRespMap = new HashMap();
					Map tempSettlementRespMap = new HashMap();
					Map tempAdditionalRespMap = new HashMap();
					Map tempAdditionalDataRespMap = new HashMap();
					
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        
				        if("200".equals(code))
				        {
					        String paymentTag = (String)tempRespMap.get("payment") == null ? "" : (String)tempRespMap.get("payment");
					        
					        reqData = new ArrayList();
					        reqData.add(paymentTag);
	
					        tempRespMap = trjsonp.readJSONRequestData(reqData);
					           
					        transaction_reference = (String)tempRespMap.get("transaction_reference") == null ? "" : (String)tempRespMap.get("transaction_reference");
					        //proposal_id = (String)tempRespMap.get("proposal_id") == null ? "" : (String)tempRespMap.get("proposal_id");
					        notification_id = (String)tempRespMap.get("id") == null ? "" : (String)tempRespMap.get("id");
					        fx_rate = (String)tempRespMap.get("fx_rate") == null ? "" : (String)tempRespMap.get("fx_rate");
					        status_timestamp = (String)tempRespMap.get("status_timestamp") == null ? "" : (String)tempRespMap.get("status_timestamp");
					        status_pending_stage = (String)tempRespMap.get("pending_stage") == null ? "" : (String)tempRespMap.get("pending_stage");
					        payment_origination_country = (String)tempRespMap.get("payment_origination_country") == null ? "" : (String)tempRespMap.get("payment_origination_country");
					        sender_account_uri = (String)tempRespMap.get("sender_account_uri") == null ? "" : (String)tempRespMap.get("sender_account_uri");
					        recipient_account_uri = (String)tempRespMap.get("recipient_account_uri") == null ? "" : (String)tempRespMap.get("recipient_account_uri");
					        send_processed_date_time = (String)tempRespMap.get("created") == null ? "" : (String)tempRespMap.get("created");
					        respStatus = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
					        Logger.log("code:"+code+"\n transaction_reference:"+transaction_reference+"\n proposal_id:"+proposal_id+"\n notification_id:"+notification_id+"\n fx_rate:"+fx_rate+"\n status_timestamp:"+status_timestamp+"\n status_pending_stage:"+status_pending_stage +"\n payment_origination_country:"+payment_origination_country+"\n sender_account_uri:"+sender_account_uri+"\n recipient_account_uri:"+recipient_account_uri+"\n send_processed_date_time:"+send_processed_date_time, "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String fees_amount_tag = (String)tempRespMap.get("fees_amount") == null ? "" : (String)tempRespMap.get("fees_amount");
					        
					        reqData = new ArrayList();
					        reqData.add(fees_amount_tag);
	
					        tempFeeRespMap = trjsonp.readJSONRequestData(reqData);
					        fees_currency = (String)tempFeeRespMap.get("currency") == null ? "" : (String)tempFeeRespMap.get("currency");
					        fees_amount = (String)tempFeeRespMap.get("amount") == null ? "" : (String)tempFeeRespMap.get("amount");
					        Logger.log("fees_currency:"+fees_currency+" fees_amount:"+fees_amount , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String charged_amount_tag = (String)tempRespMap.get("charged_amount") == null ? "" : (String)tempRespMap.get("charged_amount");
					        reqData = new ArrayList();
					        reqData.add(charged_amount_tag);
					        
	
					        tempChargeRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        charged_currency = (String)tempChargeRespMap.get("currency") == null ? "" : (String)tempChargeRespMap.get("currency");
					        charged_amount = (String)tempChargeRespMap.get("amount") == null ? "" : (String)tempChargeRespMap.get("amount");
					        Logger.log("charged_currency:"+charged_currency+" charged_amount:"+charged_amount , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String credited_amount_tag = (String)tempRespMap.get("credited_amount") == null ? "" : (String)tempRespMap.get("credited_amount");
					        reqData = new ArrayList();
					        reqData.add(credited_amount_tag);
	
					        tempCreditedRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        credited_currency = (String)tempCreditedRespMap.get("currency") == null ? "" : (String)tempCreditedRespMap.get("currency");
					        credited_amount = (String)tempCreditedRespMap.get("amount") == null ? "" : (String)tempCreditedRespMap.get("amount");
					        Logger.log("credited_currency:"+credited_currency+" credited_amount:"+credited_amount , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String principle_amount_tag = (String)tempRespMap.get("principal_amount") == null ? "" : (String)tempRespMap.get("principal_amount");
					        reqData = new ArrayList();
					        reqData.add(principle_amount_tag);			        
					         
	
					        tempPrincipleRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        principle_currency = (String)tempPrincipleRespMap.get("currency") == null ? "" : (String)tempPrincipleRespMap.get("currency");
					        principle_amount = (String)tempPrincipleRespMap.get("amount") == null ? "" : (String)tempPrincipleRespMap.get("amount");
					        Logger.log("principle_currency:"+principle_currency+" principle_amount:"+principle_amount , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String payment_amount_tag = (String)tempRespMap.get("payment_amount") == null ? "" : (String)tempRespMap.get("payment_amount");
					        reqData = new ArrayList();
					        reqData.add(payment_amount_tag);
	
					        tempPaymentRespMap = trjsonp.readJSONRequestData(reqData);				          
					        
					        payment_currency = (String)tempPaymentRespMap.get("currency") == null ? "" : (String)tempPaymentRespMap.get("currency");
					        payment_amount = (String)tempPaymentRespMap.get("amount") == null ? "" : (String)tempPaymentRespMap.get("amount");
					        Logger.log("payment_currency:"+payment_currency+" payment_amount:"+payment_amount , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String settlement_amount_tag = (String)tempRespMap.get("settlement_details") == null ? "" : (String)tempRespMap.get("settlement_details");
					        reqData = new ArrayList();
					        reqData.add(settlement_amount_tag);
	
					        tempSettlementRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        settlement_currency = (String)tempSettlementRespMap.get("currency") == null ? "" : (String)tempSettlementRespMap.get("currency");
					        settlement_amount = (String)tempSettlementRespMap.get("amount") == null ? "" : (String)tempSettlementRespMap.get("amount");
					        
					        Logger.log("settlement_currency:"+settlement_currency+" settlement_amount:"+settlement_amount, "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String additional_data_list = (String)tempRespMap.get("additional_data_list") == null ? "" : (String)tempRespMap.get("additional_data_list"); 
					        
					        
					        reqData = new ArrayList();
					        reqData.add(additional_data_list);
	
					        tempAdditionalRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String data = (String)tempAdditionalRespMap.get("data") == null ? "" : (String)tempAdditionalRespMap.get("data");
					        
					        
					        reqData = new ArrayList();
					        reqData.add(data);
	
					        tempAdditionalDataRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String proposal = (String)tempAdditionalDataRespMap.get("data_field") == null ? "" : (String)tempAdditionalDataRespMap.get("data_field"); 
					        
					        org.json.JSONArray arrJson;
					        String[] jsonArr = null;
					        try
					        {
					            arrJson = new org.json.JSONArray(proposal);
					           
					            for (int i=0; i<arrJson.length(); i++) //arrJson.length()
					            {
					                org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
	
					                data_field_name = ""+jsonProductObject.get("name") == null ? "" : ""+jsonProductObject.get("name");
					                data_field_value = ""+jsonProductObject.get("value") == null ? "" : ""+jsonProductObject.get("value");
					               
					                Logger.log("data_field_name : "+data_field_name + "\n data_field_value : " + data_field_value, "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					            }
					        }
					        catch (JSONException e1)
					        {
					            Logger.log("Exception in parsing JSON: "+e1 , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        }
					     
							
							map.put("proposalId", proposal_id);
							map.put("notificationId", notification_id);
							map.put("fxRate", fx_rate);
							map.put("feesCurrency", fees_currency);
							map.put("feesAmount", fees_amount);
							map.put("chargedCurrency", charged_currency);
							map.put("chargedAmount", charged_amount);
							map.put("creditedCurrency", credited_currency);
							map.put("creditedAmount", credited_amount);
							map.put("principleCurrency", principle_currency);
							map.put("principleAmount", principle_amount);
							map.put("paymentCurrency", payment_currency);
							map.put("paymentAmount", payment_amount);
							map.put("settlementCurrency", settlement_currency);
							map.put("settlementAmount", settlement_amount);
							map.put("status", status);
				        }
				        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempFeeRespMap.get("Errors") == null ? "" : (String)tempFeeRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            status = "F";
							statusTo = "301";//Txn Closed
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				            map.put("status", status);				             
				        }
				        
				        // update Payment Response data
				        mcbList = new ArrayList();
						
				        mcbList.add((String)paymentList.get(0)); //groupId
				        mcbList.add((String)paymentList.get(1)); //userId
				        mcbList.add("PAYMENT"); //apiName //2
				        mcbList.add(""+insertResult); //mcbapiId //3
				        mcbList.add(res); //response //4
				        mcbList.add(code); //actCode	//5
				        mcbList.add(proposal_id); //proposal_id //6
				        mcbList.add(notification_id); //notification_id //7
				        mcbList.add(fx_rate); //fx_rate //8
				        mcbList.add(fees_currency); //fees_currency //9
				        mcbList.add(fees_amount); //fees_amount //10
				        mcbList.add(charged_currency); //charged_currency //11
				        mcbList.add(charged_amount); //charged_amount //12
				        mcbList.add(credited_currency); //credited_currency //13
				        mcbList.add(credited_amount); //credited_amount //14
				        mcbList.add(principle_currency); //principle_currency //15
				        mcbList.add(principle_amount); //principle_amount//16
				        mcbList.add(payment_currency); //payment_currency //17
				        mcbList.add(payment_amount); //payment_amount //18
						
						if("200".equals(code))
						{
							status = "S";
							statusTo = "202";//send for Disbursment
						}
						else
						{	
							status = "F";
							statusTo = "301";//Txn Closed
						}
											
						//quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
						mcbList.add(status); //status //19
						mcbList.add(status_timestamp); //status_timestamp //20
						mcbList.add(status_pending_stage); //status_pending_stage //21
						mcbList.add(settlement_currency); //settlement_currency //22
						mcbList.add(settlement_amount); //settlement_amount //23
						mcbList.add(payment_origination_country); //payment_origination_country //24
						mcbList.add(sender_account_uri); //sender_account_uri //25
						mcbList.add(recipient_account_uri); //recipient_account_uri //26
						mcbList.add(send_processed_date_time); //send_processed_date_time //27
						mcbList.add(data_field_name); //data_field_name //28
						mcbList.add(data_field_value); //data_field_value //29
						mcbList.add((String)paymentList.get(2)); //rgtn //30
						mcbList.add(statusTo); //statusTo //31
						mcbList.add(respStatus); //status payment //32
						mcbList.add(reasonCode); //failure reason //33
						mcbList.add(reasonDesc);// failure reason desc //34
						mcbList.add(apiUrl);// api Url or request //35
						
						
						int updateResult = -1;
						int updateStatus = -1;
						
						try
						{
							updateResult = integContrl.updateMCBPaymentData(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAPIData:"+updateResult, "MCB_Integrations.java", "MCBPayment_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
						}
						//Updating Transaction Status
				        try
						{
							updateStatus = integContrl.updateMCBPaymentTransStatus(mcbList);							
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBPaymentTransStatus", "MCB_Integrations.java", "MCBPayment_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
						}
						
						Logger.log("updateMCBPaymentTransStatus() :" + updateStatus , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
						
					}					
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB response", "MCB_Integrations.java", "MCBPayment_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
					}					
				}
				else
				{
					Logger.log("Payment API Response is NULL", "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO, (String)paymentList.get(0));
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "MCB_Integrations.java", "MCBPayment_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		}
		
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("actCode", code);			
		
		return map;
	}
	
	public HashMap<String, String> PaymentByTranRef(List paymentList)
	{	
		APIHandler api = new APIHandler((String)paymentList.get(0), "MCB_PAYMENT_TRANS_REF");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = false;
		
		String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String code = "", proposal_id = "", payment_id = "", fx_rate = "", transaction_reference = "",fees_currency = "", fees_amount = "", charged_currency = "", charged_amount = "",credited_currency = "", credited_amount = "", principle_currency = "",principle_amount = "",payment_currency = "",payment_amount = "", apiSimFlag = "", res = "", settlement_currency = "", settlement_amount = "", data_field_name = "", data_field_value = "", status_timestamp = "", status_pending_stage = "",payment_origination_country = "", sender_account_uri = "",recipient_account_uri = "",send_processed_date_time = "", notification_id = "", apiUrl = "", partnerId = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add((String)paymentList.get(2)); //transaction_reference //2
	
			//reqValueList.add(RGUtil.getFomattedDate("yyyyMMddHHmmss", new Date()));//Transaction Date
			
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList paymentData = new ArrayList();
			
			paymentData.add((String)paymentList.get(0)); //groupId //0
			paymentData.add((String)paymentList.get(1)); //userId //1
			paymentData.add("PAYMENT_TRANS_REF_NUMBER"); //apiName //2			
			paymentData.add(api.getRequestBody()); //apiRequest 3
			paymentData.add("P"); //status //4
			paymentData.add((String)paymentList.get(2)); //transaction_reference //5 
			paymentData.add((String)paymentList.get(3)); //payment_type //6
			
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBPaymentData(paymentData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBPaymentData() method", "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
			}
			
			Logger.log("insertMCBPaymentData insertResult: " + insertResult , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";
				
				try
				{
					propMap = intgCntrl.getApiPropDetails((String)paymentList.get(0),"MCB_PAYMENT_TRANS_REF");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getApiPropDetails() Payment API By Trans Id  ", "MCB_Integrations.java","MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
				}
								
				if(null != propMap && propMap.size() > 0)
				{
					partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
				}
				else
				{
					Logger.log(" Api properties not found Payment API  By Trans Id: " , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				}
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB()+":api.getRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				 
				else if("N".equals(api.getStopFlag()))
				{	
//					apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/"+(String)paymentList.get(2);
					apiUrl = api.getApiUrl()+"/"+(String)paymentList.get(2);
					api.setApiUrl(apiUrl);
					res = mcbIntegrationUtil.executeAPI((String)paymentList.get(0), api.getRequestBody(), apiUrl, api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{	
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				}
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempFeeRespMap = new HashMap();
					Map tempChargeRespMap = new HashMap();
					Map tempCreditedRespMap = new HashMap();
					Map tempPrincipleRespMap = new HashMap();
					Map tempPaymentRespMap = new HashMap();
					Map tempSettlementRespMap = new HashMap();
					Map tempAdditionalRespMap = new HashMap();
					Map tempAdditionalDataRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        
				        if("200".equals(code))
				        {
					        String paymentTag = (String)tempRespMap.get("payment") == null ? "" : (String)tempRespMap.get("payment");
					        
					        reqData = new ArrayList();
					        reqData.add(paymentTag);
	
					        tempRespMap = trjsonp.readJSONRequestData(reqData);
					           
					        transaction_reference = (String)tempRespMap.get("transaction_reference") == null ? "" : (String)tempRespMap.get("transaction_reference");
					        //proposal_id = (String)tempRespMap.get("proposal_id") == null ? "" : (String)tempRespMap.get("proposal_id");
					        notification_id = (String)tempRespMap.get("id") == null ? "" : (String)tempRespMap.get("id");
					        fx_rate = (String)tempRespMap.get("fx_rate") == null ? "" : (String)tempRespMap.get("fx_rate");
					        status_timestamp = (String)tempRespMap.get("status_timestamp") == null ? "" : (String)tempRespMap.get("status_timestamp");
					        status_pending_stage = (String)tempRespMap.get("pending_stage") == null ? "" : (String)tempRespMap.get("pending_stage");
					        payment_origination_country = (String)tempRespMap.get("payment_origination_country") == null ? "" : (String)tempRespMap.get("payment_origination_country");
					        sender_account_uri = (String)tempRespMap.get("sender_account_uri") == null ? "" : (String)tempRespMap.get("sender_account_uri");
					        recipient_account_uri = (String)tempRespMap.get("recipient_account_uri") == null ? "" : (String)tempRespMap.get("recipient_account_uri");
					        send_processed_date_time = (String)tempRespMap.get("created") == null ? "" : (String)tempRespMap.get("created");
					        
					        Logger.log("code:"+code+"\n transaction_reference:"+transaction_reference+"\n proposal_id:"+proposal_id+"\n notification_id:"+notification_id+"\n fx_rate:"+fx_rate+"\n status_timestamp:"+status_timestamp+"\n status_pending_stage:"+status_pending_stage +"\n payment_origination_country:"+payment_origination_country+"\n sender_account_uri:"+sender_account_uri+"\n recipient_account_uri:"+recipient_account_uri+"\n send_processed_date_time:"+send_processed_date_time, "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String fees_amount_tag = (String)tempRespMap.get("fees_amount") == null ? "" : (String)tempRespMap.get("fees_amount");
					        
					        reqData = new ArrayList();
					        reqData.add(fees_amount_tag);
	
					        tempFeeRespMap = trjsonp.readJSONRequestData(reqData);
					        fees_currency = (String)tempFeeRespMap.get("currency") == null ? "" : (String)tempFeeRespMap.get("currency");
					        fees_amount = (String)tempFeeRespMap.get("amount") == null ? "" : (String)tempFeeRespMap.get("amount");
					        Logger.log("fees_currency:"+fees_currency+" fees_amount:"+fees_amount , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String charged_amount_tag = (String)tempRespMap.get("charged_amount") == null ? "" : (String)tempRespMap.get("charged_amount");
					        reqData = new ArrayList();
					        reqData.add(charged_amount_tag);
					        
	
					        tempChargeRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        charged_currency = (String)tempChargeRespMap.get("currency") == null ? "" : (String)tempChargeRespMap.get("currency");
					        charged_amount = (String)tempChargeRespMap.get("amount") == null ? "" : (String)tempChargeRespMap.get("amount");
					        Logger.log("charged_currency:"+charged_currency+" charged_amount:"+charged_amount , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String credited_amount_tag = (String)tempRespMap.get("credited_amount") == null ? "" : (String)tempRespMap.get("credited_amount");
					        reqData = new ArrayList();
					        reqData.add(credited_amount_tag);
	
					        tempCreditedRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        credited_currency = (String)tempCreditedRespMap.get("currency") == null ? "" : (String)tempCreditedRespMap.get("currency");
					        credited_amount = (String)tempCreditedRespMap.get("amount") == null ? "" : (String)tempCreditedRespMap.get("amount");
					        Logger.log("credited_currency:"+credited_currency+" credited_amount:"+credited_amount , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String principle_amount_tag = (String)tempRespMap.get("principal_amount") == null ? "" : (String)tempRespMap.get("principal_amount");
					        reqData = new ArrayList();
					        reqData.add(principle_amount_tag);			        
					         
	
					        tempPrincipleRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        principle_currency = (String)tempPrincipleRespMap.get("currency") == null ? "" : (String)tempPrincipleRespMap.get("currency");
					        principle_amount = (String)tempPrincipleRespMap.get("amount") == null ? "" : (String)tempPrincipleRespMap.get("amount");
					        Logger.log("principle_currency:"+principle_currency+" principle_amount:"+principle_amount , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String payment_amount_tag = (String)tempRespMap.get("payment_amount") == null ? "" : (String)tempRespMap.get("payment_amount");
					        reqData = new ArrayList();
					        reqData.add(payment_amount_tag);
	
					        tempPaymentRespMap = trjsonp.readJSONRequestData(reqData);				          
					        
					        payment_currency = (String)tempPaymentRespMap.get("currency") == null ? "" : (String)tempPaymentRespMap.get("currency");
					        payment_amount = (String)tempPaymentRespMap.get("amount") == null ? "" : (String)tempPaymentRespMap.get("amount");
					        Logger.log("payment_currency:"+payment_currency+" payment_amount:"+payment_amount , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String settlement_amount_tag = (String)tempRespMap.get("settlement_details") == null ? "" : (String)tempRespMap.get("settlement_details");
					        reqData = new ArrayList();
					        reqData.add(settlement_amount_tag);
	
					        tempSettlementRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        settlement_currency = (String)tempSettlementRespMap.get("currency") == null ? "" : (String)tempSettlementRespMap.get("currency");
					        settlement_amount = (String)tempSettlementRespMap.get("amount") == null ? "" : (String)tempSettlementRespMap.get("amount");
					        
					        Logger.log("settlement_currency:"+settlement_currency+" settlement_amount:"+settlement_amount, "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String additional_data_list = (String)tempRespMap.get("additional_data_list") == null ? "" : (String)tempRespMap.get("additional_data_list"); 
					        
					        
					        reqData = new ArrayList();
					        reqData.add(additional_data_list);
	
					        tempAdditionalRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String data = (String)tempAdditionalRespMap.get("data") == null ? "" : (String)tempAdditionalRespMap.get("data");
					        
					        
					        reqData = new ArrayList();
					        reqData.add(data);
	
					        tempAdditionalDataRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String proposal = (String)tempAdditionalDataRespMap.get("data_field") == null ? "" : (String)tempAdditionalDataRespMap.get("data_field"); 
					        
					        org.json.JSONArray arrJson;
					        String[] jsonArr = null;
					        try
					        {
					            arrJson = new org.json.JSONArray(proposal);
					           
					            for (int i=0; i<arrJson.length(); i++) //arrJson.length()
					            {
					                org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
	
					                data_field_name = ""+jsonProductObject.get("name") == null ? "" : ""+jsonProductObject.get("name");
					                data_field_value = ""+jsonProductObject.get("value") == null ? "" : ""+jsonProductObject.get("value");
					               
					                Logger.log("data_field_name : "+data_field_name + "\n data_field_value : " + data_field_value, "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					            }
					        }
					        catch (JSONException e1)
					        {
					            Logger.log("Exception in parsing JSON: "+e1 , "MCB_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        }
					        
					        
					     // update Payment Response data
					        mcbList = new ArrayList();
							
					        mcbList.add((String)paymentList.get(0)); //groupId
					        mcbList.add((String)paymentList.get(1)); //userId
					        mcbList.add("PAYMENT_TRANS_REF_NUMBER"); //apiName //2
					        mcbList.add(""+insertResult); //mcbapiId //3
					        mcbList.add(res); //response //4
					        mcbList.add(code); //actCode	//5		       
					        mcbList.add(proposal_id); //proposal_id //6
					        mcbList.add(notification_id); //notification_id //7
					        mcbList.add(fx_rate); //fx_rate //8
					        mcbList.add(fees_currency); //fees_currency //9
					        mcbList.add(fees_amount); //fees_amount //10
					        mcbList.add(charged_currency); //charged_currency //11
					        mcbList.add(charged_amount); //charged_amount //12
					        mcbList.add(credited_currency); //credited_currency //13
					        mcbList.add(credited_amount); //credited_amount //14
					        mcbList.add(principle_currency); //principle_currency //15
					        mcbList.add(principle_amount); //principle_amount//16
					        mcbList.add(payment_currency); //payment_currency //17
					        mcbList.add(payment_amount); //payment_amount //18
							
							if("200".equals(code))
							{	
								//mcbList.add("S"); //status // update based on response
								status = "S";
							}
							else
							{
								//mcbList.add("F");
								status = "F";
							}
												
							//quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
							mcbList.add(status); //status //19
							mcbList.add(status_timestamp); //status_timestamp //20
							mcbList.add(status_pending_stage); //status_pending_stage //21
							mcbList.add(settlement_currency); //settlement_currency //22
							mcbList.add(settlement_amount); //settlement_amount //23
							mcbList.add(payment_origination_country); //payment_origination_country //24
							mcbList.add(sender_account_uri); //sender_account_uri //25
							mcbList.add(recipient_account_uri); //recipient_account_uri //26
							mcbList.add(send_processed_date_time); //send_processed_date_time //27
							mcbList.add(data_field_name); //data_field_name //28
							mcbList.add(data_field_value); //data_field_value //29
							mcbList.add((String)paymentList.get(2)); //rgtn //30
							mcbList.add(""); //statusTo //31
							mcbList.add(""); //status payment //32
							mcbList.add(""); //failure reason //33
							mcbList.add("");// failure reason desc //34
							mcbList.add(apiUrl);// api Url or request //35
							
							
							int updateResult = -1;
							
							try
							{
								updateResult = integContrl.updateMCBPaymentData(mcbList);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", "MCBPaymentByTranRef_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
							}
							
							Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));						
				        }
				        else
				        {
				        	Logger.log("Else Block code :" + code, "API_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				        }
					}					
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB response", "API_Integrations.java", "MCBPaymentByTranRef_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
					}					
				}
				else
				{
					Logger.log("PaymentByTranRefNumber API Response is NULL", "API_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO, (String)paymentList.get(0));
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "MCBPaymentByTranRef_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		}
		
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("actCode", code);
		map.put("status", status);
		map.put("proposal_id", proposal_id);
		
		return map;
	}
	
	public HashMap<String, String> PaymentByTranId(List paymentList)
	{	
		APIHandler api = new APIHandler((String)paymentList.get(0), "MCB_PAYMENT_TRANS_ID");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = false;
		
		String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String code = "", proposal_id = "", respStatus = "",payment_id = "", fx_rate = "", transaction_reference = "",fees_currency = "", fees_amount = "", charged_currency = "", charged_amount = "",credited_currency = "", credited_amount = "", principle_currency = "",principle_amount = "",payment_currency = "",payment_amount = "", apiSimFlag = "", res = "", settlement_currency = "", settlement_amount = "", data_field_name = "", data_field_value = "", status_timestamp = "", status_pending_stage = "",payment_origination_country = "", sender_account_uri = "",recipient_account_uri = "",send_processed_date_time = "", notification_id = "", apiUrl = "", partnerId = "", requestId = "", reasonCode = "",reasonDesc = "", source = "", statusTo = "", strTxnRefNo = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add((String)paymentList.get(2)); //transaction_reference //2
	
			//reqValueList.add(RGUtil.getFomattedDate("yyyyMMddHHmmss", new Date()));//Transaction Date
			
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList paymentData = new ArrayList();
			
			paymentData.add((String)paymentList.get(0)); //groupId //0
			paymentData.add((String)paymentList.get(1)); //userId //1
			paymentData.add("PAYMENT_TRANS_ID"); //apiName //2			
			paymentData.add(api.getRequestBody()); //apiRequest 3
			paymentData.add("P"); //status //4
			if(paymentList.get(0).toString().equalsIgnoreCase("FDB"))
			{
				strTxnRefNo = paymentList.get(2).toString();
				strTxnRefNo = strTxnRefNo.substring(3, strTxnRefNo.length());
				Logger.log("For FDB strTxnRefNo :" + strTxnRefNo , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				paymentData.add(strTxnRefNo); //transaction_reference //5
			}
			else
			{
				paymentData.add((String)paymentList.get(2)); //transaction_reference //5
			}
			paymentData.add((String)paymentList.get(3)); //payment_type //6
			
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBPaymentData(paymentData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBPaymentData() method", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
			}
			
			Logger.log("insertMCBPaymentData insertResult: " + insertResult , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";
				
				try
				{
					propMap = intgCntrl.getApiPropDetails((String)paymentList.get(0),"MCB_PAYMENT_TRANS_ID");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getApiPropDetails() Payment API By Trans Id  ", "MCB_Integrations.java","MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
				}
								
				if(null != propMap && propMap.size() > 0)
				{
					partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
				}
				else
				{
					Logger.log(" Api properties not found Payment API  By Trans Id: " , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				}
			
				strTxnRefNo = paymentList.get(2).toString();
				if(paymentList.get(0).toString().equalsIgnoreCase("FDB"))
				{
//					apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder?ref="+strTxnRefNo;
					apiUrl = api.getApiUrl()+"?ref="+strTxnRefNo;
				}
				else
				{
//					apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder?ref="+(String)paymentList.get(2);
					
					if(strTxnRefNo.contains((String)paymentList.get(0)))
						apiUrl = api.getApiUrl()+"?ref="+(String)paymentList.get(2);
					else
						apiUrl = api.getApiUrl()+"/"+(String)paymentList.get(2);
				}
				
				api.setApiUrl(apiUrl);
				
				Logger.log("Payment Trans By Trans Id Request:" + apiUrl+":For GroupId:"+(String)paymentList.get(0), "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				 
				else if("N".equals(api.getStopFlag()))
				{	
					res = mcbIntegrationUtil.executeAPI((String)paymentList.get(0), api.getRequestBody(), apiUrl, api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{					
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				}
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempFeeRespMap = new HashMap();
					Map tempChargeRespMap = new HashMap();
					Map tempCreditedRespMap = new HashMap();
					Map tempPrincipleRespMap = new HashMap();
					Map tempPaymentRespMap = new HashMap();
					Map tempSettlementRespMap = new HashMap();
					Map tempAdditionalRespMap = new HashMap();
					Map tempAdditionalDataRespMap = new HashMap();
					
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        
				        if("200".equals(code))
				        {
					        String paymentTag = (String)tempRespMap.get("payment") == null ? "" : (String)tempRespMap.get("payment");
					        
					        reqData = new ArrayList();
					        reqData.add(paymentTag);
	
					        tempRespMap = trjsonp.readJSONRequestData(reqData);
					           
					        transaction_reference = (String)tempRespMap.get("transaction_reference") == null ? "" : (String)tempRespMap.get("transaction_reference");
					        //proposal_id = (String)tempRespMap.get("proposal_id") == null ? "" : (String)tempRespMap.get("proposal_id");
					        respStatus = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");

					        notification_id = (String)tempRespMap.get("id") == null ? "" : (String)tempRespMap.get("id");
					        fx_rate = (String)tempRespMap.get("fx_rate") == null ? "" : (String)tempRespMap.get("fx_rate");
					        status_timestamp = (String)tempRespMap.get("status_timestamp") == null ? "" : (String)tempRespMap.get("status_timestamp");
					        status_pending_stage = (String)tempRespMap.get("pending_stage") == null ? "" : (String)tempRespMap.get("pending_stage");
					        payment_origination_country = (String)tempRespMap.get("payment_origination_country") == null ? "" : (String)tempRespMap.get("payment_origination_country");
					        sender_account_uri = (String)tempRespMap.get("sender_account_uri") == null ? "" : (String)tempRespMap.get("sender_account_uri");
					        recipient_account_uri = (String)tempRespMap.get("recipient_account_uri") == null ? "" : (String)tempRespMap.get("recipient_account_uri");
					        send_processed_date_time = (String)tempRespMap.get("created") == null ? "" : (String)tempRespMap.get("created");
					        
					        Logger.log("code:"+code+"\n transaction_reference:"+transaction_reference+"\n proposal_id:"+proposal_id+"\n notification_id:"+notification_id+"\n fx_rate:"+fx_rate+"\n status_timestamp:"+status_timestamp+"\n status_pending_stage:"+status_pending_stage +"\n payment_origination_country:"+payment_origination_country+"\n sender_account_uri:"+sender_account_uri+"\n recipient_account_uri:"+recipient_account_uri+"\n send_processed_date_time:"+send_processed_date_time, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String fees_amount_tag = (String)tempRespMap.get("fees_amount") == null ? "" : (String)tempRespMap.get("fees_amount");
					        
					        reqData = new ArrayList();
					        reqData.add(fees_amount_tag);
	
					        tempFeeRespMap = trjsonp.readJSONRequestData(reqData);
					        fees_currency = (String)tempFeeRespMap.get("currency") == null ? "" : (String)tempFeeRespMap.get("currency");
					        fees_amount = (String)tempFeeRespMap.get("amount") == null ? "" : (String)tempFeeRespMap.get("amount");
					        Logger.log("fees_currency:"+fees_currency+" fees_amount:"+fees_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String charged_amount_tag = (String)tempRespMap.get("charged_amount") == null ? "" : (String)tempRespMap.get("charged_amount");
					        reqData = new ArrayList();
					        reqData.add(charged_amount_tag);
					        
	
					        tempChargeRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        charged_currency = (String)tempChargeRespMap.get("currency") == null ? "" : (String)tempChargeRespMap.get("currency");
					        charged_amount = (String)tempChargeRespMap.get("amount") == null ? "" : (String)tempChargeRespMap.get("amount");
					        Logger.log("charged_currency:"+charged_currency+" charged_amount:"+charged_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String credited_amount_tag = (String)tempRespMap.get("credited_amount") == null ? "" : (String)tempRespMap.get("credited_amount");
					        reqData = new ArrayList();
					        reqData.add(credited_amount_tag);
	
					        tempCreditedRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        credited_currency = (String)tempCreditedRespMap.get("currency") == null ? "" : (String)tempCreditedRespMap.get("currency");
					        credited_amount = (String)tempCreditedRespMap.get("amount") == null ? "" : (String)tempCreditedRespMap.get("amount");
					        Logger.log("credited_currency:"+credited_currency+" credited_amount:"+credited_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String principle_amount_tag = (String)tempRespMap.get("principal_amount") == null ? "" : (String)tempRespMap.get("principal_amount");
					        reqData = new ArrayList();
					        reqData.add(principle_amount_tag);			        
					         
	
					        tempPrincipleRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        principle_currency = (String)tempPrincipleRespMap.get("currency") == null ? "" : (String)tempPrincipleRespMap.get("currency");
					        principle_amount = (String)tempPrincipleRespMap.get("amount") == null ? "" : (String)tempPrincipleRespMap.get("amount");
					        Logger.log("principle_currency:"+principle_currency+" principle_amount:"+principle_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String payment_amount_tag = (String)tempRespMap.get("payment_amount") == null ? "" : (String)tempRespMap.get("payment_amount");
					        reqData = new ArrayList();
					        reqData.add(payment_amount_tag);
	
					        tempPaymentRespMap = trjsonp.readJSONRequestData(reqData);				          
					        
					        payment_currency = (String)tempPaymentRespMap.get("currency") == null ? "" : (String)tempPaymentRespMap.get("currency");
					        payment_amount = (String)tempPaymentRespMap.get("amount") == null ? "" : (String)tempPaymentRespMap.get("amount");
					        Logger.log("payment_currency:"+payment_currency+" payment_amount:"+payment_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String settlement_amount_tag = (String)tempRespMap.get("settlement_details") == null ? "" : (String)tempRespMap.get("settlement_details");
					        reqData = new ArrayList();
					        reqData.add(settlement_amount_tag);
	
					        tempSettlementRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        settlement_currency = (String)tempSettlementRespMap.get("currency") == null ? "" : (String)tempSettlementRespMap.get("currency");
					        settlement_amount = (String)tempSettlementRespMap.get("amount") == null ? "" : (String)tempSettlementRespMap.get("amount");
					        
					        Logger.log("settlement_currency:"+settlement_currency+" settlement_amount:"+settlement_amount, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String additional_data_list = (String)tempRespMap.get("additional_data_list") == null ? "" : (String)tempRespMap.get("additional_data_list"); 
					        
					        
					        reqData = new ArrayList();
					        reqData.add(additional_data_list);
	
					        tempAdditionalRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String data = (String)tempAdditionalRespMap.get("data") == null ? "" : (String)tempAdditionalRespMap.get("data");
					        
					        
					        reqData = new ArrayList();
					        reqData.add(data);
	
					        tempAdditionalDataRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String proposal = (String)tempAdditionalDataRespMap.get("data_field") == null ? "" : (String)tempAdditionalDataRespMap.get("data_field"); 
					        
					        org.json.JSONArray arrJson;
					        String[] jsonArr = null;
					        try
					        {
					            arrJson = new org.json.JSONArray(proposal);
					           
					            for (int i=0; i<arrJson.length(); i++) //arrJson.length()
					            {
					                org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
	
					                data_field_name = ""+jsonProductObject.get("name") == null ? "" : ""+jsonProductObject.get("name");
					                data_field_value = ""+jsonProductObject.get("value") == null ? "" : ""+jsonProductObject.get("value");
					               
					                Logger.log("data_field_name : "+data_field_name + "\n data_field_value : " + data_field_value, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					            }
					        }
					        catch (JSONException e1)
					        {
					            Logger.log("Exception in parsing JSON: "+e1 , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        }
					     
							
							map.put("proposalId", proposal_id);
							map.put("notificationId", notification_id);
							map.put("fxRate", fx_rate);
							map.put("feesCurrency", fees_currency);
							map.put("feesAmount", fees_amount);
							map.put("chargedCurrency", charged_currency);
							map.put("chargedAmount", charged_amount);
							map.put("creditedCurrency", credited_currency);
							map.put("creditedAmount", credited_amount);
							map.put("principleCurrency", principle_currency);
							map.put("principleAmount", principle_amount);
							map.put("paymentCurrency", payment_currency);
							map.put("paymentAmount", payment_amount);
							map.put("settlementCurrency", settlement_currency);
							map.put("settlementAmount", settlement_amount);
							map.put("status", status);
							map.put("respStatus", respStatus);
							map.put("actCode", code);
							map.put("transaction_reference", transaction_reference);
							
				        }
				        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempFeeRespMap.get("Errors") == null ? "" : (String)tempFeeRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            
				            status = "F";
							statusTo = "301";//Txn Closed
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("reasonDesc", reasonDesc);
				            map.put("source", source);
				            map.put("status", status);        
				        }
				        
				        // update Payment Response data
				        mcbList = new ArrayList();
						
				        mcbList.add((String)paymentList.get(0)); //groupId
				        mcbList.add((String)paymentList.get(1)); //userId
				        mcbList.add("PAYMENT_TRANS_ID"); //apiName //2
				        mcbList.add(""+insertResult); //mcbapiId //3
				        mcbList.add(res); //response //4
				        mcbList.add(code); //actCode	//5
				        mcbList.add(proposal_id); //proposal_id //6
				        mcbList.add(notification_id); //notification_id //7
				        mcbList.add(fx_rate); //fx_rate //8
				        mcbList.add(fees_currency); //fees_currency //9
				        mcbList.add(fees_amount); //fees_amount //10
				        mcbList.add(charged_currency); //charged_currency //11
				        mcbList.add(charged_amount); //charged_amount //12
				        mcbList.add(credited_currency); //credited_currency //13
				        mcbList.add(credited_amount); //credited_amount //14
				        mcbList.add(principle_currency); //principle_currency //15
				        mcbList.add(principle_amount); //principle_amount//16
				        mcbList.add(payment_currency); //payment_currency //17
				        mcbList.add(payment_amount); //payment_amount //18
						
						if("200".equals(code))
						{
							status = "S";
							statusTo = "203";//
						}
						else
						{	
							status = "F";
							statusTo = "204";//
						}
											
						//quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
						mcbList.add(status); //status //19
						mcbList.add(status_timestamp); //status_timestamp //20
						mcbList.add(status_pending_stage); //status_pending_stage //21
						mcbList.add(settlement_currency); //settlement_currency //22
						mcbList.add(settlement_amount); //settlement_amount //23
						mcbList.add(payment_origination_country); //payment_origination_country //24
						mcbList.add(sender_account_uri); //sender_account_uri //25
						mcbList.add(recipient_account_uri); //recipient_account_uri //26
						mcbList.add(send_processed_date_time); //send_processed_date_time //27
						mcbList.add(data_field_name); //data_field_name //28
						mcbList.add(data_field_value); //data_field_value //29
						mcbList.add((String)paymentList.get(4)); //rgtn //30
						mcbList.add(statusTo); //statusTo //31
						mcbList.add(respStatus); //status payment //32
						mcbList.add(reasonCode); //failure reason //33
						mcbList.add(reasonDesc);// failure reason desc //34
						mcbList.add(apiUrl);// api Url or request //35
						
						
						int updateResult = -1;
						int updateStatus = -1;
						
						try
						{
							updateResult = integContrl.updateMCBPaymentData(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAPIData:"+updateResult, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
						}
						
						if(!"FDB".equals((String)paymentList.get(0)))
						{
							//Updating Transaction Status
					        try
							{
								updateStatus = integContrl.updateMCBPaymentTransStatus(mcbList);							
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateMCBPaymentTransStatus", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
							}
						}
						
						Logger.log("updateMCBPaymentTransStatus() :" + updateStatus , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
						
					}					
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB response", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
					}				
							
				}
				else
				{
					Logger.log("PaymentByTranRefNumber API Response is NULL", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO, (String)paymentList.get(0));
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		}
		
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("actCode", code);
		map.put("status", status);
		map.put("proposal_id", proposal_id);
		
		return map;
	}
	
	public HashMap<String, String> BalanceCheckByAccountId(List paymentList)
	{	
		APIHandler api = new APIHandler((String)paymentList.get(0), "MCB_BALANCE_CHECK");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = false;
		
		String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String code = "", availableBalance_amount = "", availableBalance_currency = "",thresholdAmount_amount = "", thresholdAmount_currency = "", accountState = "", apiSimFlag = "", res = "", url = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "MCBBalanceCheck_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add((String)paymentList.get(9)); //Sender account Id //5
			
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "MCBBalanceCheck_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "MCBBalanceCheck_Integrations", null, Logger.INFO,(String)paymentList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList paymentData = new ArrayList();
			
			paymentData.add((String)paymentList.get(0)); //groupId //0
			paymentData.add((String)paymentList.get(1)); //userId //1
			paymentData.add("MCB_BALANCE_CHECK"); //apiName //2			
			paymentData.add(api.getRequestBody()); //apiRequest 3
			paymentData.add("P"); //status //4
			paymentData.add((String)paymentList.get(9)); //Sender account Id //5
			
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBBalanceCheckData(paymentData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling BalanceCheckByAccountId() method", "MCB_Integrations.java", "MCBBalanceCheck_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
			}
			
			Logger.log("BalanceCheckByAccountId insertResult: " + insertResult , "MCB_Integrations.java", "MCBBalanceCheck_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "MCBBalanceCheck_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				apiSimFlag = "Y";
				
				url = api.getApiUrl() +(String)paymentList.get(2)+"?include_balance=true";
				Logger.log("url :" + url , "MCB_Integrations.java", "MCBBalanceCheck_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				 
				else if("N".equals(api.getStopFlag()))
				{					
					res = mcbIntegrationUtil.executeAPI((String)paymentList.get(0), api.getRequestBody(), url, api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				}
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map availBalRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        accountState = (String)tempRespMap.get("accountState") == null ? "" : (String)tempRespMap.get("accountState");
				        Logger.log("accountState:"+accountState , "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				        
				        if("ACTIVE".equals(accountState))
				        {
				        	String balanceDetails = (String)tempRespMap.get("balanceDetails") == null ? "" : (String)tempRespMap.get("balanceDetails");

					        reqData = new ArrayList();
					        reqData.add(balanceDetails);

					        tempRespMap = trjsonp.readJSONRequestData(reqData);

					        String availableBalance = (String)tempRespMap.get("availableBalance") == null ? "" : (String)tempRespMap.get("availableBalance");
					        					        
					        reqData = new ArrayList();
					        reqData.add(availableBalance);

					        availBalRespMap = trjsonp.readJSONRequestData(reqData);

					        availableBalance_amount = (String)availBalRespMap.get("amount") == null ? "" : (String)availBalRespMap.get("amount");
					        availableBalance_currency = (String)availBalRespMap.get("currency") == null ? "" : (String)availBalRespMap.get("currency");
					        
					        String thresholdAmount = (String)tempRespMap.get("thresholdAmount") == null ? "" : (String)tempRespMap.get("thresholdAmount");					        
					        
					        reqData = new ArrayList();
					        reqData.add(thresholdAmount);

					        tempRespMap = trjsonp.readJSONRequestData(reqData);

					        thresholdAmount_amount = (String)tempRespMap.get("amount") == null ? "" : (String)tempRespMap.get("amount");
					        thresholdAmount_currency = (String)tempRespMap.get("currency") == null ? "" : (String)tempRespMap.get("currency");
					        
					        Logger.log("thresholdAmount_amount:"+thresholdAmount_amount+"\n thresholdAmount_currency:"+thresholdAmount_currency , "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,(String)paymentList.get(0));					        
					        
					        if("ACTIVE".equals(accountState))
					        {
					        	status = "S";
					        }
					        else
					        {
					        	status = "F";
					        }
					        
					     // update Balance Check Response data
					        mcbList = new ArrayList();
							
					        mcbList.add((String)paymentList.get(0)); //groupId
					        mcbList.add((String)paymentList.get(1)); //userId
					        mcbList.add("MCB_BALANCE_CHECK"); //apiName //2
					        mcbList.add(""+insertResult); //mcbapiId //3
					        mcbList.add(res); //response //4
					        mcbList.add(status); //status //5	
					        mcbList.add(accountState); //accountState //6       
					        mcbList.add(availableBalance_amount); //availableBalance_amount //7
					        mcbList.add(availableBalance_currency); //availableBalance_currency //8
					        mcbList.add(thresholdAmount_amount); //thresholdAmount_amount //9
					        mcbList.add(thresholdAmount_currency); //thresholdAmount_currency //10
							
							int updateResult = -1;
							
							try
							{
								updateResult = integContrl.updateMCBBalanceCheckData(mcbList);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateMCBBalanceCheckData", "MCB_Integrations.java", "MCB_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
							}
							
							Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,(String)paymentList.get(0));						
				        }
				        else
				        {
				        	Logger.log("Else Block code :" + code, "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				        }
					}					
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB response", "MCB_Integrations.java", "MCB_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
					}					
				}
				else
				{
					Logger.log("Balance Check By Account Number API Response is NULL", "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO, (String)paymentList.get(0));
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		}
		
		map.put("response", res);
		map.put("request", url);
		map.put("availBalance", availableBalance_amount);
		map.put("status", accountState);
		
		
		return map;
	}
	
	public ArrayList getUserTransactionDetails(MastercardPaymentRequestDTO  paymentRequestDTO)
	{
		TransactionQueries txnQuriesCntrl = new TransactionQueries();
		ArrayList transDataList = new ArrayList();
		ArrayList paymentList = new ArrayList();
		
		try
		{
			transDataList = txnQuriesCntrl.getTransactionDtl(paymentRequestDTO.getGroupId(), "", paymentRequestDTO.getRgtn());
		}
		catch(Throwable t)
		{			
			Logger.log("Error in getTransactionDtl for rgtn " + paymentRequestDTO.getRgtn(), "MCB_Integrations.java", "MCB_Integrations", t, Logger.CRITICAL, paymentRequestDTO.getGroupId());
		}
		
		if(transDataList != null && transDataList.size() > 0)
		{
			String [] transDtlsArray = (String[])transDataList.get(0);
			
			MCBIntegrations mcbIntg = new MCBIntegrations();
			HashMap<String, String> paymentMap = new HashMap<String, String>();
			HashMap<String, String> actBalanceMap = new HashMap<String, String>();
			
			boolean isActBalanceAvailable = false;
			
			String recvAddress = "", recvCity = "", recvCountryCode = "", recvPostalCode = "", recvCountrySubdivision = "",
					recvBankName = "", recvFirstName = "", recvLastName = "", recvMobileNo = "",recvMobileCountryCode = "",
					recvAcctNumber = "", paymentAmount = "", paymentCurrency = "", paymentOrignCountry = "ARE", 
					senderCurrencyCode = "",senderFirstName = "", senderMiddleName = "", senderLastName = "",
					senderDOB = "", senderAddress = "", senderCity = "", senderCountry = "",senderPostalCode = "",
					senderMobileNo = "", senderNationality = "", senderAcctNumber = "", purposeOfPayment = "", 
					trnasactionRefNo = "",senderActURI = "", senderSwiftCode = "",ifscCode = "",routingNumber = "", 
					recvCurrencyCode = "", recvActURI = "",recvIsoCountryCode = "", senderIsoCountryCode = "", 
					actCode = "", mcbActBalStatus = "", mcbAvailBalanceAmount = "",senderMobileCountryCode = "", 
					statusTo = "", destinationServiceTag = "", govtIdURI = "";
			
			try
			{		
					
				ArrayList reqData = new ArrayList();
				RGUserController usrCntrl = new RGUserController();
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				
				Logger.log("GroupId:"+paymentRequestDTO.getGroupId()+" UserId:"+paymentRequestDTO.getUserId(), "MCB_Integrations.jsp", "MCB_Integrations", null, Logger.INFO);
				
				try
				{
					reqData  = usrCntrl.getSenderDetails(paymentRequestDTO.getGroupId(),"",paymentRequestDTO.getUserId());
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getSenderCIFDetails  ", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL, paymentRequestDTO.getGroupId());
				}
				
				Logger.log("reqData:"+reqData.size(), "MCB_Integrations.jsp", "MCB_Integrations", null, Logger.INFO);
				
				if(reqData != null && reqData.size() > 0)
				{
					String [] temp1	= (String [])reqData.get(0);
				
					//=====Recv Details=======
					recvAddress 			= (transDtlsArray[14] == null) ? ""  : transDtlsArray[14];
					recvCity 				= (transDtlsArray[69] == null) ? ""  : transDtlsArray[69];
					recvPostalCode 			= (transDtlsArray[70] == null) ? ""  : transDtlsArray[70];
					recvCountryCode			= (transDtlsArray[24] == null) ? ""  : transDtlsArray[24];//Recv Country Code
					recvCurrencyCode		= (transDtlsArray[25] == null) ? ""  : transDtlsArray[25];
					recvCountrySubdivision 	= (transDtlsArray[68] == null) ? ""  : transDtlsArray[68];
					recvBankName 			= (transDtlsArray[20] == null) ? ""  : transDtlsArray[20];
					recvAcctNumber 			= (transDtlsArray[18] == null) ? ""  : transDtlsArray[18];
					paymentAmount 			= (transDtlsArray[7] == null) ? ""  : transDtlsArray[7];//sendAmount
					paymentCurrency 		= (transDtlsArray[25] == null) ? ""  : transDtlsArray[25];//recvCurrency
					senderCurrencyCode 		= (transDtlsArray[6] == null) ? ""  : transDtlsArray[6];//sendCurrencyCode
					senderAcctNumber 		= (transDtlsArray[45] == null) ? ""  : transDtlsArray[45];//senderActNo
					purposeOfPayment 		= (transDtlsArray[90] == null) ? ""  : transDtlsArray[90];//purposeOfPayment
					trnasactionRefNo 		= (transDtlsArray[35] == null) ? ""  : transDtlsArray[35];
					senderSwiftCode			= (transDtlsArray[48] == null) ? ""  : transDtlsArray[48];
					recvFirstName			= (transDtlsArray[11] == null) ? ""  : transDtlsArray[11];
					recvLastName			= (transDtlsArray[13] == null) ? ""  : transDtlsArray[13];
					recvMobileNo			= (transDtlsArray[15] == null) ? ""  : transDtlsArray[15];
					ifscCode				= (transDtlsArray[73] == null) ? ""  : transDtlsArray[73];
					routingNumber			= (transDtlsArray[136] == null) ? ""  : transDtlsArray[136];	
					//routingNumber need to check
					//ifscCode need to check
					recvAcctNumber			= encDec.decryptD(recvAcctNumber);
					recvFirstName			= encDec.decryptD(recvFirstName);
					recvLastName			= encDec.decryptD(recvLastName);
					recvAddress				= encDec.decryptD(recvAddress);
					
					//=======Sender Details=======
					senderFirstName 		= (temp1[0] == null) ? ""  : temp1[0];
					senderMiddleName 		= (temp1[1] == null) ? ""  : temp1[1];
					senderLastName 			= (temp1[2] == null) ? ""  : temp1[2];
					senderDOB 				= (temp1[4] == null) ? ""  : temp1[4];
					senderAddress	 		= (temp1[8] == null) ? ""  : temp1[8];
					senderCity 				= (temp1[9] == null) ? ""  : temp1[9];
					senderCountry 			= (temp1[12] == null) ? ""  : temp1[12];//senderCountryCode
					senderPostalCode 		= (temp1[11] == null) ? ""  : temp1[11];
					//senderNationality 		= (temp1[12] == null) ? ""  : temp1[12];//senderCountryCode
					senderMobileNo 			= (temp1[7] == null) ? ""  : temp1[7];
					
					
					//get sender ISO Country Code
					com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
					ArrayList countryDtls = new ArrayList();
					try
					{
						countryDtls = countryCnt.getCountryDetails(senderCountry,paymentRequestDTO.getGroupId());
					}
					catch(Throwable t)
					{	
						Logger.log( "getCountryDetails()", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL, paymentRequestDTO.getGroupId());
					}
					if(countryDtls != null && countryDtls.size() > 0)
					{
						String [] temp	= (String [])countryDtls.get(0);
						senderMobileCountryCode		= temp[3];
						senderIsoCountryCode		= temp[2];						
					}
					
					//get Receiver ISO Country Code					
					
					try
					{
						countryDtls = countryCnt.getCountryDetails(recvCountryCode,paymentRequestDTO.getGroupId());
					}
					catch(Throwable t)
					{	
						Logger.log( "getCountryDetails()", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL, paymentRequestDTO.getGroupId());
					}
					if(countryDtls != null && countryDtls.size() > 0)
					{
						String [] temp	= (String [])countryDtls.get(0);
						recvMobileCountryCode	= temp[3];	
						recvIsoCountryCode		= temp[2];
					}
					if(senderMobileNo.contains("-"))
					{
						String senderPhone = senderMobileNo.replaceAll("[\\s\\-()]", "");
						senderActURI = "tel:+"+senderPhone;
					}
					else
					{
						senderActURI = "tel:+"+senderMobileCountryCode+senderMobileNo;
					}
					
					ArrayList recipientActList = new ArrayList();
					recipientActList.add(recvAcctNumber);
					recipientActList.add(recvCurrencyCode);
					recipientActList.add(senderSwiftCode);
					recipientActList.add(recvCountryCode);
					recipientActList.add(routingNumber);
					recipientActList.add(ifscCode);
					recipientActList.add(recvFirstName);
					recipientActList.add(recvLastName);
					recipientActList.add(recvMobileCountryCode);
					recipientActList.add(recvMobileNo);
					
					recvActURI = generateRecipientAccountURI(paymentRequestDTO.getGroupId(),paymentRequestDTO.getPaymentType(),paymentRequestDTO.getServiceType(), recipientActList);
					
					//Need to check values
					paymentList.add(paymentRequestDTO.getGroupId());//groupId //0
					paymentList.add(paymentRequestDTO.getUserId());//userId //1
					paymentList.add(paymentRequestDTO.getRgtn());//rgtn //2
					paymentList.add(paymentRequestDTO.getPaymentType());//paymentType //3
					paymentList.add(paymentRequestDTO.getServiceType());//serviceType //4
					paymentList.add(paymentRequestDTO.getOrganizationName());//organizationName //5
					paymentList.add(trnasactionRefNo);//transactionReference //6	
					paymentList.add(purposeOfPayment);//purposeOfPayment //7
					paymentList.add(senderActURI);//senderAccountURI //8
					paymentList.add(senderAcctNumber);//senderAcctNumber //9					
					paymentList.add(recvBankName);//receivingBankName //10
					paymentList.add(senderFirstName);//senderFirstName //11
					paymentList.add(senderMiddleName);//senderMiddleName //12
					paymentList.add(senderLastName);//senderLastName //13
					paymentList.add(senderDOB);//dateOfBirth //14
					paymentList.add(senderIsoCountryCode);//senderNationality  //15
					paymentList.add(senderAddress);//senderAddressLine1  //16
					paymentList.add(senderCity);//senderCity //17
					paymentList.add(senderCountry);//senderCountry  //18
					paymentList.add(senderPostalCode);//senderPostalCode  //19
					paymentList.add(recvActURI);//receiverAccountURI //20
					paymentList.add(recvAddress);//recvAddressLine1  //21
					paymentList.add(recvCity);//recvCity //22
					paymentList.add(recvCountrySubdivision);//recvCountrySubdivision //23
					paymentList.add(recvCountryCode);//recvCountry //24
					paymentList.add(recvPostalCode);//recvPostalCode //25
					paymentList.add(paymentAmount);//paymentAmount  //26
					paymentList.add(paymentCurrency);//paymentCurrency //27
					paymentList.add(paymentOrignCountry);//paymentOrignCountry //28					
					paymentList.add(senderCurrencyCode);//senderCurrencyCode //29
					paymentList.add(recvCurrencyCode);//recvCurrencyCode //30
					paymentList.add(recvIsoCountryCode);//recvIsoCountryCode //31					
					
					destinationServiceTag = generateDestinationServiceTag(paymentRequestDTO.getGroupId(),paymentRequestDTO.getPaymentType(),paymentRequestDTO.getServiceType(),recvIsoCountryCode);
					
					if(paymentRequestDTO.getGovtIdNumber() != null && !"".equals(paymentRequestDTO.getGovtIdNumber()) &&  paymentRequestDTO.getGovtIdIssueDate() != null && paymentRequestDTO.getGovtIdExpiryDate() != null &&  senderIsoCountryCode != null)
					{
						govtIdURI = generateGovtIdURI(paymentRequestDTO.getGroupId(),paymentRequestDTO.getPaymentType(),paymentRequestDTO.getServiceType(),recvCurrencyCode,paymentRequestDTO.getGovtIdNumber(), paymentRequestDTO.getGovtIdIssueDate(), paymentRequestDTO.getGovtIdExpiryDate(), senderIsoCountryCode);
					}
					paymentList.add(govtIdURI);//govtIdURI //32
					paymentList.add(destinationServiceTag);//destinationServiceTag //33
					paymentList.add(recvFirstName);//recvFirstName //34
					paymentList.add(recvLastName);//recvLastName //35
				}								
			}
			catch(Throwable t)
			{	
				Logger.log( "Error while calling MasterCard getUserTransactionDetails()  ", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL,paymentRequestDTO.getGroupId());
			}
		}
		
		return paymentList;
	}
	
	public String generateDestinationServiceTag(String groupId,String paymentType,String serviceType,String recvISOCountryCode)
	{
		String destServiceTag = "";
		Logger.log( "Calling generateDestinationServiceTag() Method:paymenType:"+paymentType+":seviceType:"+serviceType+":recvISOCountryCode:"+recvISOCountryCode, "MCB_Integrations.java","MCB_Integrations", null, Logger.INFO,groupId);		
		
		try 
		{
			if((paymentType.equals("P2P") && paymentType.equals("P2B")) && recvISOCountryCode.equalsIgnoreCase("BEL") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "SEP-BK";//Check for all Euro Countries
			}
			else if((paymentType.equals("P2P") && paymentType.equals("P2B")) && recvISOCountryCode.equalsIgnoreCase("CAN") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "CAN-BK";
			}
			else if((paymentType.equals("P2P") && paymentType.equals("P2B")) && recvISOCountryCode.equalsIgnoreCase("GBR") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "GBR-BK";//Check for all UK Countries
			}
			else if((paymentType.equals("P2P") && paymentType.equals("P2B")) && recvISOCountryCode.equalsIgnoreCase("USA") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "USA-BK";
			}
			else if((paymentType.equals("P2P") || paymentType.equals("P2B")) && recvISOCountryCode.equalsIgnoreCase("IND") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "IND-BK";
			}
			else if((paymentType.equals("P2P") || paymentType.equals("P2B")) && recvISOCountryCode.equalsIgnoreCase("PAK") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "PAK-BK";
			}
			else if((paymentType.equals("P2P") || paymentType.equals("P2B")) && recvISOCountryCode.equalsIgnoreCase("JPN") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "JPN-BK";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("PHL") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "PHL-BK";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("KEN") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "KEN-BK";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("BGD") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "BGD-BK";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("EGY") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "EGY-BK";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("AUS") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "AUS-BK";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("GHA") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "GHA-BK";
			}
			else if(paymentType.equals("P2P") ||  recvISOCountryCode.equalsIgnoreCase("IND") && serviceType.equalsIgnoreCase("EWALLET"))
			{
				return "IND-CA";				
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("PHL") && serviceType.equalsIgnoreCase("EWALLET"))
			{
				return "PHL-CA-TRAFAS";
			}
			else if(paymentType.equals("P2P") ||  recvISOCountryCode.equalsIgnoreCase("PAK") && serviceType.equalsIgnoreCase("EWALLET"))//EWALLET
			{
				return "PAK-CA-MEEZAN";
			}
			else if(paymentType.equals("P2P") ||  recvISOCountryCode.equalsIgnoreCase("BGD") && serviceType.equalsIgnoreCase("EWALLET"))
			{
				return "BGD-CA-DBBL";
			}
			else if(paymentType.equals("P2P") ||  recvISOCountryCode.equalsIgnoreCase("PAK") && serviceType.equalsIgnoreCase("TEL"))//Mobile Money Account
			{
				return "PAK-MW-MOBILI";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("PHL") && serviceType.equalsIgnoreCase("TEL"))//Mobile Money Account
			{
				return "PHL-MW-GLOBET";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("KEN") && serviceType.equalsIgnoreCase("TEL"))//Mobile Money Account
			{
				return "KEN-MW-EQUITY";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("GHA") && serviceType.equalsIgnoreCase("TEL"))//Mobile Money Account
			{
				return "GHA-MW-TRAFAS";
			}
			else if(paymentType.equals("P2P") || recvISOCountryCode.equalsIgnoreCase("CHN") && serviceType.equalsIgnoreCase("PAN"))
			{
				return "CHN-CD";
			}			
		} 
		catch(Throwable t)
		{	
			Logger.log( "Error while calling generateDestinationServiceTag()  ", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL,groupId);
		}
		return destServiceTag;
	}
	
	public String generateGovtIdURI(String groupId,String paymentType,String serviceType,String recvCurrencyCode, String govtIdNumber, String govtIdIssueDate, String govtIdExpDate, String senderISOCountryCode)
	{
		String govtIdURI = "";
		Logger.log( "Calling generateDestinationServiceTag() Method:paymenType:"+paymentType+":seviceType:"+serviceType+":recvCurrencyCode:"+recvCurrencyCode+":govtIdNumber:"+govtIdNumber+":govtIdIssueDate:"+govtIdIssueDate+":govtIdExpDate:"+govtIdExpDate+":senderISOCountryCode:"+senderISOCountryCode, "MCB_Integrations.java","MCB_Integrations", null, Logger.INFO,groupId);		
		
		try 
		{
			if((paymentType.equals("P2P") || paymentType.equals("P2B")) && (recvCurrencyCode.equalsIgnoreCase("EUR") || recvCurrencyCode.equalsIgnoreCase("BDT") || recvCurrencyCode.equalsIgnoreCase("CAD") || recvCurrencyCode.equalsIgnoreCase("USD")) && (serviceType.equalsIgnoreCase("BANKACCOUNT") || serviceType.equalsIgnoreCase("EWALLET")))
			{
				return "ppn:"+govtIdNumber+";expiration-date="+govtIdExpDate+";issue-date="+govtIdIssueDate+";country="+senderISOCountryCode;//"ppn:JE7228125;expiration-date=2025-05-12;issue-date=2020-01-15;country=CHN"
			}			
		}
		catch(Throwable t)
		{	
			Logger.log( "Error while calling generateGovtIdURI()  ", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL,groupId);
		}
		return govtIdURI;
	}
	
	public String generateRecipientAccountURI(String groupId, String paymentType, String serviceType, ArrayList recipientActList)
	{
		String recipientAccountURI = "";
		String recvAccountNo = (String)recipientActList.get(0) == null ? "" : (String)recipientActList.get(0);
		String recvCurrencyCode = (String)recipientActList.get(1) == null ? "" : (String)recipientActList.get(1);
		String swiftCode = (String)recipientActList.get(2) == null ? "" : (String)recipientActList.get(2);		
		String recvCountryCode = (String)recipientActList.get(3) == null ? "" : (String)recipientActList.get(3);
		String routingNumber = (String)recipientActList.get(4) == null ? "" : (String)recipientActList.get(4);
		String ifscCode = (String)recipientActList.get(5) == null ? "" : (String)recipientActList.get(5);
		String recvFirstName = (String)recipientActList.get(6) == null ? "" : (String)recipientActList.get(6);
		String recvLastName = (String)recipientActList.get(7) == null ? "" : (String)recipientActList.get(7);
		String recvMobileCountryCode = (String)recipientActList.get(8) == null ? "" : (String)recipientActList.get(8);
		String recvMobileNo = (String)recipientActList.get(9) == null ? "" : (String)recipientActList.get(9);
		
		
		try 
		{
			if((paymentType.equals("P2P") || paymentType.equals("P2B")) && recvCurrencyCode.equalsIgnoreCase("EUR") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "iban:BE"+recvAccountNo;//iban:BE88005453344141
			}
			else if((paymentType.equals("P2P") || paymentType.equals("P2B")) && (recvCurrencyCode.equalsIgnoreCase("CAD") || recvCurrencyCode.equalsIgnoreCase("JPY") || recvCurrencyCode.equalsIgnoreCase("PHP") || recvCurrencyCode.equalsIgnoreCase("KES") || recvCurrencyCode.equalsIgnoreCase("EGP") || recvCurrencyCode.equalsIgnoreCase("AUD") || recvCurrencyCode.equalsIgnoreCase("GHS")) && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "iban:"+recvAccountNo+";bic="+ swiftCode;//ban:6539353;bic=TDOMCATTTOR/ban:000500189561231;bic=BOTKJPJTHIR/ban:13560260497;bic=BNORPHMMXXX/ban:0000123456001;bic=EQBLKENAXXX/ban:00801044;bic=BNPAAU2SXXX/ban:4567890123456;bic=BAGHGHAC
			}
			else if((paymentType.equals("P2P") || paymentType.equals("P2B")) &&  recvCurrencyCode.equalsIgnoreCase("GBP") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "iban:"+recvCountryCode + recvAccountNo;//iban:GB33BUKB20201555555555 // Need to check
			}
			else if((paymentType.equals("P2P") || paymentType.equals("P2B")) &&  (recvCurrencyCode.equalsIgnoreCase("USD") || recvCurrencyCode.equalsIgnoreCase("BDT")) && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "ban:"+recvAccountNo + ";bic="+routingNumber;//ban:111111111;bic=021000089/ban:051010349294;bic=090274309
			}
			else if(paymentType.equals("P2P") &&  recvCurrencyCode.equalsIgnoreCase("INR") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "ban:"+recvAccountNo + ";bic="+ifscCode;//ban:201530030740;bic=HDFC0000020
			}
			else if(paymentType.equals("P2P") &&  recvCurrencyCode.equalsIgnoreCase("PKR") && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				return "ban:"+recvAccountNo + ";bic="+ifscCode;//iban:PK09ALFH0081001007155643 // Need to check
			}
			else if(paymentType.equals("P2P") &&  (recvCurrencyCode.equalsIgnoreCase("INR") || recvCurrencyCode.equalsIgnoreCase("PHP")) && serviceType.equalsIgnoreCase("EWALLET"))
			{
				return "ewallet:"+recvFirstName+"."+recvLastName+";sp=transpay";//ewallet:ram.singh;sp=transpay
			}
			else if(paymentType.equals("P2P") &&  recvCurrencyCode.equalsIgnoreCase("PKR") && serviceType.equalsIgnoreCase("EWALLET"))//EWALLET
			{
				return "ewallet:"+recvFirstName+"."+recvLastName+";sp=meezan";//ewallet:ram.singh;sp=transpay
			}
			else if(paymentType.equals("P2P") &&  recvCurrencyCode.equalsIgnoreCase("BDT") && serviceType.equalsIgnoreCase("EWALLET"))
			{
				return "ewallet:"+recvFirstName+"."+recvLastName+";sp=dbbl";//ewallet:ram.singh;sp=transpay
			}
			else if(paymentType.equals("P2P") &&  (recvCurrencyCode.equalsIgnoreCase("PKR") || recvCurrencyCode.equalsIgnoreCase("KES") || recvCurrencyCode.equalsIgnoreCase("PHP") || recvCurrencyCode.equalsIgnoreCase("GHS")) && serviceType.equalsIgnoreCase("TEL"))//Mobile Money Account
			{
				return "tel:+"+recvMobileCountryCode + recvMobileNo;//tel:+923012480010/ /tel:+923012480010 // Need to check
			}
			else if(paymentType.equals("P2P") && recvCurrencyCode.equalsIgnoreCase("CNY") && serviceType.equalsIgnoreCase("PAN"))
			{
				return "pan:62"+recvAccountNo;//pan:6208610000000003 Payment Card
			}
			
		} 
		catch(Throwable t)
		{	
			Logger.log( "Error while calling generateRecipientAccountURI()  ", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL,groupId);
		}
		return recipientAccountURI;
	}
	
	public String generateDynamicJsonRequest(List paymentList)
	{
		String paymentRequest = "";
		StringBuffer sb = new StringBuffer();
		
		String  groupId = "",paymentType = "",serviceType = "", transactionReference = "", localDateTime = "",
				paymentOfPurpose = "",senderAccountURI = "",
				senderAccountNo = "", recvAccountURI = "", recvAccountNo = "" ,senderFirstName = "", 
				senderMiddleName = "",senderLastName = "",senderDOB = "",nationality = "", 
				senderAddress = "",senderCity = "",senderCountry = "",senderPostalCode = "", senderCurrencyCode= "", 
				recvFirstName = "", recvMiddleName = "" ,recvLastName = "",recvAddress = "",recvCity = "", 
				recvCountrySubDivision = "",recvCountryCode = "",recvISOCountryCode = "", senderCurrency ="",recvPostalCode = "", 
				sendAmount = "",recvCurrecncy = "",govtIdURL = "",recvPhone = "", bankCode = "", 
				organizationName = "",paymentOrigionatorCountry = "", recvBankName = "", recvCurrencyCode = "", 
				govtIdNumber ="", govtIdIssueDate = "", govtIdURI = "", govtIdExpDate = "",
				senderISOCountryCode = "", recvIsoCountryCode = "", destinationServiceTag = "";
		
		localDateTime = RGUtil.getFomattedDate("MMddHHmmss", new Date());
		
		Logger.log( "paymentList.toString():"+paymentList.toString(), "MCB_Integrations.java","MCB_Integrations", null, Logger.INFO,groupId);
		
		groupId 				= paymentList.get(0) == null ? "" : (String)paymentList.get(0);
		paymentType 			= paymentList.get(3) == null ? "" : (String)paymentList.get(3);
		serviceType 			= paymentList.get(4) == null ? "" : (String)paymentList.get(4);
		transactionReference 	= paymentList.get(6) == null ? "" : (String)paymentList.get(6);
		paymentOfPurpose 		= paymentList.get(7) == null ? "" : (String)paymentList.get(7);
		senderAccountURI 		= paymentList.get(8) == null ? "" : (String)paymentList.get(8);
		recvBankName 			= paymentList.get(10) == null ? "" : (String)paymentList.get(10);
		senderFirstName 		= paymentList.get(11) == null ? "" : (String)paymentList.get(11);
		senderMiddleName 		= paymentList.get(12) == null ? "" : (String)paymentList.get(12);
		senderLastName 			= paymentList.get(13) == null ? "" : (String)paymentList.get(13);
		senderDOB 				= paymentList.get(14) == null ? "" : (String)paymentList.get(14);
		nationality 			= paymentList.get(15) == null ? "" : (String)paymentList.get(15);
		senderAddress 			= paymentList.get(16) == null ? "" : (String)paymentList.get(16);
		senderCity 				= paymentList.get(17) == null ? "" : (String)paymentList.get(17);
		senderCountry 			= paymentList.get(18) == null ? "" : (String)paymentList.get(18);
		senderPostalCode 		= paymentList.get(19) == null ? "" : (String)paymentList.get(19);
		recvAccountURI 			= paymentList.get(20) == null ? "" : (String)paymentList.get(20);
		organizationName 		= paymentList.get(5) == null ? "" : (String)paymentList.get(5);
		recvAddress 			= paymentList.get(21) == null ? "" : (String)paymentList.get(21);
		recvCity 				= paymentList.get(22) == null ? "" : (String)paymentList.get(22);
		recvCountrySubDivision 	= paymentList.get(23) == null ? "" : (String)paymentList.get(23);
		recvCountryCode 		= paymentList.get(24) == null ? "" : (String)paymentList.get(24);
		recvPostalCode 			= paymentList.get(25) == null ? "" : (String)paymentList.get(25);
		sendAmount 				= paymentList.get(26) == null ? "" : (String)paymentList.get(26);
		recvCurrecncy 			= paymentList.get(27) == null ? "" : (String)paymentList.get(27);
		paymentOrigionatorCountry = paymentList.get(28) == null ? "" : (String)paymentList.get(28);
		senderCurrencyCode		= paymentList.get(29) == null ? "" : (String)paymentList.get(29);
		recvCurrencyCode		= paymentList.get(30) == null ? "" : (String)paymentList.get(30);
		senderISOCountryCode	= paymentList.get(15) == null ? "" : (String)paymentList.get(15);
		recvISOCountryCode		= paymentList.get(31) == null ? "" : (String)paymentList.get(31);		
		govtIdURI 				= paymentList.get(32) == null ? "" : (String)paymentList.get(32);		
		destinationServiceTag 	= paymentList.get(33) == null ? "" : (String)paymentList.get(33);
		recvFirstName		 	= paymentList.get(34) == null ? "" : (String)paymentList.get(34);
		recvLastName		 	= paymentList.get(35) == null ? "" : (String)paymentList.get(35);
		
		try {
			sb.append(" {\"paymentrequest\": { ");
			
			sb.append(" \"transaction_reference\": \""+transactionReference+"\",\"local_date_time\":\""+localDateTime+"\",\"purpose_of_payment\": \""+paymentOfPurpose+"\",\"sender_account_uri\": \""+senderAccountURI+"\",");
			
			//adding Recev Bank Name
			if((paymentType.equals("P2P") || paymentType.equals("P2B")) && (recvISOCountryCode.equals("USA") || recvISOCountryCode.equals("CAN")) && serviceType.equalsIgnoreCase("BANKACCOUNT"))
			{
				sb.append("\"receiving_bank_name\": \""+recvBankName+"\", ");
			}
			
			sb.append(" \"sender\": { ");
			
			if(!paymentType.equals("B2B"))
			{
				sb.append(" \"first_name\": \""+senderFirstName+"\",");
			}			
			//Adding recv Middle Name
			if(paymentType.equals("P2P") && recvISOCountryCode.equals("USA"))
			{
				sb.append("\"middle_name\": \""+senderMiddleName+"\" ,");
			}
			
			if(paymentType.equals("B2B") && recvISOCountryCode.equals("BEL") && serviceType.equals("BANKACCOUNT"))
			{
				sb.append("\"organization_name\": \""+organizationName+"\",");
			}
			else
			{
				sb.append("\"last_name\": \""+senderLastName+"\",\"date_of_birth\": \""+senderDOB+"\",\"nationality\": \""+nationality+"\"");
			}
			
			//Adding Govt Id URI
			if((paymentType.equals("P2P") && ( recvISOCountryCode.equals("BGD")) && serviceType.equals("EWALLET") ) || (paymentType.equals("P2B") && ( recvISOCountryCode.equals("BEL") ||  recvISOCountryCode.equals("CAN")) && serviceType.equals("BANKACCOUNT")))
			{
				sb.append("\"government_id_uri\":\""+govtIdURI+"\" ");
			}
			sb.append(",\"address\": {\"line1\": \""+senderAddress+"\",\"city\": \""+senderCity+"\",\"country\": \""+senderISOCountryCode+"\",\"postal_code\": \""+senderPostalCode+"\" }");
			
			sb.append("},");//sender Bracket Close
			
			sb.append("\"recipient_account_uri\": \""+recvAccountURI+"\",");
			
			sb.append("\"recipient\": {");
			
			if(paymentType.equals("P2P") || paymentType.equals("B2P"))
			{
				sb.append("\"first_name\":\""+recvFirstName+"\",\"last_name\": \""+recvLastName+"\",");
			}
			else if(paymentType.equals("P2B") || paymentType.equals("B2B"))
			{
				sb.append("\"organization_name\": \""+organizationName+"\",");
			}
			
			//Adding recv Phone
			if(paymentType.equals("P2P") && (recvISOCountryCode.equals("IND") || recvISOCountryCode.equals("BGD") || recvISOCountryCode.equals("PHL")) && serviceType.equals("EWALLET"))
			{
				sb.append( "\"phone\":\"+"+recvPhone+"\", ");
			}
			else if(paymentType.equals("B2P") && (recvISOCountryCode.equals("BEL") || recvISOCountryCode.equals("CAN") || recvISOCountryCode.equals("GBP")) && serviceType.equals("BANKACCOUNT"))
			{
				sb.append("\"phone\":\"+"+recvPhone+"\", ");
			}
			else if(paymentType.equals("P2B") && (recvISOCountryCode.equals("BEL") || recvISOCountryCode.equals("CAD") || recvISOCountryCode.equals("GBR")) && serviceType.equals("BANKACCOUNT"))
			{
				sb.append("\"phone\":\"+"+recvPhone+"\", ");
			}
			
			sb.append("\"address\": { ");// Address Tag start
			
			sb.append("\"line1\": \""+recvAddress+"\",\"city\":\""+recvCity+"\",\"country_subdivision\": \""+recvCountrySubDivision+"\",\"country\": \""+recvISOCountryCode+"\",\"postal_code\":\""+recvPostalCode+"\" ");
			
			sb.append("}");//Address Tag Close
			sb.append("},");//sender Tag Close
			
			sb.append("\"payment_amount\": {");
			
			sb.append("\"amount\": \""+sendAmount+"\",\"currency\":\""+recvCurrecncy+"\" ");
			
			sb.append("},");
			
			//Adding Bank Code
			if((paymentType.equals("P2B") && recvISOCountryCode.equals("CAN")) || (paymentType.equals("P2P") && recvCountryCode.equals("CAN") || recvCountryCode.equals("AUS") || recvCountryCode.equals("GHA")))
			{
				sb.append("\"bank_code\": \""+bankCode+"\", ");//Pending
			}
			
			sb.append("\"payment_origination_country\": \"ARE\",\"payment_type\": \""+paymentType+"\",");
			
			sb.append("\"fx_type\": {");
			
			sb.append("\"reverse\": { \"sender_currency\": \"USD\"} ");
			sb.append("},");//FX Type Close
			
			sb.append("\"additional_data\": {");
			
			sb.append("\"data_field\": [ ");
			
			sb.append("{\"name\": \"701\",\"value\": \""+recvISOCountryCode+"\" },");			
			
			if(paymentType.equals("P2P") && (recvISOCountryCode.equals("USA")) && serviceType.equals("EWALLET"))
			{
				sb.append(" {\"name\": \"630\", \"value\": \"Savings\"}, ");
			}
			else
			{
				sb.append("{\"name\": \"1200\", \"value\": \""+destinationServiceTag+"\"} ");
			}
						
			sb.append("]");//data_field tag close
			sb.append(" }");//additional_data tag close
			sb.append(" } }");//payment Request Tag Close
			
			paymentRequest = sb.toString();
		} 
		catch(Throwable t)
		{	
			Logger.log( "Error while calling generateDynamicJsonRequest()  ", "MCB_Integrations.java","MCB_Integrations", t, Logger.CRITICAL,(String)paymentList.get(0));
		}
		
		return paymentRequest;
	}
	
	public HashMap<String, String> IbanAccountValidationApi(List QuoteList)
	{
		
		String apiName = "MCB_IBAN_ACCOUNT_VALIDATION";
		String responseCode = "";
		
		String groupId       =  QuoteList.get(0)  == null ? "" :(String)QuoteList.get(0);
	    String userId        = QuoteList.get(1)  == null ? "" : (String)QuoteList.get(1);
		String accountType   =  QuoteList.get(2)  == null ? "" :(String)QuoteList.get(2);
	    String accountValue  = QuoteList.get(3)  == null ? "" : (String)QuoteList.get(3);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "";
		
		String res = "",respAccValue="",respAccType="",account="",respStatus="",accountMatch = "",respMsg="",respAccounts="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add(accountType); //account type //0
			reqValueList.add(accountValue); //account value //1
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","IbanAccountValidationApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest 3
			QuoteData.add(accountType);                         //accountType // 4
			QuoteData.add(accountValue);                        //accountValue //5
			QuoteData.add(api.getReqMethod());                  //reqMethod 6
			QuoteData.add(api.getApiUrl());                      //apiUrl   7
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBIbanAccountValidation(QuoteData);//insertCardRatePushAPI
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBIbanAccountValidation", "MCB_Integrations.java", "IbanAccountValidationApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBIbanAccountValidation insertResult: " + insertResult , "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{"
					      + " \"Content-Type\": \"application/json\","
					      + " \"User-Agent\": \"Avenues ORP/1.0.0\","
					      + " \"x-encrypted\": \"true\","
					      + " \"Accept\": \"application/json\""
					      + "}";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,groupId);	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        responseCode     	= (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        
				        if (tempRespMap.containsKey("Status")) 
						{
							respStatus     	= (String)tempRespMap.get("Status") == null ? "" : (String)tempRespMap.get("Status");
						}
						else if (tempRespMap.containsKey("status")) 
						{
							respStatus		= (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						}
				        
				        
				        if("200".equals(responseCode))
				        {
				        	apiStatus = "S";
				        	respMsg = (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message");
				        	accountMatch = (String)tempRespMap.get("accountMatch") == null ? "" : (String)tempRespMap.get("accountMatch");
				        	
				        	if(null != accountMatch && !"".equals(accountMatch))
				        	{
				        		    reqData = new ArrayList();
						            reqData.add(accountMatch);

						            tempRespMap = trjsonp.readJSONRequestData(reqData);
						            
						            respAccounts = (String)tempRespMap.get("accounts") == null ? "" : (String)tempRespMap.get("accounts");

						            if(null != respAccounts && !"".equals(respAccounts))
						           	{
						           	    reqData = new ArrayList();
							            reqData.add(respAccounts);

							            tempRespMap = trjsonp.readJSONRequestData(reqData);
							            
							            account = (String)tempRespMap.get("account") == null ? "" : (String)tempRespMap.get("account");
							            
                                         if (account != null && !"".equalsIgnoreCase(account)) 
                                         {
                                             JSONArray accArray = new JSONArray(account);
                                                 
										       JSONObject accObj = accArray.getJSONObject(0);

                                                 ArrayList<String> parseList = new ArrayList();
                                                 parseList.add(accObj.toString());
		                                
                                                 Map<String, String> parsedMap = trjsonp.readJSONRequestData(parseList);
		                                
                                                 String accType  = parsedMap.get("type")  == null ? "" : parsedMap.get("type");
                                                 String accValue = parsedMap.get("value") == null ? "" : parsedMap.get("value");
		                                
                                                 // Store dynamically ? respAccType1, respAccValue1, respAccType2...
                                                 map.put("respAccType", accType);
                                                 map.put("respAccValue", accValue);
			                             		 map.put("respMsg", respMsg);
                                             
                                         }
                                         else 
                                         {
                                             map.put("respMsg", "account array is null");
                                         }
						           	}
						            else
						            {
						            	 map.put("respMsg", "respAccounts is null after parsing accountMatch");
						            }
				        	}
				        	 else
					            {
					            	 map.put("respMsg", "accountMatch is null");
					            }
				        }
				        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				        
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				      
						
						int updateResult = -1;
						
						try
						{
							updateResult = integContrl.updateMCBIbanAccountValidation(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", "IbanAccountValidationApi", t, Logger.CRITICAL, (String)QuoteList.get(0));
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,(String)QuoteList.get(0));
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "IbanAccountValidationApi", t, Logger.CRITICAL, (String)QuoteList.get(0));
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,(String)QuoteList.get(0));
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "IbanAccountValidationApi", null, Logger.INFO,(String)QuoteList.get(0));
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("status", respStatus);
		
		return map;
	}
	
	public HashMap<String, String> CancelPaymentByPaymentId(List paymentList)
	{
	    String apiName = "MCB_CANCEL_PAYMENT";
	    String groupId =  paymentList.get(0)  == null ? "" : (String)paymentList.get(0);
	    String userId  =   paymentList.get(1)  == null ? "" : (String)paymentList.get(1);
	    String paymentId=  paymentList.get(2)  == null ? "" : (String)paymentList.get(2);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
        String readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "",status="",apiStatus = "",response="";
		
		String res = "",respAccValue="",respAccType="",account="",respStatus="",accountMatch = "",respMsg="",respAccounts="";
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add(paymentId); //paymentId 
			
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
	
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","CancelPaymentByPaymentId", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,api.getGroupId());
			}
			
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Cancel Request:" + api.getApiUrl()+":For GroupId:"+groupId, "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList paymentData = new ArrayList();
			
			paymentData.add(groupId);                 //groupId //0
			paymentData.add(userId);                 //userId //1
			paymentData.add(apiName);               //apiName //2			
			paymentData.add(api.getRequestBody());  //apiRequest 3
			paymentData.add(paymentId);            //Sender account Id //4
			paymentData.add(api.getReqMethod());   //reqMethod 5
			paymentData.add(api.getApiUrl());      //apiUrl   6
			
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBCancelPayment(paymentData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBCancelPayment() method", "MCB_Integrations.java", "CancelPaymentByPaymentId", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBCancelPayment insertResult: " + insertResult , "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if (null != res && !"".equals(res)) 
				{
                   com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
				    Map tempRespMap = new HashMap();
				    Map tempErrorsRespMap = new HashMap();
				    Map tempErrorRespMap = new HashMap();
				    Map tempBodyDataRespMap = new HashMap();
				    
				    try 
				    {
				        ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);

				        response = tempRespMap.get("cancelpayment") == null ? "" : (String) tempRespMap.get("cancelpayment");

				        if (response != null && !"".equals(response)) 
				        {
				            apiStatus = "S";

				            reqData = new ArrayList();
				            reqData.add(response);

				            tempRespMap = trjsonp.readJSONRequestData(reqData);

				            status = tempRespMap.get("status") == null ? "" : (String) tempRespMap.get("status");
				            
				            map.put("status", status);
				        }
                        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				        }

			        	// update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				      
						
						int updateResult = -1;
						
						try
						{
							updateResult = integContrl.updateMCBCancelPayment(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBCancelPayment", "API_Integrations.java", "CancelPaymentByPaymentId", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "CancelPaymentByPaymentId", t, Logger.CRITICAL, groupId);
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "CancelPaymentByPaymentId", null, Logger.INFO,groupId);
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "MCB_Integrations.java", "MCB_Integrations", null, Logger.INFO,groupId);
		}
		
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		
		
		return map;
	}
	
	public HashMap<String, String>  EndPointGuideApi(List QuoteList)
	{
		String apiName = "MCB_ENDPOINT_GUIDE_API";
		
		String groupId       =  QuoteList.get(0)  == null ? "" :(String)QuoteList.get(0);
	    String userId        = QuoteList.get(1)  == null ? "" : (String)QuoteList.get(1);
		String paymentType   =  QuoteList.get(2)  == null ? "" :(String)QuoteList.get(2);
	    String recvCountry   = QuoteList.get(3)  == null ? "" : (String)QuoteList.get(3);
	    String recvCurrency  = QuoteList.get(4)  == null ? "" : (String)QuoteList.get(4);
	    String recvInstrument = QuoteList.get(5)  == null ? "" : (String)QuoteList.get(5);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "";
		
		String res = "",respPaymentType="",respDestCountry="",respDestCurrency="",respStatus="",accountMatch = "",respMsg="",respDestPayInst="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add(paymentType); //paymentType //0
			reqValueList.add(recvCountry); //recvCountry //1
			reqValueList.add(recvCurrency); //recvCurrency//2
			reqValueList.add(recvInstrument); //recvInstrument//3
			
			
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","EndPointGuideApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "EndPointGuideApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                   //groupId //0
			QuoteData.add(userId);                    //userId //1
			QuoteData.add(apiName);                   //apiName //2			
			QuoteData.add(api.getRequestBody());      //apiRequest 3
			QuoteData.add(paymentType);               //paymentType //4
			QuoteData.add(recvCountry);               //recvCountry //5
			QuoteData.add(recvCurrency);              //recvCurrency //6
			QuoteData.add(recvInstrument);             //recvInstrument //7
			QuoteData.add(api.getReqMethod());         //reqMethod 8
			QuoteData.add(api.getApiUrl());            //apiUrl   9
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBEndPointGuide(QuoteData);//insertMCBEndPointGuide
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBEndPointGuide", "MCB_Integrations.java", "EndPointGuideApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBEndPointGuide insertResult: " + insertResult , "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{"
					      + " \"Content-Type\": \"application/json\","
						    + " \"Partner-Ref-Id\": \"ARE_FABLE112yhc\","
					      + " \"User-Agent\": \"Avenues ORP/1.0.0\","
					      + " \"x-encrypted\": \"true\"," 
					      + " \"Accept\": \"application/json\""
					      + "}";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "EndPointGuideApi", null, Logger.INFO,groupId);	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        if(tempRespMap.containsKey("paymentType"))
				        {
				        	  apiStatus="S";
				        	  respPaymentType = tempRespMap.get("paymentType") == null ? "" : (String) tempRespMap.get("paymentType");
				        	  respDestCountry = tempRespMap.get("destinationCountry") == null ? "" : (String) tempRespMap.get("destinationCountry");
				        	  respDestCurrency = tempRespMap.get("destinationCurrency") == null ? "" : (String) tempRespMap.get("destinationCurrency");
				        	  respDestPayInst = tempRespMap.get("destinationPaymentInstrument") == null ? "" : (String) tempRespMap.get("destinationPaymentInstrument");
				        	  
					        map.put("respAccType", respPaymentType);
					        map.put("respAccValue", respDestCountry);
				        }
				        else
				        {
				        
				        String body = tempRespMap.get("body") == null ? "" : String.valueOf(tempRespMap.get("body"));

				        reqData = new ArrayList();
				        reqData.add(body);
				        tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);

				        String errorsStr = tempBodyDataRespMap.get("Errors") == null ? "" : String.valueOf(tempBodyDataRespMap.get("Errors"));

				        reqData = new ArrayList();
				        reqData.add(errorsStr);
				        tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);

				        String errorArrayStr = tempErrorsRespMap.get("Error") == null ? "" : String.valueOf(tempErrorsRespMap.get("Error"));

				        JSONArray errArray = new JSONArray(errorArrayStr);

				        JSONObject firstErrObj = errArray.getJSONObject(0);

				        ArrayList<String> firstParseList = new ArrayList();
				        firstParseList.add(firstErrObj.toString());

				        Map<String, String> firstErrMap = trjsonp.readJSONRequestData(firstParseList);

				        reasonCode  = firstErrMap.get("ReasonCode")   == null ? "" : String.valueOf(firstErrMap.get("ReasonCode"));
				        source      = firstErrMap.get("Source")       == null ? "" : String.valueOf(firstErrMap.get("Source"));
				        reasonDesc  = firstErrMap.get("Description")  == null ? "" : String.valueOf(firstErrMap.get("Description"));

				        apiStatus = "F";

				        map.put("reasonCode", reasonCode);
				        map.put("source", source);
				        map.put("reasonDesc", reasonDesc);
				        
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				      
						
						int updateResult = -1;
						
						try
						{
							updateResult = integContrl.updateMCBEndPointGuide(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBEndPointGuide", "API_Integrations.java", "EndPointGuideApi", t, Logger.CRITICAL, (String)QuoteList.get(0));
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "EndPointGuideApi", null, Logger.INFO,(String)QuoteList.get(0));
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "EndPointGuideApi", t, Logger.CRITICAL, (String)QuoteList.get(0));
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "EndPointGuideApi", null, Logger.INFO,(String)QuoteList.get(0));
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "EndPointGuideApi", null, Logger.INFO,(String)QuoteList.get(0));
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		
		return map;
	}
	
	public HashMap<String, String> IbanGenerationApi(List QuoteList)
	{
		String apiName = "MCB_IBAN_GENERATION";
		
		String groupId          =  QuoteList.get(0)  == null ? "" :(String)QuoteList.get(0);
	    String userId           = QuoteList.get(1)  == null ? "" : (String)QuoteList.get(1);
		String accountUriType   =  QuoteList.get(2)  == null ? "" :(String)QuoteList.get(2);
	    String accountUriValue  = QuoteList.get(3)  == null ? "" : (String)QuoteList.get(3);
	    String country          = QuoteList.get(4)  == null ? "" : (String)QuoteList.get(4);
	    String branchCode       = QuoteList.get(5)  == null ? "" : (String)QuoteList.get(5);
	    String accountNo        = QuoteList.get(6)  == null ? "" : (String)QuoteList.get(6);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "",responseCode="";
		
		String res = "",respAccValue="",respAccType="",account="",respStatus="",accountMatch = "",respMsg="",respAccounts="", ibanDetails="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add(accountUriType); 	//accountUri type //0
			reqValueList.add(accountUriValue); 	//accountUri value //1
			reqValueList.add(country); 			//country //2
			reqValueList.add(branchCode); 		//branchCode //3
			reqValueList.add(accountNo); 		//accountNo //4
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","IbanGenerationApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "IbanGenerationApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest 3
			QuoteData.add("P");                                 //status //4
			QuoteData.add(accountUriType);                      //accountUriType //5 
			QuoteData.add(accountUriValue);                     //accountUriValue //6
			QuoteData.add(country);                        		//country //7
			QuoteData.add(branchCode);                        	//branchCode //8
			QuoteData.add(accountNo);                        	//accountNo //9
			QuoteData.add(api.getReqMethod());                  //reqMethod //10
			QuoteData.add(api.getApiUrl());                     //apiUrl   //11
			
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertMCBIbanGeneration(QuoteData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBIbanGeneration", "MCB_Integrations.java", "IbanGenerationApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBIbanGeneration insertResult: " + insertResult , "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "IbanGenerationApi", null, Logger.INFO,groupId);	
				
				
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempBodyDataRespMaps = new HashMap();
					Map tempBodyDataResMaps = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        responseCode = tempRespMap.get("code") == null ? "" : String.valueOf(tempRespMap.get("code"));
                        if ("200".equals(responseCode))
                        {
                           apiStatus = "S";
                           ibanDetails = tempRespMap.get("ibanDetails") == null ? "" : String.valueOf(tempRespMap.get("ibanDetails"));

                           if (ibanDetails != null && !"".equals(ibanDetails)) 
                           {
                             reqData = new ArrayList();
                             reqData.add(ibanDetails);
                             tempRespMap = trjsonp.readJSONRequestData(reqData);

                             respAccounts = tempRespMap.get("accounts") == null ? "" : String.valueOf(tempRespMap.get("accounts"));

                              if (respAccounts != null && !"".equals(respAccounts)) 
                              {
                                reqData = new ArrayList();
                                reqData.add(respAccounts);
                                tempRespMap = trjsonp.readJSONRequestData(reqData);

                                account = tempRespMap.get("account") == null ? "" : String.valueOf(tempRespMap.get("account"));

                              if (account != null && !"".equalsIgnoreCase(account) && !"null".equalsIgnoreCase(account)) 
                              {
                                        JSONArray accArray = new JSONArray(account);

                                        JSONObject accObj = accArray.getJSONObject(0);

                                        ArrayList<String> parseList = new ArrayList();
                                        parseList.add(accObj.toString());

                                        Map<String, String> parsedMap = trjsonp.readJSONRequestData(parseList);

                                        String accType  = parsedMap.get("type")  == null ? "" : parsedMap.get("type");
                                        String accValue = parsedMap.get("value") == null ? "" : parsedMap.get("value");

                                          // Store dynamically ? respAccType1, respAccValue1, respAccType2...
                                       map.put("respAccType", accType);
                                       map.put("respAccValue", accValue);
                                 
                              }
                              else 
                              {
                                map.put("respMsg", "account array is null");
                              }
                            }
                            else 
                            {
                               map.put("respMsg", "respAccounts is null after parsing ibanDetails");
                           }
                         }
                         else 
                        {
                                map.put("respMsg", "ibanDetails is null");
                        }
                     }
                        else
				        {
				        	
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				            
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				        
						
						int updateResult = -1;
						
						try
						{
							updateResult = intgCntrl.updateMCBIbanGeneration(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", "IbanGenerationApi", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "IbanGenerationApi", null, Logger.INFO, groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "IbanGenerationApi", t, Logger.CRITICAL, groupId);
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "IbanGenerationApi", null, Logger.INFO,groupId);
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "IbanGenerationApi", null, Logger.INFO, groupId);
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("responseCode", responseCode);
		
		return map;
	}
	
	public HashMap<String, String> AccountStatusVerifyApi(List QuoteList)
	{
		
		String apiName = "MCB_ACCOUNT_STATUS_VERIFY";
		String resRequestId = "", resMsg = "";
		
		String groupId          = QuoteList.get(0)   == null ? "" :(String)QuoteList.get(0);
	    String userId           = QuoteList.get(1)   == null ? "" : (String)QuoteList.get(1);
	    String requestType      = QuoteList.get(2)   == null ? "" : (String)QuoteList.get(2);
		String accountUriType   = QuoteList.get(3)   == null ? "" :(String)QuoteList.get(3);
	    String accountUriValue  = QuoteList.get(4)   == null ? "" : (String)QuoteList.get(4);
	    String firstName        = QuoteList.get(5)   == null ? "" : (String)QuoteList.get(5);
	    String middleName       = QuoteList.get(6)   == null ? "" : (String)QuoteList.get(6);
	    String lastName         = QuoteList.get(7)   == null ? "" : (String)QuoteList.get(7);
	    String bicUriType       = QuoteList.get(8)   == null ? "" :(String)QuoteList.get(8);
	    String bicUriValue      = QuoteList.get(9)   == null ? "" : (String)QuoteList.get(9);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "",resRequestType="",resBicDetails="",resBicValue="",resBicType="", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "",responseCode="";
		
		String res = "",respAccValue="",respAccType="",resAccountDetails="",respStatus="",accountMatch = "",respMsg="",respAccounts="", ibanDetails="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		    
			reqValueList.add(requestType); 		//requestType //0
			reqValueList.add(accountUriType); 	//accountUri type //1
			reqValueList.add(accountUriValue); 	//accountUri value //2
			reqValueList.add(firstName); 		//firstName //3
			reqValueList.add(middleName); 		//middleName //4
			reqValueList.add(lastName); 		//lastName //5
			reqValueList.add(bicUriValue); 		//bicUriValue //6
			reqValueList.add(bicUriType); 		//bicUriType //7
		
			
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","AccountStatusVerifyApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest //3
			QuoteData.add("P");                                 //status //4
			QuoteData.add(requestType);                          //requestType //5 
			QuoteData.add(accountUriType);                      //accountUriType //6
			QuoteData.add(accountUriValue);                     //accountUriValue //7
			QuoteData.add(firstName + ""+ middleName +""+lastName);   //firstName //8		
			QuoteData.add(bicUriValue);                        	//bicUriValue //9
			QuoteData.add(bicUriType);                        	//bicUriType //10
			QuoteData.add(api.getReqMethod());                  //reqMethod //11
			QuoteData.add(api.getApiUrl());                     //apiUrl   //12
			
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertMCBAccountStatusVerify(QuoteData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBAccountStatusVerify", "MCB_Integrations.java", "AccountStatusVerifyApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBAccountStatusVerify insertResult: " + insertResult , "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{"
					      + " \"Content-Type\": \"application/json\","
					      + " \"User-Agent\": \"Avenues ORP/1.0.0\","
					      + " \"x-encrypted\": \"true\","
					      + " \"Accept\": \"application/json\""
					      + "}";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,groupId);	
				
				
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
                        responseCode = tempRespMap.get("code") == null ? "" : String.valueOf(tempRespMap.get("code"));
						  
                        if (tempRespMap.containsKey("Status")) 
  						{
  							respStatus     	= (String)tempRespMap.get("Status") == null ? "" : (String)tempRespMap.get("Status");
  						}
  						else if (tempRespMap.containsKey("status")) 
  						{
  							respStatus		= (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
  						}                          
  						
  						if ("200".equals(responseCode))
                        {
                               apiStatus = "S";
                               resRequestId      = tempRespMap.get("refId") == null ? "" : String.valueOf(tempRespMap.get("refId"));
                               resMsg            = tempRespMap.get("message") == null ? "" : String.valueOf(tempRespMap.get("message"));
  							 
  							   map.put("requestId", resRequestId);
  				               map.put("respMsg", resMsg);
                        }
                        else
				        {
				        	
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				            
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				        
						
						int updateResult = -1;
						
						try
						{
							updateResult = intgCntrl.updateMCBAccountStatusVerify(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAccountStatusVerify", "API_Integrations.java", "AccountStatusVerifyApi", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO, groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "AccountStatusVerifyApi", t, Logger.CRITICAL, groupId);
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO,groupId);
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "AccountStatusVerifyApi", null, Logger.INFO, groupId);
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("responseCode", responseCode);
		map.put("status", respStatus);
		
		return map;
	}
	
		public HashMap<String, String> CardEligibilityApi(List QuoteList)
	    {
		
		String apiName = "MCB_Card_Eligibility";
		
		String groupId       =  QuoteList.get(0)  == null ? "" :(String)QuoteList.get(0);
	    String userId        = QuoteList.get(1)  == null ? "" : (String)QuoteList.get(1);
	    String requestType        = QuoteList.get(2)  == null ? "" : (String)QuoteList.get(2);
	    String accountUriType   =  QuoteList.get(3)  == null ? "" :(String)QuoteList.get(3);
	    String accountUriValue  = QuoteList.get(4)  == null ? "" : (String)QuoteList.get(4);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "";
		
		String res = "",respAccValue="",respAccType="",account="",respStatus="",accountMatch = "",respMsg="",respAccounts="", refId="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add(requestType); //requestType //0
			reqValueList.add(accountUriType); //accountUri Type //1
			reqValueList.add(accountUriValue); //accountUri Value //2
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","CardEligibilityApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "CardEligibilityApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest 3
			QuoteData.add("P");                                 	//status //4
			QuoteData.add(requestType);                         //requestType //5
			QuoteData.add(accountUriType);                      //accountUriType //6 
			QuoteData.add(accountUriValue);                     //accountUriValue //7
			QuoteData.add(api.getReqMethod());                  //reqMethod 8
			QuoteData.add(api.getApiUrl());                     //apiUrl   9
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBCardEligibility(QuoteData);//insertCardRatePushAPI
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBCardEligibility", "MCB_Integrations.java", "CardEligibilityApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBCardEligibility insertResult: " + insertResult , "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,groupId);	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        
				        if (tempRespMap.containsKey("Status")) 
						{
							respStatus     	= (String)tempRespMap.get("Status") == null ? "" : (String)tempRespMap.get("Status");
						}
						else if (tempRespMap.containsKey("status")) 
						{
							respStatus		= (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						}
				        
				        Logger.log("Response respStatus: " + respStatus , "MCB_Integrations.java", "CardEligibilityApi", null, Logger.INFO,groupId);
				        
				        if("SUCCESS".equalsIgnoreCase(respStatus))
				        {
				        	apiStatus = "S";
				        	refId = (String)tempRespMap.get("refId") == null ? "" : (String)tempRespMap.get("refId");
				        	respMsg = (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message");
				        	accountMatch = (String)tempRespMap.get("accountMatch") == null ? "" : (String)tempRespMap.get("accountMatch");
				        	
				        	if(null != accountMatch && !"".equals(accountMatch))
				        	{
				        		    reqData = new ArrayList();
						            reqData.add(accountMatch);

						            tempRespMap = trjsonp.readJSONRequestData(reqData);
						            
						            respAccounts = (String)tempRespMap.get("accounts") == null ? "" : (String)tempRespMap.get("accounts");
						           	
						            if(null != respAccounts && !"".equals(respAccounts))
						           	{
						           	    reqData = new ArrayList();
							            reqData.add(respAccounts);

							            tempRespMap = trjsonp.readJSONRequestData(reqData);
							            
							            account = (String)tempRespMap.get("account") == null ? "" : (String)tempRespMap.get("account");
							            
							            if (account != null && !"".equals(account)) 
					                    {
					                        JSONArray accArray = new JSONArray(account);

					                            JSONObject accObj = accArray.getJSONObject(0);

					                            ArrayList<String> parseList = new ArrayList();
					                            parseList.add(accObj.toString());

					                            Map<String, String> parsedAccMap = trjsonp.readJSONRequestData(parseList);

					                            String accType  = parsedAccMap.get("type")  == null ? "" : parsedAccMap.get("type");
					                            String accValue = parsedAccMap.get("value") == null ? "" : parsedAccMap.get("value");

					                            map.put("respAccType", accType);
					                            map.put("respAccValue", accValue);
					                        
					                    }
							            else
							            {
							            	 map.put("respMsg", "Account array is null after parsing respAccounts");
							            }
						           	}
						            else
						            {
						            	 map.put("respMsg", "respAccounts is null after parsing accountMatch");
						            }
				        	}
				        	 else
					            {
					            	 map.put("respMsg", "accountMatch is null");
					            }
					        map.put("respAccType", respAccType);
					        map.put("respAccValue", respAccValue);
					        map.put("respMsg", respMsg);
					        map.put("refId", refId);
				        }
				        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				        
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				      
						
						int updateResult = -1;
						
						try
						{
							updateResult = integContrl.updateMCBCardEligibility(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", "CardEligibilityApi", t, Logger.CRITICAL, (String)QuoteList.get(0));
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "CardEligibilityApi", null, Logger.INFO,(String)QuoteList.get(0));
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "CardEligibilityApi", t, Logger.CRITICAL, (String)QuoteList.get(0));
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "CardEligibilityApi", null, Logger.INFO,(String)QuoteList.get(0));
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "CardEligibilityApi", null, Logger.INFO,(String)QuoteList.get(0));
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("status", respStatus);
		
		return map;
	}		
		
	public HashMap<String, String> PaymentByPaymentId(List paymentList)
	{	
		APIHandler api = new APIHandler((String)paymentList.get(0), "MCB_PAYMENT_PAYMENT_ID");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = false;
		
		String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String code = "", proposal_id = "", respStatus = "",payment_id = "", fx_rate = "", transaction_reference = "",fees_currency = "", fees_amount = "", charged_currency = "", charged_amount = "",credited_currency = "", credited_amount = "", principle_currency = "",principle_amount = "",payment_currency = "",payment_amount = "", apiSimFlag = "", res = "", settlement_currency = "", settlement_amount = "", data_field_name = "", data_field_value = "", status_timestamp = "", status_pending_stage = "",payment_origination_country = "", sender_account_uri = "",recipient_account_uri = "",send_processed_date_time = "", notification_id = "", apiUrl = "", partnerId = "", requestId = "", reasonCode = "",reasonDesc = "", source = "", statusTo = "", strTxnRefNo = "";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		
			reqValueList.add((String)paymentList.get(2)); //transaction_reference //2
	
			//reqValueList.add(RGUtil.getFomattedDate("yyyyMMddHHmmss", new Date()));//Transaction Date
			
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", null, Logger.INFO,(String)paymentList.get(0));
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList paymentData = new ArrayList();
			
			paymentData.add((String)paymentList.get(0)); //groupId //0
			paymentData.add((String)paymentList.get(1)); //userId //1
			paymentData.add("PAYMENT_PAYMENT_ID"); //apiName //2			
			paymentData.add(api.getRequestBody()); //apiRequest 3
			paymentData.add("P"); //status //4
			paymentData.add((String)paymentList.get(2)); //transaction_reference //5
			paymentData.add((String)paymentList.get(3)); //payment_type //6
			
			//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			
			int insertResult = -1;
			
			try
			{
				insertResult = integContrl.insertMCBPaymentData(paymentData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBPaymentData() method", "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
			}
			
			Logger.log("insertMCBPaymentData insertResult: " + insertResult , "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", null, Logger.INFO,(String)paymentList.get(0));
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\",\"content-type\":\"application/json\", \"Accept\":\"application/json\" }";
				
				try
				{
					propMap = intgCntrl.getApiPropDetails((String)paymentList.get(0),"MCB_PAYMENT_PAYMENT_ID");
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getApiPropDetails() Payment API By Trans Id  ", "MCB_Integrations.java","MCB_PAYMENT_PAYMENT_ID_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
				}
								
				if(null != propMap && propMap.size() > 0)
				{
					partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
				}
				else
				{
					Logger.log(" Api properties not found Payment API  By Trans Id: " , "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				}
			
					//apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/(String)paymentList.get(2);
					apiUrl = api.getApiUrl()+(String)paymentList.get(2);
				
				api.setApiUrl(apiUrl);
				
				Logger.log("Payment Trans By payment Id Request:" + apiUrl+":For GroupId:"+(String)paymentList.get(0), "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "MCB_PAYMENT_PAYMENT_ID_Integrations", null, Logger.INFO,(String)paymentList.get(0));
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				 
				else if("N".equals(api.getStopFlag()))
				{	
					res = mcbIntegrationUtil.executeAPI((String)paymentList.get(0), api.getRequestBody(), apiUrl, api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{					
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				}
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));	
				
				//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempFeeRespMap = new HashMap();
					Map tempChargeRespMap = new HashMap();
					Map tempCreditedRespMap = new HashMap();
					Map tempPrincipleRespMap = new HashMap();
					Map tempPaymentRespMap = new HashMap();
					Map tempSettlementRespMap = new HashMap();
					Map tempAdditionalRespMap = new HashMap();
					Map tempAdditionalDataRespMap = new HashMap();
					
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
				        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
				        
				        if("200".equals(code))
				        {
					        String paymentTag = (String)tempRespMap.get("payment") == null ? "" : (String)tempRespMap.get("payment");
					        
					        reqData = new ArrayList();
					        reqData.add(paymentTag);
	
					        tempRespMap = trjsonp.readJSONRequestData(reqData);
					           
					        transaction_reference = (String)tempRespMap.get("transaction_reference") == null ? "" : (String)tempRespMap.get("transaction_reference");
					        //proposal_id = (String)tempRespMap.get("proposal_id") == null ? "" : (String)tempRespMap.get("proposal_id");
					        respStatus = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");

					        notification_id = (String)tempRespMap.get("id") == null ? "" : (String)tempRespMap.get("id");
					        fx_rate = (String)tempRespMap.get("fx_rate") == null ? "" : (String)tempRespMap.get("fx_rate");
					        status_timestamp = (String)tempRespMap.get("status_timestamp") == null ? "" : (String)tempRespMap.get("status_timestamp");
					        status_pending_stage = (String)tempRespMap.get("pending_stage") == null ? "" : (String)tempRespMap.get("pending_stage");
					        payment_origination_country = (String)tempRespMap.get("payment_origination_country") == null ? "" : (String)tempRespMap.get("payment_origination_country");
					        sender_account_uri = (String)tempRespMap.get("sender_account_uri") == null ? "" : (String)tempRespMap.get("sender_account_uri");
					        recipient_account_uri = (String)tempRespMap.get("recipient_account_uri") == null ? "" : (String)tempRespMap.get("recipient_account_uri");
					        send_processed_date_time = (String)tempRespMap.get("created") == null ? "" : (String)tempRespMap.get("created");
					        
					        Logger.log("code:"+code+"\n transaction_reference:"+transaction_reference+"\n proposal_id:"+proposal_id+"\n notification_id:"+notification_id+"\n fx_rate:"+fx_rate+"\n status_timestamp:"+status_timestamp+"\n status_pending_stage:"+status_pending_stage +"\n payment_origination_country:"+payment_origination_country+"\n sender_account_uri:"+sender_account_uri+"\n recipient_account_uri:"+recipient_account_uri+"\n send_processed_date_time:"+send_processed_date_time, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String fees_amount_tag = (String)tempRespMap.get("fees_amount") == null ? "" : (String)tempRespMap.get("fees_amount");
					        
					        reqData = new ArrayList();
					        reqData.add(fees_amount_tag);
	
					        tempFeeRespMap = trjsonp.readJSONRequestData(reqData);
					        fees_currency = (String)tempFeeRespMap.get("currency") == null ? "" : (String)tempFeeRespMap.get("currency");
					        fees_amount = (String)tempFeeRespMap.get("amount") == null ? "" : (String)tempFeeRespMap.get("amount");
					        Logger.log("fees_currency:"+fees_currency+" fees_amount:"+fees_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String charged_amount_tag = (String)tempRespMap.get("charged_amount") == null ? "" : (String)tempRespMap.get("charged_amount");
					        reqData = new ArrayList();
					        reqData.add(charged_amount_tag);
					        
	
					        tempChargeRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        charged_currency = (String)tempChargeRespMap.get("currency") == null ? "" : (String)tempChargeRespMap.get("currency");
					        charged_amount = (String)tempChargeRespMap.get("amount") == null ? "" : (String)tempChargeRespMap.get("amount");
					        Logger.log("charged_currency:"+charged_currency+" charged_amount:"+charged_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String credited_amount_tag = (String)tempRespMap.get("credited_amount") == null ? "" : (String)tempRespMap.get("credited_amount");
					        reqData = new ArrayList();
					        reqData.add(credited_amount_tag);
	
					        tempCreditedRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        credited_currency = (String)tempCreditedRespMap.get("currency") == null ? "" : (String)tempCreditedRespMap.get("currency");
					        credited_amount = (String)tempCreditedRespMap.get("amount") == null ? "" : (String)tempCreditedRespMap.get("amount");
					        Logger.log("credited_currency:"+credited_currency+" credited_amount:"+credited_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String principle_amount_tag = (String)tempRespMap.get("principal_amount") == null ? "" : (String)tempRespMap.get("principal_amount");
					        reqData = new ArrayList();
					        reqData.add(principle_amount_tag);			        
					         
	
					        tempPrincipleRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        principle_currency = (String)tempPrincipleRespMap.get("currency") == null ? "" : (String)tempPrincipleRespMap.get("currency");
					        principle_amount = (String)tempPrincipleRespMap.get("amount") == null ? "" : (String)tempPrincipleRespMap.get("amount");
					        Logger.log("principle_currency:"+principle_currency+" principle_amount:"+principle_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String payment_amount_tag = (String)tempRespMap.get("payment_amount") == null ? "" : (String)tempRespMap.get("payment_amount");
					        reqData = new ArrayList();
					        reqData.add(payment_amount_tag);
	
					        tempPaymentRespMap = trjsonp.readJSONRequestData(reqData);				          
					        
					        payment_currency = (String)tempPaymentRespMap.get("currency") == null ? "" : (String)tempPaymentRespMap.get("currency");
					        payment_amount = (String)tempPaymentRespMap.get("amount") == null ? "" : (String)tempPaymentRespMap.get("amount");
					        Logger.log("payment_currency:"+payment_currency+" payment_amount:"+payment_amount , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String settlement_amount_tag = (String)tempRespMap.get("settlement_details") == null ? "" : (String)tempRespMap.get("settlement_details");
					        reqData = new ArrayList();
					        reqData.add(settlement_amount_tag);
	
					        tempSettlementRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        settlement_currency = (String)tempSettlementRespMap.get("currency") == null ? "" : (String)tempSettlementRespMap.get("currency");
					        settlement_amount = (String)tempSettlementRespMap.get("amount") == null ? "" : (String)tempSettlementRespMap.get("amount");
					        
					        Logger.log("settlement_currency:"+settlement_currency+" settlement_amount:"+settlement_amount, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        
					        String additional_data_list = (String)tempRespMap.get("additional_data_list") == null ? "" : (String)tempRespMap.get("additional_data_list"); 
					        
					        
					        reqData = new ArrayList();
					        reqData.add(additional_data_list);
	
					        tempAdditionalRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String data = (String)tempAdditionalRespMap.get("data") == null ? "" : (String)tempAdditionalRespMap.get("data");
					        
					        
					        reqData = new ArrayList();
					        reqData.add(data);
	
					        tempAdditionalDataRespMap = trjsonp.readJSONRequestData(reqData);
					        
					        String proposal = (String)tempAdditionalDataRespMap.get("data_field") == null ? "" : (String)tempAdditionalDataRespMap.get("data_field"); 
					        
					        org.json.JSONArray arrJson;
					        String[] jsonArr = null;
					        try
					        {
					            arrJson = new org.json.JSONArray(proposal);
					           
					            for (int i=0; i<arrJson.length(); i++) //arrJson.length()
					            {
					                org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
	
					                data_field_name = ""+jsonProductObject.get("name") == null ? "" : ""+jsonProductObject.get("name");
					                data_field_value = ""+jsonProductObject.get("value") == null ? "" : ""+jsonProductObject.get("value");
					               
					                Logger.log("data_field_name : "+data_field_name + "\n data_field_value : " + data_field_value, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					            }
					        }
					        catch (JSONException e1)
					        {
					            Logger.log("Exception in parsing JSON: "+e1 , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
					        }
					     
							
							map.put("proposalId", proposal_id);
							map.put("notificationId", notification_id);
							map.put("fxRate", fx_rate);
							map.put("feesCurrency", fees_currency);
							map.put("feesAmount", fees_amount);
							map.put("chargedCurrency", charged_currency);
							map.put("chargedAmount", charged_amount);
							map.put("creditedCurrency", credited_currency);
							map.put("creditedAmount", credited_amount);
							map.put("principleCurrency", principle_currency);
							map.put("principleAmount", principle_amount);
							map.put("paymentCurrency", payment_currency);
							map.put("paymentAmount", payment_amount);
							map.put("settlementCurrency", settlement_currency);
							map.put("settlementAmount", settlement_amount);
							map.put("status", status);
							map.put("respStatus", respStatus);
							map.put("actCode", code);
							map.put("transaction_reference", transaction_reference);
							
				        }
				        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempFeeRespMap.get("Errors") == null ? "" : (String)tempFeeRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            
				            status = "F";
							statusTo = "301";//Txn Closed
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("reasonDesc", reasonDesc);
				            map.put("source", source);
				            map.put("status", status);        
				        }
				        
				        // update Payment Response data
				        mcbList = new ArrayList();
						
				        mcbList.add((String)paymentList.get(0)); //groupId
				        mcbList.add((String)paymentList.get(1)); //userId
				        mcbList.add("PAYMENT_PAYMENT_ID"); //apiName //2
				        mcbList.add(""+insertResult); //mcbapiId //3
				        mcbList.add(res); //response //4
				        mcbList.add(code); //actCode	//5
				        mcbList.add(proposal_id); //proposal_id //6
				        mcbList.add(notification_id); //notification_id //7
				        mcbList.add(fx_rate); //fx_rate //8
				        mcbList.add(fees_currency); //fees_currency //9
				        mcbList.add(fees_amount); //fees_amount //10
				        mcbList.add(charged_currency); //charged_currency //11
				        mcbList.add(charged_amount); //charged_amount //12
				        mcbList.add(credited_currency); //credited_currency //13
				        mcbList.add(credited_amount); //credited_amount //14
				        mcbList.add(principle_currency); //principle_currency //15
				        mcbList.add(principle_amount); //principle_amount//16
				        mcbList.add(payment_currency); //payment_currency //17
				        mcbList.add(payment_amount); //payment_amount //18
						
						if("200".equals(code))
						{
							status = "S";
							statusTo = "203";//
						}
						else
						{	
							status = "F";
							statusTo = "204";//
						}
											
						//quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
						mcbList.add(status); //status //19
						mcbList.add(status_timestamp); //status_timestamp //20
						mcbList.add(status_pending_stage); //status_pending_stage //21
						mcbList.add(settlement_currency); //settlement_currency //22
						mcbList.add(settlement_amount); //settlement_amount //23
						mcbList.add(payment_origination_country); //payment_origination_country //24
						mcbList.add(sender_account_uri); //sender_account_uri //25
						mcbList.add(recipient_account_uri); //recipient_account_uri //26
						mcbList.add(send_processed_date_time); //send_processed_date_time //27
						mcbList.add(data_field_name); //data_field_name //28
						mcbList.add(data_field_value); //data_field_value //29
						mcbList.add((String)paymentList.get(4)); //rgtn //30
						mcbList.add(statusTo); //statusTo //31
						mcbList.add(respStatus); //status payment //32
						mcbList.add(reasonCode); //failure reason //33
						mcbList.add(reasonDesc);// failure reason desc //34
						mcbList.add(apiUrl);// api Url or request //35
						
						
						int updateResult = -1;
						int updateStatus = -1;
						
						try
						{
							updateResult = integContrl.updateMCBPaymentData(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBAPIData:"+updateResult, "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
						}
						
						if(!"FDB".equals((String)paymentList.get(0)))
						{
							//Updating Transaction Status
					        try
							{
								updateStatus = integContrl.updateMCBPaymentTransStatus(mcbList);							
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateMCBPaymentTransStatus", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
							}
						}
						
						Logger.log("updateMCBPaymentTransStatus() :" + updateStatus , "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
						
					}					
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB response", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", t, Logger.CRITICAL, (String)paymentList.get(0));
					}				
							
				}
				else
				{
					Logger.log("PaymentByTranRefNumber API Response is NULL", "MCB_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO, (String)paymentList.get(0));
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "MCBPaymentByTranId_Integrations", null, Logger.INFO,(String)paymentList.get(0));
		}
		
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("actCode", code);
		map.put("status", status);
		map.put("proposal_id", proposal_id);
		
		return map;
	}
	
	public HashMap<String, String> QuoteRetriveApi(List QuoteList)
	{	
			String apiName = (String)QuoteList.get(4);
			APIHandler api = new APIHandler((String)QuoteList.get(0), apiName);
			api.getIntegrationDetails(api.getGroupId(), api.getApiName());
			
			
			ArrayList<String[]> result = new ArrayList<String[]>();
			HashMap<String, String> map = new HashMap<String, String>();
			RGUserController usrCntrl = new RGUserController();
			MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
			
			ArrayList mcbList = null;
			boolean encryptedPayLoadFlag = true;
			
			String status = "", transactionReference = "",eventType = "",type = "", use = "" ,readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
			
			String code = "", proposalId = "", quote_fx_rate = "", expiration_date = "", transaction_reference = "", apiSimFlag = "", apiUrl = "", partnerId = "";
			
			String res = "";
			
			Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
			
			if("Y".equals(api.getIntgCallFlag()))
			{
				api.setReqMethod("GET");
				
				//specific for IMPS
				api.setPostQueryParamFlag(true);
				
				HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
				
				reqPropertyMap.put("Content-Type", "application/json");
				reqPropertyMap.put("x-encrypted", "true");
				reqPropertyMap.put("Accept", "application/json");
				reqPropertyMap.put("Content-Language", "en-US");
				reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
				
				api.setReqPropertyMap(reqPropertyMap);

				HashMap<String,String> propMap = new HashMap<String,String>();
				
				IntegrationsController intgCntrl = new IntegrationsController();		
				
				
				ArrayList<String> reqValueList = new ArrayList<String>();
			
				reqValueList.add((String)QuoteList.get(2)); //transaction_reference //0
				reqValueList.add((String)QuoteList.get(3)); //proposal_id //1
		
				api.setReqValueList(reqValueList);

				Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
				
				api.setRequestBodyData();
				
				Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
				
				try
				{
					propMap = intgCntrl.getApiPropDetails((String)QuoteList.get(0),apiName);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java",apiName, t, Logger.CRITICAL, (String)QuoteList.get(0));
				}
								
				if(null != propMap && propMap.size() > 0)
				{
					partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
				}
				else
				{
					Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
				}
				
				apiUrl = api.getApiUrl();
				api.setApiUrl(apiUrl);
				
				Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+(String)QuoteList.get(0), "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
		
				IntegrationsController integContrl = new IntegrationsController();
				
				ArrayList QuoteData = new ArrayList();
				
				QuoteData.add((String)QuoteList.get(0)); //groupId //0
				QuoteData.add((String)QuoteList.get(1)); //userId //1
				QuoteData.add(apiName); //apiName //2			
				QuoteData.add(api.getRequestBody()); //apiRequest 3
				QuoteData.add("P"); //status //4
				QuoteData.add((String)QuoteList.get(2)); //transaction_reference //5 
				QuoteData.add((String)QuoteList.get(3)); //payment_type //6
				//QuoteData.add((String)QuoteList.get(1)); //createdBy //6
				//QuoteData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
				
				int insertResult = -1;
				
				try
				{
					insertResult = integContrl.insertMCBData(QuoteData);//insertCardRatePushAPI
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertMCBQuoteData", "MCB_Integrations.java", apiName, t, Logger.CRITICAL, (String)QuoteList.get(0));
				}
				
				Logger.log("insertMCBQuoteData insertResult: " + insertResult , "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
				
				if(insertResult > 0)
				{
					String headers = "{ \"x-encrypted\":\"true\" }";
					
					//Adding simulator Code
					apiSimFlag =  api.getApiSimulatorFlag();
					
					Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
					
					apiSimFlag = "Y";
					
					if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
					{
						res = api.executeApi();
					}
					else if("N".equals(api.getStopFlag()))
					{
						Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
						res = mcbIntegrationUtil.executeAPI((String)QuoteList.get(0), api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
					}
					else
					{
						Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));	
					}
				
					Logger.log("executeApi response() : " + res , "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));	
					
					//{"code":"200","X-Src-Cx-Flow-Id":"[]","body":{"encrypted_payload":{}},"quote":{"transaction_reference":"RFFABLEUSA030","payment_type":"P2P","proposals":{"proposal":[{"id":"242luutrh1oia0zaabqebuffj2","resource_type":"proposal","fees_included":false,"charged_amount":{"amount":"100.00","currency":"USD"},"credited_amount":{"amount":"100.00","currency":"USD"},"principal_amount":{"amount":"100.00","currency":"USD"},"expiration_date":"2022-12-01T06:42:21-06:00","additional_data_list":{"resource_type":"list","item_count":"0","data":{}},"quote_fx_rate":"1.000000"}]}}}
					
					if(null != res && !"".equals(res))
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						Map tempBodyDataRespMap = new HashMap();
						Map tempErrorsRespMap = new HashMap();
						Map tempErrorRespMap = new HashMap();
						
						try
						{
							String resStatus = "",paymentSubmissionExpiryTime = "",stage = "";
							String requestId = "", reasonCode = "", source = "", reasonDesc = "",respStatus = "";

							ArrayList reqData = new ArrayList();
					        reqData.add(res);

					        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
					        
					        code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
					        Logger.log("Response Code: " + code , "MCB_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
					        
					        if("200".equals(code))
					        {
					        	resStatus = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
					        	paymentSubmissionExpiryTime = (String)tempRespMap.get("paymentSubmissionExpiryTime") == null ? "" : (String)tempRespMap.get("paymentSubmissionExpiryTime");
					        	stage = (String)tempRespMap.get("stage") == null ? "" : (String)tempRespMap.get("stage");
					        	proposalId = (String)tempRespMap.get("proposalId") == null ? "" : (String)tempRespMap.get("proposalId");
					        	 
					        	map.put("resStatus", resStatus);
						        map.put("paymentSubmissionExpiryTime", paymentSubmissionExpiryTime);
						        map.put("stage", stage);
					        }
					        else
					        {
					        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
					            
					            reqData = new ArrayList();
					            reqData.add(body);

					            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
					            
					            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
					            reqData = new ArrayList();
					            reqData.add(Errors);

					            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
					            
					            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
					            reqData = new ArrayList();
					            reqData.add(Error);

					            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
					            
					            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
					            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
					            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
					            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

					            status = "F";
					            
					            map.put("requestId", requestId);
					            map.put("reasonCode", reasonCode);
					            map.put("source", source);
					            map.put("status", status);	
					            
					            proposalId =(String)QuoteList.get(3);
					        
					        }
					        
					        // update Quote Integration data
					        mcbList = new ArrayList();
							
					        mcbList.add((String)QuoteList.get(0)); //groupId //0
					        mcbList.add((String)QuoteList.get(1)); //userId //1
					        mcbList.add(apiName); //apiName //2
					        mcbList.add(""+insertResult); //mcbapiId //3
					        mcbList.add(res); //response //4
					        mcbList.add(code); //actCode //5			       
					        mcbList.add(proposalId); //proposalId //6
					        mcbList.add(""); //quote_fx_rate //7
					        mcbList.add(paymentSubmissionExpiryTime); //expiration_date //8
							
							if("200".equals(code))
							{	
								//mcbList.add("S"); //status // update based on response
								status = "S";
							}
							else
							{
								//mcbList.add("F");
								status = "F";
							}
												
							//quoteList.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
							mcbList.add(status); //status //9
							
							int updateResult = -1;
							
							try
							{
								updateResult = integContrl.updateMCBAPIData(mcbList);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateMCBAPIData", "API_Integrations.java", apiName, t, Logger.CRITICAL, (String)QuoteList.get(0));
							}
							
							Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
						}
						catch (Throwable t) 
						{
							Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", apiName, t, Logger.CRITICAL, (String)QuoteList.get(0));
						}					
					}
					else
					{
						Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
					}				
				}
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", apiName, null, Logger.INFO,(String)QuoteList.get(0));
			}
			map.put("response", res);
			map.put("request", api.getRequestBody());
			map.put("status", status);
			map.put("actCode", code);
			
			return map;
		}
		
		public HashMap<String, String> RfiDownloadDocApi(List QuoteList)
	    {
    		
		String apiName = "MCB_RFI_DOWNLOAD_DOC";
		
		String groupId          = QuoteList.get(0)   == null ? "" :(String)QuoteList.get(0);
	    String userId           = QuoteList.get(1)   == null ? "" : (String)QuoteList.get(1);
	    String documentId      = QuoteList.get(2)   == null ? "" : (String)QuoteList.get(2);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "",file="",resBicDetails="",fileName="",referenceId="", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "",responseCode="";
		
		String res = "",downloadDocumentResponse="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			//specific for IMPS
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		    
			reqValueList.add(documentId); 		//documentId //0
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","RfiDownloadDocApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,api.getGroupId());
			}
			
//				apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest //3
			QuoteData.add("P");                                 //status //4
			QuoteData.add(documentId);                          //documentId //5 
			QuoteData.add(api.getReqMethod());                  //reqMethod //6
			QuoteData.add(api.getApiUrl());                     //apiUrl   //7
			
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertMCBRfiDownloadDoc(QuoteData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBRfiDownloadDoc", "MCB_Integrations.java", "RfiDownloadDocApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBRfiDownloadDoc insertResult: " + insertResult , "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,groupId);	
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
                          apiStatus = "S";
                          responseCode = tempRespMap.get("code") == null ? "" : String.valueOf(tempRespMap.get("code"));
                          if ("200".equals(responseCode))
                          {
                             apiStatus = "S";
                             downloadDocumentResponse = tempRespMap.get("downloadDocumentResponse") == null ? "" : String.valueOf(tempRespMap.get("downloadDocumentResponse"));
                             
                             if(null != downloadDocumentResponse && !"".equals(downloadDocumentResponse))
                             {
                            	reqData = new ArrayList();
     				            reqData.add(downloadDocumentResponse);

     				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData); 
     				            file = tempBodyDataRespMap.get("file") == null ? "" : String.valueOf(tempBodyDataRespMap.get("file"));
     				            fileName = tempBodyDataRespMap.get("fileName") == null ? "" : String.valueOf(tempBodyDataRespMap.get("fileName"));
     				            referenceId = tempBodyDataRespMap.get("referenceId") == null ? "" : String.valueOf(tempBodyDataRespMap.get("referenceId"));
     				            
     				            map.put("file", file);
					            map.put("fileName", fileName);
					            map.put("referenceId", referenceId);
                               
                             }
                        }
                        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				            
				        }
                          
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				        mcbList.add(referenceId);              //referenceId //7
				        
						int updateResult = -1;
						
						try
						{
							updateResult = intgCntrl.updateMCBRfiDownloadDoc(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBRfiDownloadDoc", "API_Integrations.java", "RfiDownloadDocApi", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO, groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "RfiDownloadDocApi", t, Logger.CRITICAL, groupId);
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO,groupId);
				}				
			}
		}
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_Integrations.java", "RfiDownloadDocApi", null, Logger.INFO, groupId);
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("responseCode", responseCode);
		
		return map;
	}
	
	public HashMap<String, String> RfiUploadDocApi(List QuoteList)
	{
		String apiName = "MCB_RFI_UPLOAD_DOC";
		
		String groupId          = QuoteList.get(0)   == null ? "" :(String)QuoteList.get(0);
	    String userId           = QuoteList.get(1)   == null ? "" : (String)QuoteList.get(1);
	    String fileName      	= QuoteList.get(2)   == null ? "" : (String)QuoteList.get(2);
		String file   			= QuoteList.get(3)   == null ? "" :(String)QuoteList.get(3);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "",resRequestType="",reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "",responseCode="";
		
		String res = "",uploadDocumentResponse="",referenceId="",documentId="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		    
			reqValueList.add(fileName); 		//fileName //0
			reqValueList.add(file); 			//file //1	
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","RfiUploadDocApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest //3
			QuoteData.add("P");                                 //status //4
			QuoteData.add(fileName);                          	//fileName //5 
			QuoteData.add(api.getReqMethod());                  //reqMethod //6
			QuoteData.add(api.getApiUrl());                     //apiUrl   //7
			
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertMCBRfiUploadDoc(QuoteData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBRfiUploadDoc", "MCB_Integrations.java", "RfiUploadDocApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBRfiUploadDoc insertResult: " + insertResult , "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,groupId);	
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
                          responseCode = tempRespMap.get("code") == null ? "" : String.valueOf(tempRespMap.get("code"));
                          if ("200".equals(responseCode))
                          {
                             apiStatus = "S";
                             uploadDocumentResponse = tempRespMap.get("uploadDocumentResponse") == null ? "" : String.valueOf(tempRespMap.get("downloadDocumentResponse"));
                             
                             if(null != uploadDocumentResponse && !"".equals(uploadDocumentResponse))
                             {
                            	reqData = new ArrayList();
     				            reqData.add(uploadDocumentResponse);

     				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData); 
     				            documentId = tempBodyDataRespMap.get("documentId") == null ? "" : String.valueOf(tempBodyDataRespMap.get("documentId"));
     				            referenceId = tempBodyDataRespMap.get("referenceId") == null ? "" : String.valueOf(tempBodyDataRespMap.get("referenceId"));
     				            
     				            map.put("documentId", documentId);
					            map.put("referenceId", referenceId);
                               
                             }
                        }
                        else
				        {
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				         }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				        mcbList.add(documentId);              //documentId //7
				        mcbList.add(referenceId);              //referenceId //8
				        
						int updateResult = -1;
						
						try
						{
							updateResult = intgCntrl.updateMCBRfiUploadDoc(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBRfiUploadDoc", "API_Integrations.java", "RfiUploadDocApi", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "RfiUploadDocApi", null, Logger.INFO, groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "RfiUploadDocApi", t, Logger.CRITICAL, groupId);
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "RfiUploadDocApi", null, Logger.INFO,groupId);
				}				
			}
		}
		else
		{
			Logger.log("Integration is stopped due to issues " + api.toString() , "API_Integrations.java", "RfiUploadDocApi", null, Logger.INFO, groupId);
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("responseCode", responseCode);
		
		return map;
	}
	
	public HashMap<String, String> RfiRetrieveRequestApi(List QuoteList)
	{
		String apiName = "MCB_RFI_RETRIEVE_REQUEST";
		
		String groupId          = QuoteList.get(0)   == null ? "" :(String)QuoteList.get(0);
	    String userId           = QuoteList.get(1)   == null ? "" : (String)QuoteList.get(1);
	    String reqId      		= QuoteList.get(2)   == null ? "" : (String)QuoteList.get(2);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "", resRequestType="", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "",responseCode="";
		
		String res = "",retrieveResponse="",assignee="",creator="",lastUpdatedDate="",requestInstruction="",requestStatus="",responseType="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			//specific for IMPS
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
						
			ArrayList<String> reqValueList = new ArrayList<String>();
		    
			reqValueList.add(reqId); 		//reqId //0			
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","RfiRetrieveRequestApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest //3
			QuoteData.add("P");                                 //status //4
			QuoteData.add(reqId);                         		//reqId //5 
			QuoteData.add(api.getReqMethod());                  //reqMethod //6
			QuoteData.add(api.getApiUrl());                     //apiUrl   //7
			
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertMCBRfiRetrieveRequest(QuoteData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBRetrieveRequest", "MCB_Integrations.java", "RfiRetrieveRequestApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBRetrieveRequest insertResult: " + insertResult , "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,groupId);	
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
                          responseCode = tempRespMap.get("code") == null ? "" : String.valueOf(tempRespMap.get("code"));
                          if ("200".equals(responseCode))
                          {
                             apiStatus = "S";
                             retrieveResponse = tempRespMap.get("retrieveResponse") == null ? "" : String.valueOf(tempRespMap.get("retrieveResponse"));
                             
                             if(null != retrieveResponse && !"".equals(retrieveResponse))
                             {
                            	reqData = new ArrayList();
     				            reqData.add(retrieveResponse);

     				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData); 
     				            assignee = tempBodyDataRespMap.get("assignee") == null ? "" : String.valueOf(tempBodyDataRespMap.get("assignee"));
     				            creator = tempBodyDataRespMap.get("creator") == null ? "" : String.valueOf(tempBodyDataRespMap.get("creator"));
     				            requestId = tempBodyDataRespMap.get("requestId") == null ? "" : String.valueOf(tempBodyDataRespMap.get("requestId"));
     				            requestInstruction = tempBodyDataRespMap.get("requestInstruction") == null ? "" : String.valueOf(tempBodyDataRespMap.get("requestInstruction"));
     				            requestStatus = tempBodyDataRespMap.get("requestStatus") == null ? "" : String.valueOf(tempBodyDataRespMap.get("requestStatus"));
     				            responseType = tempBodyDataRespMap.get("responseType") == null ? "" : String.valueOf(tempBodyDataRespMap.get("responseType"));
     				            
     				            map.put("assignee", assignee);
					            map.put("creator", creator);
					            map.put("requestId", requestId);
					            map.put("requestInstruction", requestInstruction);
					            map.put("requestStatus", requestStatus);
					            map.put("responseType", responseType);
                               
                             }
                        }
                        else
				        {
				        	
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				            
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestStatus);          //requestStatus //6
				        mcbList.add(requestInstruction);     //requestInstruction //7
				       
						int updateResult = -1;
						
						try
						{
							updateResult = intgCntrl.updateMCBRfiRetrieveRequest(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBRetrieveRequest", "API_Integrations.java", "RfiRetrieveRequestApi", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO, groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "RfiRetrieveRequestApi", t, Logger.CRITICAL, groupId);
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO,groupId);
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "RfiRetrieveRequestApi", null, Logger.INFO, groupId);
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("responseCode", responseCode);
		
		return map;
	}
	
	public HashMap<String, String> RfiUpdateRequestApi(List QuoteList)
	{
		
		String apiName = "MCB_RFI_UPDATE_REQUEST";
		
		String groupId          = QuoteList.get(0)   == null ? "" :(String)QuoteList.get(0);
	    String userId           = QuoteList.get(1)   == null ? "" : (String)QuoteList.get(1);
	    String fullName      	= QuoteList.get(2)   == null ? "" : (String)QuoteList.get(2);
	    
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		ArrayList<String[]> result = new ArrayList<String[]>();
		HashMap<String, String> map = new HashMap<String, String>();
		RGUserController usrCntrl = new RGUserController();
		MCBIntegrationUtil mcbIntegrationUtil = new MCBIntegrationUtil();
		
		ArrayList mcbList = null;
		boolean encryptedPayLoadFlag = true;
		
		String apiStatus = "",readTimeOut = "", connectionTimeOut = "", nriSYSRefNo= "", from_currency_code = "", to_currency_code = "", valid_from = "",valid_to = "",tier_identifier_rate = "", account_type = "",partner_id = "",from_amount = "", rate_id = "",ask_rate = "", mid_rate = "", bid_rate = "", consumerKey = "", keyAlias = "", keyStorePassword = "", decryptionKeyUserId = "", decryptionKeyPassword = "", method = "POST";
		
		String requestId = "",resRequestType="",resBicDetails="",resBicValue="",resBicType="", reasonCode = "", source = "", reasonDesc = "", apiSimFlag = "", apiUrl = "", partnerId = "",responseCode="";
		
		String res = "",updateResponse="",referenceId="",requestStatus="";
		
		Logger.log("api handler : " + api.toString(), "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,api.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			//specific for IMPS
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-encrypted", "true");
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Language", "en-US");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);

			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();		
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
		    
			reqValueList.add(fullName); 		//fullName //0			
	
			api.setReqValueList(reqValueList);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,api.getGroupId());
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,api.getGroupId());
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),apiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() Quote API   ", "MCB_Integrations.java","RfiUpdateRequestApi", t, Logger.CRITICAL, api.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				partnerId			= propMap.get("partner_id") == null ? "" :  propMap.get("partner_id");				
			}
			else
			{
				Logger.log(" Api properties not found Quote API  : " , "API_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,api.getGroupId());
			}
			
//			apiUrl = "https://sandbox.api.mastercard.com/send/v1/partners/"+partnerId+"/crossborder/quotes?Format=JSON";
			apiUrl = api.getApiUrl();
			api.setApiUrl(apiUrl);
			
			Logger.log("Quote Request:" + api.getApiUrl()+":For GroupId:"+api.getGroupId(), "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,api.getGroupId());
	
			IntegrationsController integContrl = new IntegrationsController();
			
			ArrayList QuoteData = new ArrayList();
			
			QuoteData.add(groupId);                             //groupId //0
			QuoteData.add(userId);                              //userId //1
			QuoteData.add(apiName);                             //apiName //2			
			QuoteData.add(api.getRequestBody());                //apiRequest //3
			QuoteData.add("P");                                 //status //4
			QuoteData.add(fullName);                         	//fullName //5 
			QuoteData.add(api.getReqMethod());                  //reqMethod //6
			QuoteData.add(api.getApiUrl());                     //apiUrl   //7
			
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertMCBRfiUpdateRequest(QuoteData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertMCBRfiUpdateRequest", "MCB_Integrations.java", "RfiUpdateRequestApi", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertMCBRfiUpdateRequest insertResult: " + insertResult , "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,groupId);
			
			if(insertResult > 0)
			{
				String headers = "{ \"x-encrypted\":\"true\" }";
				
				//Adding simulator Code
				apiSimFlag =  api.getApiSimulatorFlag();
				
				Logger.log("apiSimFlag :" + apiSimFlag+":api.getApiSimulatorFlagDB():"+api.getApiSimulatorFlagDB() , "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,groupId);
				
				apiSimFlag = "Y";
				
				if("Y".equals(apiSimFlag) && api.getApiSimulatorFlagDB().equals("Y"))
				{
					res = api.executeApi();
				}
				else if("N".equals(api.getStopFlag()))
				{
					Logger.log("apiRequestBody():"+api.getRequestBody() , "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,groupId);
					res = mcbIntegrationUtil.executeAPI(groupId, api.getRequestBody(), api.getApiUrl(), api.getReqMethod(), headers, encryptedPayLoadFlag);					
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,groupId);	
				}
			
				Logger.log("executeApi response() : " + res , "MCB_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,groupId);	
				
				
				
				if(null != res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					Map tempBodyDataRespMap = new HashMap();
					Map tempErrorsRespMap = new HashMap();
					Map tempErrorRespMap = new HashMap();
					
					try
					{
						ArrayList reqData = new ArrayList();
				        reqData.add(res);

				        tempRespMap = trjsonp.readJSONRequestData(reqData);//trjsonp
				        
                          responseCode = tempRespMap.get("code") == null ? "" : String.valueOf(tempRespMap.get("code"));
                          if ("200".equals(responseCode))
                          {
                             apiStatus = "S";
                             updateResponse = tempRespMap.get("updateResponse") == null ? "" : String.valueOf(tempRespMap.get("updateResponse"));
                             
                             if(null != updateResponse && !"".equals(updateResponse))
                             {
                            	reqData = new ArrayList();
     				            reqData.add(updateResponse);

     				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData); 
     				            referenceId = tempBodyDataRespMap.get("referenceId") == null ? "" : String.valueOf(tempBodyDataRespMap.get("referenceId"));
     				            requestStatus = tempBodyDataRespMap.get("requestStatus") == null ? "" : String.valueOf(tempBodyDataRespMap.get("requestStatus"));
     				            
     				            map.put("referenceId", referenceId);
					            map.put("requestStatus", requestStatus);
                               
                             }
                        }
                        else
				        {
				        	
				        	String body = (String)tempRespMap.get("body") == null ? "" : (String)tempRespMap.get("body");
				            
				            reqData = new ArrayList();
				            reqData.add(body);

				            tempBodyDataRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Errors = (String)tempBodyDataRespMap.get("Errors") == null ? "" : (String)tempBodyDataRespMap.get("Errors");
				            reqData = new ArrayList();
				            reqData.add(Errors);

				            tempErrorsRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            String Error = (String)tempErrorsRespMap.get("Error") == null ? "" : (String)tempErrorsRespMap.get("Error");
				            reqData = new ArrayList();
				            reqData.add(Error);

				            tempErrorRespMap = trjsonp.readJSONRequestData(reqData);
				            
				            requestId = (String)tempErrorRespMap.get("RequestId") == null ? "" : (String)tempErrorRespMap.get("RequestId");
				            reasonCode = (String)tempErrorRespMap.get("ReasonCode") == null ? "" : (String)tempErrorRespMap.get("ReasonCode");
				            source = (String)tempErrorRespMap.get("Source") == null ? "" : (String)tempErrorRespMap.get("Source");
				            reasonDesc = (String)tempErrorRespMap.get("Description") == null ? "" : (String)tempErrorRespMap.get("Description");

				            apiStatus = "F";
				            
				            map.put("requestId", requestId);
				            map.put("reasonCode", reasonCode);
				            map.put("source", source);
				            
				        }
				        
				        // update Quote Integration data
				        mcbList = new ArrayList();
						
				        mcbList.add(groupId);                //groupId //0
				        mcbList.add(userId);                 //userId //1
				        mcbList.add(""+insertResult);        //mcbapiId //2
				        mcbList.add(res);                    //response //3
				        mcbList.add(apiStatus);              //status //4			       
				        mcbList.add(reasonDesc);             //errorDescriprtion //5
				        mcbList.add(requestId);              //errorCode //6
				        						
						int updateResult = -1;
						
						try
						{
							updateResult = intgCntrl.updateMCBRfiUpdateRequest(mcbList);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMCBRfiUpdateRequest", "API_Integrations.java", "RfiUpdateRequestApi", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateResult :" + updateResult + "Response :"+res + "responseType :"+api.getResponseType() , "API_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO, groupId);
					}
					catch (Throwable t) 
					{
						Logger.log("Error while parsing MCB Quote response", "API_Integrations.java", "RfiUpdateRequestApi", t, Logger.CRITICAL, groupId);
					}					
				}
				else
				{
					Logger.log("MCB Quote API Response is NULL" , "API_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO,groupId);
				}				
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "RfiUpdateRequestApi", null, Logger.INFO, groupId);
		}
		map.put("response", res);
		map.put("request", api.getRequestBody());
		map.put("apiStatus", apiStatus);
		map.put("responseCode", responseCode);
		
		return map;
	}

 }

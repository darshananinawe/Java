package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.HblIntegrationController;

public class HblIntegration 
{
	static String propApiName ="HBL_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	
	public HashMap<String, String> hblFetchAccountTitle(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		HblIntegrationController mgCnt =new HblIntegrationController();
		
		String apiName				= "HBL_FETCH_ACCOUNT_TITLE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String nickname				= exData.get(2) == null ? "" : exData.get(2);
		String recvHblBankId		= exData.get(3) == null ? "" : exData.get(3);
		String recvAccountNumber	= exData.get(4) == null ? "" : exData.get(4);
		String receiveCountry		= exData.get(5) == null ? "" : exData.get(5);
		String receiveCurrency		= exData.get(6) == null ? "" : exData.get(6);
		String recvModeCode			= exData.get(7) == null ? "" : exData.get(7);
		String parsingTag			= "FetchAccountTitleResponse";
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", agentId="",soapAction="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HblIntegration.java","hblFetchAccountTitle", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				agentId					= propMap.get("agentId") == null ? "" : propMap.get("agentId");
				soapAction				= propMap.get(apiName) == null ? "" : propMap.get(apiName);
			}
			else
			{
				Logger.log("hblFetchAccountTitle  Api  properties not found  for userId  :", "HblIntegration.java", "hblFetchAccountTitle", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(agentId);
			reqValueList.add(recvHblBankId);
			reqValueList.add(recvAccountNumber);
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("hblFetchAccountTitle getURl() :" + api.getApiUrl()+":", "HblIntegration.java", "hblFetchAccountTitle", null, Logger.CONF,groupId);
			Logger.log("hblFetchAccountTitle- getRequestBody() :" + api.getRequestBody()+":", "HblIntegration.java", "hblFetchAccountTitle", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(nickname);				//2
			exrateData.add(receiveCountry);			//3
			exrateData.add(receiveCurrency);		//4
			exrateData.add(recvModeCode);			//5
			exrateData.add(api.getRequestBody());	//6
			exrateData.add(status);					//7
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //08 	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHblFetchAccountTitle(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("hblFetchAccountTitle- Error in calling insertHblFetchAccountTitle()", "HblIntegration.java", "hblFetchAccountTitle", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHblFetchAccountTitle- "+userId+",insertResult:"+insertResult, "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("hblFetchAccountTitle- Daemon is stopped : " + api.toString() , "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO,groupId);	
				}
				
				String accountTitle="",accountStatus="",responseCode="",responseMessage="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingTag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "hblFetchAccountTitle", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "hblFetchAccountTitle", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "hblFetchAccountTitle", null, Logger.DEBUG,groupId);
						
						responseCode 		= parsedResponse.get("ResponseCode") == null ? ""  : parsedResponse.get("ResponseCode").trim();
						responseMessage 	= parsedResponse.get("ResponseMessage") == null ? ""  : parsedResponse.get("ResponseMessage").trim();
						accountTitle 		= parsedResponse.get("AccountTitle") == null ? ""  : parsedResponse.get("AccountTitle").trim();
						accountStatus 		= parsedResponse.get("AccountStatus") == null ? ""  : parsedResponse.get("AccountStatus").trim();
						
						feeResponse.put("responseCode", responseCode);
						feeResponse.put("responseMessage", responseMessage);
						feeResponse.put("accountTitle", accountTitle);
						feeResponse.put("accountStatus", accountStatus);
						
						if("SUCCESS".equalsIgnoreCase(responseMessage))
							status="S";
						
						feeResponse.put("status", status);
					}
					else
					{
						Logger.log("hblFetchAccountTitle parsedResponse Blank " + parsedResponse, "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("hblFetchAccountTitle API Response Blank: " + res, "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO,groupId);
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
					exrateData.add(accountStatus);//5
					exrateData.add(accountTitle);//6
					exrateData.add(responseCode);//7
					exrateData.add(responseMessage);//8
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateHblFetchAccountTitle(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateHblFetchAccountTitle- Error while calling updateHblFetchAccountTitle exrateData : " + exrateData, "HblIntegration.java", "hblFetchAccountTitle", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("hblFetchAccountTitle Integration is stopped due to issues " + api.toString() , "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO,groupId);
		}	
		
		Logger.log("hblFetchAccountTitle Integration final feeResponse : " + feeResponse, "HblIntegration.java", "hblFetchAccountTitle", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception 
	{
        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	Logger.log("tagName : " + tagName +  " actual Response  : " + xmlString  , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	Logger.log("xmlMap : " + xmlMap.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		if("FetchAccountTitleResponse".equals(tagName))
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soap:Envelope");
					
					Logger.log("soap : " + soap.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soap:Body");
        			
                	Logger.log("body : " + body.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);
                		
                	if (body.get("FetchAccountTitleResponse")!=null)
                	{
                		HashMap<String,Object> fetchAccountTitleResponse =  (HashMap<String,Object>)body.get("FetchAccountTitleResponse");
            			
                    	Logger.log("fetchAccountTitleResponse : " + fetchAccountTitleResponse.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

            			HashMap<String,Object> fetchAccountTitleResult =  (HashMap<String,Object>)fetchAccountTitleResponse.get("FetchAccountTitleResult");
                    	
            			Logger.log("fetchAccountTitleResult : " + fetchAccountTitleResult.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : fetchAccountTitleResult.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                	}
        		}
        		else if("GetTransactionStatusResponse".equals(tagName))
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soap:Envelope");
					
					Logger.log("soap : " + soap.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soap:Body");
        			
                	Logger.log("body : " + body.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);
                		
                	if (body.get("GetTransactionStatusResponse")!=null)
                	{
                		HashMap<String,Object> getTransactionStatusResponse =  (HashMap<String,Object>)body.get("GetTransactionStatusResponse");
            			
                    	Logger.log("GetTransactionStatusResponse : " + getTransactionStatusResponse.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

            			HashMap<String,Object> getTransactionStatusResult =  (HashMap<String,Object>)getTransactionStatusResponse.get("GetTransactionStatusResult");
                    	
            			Logger.log("getTransactionStatusResult : " + getTransactionStatusResult.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : getTransactionStatusResult.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                	}
        		}
        		else if("AmendmentCancelationResponse".equals(tagName))
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soap:Envelope");
					
					Logger.log("soap : " + soap.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soap:Body");
        			
                	Logger.log("body : " + body.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);
                		
                	if (body.get("AmendmentCancelationResponse")!=null)
                	{
                		HashMap<String,Object> getTransactionStatusResponse =  (HashMap<String,Object>)body.get("AmendmentCancelationResponse");
            			
                    	Logger.log("AmendmentCancelationResponse : " + getTransactionStatusResponse.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

            			HashMap<String,Object> getTransactionStatusResult =  (HashMap<String,Object>)getTransactionStatusResponse.get("AmendmentCancelationResult");
                    	
            			Logger.log("AmendmentCancelationResult : " + getTransactionStatusResult.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : getTransactionStatusResult.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                	}
        		}
        		else if("TransfertoAccountResponse".equals(tagName))
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soap:Envelope");
					
					Logger.log("soap : " + soap.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soap:Body");
        			
                	Logger.log("body : " + body.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);
                		
                	if (body.get("TransfertoAccountResponse")!=null)
                	{
                		HashMap<String,Object> transfertoAccountResponse =  (HashMap<String,Object>)body.get("TransfertoAccountResponse");
            			
                    	Logger.log("GetTransactionStatusResponse : " + transfertoAccountResponse.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

            			HashMap<String,Object> transfertoAccountResult =  (HashMap<String,Object>)transfertoAccountResponse.get("TransfertoAccountResult");
                    	
            			Logger.log("getTransactionStatusResult : " + transfertoAccountResult.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : transfertoAccountResult.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                	}
        		}
        		else if("TransferCOTCResponse".equals(tagName))
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soap:Envelope");
					
					Logger.log("soap : " + soap.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soap:Body");
        			
                	Logger.log("body : " + body.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);
                		
                	if (body.get("TransferCOTCResponse")!=null)
                	{
                		HashMap<String,Object> transferCOTCResponse =  (HashMap<String,Object>)body.get("TransferCOTCResponse");
            			
                    	Logger.log("TransferCOTCResponse : " + transferCOTCResponse.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

            			HashMap<String,Object> transferCOTCResult =  (HashMap<String,Object>)transferCOTCResponse.get("TransferCOTCResult");
                    	
            			Logger.log("transferCOTCResult : " + transferCOTCResult.toString() , "HblIntegration.java", "hblXmlParsing", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : transferCOTCResult.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                	}
        		}
        	 }
        }
        catch(Throwable t)
		{
			Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "HblIntegration.java", "hblXmlParsing", t, Logger.CRITICAL, groupId);
		}

        return respMap;
    }
	
	public HashMap<String, String> hblTransactionStatus(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		HblIntegrationController mgCnt =new HblIntegrationController();
		
		String apiName				= "HBL_TRANSACTION_STATUS";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String hblRefNumber			= exData.get(3) == null ? "" : exData.get(3);
		String parsingTag			= "GetTransactionStatusResponse";
		String res 					= "";
		
		String hblStatusCheckWith = EnvProperties.getPropertyValue("HBL_STATUS_CHECK_WITH") == null ? "hblRefNumber" : EnvProperties.getPropertyValue("HBL_STATUS_CHECK_WITH").trim();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", agentId="",soapAction="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HblIntegration.java","hblGetTransactionStatus", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				agentId					= propMap.get("agentId") == null ? "" : propMap.get("agentId");
				soapAction				= propMap.get(apiName) == null ? "" : propMap.get(apiName);
			}
			else
			{
				Logger.log("hblGetTransactionStatus  Api  properties not found  for userId  :", "HblIntegration.java", "hblGetTransactionStatus", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(agentId);
			if ("hblRefNumber".equalsIgnoreCase(hblStatusCheckWith))
			{
				reqValueList.add(hblRefNumber);
			}
			else
			{
				reqValueList.add(rgtn);
			}
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("hblGetTransactionStatus getURl() :" + api.getApiUrl()+":", "HblIntegration.java", "hblGetTransactionStatus", null, Logger.CONF,groupId);
			Logger.log("hblGetTransactionStatus- getRequestBody() :" + api.getRequestBody()+":", "HblIntegration.java", "hblGetTransactionStatus", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(hblRefNumber);			//2
			exrateData.add(rgtn);					//3
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);					//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHblTransactionStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("hblGetTransactionStatus- Error in calling insertHblTransactionStatus()", "HblIntegration.java", "hblGetTransactionStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHblTransactionStatus- "+userId+",insertResult:"+insertResult, "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("hblGetTransactionStatus- Daemon is stopped : " + api.toString() , "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO,groupId);	
				}
				
				String hblTxnStatusDes="",hblTxnStatusCode="",responseCode="",responseMessage="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingTag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "hblGetTransactionStatus", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "hblGetTransactionStatus", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "hblGetTransactionStatus", null, Logger.DEBUG,groupId);
						
						responseCode 		= parsedResponse.get("ResponseCode") == null ? ""  : parsedResponse.get("ResponseCode").trim();
						responseMessage 	= parsedResponse.get("ResponseMessage") == null ? ""  : parsedResponse.get("ResponseMessage").trim();
						
						feeResponse.put("responseCode", responseCode);
						feeResponse.put("responseMessage", responseMessage);
						
						if("SUCCESS".equalsIgnoreCase(responseMessage))
						{
							status="S";
							hblTxnStatusDes 		= parsedResponse.get("StatusDescription") == null ? ""  : parsedResponse.get("StatusDescription").trim();
							hblTxnStatusCode 		= parsedResponse.get("StatusCode") == null ? ""  : parsedResponse.get("StatusCode").trim();
							
							feeResponse.put("hblTxnStatusCode", hblTxnStatusCode);
							feeResponse.put("hblTxnStatusDes", hblTxnStatusDes);
						}
							
						feeResponse.put("status", status);
					}
					else
					{
						Logger.log("hblGetTransactionStatus parsedResponse Blank " + parsedResponse, "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("hblGetTransactionStatus API Response Blank: " + res, "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO,groupId);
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
					exrateData.add(hblTxnStatusCode);//5
					exrateData.add(hblTxnStatusDes);//6
					exrateData.add(responseCode);//7
					exrateData.add(responseMessage);//8
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateHblTransactionStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateHblTransactionStatus- Error while calling updateHblTransactionStatus exrateData : " + exrateData, "HblIntegration.java", "hblGetTransactionStatus", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("hblTRansactionStatus Integration is stopped due to issues " + api.toString() , "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO,groupId);
		}	
		
		Logger.log("hblTRansactionStatus Integration final feeResponse : " + feeResponse, "HblIntegration.java", "hblGetTransactionStatus", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> hblCreateTransaction(ArrayList <String[]> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		LocalDateTime now = LocalDateTime.now();
		HblIntegrationController mgCnt =new HblIntegrationController();
		String[] temp = (String[]) exData.get(0);
		
		String apiName				= "HBL_CREATE_TRANSACTION_BANK";
		String status 				= "F";
		String groupId				= temp[0]    == null ? "" : temp[0];
		String userId				= temp[1]    == null ? "" : temp[1];
		String rgtn					= temp[2]    == null ? "" : temp[2];
		String recvModeCode			= temp[3]    == null ? "" : temp[3];
		String senderFirstName		= temp[20]   == null ? "" : temp[20];
		String senderLastName		= temp[21]   == null ? "" : temp[21];
		String senderAddress		= temp[17]   == null ? "" : temp[17];
		String senderMobile			= temp[7]    == null ? "" : temp[7];
		String senderNationality	= temp[14]   == null ? "" : temp[14];
		String senderDoB			= temp[13]   == null ? "" : temp[13];
		String recvFirstName		= temp[22]   == null ? "" : temp[22];
		String recvLastName			= temp[23]   == null ? "" : temp[23];
		String relationShip			= temp[26]   == null ? "" : temp[26]; 
		String recvAccountNumber	= temp[8]    == null ? "" : temp[8];
		String recvNationality		= temp[27]   == null ? "" : temp[27];//need to discuss
		String recvBankName			= temp[10]   == null ? "" : temp[10];
		String recvBankCode			= temp[11]   == null ? "" : temp[11];
		String sendCurrency			= temp[32]   == null ? "" : temp[32];
		String recvCurrency			= temp[5]    == null ? "" : temp[5];
		String recvAmount			= temp[4]    == null ? "" : temp[4];
		String purpose				= temp[25]   == null ? "" : temp[25];
		String senderIdNumber		= temp[33]   == null ? "" : temp[33];
		String recvNickName			= temp[24]   == null ? "" : temp[24];
		String recvCountryCode		= temp[27]   == null ? "" : temp[27];
		
		String parsingTag			= "TransfertoAccountResponse";
		String res 					= "";
		String hblBankName="",hblBankCode="";
		
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			BankController bankCnt=new BankController();
			ArrayList hblBankReqData = new ArrayList();
			ArrayList hblBankResult= new ArrayList();
			
			hblBankReqData.add(groupId);
			hblBankReqData.add(recvCountryCode);
			hblBankReqData.add(recvBankName);
			hblBankReqData.add(recvBankCode);
			try
			{
				hblBankResult  = bankCnt.getHblBankDtls(hblBankReqData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getHblBankDts in checkTerraPayViewAccountStatus()  ", "API_Receiver.java","hblCreateTransaction", t, Logger.CRITICAL,groupId);
			}

			if(hblBankResult != null && hblBankResult.size() > 0)
			{
				String [] temp1	= (String []) hblBankResult.get(0);
				hblBankName  		= temp1[0] 	== null ? "" : temp1[0];
				hblBankCode			= temp1[1]  == null ? "" : temp1[1];
			}	
			
			Logger.log("INFO: getHblBankDtls for rgtn : "+rgtn+":"+hblBankName+","+hblBankCode, "API_Transactions.java", "hblCreateTransaction", null, Logger.INFO,groupId);
		}
		//name 
		if((senderFirstName.length()>50))
		{
			senderFirstName=senderFirstName.substring(0,50).trim();
		}
		if((senderLastName.length()>50))
		{
			senderLastName=senderLastName.substring(0,50).trim();
		}
		if((recvFirstName.length()>50))
		{
			recvFirstName=recvFirstName.substring(0,50).trim();
		}
		if((recvLastName.length()>50))
		{
			recvLastName=recvLastName.substring(0,50).trim();
		}
		if((senderAddress.length()>300))
		{
			senderAddress=senderAddress.substring(0,300).trim();
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", agentId="",soapAction="",transactionMode="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HblIntegration.java","hblCreateTransaction", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				agentId					= propMap.get("agentId") == null ? "" : propMap.get("agentId");
				soapAction				= propMap.get(apiName) == null ? "" : propMap.get(apiName);
				transactionMode			= propMap.get(transactionMode) == null ? "2" : propMap.get(transactionMode);
				
			}
			else
			{
				Logger.log("hblCreateTransaction  Api  properties not found  for userId  :", "HblIntegration.java", "hblCreateTransaction", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(agentId);
			reqValueList.add(rgtn);
			reqValueList.add(transactionMode);
			reqValueList.add(senderFirstName);
			reqValueList.add(senderLastName);
			reqValueList.add(senderAddress);
			reqValueList.add(senderMobile);
			reqValueList.add(senderNationality);
			reqValueList.add(senderDoB);
			reqValueList.add("");//optional
			reqValueList.add(recvFirstName);
			reqValueList.add(recvLastName);
			reqValueList.add(relationShip);
			reqValueList.add(recvAccountNumber);
			reqValueList.add(recvNationality);
			reqValueList.add(hblBankCode);
			reqValueList.add(sendCurrency);
			reqValueList.add(recvCurrency);
			reqValueList.add(recvAmount);
			reqValueList.add(purpose);
			reqValueList.add(senderIdNumber);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("hblCreateTransaction getURl() :" + api.getApiUrl()+":", "HblIntegration.java", "hblCreateTransaction", null, Logger.CONF,groupId);
			Logger.log("hblCreateTransaction- getRequestBody() :" + api.getRequestBody()+":", "HblIntegration.java", "hblCreateTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(recvNickName);			//2
			exrateData.add(rgtn);					//3
			exrateData.add(recvModeCode);			//4
			exrateData.add(sendCurrency);			//5
			exrateData.add(recvCurrency);			//6
			exrateData.add(recvAmount);				//7
			exrateData.add(api.getRequestBody());	//8
			exrateData.add(status);					//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHblCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertHblCreateTransaction", "HblIntegration.java", "hblCreateTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHblCreateTransaction- "+userId+",insertResult:"+insertResult, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("hblCreateTransaction- Daemon is stopped : " + api.toString() , "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);	
				}
				
				String hblTxnRefNumber="",responseCode="",responseMessage="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingTag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "hblCreateTransaction", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "hblCreateTransaction", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "hblCreateTransaction", null, Logger.DEBUG,groupId);
						
						responseCode 		= parsedResponse.get("ResponseCode") == null ? ""  : parsedResponse.get("ResponseCode").trim();
						responseMessage 	= parsedResponse.get("ResponseMessage") == null ? ""  : parsedResponse.get("ResponseMessage").trim();
						
						feeResponse.put("responseCode", responseCode);
						feeResponse.put("responseMessage", responseMessage);
						
						if("0001".equalsIgnoreCase(responseCode) || "0000".equalsIgnoreCase(responseCode))
						{
							status="S";
							hblTxnRefNumber = rgtn; //rgtn itself HBl Ref No
							feeResponse.put("hblRefNumber", hblTxnRefNumber);
						}
							
						feeResponse.put("status", status);
					}
					else
					{
						Logger.log("hblCreateTransaction parsedResponse Blank " + parsedResponse, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("hblCreateTransaction API Response Blank: " + res, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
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
					exrateData.add(hblTxnRefNumber);//5
					exrateData.add(responseCode);//6
					exrateData.add(responseMessage);//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = mgCnt.updateHblCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateHblCreateTransaction- Error while calling updateHblTransactionStatus exrateData : " + exrateData, "HblIntegration.java", "hblCreateTransaction", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("hblCreateTransactionBank Integration is stopped due to issues " + api.toString() , "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
		}	
		
		Logger.log("hblCreateTransactionBank Integration final feeResponse : " + feeResponse, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> hblCreateTransactionCashPickup(ArrayList <String[]> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		//String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
		LocalDateTime now = LocalDateTime.now();
		HblIntegrationController mgCnt =new HblIntegrationController();
		String[] temp = (String[]) exData.get(0);
		
		String apiName				= "HBL_CREATE_TRANSACTION_CASH";
		String status 				= "F";
		String groupId				= temp[0]    == null ? "" : temp[0];
		String userId				= temp[1]    == null ? "" : temp[1];
		String rgtn					= temp[2]    == null ? "" : temp[2];
		String recvModeCode			= temp[3]    == null ? "" : temp[3];
		String senderFirstName		= temp[20]   == null ? "" : temp[20];
		String senderLastName		= temp[21]   == null ? "" : temp[21];
		String senderAddress		= temp[17]   == null ? "" : temp[17];
		String senderMobile			= temp[7]    == null ? "" : temp[7];
		String senderNationality	= temp[14]   == null ? "" : temp[14];
		String senderDoB			= temp[13]   == null ? "" : temp[13];
		String recvFirstName		= temp[22]   == null ? "" : temp[22];
		String recvLastName			= temp[23]   == null ? "" : temp[23];
		String relationShip			= temp[26]   == null ? "" : temp[26]; 
		String recvNationality		= temp[27]   == null ? "" : temp[27]; //need to discuss
		String sendCurrency			= temp[32]   == null ? "" : temp[32];
		String recvCurrency			= temp[5]    == null ? "" : temp[5];
		String recvAmount			= temp[4]    == null ? "" : temp[4];
		String purpose				= temp[25]   == null ? "" : temp[25];
		String senderIdNumber		= temp[33]   == null ? "" : temp[33];
		String recvNickName			= temp[24]   == null ? "" : temp[24];
		String recvCountryCode		= temp[27]   == null ? "" : temp[27];
		
		String parsingTag			= "TransferCOTCResponse";
		String res 					= "";
		
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", agentId="",soapAction="",transactionMode="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HblIntegration.java","hblCreateTransaction", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				agentId					= propMap.get("agentId") == null ? "" : propMap.get("agentId");
				soapAction				= propMap.get(apiName) == null ? "" : propMap.get(apiName);
				transactionMode			= propMap.get(transactionMode) == null ? "2" : propMap.get(transactionMode);
			}
			else
			{
				Logger.log("hblCreateTransaction  Api  properties not found  for userId  :", "HblIntegration.java", "hblCreateTransaction", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(agentId);
			reqValueList.add(rgtn);
			reqValueList.add(transactionMode);
			reqValueList.add(senderFirstName);
			reqValueList.add(senderLastName);
			reqValueList.add(senderAddress);
			reqValueList.add(senderMobile);
			reqValueList.add(senderNationality);
			reqValueList.add(senderDoB);
			reqValueList.add("");//optional
			reqValueList.add(recvFirstName);
			reqValueList.add(recvLastName);
			reqValueList.add(relationShip);
			reqValueList.add(recvNationality);
			reqValueList.add(sendCurrency);
			reqValueList.add(recvCurrency);
			reqValueList.add(recvAmount);
			reqValueList.add(purpose);
			reqValueList.add(senderIdNumber);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("hblCreateTransaction getURl() :" + api.getApiUrl()+":", "HblIntegration.java", "hblCreateTransaction", null, Logger.CONF,groupId);
			Logger.log("hblCreateTransaction- getRequestBody() :" + api.getRequestBody()+":", "HblIntegration.java", "hblCreateTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(recvNickName);			//2
			exrateData.add(rgtn);					//3
			exrateData.add(recvModeCode);			//4
			exrateData.add(sendCurrency);			//5
			exrateData.add(recvCurrency);			//6
			exrateData.add(recvAmount);				//7
			exrateData.add(api.getRequestBody());	//8
			exrateData.add(status);					//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHblCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("insertHblCreateTransaction", "HblIntegration.java", "hblCreateTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHblCreateTransaction- "+userId+",insertResult:"+insertResult, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("hblCreateTransaction- Daemon is stopped : " + api.toString() , "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);	
				}
				
				String hblTxnRefNumber="",responseCode="",responseMessage="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingTag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "hblCreateTransaction", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "hblCreateTransaction", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "hblCreateTransaction", null, Logger.DEBUG,groupId);
						
						responseCode 		= parsedResponse.get("ResponseCode") == null ? ""  : parsedResponse.get("ResponseCode").trim();
						responseMessage 	= parsedResponse.get("ResponseMessage") == null ? ""  : parsedResponse.get("ResponseMessage").trim();
						
						feeResponse.put("responseCode", responseCode);
						feeResponse.put("responseMessage", responseMessage);
						
						if("0001".equalsIgnoreCase(responseCode) || "0000".equalsIgnoreCase(responseCode))
						{
							status="S";
							hblTxnRefNumber = rgtn; //rgtn itself HBl Ref No
							feeResponse.put("hblRefNumber", hblTxnRefNumber);
						}
							
						feeResponse.put("status", status);
					}
					else
					{
						Logger.log("hblCreateTransaction parsedResponse Blank " + parsedResponse, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("hblCreateTransaction API Response Blank: " + res, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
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
					exrateData.add(hblTxnRefNumber);//5
					exrateData.add(responseCode);//6
					exrateData.add(responseMessage);//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = mgCnt.updateHblCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateHblCreateTransaction- Error while calling updateHblTransactionStatus exrateData : " + exrateData, "HblIntegration.java", "hblCreateTransaction", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("HBL CASHPICKUP Integration is stopped due to issues " + api.toString() , "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
		}	
		
		Logger.log("HBLCASHPICKUP Integration final feeResponse : " + feeResponse, "HblIntegration.java", "hblCreateTransaction", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> hblCancelTransaction(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		HblIntegrationController mgCnt =new HblIntegrationController();
		
		String apiName				= "HBL_CANCEL_TRANSACTION";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn					= exData.get(2) == null ? "" : exData.get(2);
		String hblRefNumber			= exData.get(3) == null ? "" : exData.get(3);
		String parsingTag			= "AmendmentCancelationResponse";
		String res 					= "";
		

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", username="", password="", agentId="",soapAction="";
			
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "HblIntegration.java","hblCancelTransaction", t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				agentId					= propMap.get("agentId") == null ? "" : propMap.get("agentId");
				soapAction				= propMap.get(apiName) == null ? "" : propMap.get(apiName);
			}
			else
			{
				Logger.log("hblCancelTransaction  Api  properties not found  for userId  :", "HblIntegration.java", "hblCancelTransaction", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(username);
			reqValueList.add(password);
			reqValueList.add(agentId);
			reqValueList.add(hblRefNumber);
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("hblCancelTransaction getURl() :" + api.getApiUrl()+":", "HblIntegration.java", "hblCancelTransaction", null, Logger.CONF,groupId);
			Logger.log("hblCancelTransaction- getRequestBody() :" + api.getRequestBody()+":", "HblIntegration.java", "hblCancelTransaction", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);				//0
			exrateData.add(userId);					//1
			exrateData.add(rgtn);					//2
			exrateData.add(hblRefNumber);			//3
			exrateData.add(api.getRequestBody());	//4
			exrateData.add(status);					//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertHblCancelTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("hblCancelTransaction- Error in calling insertHblCancelTransaction()", "HblIntegration.java", "hblCancelTransaction", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertHblCancelTransaction- "+userId+",insertResult:"+insertResult, "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("hblCancelTransaction- Daemon is stopped : " + api.toString() , "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO,groupId);	
				}
				
				String hblTxnStatusDes="",hblTxnStatusCode="",responseCode="",responseMessage="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,parsingTag);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "hblCancelTransaction", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "hblCancelTransaction", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "hblCancelTransaction", null, Logger.DEBUG,groupId);
						
						responseCode 		= parsedResponse.get("ResponseCode") == null ? ""  : parsedResponse.get("ResponseCode").trim();
						responseMessage 	= parsedResponse.get("ResponseMessage") == null ? ""  : parsedResponse.get("ResponseMessage").trim();
						
						feeResponse.put("responseCode", responseCode);
						feeResponse.put("responseMessage", responseMessage);
						
						if("0000".equalsIgnoreCase(responseMessage))
						{
							status="S";
						}
							
						feeResponse.put("status", status);
					}
					else
					{
						Logger.log("hblCancelTransaction parsedResponse Blank " + parsedResponse, "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO,groupId);
					}
				}
				else
				{
					Logger.log("hblCancelTransaction API Response Blank: " + res, "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO,groupId);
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
					exrateData.add(responseCode);	//5
					exrateData.add(responseMessage);//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
					try
					{
						updateResult = mgCnt.updateHblCancelTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateHblCancelTransaction- Error while calling updateHblCancelTransaction exrateData : " + exrateData, "HblIntegration.java", "hblCancelTransaction", t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("hblTRansactionStatus Integration is stopped due to issues " + api.toString() , "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO,groupId);
		}	
		
		Logger.log("hblTRansactionStatus Integration final feeResponse : " + feeResponse, "HblIntegration.java", "hblCancelTransaction", null, Logger.INFO,groupId);
		
		return feeResponse;
	}
}

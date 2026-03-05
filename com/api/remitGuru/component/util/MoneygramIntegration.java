package com.api.remitGuru.component.util;

import java.io.IOException;
import java.io.StringReader;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.joda.time.format.DateTimeFormat;
import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.MoneygramIntegrationController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class MoneygramIntegration 
{
	static String propApiName ="MONEYGRAM_INTEGRATIONS";

	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	
	public HashMap<String, String> moneygramFeeLookup(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName				= "MONEYGRAM_FEELOOKUP";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String nickname				= exData.get(2) == null ? "" : exData.get(2);
		String amount				= exData.get(3) == null ? "" : exData.get(3);
		String receiveCountry		= exData.get(4) == null ? "" : exData.get(4);
		String receiveCurrency		= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode			= exData.get(6) == null ? "" : exData.get(6);
		String allOptions			= "true";//exData.get(7) == null ? "" : exData.get(7);
		String timeStamp			= exData.get(8) == null ? "" : exData.get(8);
		String enteredAmountCurrency= exData.get(9) == null ? "" : exData.get(9);
		String sendCurrency			= exData.get(10) == null ? "" : exData.get(10);
		String res = "";
		String recvIsoCountryCode="";
		
		
		//get receiver ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
		try
		{
			countryDtls = countryCnt.getCountryDetails(receiveCountry,groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails()", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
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
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String errorCode="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in terrapayFetchRate at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID			= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID					= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence			= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token					= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion				= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				tpOriginCountry			= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent				= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("moneygramFeeLookup  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			    
			String deliveryOption="";
			if ("DC".equals(recvModeCode))
			{
				deliveryOption="BANK_DEPOSIT";
			}
			else if ("MW".equals(recvModeCode))
			{
				deliveryOption="DIRECT_TO_ACCT";
			}
			else if ("CP".equals(recvModeCode))
			{
				deliveryOption="WILL_CALL";
			} 
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//timestamp
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);
			reqValueList.add(channelType);
			reqValueList.add(targetAudience);
			reqValueList.add(productType);
			
			if(receiveCurrency.equals(enteredAmountCurrency))
			{
				reqValueList.add("<receiveAmount>"+amount+"</receiveAmount>");//10
			}
			else
			{
				reqValueList.add("<amountExcludingFee>"+amount+"</amountExcludingFee>");//10
			}
			
			reqValueList.add(recvIsoCountryCode);
			reqValueList.add(deliveryOption);
			reqValueList.add(receiveCurrency);
			reqValueList.add(sendCurrency);
			reqValueList.add(allOptions);//15
			reqValueList.add(userId.substring(0, 7));//16 operatorName
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramFeeLookup getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log("moneygramFeeLookup- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(nickname);//2
			exrateData.add(sendCurrency);//3
			exrateData.add(enteredAmountCurrency);//4
			exrateData.add(receiveCountry);//5
			exrateData.add(receiveCurrency);//6
			exrateData.add(amount);//7
			exrateData.add(recvModeCode);//8
			exrateData.add(api.getRequestBody());//9
			exrateData.add(status);//10
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11 updatedUlId	
						
			int insertResult	= -1;
			try
			{
				insertResult = mgCnt.insertMoneygramFeeLookupDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("moneygramFeeLookup- Error in calling insertMoneygramFeeLookupDtls()", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertResult : "+insertResult, "MoneygramIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("moneygramFeeLookup- Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				String recvAmount="",receiveAgentID="",faultcode="",exRate="",sendAmount="",curIndicator="",totalSendFees="",totalSendTaxes = "",totalAmountToCollect="",mgiTxnSesId="";
				String receiveFee="",receiveFeeTax="",finalReceiveAmount="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMapMgFeeLookup(res,groupId,"ac:feeLookupResponse",recvIsoCountryCode,receiveCurrency,deliveryOption);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
						
						recvAmount 				= parsedResponse.get("ac:receiveAmount") == null ? ""  : parsedResponse.get("ac:receiveAmount");
						mgiTxnSesId 			= parsedResponse.get("ac:mgiTransactionSessionID") == null ? ""  : parsedResponse.get("ac:mgiTransactionSessionID");
						sendAmount 				= parsedResponse.get("ac:sendAmount") == null ? ""  : parsedResponse.get("ac:sendAmount");
						totalSendFees 			= parsedResponse.get("ac:totalSendFees") == null ? ""  : parsedResponse.get("ac:totalSendFees");
						totalAmountToCollect 	= parsedResponse.get("ac:totalAmountToCollect") == null ? ""  : parsedResponse.get("ac:totalAmountToCollect");
						totalSendTaxes 			= parsedResponse.get("ac:totalSendTaxes") == null ? ""  : parsedResponse.get("ac:totalSendTaxes");
						curIndicator 			= parsedResponse.get("ac:validCurrencyIndicator") == null ? ""  : parsedResponse.get("ac:validCurrencyIndicator");
						receiveAgentID 			= parsedResponse.get("ac:receiveAgentID") == null ? ""  : parsedResponse.get("ac:receiveAgentID");
						faultcode 				= parsedResponse.get("ac:errorString") == null ? ""  : parsedResponse.get("ac:errorString");
						exRate 					= parsedResponse.get("ac:validExchangeRate") == null ? ""  : parsedResponse.get("ac:validExchangeRate");
						receiveFee 				= parsedResponse.get("ac:totalReceiveFees") == null ? ""  : parsedResponse.get("ac:totalReceiveFees");
						receiveFeeTax 			= parsedResponse.get("ac:totalReceiveTaxes") == null ? ""  : parsedResponse.get("ac:totalReceiveTaxes");
						finalReceiveAmount 		= parsedResponse.get("ac:totalReceiveAmount") == null ? ""  : parsedResponse.get("ac:totalReceiveAmount");
						errorCode		 		= parsedResponse.get("ac:errorCode") == null ? ""  : parsedResponse.get("ac:errorCode");

					/*	if ("false".equalsIgnoreCase(curIndicator))
						{
							exRate 				= parsedResponse.get("ac:estimatedExchangeRate") == null ? ""  : parsedResponse.get("ac:estimatedExchangeRate");
						}
						else
						{
							exRate 				= parsedResponse.get("ac:validExchangeRate") == null ? ""  : parsedResponse.get("ac:validExchangeRate");
						}*/
						
						feeResponse.put("recvAmount", recvAmount);
						feeResponse.put("exRate", exRate);
						feeResponse.put("mgiTxnSesId", mgiTxnSesId);
						feeResponse.put("sendAmount", sendAmount);
						feeResponse.put("totalSendFees", totalSendFees);
						feeResponse.put("totalSendTaxes", totalSendTaxes);
						feeResponse.put("totalAmountToCollect", totalAmountToCollect);
						feeResponse.put("receiveAgentID", receiveAgentID);
						feeResponse.put("error", faultcode);
						feeResponse.put("currencyIndicator", curIndicator);
						feeResponse.put("receiveFee", receiveFee);
						feeResponse.put("receiveFeeTax", receiveFeeTax);
						feeResponse.put("finalReceiveAmount", finalReceiveAmount);
						feeResponse.put("errorCode", errorCode);
					}
				}
				else
				{
					Logger.log("moneygramFeeLookup Response Blank: " + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if(null != exRate && !"".equals(exRate))
					{
						status="S";
					}
				
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(recvAmount);//5
					exrateData.add(exRate);//6
					exrateData.add(sendAmount);//7
					exrateData.add(totalSendFees);//8
					exrateData.add(totalSendTaxes);//9
					exrateData.add(totalAmountToCollect);//10
					exrateData.add(mgiTxnSesId);//11
					exrateData.add(curIndicator);//12
					exrateData.add(receiveAgentID);//13
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//14
					
					try
					{
						updateResult = mgCnt.updateMoneygramFeeLookupDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateMoneygramFeeLookupDtls- Error while calling updateMoneygramFeeLookupDtls exrateData : " + exrateData, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("MoneygramFeeLookupDtls Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("MoneygramFeeLookupDtls Integration final feeResponse : " + feeResponse, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	Logger.log("tagName : " + tagName +  " actual Response  : " + xmlString  , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	Logger.log("xmlMap : " + xmlMap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		  //feeLookUp    		
        		if("ac:feeLookupResponse".equals(tagName)) //EOTP RESPONSEgetFieldsForProductResponse
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("soap : " + soap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soapenv:Body");
        			
                	Logger.log("body : " + body.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
                		
                	//success response
                	if (body.get("ac:feeLookupResponse")!=null)
                	{
                		HashMap<String,Object> feeLookupResponse =  (HashMap<String,Object>)body.get("ac:feeLookupResponse");
            			
                    	Logger.log("feeLookupResponse : " + feeLookupResponse.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

            			HashMap<String,Object> feeInfo =  (HashMap<String,Object>)feeLookupResponse.get("ac:feeInfo");
                    	
            			Logger.log("feeInfo : " + feeInfo.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

            			
                		for (Map.Entry<String, Object> m : feeInfo.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
    					
            			HashMap<String,Object> sendAmounts =  (HashMap<String,Object>)feeInfo.get("ac:sendAmounts");
                    	
            			Logger.log("sendAmounts : " + sendAmounts.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					for (Map.Entry<String, Object> m : sendAmounts.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
    					
    					HashMap<String,Object> receiveAmounts =  (HashMap<String,Object>)feeInfo.get("ac:receiveAmounts");
                    	
            			Logger.log("receiveAmounts : " + receiveAmounts.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					for (Map.Entry<String, Object> m : receiveAmounts.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                	}
					//Failure Response if any
					if (body.get("soapenv:Fault")!=null)
					{
						HashMap<String,Object> fault =  (HashMap<String,Object>)body.get("soapenv:Fault");
	        			
	                	Logger.log("Feelookup Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
						}
    					
					}
        		}
        		//GFFP
        		if("ac:getFieldsForProductResponse".equals(tagName)) //EOTP RESPONSE getFieldsForProductResponse
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("soap : " + soap.toString() , "API_Integrations.java", "moneygramGFFP", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soapenv:Body");
        			
                	Logger.log("body : " + body.toString() , "API_Integrations.java", "moneygramGFFP", null, Logger.INFO, groupId);
                		
                	//success response
                	if (body.get("ac:getFieldsForProductResponse")!=null)
                	{
                		HashMap<String,Object> gffpRes =  (HashMap<String,Object>)body.get("ac:getFieldsForProductResponse");
	        			
	                	Logger.log("getFieldsForProductResponse : " + gffpRes.toString() , "API_Integrations.java", "moneygramGFFP", null, Logger.INFO, groupId);

	                	HashMap<String,Object> fqdoInfo =  (HashMap<String,Object>)gffpRes.get("ac:fqdoInfo");
	        			
	                	Logger.log("fqdoInfo : " + fqdoInfo.toString() , "API_Integrations.java", "moneygramGFFP", null, Logger.INFO, groupId);

	                	for (Map.Entry<String, Object> m : fqdoInfo.entrySet()) 
						{
	        				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
	        			}
                	}
                	//failure response
                	if (body.get("soapenv:Fault")!=null)
					{
                		HashMap<String,Object> fault =  (HashMap<String,Object>)body.get("soapenv:Fault");
	        			
	                	Logger.log("Feelookup Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
						}
					}
        		}
        		
        		//ac:sendValidationResponse
        		if("ac:sendValidationResponse".equals(tagName)) //EOTP RESPONSEgetFieldsForProductResponse
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("soap : " + soap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soapenv:Body");
        			
                	Logger.log("body : " + body.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
                		
                	//success response
                	if (body.get("ac:sendValidationResponse")!=null)
                	{
                		HashMap<String,Object> sendValidationResponse =  (HashMap<String,Object>)body.get("ac:sendValidationResponse");
            			
                    	Logger.log("sendValidationResponse : " + sendValidationResponse.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

            			
                		for (Map.Entry<String, Object> m : sendValidationResponse.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                		
                		String disclosureText=sendValidationResponse.get("ac:disclosureText")==null ? "":sendValidationResponse.get("ac:disclosureText").toString();
                		
                		if (null != disclosureText && !"".equalsIgnoreCase(disclosureText))
                		{
                			disclosureText=disclosureText.replace(":", "");
                			
                			JSONArray ary = new JSONArray(disclosureText);

                    		for (int i = 0; i < ary.length(); i++) 
                    		{
                    			JSONObject jsonobject = ary.getJSONObject(i);
                    							
                    			if (jsonobject.getString("aclongLanguageCode").equalsIgnoreCase("ENG"))
                    			{
                    				String msg=jsonobject.getString("actextTranslation");
                    				
                    				if (null != msg && !"".equals(msg))
                    				{
                    					respMap.put("disclosureText", msg);
                    				}
    								Logger.log("disclosureText : " + msg, "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupId);
    								
    								break;
                    			}
                    		}
                		}
                		//respMap.put("ac:disclosureText", sendValidationResponse.get("ac:disclosureText")==null ? "":sendValidationResponse.get("ac:disclosureText").toString());
    					
            			HashMap<String,Object> sendAmounts =  (HashMap<String,Object>)sendValidationResponse.get("ac:sendAmounts");
                    	
            			Logger.log("sendAmounts : " + sendAmounts.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					for (Map.Entry<String, Object> m : sendAmounts.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
    					
    					HashMap<String,Object> receiveAmounts =  (HashMap<String,Object>)sendValidationResponse.get("ac:receiveAmounts");
                    	
            			Logger.log("receiveAmounts : " + receiveAmounts.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					for (Map.Entry<String, Object> m : receiveAmounts.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                	}
					//Failure Response if any
					if (body.get("soapenv:Fault")!=null)
					{
						HashMap<String,Object> fault =  (HashMap<String,Object>)body.get("soapenv:Fault");
	        			
	                	Logger.log("Feelookup Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
						}
					}
        		}
        		
        		//commit transactions
        		if("ac:commitTransactionResponse".equals(tagName)) //EOTP RESPONSEgetFieldsForProductResponse
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("soap : " + soap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soapenv:Body");
        			
                	Logger.log("body : " + body.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
                		
                	//success response
                	if (body.get("ac:commitTransactionResponse")!=null)
                	{
                		HashMap<String,Object> commitTransactionResponse =  (HashMap<String,Object>)body.get("ac:commitTransactionResponse");
            			
                    	Logger.log("ac:commitTransactionResponse : " + commitTransactionResponse.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : commitTransactionResponse.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
    					
                	}
					//Failure Response if any
					if (body.get("soapenv:Fault")!=null)
					{
						HashMap<String,Object> fault =  (HashMap<String,Object>)body.get("soapenv:Fault");
	        			
	                	Logger.log("Feelookup Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
						}
					}
        		}
        		
        		//ac:detailLookupResponse
        		
        		if("ac:detailLookupResponse".equals(tagName)) //EOTP RESPONSEgetFieldsForProductResponse
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("soap : " + soap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soapenv:Body");
        			
                	Logger.log("body : " + body.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
                		
                	//success response
                	if (body.get("ac:detailLookupResponse")!=null)
                	{
                		HashMap<String,Object> detailLookupResponse =  (HashMap<String,Object>)body.get("ac:detailLookupResponse");
            			
                    	Logger.log("ac:detailLookupResponse : " + detailLookupResponse.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : detailLookupResponse.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
                		
                		HashMap<String,Object> sendAmounts =  (HashMap<String,Object>)detailLookupResponse.get("ac:sendAmounts");
                    	
            			Logger.log("sendAmounts : " + sendAmounts.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					for (Map.Entry<String, Object> m : sendAmounts.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
    					
    					HashMap<String,Object> receiveAmounts =  (HashMap<String,Object>)detailLookupResponse.get("ac:receiveAmounts");
                    	
            			Logger.log("receiveAmounts : " + receiveAmounts.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					for (Map.Entry<String, Object> m : receiveAmounts.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
    					
                	}
					//Failure Response if any
					if (body.get("soapenv:Fault")!=null)
					{
						HashMap<String,Object> fault =  (HashMap<String,Object>)body.get("soapenv:Fault");
	        			
	                	Logger.log("Feelookup Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
						}
					}
        		}
        		//sendReversalResponse API

        		if("ac:sendReversalResponse".equals(tagName)) //EOTP RESPONSEgetFieldsForProductResponse
        		{
        			HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("soap : " + soap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> body =  (HashMap<String,Object>)soap.get("soapenv:Body");
        			
                	Logger.log("body : " + body.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
                		
                	//success response
                	if (body.get("ac:sendReversalResponse")!=null)
                	{
                		HashMap<String,Object> sendReversalResponse =  (HashMap<String,Object>)body.get("ac:sendReversalResponse");
            			
                    	Logger.log("ac:sendReversalResponse : " + sendReversalResponse.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

                		for (Map.Entry<String, Object> m : sendReversalResponse.entrySet()) 
    					{
            				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
            			}
    					
                	}
					//Failure Response if any
					if (body.get("soapenv:Fault")!=null)
					{
						HashMap<String,Object> fault =  (HashMap<String,Object>)body.get("soapenv:Fault");
	        			
	                	Logger.log("ac:sendReversalResponse Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("ac:sendReversalResponse-detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("ac:sendReversalResponse-errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) respMap.put(m.getKey(), (String) m.getValue());
						}
					}
        		}
        		
        		
        	 }
        }
        catch(Throwable t)
		{
			Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
		}

        return respMap;
    }
	
	
	
	public String moneygramGFFP(ArrayList <String> exData) 
	{
		HashMap<String, String> parsedResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName					= "MONEYGRAM_GFFP";
		String status 					= "S";
		String groupId					= exData.get(0) == null ? "" : exData.get(0);
		String userId					= exData.get(1) == null ? "" : exData.get(1);
		String nickname					= exData.get(2) == null ? "" : exData.get(2);
		String amount					= exData.get(3) == null ? "" : exData.get(3);
		String receiveCountry			= exData.get(4) == null ? "" : exData.get(4);
		String receiveCurrency			= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode				= exData.get(6) == null ? "" : exData.get(6);
		String sendCntCurCode			= exData.get(7) == null ? "" : exData.get(7);
		String sendCountry				= exData.get(8) == null ? "" : exData.get(8);
		String mgiTransactionSessionID 	= exData.get(9) == null ? "" : exData.get(9);
		String recvAgId					= exData.get(10) == null ? "" : exData.get(10);
		String allOptions				= "false";
		String timeStamp				= "";
		String res = "";
		String recvIsoCountryCode="";
		
		
		//get receiver ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
		try
		{
			countryDtls = countryCnt.getCountryDetails(receiveCountry,groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails()", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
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
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String formFreeStaging="",consumerId="",thirdPartyType="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in moneygramGFFP at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID		= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID				= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence		= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion			= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				formFreeStaging			= propMap.get("formFreeStaging") == null ? "" : propMap.get("formFreeStaging");
				consumerId				= propMap.get("consumerId") == null ? "" : propMap.get("consumerId");
				thirdPartyType			= propMap.get("thirdPartyType") == null ? "" : propMap.get("thirdPartyType");
				//tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				//tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			
			}
			else
			{
				Logger.log("moneygramGFFP  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
				
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			    
			String deliveryOption="", receiveAgentID="";
			if ("DC".equals(recvModeCode))
			{
				deliveryOption="BANK_DEPOSIT";
				receiveAgentID="<receiveAgentID>"+recvAgId+"</receiveAgentID>" ;
			}
			else if ("MW".equals(recvModeCode))
			{
				deliveryOption="DIRECT_TO_ACCT";
				receiveAgentID="<receiveAgentID>"+recvAgId+"</receiveAgentID>" ;
			}
			else if ("CP".equals(recvModeCode))
			{
				deliveryOption="WILL_CALL";
				receiveAgentID="";
			} 
			
			
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//4
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);
			reqValueList.add(channelType);//7
			reqValueList.add(targetAudience);//8
			reqValueList.add(recvIsoCountryCode);//9
			reqValueList.add(deliveryOption);
			reqValueList.add(thirdPartyType);//11
			reqValueList.add(receiveAgentID);//12
			reqValueList.add(receiveCurrency);//13
			reqValueList.add(amount);//14
			reqValueList.add(sendCntCurCode);//15
			reqValueList.add(productType);//16
			reqValueList.add(userId);//17
			reqValueList.add(formFreeStaging);//18
			reqValueList.add(mgiTransactionSessionID);//19
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramGFFP getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log("moneygramGFFP- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(nickname);//2
			exrateData.add(sendCountry);//3
			exrateData.add(sendCntCurCode);//4
			exrateData.add(receiveCountry);//5
			exrateData.add(receiveCurrency);//6
			exrateData.add(amount);//7
			exrateData.add(recvModeCode);//8
			exrateData.add(api.getRequestBody());//9
			exrateData.add(status);//10
			exrateData.add(mgiTransactionSessionID);//11
			exrateData.add(receiveAgentID);//12
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //13 updatedUlId	
						
			int insertResult	= -1;

			try
			{
				insertResult = mgCnt.insertMoneygramGFFPDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("MoneygramGFFPDtls- Error in calling insertMoneygramGFFPDtls()", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertMoneygramGFFPDtls-Result : "+insertResult, "MoneygramIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("MONEYGRAM_GFFP- Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				String displayName="",faultcode="";
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,"ac:getFieldsForProductResponse");
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
						
						displayName 			= parsedResponse.get("ac:deliveryOptionDisplayName") == null ? ""  : parsedResponse.get("ac:deliveryOptionDisplayName");
						faultcode 				= parsedResponse.get("ac:errorString") == null ? ""  : parsedResponse.get("ac:errorString");

					}
					
				}
				else
				{
					Logger.log("MONEYGRAM_GFFP Response Blank: " + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);

				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if(null != faultcode && !"".equals(faultcode))
					{
						status="F";
					}
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//5
					
					try
					{
						updateResult = mgCnt.updateMoneygramGFFPDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateMoneygramGFFPDtls- Error while calling updateMoneygramFeeLookupDtls exrateData : " + exrateData, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				
			}
		}	
		else
		{
			Logger.log("GFFP Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("GFFP Integration response : " + parsedResponse, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return res;
	}
	
	public HashMap<String, String> moneygramSendValidationDC(ArrayList <String[]> exData,String mgiSesId,String recvAgId,String convSendAmount,String sendCurrencyCode) 
	{
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		String[] temp = (String[]) exData.get(0);

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)temp[0]);
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName				= "MONEYGRAM_SEND_VALIDATION_DC";
		String status 				= "F";
		String groupId				= temp[0]   == null ? "" : temp[0];
		String userId				= temp[1] == null ? "" : temp[1];
		String nickname				= temp[24] == null ? "" : temp[24];
		String amount				= convSendAmount;
		String receiveCountry		= temp[31] == null ? "" : temp[31];
		String receiveCurrency		= temp[5] == null ? "" : temp[5];
		String recvModeCode			= temp[3] == null ? "" : temp[3];
		String allOptions			= "false";
		String timeStamp			= "";
		String exteredAmountCurrency= sendCurrencyCode;
		String sendCountry			= temp[32] == null ? "" : temp[32];//senderCountry,senderPhotoIdCountry
		String accountNumber				= temp[8] == null ? "" : temp[8];
		String senderFirstName				= temp[20] == null ? "" : temp[20].trim();
		String senderLastName				= temp[21] == null ? "" : temp[21].trim();
		String senderAddress				= temp[17] == null ? "" : temp[17];
		String senderCity					= temp[18] == null ? "" : temp[18];
		//String senderCountry				= temp[18] == null ? "" : temp[18];
		String senderMobile					= temp[33] == null ? "" : temp[33];
		String receiverFirstName			= temp[22] == null ? "" : temp[22].trim();
		String receiverLastName				= temp[23] == null ? "" : temp[23].trim();
		String senderPhotoIdType			= "GOV";
		String senderPhotoIdNumber			= temp[30] == null ? "" : temp[30];
		String senderPhotoIdExpiryDate		= temp[29] == null ? "" : temp[29];
		//String senderPhotoIdCountry		= temp[24] == null ? "" : temp[24];
		String senderDOB					= temp[13] == null ? "" : temp[13];
		String senderOccupation				= temp[36] == null ? "" : temp[36];
		String sendPurposeOfTransaction		= temp[25] == null ? "" : temp[25];
		String sourceOfFunds				= temp[26] == null ? "" : temp[26];
		String relationshipToReceiver		= temp[27] == null ? "" : temp[27];
		String rgtn							= temp[2] == null ? "" : temp[2];
		String bankName						= temp[10] == null ? "" : temp[10]; 
		String bankCode						= temp[11] == null ? "" : temp[11];
		String mobileWalletName				= temp[16] == null ? "" : temp[16];
		String recvMobile					= temp[12] == null ? "" : temp[12];
		//String sendCurrencyCode				= temp[35] == null ? "" : temp[35];
		String senderZip					= temp[37] == null ? "" : temp[37];
		String senderNationality			= temp[14] == null ? "" : temp[14];
		String receiverCity					= temp[38] == null ? "" : temp[38];
		String receiverState				= temp[38] == null ? "" : temp[38];
		String recvMiddleName				= temp[40] == null ? "" : temp[40];
		String purposeOfFund				= "";
		String accType						= temp[9] == null ? "" : temp[9]; //testing USA - 32:Saving 22:Checking
		String res = "", recvIsoCountryCode="",senderIsoCountryCode="",deliveryOption="",senderNationalityIsoCode="";
		
		String mgiTransactionSessionID 		= mgiSesId;
		String receiveAgentID				= recvAgId;
		String senderHomePhoneCountryCode="", senderHomePhone="", mgRecvMobile="",mgRecvMobileCode="",mgAccType="";
		String mgPhotoIdExpiry="";
    	String senderAddress1="",senderAddress2="";
    	
    	if(null!=receiverCity && !"".equals(receiverCity))
    	{
    		receiverCity=receiverCity.replaceAll("[^a-zA-Z]", "");
    	}
    	if(null!=receiverState && !"".equals(receiverState))
    	{
    		receiverState=receiverState.replaceAll("[^a-zA-Z]", "");
    	}
    	
    	if(null!=senderAddress && !"".equals(senderAddress))
		{
    		senderAddress=senderAddress.replaceAll("[^a-zA-Z0-9-,. ]", "");
    		
    		if ("AE".equalsIgnoreCase(sendCountry))
    		{
    			senderAddress1= senderAddress.substring(0,7).trim();
				senderAddress2= senderAddress.substring(8,senderAddress.length()).trim();
						
				boolean letterContainFlag1 = senderAddress1.matches(".*[a-zA-Z]+.*");
	    		if (letterContainFlag1==false)
	    		{
	    			senderAddress1="ADD-"+senderAddress1;
	    		}
	    		
	    		boolean letterContainFlag2 = senderAddress2.matches(".*[a-zA-Z]+.*");
	    		if (letterContainFlag2==false)
	    		{
	    			senderAddress2="ADD-"+senderAddress2;
	    		}
	    		if (senderAddress2.length()>80)
				{
					senderAddress2=senderAddress2.substring(0,80).trim();
				}
    		}
    		else
    		{
    			if (senderAddress.contains(","))
    			{
    				try
    				{
    					senderAddress1 = senderAddress.split(",",2)[0].trim();
    					senderAddress2 = senderAddress.split(",",2)[1].trim();
    				}
    				catch(Throwable t)
    				{
    					Logger.log("Error while splitting senderAddress1 :code" + userId, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL,groupId);
    				}
    				
    				if (senderAddress1.length()>30)
    				{
    					senderAddress1= senderAddress1.substring(0,30).trim();
    				}
    				if (senderAddress2.length()>80)
    				{
    					senderAddress2= senderAddress2.substring(0,80).trim();
    				}
    			}
    			else if (senderAddress.length()<30)
    			{
    				senderAddress1= senderAddress.trim();
    				senderAddress2= senderAddress.trim();
    			}
    			else if (senderAddress.length()>=30)
    			{
    				senderAddress1= senderAddress.substring(0,25).trim();
    				senderAddress2= senderAddress.substring(26,senderAddress.length()).trim();
    				
    				if (senderAddress2.length()>80)
    				{
    					senderAddress2= senderAddress2.substring(0,80).trim();
    				}
    			}
    		}
			
		}
    	
		if(null!=senderMobile && !"".equals(senderMobile))
		{
			try
			{
				senderHomePhoneCountryCode = senderMobile.split("-")[0];
				senderHomePhone = senderMobile.split("-")[1];
			}
			catch(Throwable t)
			{
				Logger.log("Error while splitting senderMobile : " + senderMobile, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL,groupId);
			}
		}
		
		String mgBankName="",mgBankCode="",mgBankBranch="";
		//moneygram bank details
		if("DC".equalsIgnoreCase(recvModeCode))
		{
			BankController bankCnt=new BankController();
			ArrayList mgBankReqData = new ArrayList();
			ArrayList mgBankResult= new ArrayList();
			
			mgBankReqData.add(groupId);
			mgBankReqData.add(receiveCountry);
			mgBankReqData.add(bankName);
			mgBankReqData.add(bankCode);
			try
			{
				mgBankResult  = bankCnt.getMoneygramBankDtls(mgBankReqData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getMoneygramBankDtls ()  ", "API_Receiver.java",apiName, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("INFO: getMoneygramBankDtls for userId : "+userId+":"+mgBankResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
			
			if(mgBankResult != null && mgBankResult.size() > 0)
			{
				String [] temp1	= (String []) mgBankResult.get(0);
				mgBankName  	= temp1[0] == null ? "" : temp1[0];
				mgBankCode		= temp1[1]   == null ? "" : temp1[1];
				mgBankBranch	= temp1[2]   == null ? "" : temp1[2];
			}	
		}
		
		//get sender/receiver/nationality ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
				
		try
		{
			countryDtls = countryCnt.getCountryList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails() MONEYGRAM-", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
		}
		if(countryDtls != null && countryDtls.size() > 0)
		{
			String cntCode="";
			for(int x = 0; x < countryDtls.size(); x++)
			{	
				cntCode="";
				String [] cntTemp		= (String [])countryDtls.get(x);
				
				cntCode = cntTemp[0] == null ? "" : cntTemp[0];
				
				if (sendCountry.equalsIgnoreCase(cntCode))
				{
					senderIsoCountryCode=cntTemp[2] == null ? "" : cntTemp[2];
				}
				if (receiveCountry.equalsIgnoreCase(cntCode))
				{
					recvIsoCountryCode=cntTemp[2] == null ? "" : cntTemp[2];
				}
				if (senderNationality.equalsIgnoreCase(cntCode))
				{
					senderNationalityIsoCode=cntTemp[2] == null ? "" : cntTemp[2];
				}
			}
		}		
		
		//get bank details/Wallet Details country wise
		String bankDetails="";
		if ("DC".equals(recvModeCode))
		{
			deliveryOption="BANK_DEPOSIT";
			if ("US".equals(receiveCountry))
			{
				mgAccType = (accType.equalsIgnoreCase("S")) ? "32" : "22";
				bankDetails="<fieldValues><keyValuePair><xmlTag>ACCOUNTTYPE</xmlTag><fieldValue>"+mgAccType+"</fieldValue></keyValuePair><keyValuePair><xmlTag>BANKCODE</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("GB".equals(receiveCountry))
			{
				String sortCode="";
				if(accountNumber.length()==22)
				{
					sortCode=accountNumber.substring(8, 14);
					accountNumber=accountNumber.substring(14);
				}
				bankDetails="<fieldValues><keyValuePair><xmlTag>WPBANKNAME</xmlTag><fieldValue>"+mgBankName+"</fieldValue></keyValuePair><keyValuePair><xmlTag>BANKCODE</xmlTag><fieldValue>"+sortCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("KR".equals(receiveCountry)|| "ET".equals(receiveCountry) || "GH".equals(receiveCountry) || "KE".equals(receiveCountry) || "NP".equals(receiveCountry)|| "PK".equals(receiveCountry) || "PH".equals(receiveCountry) ||  "BO".equals(receiveCountry) ||  "GM".equals(receiveCountry) || "HT".equals(receiveCountry) || "LA".equals(receiveCountry) || "MM".equals(receiveCountry) || "NI".equals(receiveCountry) || "PA".equals(receiveCountry) || "UG".equals(receiveCountry) || "ZA".equals(receiveCountry) || "CB".equals(receiveCountry)|| "TR".equals(receiveCountry) || "GT".equals(receiveCountry) || "VN".equals(receiveCountry) || "MY".equals(receiveCountry) || "MN".equals(receiveCountry) || "RW".equals(receiveCountry) || "ID".equals(receiveCountry)|| "VA".equals(receiveCountry) || "TH".equals(receiveCountry) || "SG".equals(receiveCountry))
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>BANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("CA".equals(receiveCountry))
			{
				String  mgbranchCode="";
				mgbranchCode  	= bankCode.length()>=5 ? bankCode.substring(bankCode.length() - 5) : bankCode;

				bankDetails="<fieldValues><keyValuePair><xmlTag>BANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair><keyValuePair><xmlTag>BRANCHNAME</xmlTag><fieldValue>"+mgbranchCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("LK".equals(receiveCountry) )
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>BRANCHNAME</xmlTag><fieldValue>"+mgBankBranch+"</fieldValue></keyValuePair><keyValuePair><xmlTag>CBCBANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if("MX".equalsIgnoreCase(receiveCountry))
			{
				ArrayList stateData = new  ArrayList();
				CountryController cnt = new CountryController();
				String receiverStateProvince="";
				try
				{
					stateData = cnt.getStateDetails(receiveCountry,receiverState,groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "getStateDetails()", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
				}
				if (null != stateData && stateData.size()>0)
				{
					String [] temp1	= (String []) stateData.get(0);
					receiverStateProvince  	= temp1[6] == null ? "" : temp1[6];
				}
				
				bankDetails="<fieldValues><keyValuePair><xmlTag>RECEIVERSTATEPROVINCE</xmlTag><fieldValue>"+receiverStateProvince+"</fieldValue></keyValuePair></fieldValues>";
			}
			
			else if ("BD".equals(receiveCountry) || "EG".equals(receiveCountry) || "NG".equals(receiveCountry))
			{
				try
				{
					purposeOfFund = getMgPurposeofFund(groupId,receiveCountry,receiveCurrency,recvModeCode,"MONEYGRAM",sendPurposeOfTransaction);
				}
				catch(Throwable t)
				{	
					Logger.log( "getMgPurposeofFund()", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(purposeOfFund != null && !"".equals(purposeOfFund) && "BD".equals(receiveCountry))
				{
					bankDetails="<fieldValues><keyValuePair><xmlTag>RECEIVERBANKIDENTIFIER</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair><keyValuePair><xmlTag>PURPOSEOFFUNDS</xmlTag><fieldValue>"+purposeOfFund+"</fieldValue></keyValuePair></fieldValues>";
				}
				else if (purposeOfFund != null && !"".equals(purposeOfFund) && "EG".equals(receiveCountry))
				{
					bankDetails="<fieldValues><keyValuePair><xmlTag>BANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair><keyValuePair><xmlTag>PURPOSEOFFUNDS</xmlTag><fieldValue>"+purposeOfFund+"</fieldValue></keyValuePair></fieldValues>";
				}
				else if ("NG".equals(receiveCountry))
				{
					if ("USD".equalsIgnoreCase(receiveCurrency))
					{
						bankDetails="<fieldValues><keyValuePair><xmlTag>BANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair><keyValuePair><xmlTag>RCVRPURPOSEOFFUNDSGTB</xmlTag><fieldValue>"+purposeOfFund+"</fieldValue></keyValuePair></fieldValues>";
					}
					else
					{
						bankDetails="<fieldValues><keyValuePair><xmlTag>BANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
					}
				}
				else
				{
					Logger.log( "ERROR: getMgPurposeofFund():NOT FOUND", "MoneygramIntegration.java",apiName, null, Logger.CRITICAL, groupId);
				}
			}
			else if ("IN".equals(receiveCountry))
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>RECEIVERBANKIDENTIFIER</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("DK".equals(receiveCountry) || "HU".equals(receiveCountry)|| "LU".equals(receiveCountry)|| "CY".equals(receiveCountry)|| "MT".equals(receiveCountry)|| "PT".equals(receiveCountry))
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>WPBANKNAME</xmlTag><fieldValue>"+mgBankName+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("LT".equals(receiveCountry))
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>WPBANKNAMELITHUANIA</xmlTag><fieldValue>"+mgBankName+"</fieldValue></keyValuePair><keyValuePair><xmlTag>WPBIC</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("LV".equals(receiveCountry))
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>WPBANKNAMELATVIA</xmlTag><fieldValue>"+mgBankName+"</fieldValue></keyValuePair><keyValuePair><xmlTag>WPBIC</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("CN".equals(receiveCountry) || "CI".equals(receiveCountry) || "BJ".equals(receiveCountry) || "DO".equals(receiveCountry) || "SV".equals(receiveCountry) || "GE".equals(receiveCountry) || "GT".equals(receiveCountry) || "GW".equals(receiveCountry) || "JO".equals(receiveCountry) || "ML".equals(receiveCountry) || "MX".equals(receiveCountry) || "UA".equals(receiveCountry) || "MA".equals(receiveCountry))
			{
				bankDetails="";
			}
			else if ("CZ".equals(receiveCountry))
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>WPBANKNAMECZECH</xmlTag><fieldValue>"+mgBankName+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("PL".equals(receiveCountry))
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>BLUEMEDBANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			else if ("RO".equals(receiveCountry))
			{
				if ("EUR".equalsIgnoreCase(receiveCurrency))
				{
					bankDetails="<fieldValues><keyValuePair><xmlTag>EARTHPORTBANKNAMEEUR</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
				}
				else
				{
					bankDetails="<fieldValues><keyValuePair><xmlTag>EARTHPORTBANKNAME</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
				}
			}
			else
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>WPBANKNAME</xmlTag><fieldValue>"+mgBankName+"</fieldValue></keyValuePair><keyValuePair><xmlTag>WPBIC</xmlTag><fieldValue>"+mgBankCode+"</fieldValue></keyValuePair></fieldValues>";
			}
		}
		else if ("MW".equals(recvModeCode))
		{
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();
			ArrayList payerIdResult = new ArrayList<>();
			String providerCode="";
			deliveryOption="DIRECT_TO_ACCT";
			
			try
			{
				accountNumber = getMgMobileNumber(groupId,recvMobile,receiveCountry);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getMgMobileNumber()  ", "API_TransFastIntegrations.java","tpAccountStatus", t, Logger.CRITICAL, groupId);
			}
						
			try
			{
				payerIdResult = transIntCntrl.getPayerIdDtls(groupId, receiveCountry,receiveCurrency, recvModeCode, mobileWalletName,"MONEYGRAM");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getPayerIdDtls()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
			}
			
			if(null != payerIdResult && payerIdResult.size() > 0)
			{
				String temp1[] = (String[])payerIdResult.get(0);
				providerCode = temp1[1] == null ? "" : temp1[1];
			}
			
			if ("EG".equals(receiveCountry))
			{
				try
				{
					purposeOfFund = getMgPurposeofFund(groupId,receiveCountry,receiveCurrency,recvModeCode,"MONEYGRAM",sendPurposeOfTransaction);
				}
				catch(Throwable t)
				{	
					Logger.log( "getMgPurposeofFund()", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(purposeOfFund != null && !"".equals(purposeOfFund))
				{
					bankDetails="<fieldValues><keyValuePair><xmlTag>PURPOSEOFFUNDS</xmlTag><fieldValue>"+purposeOfFund+"</fieldValue></keyValuePair></fieldValues>";
				}
				else
				{
					Logger.log( "ERROR: getMgPurposeofFund():NOT FOUND", "MoneygramIntegration.java",apiName, null, Logger.CRITICAL, groupId);
				}
			}
			else if ("PH".equals(receiveCountry) || "CN".equals(receiveCountry))
			{
				bankDetails="";
			}
			//else ("IN".equals(receiveCountry) || "GH".equals(receiveCountry) ||"UG".equals(receiveCountry)|| "KE".equals(receiveCountry) ||"BD".equals(receiveCountry) ||  "PK".equals(receiveCountry) ||  "RW".equals(receiveCountry) ||  "TZ".equals(receiveCountry))
			else
			{
				bankDetails="<fieldValues><keyValuePair><xmlTag>BANKNAME</xmlTag><fieldValue>"+providerCode+"</fieldValue></keyValuePair></fieldValues>";
			}
			
		}
					
		if (null != senderPhotoIdExpiryDate && !"".equalsIgnoreCase(senderPhotoIdExpiryDate))
		{
			org.joda.time.format.DateTimeFormatter formatter = DateTimeFormat.forPattern("yyyy-MM-dd");
	        org.joda.time.LocalDate date = formatter.parseLocalDate(senderPhotoIdExpiryDate);
	        
	        int photoIdExpiryYear=date.getYear();
	        int photoIdExpiryMonth=date.getMonthOfYear();
	        int photoIdExpiryDay=date.getDayOfMonth();
	        
	        mgPhotoIdExpiry="<senderPhotoIdExpirationMonth>"+String.format("%02d", photoIdExpiryMonth)+"</senderPhotoIdExpirationMonth><senderPhotoIdExpirationYear>"+photoIdExpiryYear+"</senderPhotoIdExpirationYear><senderPhotoIdExpirationDay>"+photoIdExpiryDay+"</senderPhotoIdExpirationDay>";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String formFreeStaging="",consumerId="",thirdPartyType="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in moneygramGFFP at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "MoneygramIntegration.java", "terrapayFetchRate", null, Logger.DEBUG,groupId);
		
			String recvMiddleNameReqCnt = EnvProperties.getPropertyValue("MG_RECVMIDDLENAME_REQUIRED") == null ? "" : EnvProperties.getPropertyValue("MG_RECVMIDDLENAME_REQUIRED");

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID		= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID				= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence		= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion			= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				formFreeStaging			= propMap.get("formFreeStaging") == null ? "" : propMap.get("formFreeStaging");
				consumerId				= propMap.get("consumerId") == null ? "" : propMap.get("consumerId");
				thirdPartyType			= propMap.get("thirdPartyType") == null ? "" : propMap.get("thirdPartyType");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			
			}
			else
			{
				Logger.log("moneygramSendValidation  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//4
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);
			reqValueList.add(channelType);//7
			reqValueList.add(targetAudience);//8
			reqValueList.add(amount);//9
			reqValueList.add(recvIsoCountryCode);//10
			reqValueList.add(deliveryOption);//11
			reqValueList.add(receiveCurrency);//12
			reqValueList.add(receiveAgentID);//13
			reqValueList.add(accountNumber);//14
			
			//senderFirstName
			if((senderFirstName.length()<=20))
			{
				reqValueList.add("<senderFirstName>"+senderFirstName+"</senderFirstName>");	
			}
			else if (senderFirstName.length()>40)
			{
				reqValueList.add("<senderFirstName>"+senderFirstName.substring(0,20).trim()+"</senderFirstName><senderMiddleName>"+senderFirstName.substring(20,40).trim()+"</senderMiddleName>");
			}
			else 
			{
				reqValueList.add("<senderFirstName>"+senderFirstName.substring(0,20).trim()+"</senderFirstName><senderMiddleName>"+senderFirstName.substring(20,senderFirstName.length()).trim()+"</senderMiddleName>");
			}
			
			//senderLastName
			if((senderLastName.length()<=30))
			{
				reqValueList.add("<senderLastName>"+senderLastName+"</senderLastName>");	
			}
			else if ((senderLastName.length()>60))
			{
				reqValueList.add("<senderLastName>"+senderLastName.substring(0,30).trim()+"</senderLastName><senderLastName2>"+senderLastName.substring(30,60).trim()+"</senderLastName2>");
				/*if (senderLastName.contains(" "))
				{
					int firstSpaceIndex = senderLastName.indexOf(" ");
					if (firstSpaceIndex<30)
					{
						reqValueList.add("<senderLastName>"+senderLastName.substring(0,firstSpaceIndex)+"</senderLastName><senderLastName2>"+senderLastName.substring(firstSpaceIndex+1,senderLastName.length()).trim()+"</senderLastName2>");
					}
					else
					{
						reqValueList.add("<senderLastName>"+senderLastName.substring(0,30)+"</senderLastName><senderLastName2>"+senderLastName.substring(30,senderLastName.length()).trim()+"</senderLastName2>");
					}
				}
				else
				{
					reqValueList.add("<senderLastName>"+senderLastName.substring(0,30)+"</senderLastName><senderLastName2>"+senderLastName.substring(30,senderLastName.length()).trim()+"</senderLastName2>");
				}*/
			}
			else 
			{
				reqValueList.add("<senderLastName>"+senderLastName.substring(0,30).trim()+"</senderLastName><senderLastName2>"+senderLastName.substring(30,senderLastName.length()).trim()+"</senderLastName2>");
			}
			
			
			reqValueList.add(senderAddress1);//17
			reqValueList.add(senderCity);//18
			reqValueList.add(senderIsoCountryCode);//19
			reqValueList.add(senderHomePhone);//20
				
			//ReceiverFirstName
			if((receiverFirstName.length()<=20))
			{
				reqValueList.add("<receiverFirstName>"+receiverFirstName+"</receiverFirstName>");	
			}
			else if ((receiverFirstName.length()>40))
			{
				reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20).trim()+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,40).trim()+"</receiverMiddleName>");
				/*
				if (receiverFirstName.contains(" "))
				{
					int firstSpaceIndex = receiverFirstName.indexOf(" ");
					if (firstSpaceIndex<20)
					{
						reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,firstSpaceIndex)+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(firstSpaceIndex+1,receiverFirstName.length()).trim()+"</receiverMiddleName>");
					}
					else
					{
						reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20)+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,receiverFirstName.length()).trim()+"</receiverMiddleName>");
					}
				}
				else
				{
					reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20)+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,receiverFirstName.length()).trim()+"</receiverMiddleName>");
				}*/
			}
			else 
			{
				reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20).trim()+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,receiverFirstName.length()).trim()+"</receiverMiddleName>");
			}
			
			//receiverLastName
			if((receiverLastName.length()<=30))
			{
				reqValueList.add("<receiverLastName>"+receiverLastName+"</receiverLastName>");	
			}
			else if ((receiverLastName.length()>60))
			{
				reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30).trim()+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,60).trim()+"</receiverLastName2>");

				/*if (receiverLastName.contains(" "))
				{
					int firstSpaceIndex = receiverLastName.indexOf(" ");
					if (firstSpaceIndex<30)
					{
						reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,firstSpaceIndex)+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(firstSpaceIndex+1,receiverLastName.length()).trim()+"</receiverLastName2>");
					}
					else
					{
						reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30)+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,receiverLastName.length()).trim()+"</receiverLastName2>");
					}
				}
				else
				{
					reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30)+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,receiverLastName.length()).trim()+"</receiverLastName2>");
				}*/
			}
			else 
			{
				reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30).trim()+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,receiverLastName.length()).trim()+"</receiverLastName2>");
			}
	
			reqValueList.add(senderPhotoIdType);//23
			reqValueList.add(senderPhotoIdNumber);//24
			reqValueList.add(senderIsoCountryCode);//25
			reqValueList.add(senderDOB);//26
			reqValueList.add(senderOccupation);//27
			reqValueList.add(sendCurrencyCode);//28
			reqValueList.add(consumerId);//29
			reqValueList.add(mgiTransactionSessionID);//30
			reqValueList.add(formFreeStaging);//31
			reqValueList.add(sendPurposeOfTransaction);//32
			reqValueList.add(sourceOfFunds);//33
			reqValueList.add(relationshipToReceiver);//34
			reqValueList.add(senderHomePhoneCountryCode);//35
			reqValueList.add(bankDetails);//36
			reqValueList.add(senderAddress2);//37
			if ("AE".equalsIgnoreCase(sendCountry))
			{
				reqValueList.add("");
			}
			else
			{
				reqValueList.add("<senderZipCode>"+senderZip+"</senderZipCode>");
			}
		
			reqValueList.add(senderNationalityIsoCode);//39	senderNationalityIsoCode	
			reqValueList.add("FAMILY_FRIENDS_SUPPORT");//40 senderIntendedUseOfMGIServices
			reqValueList.add(userId);//41 operatorName
			reqValueList.add(groupId+""+rgtn);//42 agentTransactionId
			reqValueList.add(mgPhotoIdExpiry);//43 photoIdExpiry
			
			if (null !=recvMobile && !"".equalsIgnoreCase(recvMobile))//44 recvMobile
			{
				reqValueList.add("<receiverPhone>"+recvMobile.split("-")[1]+"</receiverPhone><receiverPhoneCountryCode>"+recvMobile.split("-")[0]+"</receiverPhoneCountryCode>");
			}
			else
			{
				reqValueList.add("");//44
			}
			
			if (null !=receiverCity && !"".equalsIgnoreCase(receiverCity))
			{
				reqValueList.add("<receiverCity>"+receiverCity+"</receiverCity>");//45
			}
			else 
			{
				reqValueList.add("");//45
			}
			
			if((recvMiddleNameReqCnt.indexOf(","+receiveCountry+",") > -1) && null !=recvMiddleName && !"".equalsIgnoreCase(recvMiddleName))
			{
				if (recvMiddleName.length()>20)
				{
					recvMiddleName=recvMiddleName.substring(0,20);
				}
				reqValueList.add("<receiverMiddleName>"+recvMiddleName+"</receiverMiddleName>");//45
			}
			else
			{
				reqValueList.add("");//46
			}
			
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramSendValidation getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log("moneygramSendValidation- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(nickname);//2
			exrateData.add(rgtn);//3
			exrateData.add(sendCountry);//4
			exrateData.add(sendCurrencyCode);//5
			exrateData.add(receiveCountry);//6
			exrateData.add(receiveCurrency);//7
			exrateData.add(amount);//8
			exrateData.add(recvModeCode);//9
			exrateData.add(api.getRequestBody());//10
			exrateData.add(status);//11
			exrateData.add(mgiTransactionSessionID);//12
			exrateData.add(receiveAgentID);//13
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //14 updatedUlId	
						
			int insertResult	= -1;

			try
			{
				insertResult = mgCnt.insertMoneygramSendValidationDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("moneygramSendValidationDtls- Error in calling insertmoneygramSendValidationDtls()", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertmoneygramSendValidationDtls-Result : "+insertResult, "MoneygramIntegration.java", apiName, null, Logger.INFO, groupId);
			
			String recvAmount="",readyToCommit="",faultcode="",exRate="",sendAmount="",curIndicator="",totalSendFees="",totalAmountToCollect="",mgiTxnSesId="";
			String receiveFee="",receiveFeeTax="",finalReceiveAmount="",receiveFeeDisText="",receiveFeeTaxDisText="";

			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("MONEYGRAM_GFFP- Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,"ac:sendValidationResponse");
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
						
						recvAmount 				= parsedResponse.get("ac:receiveAmount") == null ? ""  : parsedResponse.get("ac:receiveAmount");
						exRate 					= parsedResponse.get("ac:exchangeRateApplied") == null ? ""  : parsedResponse.get("ac:exchangeRateApplied");
						sendAmount 				= parsedResponse.get("ac:sendAmount") == null ? ""  : parsedResponse.get("ac:sendAmount");
						totalSendFees 			= parsedResponse.get("ac:totalSendFees") == null ? ""  : parsedResponse.get("ac:totalSendFees");
						totalAmountToCollect 	= parsedResponse.get("ac:totalAmountToCollect") == null ? ""  : parsedResponse.get("ac:totalAmountToCollect");
						curIndicator 			= parsedResponse.get("ac:validCurrencyIndicator") == null ? ""  : parsedResponse.get("ac:validCurrencyIndicator");
						faultcode 				= parsedResponse.get("ac:errorString") == null ? ""  : parsedResponse.get("ac:errorString");
						readyToCommit 			= parsedResponse.get("ac:readyForCommit") == null ? ""  : parsedResponse.get("ac:readyForCommit");
						receiveFee 				= parsedResponse.get("ac:totalReceiveFees") == null ? ""  : parsedResponse.get("ac:totalReceiveFees");
						receiveFeeTax 			= parsedResponse.get("ac:totalReceiveTaxes") == null ? ""  : parsedResponse.get("ac:totalReceiveTaxes");
						finalReceiveAmount 		= parsedResponse.get("ac:totalReceiveAmount") == null ? ""  : parsedResponse.get("ac:totalReceiveAmount");
						receiveFeeDisText 		= parsedResponse.get("ac:receiveFeeDisclosureText") == null ? ""  : parsedResponse.get("ac:receiveFeeDisclosureText");
						receiveFeeTaxDisText 	= parsedResponse.get("ac:receiveTaxDisclosureText") == null ? ""  : parsedResponse.get("ac:receiveTaxDisclosureText");
						
					}
					
				}
				else
				{
					Logger.log("MONEYGRAM_SEND_VALIDATION Response Blank: " + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if("true".equalsIgnoreCase(readyToCommit))
					{
						status="S";
					}
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(recvAmount);//5
					exrateData.add(exRate);//6
					exrateData.add(sendAmount);//7
					exrateData.add(totalSendFees);//8
					exrateData.add(totalAmountToCollect);//9
					exrateData.add(curIndicator);//10
					exrateData.add(readyToCommit);//11
					exrateData.add(receiveFee);//12
					exrateData.add(receiveFeeTax);//13
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//12
					
					try
					{
						updateResult = mgCnt.updateMoneygramSendValidationDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatemoneygramSendValidationDtls- Error while calling updateMoneygramFeeLookupDtls exrateData : " + exrateData, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				
			}
		}	
		else
		{
			Logger.log("GFFP Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("GFFP Integration response : " + parsedResponse, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public HashMap<String, String> moneygramCommitTransaction(ArrayList <String> exData) 
	{
		HashMap<String, String> parsedResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName				= "MONEYGRAM_COMMIT";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String mgiTransactionSessionID 		= exData.get(2) == null ? "" : exData.get(2);
		String rgtn							= exData.get(3) == null ? "" : exData.get(3);
		String res = "",timeStamp="";
				
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String formFreeStaging="",consumerId="",thirdPartyType="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in moneygramCommit at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "MoneygramIntegration.java", "terrapayFetchRate", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID		= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID				= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence		= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion			= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				formFreeStaging			= propMap.get("formFreeStaging") == null ? "" : propMap.get("formFreeStaging");
				consumerId				= propMap.get("consumerId") == null ? "" : propMap.get("consumerId");
				thirdPartyType			= propMap.get("thirdPartyType") == null ? "" : propMap.get("thirdPartyType");
				//tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				//tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			
			}
			else
			{
				Logger.log("moneygramCommit  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
				
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//4
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);//6
			reqValueList.add(channelType);//7
			reqValueList.add(targetAudience);//8
			reqValueList.add(mgiTransactionSessionID);//9
			reqValueList.add(productType);//10
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramCommitTransaction getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log("moneygramCommitTransaction- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(rgtn);//2
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);//4
			exrateData.add(mgiTransactionSessionID);//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6 updatedUlId	
						
			int insertResult	= -1;

			try
			{
				insertResult = mgCnt.insertMoneygramCommitTransactionDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("moneygramSendValidationDtls- Error in calling insertmoneygramSendValidationDtls()", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertmoneygramSendValidationDtls-Result : "+insertResult, "MoneygramIntegration.java", apiName, null, Logger.INFO, groupId);
			
			String moneygramTxnId="",faultcode="";

			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("moneygramCommitTransaction- Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,"ac:commitTransactionResponse");
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
						
						faultcode 				= parsedResponse.get("ac:errorCode") == null ? ""  : parsedResponse.get("ac:errorCode");
						moneygramTxnId 			= parsedResponse.get("ac:referenceNumber") == null ? ""  : parsedResponse.get("ac:referenceNumber");
					}
				}
				else
				{
					Logger.log("moneygramCommitTransaction Response Blank: " + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);

				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if(null != moneygramTxnId && !"".equals(moneygramTxnId))
					{
						status="S";
					}
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(rgtn);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(moneygramTxnId);//5
					exrateData.add(mgiTransactionSessionID);//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateMoneygramCommitTransactionDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("update moneygramCommitTransaction- exrateData : " + exrateData, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("update moneygramCommitTransaction Result :" + updateResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				
			}
		}	
		else
		{
			Logger.log("moneygramCommitTransaction Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("moneygramCommitTransaction Integration response : " + parsedResponse, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public HashMap<String, String> moneygramDetailLookup(ArrayList <String> exData) 
	{
		HashMap<String, String> parsedResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName				= "MONEYGRAM_DETAIL_LOOKUP";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String moneygramTxnId 		= exData.get(2) == null ? "" : exData.get(2);
		String rgtn					= exData.get(3) == null ? "" : exData.get(3);
		String lookupType			= exData.get(4) == null ? "" : exData.get(4);
		String res = "",timeStamp="";
				
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String formFreeStaging="",consumerId="",thirdPartyType="",includeUseData="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in moneygramDetailLookup at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID			= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID					= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence			= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token					= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion				= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				formFreeStaging			= propMap.get("formFreeStaging") == null ? "" : propMap.get("formFreeStaging");
				consumerId				= propMap.get("consumerId") == null ? "" : propMap.get("consumerId");
				thirdPartyType			= propMap.get("thirdPartyType") == null ? "" : propMap.get("thirdPartyType");
				includeUseData			= propMap.get("includeUseData") == null ? "" : propMap.get("includeUseData");
				//tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				//tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry			= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent				= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			
			}
			else
			{
				Logger.log("moneygramDetailLookup  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
				
			//timeStamp = RGUtil.getFomattedDate("YYYY-MM-DD'T'HH:mm:ss'Z'", new Date());
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//4
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);//6
			reqValueList.add(channelType);//7
			if ("C".equalsIgnoreCase(lookupType))
			{
				reqValueList.add("<mgiTransactionSessionID>"+moneygramTxnId+"</mgiTransactionSessionID>");//9
			}
			else
			{
				reqValueList.add("<referenceNumber>"+moneygramTxnId+"</referenceNumber>");//9
			}
			reqValueList.add(includeUseData);//10
			reqValueList.add(userId.substring(0,7));//10 operatorName
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramDetailLookup getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log("moneygramDetailLookup- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(rgtn);//2
			exrateData.add(api.getRequestBody());//3
			exrateData.add(status);//4
			exrateData.add(moneygramTxnId);//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6 updatedUlId	
						
			int insertResult	= -1;

			try
			{
				insertResult = mgCnt.insertMoneygramLookupTransactionDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("moneygramDetailLookup- Error in calling insert moneygramDetailLookup()", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			Logger.log("insert moneygramDetailLookup-Result : "+insertResult, "MoneygramIntegration.java", apiName, null, Logger.INFO, groupId);
			
			String faultcode="",moneygramTxnStatus="";

			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("moneygramDetailLookup- res :" + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("moneygramDetailLookup Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,"ac:detailLookupResponse");
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
						
						faultcode 				= parsedResponse.get("ac:errorString") == null ? ""  : parsedResponse.get("ac:errorString");
						moneygramTxnStatus 			= parsedResponse.get("ac:transactionStatus") == null ? ""  : parsedResponse.get("ac:transactionStatus");
					}
				}
				else
				{
					Logger.log("moneygramDetailLookup Response Blank: " + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if(null != moneygramTxnStatus && !"".equals(moneygramTxnStatus))
					{
						status="S";
					}
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(rgtn);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(moneygramTxnStatus);//5
					exrateData.add(moneygramTxnId);//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = mgCnt.updateMoneygramLookupTransactionDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("update moneygramDetailLookup- Error " + exrateData, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("moneygramDetailLookup update Result :" + updateResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				
			}
		}	
		else
		{
			Logger.log("moneygramDetailLookup Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("moneygramDetailLookup Integration response : " + parsedResponse, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public HashMap<String, String> moneygramSendValidationCP(ArrayList <String[]> exData,String mgiSesId,String recvAgId,String convSendAmount,String sendCurrencyCode) 
	{
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		String[] temp = (String[]) exData.get(0);

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)temp[0]);
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName				= "MONEYGRAM_SEND_VALIDATION_CP";
		String status 				= "F";
		String groupId				= temp[0]   == null ? "" : temp[0];
		String userId				= temp[1] == null ? "" : temp[1];
		String nickname				= temp[24] == null ? "" : temp[24];
		String amount				= convSendAmount;
		String receiveCountry		= temp[31] == null ? "" : temp[31];
		String receiveCurrency		= temp[5] == null ? "" : temp[5];
		String recvModeCode			= temp[3] == null ? "" : temp[3];
		String allOptions			= "false";
		String timeStamp			= "";
		String exteredAmountCurrency= sendCurrencyCode;
		String sendCountry					= temp[32] == null ? "" : temp[32];//senderCountry,senderPhotoIdCountry
		String accountNumber				= temp[8] == null ? "" : temp[8];
		String senderFirstName				= temp[20] == null ? "" : temp[20].trim();
		String senderLastName				= temp[21] == null ? "" : temp[21].trim();
		String senderAddress				= temp[17] == null ? "" : temp[17];
		String senderCity					= temp[18] == null ? "" : temp[18];
		//String senderCountry				= temp[18] == null ? "" : temp[18];
		String senderMobile					= temp[33] == null ? "" : temp[33];
		String receiverFirstName			= temp[22] == null ? "" : temp[22].trim();
		String receiverLastName				= temp[23] == null ? "" : temp[23].trim();
		String recvMobile					= temp[12] == null ? "" : temp[12];
		String senderPhotoIdType			= "GOV";
		String senderPhotoIdNumber			= temp[30] == null ? "" : temp[30];
		String senderPhotoIdExpiryDate		= temp[29] == null ? "" : temp[29];
		//String senderPhotoIdCountry		= temp[24] == null ? "" : temp[24];
		String senderDOB					= temp[13] == null ? "" : temp[13];
		String senderOccupation				= temp[36] == null ? "" : temp[36];
		String sendPurposeOfTransaction		= temp[25] == null ? "" : temp[25];
		String sourceOfFunds				= temp[26] == null ? "" : temp[26];
		String relationshipToReceiver		= temp[27] == null ? "" : temp[27];
		String rgtn							= temp[2] == null ? "" : temp[2];
		//String sendCurrencyCode				= temp[35] == null ? "" : temp[35];
		String senderNationality			= temp[14] == null ? "" : temp[14];
		String receiverCity					= temp[38] == null ? "" : temp[38];
		String recvMiddleName				= temp[40] == null ? "" : temp[40];
		String deliveryOption				="WILL_CALL";
		String mgiTransactionSessionID 		= mgiSesId;
		String receiveAgentID 				= recvAgId;

		String res = "";
		String recvIsoCountryCode="",senderIsoCountryCode="",senderNationalityIsoCode="";
		String mgPhotoIdExpiry="";

		//get mg Sender number in 
		String senderHomePhoneCountryCode="", senderHomePhone="", mgRecvMobile="",mgRecvMobileCode="";
		
		if(null!=senderMobile && !"".equals(senderMobile))
		{
			try
			{
				senderHomePhoneCountryCode = senderMobile.split("-")[0];
				senderHomePhone = senderMobile.split("-")[1];
			}
			catch(Throwable t)
			{
				Logger.log("Error while splitting senderMobile :code " + senderHomePhoneCountryCode+" mobile"+senderHomePhone, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL,groupId);
			}
		}
		
		if(null!=receiverCity && !"".equals(receiverCity))
    	{
    		receiverCity=receiverCity.replaceAll("[^a-zA-Z]", "");
    	}
    	
		//Sender Address
		String senderAddress1="",senderAddress2="";
		if(null!=senderAddress && !"".equals(senderAddress))
		{
			senderAddress=senderAddress.replaceAll("[^a-zA-Z0-9-,. ]", "");
			
    		if ("AE".equalsIgnoreCase(sendCountry))
    		{
    			senderAddress1= senderAddress.substring(0,7).trim();
				senderAddress2= senderAddress.substring(8,senderAddress.length()).trim();
						
				boolean letterContainFlag1 = senderAddress1.matches(".*[a-zA-Z]+.*");
	    		if (letterContainFlag1==false)
	    		{
	    			senderAddress1="ADD-"+senderAddress1;
	    		}
	    		
	    		boolean letterContainFlag2 = senderAddress2.matches(".*[a-zA-Z]+.*");
	    		if (letterContainFlag2==false)
	    		{
	    			senderAddress2="ADD-"+senderAddress2;
	    		}
	    		if (senderAddress2.length()>80)
				{
					senderAddress2=senderAddress2.substring(0,80).trim();
				}
    		}
    		else
    		{
    			if (senderAddress.contains(","))
    			{
    				try
    				{
    					senderAddress1 = senderAddress.split(",",2)[0].trim();
    					senderAddress2 = senderAddress.split(",",2)[1].trim();
    				}
    				catch(Throwable t)
    				{
    					Logger.log("Error while splitting senderAddress1 :code" + userId, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL,groupId);
    				}
    				
    				if (senderAddress1.length()>30)
    				{
    					senderAddress1= senderAddress1.substring(0,30).trim();
    				}
    				if (senderAddress2.length()>80)
    				{
    					senderAddress2= senderAddress2.substring(0,80).trim();
    				}
    			}
    			else if (senderAddress.length()<30)
    			{
    				senderAddress1= senderAddress.trim();
    				senderAddress2= senderAddress.trim();
    			}
    			else if (senderAddress.length()>=30)
    			{
    				senderAddress1= senderAddress.substring(0,25).trim();
    				senderAddress2= senderAddress.substring(26,senderAddress.length()).trim();
    				
    				if (senderAddress2.length()>80)
    				{
    					senderAddress2= senderAddress2.substring(0,80).trim();
    				}
    			}
    		}
			
		}
		
		//get sender/receiver/nationality ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
						
		try
		{
			countryDtls = countryCnt.getCountryList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails() MONEYGRAM-", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
		}
		if(countryDtls != null && countryDtls.size() > 0)
		{
			String cntCode="";
			for(int x = 0; x < countryDtls.size(); x++)
			{	
				cntCode="";
				String [] cntTemp		= (String [])countryDtls.get(x);					
				cntCode = cntTemp[0] == null ? "" : cntTemp[0];
						
				if (sendCountry.equalsIgnoreCase(cntCode))
				{
					senderIsoCountryCode	=cntTemp[2] == null ? "" : cntTemp[2];
				}
				if (receiveCountry.equalsIgnoreCase(cntCode))
				{
					recvIsoCountryCode		=cntTemp[2] == null ? "" : cntTemp[2];
				}
				if (senderNationality.equalsIgnoreCase(cntCode))
				{
					senderNationalityIsoCode=cntTemp[2] == null ? "" : cntTemp[2];
				}
			}
		}
		
		if (null != senderPhotoIdExpiryDate && !"".equalsIgnoreCase(senderPhotoIdExpiryDate))
		{
			org.joda.time.format.DateTimeFormatter formatter = DateTimeFormat.forPattern("yyyy-MM-dd");
	        org.joda.time.LocalDate date = formatter.parseLocalDate(senderPhotoIdExpiryDate);
	        
	        int photoIdExpiryYear=date.getYear();
	        int photoIdExpiryMonth=date.getMonthOfYear();
	        int photoIdExpiryDay=date.getDayOfMonth();
	        
	        mgPhotoIdExpiry="<senderPhotoIdExpirationMonth>"+String.format("%02d", photoIdExpiryMonth)+"</senderPhotoIdExpirationMonth><senderPhotoIdExpirationYear>"+photoIdExpiryYear+"</senderPhotoIdExpirationYear><senderPhotoIdExpirationDay>"+photoIdExpiryDay+"</senderPhotoIdExpirationDay>";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String formFreeStaging="",consumerId="",thirdPartyType="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in moneygramGFFP at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			//Logger.log("Inside propMap not null : " + propMap , "MoneygramIntegration.java", "terrapayFetchRate", null, Logger.DEBUG,groupId);
			String recvMiddleNameReqCnt = EnvProperties.getPropertyValue("MG_RECVMIDDLENAME_REQUIRED") == null ? "" : EnvProperties.getPropertyValue("MG_RECVMIDDLENAME_REQUIRED");

			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID		= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID				= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence		= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion			= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				formFreeStaging			= propMap.get("formFreeStaging") == null ? "" : propMap.get("formFreeStaging");
				consumerId				= propMap.get("consumerId") == null ? "" : propMap.get("consumerId");
				thirdPartyType			= propMap.get("thirdPartyType") == null ? "" : propMap.get("thirdPartyType");
				//tpUserName			= propMap.get("USERNAME") == null ? "" : propMap.get("USERNAME");
				//tpPassword			= propMap.get("PASSWORD") == null ? "" : propMap.get("PASSWORD");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			
			}
			else
			{
				Logger.log("moneygramSendValidationCP  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
				
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			    
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//4
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);
			reqValueList.add(channelType);//7
			reqValueList.add(targetAudience);//8
			reqValueList.add(amount);//9
			reqValueList.add(recvIsoCountryCode);//10
			reqValueList.add(deliveryOption);//11
			reqValueList.add(receiveCurrency);//12

			//senderFirstName
			if((senderFirstName.length()<=20))
			{
				reqValueList.add("<senderFirstName>"+senderFirstName+"</senderFirstName>");	
			}
			else if (senderFirstName.length()>40)
			{
				reqValueList.add("<senderFirstName>"+senderFirstName.substring(0,20).trim()+"</senderFirstName><senderMiddleName>"+senderFirstName.substring(20,40).trim()+"</senderMiddleName>");
			}
			else 
			{
				reqValueList.add("<senderFirstName>"+senderFirstName.substring(0,20).trim()+"</senderFirstName><senderMiddleName>"+senderFirstName.substring(20,senderFirstName.length()).trim()+"</senderMiddleName>");
			}
			
			//senderLastName
			if((senderLastName.length()<=30))
			{
				reqValueList.add("<senderLastName>"+senderLastName+"</senderLastName>");	
			}
			else if ((senderLastName.length()>60))
			{
				reqValueList.add("<senderLastName>"+senderLastName.substring(0,30).trim()+"</senderLastName><senderLastName2>"+senderLastName.substring(30,60).trim()+"</senderLastName2>");
				/*if (senderLastName.contains(" "))
				{
					int firstSpaceIndex = senderLastName.indexOf(" ");
					if (firstSpaceIndex<30)
					{
						reqValueList.add("<senderLastName>"+senderLastName.substring(0,firstSpaceIndex)+"</senderLastName><senderLastName2>"+senderLastName.substring(firstSpaceIndex+1,senderLastName.length()).trim()+"</senderLastName2>");
					}
					else
					{
						reqValueList.add("<senderLastName>"+senderLastName.substring(0,30)+"</senderLastName><senderLastName2>"+senderLastName.substring(30,senderLastName.length()).trim()+"</senderLastName2>");
					}
				}
				else
				{
					reqValueList.add("<senderLastName>"+senderLastName.substring(0,30)+"</senderLastName><senderLastName2>"+senderLastName.substring(30,senderLastName.length()).trim()+"</senderLastName2>");
				}*/
			}
			else 
			{
				reqValueList.add("<senderLastName>"+senderLastName.substring(0,30).trim()+"</senderLastName><senderLastName2>"+senderLastName.substring(30,senderLastName.length()).trim()+"</senderLastName2>");
			}
			
			reqValueList.add(senderAddress1);//15
			reqValueList.add(senderCity);//16
			reqValueList.add(senderIsoCountryCode);//17
			reqValueList.add(senderHomePhone);//18
			
			//ReceiverFirstName
			if((receiverFirstName.length()<=20))
			{
				reqValueList.add("<receiverFirstName>"+receiverFirstName+"</receiverFirstName>");	
			}
			else if ((receiverFirstName.length()>40))
			{
				reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20).trim()+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,40).trim()+"</receiverMiddleName>");
				/*
				if (receiverFirstName.contains(" "))
				{
					int firstSpaceIndex = receiverFirstName.indexOf(" ");
					if (firstSpaceIndex<20)
					{
						reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,firstSpaceIndex)+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(firstSpaceIndex+1,receiverFirstName.length()).trim()+"</receiverMiddleName>");
					}
					else
					{
						reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20)+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,receiverFirstName.length()).trim()+"</receiverMiddleName>");
					}
				}
				else
				{
					reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20)+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,receiverFirstName.length()).trim()+"</receiverMiddleName>");
				}*/
			}
			else 
			{
				reqValueList.add("<receiverFirstName>"+receiverFirstName.substring(0,20).trim()+"</receiverFirstName><receiverMiddleName>"+receiverFirstName.substring(20,receiverFirstName.length()).trim()+"</receiverMiddleName>");
			}
			
			//receiverLastName
			if((receiverLastName.length()<=30))
			{
				reqValueList.add("<receiverLastName>"+receiverLastName+"</receiverLastName>");	
			}
			else if ((receiverLastName.length()>60))
			{
				reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30).trim()+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,60).trim()+"</receiverLastName2>");

				/*if (receiverLastName.contains(" "))
				{
					int firstSpaceIndex = receiverLastName.indexOf(" ");
					if (firstSpaceIndex<30)
					{
						reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,firstSpaceIndex)+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(firstSpaceIndex+1,receiverLastName.length()).trim()+"</receiverLastName2>");
					}
					else
					{
						reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30)+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,receiverLastName.length()).trim()+"</receiverLastName2>");
					}
				}
				else
				{
					reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30)+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,receiverLastName.length()).trim()+"</receiverLastName2>");
				}*/
			}
			else 
			{
				reqValueList.add("<receiverLastName>"+receiverLastName.substring(0,30).trim()+"</receiverLastName><receiverLastName2>"+receiverLastName.substring(30,receiverLastName.length()).trim()+"</receiverLastName2>");
			}
			
			reqValueList.add(senderPhotoIdType);//21
			reqValueList.add(senderPhotoIdNumber);//22
			reqValueList.add(senderIsoCountryCode);//23
			reqValueList.add(senderDOB);//24
			reqValueList.add(senderOccupation);//25
			reqValueList.add(sendCurrencyCode);//26
			reqValueList.add(consumerId);//27
			reqValueList.add(mgiTransactionSessionID);//28
			reqValueList.add(formFreeStaging);//29
			reqValueList.add(sendPurposeOfTransaction);//30
			reqValueList.add(sourceOfFunds);//31
			reqValueList.add(relationshipToReceiver);//32
			reqValueList.add(senderHomePhoneCountryCode);//33
			reqValueList.add(senderAddress2);//34
			reqValueList.add(senderNationalityIsoCode);//35	senderNationalityIsoCode	
			reqValueList.add("FAMILY_FRIENDS_SUPPORT");//36 senderIntendedUseOfMGIServices
			reqValueList.add(userId);//37 operatorName
			reqValueList.add(groupId+""+rgtn);//38 agentTransactionId
			reqValueList.add(mgPhotoIdExpiry);//39 photoIdExpiry
			if (null !=recvMobile && !"".equalsIgnoreCase(recvMobile))//40 recvMobile
			{
				reqValueList.add("<receiverPhone>"+recvMobile.split("-")[1]+"</receiverPhone><receiverPhoneCountryCode>"+recvMobile.split("-")[0]+"</receiverPhoneCountryCode>");
			}
			else
			{
				reqValueList.add("");//40
			}
			
			if (null !=receiverCity && !"".equalsIgnoreCase(receiverCity))
			{
				reqValueList.add("<receiverCity>"+receiverCity+"</receiverCity>");//41
			}
			else 
			{
				reqValueList.add("");//41
			}
			
			if((recvMiddleNameReqCnt.indexOf(","+receiveCountry+",") > -1) && null !=recvMiddleName && !"".equalsIgnoreCase(recvMiddleName))
			{
				if (recvMiddleName.length()>20)
				{
					recvMiddleName=recvMiddleName.substring(0,20);
				}
				reqValueList.add("<receiverMiddleName>"+recvMiddleName+"</receiverMiddleName>");//45
			}
			else
			{
				reqValueList.add("");//46
			}
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramSendValidationCP getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.CONF,groupId);
			Logger.log("moneygramSendValidationCP- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(nickname);//2
			exrateData.add(rgtn);//3
			exrateData.add(sendCountry);//4
			exrateData.add(exteredAmountCurrency);//5
			exrateData.add(receiveCountry);//6
			exrateData.add(receiveCurrency);//7
			exrateData.add(amount);//8
			exrateData.add(recvModeCode);//9
			exrateData.add(api.getRequestBody());//10
			exrateData.add(status);//11
			exrateData.add(mgiTransactionSessionID);//12
			exrateData.add(receiveAgentID);//13
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //14 updatedUlId	
						
			int insertResult	= -1;
			try
			{
				insertResult = mgCnt.insertMoneygramSendValidationDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("moneygramSendValidationCPDtls- Error in calling insertmoneygramSendValidationCPDtls()", "MoneygramIntegration.java", "moneygramSendValidationCP", t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertmoneygramSendValidationCPDtls-Result : "+insertResult, "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.INFO, groupId);
			
			String recvAmount="",readyToCommit="",faultcode="",exRate="",sendAmount="",curIndicator="",totalSendFees="",totalAmountToCollect="",mgiTxnSesId="";
			String receiveFee="",receiveFeeTax="",finalReceiveAmount="",receiveFeeDisText="",receiveFeeTaxDisText="";

			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("MONEYGRAM_GFFP- Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,"ac:sendValidationResponse");
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "moneygramSendValidationCP", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "moneygramSendValidationCP", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "moneygramFeeLookup", null, Logger.DEBUG,groupId);
						
						recvAmount 				= parsedResponse.get("ac:receiveAmount") == null ? ""  : parsedResponse.get("ac:receiveAmount");
						exRate 					= parsedResponse.get("ac:exchangeRateApplied") == null ? ""  : parsedResponse.get("ac:exchangeRateApplied");
						sendAmount 				= parsedResponse.get("ac:sendAmount") == null ? ""  : parsedResponse.get("ac:sendAmount");
						totalSendFees 			= parsedResponse.get("ac:totalSendFees") == null ? ""  : parsedResponse.get("ac:totalSendFees");
						totalAmountToCollect 	= parsedResponse.get("ac:totalAmountToCollect") == null ? ""  : parsedResponse.get("ac:totalAmountToCollect");
						curIndicator 			= parsedResponse.get("ac:validCurrencyIndicator") == null ? ""  : parsedResponse.get("ac:validCurrencyIndicator");
						faultcode 				= parsedResponse.get("faultcode") == null ? ""  : parsedResponse.get("faultcode");
						readyToCommit 			= parsedResponse.get("ac:readyForCommit") == null ? ""  : parsedResponse.get("ac:readyForCommit");
						receiveFee 				= parsedResponse.get("ac:totalReceiveFees") == null ? ""  : parsedResponse.get("ac:totalReceiveFees");
						receiveFeeTax 			= parsedResponse.get("ac:totalReceiveTaxes") == null ? ""  : parsedResponse.get("ac:totalReceiveTaxes");
						finalReceiveAmount 		= parsedResponse.get("ac:totalReceiveAmount") == null ? ""  : parsedResponse.get("ac:totalReceiveAmount");
						receiveFeeDisText 		= parsedResponse.get("ac:receiveFeeDisclosureText") == null ? ""  : parsedResponse.get("ac:receiveFeeDisclosureText");
						receiveFeeTaxDisText 	= parsedResponse.get("ac:receiveTaxDisclosureText") == null ? ""  : parsedResponse.get("ac:receiveTaxDisclosureText");
						
					}
				}
				else
				{
					Logger.log("MONEYGRAM_SEND_VALIDATION Response Blank: " + res, "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if("true".equalsIgnoreCase(readyToCommit))
					{
						status="S";
					}
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(recvAmount);//5
					exrateData.add(exRate);//6
					exrateData.add(sendAmount);//7
					exrateData.add(totalSendFees);//8
					exrateData.add(totalAmountToCollect);//9
					exrateData.add(curIndicator);//10
					exrateData.add(readyToCommit);//11
					exrateData.add(receiveFee);//12
					exrateData.add(receiveFeeTax);//13
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//12
					
					try
					{
						updateResult = mgCnt.updateMoneygramSendValidationDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatemoneygramSendValidationCPDtls- Error while calling updateMoneygramFeeLookupDtls exrateData : " + exrateData, "MoneygramIntegration.java", "moneygramSendValidationCP", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.INFO,groupId);
				
			}
		}	
		else
		{
			Logger.log("GFFP Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.INFO,groupId);
		}	
		
		Logger.log("GFFP Integration response : " + parsedResponse, "MoneygramIntegration.java", "moneygramSendValidationCP", null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public String getMgMobileNumber (String groupId, String recvMobile,String recvIsoCountryCode)
	{
		String accountNumber="";
		String mgRecvMobileCode="",mgRecvMobile="";
		if(null!=recvMobile && !"".equals(recvMobile))
		{
			try
			{
				mgRecvMobileCode 	= recvMobile.split("-")[0];
				mgRecvMobile		= recvMobile.split("-")[1];
			}
			catch(Throwable t)
			{
				Logger.log("Error while splitting recvMobile :code " + recvMobile, "API_Transactions.java", "moneygramSendValidation", t, Logger.CRITICAL,groupId);
			}
		}
		
		if ("PH".equals(recvIsoCountryCode)|| "PK".equals(recvIsoCountryCode) || "EG".equals(recvIsoCountryCode))
		{
			mgRecvMobile="0"+mgRecvMobile;
		}
		else if ("NP".equals(recvIsoCountryCode) || "IN".equals(recvIsoCountryCode) || "CO".equals(recvIsoCountryCode))
		{
			mgRecvMobile=mgRecvMobile;
		}
		//else if ("BD".equals(recvIsoCountryCode) || "UG".equals(recvIsoCountryCode) || "GH".equals(recvIsoCountryCode) || "KE".equals(recvIsoCountryCode)|| "RW".equals(recvIsoCountryCode)  || "TZ".equals(recvIsoCountryCode) )
		else
		{
			mgRecvMobile=mgRecvMobileCode+mgRecvMobile;
		}
		return mgRecvMobile;
	}
	
	public String getMgPurposeofFund(String groupId,String receiveCountry,String receiveCurrency,String recvModeCode,String procType,String purposeOfTransaction )
	{
		MoneygramIntegrationController mgcnt=new MoneygramIntegrationController();
		ArrayList purposeReqData = new ArrayList();
		ArrayList purposeResData = new ArrayList();
		String purposeOfFund="";
		
		purposeReqData.add(groupId);
		purposeReqData.add(receiveCountry);
		purposeReqData.add(receiveCurrency);
		purposeReqData.add(recvModeCode);
		purposeReqData.add(procType);
		purposeReqData.add(purposeOfTransaction);
		
		try
		{
			purposeResData  = mgcnt.getMgPurposeOfFund(purposeReqData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getMgPurposeOFFund ()  ", "API_Receiver.java","moneygramSendValidation", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("INFO: getMgPurposeOFFund for userId : "+purposeResData, "API_Transactions.java", "moneygramSendValidation", null, Logger.INFO,groupId);
		
		if(purposeResData != null && purposeResData.size() > 0)
		{
			String [] temp1	= (String []) purposeResData.get(0);
			purposeOfFund  	= temp1[0] == null ? "" : temp1[0];
		}	
		
		return purposeOfFund;
	}
	
	public HashMap<String, String> convertXMLToHashMapMgFeeLookup(String xmlString, String groupId,String tagName,String recvCountry,String recvCurrency,String recvAllOption) throws Exception {

        HashMap<String, String> feeResponse = new HashMap<String, String>();
        
        try
        {
        	//DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        	DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();
        	try 
        	{
	            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

	            DocumentBuilder db = dbf.newDocumentBuilder();

	            Document doc = db.parse(new InputSource(new StringReader(xmlString)));
	            
	            doc.getDocumentElement().normalize();

				Logger.log("Root Element: "+doc.getDocumentElement().getNodeName(), "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupId);

	            NodeList body = doc.getElementsByTagName("ac:feeLookupResponse");
	            
	            if (null !=body && body.getLength()>0)
	            {
	            	for(int j = 0; j < body.getLength(); j++)
		            {
		            	Element bodyElement = (Element) body.item(j);
		            	NodeList feeInfo = bodyElement.getElementsByTagName("ac:feeInfo");
		                for (int temp3 = 0; temp3 < feeInfo.getLength(); temp3++) 
		                {
		                    Node node = feeInfo.item(temp3);
		                    if (node.getNodeType() == Node.ELEMENT_NODE) 
		                    {
		                        Element element = (Element) node;

		                        String resValidRevCur 		= element.getElementsByTagName("ac:validReceiveCurrency").item(0).getTextContent();
		                        String resDeliveryOption 	= element.getElementsByTagName("ac:deliveryOption").item(0).getTextContent();
		                        String resReceiveCountry 	= element.getElementsByTagName("ac:receiveCountry").item(0).getTextContent();
		                        
		                        if(recvCountry.equalsIgnoreCase(resReceiveCountry) && recvCurrency.equalsIgnoreCase(resValidRevCur) && recvAllOption.equalsIgnoreCase(resDeliveryOption))
		                        {
		                        	if (resReceiveCountry.equalsIgnoreCase("PHL") && resValidRevCur .equalsIgnoreCase("PHP") && resDeliveryOption.equalsIgnoreCase("DIRECT_TO_ACCT"))
		                        	{
				                        String receiveAgentAbbreviation 	= element.getElementsByTagName("ac:receiveAgentAbbreviation").item(0).getTextContent();
				                        
				                        if (!"GCASH".equalsIgnoreCase(receiveAgentAbbreviation))
				                        continue;
		                        	}
		                        	feeResponse.put("ac:validReceiveAmount", element.getElementsByTagName("ac:validReceiveAmount").item(0).getTextContent());
		    						feeResponse.put("ac:validExchangeRate", element.getElementsByTagName("ac:validExchangeRate").item(0).getTextContent());
		    						feeResponse.put("ac:estimatedExchangeRate", element.getElementsByTagName("ac:estimatedExchangeRate").item(0).getTextContent());
		    						feeResponse.put("ac:estimatedReceiveAmount", element.getElementsByTagName("ac:estimatedReceiveAmount").item(0).getTextContent());
		    						feeResponse.put("ac:mgiTransactionSessionID", element.getElementsByTagName("ac:mgiTransactionSessionID").item(0).getTextContent());
		    						feeResponse.put("ac:receiveAgentID","WILL_CALL".equalsIgnoreCase(resDeliveryOption) ? "" : element.getElementsByTagName("ac:receiveAgentID").item(0).getTextContent());
		    						
		                        	Element sendAmountElement = (Element) feeInfo.item(temp3);
	                            	NodeList sendAmount = sendAmountElement.getElementsByTagName("ac:sendAmounts");
	                            	
	                            	for (int t2 = 0; t2 < sendAmount.getLength(); t2++)
	                            	{
	                            		 Node node1 = sendAmount.item(t2);
	                                     if (node1.getNodeType() == Node.ELEMENT_NODE) 
	                                     {
	                                    	Element enumeratedValueInfoElement = (Element) node;
	                                     
	                                        feeResponse.put("ac:sendAmount", enumeratedValueInfoElement.getElementsByTagName("ac:sendAmount").item(t2).getTextContent());
	     	 	                        	feeResponse.put("ac:totalSendFees", enumeratedValueInfoElement.getElementsByTagName("ac:totalSendFees").item(t2).getTextContent());
	     	 	                        	feeResponse.put("ac:totalSendTaxes", enumeratedValueInfoElement.getElementsByTagName("ac:totalSendTaxes").item(t2).getTextContent());
	     	 	                        	feeResponse.put("ac:totalAmountToCollect", enumeratedValueInfoElement.getElementsByTagName("ac:totalAmountToCollect").item(t2).getTextContent());
	                                     }
	                            	}
	                            	
	                            	NodeList receiveAmounts = sendAmountElement.getElementsByTagName("ac:receiveAmounts");
	                            	for (int t3 = 0; t3 < receiveAmounts.getLength(); t3++)
	                            	{
	                            		 Node node1 = receiveAmounts.item(t3);
	                                     if (node1.getNodeType() == Node.ELEMENT_NODE) 
	                                     {
	                                    	Element enumeratedValueInfoElement = (Element) node;
	                                        feeResponse.put("ac:validCurrencyIndicator", enumeratedValueInfoElement.getElementsByTagName("ac:validCurrencyIndicator").item(t3).getTextContent());
	                                        feeResponse.put("ac:receiveAmount", enumeratedValueInfoElement.getElementsByTagName("ac:receiveAmount").item(t3).getTextContent());
	                                        feeResponse.put("ac:payoutCurrency", enumeratedValueInfoElement.getElementsByTagName("ac:payoutCurrency").item(t3).getTextContent());
	                                        feeResponse.put("ac:totalReceiveFees", enumeratedValueInfoElement.getElementsByTagName("ac:totalReceiveFees").item(t3).getTextContent());
	                                        feeResponse.put("ac:totalReceiveTaxes", enumeratedValueInfoElement.getElementsByTagName("ac:totalReceiveTaxes").item(t3).getTextContent());
	                                        feeResponse.put("ac:totalReceiveAmount", enumeratedValueInfoElement.getElementsByTagName("ac:totalReceiveAmount").item(t3).getTextContent());

	                                     }
	                            	}
	                            	break;
		                        }
		                        else
		                        {
		                        	//feeResponse.put("ac:errorString", "DeliveryOption, Country, Currency combination not Found");
		                        }
		                    }
		                }
		            }	
	            }
	            else
	            {
	            	Logger.log("Feelookup Fail tagName : " + tagName +  " actual Response  : " + xmlString  , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	            	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
	            	
	            	Logger.log("Feelookup Fail xmlMap : " + xmlMap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
	            	
	            	HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("Feelookup Fail soap : " + soap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> failBody =  (HashMap<String,Object>)soap.get("soapenv:Body");
        	    	
	            	if (failBody.get("soapenv:Fault")!=null)
					{
						HashMap<String,Object> fault =  (HashMap<String,Object>)failBody.get("soapenv:Fault");
	        			
	                	Logger.log("Feelookup Fail Feelookup Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("Feelookup Fail detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("Feelookup Fail errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) feeResponse.put(m.getKey(), (String) m.getValue());
						}
					}
	            	feeResponse.put("ac:errorString", "APIFail");
	            }
	        } 
	        catch (ParserConfigurationException | SAXException | IOException e) 
	        {
	        	Logger.log("Error in convertXMLToHashMapMgFeeLookup for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", e, Logger.CRITICAL, groupId);
	        }
        }
        catch(Throwable t)
		{
			Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
		}
        return feeResponse;
    }
	
	public HashMap<String, String> moneygramSendReversal(ArrayList <String> exData) 
	{
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		com.api.remitGuru.web.controller.TransactionQueriesController txnQueryCntrl = new com.api.remitGuru.web.controller.TransactionQueriesController();
		ArrayList<String[]> mgSesIdData = new ArrayList<String[]>();
		RGUtil rgutil = new RGUtil();


		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName				= "MONEYGRAM_SEND_REVERSAL";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn 				= exData.get(2) == null ? "" : exData.get(2);
		String mgReferenceNumber	= exData.get(3) == null ? "" : exData.get(3);
		String sendAmount			= exData.get(4) == null ? "" : exData.get(4);
		String feeAmount 			= exData.get(5) == null ? "" : exData.get(5);
		String sendCurrency			= exData.get(6) == null ? "" : exData.get(6);
		String operatorName			= exData.get(7) == null ? "" : exData.get(7);
		String reversalType			= exData.get(8) == null ? "" : exData.get(8);
		String sendReversalReason	= exData.get(9) == null ? "" : exData.get(9);
		String recvMode				= exData.get(10)== null ? "" : exData.get(10);
		String feeRefund			= "N";
		
		String res = "",timeStamp="",txnDate="";
				
		//get TransactionDate
		try
		{
			mgSesIdData  = txnQueryCntrl.getMgSessionIdFromRGTN(groupId,rgtn);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not  getMgSessionIdFromRGTN() for refno : " + rgtn, "API_Transactions.java", "mgTransactions", t, Logger.CRITICAL,groupId);
		}

		if(mgSesIdData != null && mgSesIdData.size() > 0)
		{
			String [] temptp	= (String []) mgSesIdData.get(0);
			txnDate 			= temptp[5] == null ? "" : temptp[5];
		}
		else
		{
			Logger.log("ERROR: mgSesId not found From RGTN:"+rgtn+"--"+mgSesIdData , "API_Transactions.java", "mgTransactions", null, Logger.INFO,groupId.toUpperCase());
		}
				
		if ("-7".equalsIgnoreCase(operatorName))
		{
			reversalType="R";
		}
		/*else
		{
			
			String todayDate  = RGUtil.getFomattedDate("yyyy-MM-dd HH:mm:ss.SSS", new Date());
			
			int daysDiff = rgutil.calculateDaysDifference(todayDate,txnDate,"yyyy-MM-dd HH:mm:ss.SSS",groupId);
			
			Logger.log("moneygramSendReversal getURl() :" +todayDate+":"+txnDate+":"+daysDiff+":", "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.CONF,groupId);

			reversalType=daysDiff == 0 ? "C" : "R";
			
		}*/
				
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String formFreeStaging="",consumerId="",thirdPartyType="",includeUseData="";
			String refundTotalAmount="",refundFaceAmount="",refundFeeAmount="",flags="",totalCheckAmount="";

			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in moneygramSendReversal at getApiPropDetails()  ", "MoneygramIntegration.java","moneygramSendReversal", t, Logger.CRITICAL, api.getGroupId());
			}
			
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID		= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID				= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence		= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token				= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion			= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				formFreeStaging			= propMap.get("formFreeStaging") == null ? "" : propMap.get("formFreeStaging");
				consumerId				= propMap.get("consumerId") == null ? "" : propMap.get("consumerId");
				thirdPartyType			= propMap.get("thirdPartyType") == null ? "" : propMap.get("thirdPartyType");
				includeUseData			= propMap.get("includeUseData") == null ? "" : propMap.get("includeUseData");
				tpOriginCountry		= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent			= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("moneygramSendReversal  Api  properties not found  for userId  :", "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
				
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//4
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);//6
			reqValueList.add(channelType);//7
			reqValueList.add(sendAmount);//8
			reqValueList.add(feeAmount);//9
			reqValueList.add(sendCurrency);//10
			reqValueList.add(mgReferenceNumber);//11
			reqValueList.add(operatorName);//12
			reqValueList.add(reversalType);//13
			reqValueList.add(sendReversalReason);//14
			
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramSendReversal getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.CONF,groupId);
			Logger.log("moneygramSendReversal- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(rgtn);//2
			exrateData.add(recvMode);//3
			exrateData.add(api.getRequestBody());//4
			exrateData.add(mgReferenceNumber);//5
			exrateData.add(sendAmount);//6
			exrateData.add(feeAmount);//7
			exrateData.add(sendCurrency);//8
			exrateData.add(reversalType);//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10 updatedUlId	
						
			int insertResult	= -1;

			try
			{
				insertResult = mgCnt.insertMoneygramSendReversalDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("sendReversal- Error in calling insertMoneygramSendReversalDtls()", "MoneygramIntegration.java", "moneygramSendReversal", t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertMoneygramSendReversalDtls-Result : "+insertResult, "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.INFO, groupId);
			
			String faultcode="",errorCode="";

			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("sendReversal- res :" + res, "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("sendReversal Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMap(res,groupId,"ac:sendReversalResponse");
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "API_Integrations.java", "moneygramSendReversal", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" sendReversal- EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "moneygramSendReversal", null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("sendReversal-Inside parsedResponse is not null for userId  :" + userId, "API_Integrations.java", "moneygramSendReversal", null, Logger.DEBUG,groupId);
						
						faultcode 				= parsedResponse.get("ac:errorString") == null ? ""  : parsedResponse.get("ac:errorString");
						refundTotalAmount 		= parsedResponse.get("ac:refundTotalAmount") == null ? ""  : parsedResponse.get("ac:refundTotalAmount");
						refundFaceAmount 		= parsedResponse.get("ac:refundFaceAmount") == null ? ""  : parsedResponse.get("ac:refundFaceAmount");
						refundFeeAmount 		= parsedResponse.get("ac:refundFeeAmount") == null ? ""  : parsedResponse.get("ac:refundFeeAmount");
						totalCheckAmount 		= parsedResponse.get("ac:totalCheckAmount") == null ? ""  : parsedResponse.get("ac:totalCheckAmount");
						flags 					= parsedResponse.get("ac:flags") == null ? ""  : parsedResponse.get("ac:flags");
						errorCode				= parsedResponse.get("ac:errorCode") == null ? ""  : parsedResponse.get("ac:errorCode");
					}
				}
				else
				{
					Logger.log("sendReversal-moneygramDetailLookup Response Blank: " + res, "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if(null != refundTotalAmount && !"".equals(refundTotalAmount))
					{
						status="S";
					}
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);	//0
					exrateData.add(userId);   	//1
					exrateData.add(""+insertResult);//2
					exrateData.add(rgtn);		//3
					exrateData.add(res);		//4
					exrateData.add(status);		//5
					exrateData.add(refundTotalAmount);		//6
					exrateData.add(refundFeeAmount);		//7
					exrateData.add(totalCheckAmount);		//8
					exrateData.add(mgReferenceNumber);		//9
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = mgCnt.updateMoneygramSendReversalDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("update moneygramSendReversal- Error " + exrateData, "MoneygramIntegration.java", "moneygramSendReversal", t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("moneygramSendReversal update Result :" + updateResult, "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.INFO,groupId);
				
			}
		}	
		else
		{
			Logger.log("moneygramSendReversal Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.INFO,groupId);
		}	
		
		Logger.log("moneygramSendReversal Integration response : " + parsedResponse, "MoneygramIntegration.java", "moneygramSendReversal", null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public int updateMoneygramWebHookStatus(String groupId, String res)
	{
		HashMap<String,String> respResult =new HashMap<String,String>();
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String eventPayload="",rgtn="";
		int updateResult = -1;
		
		if(null!=res && !"".equals(res))
		{
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			ArrayList<String> reqData = new ArrayList<String>();
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			String partnerTransactionId="",referenceNumber="",transactionSendDate="",transactionStatusDate="",transactionStatus="",transactionSubStatus="";
			
			String recvDataCollection="",senderDataCollection="",recvDocCollection="",senderDocCollection="",isTxnHold="N";
			
			reqData.add(res);
			
			try
			{
				Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
				Logger.log("MoneygramWebHookStatus parsedResponse : " + resultHM , "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);	
				
				eventPayload=resultHM.get("eventPayload") 	== null ? "" : resultHM.get("eventPayload");
				
				if(null != eventPayload && !"".equals(eventPayload))
				{
					reqData = new ArrayList<String>();
					reqData.add(eventPayload);
					resultHM = trjsonp.readJSONRequestData(reqData);	
				}
				
				partnerTransactionId	=resultHM.get("partnerTransactionId") 	== null ? "" : resultHM.get("partnerTransactionId").trim();
				referenceNumber			=resultHM.get("referenceNumber") 		== null ? "" : resultHM.get("referenceNumber").trim();
				transactionSendDate		=resultHM.get("transactionSendDate") 	== null ? "" : resultHM.get("transactionSendDate").trim();
				transactionStatusDate	=resultHM.get("transactionStatusDate") 	== null ? "" : resultHM.get("transactionStatusDate").trim();
				transactionStatus		=resultHM.get("transactionStatus") 		== null ? "" : resultHM.get("transactionStatus").trim();
				transactionSubStatus	=resultHM.get("transactionSubStatus") 	== null ? "" : resultHM.get("transactionSubStatus").trim();
				
				
				if (null != transactionSubStatus && !"".equals(transactionSubStatus))
				{
					JSONArray ary = new JSONArray(transactionSubStatus);
					
					if (transactionSubStatus.contains("HOLD"))
						isTxnHold="Y";
					
					for (int i = 0; i < ary.length(); i++) 
					{
						JSONObject jsonobject = ary.getJSONObject(i);
						
						ArrayList<String> reqDataSubStatus = new ArrayList<String>();
						
						reqDataSubStatus.add(jsonobject.toString());

						Map<String,String> resultHMSubStatus = trjsonp.readJSONRequestData(reqDataSubStatus);	
									
						Logger.log("parsed substatus map : "+i+"-"  + resultHMSubStatus, "API_TransFastIntegrations.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
						
						ArrayList txnData = new ArrayList();
						
						updateResult=-1;
						
						String 	subStatus 		= resultHMSubStatus.get("subStatus")== null ? "" : resultHMSubStatus.get("subStatus");
						String 	targetCustomer 	= resultHMSubStatus.get("targetCustomer")== null ? "" : resultHMSubStatus.get("targetCustomer");
						String 	dataToCollect 	= resultHMSubStatus.get("dataToCollect")== null ? "" : resultHMSubStatus.get("dataToCollect");
						
						String dataCollectionNeeded="";
						
						if (null != dataToCollect && !"".equals(dataToCollect)) 
						{
							JSONArray aryData = new JSONArray(dataToCollect);
							
							for (int j = 0; j < aryData.length(); j++) 
							{
								JSONObject jsonobjectDataToCollect = aryData.getJSONObject(j);
								
								ArrayList<String> reqDataDataToCollect = new ArrayList<String>();
								
								reqDataDataToCollect.add(jsonobjectDataToCollect.toString());

								Map<String,String> resultHMDataToCollect = trjsonp.readJSONRequestData(reqDataDataToCollect);	
											
								Logger.log("parsed resultHMDataToCollect map : "+j+"-" + resultHMDataToCollect, "API_TransFastIntegrations.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
								
								String data = resultHMDataToCollect.get("dataCollection")== null ? "" : resultHMDataToCollect.get("dataCollection");
								
								if (null !=data && !"".equals(data))
								{
									if ("".equals(dataCollectionNeeded))
									{
										dataCollectionNeeded=data;
									}
									else
									{
										dataCollectionNeeded=dataCollectionNeeded+","+data;
									}
								}
							}	
						}
						
						Logger.log("Response : " +":"+targetCustomer+":"+ dataCollectionNeeded, "API_TransFastIntegrations.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);

						if("HOLD - DATA COLLECTION NEEDED".equalsIgnoreCase(subStatus))
						{
							if ("RECEIVER".equalsIgnoreCase(targetCustomer))
							{
								recvDataCollection=dataCollectionNeeded;
							}
							else if ("SENDER".equalsIgnoreCase(targetCustomer))
							{
								senderDataCollection=dataCollectionNeeded;
							}
						}
						else if ("HOLD - DOCUMENTATION COLLECTION NEEDED".equalsIgnoreCase(subStatus))
						{
							if ("RECEIVER".equalsIgnoreCase(targetCustomer))
							{
								recvDocCollection=dataCollectionNeeded;
							}
							else if ("SENDER".equalsIgnoreCase(targetCustomer))
							{
								senderDocCollection=dataCollectionNeeded;
							}
						}
						else if ("HOLD - INTERVIEW NEEDED".equalsIgnoreCase(subStatus))
						{
							
						}
						else if ("HOLD - INTERNAL REVIEW".equalsIgnoreCase(subStatus))
						{
							
						}
						else if ("PARTNER HOLD".equalsIgnoreCase(subStatus))
						{
							
						}
						
					}
				}
					
				
			}
			catch (Throwable t)
			{
				Logger.log("MoneygramWebHookStatus- Error in read Response RGTN-"+partnerTransactionId+",referenceNumber"+referenceNumber+",transactionStatus-"+transactionStatus, "MoneygramIntegration.java", "MoneygramWebHookStatus", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("Parsed- RGTN -"+partnerTransactionId+",referenceNumber"+referenceNumber+",transactionStatus-"+transactionStatus, "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO, groupId);

			ArrayList<String> exrateData = new ArrayList<String>();
			
			if(null != res && !"".equals(res))
			{	 
				//ArrayList rgtnData=new ArrayList ();
				ArrayList groupData=new ArrayList ();
				//String strUserId="",recvMode="",statusCode="",benefitResponseCode="",i2cResponseCode="",benefitResultStatus="";
				
				try
				{
					groupData  = txnQueryCntrl.getGroupIdFromMGRef(groupId,referenceNumber);//txnQueryCntrl.
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: Could Not  getGroupIdFromMGRef() for refno : " + referenceNumber, "MoneygramIntegration.java", "MoneygramWebHookStatus", t, Logger.CRITICAL,groupId);
				}

				Logger.log("getGroupIdFromMGRef Result :" + groupData, "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);

				if(groupData != null && groupData.size() > 0)
				{
					String [] tempgp	= (String []) groupData.get(0);
					
					groupId				= tempgp[0] == null ? "" : tempgp[0];
					rgtn				= tempgp[1] == null ? "" : tempgp[1];
					
					Logger.log("getGroupIdFromMGRef Result : rgtn- " + rgtn+",groupId:"+groupId, "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
				}
				
				//insert webhook response in table
				
				exrateData = new ArrayList<String>();
				exrateData.add(groupId);
				exrateData.add(res);					//webHookResponse
				exrateData.add(rgtn);					//DigiRemitRefNo
				exrateData.add(referenceNumber);		//moneygramRefNo
				exrateData.add(transactionSendDate);
				exrateData.add(transactionStatusDate);
				exrateData.add(transactionStatus);
				exrateData.add(transactionSubStatus);
				exrateData.add("-7");					//createdBy
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
				
				try
				{
					updateResult = mgCnt.insertMoneygramWebHookStatusDetails(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log("insertMoneygramWebHookStatusDetails- Error" + exrateData, "MoneygramIntegration.java", "MoneygramWebHookStatus", t, Logger.CRITICAL, groupId);
				}
				Logger.log("insertMoneygramWebHookStatusDetails Insert Result :" + updateResult, "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
				
				//get rgtn from referenceNumber
				/*
				if(null != referenceNumber && !"".equals(referenceNumber) && null !=transactionStatus && !"".equals(transactionStatus))
				{
					updateResult=-1;
					if(null != rgtn && !"".equals(rgtn))
					{
						exrateData = new ArrayList<String>();
						exrateData.add(groupId);
						exrateData.add(rgtn);					//webHookResponse
						exrateData.add(referenceNumber);		//moneygramRefNo
						exrateData.add(transactionStatus);
						exrateData.add(transactionSubStatus);
						exrateData.add(recvDataCollection);
						exrateData.add(recvDocCollection);
						exrateData.add(senderDataCollection);
						exrateData.add(senderDocCollection);
						exrateData.add(isTxnHold);
						exrateData.add("-7");					//createdBy
						exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//05
						
						try
						{
							updateResult = mgCnt.updateMoneygramWebHookStatusDetails(exrateData);
						}
						catch(Throwable t)
						{
							Logger.log("updateMoneygramWebHookStatusDetails- Error" + exrateData, "MoneygramIntegration.java", "MoneygramWebHookStatus", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("updateMoneygramWebHookStatusDetails update Result :" + updateResult, "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
					}
					
					//Update Status in  DR (203 or 301) 
					Logger.log("Update Status in DR strUserId :" + strUserId+",rgtn"+rgtn, "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
					ArrayList txnUpData = new ArrayList();
					int updateReult= -1;
					
					if(("RECEIVED".equalsIgnoreCase(transactionStatus) || "DELIVERED".equalsIgnoreCase(transactionStatus)) && "152".equals(statusCode) && (("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) || "BPI".equals(groupId) || "SDD".equals(groupId)) || "MBME".equals(groupId)))
					{
						statusCode ="203";
						txnUpData.add(groupId);
						txnUpData.add(rgtn);
						txnUpData.add(statusCode); //amount delivered
						txnUpData.add(strUserId);
		
						try
						{
							updateReult = txnQueryCntrl.updateTransactionStatus(txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateTransactionStatus for rgtn : " + rgtn, "MoneygramWebHookStatus.java", "MoneygramWebHookStatus", t, Logger.CRITICAL,groupId);
						}
		
						Logger.log("Update Txn Status "+statusCode+" in DR: " +rgtn + ",updated result :"+updateReult, "MoneygramWebHookStatus.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
						
						if(updateReult > 0)
						{
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId);
							eh.setUserId(strUserId);
							eh.setRgtn(rgtn);
							eh.setEventName("MAIL_TXN_STATUS_203");
							eh.raiseEvent();
							eh.setEventName("SMS_TXN_STATUS_203");
							eh.raiseEvent();
						}
						
						txnUpData = new ArrayList ();
						updateReult=-1;
						
						txnUpData.add(groupId);				//0
						txnUpData.add(strUserId);			//1
						txnUpData.add(rgtn);				//2
						txnUpData.add(transactionStatus);	//3
						txnUpData.add("203");				//4
						txnUpData.add("");					//5
						txnUpData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06
						
						try
						{
							updateReult = mgCnt.updateMoneygramViewTxnStatus (txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateMoneygramViewTxnStatus for rgtn  : " + rgtn, "MoneygramIntegration.java", "MoneygramWebHookStatus", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("Update Txn Status in MoneygramTransactionDetails "+statusCode+" in moneygramTransactionDetails: " +rgtn + ",update Result :"+updateReult, "MoneygramWebHookStatus.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);

					}
					else if (("REJECTED".equalsIgnoreCase(transactionStatus) || "REFUNDED".equalsIgnoreCase(transactionStatus) || "CLOSED".equalsIgnoreCase(transactionStatus)) && "152".equals(statusCode) && (("00".equals(benefitResponseCode) && ("CAPTURED".equals(benefitResultStatus) || "SUCCESS".equals(benefitResultStatus))) || "00".equals(i2cResponseCode) || "BPI".equals(groupId) || "SDD".equals(groupId)) || "MBME".equals(groupId)))
					{
						MoneygramStatusUpdateDaemon mgTxn = new MoneygramStatusUpdateDaemon();
						
						try
						{
							updateReult = mgTxn.updateTransactionCancelFromGatewayStatus (groupId, strUserId, rgtn);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling cancelUserTransaction for rgtn  : " + rgtn, "MoneygramIntegration.java", "MoneygramWebHookStatus", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("updateTransactionCancelFromGatewayStatus : " + updateReult , "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
					
						txnUpData = new ArrayList ();
						updateReult=-1;
						
						txnUpData.add(groupId);				//0
						txnUpData.add(strUserId);			//1
						txnUpData.add(rgtn);				//2
						txnUpData.add(transactionStatus);	//3
						txnUpData.add("301");				//4
						txnUpData.add("30101");				//5
						txnUpData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //06
						
						try
						{
							updateReult = mgCnt.updateMoneygramViewTxnStatus (txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateMoneygramViewTxnStatus for rgtn  : " + rgtn, "MoneygramIntegration.java", "MoneygramWebHookStatus", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("Update Txn Status in MoneygramTransactionDetails "+statusCode+" in moneygramTransactionDetails: " +rgtn + ",updated in TransactionStatus is :"+updateReult, "MoneygramWebHookStatus.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
					}
				} */
			}
			else
			{
				Logger.log("MoneygramWebHookStatus Response blank :" + res, "MoneygramIntegration.java", "MoneygramWebHookStatus", null, Logger.INFO,groupId);
			}
		
		}
		return updateResult;
	}
	
	public HashMap<String, String> moneygramFeeLookupDaemon(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();

		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exData.get(0));
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		String apiName				= "MONEYGRAM_FEELOOKUP";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String nickname				= exData.get(2) == null ? "" : exData.get(2);
		String amount				= exData.get(3) == null ? "" : exData.get(3);
		String receiveCountry		= exData.get(4) == null ? "" : exData.get(4);
		String receiveCurrency		= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode			= exData.get(6) == null ? "" : exData.get(6);
		String allOptions			= "true";//exData.get(7) == null ? "" : exData.get(7);
		String timeStamp			= exData.get(8) == null ? "" : exData.get(8);
		String enteredAmountCurrency= exData.get(9) == null ? "" : exData.get(9);
		String sendCurrency			= exData.get(10) == null ? "" : exData.get(10);
		String res = "";
		String recvIsoCountryCode="";
		
		
		//get receiver ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
		try
		{
			countryDtls = countryCnt.getCountryDetails(receiveCountry,groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails()", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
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
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in terrapayFetchRate at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID			= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID					= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence			= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token					= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion				= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				tpOriginCountry			= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent				= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
			}
			else
			{
				Logger.log("moneygramFeeLookup  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			    
			String deliveryOption="";
			if ("DC".equals(recvModeCode))
			{
				deliveryOption="BANK_DEPOSIT";
			}
			else if ("MW".equals(recvModeCode))
			{
				deliveryOption="DIRECT_TO_ACCT";
			}
			else if ("CP".equals(recvModeCode))
			{
				deliveryOption="WILL_CALL";
			} 
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//timestamp
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);
			reqValueList.add(channelType);
			reqValueList.add(targetAudience);
			reqValueList.add(productType);
			
			if(receiveCurrency.equals(enteredAmountCurrency))
			{
				reqValueList.add("<receiveAmount>"+amount+"</receiveAmount>");//10
			}
			else
			{
				reqValueList.add("<amountExcludingFee>"+amount+"</amountExcludingFee>");//10
			}
			
			reqValueList.add(recvIsoCountryCode);
			reqValueList.add(deliveryOption);
			reqValueList.add(receiveCurrency);
			reqValueList.add(sendCurrency);
			reqValueList.add(allOptions);//15
			reqValueList.add(userId.substring(0, 7));//16 operatorName
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramFeeLookup getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log("moneygramFeeLookup- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(nickname);//2
			exrateData.add(sendCurrency);//3
			exrateData.add(enteredAmountCurrency);//4
			exrateData.add(receiveCountry);//5
			exrateData.add(receiveCurrency);//6
			exrateData.add(amount);//7
			exrateData.add(recvModeCode);//8
			exrateData.add(api.getRequestBody());//9
			exrateData.add(status);//10
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11 updatedUlId	
						
			int insertResult	= -1;
			
			try
			{
				insertResult = mgCnt.insertMoneygramFeeLookupDaemonDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("moneygramFeeLookup- Error in calling insertMoneygramFeeLookupDtls()", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertResult : "+insertResult, "MoneygramIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("moneygramFeeLookup- Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				String recvAmount="",receiveAgentID="",faultcode="",exRate="",sendAmount="",curIndicator="",totalSendFees="",totalSendTaxes = "",totalAmountToCollect="",mgiTxnSesId="";
				String receiveFee="",receiveFeeTax="",finalReceiveAmount="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMapMgFeeLookup(res,groupId,"ac:feeLookupResponse",recvIsoCountryCode,receiveCurrency,deliveryOption);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
						
						recvAmount 				= parsedResponse.get("ac:receiveAmount") == null ? ""  : parsedResponse.get("ac:receiveAmount");
						mgiTxnSesId 			= parsedResponse.get("ac:mgiTransactionSessionID") == null ? ""  : parsedResponse.get("ac:mgiTransactionSessionID");
						sendAmount 				= parsedResponse.get("ac:sendAmount") == null ? ""  : parsedResponse.get("ac:sendAmount");
						totalSendFees 			= parsedResponse.get("ac:totalSendFees") == null ? ""  : parsedResponse.get("ac:totalSendFees");
						totalAmountToCollect 	= parsedResponse.get("ac:totalAmountToCollect") == null ? ""  : parsedResponse.get("ac:totalAmountToCollect");
						totalSendTaxes 			= parsedResponse.get("ac:totalSendTaxes") == null ? ""  : parsedResponse.get("ac:totalSendTaxes");
						curIndicator 			= parsedResponse.get("ac:validCurrencyIndicator") == null ? ""  : parsedResponse.get("ac:validCurrencyIndicator");
						receiveAgentID 			= parsedResponse.get("ac:receiveAgentID") == null ? ""  : parsedResponse.get("ac:receiveAgentID");
						faultcode 				= parsedResponse.get("ac:errorString") == null ? ""  : parsedResponse.get("ac:errorString");
						exRate 					= parsedResponse.get("ac:validExchangeRate") == null ? ""  : parsedResponse.get("ac:validExchangeRate");
						receiveFee 				= parsedResponse.get("ac:totalReceiveFees") == null ? ""  : parsedResponse.get("ac:totalReceiveFees");
						receiveFeeTax 			= parsedResponse.get("ac:totalReceiveTaxes") == null ? ""  : parsedResponse.get("ac:totalReceiveTaxes");
						finalReceiveAmount 		= parsedResponse.get("ac:totalReceiveAmount") == null ? ""  : parsedResponse.get("ac:totalReceiveAmount");

					/*	if ("false".equalsIgnoreCase(curIndicator))
						{
							exRate 				= parsedResponse.get("ac:estimatedExchangeRate") == null ? ""  : parsedResponse.get("ac:estimatedExchangeRate");
						}
						else
						{
							exRate 				= parsedResponse.get("ac:validExchangeRate") == null ? ""  : parsedResponse.get("ac:validExchangeRate");
						}*/
						
						feeResponse.put("recvAmount", recvAmount);
						feeResponse.put("exRate", exRate);
						feeResponse.put("mgiTxnSesId", mgiTxnSesId);
						feeResponse.put("sendAmount", sendAmount);
						feeResponse.put("totalSendFees", totalSendFees);
						feeResponse.put("totalSendTaxes", totalSendTaxes);
						feeResponse.put("totalAmountToCollect", totalAmountToCollect);
						feeResponse.put("receiveAgentID", receiveAgentID);
						feeResponse.put("error", faultcode);
						feeResponse.put("currencyIndicator", curIndicator);
						feeResponse.put("receiveFee", receiveFee);
						feeResponse.put("receiveFeeTax", receiveFeeTax);
						feeResponse.put("finalReceiveAmount", finalReceiveAmount);
					}
				}
				else
				{
					Logger.log("moneygramFeeLookup Response Blank: " + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if(null != exRate && !"".equals(exRate))
					{
						status="S";
					}
				
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(recvAmount);//5
					exrateData.add(exRate);//6
					exrateData.add(sendAmount);//7
					exrateData.add(totalSendFees);//8
					exrateData.add(totalSendTaxes);//9
					exrateData.add(totalAmountToCollect);//10
					exrateData.add(mgiTxnSesId);//11
					exrateData.add(curIndicator);//12
					exrateData.add(receiveAgentID);//13
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//14
					
					try
					{
						updateResult = mgCnt.updateMoneygramFeeLookupDaemonDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateMoneygramFeeLookupDtls- Error while calling updateMoneygramFeeLookupDtls exrateData : " + exrateData, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("MoneygramFeeLookupDtls Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("MoneygramFeeLookupDtls Integration final feeResponse : " + feeResponse, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public HashMap<String, String> convertXMLToHashMapMgFeeLookupPKR(String xmlString, String groupId,String tagName,String recvCountry,String recvCurrency,String recvAllOption,String PKPRI) throws Exception {

        HashMap<String, String> feeResponse = new HashMap<String, String>();
        
        try
        {
        	//DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        	DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();
        	try 
        	{
	            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

	            DocumentBuilder db = dbf.newDocumentBuilder();

	            Document doc = db.parse(new InputSource(new StringReader(xmlString)));
	            
	            doc.getDocumentElement().normalize();

				Logger.log("Root Element: "+doc.getDocumentElement().getNodeName(), "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupId);

	            NodeList body = doc.getElementsByTagName("ac:feeLookupResponse");
	            
	            if (null !=body && body.getLength()>0)
	            {
	            	for(int j = 0; j < body.getLength(); j++)
		            {
		            	Element bodyElement = (Element) body.item(j);
		            	NodeList feeInfo = bodyElement.getElementsByTagName("ac:feeInfo");
		                for (int temp3 = 0; temp3 < feeInfo.getLength(); temp3++) 
		                {
		                    Node node = feeInfo.item(temp3);
		                    if (node.getNodeType() == Node.ELEMENT_NODE) 
		                    {
		                        Element element = (Element) node;

		                        String resValidRevCur 		= element.getElementsByTagName("ac:validReceiveCurrency").item(0).getTextContent();
		                        String resDeliveryOption 	= element.getElementsByTagName("ac:deliveryOption").item(0).getTextContent();
		                        String resReceiveCountry 	= element.getElementsByTagName("ac:receiveCountry").item(0).getTextContent();
		                        
		                        if(recvCountry.equalsIgnoreCase(resReceiveCountry) && recvCurrency.equalsIgnoreCase(resValidRevCur) && recvAllOption.equalsIgnoreCase(resDeliveryOption))
		                        {
		                        	Element sendAmountElement = (Element) feeInfo.item(temp3);
	                            	NodeList sendAmount = sendAmountElement.getElementsByTagName("ac:sendAmounts");
	                            	String mgSendAmount="";
	                            	
		                        	for (int t2 = 0; t2 < sendAmount.getLength(); t2++)
	                            	{
	                            		 Node node1 = sendAmount.item(t2);
	                                     if (node1.getNodeType() == Node.ELEMENT_NODE) 
	                                     {
	                                    	Element enumeratedValueInfoElement = (Element) node;
	                                    	mgSendAmount=enumeratedValueInfoElement.getElementsByTagName("ac:sendAmount")==null ? "" : enumeratedValueInfoElement.getElementsByTagName("ac:sendAmount").item(t2).getTextContent();
	                                     }
	                            	}
		                        	
		            				Logger.log("mgSendAmount "+mgSendAmount, "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupId);

		                    		String pkpri	= EnvProperties.getPropertyValue("MG_PKPRI_AMOUNT") == null ? "0" : EnvProperties.getPropertyValue("MG_PKPRI_AMOUNT");
		                    		double pkpriAmount = Double.parseDouble(pkpri);
		                    		
		            				Logger.log("pkpriAmount "+pkpriAmount, "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupId);

		                    		double amount = 0.0;
		                    		
		                    		if (mgSendAmount != null && !mgSendAmount.isEmpty()) 
		                    		{
		                    		    try 
		                    		    {
		                    		        amount = Double.parseDouble(mgSendAmount);
		                    		    } 
		                    		    catch (NumberFormatException e) 
		                    		    {
		                    	        	Logger.log("Error in covert send amount in double: ", "API_Integrations.java", "API_Integrations", e, Logger.CRITICAL, groupId);
		                    		    }
		                    		}
		                        	
		                        	if (resReceiveCountry.equalsIgnoreCase("PAK") && resValidRevCur .equalsIgnoreCase("PKR") && resDeliveryOption.equalsIgnoreCase("BANK_DEPOSIT"))
		                        	{
				                        String receiveAgentAbbreviation = element.getElementsByTagName("ac:receiveAgentAbbreviation").item(0).getTextContent();
			            				
				                        Logger.log("receiveAgentAbbreviation "+receiveAgentAbbreviation, "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupId);

				                    	if ("True".equalsIgnoreCase(PKPRI) && amount >= pkpriAmount)
				                        {
				            				Logger.log("PKPRI "+PKPRI, "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupId);

				                        	if (!"PRI Global".equalsIgnoreCase(receiveAgentAbbreviation))
						                        continue;
				                        }
		                        	}
		                        	feeResponse.put("ac:validReceiveAmount", element.getElementsByTagName("ac:validReceiveAmount").item(0).getTextContent());
		    						feeResponse.put("ac:validExchangeRate", element.getElementsByTagName("ac:validExchangeRate").item(0).getTextContent());
		    						feeResponse.put("ac:estimatedExchangeRate", element.getElementsByTagName("ac:estimatedExchangeRate").item(0).getTextContent());
		    						feeResponse.put("ac:estimatedReceiveAmount", element.getElementsByTagName("ac:estimatedReceiveAmount").item(0).getTextContent());
		    						feeResponse.put("ac:mgiTransactionSessionID", element.getElementsByTagName("ac:mgiTransactionSessionID").item(0).getTextContent());
		    						feeResponse.put("ac:receiveAgentID","WILL_CALL".equalsIgnoreCase(resDeliveryOption) ? "" : element.getElementsByTagName("ac:receiveAgentID").item(0).getTextContent());
		                        	
	                            	for (int t2 = 0; t2 < sendAmount.getLength(); t2++)
	                            	{
	                            		 Node node1 = sendAmount.item(t2);
	                                     if (node1.getNodeType() == Node.ELEMENT_NODE) 
	                                     {
	                                    	Element enumeratedValueInfoElement = (Element) node;
	                                     
	                                        feeResponse.put("ac:sendAmount", enumeratedValueInfoElement.getElementsByTagName("ac:sendAmount").item(t2).getTextContent());
	     	 	                        	feeResponse.put("ac:totalSendFees", enumeratedValueInfoElement.getElementsByTagName("ac:totalSendFees").item(t2).getTextContent());
	     	 	                        	feeResponse.put("ac:totalSendTaxes", enumeratedValueInfoElement.getElementsByTagName("ac:totalSendTaxes").item(t2).getTextContent());
	     	 	                        	feeResponse.put("ac:totalAmountToCollect", enumeratedValueInfoElement.getElementsByTagName("ac:totalAmountToCollect").item(t2).getTextContent());
	                                     }
	                            	}
	                            	
	                            	NodeList receiveAmounts = sendAmountElement.getElementsByTagName("ac:receiveAmounts");
	                            	for (int t3 = 0; t3 < receiveAmounts.getLength(); t3++)
	                            	{
	                            		 Node node1 = receiveAmounts.item(t3);
	                                     if (node1.getNodeType() == Node.ELEMENT_NODE) 
	                                     {
	                                    	Element enumeratedValueInfoElement = (Element) node;
	                                        feeResponse.put("ac:validCurrencyIndicator", enumeratedValueInfoElement.getElementsByTagName("ac:validCurrencyIndicator").item(t3).getTextContent());
	                                        feeResponse.put("ac:receiveAmount", enumeratedValueInfoElement.getElementsByTagName("ac:receiveAmount").item(t3).getTextContent());
	                                        feeResponse.put("ac:payoutCurrency", enumeratedValueInfoElement.getElementsByTagName("ac:payoutCurrency").item(t3).getTextContent());
	                                        feeResponse.put("ac:totalReceiveFees", enumeratedValueInfoElement.getElementsByTagName("ac:totalReceiveFees").item(t3).getTextContent());
	                                        feeResponse.put("ac:totalReceiveTaxes", enumeratedValueInfoElement.getElementsByTagName("ac:totalReceiveTaxes").item(t3).getTextContent());
	                                        feeResponse.put("ac:totalReceiveAmount", enumeratedValueInfoElement.getElementsByTagName("ac:totalReceiveAmount").item(t3).getTextContent());

	                                     }
	                            	}
	                            	break;
		                        }
		                        else
		                        {
		                        	//feeResponse.put("ac:errorString", "DeliveryOption, Country, Currency combination not Found");
		                        }
		                    }
		                }
		            }	
	            }
	            else
	            {
	            	Logger.log("Feelookup Fail tagName : " + tagName +  " actual Response  : " + xmlString  , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	            	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
	            	
	            	Logger.log("Feelookup Fail xmlMap : " + xmlMap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
	            	
	            	HashMap<String,Object> soap =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
					
					Logger.log("Feelookup Fail soap : " + soap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	    	HashMap<String,Object> failBody =  (HashMap<String,Object>)soap.get("soapenv:Body");
        	    	
	            	if (failBody.get("soapenv:Fault")!=null)
					{
						HashMap<String,Object> fault =  (HashMap<String,Object>)failBody.get("soapenv:Fault");
	        			
	                	Logger.log("Feelookup Fail Feelookup Fault : " + fault.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

	                	HashMap<String,Object> detail =  (HashMap<String,Object>)fault.get("detail");
                    	
            			Logger.log("Feelookup Fail detail : " + detail.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
    					
    					HashMap<String,Object> errors =  (HashMap<String,Object>)detail.get("ac:errors");
                    	
            			Logger.log("Feelookup Fail errors : " + errors.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
            			
            			HashMap<String,Object> error =  (HashMap<String,Object>)errors.get("ac:error");
            			
            			for (Map.Entry<String, Object> m : error.entrySet()) 
						{
	        				if(m.getValue() instanceof String) feeResponse.put(m.getKey(), (String) m.getValue());
						}
					}
	            	feeResponse.put("ac:errorString", "APIFail");
	            }
	        } 
	        catch (ParserConfigurationException | SAXException | IOException e) 
	        {
	        	Logger.log("Error in convertXMLToHashMapMgFeeLookup for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", e, Logger.CRITICAL, groupId);
	        }
        }
        catch(Throwable t)
		{
			Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
		}
        return feeResponse;
    }
	
	public String checkPKPRIRebitStatus (String groupId, String userId,String recvNickName,String rgtn) throws Throwable
	{
		
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		RGUserController usrCntrl = new RGUserController();
		ReceiverController recvCntrl = new ReceiverController();
		
		String logname="checkPKPRIRebitStatus";
		String loginId = "",groupIds="",userIds="";
		String pkpriApplicable="true";
				
		try
		{
			loginId = usrCntrl.getLoginId(groupId, userId);
		}
		catch(Throwable t)
		{	
			Logger.log( "Error in getLoginId", "MoneygramIntegration.java",logname, t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("getLoginId for "+userId+" & loginid-"+ loginId , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);

		ArrayList resultData =new ArrayList<>();
		
		try
		{
			resultData  = usrCntrl.getSenderUserList(groupId, loginId);
		}
		catch(Throwable t)
		{	
			Logger.log( "Error in getSenderUserList()", "MoneygramIntegration.java",logname, t, Logger.CRITICAL, groupId);
		}
		
		if (resultData != null && resultData.size() > 0)
		{
			for(int i = 0;i < resultData.size();i++)
			{
				String [] temp2		= (String [])resultData.get(i);
				if(i == 0)
				{
					groupIds = (temp2[1] == null ? "" : temp2[1]);
					userIds = (temp2[4] == null ? "" : temp2[4]);
				}
				else
				{
					groupIds = groupIds + "," +(temp2[1] == null ? "" : temp2[1]);
					userIds = userIds + "," +(temp2[4] == null ? "" : temp2[4]);
				}
			}
		}
		
		Logger.log("groupIds & userIds for "+loginId+"->"+ groupIds+"-"+userIds , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);

		//get Receiver Details 
		String recvMode="",recvAccNumber="",recvBankName="",recvCountryCode="",recvCurrencyCode="";

		if (!"".equalsIgnoreCase(rgtn))
		{
			//get details from transaction table
			ArrayList txnDtlData = new ArrayList<>();
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			try
			{
				txnDtlData  = txnQueryCntrl.getTransactionDtl(groupId, userId, rgtn);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for rgtn : " + rgtn, "MoneygramIntegration.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("GetTransactionDtl Size for the rgtn:" + rgtn + " Res:" + txnDtlData.size() ,"MoneygramIntegration.java", logname, null, Logger.INFO, groupId.toUpperCase());
			
			if(txnDtlData != null && txnDtlData.size() > 0)
			{
				String [] temp	= (String []) txnDtlData.get(0);
				
				recvMode  				= temp[16] == null ? "" : temp[16];
				recvAccNumber			= temp[18] == null ? "" : encDec.decryptString(temp[18]);
				recvBankName			= temp[20] == null ? "" : temp[20];
				recvCountryCode			= temp[24] == null ? "" : temp[24];
				recvCurrencyCode		= temp[25] == null ? "" : temp[25];
			}
		}
		else
		{
			//get details from receiver table 
			ArrayList userData = new ArrayList();
			ArrayList result = new ArrayList(); //receiverDetails
			
			userData.add(groupId);//groupId
			userData.add(userId);//userId
			userData.add(""); //loginid
			userData.add(recvNickName);//nickName
			userData.add(""); // search
				
			try
			{
				result  = recvCntrl.getReceiverDetails(userData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getReceiverDetails", "MoneygramIntegration.java",logname, t, Logger.CRITICAL,groupId);
			}
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String []) result.get(0);
				recvMode  				= temp[21] == null ? "" : temp[21];
				recvAccNumber			= temp[23] == null ? "" : temp[23];
				recvBankName			= temp[26] == null ? "" : temp[26];
				recvCountryCode			= temp[12] == null ? "" : temp[12];
				recvCurrencyCode		= temp[51] == null ? "" : temp[51];
			}
		}
		
		//logic
		HashMap<String,String> propMap = new HashMap<String,String>();
		String pkpriAgent="",pkpriAmount="",pkpriInterval="";
		try
		{
			propMap = mgCnt.getApiPropDetails(groupId,propApiName);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error getApiPropDetails()  ", "MoneygramIntegration.java",logname, t, Logger.CRITICAL,groupId);
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			pkpriAgent 	  		= propMap.get("MONEYGRAM_PKPRI_AGENT") == null ? "" : propMap.get("MONEYGRAM_PKPRI_AGENT");
			pkpriAmount 		= propMap.get("PKPRI_AMOUNT") == null ? "" : propMap.get("PKPRI_AMOUNT");
			pkpriInterval		= propMap.get("PKPRI_INTERVAL") == null ? "24" : propMap.get("PKPRI_INTERVAL");
			
			Logger.log("pkpriAmount -> "+pkpriAmount , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);
			Logger.log("pkpriAgent -> "+pkpriAgent , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);
			Logger.log("pkpriInterval -> "+pkpriInterval , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);
		}
		
		int interval = Integer.parseInt(pkpriInterval);
		
		ArrayList pkpriRebitTxnDtl = new ArrayList();
		ArrayList recvData = new ArrayList();
		
		recvData.add(groupId);		//0
		recvData.add(userId);		//1
		recvData.add(groupIds);		//2
		recvData.add(userIds);		//3
		recvData.add(recvCountryCode);//4
		recvData.add(recvMode);		//5 recv country
		recvData.add(recvBankName);	//6 mode
		recvData.add(recvAccNumber);//7 mode
		recvData.add(pkpriAmount);	//8 pkpri amount
		recvData.add("MONEYGRAM");	//9 procPartner
		recvData.add(pkpriAgent);	//10 pkpri agent
		recvData.add(interval);		//11 interval
		
		try
		{
			pkpriRebitTxnDtl = mgCnt.getPKPRIRebitTxnDetails(recvData);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getReceiverDetails", "MoneygramIntegration.java", logname, t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("getPKPRIRebitTxnDetails for "+userId+" & "+recvNickName+"->"+ pkpriRebitTxnDtl.size() , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);

		if(null != pkpriRebitTxnDtl && pkpriRebitTxnDtl.size() > 0)
		{
			pkpriApplicable="false";
		}
		
		Logger.log("pkpriApplicable for "+userId+" & "+recvNickName+"->"+ pkpriApplicable , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);

		return pkpriApplicable;
	}
	
	public HashMap<String, String> moneygramFeeLookupPKBankdeposit(ArrayList <String> exData) 
	{
		HashMap<String, String> feeResponse = new HashMap<String, String>();
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		
		String apiName				= "MONEYGRAM_FEELOOKUP";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String nickname				= exData.get(2) == null ? "" : exData.get(2);
		String amount				= exData.get(3) == null ? "" : exData.get(3);
		String receiveCountry		= exData.get(4) == null ? "" : exData.get(4);
		String receiveCurrency		= exData.get(5) == null ? "" : exData.get(5);
		String recvModeCode			= exData.get(6) == null ? "" : exData.get(6);
		String allOptions			= "true";//exData.get(7) == null ? "" : exData.get(7);
		String timeStamp			= exData.get(8) == null ? "" : exData.get(8);
		String enteredAmountCurrency= exData.get(9) == null ? "" : exData.get(9);
		String sendCurrency			= exData.get(10) == null ? "" : exData.get(10);
		String recvBank				= exData.get(11) == null ? "" : exData.get(11);
		String recvAccNo			= exData.get(12) == null ? "" : exData.get(12);
		String isPkpriApplicable	= exData.get(13) == null ? "" : exData.get(13);
		String res = "";
		String recvIsoCountryCode="";
		
		
		//get receiver ISO Country Code
		com.api.remitGuru.web.controller.CountryController countryCnt= new com.api.remitGuru.web.controller.CountryController();
		ArrayList countryDtls = new ArrayList();
		try
		{
			countryDtls = countryCnt.getCountryDetails(receiveCountry,groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails()", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, groupId);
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
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",tpUserName="",tpPassword="",tpOriginCountry="",tpUserAgent="";	
			String unitProfileID="",agentID="",agentSequence="",token="",apiVersion="",	clientSoftwareVersion="",channelType="",targetAudience="",productType="";
			String errorCode="",pkpriAgentDefined="";
			try
			{
				propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in terrapayFetchRate at getApiPropDetails()  ", "MoneygramIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				unitProfileID			= propMap.get("unitProfileID") == null ? "" : propMap.get("unitProfileID");
				agentID					= propMap.get("agentID") == null ? "" : propMap.get("agentID");
				agentSequence			= propMap.get("agentSequence") == null ? "" : propMap.get("agentSequence");
				token					= propMap.get("token") == null ? "" : propMap.get("token");
				apiVersion				= propMap.get("apiVersion") == null ? "" : propMap.get("apiVersion");
				clientSoftwareVersion	= propMap.get("clientSoftwareVersion") == null ? "" : propMap.get("clientSoftwareVersion");
				channelType				= propMap.get("channelType") == null ? "" : propMap.get("channelType");
				targetAudience			= propMap.get("targetAudience") == null ? "" : propMap.get("targetAudience");
				productType				= propMap.get("productType") == null ? "" : propMap.get("productType");
				tpOriginCountry			= propMap.get("ORIGINCOUNTRY") == null ? "" : propMap.get("ORIGINCOUNTRY");
				tpUserAgent				= propMap.get("UserAgent") == null ? "" : propMap.get("UserAgent");
				pkpriAgentDefined 	  	= propMap.get("MONEYGRAM_PKPRI_AGENT") == null ? "" : propMap.get("MONEYGRAM_PKPRI_AGENT").trim();

			}
			else
			{
				Logger.log("moneygramFeeLookup  Api  properties not found  for userId  :", "MoneygramIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/xml");
			reqPropertyMap.put("Content-Type", "application/xml");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", "");
			api.setReqPropertyMap(reqPropertyMap);	
			
			/*ZonedDateTime zdt = ZonedDateTime.now();
			timeStamp=zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);*/
			
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
			timeStamp = sdf1.format(new Date());
			    
			String deliveryOption="";
			if ("DC".equals(recvModeCode))
			{
				deliveryOption="BANK_DEPOSIT";
			}
			else if ("MW".equals(recvModeCode))
			{
				deliveryOption="DIRECT_TO_ACCT";
			}
			else if ("CP".equals(recvModeCode))
			{
				deliveryOption="WILL_CALL";
			} 
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(unitProfileID);//0
			reqValueList.add(agentID);
			reqValueList.add(agentSequence);
			reqValueList.add(token);
			reqValueList.add(timeStamp);//timestamp
			reqValueList.add(apiVersion);//5
			reqValueList.add(clientSoftwareVersion);
			reqValueList.add(channelType);
			reqValueList.add(targetAudience);
			reqValueList.add(productType);
			
			if(receiveCurrency.equals(enteredAmountCurrency))
			{
				reqValueList.add("<receiveAmount>"+amount+"</receiveAmount>");//10
			}
			else
			{
				reqValueList.add("<amountExcludingFee>"+amount+"</amountExcludingFee>");//10
			}
			
			reqValueList.add(recvIsoCountryCode);
			reqValueList.add(deliveryOption);
			reqValueList.add(receiveCurrency);
			reqValueList.add(sendCurrency);
			reqValueList.add(allOptions);//15
			reqValueList.add(userId.substring(0, 7));//16 operatorName
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log("moneygramFeeLookup getURl() :" + api.getApiUrl()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log("moneygramFeeLookup- getRequestBody() :" + api.getRequestBody()+":", "MoneygramIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data 
			ArrayList<String> exrateData = new ArrayList<String>();

			exrateData.add(groupId);//0
			exrateData.add(userId);//1
			exrateData.add(nickname);//2
			exrateData.add(sendCurrency);//3
			exrateData.add(enteredAmountCurrency);//4
			exrateData.add(receiveCountry);//5
			exrateData.add(receiveCurrency);//6
			exrateData.add(amount);//7
			exrateData.add(recvModeCode);//8
			exrateData.add(api.getRequestBody());//9
			exrateData.add(status);//10
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11 updatedUlId	
						
			int insertResult	= -1;
			try
			{
				insertResult = mgCnt.insertMoneygramFeeLookupDtls(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log("moneygramFeeLookup- Error in calling insertMoneygramFeeLookupDtls()", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			Logger.log("insertResult : "+insertResult, "MoneygramIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("moneygramFeeLookup- Daemon is stopped : " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				String recvAmount="",receiveAgentID="",faultcode="",exRate="",sendAmount="",curIndicator="",totalSendFees="",totalSendTaxes = "",totalAmountToCollect="",mgiTxnSesId="";
				String receiveFee="",receiveFeeTax="",finalReceiveAmount="";
				HashMap<String, String> parsedResponse = new HashMap<String, String>();
				
				if(null!=res && !"".equals(res))
				{
					try 
					{
						parsedResponse = convertXMLToHashMapMgFeeLookupPKR(res,groupId,"ac:feeLookupResponse",recvIsoCountryCode,receiveCurrency,deliveryOption,isPkpriApplicable);
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while parsing eotp response", "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(" EOTP parsedResponse : " + parsedResponse , "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
					
					if(null != parsedResponse && parsedResponse.size() > 0)
					{
						Logger.log("Inside parsedResponse is not null for userId  :" + userId, "MoneygramIntegration.java", apiName, null, Logger.DEBUG,groupId);
						
						recvAmount 				= parsedResponse.get("ac:receiveAmount") == null ? ""  : parsedResponse.get("ac:receiveAmount");
						mgiTxnSesId 			= parsedResponse.get("ac:mgiTransactionSessionID") == null ? ""  : parsedResponse.get("ac:mgiTransactionSessionID");
						sendAmount 				= parsedResponse.get("ac:sendAmount") == null ? ""  : parsedResponse.get("ac:sendAmount");
						totalSendFees 			= parsedResponse.get("ac:totalSendFees") == null ? ""  : parsedResponse.get("ac:totalSendFees");
						totalAmountToCollect 	= parsedResponse.get("ac:totalAmountToCollect") == null ? ""  : parsedResponse.get("ac:totalAmountToCollect");
						totalSendTaxes 			= parsedResponse.get("ac:totalSendTaxes") == null ? ""  : parsedResponse.get("ac:totalSendTaxes");
						curIndicator 			= parsedResponse.get("ac:validCurrencyIndicator") == null ? ""  : parsedResponse.get("ac:validCurrencyIndicator");
						receiveAgentID 			= parsedResponse.get("ac:receiveAgentID") == null ? ""  : parsedResponse.get("ac:receiveAgentID").trim();
						faultcode 				= parsedResponse.get("ac:errorString") == null ? ""  : parsedResponse.get("ac:errorString");
						exRate 					= parsedResponse.get("ac:validExchangeRate") == null ? ""  : parsedResponse.get("ac:validExchangeRate");
						receiveFee 				= parsedResponse.get("ac:totalReceiveFees") == null ? ""  : parsedResponse.get("ac:totalReceiveFees");
						receiveFeeTax 			= parsedResponse.get("ac:totalReceiveTaxes") == null ? ""  : parsedResponse.get("ac:totalReceiveTaxes");
						finalReceiveAmount 		= parsedResponse.get("ac:totalReceiveAmount") == null ? ""  : parsedResponse.get("ac:totalReceiveAmount");
						errorCode		 		= parsedResponse.get("ac:errorCode") == null ? ""  : parsedResponse.get("ac:errorCode");

					/*	if ("false".equalsIgnoreCase(curIndicator))
						{
							exRate 				= parsedResponse.get("ac:estimatedExchangeRate") == null ? ""  : parsedResponse.get("ac:estimatedExchangeRate");
						}
						else
						{
							exRate 				= parsedResponse.get("ac:validExchangeRate") == null ? ""  : parsedResponse.get("ac:validExchangeRate");
						}*/
						
						feeResponse.put("recvAmount", recvAmount);
						feeResponse.put("exRate", exRate);
						feeResponse.put("mgiTxnSesId", mgiTxnSesId);
						feeResponse.put("sendAmount", sendAmount);
						feeResponse.put("totalSendFees", totalSendFees);
						feeResponse.put("totalSendTaxes", totalSendTaxes);
						feeResponse.put("totalAmountToCollect", totalAmountToCollect);
						feeResponse.put("receiveAgentID", receiveAgentID);
						feeResponse.put("error", faultcode);
						feeResponse.put("currencyIndicator", curIndicator);
						feeResponse.put("receiveFee", receiveFee);
						feeResponse.put("receiveFeeTax", receiveFeeTax);
						feeResponse.put("finalReceiveAmount", finalReceiveAmount);
						feeResponse.put("errorCode", errorCode);
						
						if (pkpriAgentDefined.equalsIgnoreCase(receiveAgentID))
						{
							feeResponse.put("routing", "PKPRI");
						}
					}
				}
				else
				{
					Logger.log("moneygramFeeLookup Response Blank: " + res, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;

				if(null != res && !"".equals(res))
				{	 
					if(null != exRate && !"".equals(exRate))
					{
						status="S";
					}
				
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);//0
					exrateData.add(userId);   //1
					exrateData.add(""+insertResult);//2
					exrateData.add(res);	//3
					exrateData.add(status);	//4
					exrateData.add(recvAmount);//5
					exrateData.add(exRate);//6
					exrateData.add(sendAmount);//7
					exrateData.add(totalSendFees);//8
					exrateData.add(totalSendTaxes);//9
					exrateData.add(totalAmountToCollect);//10
					exrateData.add(mgiTxnSesId);//11
					exrateData.add(curIndicator);//12
					exrateData.add(receiveAgentID);//13
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//14
					
					try
					{
						updateResult = mgCnt.updateMoneygramFeeLookupDtls(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateMoneygramFeeLookupDtls- Error while calling updateMoneygramFeeLookupDtls exrateData : " + exrateData, "MoneygramIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("MoneygramFeeLookupDtls Integration is stopped due to issues " + api.toString() , "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("MoneygramFeeLookupDtls Integration final feeResponse : " + feeResponse, "MoneygramIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return feeResponse;
	}
	
	public String getMgReceiveAgentIdfromRgtn(String groupId, String userId,String rgtn) throws Throwable
	{
		MoneygramIntegrationController mgCnt =new MoneygramIntegrationController();
		RGUserController usrCntrl = new RGUserController();
		ReceiverController recvCntrl = new ReceiverController();
		
		String logname="MgReceiveAgentIdfromRgtn";
		String mgAgentId="";
		String pkpriApplicable="false";
				
		try
		{
			mgAgentId = mgCnt.getMgReceiveAgentIdfromRgtn(groupId, userId,rgtn);
		}
		catch(Throwable t)
		{	
			Logger.log( "Error in getMgReceiveAgentIdfromRgtn", "MoneygramIntegration.java",logname, t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("getMgReceiveAgentIdfromRgtn for "+rgtn+" & mgAgentId-"+ mgAgentId , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);

		//logic
		HashMap<String,String> propMap = new HashMap<String,String>();
		String pkpriAgent="",pkpriAmount="",pkpriInterval="";
		try
		{
			propMap = mgCnt.getApiPropDetails(groupId,propApiName);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error getApiPropDetails()  ", "MoneygramIntegration.java",logname, t, Logger.CRITICAL,groupId);
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			pkpriAgent 	  		= propMap.get("MONEYGRAM_PKPRI_AGENT") == null ? "" : propMap.get("MONEYGRAM_PKPRI_AGENT").trim();
			
			Logger.log("pkpriAgent -> "+pkpriAgent , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);
		}

		if(pkpriAgent.equals(mgAgentId))
		{
			pkpriApplicable="true";
		}
		
		Logger.log("pkpriApplicable for "+rgtn+" -> "+ pkpriApplicable , "MoneygramIntegration.java", logname, null, Logger.INFO, groupId);

		return pkpriApplicable;
	}
}

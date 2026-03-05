package com.api.remitGuru.component.util;

import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.IMEIntegrationController;


public class IMEIntegration {

	static String propApiName ="IME_INTEGRATIONS";
	
	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	DisbursementPartnerAuthorization disbPartAuth = new DisbursementPartnerAuthorization();	
	
	IMEIntegrationController imeCnt= new IMEIntegrationController();
	
	public HashMap<String, String> parseIMEXMLResponse(String xmlString) 
	{
	        HashMap<String, String> values = new HashMap<>();
	        try {
	            Document xml = convertStringToDocumentUPT(xmlString);
	            if (xml == null) {
	                return values;  // return empty map if parsing fails
	            }

	           NodeList bodyList = xml.getElementsByTagNameNS("*", "Body");
	            if (bodyList.getLength() == 0) {
	                System.err.println("SOAP Body not found in the response");
	                return values;
	            }

	            Node body = bodyList.item(0);
	            traverseNodesUPT(body, "", values);

	        } catch (Exception e) {
	            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
	        }
	        return values;
	}

	public static Document convertStringToDocumentUPT(String xmlString) 
	{
		try {
	            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	            factory.setNamespaceAware(true);
	            factory.setIgnoringElementContentWhitespace(true);
	            DocumentBuilder builder = factory.newDocumentBuilder();
	            InputSource inputSource = new InputSource(new StringReader(xmlString));
	            return builder.parse(inputSource);
	        } catch (Exception e) {
	            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
	            return null;
	        }
	}

	public static void traverseNodesUPT(Node node, String parentKey, HashMap<String, String> values) {
	    if (node.getNodeType() == Node.ELEMENT_NODE) {
	        Element element = (Element) node;
	        String nodeName = element.getLocalName();
	        NodeList children = node.getChildNodes();
	        boolean hasChildren = false;
	        StringBuilder text = new StringBuilder();

	        for (int i = 0; i < children.getLength(); i++) {
	            Node child = children.item(i);
	            if (child.getNodeType() == Node.ELEMENT_NODE) {
	                hasChildren = true;
	                traverseNodesUPT(child, nodeName, values);
	            } else if (child.getNodeType() == Node.TEXT_NODE) {
	                text.append(child.getTextContent().trim());
	            }
	        }

	        if (!hasChildren) {
	            values.put(nodeName.toUpperCase(), text.toString());
	        }
	    }
	}
	
	public HashMap<String,String> imeGetCalculation(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		String apiName				= "IME_GET_CALCULATION";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2); //rgtn
		String recvCountryCode	    = exData.get(3) == null ? "" : exData.get(3); //recvCountry
		String recvCurrencyCode	    = exData.get(4) == null ? "" : exData.get(4); //recvCurrency
		String recvMode	    	    = exData.get(5) == null ? "" : exData.get(5); //recvMode
		String quoteType	    	= exData.get(6) == null ? "" : exData.get(6); //quoteType
		String amount	    	    = exData.get(7) == null ? "" : exData.get(7); //Amount
		
		String res = "";
		String recvCountryName= "", imePaymentType="", imeGuoteCallBy="";
		
		//IME Settings - Payment Type
		if ("DC".equalsIgnoreCase(recvMode))
		{
			imePaymentType="B";
		}
		else if ("MW".equalsIgnoreCase(recvMode))
		{
			imePaymentType="W";
		}
		else if ("CP".equalsIgnoreCase(recvMode))
		{
			imePaymentType="C";
		}
		
		//IME Settings - CountryName
		CountryController countryCnt= new CountryController();
		ArrayList countryDtls = new ArrayList();
		try
		{
			countryDtls = countryCnt.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "getCountryDetails()", "IMEIntegration.java",apiName, t, Logger.CRITICAL, groupId);
		}
		
		if(countryDtls != null && countryDtls.size() > 0)
		{
			String [] temp	= (String [])countryDtls.get(0);
			recvCountryName	= temp[1] == null ? "" :temp[1] ;
		}
		
		//IME Settings - imeGuoteCallBy
		
		if ("SEND".equalsIgnoreCase(quoteType))
		{
			imeGuoteCallBy="C";
		}
		else
		{
			imeGuoteCallBy="P";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			//input			
			String username="", accessCode="",password="",readTimeOut = "", connectionTimeOut = "",payoutAgentId ="",soapAction="";
					
			//output		
			String forexSessionId="",exchangeRate="",serviceCharge="",payoutAmount="";
			String errorCode="",errorDescription="";
			
			try
			{
				propMap = imeCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "IMEIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut")       == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				accessCode 		        = propMap.get("imeAccessCode")     == null ? "" : propMap.get("imeAccessCode");
				username 		        = propMap.get("imeUsername")       == null ? "" : propMap.get("imeUsername");
				password 		        = propMap.get("imePassword")       == null ? "" : propMap.get("imePassword");
				payoutAgentId           = propMap.get("imePayoutAgentId")  == null ? "" : propMap.get("imePayoutAgentId");
				soapAction           	= propMap.get(apiName+"_SoapAction")  == null ? "" : propMap.get(apiName+"_SoapAction");

			}
			else
			{
				Logger.log("IME_GET_CALCULATION   Api  properties not found  for userId  :", "IMEIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(accessCode);     //0
			reqValueList.add(username);       //1
			reqValueList.add(password);       //2
			reqValueList.add(rgtn);           //3
			reqValueList.add(payoutAgentId);  //4
			reqValueList.add(amount);         //5
			reqValueList.add(imePaymentType); //6
			reqValueList.add(recvCountryName);//7
			reqValueList.add(imeGuoteCallBy); //8
					
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "IMEIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "IMEIntegration.java", apiName, null, Logger.CONF,groupId);
			
			// insert integration Experian data  
			ArrayList<String> queryGetCalculationReqData = new ArrayList<String>(); 
		
			queryGetCalculationReqData.add(groupId);            //0			
			queryGetCalculationReqData.add(userId);	            //1
			queryGetCalculationReqData.add(rgtn);               //2
			queryGetCalculationReqData.add(recvMode);           //3
			queryGetCalculationReqData.add(imeGuoteCallBy);     //4
			queryGetCalculationReqData.add(amount);             //5
			queryGetCalculationReqData.add(recvCountryCode);    //6
			queryGetCalculationReqData.add(recvCurrencyCode);   //7
			queryGetCalculationReqData.add(api.getReqMethod()); //8
			queryGetCalculationReqData.add(api.getApiUrl());    //9
			queryGetCalculationReqData.add(api.getRequestBody());//10
			queryGetCalculationReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
						
			int insertResult	= -1;
			
			try
			{
				insertResult = imeCnt.insertIMEGetCalculation(queryGetCalculationReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertIMEGetCalculation()", "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "IMEIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("imeGetCalculation-  stopped : " + api.toString() , "IMEIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if (res != null && !"".equals(res.toString())) 
				{
				    HashMap<String, String> resultHM = new HashMap<>();

				    try 
				    {
				        resultHM = parseIMEXMLResponse(res.toString().trim());

				        Logger.log("Parsed Response : " + resultHM, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);

                        String code          = resultHM.get("CODE") == null ? "" : resultHM.get("CODE").trim();
				        
				        Logger.log("Code : " + code, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);

				        if ("0".equals(code)) 
				        {
                           apiStatus      = "S";
	                       forexSessionId  = resultHM.get("FOREX_SESSION_ID") == null ? "" : resultHM.get("FOREX_SESSION_ID").trim();
                           exchangeRate  = resultHM.get("EXCHANGE_RATE") == null ? "" : resultHM.get("EXCHANGE_RATE").trim();
                           payoutAmount  = resultHM.get("PAYOUTAMT") == null ? "" : resultHM.get("PAYOUTAMT").trim();
                           serviceCharge = resultHM.get("SERVICE_CHARGE") == null ? "" : resultHM.get("SERVICE_CHARGE").trim();
                         } 
				         else 
				         {
                           errorDescription = resultHM.get("MESSAGE") == null ? "" : resultHM.get("MESSAGE").trim();
                           errorCode = code;
                         }

				        respResult.put("status", code);
				        respResult.put("apiStatus", apiStatus);
				        respResult.put("forexSessionId", forexSessionId);
				        respResult.put("exchangeRate", exchangeRate);
				        respResult.put("serviceCharge", serviceCharge);
				        respResult.put("payoutAmount", payoutAmount);
				        respResult.put("errorDescription", errorDescription);
				        respResult.put("errorCode", errorCode);
				    } 
				    catch (Throwable t)
				    {
				        Logger.log(apiName+" Response - Error in read Error Response",
				                    "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				    }

				    Logger.log(apiName+" parsedResponse : " + resultHM,
				               "IMEIntegration.java", apiName, null, Logger.INFO, groupId);
				}

				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryGetCalculationReqData = new ArrayList<String>();
					queryGetCalculationReqData.add(groupId);		//0
					queryGetCalculationReqData.add(userId);   		//1
					queryGetCalculationReqData.add(""+insertResult);//2
					queryGetCalculationReqData.add(res);			//3
					queryGetCalculationReqData.add(apiStatus);		//4
					queryGetCalculationReqData.add(exchangeRate);	//5
					queryGetCalculationReqData.add(payoutAmount);	//6
					queryGetCalculationReqData.add(forexSessionId);	//7
					queryGetCalculationReqData.add(serviceCharge);	//8
					queryGetCalculationReqData.add(errorDescription);//9
					queryGetCalculationReqData.add(errorCode);		//10
					queryGetCalculationReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
					
					try
					{
						updateResult = imeCnt.updateIMEGetCalculation(queryGetCalculationReqData);
					}
					catch(Throwable t)
					{
						Logger.log(apiName+ " Error while calling updateIMEGetCalculation exrateData : " + queryGetCalculationReqData, "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log(apiName+ " update Result :" + updateResult, "IMEIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(apiName+" Integration is stopped due to issues " + api.toString() ,"IMEIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log(apiName+" Integration final Response : " + respResult, "IMEIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> imeCreateTransactionV2(ArrayList <String> exData)
	{
        HashMap<String, String> respResult = new HashMap<String, String>(); 
		String apiName				= "IME_CREATE_TXN_V2";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2); //rgtn
		String recvCountryCode	    = exData.get(3) == null ? "" : exData.get(3); //recvCountryCode
		String recvCurrencyCode	    = exData.get(4) == null ? "" : exData.get(4); //recvCurrencyCode
		String recvMode	    	    = exData.get(5) == null ? "" : exData.get(5); //recvMode
		String forexSessionId	    = exData.get(6) == null ? "" : exData.get(6); //forexSessionId
		String senderName	    	= exData.get(7) == null ? "" : exData.get(7); //senderName
		String senderAdd	    	= exData.get(8) == null ? "" : exData.get(8); //senderAdd
		String senderMobNo	        = exData.get(9) == null ? "" : exData.get(9); //senderMobNo
		String senderCity	    	= exData.get(10) == null ? "" : exData.get(10); //senderCity
		String senderCountry	    = exData.get(11) == null ? "" : exData.get(11); //senderCountry
		String senderIDType	    	= exData.get(12) == null ? "" : exData.get(12); //senderIDType
		String senderIDNo	        = exData.get(13) == null ? "" : exData.get(13); //senderIDNo
		String recvName	            = exData.get(14) == null ? "" : exData.get(14); //recvName
		String recvAdd	    	    = exData.get(15) == null ? "" : exData.get(15); //recvAdd
		String recvMobNo	        = exData.get(16) == null ? "" : exData.get(16); //recvMobNo
		String recvCity	            = exData.get(17) == null ? "" : exData.get(17); //recvCity
		String occupation	        = exData.get(18) == null ? "" : exData.get(18); //occupation
		String sourceOfFund	        = exData.get(19) == null ? "" : exData.get(19); //sourceOfFund
		String relationship	    	= exData.get(20) == null ? "" : exData.get(20); //relationship
		String purpose	            = exData.get(21) == null ? "" : exData.get(21); //purpose
		String collectAmt	        = exData.get(22) == null ? "" : exData.get(22); //collectAmt
		String payoutAmt	    	= exData.get(23) == null ? "" : exData.get(23); //payoutAmt
		String bankId	            = exData.get(24) == null ? "" : exData.get(24); //bankId
		String bankName	    	    = exData.get(25) == null ? "" : exData.get(25); //bankName
		String bankBranch	        = exData.get(26) == null ? "" : exData.get(26); //bankBranch
		String bankAccNo	        = exData.get(27) == null ? "" : exData.get(27); //bankAccNo
		String recvCountryName      = exData.get(28) == null ? "" : exData.get(28); //recvCountryName
		String transactionDate	    = exData.get(29) == null ? "" : exData.get(29); //txnDate
		
        String imePaymentType="",res= "", status="";
         
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String formattedDate = LocalDateTime.now().format(outputFormatter);
        
		//IME Settings - Payment Type
		if ("DC".equalsIgnoreCase(recvMode))
		{
			imePaymentType="B";
		}
		else if ("MW".equalsIgnoreCase(recvMode))
		{
			imePaymentType="W";
		}
		else if ("CP".equalsIgnoreCase(recvMode))
		{
			imePaymentType="C";
		}
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			//input
			String readTimeOut = "", connectionTimeOut = "",errorCode="",soapAction="";
			String errorDescription="",quoteType="", username="",accessCode="",password="",remitterID="";
			
			//output 
			String imeRefNo="", code="";
			
			try
			{
				propMap = imeCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "IMEIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut")       == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				accessCode 		        = propMap.get("imeAccessCode")     == null ? "" : propMap.get("imeAccessCode");
				username 		        = propMap.get("imeUsername")       == null ? "" : propMap.get("imeUsername");
				password 		        = propMap.get("imePassword")       == null ? "" : propMap.get("imePassword");
				quoteType               = propMap.get("imeQuoteType")      == null ? "" : propMap.get("imeQuoteType");
				remitterID              = propMap.get("imeRemitterID")     == null ? "" : propMap.get("imeRemitterID");
				senderIDType              = propMap.get("imeSenderIDType")     == null ? "" : propMap.get("imeSenderIDType");
				soapAction           	= propMap.get(apiName+"_SoapAction")  == null ? "" : propMap.get(apiName+"_SoapAction");
			}
			else
			{
				Logger.log("IME_CREATE_TXN_V2   Api  properties not found  for userId  :", "IMEIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);		
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(accessCode);     //0
			reqValueList.add(username);       //1
			reqValueList.add(password);       //2
			reqValueList.add(rgtn);           //3
			reqValueList.add(forexSessionId); //4
			reqValueList.add(remitterID);     //5
			reqValueList.add(senderName);     //6
			reqValueList.add(senderAdd);      //7
			reqValueList.add(senderMobNo);    //8
			reqValueList.add(senderCity);     //9
			reqValueList.add(senderCountry);  //10
			reqValueList.add(senderIDType);   //11
			reqValueList.add(senderIDNo);     //12
			reqValueList.add(recvName);       //13
			reqValueList.add(recvAdd);        //14
			reqValueList.add(recvMobNo);      //15
			reqValueList.add(recvCity);       //16
			reqValueList.add(recvCountryName); //17
			reqValueList.add(occupation);     //18
			reqValueList.add(sourceOfFund);   //19
			reqValueList.add(relationship);   //20
			reqValueList.add(purpose);        //21
			reqValueList.add(collectAmt);     //22
			reqValueList.add(payoutAmt);      //23
			reqValueList.add(imePaymentType); //24
			reqValueList.add(bankId);         //25
			reqValueList.add(bankName);       //26
			reqValueList.add(bankBranch);     //27
			reqValueList.add(bankAccNo);      //28
			reqValueList.add(formattedDate);        //29
			reqValueList.add(quoteType);      //30
			
					
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "IMEIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "IMEIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryCreateTxnReqData = new ArrayList<String>(); 
			
			queryCreateTxnReqData.add(groupId);          //0			
			queryCreateTxnReqData.add(userId);           //1
			queryCreateTxnReqData.add(rgtn);             //2
			queryCreateTxnReqData.add(recvCountryCode);  //3
			queryCreateTxnReqData.add(recvCurrencyCode); //4
			queryCreateTxnReqData.add(imePaymentType);   //5
			queryCreateTxnReqData.add(forexSessionId);   //6
			queryCreateTxnReqData.add(collectAmt);        //7
			queryCreateTxnReqData.add(api.getReqMethod());//8
			queryCreateTxnReqData.add(api.getApiUrl());   //9
			queryCreateTxnReqData.add(api.getRequestBody());//10
			queryCreateTxnReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//11
						
			int insertResult	= -1;
			
			try
			{
				insertResult = imeCnt.insertIMECreateTxnV2(queryCreateTxnReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertIMECreateTxnV2()", "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "IMEIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("imeCeateTransactionV2-  stopped : " + api.toString() , "IMEIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(res != null && !"".equals(res.toString()))
				{
				    HashMap<String, String> resultHM = new HashMap<>();

				    try {
				        resultHM = parseIMEXMLResponse(res.toString().trim());

				        Logger.log("Parsed Response : " + resultHM, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);

                        code          = resultHM.get("CODE") == null ? "" : resultHM.get("CODE").trim();
                        imeRefNo      = resultHM.get("REFNO") == null ? "" : resultHM.get("REFNO").trim();
				        
				        Logger.log("Code : " + code, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);

				        if ("0".equals(code)) 
				        {
				            apiStatus = "S";
				        }
				        else
				        {
				        	 errorDescription = resultHM.get("MESSAGE") == null ? "" : resultHM.get("MESSAGE").trim();
				        	 errorCode = code;
				        }

				        respResult.put("status", code);
				        respResult.put("apiStatus", apiStatus);
				        respResult.put("ReferenceNo", imeRefNo);
				        respResult.put("ErrorDescription", errorDescription);
				        respResult.put("errorCode", errorCode);
				    } 
				    catch (Throwable t)
				    {
				        Logger.log("IME_CREATE_TXN_V2 Response - Error in read Error Response",
				                    "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				    }

				    Logger.log("IME_CREATE_TXN_V2 parsedResponse : " + resultHM, 
				               "IMEIntegration.java", apiName, null, Logger.INFO, groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryCreateTxnReqData = new ArrayList<String>();
					queryCreateTxnReqData.add(groupId);		    //0
					queryCreateTxnReqData.add(userId);   		//1
					queryCreateTxnReqData.add(""+insertResult);//2
					queryCreateTxnReqData.add(res);			    //3
					queryCreateTxnReqData.add(apiStatus);		//4
					queryCreateTxnReqData.add(imeRefNo);	    //5
					queryCreateTxnReqData.add(errorDescription);//6
					queryCreateTxnReqData.add(errorCode);		//7
					queryCreateTxnReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = imeCnt.updateIMECreateTxnV2(queryCreateTxnReqData);
					}
					catch(Throwable t)
					{
						Logger.log("IME_CREATE_TXN_V2- Error while calling updateIMECreateTxnV2 exrateData : " + queryCreateTxnReqData, "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "IMEIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("IME_CREATE_TXN_V2 Integration is stopped due to issues " + api.toString() ,"IMEIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("IME_CREATE_TXN_V2 Integration final Response : " + respResult, "IMEIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> imeGetTransactionStatus(ArrayList <String> exData)
	{
        HashMap<String, String> respResult = new HashMap<String, String>(); 
        
		String apiName				= "IME_GET_TXN_STATUS";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		            = exData.get(2) == null ? "" : exData.get(2); //rgtn
		String imeRefNo	            = exData.get(3) == null ? "" : exData.get(3); //imeRefNo
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			//input			
			String username="", accessCode="",password="",readTimeOut = "", connectionTimeOut = "",agentRefId="",soapAction="";
					
			//output		
			String errorCode="",errorDescription="", code="",imeStatus="",imeReferenceNo="";
			
			try
			{
				propMap = imeCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "IMEIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut")       == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				accessCode 		        = propMap.get("imeAccessCode")     == null ? "" : propMap.get("imeAccessCode");
				username 		        = propMap.get("imeUsername")       == null ? "" : propMap.get("imeUsername");
				password 		        = propMap.get("imePassword")       == null ? "" : propMap.get("imePassword");
				soapAction           	= propMap.get(apiName+"_SoapAction")  == null ? "" : propMap.get(apiName+"_SoapAction");

			}
			else
			{
				Logger.log("IME_GET_TXN_STATUS   Api  properties not found  for userId  :", "IMEIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "text/xml");
			reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("SOAPAction", soapAction);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			if(null != imeRefNo && !"".equals(imeRefNo))
			{
				agentRefId = "";
			}
			else
			{
				agentRefId = rgtn;
			}
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(accessCode);   //0
			reqValueList.add(username);     //1
			reqValueList.add(password);     //2
			reqValueList.add(imeRefNo);    	//3
			reqValueList.add(agentRefId);   //4
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "IMEIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "IMEIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryGetTxnStatusReqData = new ArrayList<String>(); 
			
			queryGetTxnStatusReqData.add(groupId);//0			
			queryGetTxnStatusReqData.add(userId);	//1
			queryGetTxnStatusReqData.add(rgtn);    //2
			queryGetTxnStatusReqData.add(imeRefNo);//3
			queryGetTxnStatusReqData.add(api.getReqMethod());//4
			queryGetTxnStatusReqData.add(api.getApiUrl());//5
			queryGetTxnStatusReqData.add(api.getRequestBody());//6
			queryGetTxnStatusReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
						
			int insertResult	= -1;
			
			try
			{
				insertResult = imeCnt.insertIMEGetTxnStatus(queryGetTxnStatusReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertIMEGetTxnStatus()", "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "IMEIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("imeGetTransactionStatus-  stopped : " + api.toString() , "IMEIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(res != null && !"".equals(res.toString()))
				{
				    HashMap<String, String> resultHM = new HashMap<>();

				    try {
				        resultHM = parseIMEXMLResponse(res.toString().trim());

				        Logger.log("Parsed Response : " + resultHM, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);

                        code                = resultHM.get("CODE") == null ? "" : resultHM.get("CODE").trim();
                        imeStatus           = resultHM.get("STATUS") == null ? "" : resultHM.get("STATUS").trim();
                        imeReferenceNo      = resultHM.get("REFNO") == null ? "" : resultHM.get("REFNO").trim();
                        
				        Logger.log("Code : " + code, "IMEIntegration.java", apiName, null, Logger.INFO, groupId);

				        if ("0".equals(code)) 
				        {
				            apiStatus = "S";
				        }
				        else
				        {
				        	 errorDescription = resultHM.get("MESSAGE") == null ? "" : resultHM.get("MESSAGE").trim();
				        	 errorCode = code;
				        }

				        respResult.put("responseCode", code);
				        respResult.put("apiStatus", apiStatus);
				        respResult.put("imeStatus", imeStatus);
				        respResult.put("imeReferenceNo", imeReferenceNo);
				        respResult.put("ErrorDescription", errorDescription);
				        respResult.put("errorCode", errorCode);
				    } 
				    catch (Throwable t)
				    {
				        Logger.log("IME_GET_TXN_STATUS Response - Error in read Error Response","IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				    }

				    Logger.log("IME_GET_TXN_STATUS parsedResponse : " + resultHM,"IMEIntegration.java", apiName, null, Logger.INFO, groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryGetTxnStatusReqData = new ArrayList<String>();
					queryGetTxnStatusReqData.add(groupId);		   //0
					queryGetTxnStatusReqData.add(userId);   	   //1
					queryGetTxnStatusReqData.add(""+insertResult); //2
					queryGetTxnStatusReqData.add(res);			   //3
					queryGetTxnStatusReqData.add(apiStatus);	   //4
					queryGetTxnStatusReqData.add(imeStatus);       //5
					queryGetTxnStatusReqData.add(errorDescription);//6
					queryGetTxnStatusReqData.add(errorCode);		//7
					queryGetTxnStatusReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = imeCnt.updateIMEGetTxnStatus(queryGetTxnStatusReqData);
					}
					catch(Throwable t)
					{
						Logger.log("IME_GET_TXN_STATUS- Error while calling updateIMEGetTxnStatus exrateData : " + queryGetTxnStatusReqData, "IMEIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "IMEIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("IME_GET_TXN_STATUS Integration is stopped due to issues " + api.toString() ,"IMEIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("IME_GET_TXN_STATUS Integration final Response : " + respResult, "IMEIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

}
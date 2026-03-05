package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.SwiftXIntegrationController;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;




public class SwiftXIntegration {

	static String propApiName ="SWIFTX_INTEGRATION";
	
	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);
	SwiftXIntegrationController swfCnt = new SwiftXIntegrationController();

	//SWIFTX_CREATE_QUOTE
	public HashMap<String, String> SwiftXCreateQuote(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "SWIFTX_CREATE_QUOTE";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvNickName  		= exData.get(2) == null ? "" : exData.get(2);
		String sendCountryCode		= exData.get(3) == null ? "" : exData.get(3);
		String sendCurrencyCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCountryCode		= exData.get(5) == null ? "" : exData.get(5);
		String recvCurrencyCode		= exData.get(6) == null ? "" : exData.get(6);
		String recvMode		        = exData.get(7) == null ? "" : exData.get(7);
		String rgtn		            = exData.get(8) == null ? "" : exData.get(8);
		
		String res 					= "";
		String recvIsoCountryCode	= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		//get three letter code 
		ArrayList countryInfo = new ArrayList();
		CountryController countryCntrl = new CountryController();
		
		try
		{
			countryInfo = countryCntrl.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "API_User.java", "UserEP", t, Logger.CRITICAL, groupId);
		}
		
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp	= (String [])countryInfo.get(0);			 
			recvIsoCountryCode	= temp[2] == null ? "" : temp[2];
		}
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="",authToken="";
			String quoteId="", rate="", expires="";
			
			try
			{
				propMap = swfCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				//authToken				= propMap.get("authToken") == null ? "" : propMap.get("authToken");
			}
			else
			{
				Logger.log("SwiftXCreateQuote   Api  properties not found  for userId  :", "SwiftXIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = SwiftXJwtToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "SwiftXIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvIsoCountryCode);	//0
			reqValueList.add(sendCurrencyCode);	 //1
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvNickName);//2
			exrateData.add(sendCountryCode);//3
			exrateData.add(sendCurrencyCode);//4
			exrateData.add(recvCountryCode);//5
		    exrateData.add(recvCurrencyCode);//6
		    exrateData.add(recvMode);//7
		    exrateData.add(rgtn);//8
			exrateData.add(api.getRequestBody());//9
			exrateData.add(status);	//10
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11
			exrateData.add(api.getReqMethod());//12
			exrateData.add(api.getApiUrl());//13
						
			int insertResult	= -1;
			
			try
			{
				insertResult = swfCnt.insertSwiftXCreateQuote(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertSwiftXCreateQuote()", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "SwiftXIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "SwiftXIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("SwiftXCreateQuote-  stopped : " + api.toString() , "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					quoteId 	= resultHM.get("id") == null ? "" : resultHM.get("id"); 
					rate		= resultHM.get("rate") == null ? "" : resultHM.get("rate");
					expires 	= resultHM.get("expires") == null ? "" : resultHM.get("expires");
				
					if (!"".equalsIgnoreCase(quoteId))
					{
						status="S";
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("quoteId", quoteId);
					respResult.put("rate", rate);
					respResult.put("expires", expires);
				}
				else
				{
					Logger.log("SwiftXCreateQuote API Response Blank: " + res, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//cqId
					exrateData.add(res);				//3
					exrateData.add(status);				//4
					exrateData.add(quoteId);			//5
					exrateData.add(rate);				//6
					exrateData.add(expires);			//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = swfCnt.updateSwiftXCreateQuote(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateSwiftXCreateQuote- Error while calling updateSwiftXCreateQuote exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("SwiftXCreateQuote Integration is stopped due to issues " + api.toString() ,"SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("SwiftXCreateQuote Integration final feeResponse : " + respResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	//SWIFTX_PAYMENT
	public HashMap<String, String> SwiftXPayment(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName                    = "SWIFTX_PAYMENT";
		String status                     = "F";
		String groupId                    = exData.get(0)  == null ? "" : exData.get(0);
		String userId                     = exData.get(1)  == null ? "" : exData.get(1);
		String recvNickName               = exData.get(2)  == null ? "" : exData.get(2);
		String sendCountryCode            = exData.get(3)  == null ? "" : exData.get(3);
		String sendCurrencyCode           = exData.get(4)  == null ? "" : exData.get(4);
		String recvCountryCode            = exData.get(5)  == null ? "" : exData.get(5);
		String recvCurrencyCode           = exData.get(6)  == null ? "" : exData.get(6);
		String recvMode                   = exData.get(7)  == null ? "" : exData.get(7);
		String rgtn                       = exData.get(8)  == null ? "" : exData.get(8);
		String quoteId                    = exData.get(9)  == null ? "" : exData.get(9);
		String amount                     = exData.get(10) == null ? "" : exData.get(10);
		String bankBranchCode             = exData.get(11) == null ? "" : exData.get(11);
		String bankBranchName             = exData.get(12) == null ? "" : exData.get(12);
		String bankName                   = exData.get(13) == null ? "" : exData.get(13);
		String beneficiaryAccountNumber   = exData.get(14) == null ? "" : exData.get(14);
		String beneficiaryAccountType     = exData.get(15) == null ? "" : exData.get(15);
		String beneficiaryEmail           = exData.get(16) == null ? "" : exData.get(16);
		String beneficiaryMobile          = exData.get(17) == null ? "" : exData.get(17);
		String beneficiaryName            = exData.get(18) == null ? "" : exData.get(18);
		String remarks                    = exData.get(19) == null ? "" : exData.get(19);
		String senderAddress              = exData.get(20) == null ? "" : exData.get(20);
		String senderCity                 = exData.get(21) == null ? "" : exData.get(21);
		String senderCountry              = exData.get(22) == null ? "" : exData.get(22);
		String senderIdentityDoc          = exData.get(23) == null ? "" : exData.get(23);
		String senderMobile               = exData.get(24) == null ? "" : exData.get(24);
		String senderName                 = exData.get(25) == null ? "" : exData.get(25);
		String senderRelation             = exData.get(26) == null ? "" : exData.get(26);
		String beneficiaryCity            = exData.get(27) == null ? "" : exData.get(27);
		String beneficiaryAddress         = exData.get(28) == null ? "" : exData.get(28);
		String senderBirthDate            = exData.get(29) == null ? "" : exData.get(29);
		String senderIdentityDocType      = exData.get(30) == null ? "" : exData.get(30);
		String senderIdentityDocExpiry    = exData.get(31) == null ? "" : exData.get(31);
		String senderIdentityDocCountry   = exData.get(32) == null ? "" : exData.get(32);
		

		String res 					= "";
		String recvIsoCountryCode	= "",sendIsoCountryCode	= "";
		String procBranchCode = "" ,procBranchName ="",procBankName = "" ,procBankCode="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		//get three letter code 
		ArrayList countryInfo = new ArrayList();
		CountryController countryCntrl = new CountryController();
		
		try
		{
			countryInfo = countryCntrl.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "API_User.java", "UserEP", t, Logger.CRITICAL, groupId);
		}
		
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp	= (String [])countryInfo.get(0);			 
			recvIsoCountryCode	= temp[2] == null ? "" : temp[2];
		}
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="",authToken="";
			String swiftxRefNo="", swiftxStatus="",msg="",partnerBankCountryList="";
			
			try
			{
				propMap = swfCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				//authToken				= propMap.get("authToken") == null ? "" : propMap.get("authToken");
				senderIdentityDocType	= propMap.get("SenderDocType") == null ? "idcard" : propMap.get("SenderDocType");
				partnerBankCountryList	= propMap.get("PartnerBankCountryList") == null ? "" : propMap.get("PartnerBankCountryList");

			}
			else
			{
				Logger.log("SwiftXPayment   Api  properties not found  for userId  :", "SwiftXIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = SwiftXJwtToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "SwiftXIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//get Partner Specific Bank 
			if(partnerBankCountryList.indexOf(","+recvCountryCode+",") > -1)
			{
				ArrayList bankBranchResponse=new ArrayList();
				ArrayList bankBranchRequest=new ArrayList();
				com.api.remitGuru.web.controller.BankController bnkCnt = new com.api.remitGuru.web.controller.BankController();
				
				bankBranchRequest.add(groupId);
				bankBranchRequest.add(recvCountryCode);
				bankBranchRequest.add(bankBranchCode); //recvMicrCode
				bankBranchRequest.add(bankName); //bankName
				bankBranchRequest.add("SWIFTX"); //procPartner
				
				try
				{
					bankBranchResponse = bnkCnt.getProcPartnerBankBranchDtls(bankBranchRequest);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getProcPartnerBankBranchDtls()  ", "SwiftXIntegration.java","SwiftXIntegration", t, Logger.CRITICAL, groupId);
				}
				
				if(null != bankBranchResponse && bankBranchResponse.size() > 0)
				{
					String temp1[] = (String[])bankBranchResponse.get(0);
					
					procBankCode		= temp1[0] == null ? "" : temp1[0];
					bankName			= temp1[1] == null ? "" : temp1[1];
					bankBranchName 		= temp1[2] == null ? "" : temp1[2];
					bankBranchCode 	    = temp1[3] == null ? "" : temp1[3];
				}
				else
				{
					Logger.log("getProcPartnerBankBranchDtls  blank for the :"+rgtn+", helloPaisaBankRoute"+procBranchCode, "SwiftXIntegration.java", "SwiftXIntegration", null, Logger.INFO, groupId);
				}
		  	}
			
			if (senderAddress.length()>70)
			{
				senderAddress=(senderAddress.substring(0,70)).trim();
			}
			else
			{
				senderAddress = senderAddress.trim();
			}

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(amount);                        // 0
			reqValueList.add(bankBranchCode);                // 1
			reqValueList.add(bankBranchName);                // 2
			reqValueList.add(bankName);                      // 3
			reqValueList.add(beneficiaryAccountNumber);      // 4
			reqValueList.add(beneficiaryAccountType);        // 5
			reqValueList.add(beneficiaryEmail);              // 6
			reqValueList.add(beneficiaryMobile);             // 7
			reqValueList.add(beneficiaryName);               // 8
			reqValueList.add(beneficiaryCity);               // 9
			reqValueList.add(beneficiaryAddress);            // 10
			reqValueList.add(recvIsoCountryCode);			 // 11
			reqValueList.add(sendCurrencyCode);	             // 12
			reqValueList.add(quoteId);                       // 13
			reqValueList.add(remarks);                       // 14
			reqValueList.add(senderAddress);                 // 15
			reqValueList.add(senderCity);                    // 16
			reqValueList.add(senderCountry);                 // 17
			reqValueList.add(senderIdentityDoc);             // 18
			reqValueList.add(senderIdentityDocType);         // 19
			reqValueList.add(senderIdentityDocCountry);      // 20
			reqValueList.add(senderIdentityDocExpiry);       // 21
			reqValueList.add("+"+senderMobile.replaceAll("-", ""));// 22
			reqValueList.add(senderName);                    // 23
			reqValueList.add(senderRelation);                // 24
			reqValueList.add(senderBirthDate);               // 25
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data   
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvNickName);//2
			exrateData.add(sendCountryCode);//3
			exrateData.add(sendCurrencyCode);//4
			exrateData.add(recvCountryCode);//5
		    exrateData.add(recvCurrencyCode);//6
		    exrateData.add(recvMode);//7
		    exrateData.add(rgtn);//8
		    exrateData.add(quoteId);//9
			exrateData.add(api.getRequestBody());//10
			exrateData.add(status);	//11
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //12
			exrateData.add(api.getReqMethod());//13
			exrateData.add(api.getApiUrl());//14
						
			int insertResult	= -1;
			
			try
			{
				insertResult = swfCnt.insertSwiftXPayment(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertSwiftXPayment()", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "SwiftXIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "SwiftXIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("SwiftXPayment-  stopped : " + api.toString() , "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					swiftxRefNo 	= resultHM.get("id") == null ? "" : resultHM.get("id");
					swiftxStatus	= resultHM.get("status") == null ? "" : resultHM.get("status");
					msg	            = resultHM.get("msg") == null ? "" : resultHM.get("msg");
					
				
					if (!"".equalsIgnoreCase(swiftxRefNo))
					{
						status="S";
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("swiftxRefNo", swiftxRefNo);
					respResult.put("swiftxStatus", swiftxStatus);
					respResult.put("msg", msg);
					
				}
				else
				{
					Logger.log("SwiftXPayment API Response Blank: " + res, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//spId
					exrateData.add(res);				//3
					exrateData.add(status);				//4
					exrateData.add(swiftxRefNo);		//5
					exrateData.add(swiftxStatus);		//6
					exrateData.add(msg);		       //7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = swfCnt.updateSwiftXPayment(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateSwiftXPayment- Error while calling updateSwiftXPayment exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("SwiftXPayment Integration is stopped due to issues " + api.toString() ,"SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("SwiftXPayment Integration final feeResponse : " + respResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//paymentStatus
	public HashMap<String,String> SwiftXPaymentStatus(ArrayList <String> exData)
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "SWIFTX_PAYMENT_STATUS";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvCountryCode		= exData.get(2) == null ? "" : exData.get(2);
		String rgtn		            = exData.get(3) == null ? "" : exData.get(3);
		String swiftxRefNo		    = exData.get(4) == null ? "" : exData.get(4); 
		
		String res 					= "";
		String recvIsoCountryCode	= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		//get three letter code 
		ArrayList countryInfo = new ArrayList();
		CountryController countryCntrl = new CountryController();
		
		try
		{
			countryInfo = countryCntrl.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "API_User.java", "UserEP", t, Logger.CRITICAL, groupId);
		}
		
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp	= (String [])countryInfo.get(0);			 
			recvIsoCountryCode	= temp[2] == null ? "" : temp[2];
		}
	
		if("Y".equals(api.getIntgCallFlag()) && !"".equalsIgnoreCase(recvIsoCountryCode))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="",authToken="";
			String quoteId="", rate="", expires="";
			String responseId = "", timestamp = "", response = "", message = "",id="",order="";
			String country = "", currency = "", quote = "", amount = "", beneficiaryName = "", accountNumber = "", mobile = "", email = "", accountType = "", bankName = "", branchName = "", branchCode = "", remarks = "";
			
			String swiftxStatus="";
			try
			{
				propMap = swfCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				//authToken				= propMap.get("authToken") == null ? "" : propMap.get("authToken");
			}
			else
			{
				Logger.log("SwiftXPaymentStatus   Api  properties not found  for userId  :", "SwiftXIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = SwiftXJwtToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "SwiftXIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(swiftxRefNo);	//0
			reqValueList.add(recvIsoCountryCode); //1
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvCountryCode);//2
		    exrateData.add(rgtn);//3
		    exrateData.add(swiftxRefNo);//4
			exrateData.add(api.getRequestBody());//5
			exrateData.add(status);	//6
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			exrateData.add(api.getReqMethod());//8
			exrateData.add(api.getApiUrl());//9
						
			int insertResult	= -1;
			
			try
			{
				insertResult = swfCnt.insertSwiftXPaymentStatus(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertSwiftXPaymentStatus()", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "SwiftXIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "SwiftXIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("SwiftXPaymentStatus-  stopped : " + api.toString() , "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
							
						Logger.log("Parsed Response : " + resultHM , "SwiftXPaymentStatus.java", apiName, null, Logger.INFO,groupId);							
							
						id 			=  resultHM.get("id") == null ? "" : resultHM.get("id").trim();
						response 	=  resultHM.get("response") == null ? "" : resultHM.get("response") ;
							
						Logger.log("Parsed Response  : " + id , "SwiftXPaymentStatus.java", apiName, null, Logger.INFO,groupId);	
							
						if (swiftxRefNo.equalsIgnoreCase(id))
						{
							status="S";
							
							try 
							{
								ArrayList cardReq = new ArrayList();
								HashMap<String,String> resultHMCard = new HashMap<>();	
								
								cardReq.add(response);
										
								try
								{
									resultHMCard = trjsonp.readJSONRequestData(cardReq);	
								}
								catch(Throwable t)
								{	
									Logger.log( "Error in readJSONRequestData ", "SwiftXPaymentStatus.java",apiName, t, Logger.CRITICAL,groupId);
								}
										
								if (null != resultHMCard && resultHMCard.size()>0) 
								{
									swiftxStatus =  resultHMCard.get("status") == null ? "" : resultHMCard.get("status") ;
								}
								
								Logger.log("Parsed Response (id) : " +","+order+","+response , "SwiftXPaymentStatus.java",apiName, null, Logger.INFO,groupId);	
							}
							catch (Throwable t) 
							{
								Logger.log("Error while calling parseResponse card", "SwiftXPaymentStatus.java", apiName, t, Logger.CRITICAL, groupId);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("SwiftXPaymentStatus Response- Error in read Error Response", "SwiftXPaymentStatus.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("SwiftXPaymentStatus parsedResponse : " + resultHM , "SwiftXPaymentStatus.java", apiName, null, Logger.INFO,groupId);	
					    
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("swiftxStatus", swiftxStatus);
				}
				else
				{
					Logger.log("SwiftXPaymentStatus API Response Blank: " + res, "SwiftXPaymentStatus.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(rgtn);				//2
					exrateData.add(swiftxRefNo);		//3
					exrateData.add(res);				//4
					exrateData.add(status);				//5
					exrateData.add(swiftxStatus);		//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = swfCnt.updateSwiftXPaymentStatus(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateSwiftXPaymentStatus- Error while calling updateSwiftXPaymentStatus exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("SwiftXPaymentStatus Integration is stopped due to issues " + api.toString() ,"SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("SwiftXPaymentStatus Integration final feeResponse : " + respResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String, String> SwiftXCreateQuoteV2(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "SWIFTX_CREATE_QUOTE_V2";
		String status 				= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String recvNickName  		= exData.get(2) == null ? "" : exData.get(2);
		String sendCountryCode		= exData.get(3) == null ? "" : exData.get(3);
		String sendCurrencyCode		= exData.get(4) == null ? "" : exData.get(4);
		String recvCountryCode		= exData.get(5) == null ? "" : exData.get(5);
		String recvCurrencyCode		= exData.get(6) == null ? "" : exData.get(6);
		String recvMode		        = exData.get(7) == null ? "" : exData.get(7);
		String rgtn		            = exData.get(8) == null ? "" : exData.get(8);
		String recvAccountNumber    = exData.get(9) == null ? "" : exData.get(9);
		String amount	            = exData.get(10) == null ? "" : exData.get(10);
		String recvBankBranchCode   = exData.get(11) == null ? "" : exData.get(11);
		String recvBankName			= exData.get(12) == null ? "" : exData.get(12);
		
		String res 					= "";
		String recvIsoCountryCode	= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		//get three letter code 
		ArrayList countryInfo = new ArrayList();
		CountryController countryCntrl = new CountryController();
		
		try
		{
			countryInfo = countryCntrl.getCountryDetails(recvCountryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "API_User.java", "UserEP", t, Logger.CRITICAL, groupId);
		}
		
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp	= (String [])countryInfo.get(0);			 
			recvIsoCountryCode	= temp[2] == null ? "" : temp[2];
		}
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="";
			String quoteId="", rate="", expires="",partnerBankCountryList="";
			
			try
			{
				propMap = swfCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				//authToken				= propMap.get("authToken") == null ? "" : propMap.get("authToken");
				partnerBankCountryList	= propMap.get("PartnerBankCountryList") == null ? "" : propMap.get("PartnerBankCountryList");
			}
			else
			{
				Logger.log("SwiftXCreateQuote   Api  properties not found  for userId  :", "SwiftXIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = SwiftXJwtToken(groupId);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "SwiftXIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//get Partner Specific Bank 
			if(partnerBankCountryList.indexOf(","+recvCountryCode+",") > -1)
			{
				ArrayList bankBranchResponse=new ArrayList();
				ArrayList bankBranchRequest=new ArrayList();
				com.api.remitGuru.web.controller.BankController bnkCnt = new com.api.remitGuru.web.controller.BankController();
				
				bankBranchRequest.add(groupId);
				bankBranchRequest.add(recvCountryCode);
				bankBranchRequest.add(recvBankBranchCode); //recvMicrCode
				bankBranchRequest.add(recvBankName); //bankName
				bankBranchRequest.add("SWIFTX"); //procPartner
				
				try
				{
					bankBranchResponse = bnkCnt.getProcPartnerBankBranchDtls(bankBranchRequest);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getProcPartnerBankBranchDtls()  ", "SwiftXIntegration.java",apiName, t, Logger.CRITICAL, groupId);
				}
				
				if(null != bankBranchResponse && bankBranchResponse.size() > 0)
				{
					String temp1[] = (String[])bankBranchResponse.get(0);
					recvBankBranchCode  = temp1[3] == null ? "" : temp1[3];
				}
				else
				{
					Logger.log("getProcPartnerBankBranchDtls  blank for the :"+userId+"-"+recvNickName, "SwiftXIntegration.java", apiName, null, Logger.INFO, groupId);
				}
		  	}

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvIsoCountryCode);	//0
			reqValueList.add(sendCurrencyCode);	 	//1
			reqValueList.add(amount);	 			//2
			reqValueList.add(recvAccountNumber);	 //3
			reqValueList.add(recvBankBranchCode);	 //4
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "SwiftXIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(recvNickName);//2
			exrateData.add(sendCountryCode);//3
			exrateData.add(sendCurrencyCode);//4
			exrateData.add(recvCountryCode);//5
		    exrateData.add(recvCurrencyCode);//6
		    exrateData.add(recvMode);//7
		    exrateData.add(rgtn);//8
			exrateData.add(api.getRequestBody());//9
			exrateData.add(status);	//10
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11
			exrateData.add(api.getReqMethod());//12
			exrateData.add(api.getApiUrl());//13
						
			int insertResult	= -1;
			
			try
			{
				insertResult = swfCnt.insertSwiftXCreateQuote(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertSwiftXCreateQuote()", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "SwiftXIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "SwiftXIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("SwiftXCreateQuote-  stopped : " + api.toString() , "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);
					
					try
					{
						resultHM = trjsonp.readJSONRequestData(reqData);	// parse json into hashmap
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"Error in calling json parser", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					quoteId 	= resultHM.get("id") == null ? "" : resultHM.get("id"); 
					rate		= resultHM.get("rate") == null ? "" : resultHM.get("rate");
					expires 	= resultHM.get("expires") == null ? "" : resultHM.get("expires");
				
					if (!"".equalsIgnoreCase(quoteId))
					{
						status="S";
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("quoteId", quoteId);
					respResult.put("rate", rate);
					respResult.put("expires", expires);
				}
				else
				{
					Logger.log("SwiftXCreateQuote API Response Blank: " + res, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//cqId
					exrateData.add(res);				//3
					exrateData.add(status);				//4
					exrateData.add(quoteId);			//5
					exrateData.add(rate);				//6
					exrateData.add(expires);			//7
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = swfCnt.updateSwiftXCreateQuote(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateSwiftXCreateQuote- Error while calling updateSwiftXCreateQuote exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("SwiftXCreateQuote Integration is stopped due to issues " + api.toString() ,"SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("SwiftXCreateQuote Integration final feeResponse : " + respResult, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public String SwiftXJwtToken(String groupId) 
	{
		String apiName				= "SWIFTX_TOKEN";
		String token 				= "";
		
		HashMap<String,String> propMap = new HashMap<String,String>();
		String secret="",issuer="",audience="",accessKey="",sessionExp="";
		
		try
		{
			propMap = swfCnt.getApiPropDetails(groupId,propApiName);
		}
		catch(Throwable t)
		{	
			Logger.log( apiName+ " Error in getApiPropDetails() ", "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			issuer 		= propMap.get("issuer") == null ? "https://api.swiftxapptest.net" : propMap.get("issuer");
			audience	= propMap.get("audience") == null ? "https://api.swiftxapptest.net" : propMap.get("audience");
			accessKey	= propMap.get("accessKey") == null ? "beyon-test-Qs9zej0QElDnvC7F" : propMap.get("accessKey");
			secret		= propMap.get("secret") == null ? "rXWvnAog2bUw1Dz54srsDmnV8aAV9-It" : propMap.get("secret");
			sessionExp	= propMap.get("sessionExp") == null ? "10" : propMap.get("sessionExp");
		}
		else
		{
			Logger.log(apiName+" Api  properties not found  for userId  :", "SwiftXIntegration.java", apiName, null, Logger.DEBUG, groupId);
		}
		
        // ==== Claims ====
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", accessKey);
        claims.put("aud", audience);
        claims.put("iss", issuer);

        // ==== Build Token ====
        String appToken = Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setHeaderParam("alg", "HS256")
                .setHeaderParam("kid", accessKey)
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + Integer.parseInt("" + sessionExp) * 1000 * 60))
                .signWith(SignatureAlgorithm.HS256,secret.getBytes())
                .compact();
	
		Logger.log(apiName+":" + appToken, "SwiftXIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return appToken;
	}
}

package com.api.remitGuru.component.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.BeneValidationIntegrationController;

public class BeneValidationIntegration {
	
static String propApiName ="BENEVALIDATION_INTEGRATIONS";

DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
LocalDateTime now = LocalDateTime.now();
String requestDate =dtf.format(now);
BeneValidationIntegrationController mgCnt =new BeneValidationIntegrationController();
	
//NameMatchWithPercentage

public HashMap<String, String> NameMatchWithPercentage(ArrayList <String> exData) 
{

	HashMap<String, String> respResult = new HashMap<String, String>();

	String apiName				= "NAMEMATCH_WITH_PERCENTAGE";
	String status 				= "F";
	String groupId				= exData.get(0) == null ? "" : exData.get(0);
	String userId				= exData.get(1) == null ? "" : exData.get(1);
	String localTxnDtTime  		= exData.get(2) == null ? "" : exData.get(2);
	String beneAccNo		    = exData.get(3) == null ? "" : exData.get(3);
	String beneIFSC		        = exData.get(4) == null ? "" : exData.get(4);
	String tranRefNo		    = exData.get(5) == null ? "" : exData.get(5);
	String amount		        = exData.get(6) == null ? "" : exData.get(6);
	String paymentRef		    = exData.get(7) == null ? "" : exData.get(7);
	String senderName		    = exData.get(8) == null ? "" : exData.get(8);
	String remMobile		    = exData.get(9) == null ? "" : exData.get(9);
	String retailerCode	        = exData.get(10) == null ? "" : exData.get(10);
	String bcID		            = exData.get(11) == null ? "" : exData.get(11);
	String passCode	            = exData.get(12) == null ? "" : exData.get(12);
	String beneficiary_Name	    = exData.get(13) == null ? "" : exData.get(13);
	String remName	            = exData.get(14) == null ? "" : exData.get(14);
	String nickname			    = exData.get(15) == null ? "" : exData.get(15);
	String res 					= "";

	
	APIHandler api = new APIHandler(groupId, apiName);
	api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	if("Y".equals(api.getIntgCallFlag()))
	{
		api.setReqMethod("POST");
		
		api.setPostQueryParamFlag(false);
		
		HashMap<String,String> propMap = new HashMap<String,String>();

		String readTimeOut = "", connectionTimeOut = "", username="", password="";
		String actCode="",response="",bankRRN="",beneName="",matchPer ="";
		try
		{
			propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
		}
		catch(Throwable t)
		{	
			Logger.log( apiName+ " Error in getApiPropDetails() ", "BeneValidationIntegration.java","BeneValidationIntegration", t, Logger.CRITICAL, api.getGroupId());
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
			Logger.log("NameMatchWithPercentage  Api  properties not found  for userId  :", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.DEBUG, groupId);
		}
		
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
	
		//RequestProperty
		HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		reqPropertyMap.put("Accept", "application/json");
		reqPropertyMap.put("Content-Type", "application/json");
		reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
		api.setReqPropertyMap(reqPropertyMap);	
		
		//requestBody
	
		ArrayList<String> reqValueList = new ArrayList<String>();
		reqValueList.add(localTxnDtTime);	//0
		reqValueList.add(beneAccNo);	    //1
		reqValueList.add(beneIFSC);		    //2
		reqValueList.add(tranRefNo); 	    //3
		reqValueList.add(amount);		    //4
		reqValueList.add(paymentRef);  	    //5			
		reqValueList.add(senderName);	    //6			
		reqValueList.add(remMobile);	    //7			
		reqValueList.add(retailerCode);	    //8			
		reqValueList.add(bcID);			    //9		
		reqValueList.add(passCode);		    //10			
		reqValueList.add(beneficiary_Name);	//11			
		reqValueList.add(remName);		    //12			
		
		api.setReqValueList(reqValueList);			
							
		api.setRequestBodyData();
		
		Logger.log("NameMatchWithPercentage getURl() :" + api.getApiUrl()+":", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.CONF,groupId);
		
		Logger.log("NameMatchWithPercentage- getRequestBody() :" + api.getRequestBody()+":", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.CONF,groupId);
			
		// insert integration Experian data 
		ArrayList<String> exrateData = new ArrayList<String>();

		exrateData.add(groupId);//0			
		exrateData.add(userId);	//1
		exrateData.add(nickname);//2
		exrateData.add(beneAccNo);//3
		exrateData.add(beneIFSC);//4
		exrateData.add(senderName);//5
	    exrateData.add(remMobile);//6
	    exrateData.add(retailerCode);//7
	    exrateData.add(bcID);//8
	    exrateData.add(beneficiary_Name);//9
	    exrateData.add(remName);//10
		exrateData.add(api.getRequestBody());//11
		exrateData.add(status);	//12
		exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //13
		exrateData.add(api.getReqMethod());//14
		exrateData.add(api.getApiUrl());//15
					
		int insertResult	= -1;
		
		try
		{
			insertResult = mgCnt.insertNameMatchWithPercentage(exrateData);
		}
		catch(Throwable t)
		{
			Logger.log("insertNameMatchWithPercentage- Error in calling insertNameMatchWithPercentage()", "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("insertNameMatchWithPercentage- "+userId+",insertResult:"+insertResult, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO, groupId);
					
		if(insertResult>0)
		{
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
				Logger.log("res :" + res, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
			}
			else
			{
				Logger.log("NameMatchWithPercentage-  stopped : " + api.toString() , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);	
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
					Logger.log("NameMatchWithPercentage- Error in read Error Response", "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
				}
				Logger.log("NameMatchWithPercentage parsedResponse : " + resultHM , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);	
				
				actCode 			    = resultHM.get("ActCode") == null ? "" : resultHM.get("ActCode");
				response 			    = resultHM.get("Response") == null ? "" : resultHM.get("Response");
				bankRRN 			    = resultHM.get("BankRRN") == null ? "" : resultHM.get("BankRRN");
				beneName 			    = resultHM.get("BeneName") == null ? "" : resultHM.get("BeneName");
				matchPer	            = resultHM.get("Match_%") == null ? "" : resultHM.get("Match_%");
			
				if ("0".equalsIgnoreCase(actCode))
				{
					status="S";
				}
							
				//return Hashmap
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				respResult.put("apiStatus", status);
				respResult.put("actCode", actCode);
				respResult.put("response", response);
				respResult.put("bankRRN", bankRRN);
				respResult.put("beneName", beneName);
				respResult.put("matchPer", matchPer);
			}
			else
			{
				Logger.log("NameMatchWithPercentage API Response Blank: " + res, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
			}
			
			int updateResult = -1;

			if(null != response && !"".equals(response))
			{	 
				exrateData = new ArrayList<String>();
				exrateData.add(groupId);			//0
				exrateData.add(userId);   			//1
				exrateData.add(""+insertResult);	//2//imId
				exrateData.add(res);				//3
				exrateData.add(status);				//4
				exrateData.add(actCode);			//5
				exrateData.add(response);			//6
				exrateData.add(bankRRN);			//7
				exrateData.add(beneName);			//8
				exrateData.add(matchPer);			//9
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
				
				try
				{
					updateResult = mgCnt.updateNameMatchWithPercentage(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log("updateNameMatchWithPercentage- Error while calling updateNameMatchWithPercentage exrateData : " + exrateData, "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
		}
	}	
	else
	{
		Logger.log("NameMatchWithPercentage Integration is stopped due to issues " + api.toString() , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
	}	
	
	Logger.log("NameMatchWithPercentage Integration final feeResponse : " + respResult, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
	
	return respResult;
}

public HashMap<String, String> IMPSNameEquiry(ArrayList <String> exData) 
{

	HashMap<String, String> respResult = new HashMap<String, String>();

	String apiName				= "IMPS_NAME_ENQUIRY";
	String status 				= "F";
	String groupId				= exData.get(0) == null ? "" : exData.get(0);
	String userId				= exData.get(1) == null ? "" : exData.get(1);
	String beneAccNo		     = exData.get(2) == null ? "" : exData.get(2);
	String beneIFSC		         = exData.get(3) == null ? "" : exData.get(3);
	String tranRefNo		     = exData.get(4) == null ? "" : exData.get(4);
	String paymentRef		     = exData.get(5) == null ? "" : exData.get(5);
	String remName		         = exData.get(6) == null ? "" : exData.get(6);
	String remMobile		     = exData.get(7) == null ? "" : exData.get(7);
	String retailerCode	         = exData.get(8) == null ? "" : exData.get(8);
	String passCode	             = exData.get(9) == null ? "" : exData.get(9);
	String transactionDate	     = exData.get(10) == null ? "" : exData.get(10);
	String channel	             = exData.get(11) == null ? "" : exData.get(11);
	String bcID		             = exData.get(12) == null ? "" : exData.get(12);
	String nickname			    = exData.get(13) == null ? "" : exData.get(13);
	String res 					 = "";
	
	APIHandler api = new APIHandler(groupId, apiName);
	api.getIntegrationDetails(api.getGroupId(), api.getApiName());

	if("Y".equals(api.getIntgCallFlag()))
	{
		api.setReqMethod("POST");
		
		api.setPostQueryParamFlag(false);
		
		HashMap<String,String> propMap = new HashMap<String,String>();

		String readTimeOut = "", connectionTimeOut = "", username="", password="";
		String  actCode="",response="",bankRRN="",beneName="";
		try
		{
			propMap = mgCnt.getApiPropDetails(api.getGroupId(),propApiName);
		}
		catch(Throwable t)
		{	
			Logger.log( apiName+ " Error in getApiPropDetails() ", "BeneValidationIntegration.java","BeneValidationIntegration", t, Logger.CRITICAL, api.getGroupId());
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
			Logger.log("IMPSNameEquiry  Api  properties not found  for userId  :", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.DEBUG, groupId);
		}
		
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
	
		//RequestProperty
		HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		reqPropertyMap.put("Accept", "application/json");
		reqPropertyMap.put("Content-Type", "application/json");
		reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
		api.setReqPropertyMap(reqPropertyMap);	
		
		//requestBody
	
		ArrayList<String> reqValueList = new ArrayList<String>();
		
		reqValueList.add(beneAccNo);	    //0
		reqValueList.add(beneIFSC);		    //1
		reqValueList.add(tranRefNo); 	    //2
		reqValueList.add(paymentRef);  	    //3		
		reqValueList.add(remName);	        //4		
		reqValueList.add(remMobile);	    //5			
		reqValueList.add(retailerCode);	    //6	
		reqValueList.add(passCode);		    //7
		reqValueList.add(transactionDate);	//8
		reqValueList.add(channel);		    //9
		reqValueList.add(bcID);			    //10		
					
		api.setReqValueList(reqValueList);			
							
		api.setRequestBodyData();
		
		Logger.log("IMPSNameEquiry getURl() :" + api.getApiUrl()+":", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.CONF,groupId);
		
		Logger.log("IMPSNameEquiry- getRequestBody() :" + api.getRequestBody()+":", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.CONF,groupId);
			
		// insert integration Experian data  
		ArrayList<String> exrateData = new ArrayList<String>();

		exrateData.add(groupId);//0			
		exrateData.add(userId);	//1
		exrateData.add(nickname);//2
		exrateData.add(beneAccNo);//3
		exrateData.add(beneIFSC);//4
		exrateData.add(paymentRef);//5
		exrateData.add(remName);//6
	    exrateData.add(remMobile);//7
	    exrateData.add(retailerCode);//8
	    exrateData.add(bcID);//9
		exrateData.add(api.getRequestBody());//10
		exrateData.add(status);	//11
		exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //12
		exrateData.add(api.getReqMethod());//13
		exrateData.add(api.getApiUrl());//14
					
		int insertResult	= -1;
		
		try
		{
			insertResult = mgCnt.insertIMPSNameEquiry(exrateData);
		}
		catch(Throwable t)
		{
			Logger.log("insertIMPSNameEquiry- Error in calling insertIMPSNameEquiry()", "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("insertIMPSNameEquiry- "+userId+",insertResult:"+insertResult, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO, groupId);
					
		if(insertResult>0)
		{
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
				Logger.log("res :" + res, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
			}
			else
			{
				Logger.log("IMPSNameEquiry-  stopped : " + api.toString() , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);	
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
					Logger.log("IMPSNameEquiry- Error in read Error Response", "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
				}
				Logger.log("IMPSNameEquiry parsedResponse : " + resultHM , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);	
				
				actCode 			    = resultHM.get("ActCode") == null ? "" : resultHM.get("ActCode");
				response 			    = resultHM.get("Response") == null ? "" : resultHM.get("Response");
				bankRRN 			    = resultHM.get("BankRRN") == null ? "" : resultHM.get("BankRRN");
				beneName 			    = resultHM.get("BeneName") == null ? "" : resultHM.get("BeneName");
				tranRefNo		         = resultHM.get("TranRefNo") == null ? "" : resultHM.get("TranRefNo");
				
				if (null !=response && "Success".equalsIgnoreCase(response))
				{
					status="S";
				}
							
				//return Hashmap
				respResult.put("apiCallFlag",api.getIntgCallFlag());
				respResult.put("apiStatus", status);
				respResult.put("actCode", actCode);
				respResult.put("response", response);
				respResult.put("bankRRN", bankRRN);
				respResult.put("beneName", beneName);
				respResult.put("tranRefNo", tranRefNo);
			
			}
			else
			{
				Logger.log("IMPSNameEquiry API Response Blank: " + res, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
			}
			
			int updateResult = -1;

			if(null != response && !"".equals(response))
			{	 
				exrateData = new ArrayList<String>();
				exrateData.add(groupId);			//0
				exrateData.add(userId);   			//1
				exrateData.add(""+insertResult);	//2
				exrateData.add(res);				//3
				exrateData.add(status);				//4
				exrateData.add(actCode);			//5
				exrateData.add(response);			//6
				exrateData.add(bankRRN);			//7
				exrateData.add(beneName);			//8
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
				
				try
				{
					updateResult = mgCnt.updateIMPSNameEquiry(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log("updateIMPSNameEquiry- Error while calling updateIMPSNameEquiry exrateData : " + exrateData, "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
		}
	}	
	else
	{
		Logger.log("IMPSNameEquiry Integration is stopped due to issues " + api.toString() , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
	}	
	
	Logger.log("IMPSNameEquiry Integration final feeResponse : " + respResult, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
	
	return respResult;
}

public HashMap<String, String> upiValidationApi(ArrayList <String> exData) 
{
	HashMap<String,String> respResult =new HashMap<String,String>();
	
	String apiName			= "UPI_VALIDATION_API";
	String status 			= "F";
	String groupId			= exData.get(0) == null ? "" : exData.get(0);
	String userId			= exData.get(1) == null ? "" : exData.get(1);
	String mobile			= exData.get(2) == null ? "" : exData.get(2);
	String seqNo			= exData.get(3) == null ? "" : exData.get(3);
	String profileId		= exData.get(4) == null ? "" : exData.get(4);
	String channelCode		= exData.get(5) == null ? "" : exData.get(5);
	String virtualAddress	= exData.get(6) == null ? "" : exData.get(6);
	String payeeName		= exData.get(7) == null ? "" : exData.get(7);
	String nickname			= exData.get(8) == null ? "" : exData.get(8);
	String deviceId			= exData.get(9) == null ? "" : exData.get(9);

	APIHandler api = new APIHandler(groupId, apiName);
	api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
	if("Y".equals(api.getIntgCallFlag()))
	{
		api.setReqMethod("POST");
		
		api.setPostQueryParamFlag(false);
		
		BeneValidationIntegrationController beneValidIntCntrl = new BeneValidationIntegrationController();

		HashMap<String,String> propMap = new HashMap<String,String>();

		String readTimeOut = "", connectionTimeOut = "",username="",password="";	
		
		try
		{
			propMap = beneValidIntCntrl.getApiPropDetails(api.getGroupId(),propApiName);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in UPI_VALIDATION_API at getApiPropDetails()  ", "BeneValidationIntegration.java","BeneValidationIntegration", t, Logger.CRITICAL, api.getGroupId());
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
			Logger.log("UPI_VALIDATION_API  Api  properties not found  for userId  :", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.DEBUG, groupId);
		}
		
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

		HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		reqPropertyMap.put("Accept", "application/json");
		reqPropertyMap.put("Content-Type", "application/json");
		reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
		api.setReqPropertyMap(reqPropertyMap);	
		
		ArrayList<String> reqValueList = new ArrayList<String>();	
		
		reqValueList.add(mobile);
		reqValueList.add(deviceId);
		reqValueList.add(seqNo);
		reqValueList.add(profileId);
		reqValueList.add(channelCode);
		reqValueList.add(virtualAddress);
		reqValueList.add(payeeName);
	
		api.setReqValueList(reqValueList);	
		
		String res = "";
		
		api.setRequestBodyData();
		
		Logger.log("UPI_VALIDATION_API getURl() :" + api.getApiUrl()+":", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.CONF,groupId);

		Logger.log("getIntegrationDetails() :" + api.toString()+":", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
		
		Logger.log("getRequestBody() :" + api.getRequestBody()+":", "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.CONF,groupId);
		
		
		// insert integration Experian data 
		ArrayList<String> exrateData = new ArrayList<String>();

		exrateData.add(groupId);                              //0
		exrateData.add(userId);  							  //1						
		exrateData.add(nickname);							  //2
		exrateData.add(status);								  //3
		exrateData.add(api.getRequestBody());				  //4			
		exrateData.add(mobile);                               //5
		exrateData.add(seqNo);                                //6
		exrateData.add(profileId);                            //7
		exrateData.add(channelCode);                          //8
		exrateData.add(virtualAddress);                       //9
		exrateData.add(payeeName);                            //10	
		exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11
		exrateData.add(api.getReqMethod());//12				
		exrateData.add(api.getApiUrl());//13
		
		int insertResult	= -1;
		
		try
		{
			insertResult = beneValidIntCntrl.insertUpiValidationData(exrateData);//.
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling insertAccountStatusMW()", "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("insertResult : "+insertResult, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO, groupId);
		
		if(insertResult > 0)
		{
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("UPI_VALIDATION_API- Daemon is stopped : " + api.toString() , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);
			
			String success="", response="", message="",bankRRN ="", upiTranlogId="", userProfile="" , seqNumber ="" , mobileAppData ="",ifsc="";
		
			if(null!=res && !"".equals(res)) 
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
			
				try
				{
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					Logger.log("UPI_VALIDATION_API parsedResponse : " + resultHM , "BeneValidationIntegration.java", "BeneValidationIntegration", null, Logger.INFO,groupId);	
					success				=resultHM.get("success") == null ? "" : resultHM.get("success") ;
					response			=resultHM.get("response") == null ? "" :  resultHM.get("response") ;
					message				=resultHM.get("message") == null ? "" :  resultHM.get("message") ;
					bankRRN				=resultHM.get("BankRRN") == null ? "" :  resultHM.get("BankRRN") ;
					upiTranlogId		=resultHM.get("UpiTranlogId") == null ? "" :  resultHM.get("UpiTranlogId") ;
					userProfile			=resultHM.get("UserProfile") == null ? "" :  resultHM.get("UserProfile") ;
					seqNumber			=resultHM.get("SeqNo") == null ? "" :  resultHM.get("SeqNo") ;
					mobileAppData		=resultHM.get("MobileAppData") == null ? "" :  resultHM.get("MobileAppData") ;
					
					
					if(mobileAppData != null && !mobileAppData.equals(""))
					{
						ifsc = mobileAppData.split(",")[4].split("=")[1];
					}
					
					if ("true".equalsIgnoreCase(success))
					{
						status="S";
					}
					
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus",status);
					respResult.put("success", success);
					respResult.put("response", response);
					respResult.put("message", message);
					respResult.put("bankRRN", bankRRN);
					respResult.put("upiTranlogId", upiTranlogId);
					respResult.put("userProfile", userProfile);
					respResult.put("seqNumber", seqNumber);
					respResult.put("ifsc", ifsc);
					
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: UPI_VALIDATION_API- in read response", "BeneValidationIntegration.java", "BeneUpiValidation", t, Logger.CRITICAL, groupId);
				}
				
			}
			
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{	 
				exrateData = new ArrayList<String>();
				
				exrateData.add(groupId);        //0
				exrateData.add(userId);	        //1
				exrateData.add(""+insertResult);//2			
				exrateData.add(res);			//3
				exrateData.add(status);			//4
				exrateData.add(success);		//5
				exrateData.add(response);		//6
				exrateData.add(message);		//7
				exrateData.add(bankRRN);		//8
				exrateData.add(upiTranlogId);	//9
				exrateData.add(userProfile);	//10
				exrateData.add(seqNumber);		//11
				exrateData.add(ifsc);			//12
				exrateData.add("Y");			//13 
				exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//14
				
				try
				{
					updateResult = beneValidIntCntrl.updateUpiValidationData(exrateData);
				}
				catch(Throwable t)
				{
					Logger.log("UPI_VALIDATION_API- Error while calling updateAccountStatus exrateData : " + exrateData, "BeneValidationIntegration.java", "BeneUpiValidation", t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "BeneValidationIntegration.java", "BeneUpiValidation", null, Logger.INFO,groupId);		
		}
	}
	else
	{
		Logger.log("UPI_VALIDATION_API Integration is stopped due to issues " + api.toString() , "BeneValidationIntegration.java", "BeneUpiValidation", null, Logger.INFO,groupId);
	}	
	
	Logger.log("UPI_VALIDATION_API Integration response respResult : " + respResult, "BeneValidationIntegration.java", "BeneUpiValidation", null, Logger.INFO,groupId);
	
	return respResult;
}
}

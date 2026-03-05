package com.api.remitGuru.component.util;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import org.json.JSONObject;

import com.api.remitGuru.web.controller.IntegrationsController;

public class EmailSmsNotification {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	

	
	
	public String[] sendSMS(String destAddr, String msg,String authToken){
		String responseStrArray[] = new String[3];
		

		String groupId="KCB";
		String requestbody="",formattedSOAPResponse="";
		Logger.log(" smsTo : "+destAddr+", smsText : "+msg , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		
		Date date = new Date();  
		
	    Timestamp ts1=new Timestamp(date.getTime());
		Long timestampVal=ts1.getTime();
		Logger.log("timestampVal :"+timestampVal, "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		String messageTimeStamp=timestampVal.toString().substring(0,12);
		
		APIHandler api = new APIHandler(groupId, "KCB_SMS");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		api.setReqMethod("POST");
		
		//specific for IMPS
		api.setPostQueryParamFlag(false);
		
		HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		try
		{
			propMap = intgCntrl.getApiPropDetails(groupId,"KCB_SMS");
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in GMTInsertTransaction   ", "EmailSmsNotification.java","EmailSmsNotification", t, Logger.CRITICAL, groupId);
		}
		
		String readTimeOut = "", connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",
				channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="";
		String callBackURL="",destinationAddress="",subject="",message="",dispatcherType="",transactionId="0";
		
		if(null != propMap && propMap.size() > 0)
		{
			featureCode =  propMap.get("featureCode") == null ? "" :  propMap.get("featureCode");
			featureName =  propMap.get("featureName") == null ? "" :  propMap.get("featureName");
			serviceCode =  propMap.get("serviceCode") == null ? "" :  propMap.get("serviceCode");
			serviceName = propMap.get("serviceName") == null ? "" :  propMap.get("serviceName");
			serviceSubCategory = propMap.get("serviceSubCategory") == null ? "" :  propMap.get("serviceSubCategory");
			minorServiceVersion = propMap.get("minorServiceVersion") == null ? "" :  propMap.get("minorServiceVersion");
			channelCode = propMap.get("channelCode") == null ? "" :  propMap.get("channelCode");
			channelName = propMap.get("channelName") == null ? "" :  propMap.get("channelName");
			routeCode = propMap.get("routeCode") == null ? "" :  propMap.get("routeCode");
			serviceMode = propMap.get("serviceMode") == null ? "" :  propMap.get("serviceMode");
			subscribeEvents = propMap.get("subscribeEvents") == null ? "" :  propMap.get("subscribeEvents");
			callBackURL=propMap.get("callBackURL") == null ? "" :  propMap.get("callBackURL");
			destinationAddress=propMap.get("destinationAddress") == null ? "" :  propMap.get("destinationAddress");
			subject=propMap.get("subject") == null ? "" :  propMap.get("subject");
			message=propMap.get("message") == null ? "" :  propMap.get("message");
			dispatcherType=propMap.get("dispatcherType") == null ? "" :  propMap.get("dispatcherType");
			
			readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
			connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut"); 
		}
		else
		{
			Logger.log(" Api  properties not found  GMTInsertTransaction : " , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		}
		
//		These values are standard
		callBackURL="";
		subject="KCB";
		message=msg;
		destinationAddress=destAddr;
		dispatcherType="1";
		
		reqPropertyMap.put("Content-Type", "application/json");
		reqPropertyMap.put("accept", "application/json");
		reqPropertyMap.put("Authorization", "Bearer "+authToken);
		api.setReqPropertyMap(reqPropertyMap);
		
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
		messageID=messageTimeStamp;
		timeStamp=messageTimeStamp;
		
		/* KCB_SMS Request in integrationPropDtl
		{"header":{"messageID":"{0}","featureCode":"{1}","featureName":"{2}","serviceCode":"{3}","serviceName":"{4}","serviceSubCategory":"{5}",
			"minorServiceVersion":"{6}","channelCode":"{7}","channelName":"{8}","routeCode":"{9}","timeStamp":"{10}","serviceMode":"{11}",
			"subscribeEvents":"{12}","callBackURL":"{13}"},"requestPayload":{"destinationAddress":"{14}","subject":"{15}","message":"{16}",
				"dispatcherType":"{17}"}}
		 */
		ArrayList<String> reqValueList = new ArrayList<String>();
		reqValueList.add(messageID); // messageTimeStamp 0
		reqValueList.add(featureCode); //featureCode  1
		reqValueList.add(featureName); //featureName 2
		reqValueList.add(serviceCode); //serviceCode 3
		reqValueList.add(serviceName); //serviceName 4
		reqValueList.add(serviceSubCategory); //serviceSubCategory 5
		reqValueList.add(minorServiceVersion); //minorServiceVersion 6
		reqValueList.add(channelCode); //channelCode 7
		reqValueList.add(channelName); //channelName 8
		reqValueList.add(routeCode); //routeCode 9
		reqValueList.add(timeStamp); //timeStamp 10
		reqValueList.add(serviceMode); //serviceMode 11
		reqValueList.add(subscribeEvents); //subscribeEvents 12
		reqValueList.add(callBackURL); //callBackURL 13
		reqValueList.add(destinationAddress); //destinationAddress 14
		reqValueList.add(subject); //subject 15
		reqValueList.add(message); //message 16
		reqValueList.add(dispatcherType); //dispatcherType 17
		
		
		
		api.setReqValueList(reqValueList);	
				
		String res = "";

		api.setRequestBodyData();
		
		requestbody=api.getRequestBody();
		
		Logger.log("requestbody :" + requestbody+":", "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		
		if("N".equals(api.getStopFlag()))
		{
			api.setReqValueList(reqValueList);
			
			res = api.executeApi();
			
			Logger.log("res : " + res , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
			
			
			formattedSOAPResponse = res;
			Logger.log("Output String :"+formattedSOAPResponse, "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("Daemon is stopped : " + api.toString() , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);	
		}
		
		ArrayList<String> reqresp=new ArrayList<String>();
		reqresp.add(requestbody);
		reqresp.add(formattedSOAPResponse);
		
		String statusCode="", statusDescription="", statusMessage="";
		JSONObject resObj;
		try{
			resObj=new JSONObject(res);
			if(resObj!=null && resObj.has("header")){
				JSONObject headerObj=resObj.getJSONObject("header");
			
				statusCode= headerObj.has("statusCode")?headerObj.getString("statusCode"):""; 
				statusDescription = headerObj.has("statusDescription")?headerObj.getString("statusDescription"):"";
				statusMessage = headerObj.has("statusMessage")?headerObj.getString("statusMessage"):"";
			}
			
			if(resObj!=null && resObj.has("responsePayload")) {
				if(resObj.getJSONObject("responsePayload").has("transactionID")) {
					transactionId=resObj.getJSONObject("responsePayload").getString("transactionID");
				}
				else {
					transactionId="0";
				}
			}
			
		}catch(Throwable t)
		{	
			Logger.log( "4003 Error in GMTInsertTransaction   ", "EmailSmsNotification.java","EmailSmsNotification", t, Logger.CRITICAL, groupId);
		}
		
		responseStrArray[0]=statusCode;
		responseStrArray[1]=statusDescription;
		responseStrArray[2]=statusMessage;
		/*
		 * insQry.append("		groupId,							"); //0
		 * insQry.append("		loginId,							"); //1
		 * insQry.append("		request,							"); //2
		 * insQry.append("		response,							"); //3
		 * insQry.append("		destinationNumber,						"); //4
		 * insQry.append("		subject,						"); //5
		 * insQry.append("		message,						"); //6
		 * insQry.append("		transactionId,					"); //7
		 * insQry.append("		statusDescription,					"); //8
		 * insQry.append("		statusMessage,					"); //9
		 * insQry.append("		statusCode,								"); //10
		 */		
		ArrayList<String> SMSList=new ArrayList<>();
		SMSList.add(groupId); //0
		SMSList.add("0");//1
		SMSList.add(requestbody);//2
		SMSList.add(res);//3
		SMSList.add(destinationAddress);//4
		SMSList.add(subject);//5
		SMSList.add(message);//6
		SMSList.add(transactionId);//7
		SMSList.add(statusDescription);//8
		SMSList.add(statusMessage);//9
		SMSList.add(statusCode);//10
		
		int rowAffected=insertSMSRequestResponseData(SMSList);
		if(rowAffected>0)
			Logger.log("data inserted into KcbSMSDispatcher table", "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		else
			Logger.log("data failed to insert into KcbSMSDispatcher table!", "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);

		return responseStrArray;
	}
	public String[] sendEMAIL(String destAddr,String sub, String msg,String authToken){
		String responseStrArray[] = new String[3];
		String groupId="KCB";
		String requestbody="",formattedSOAPResponse="";
		
		Date date = new Date();  
		
	    Timestamp ts1=new Timestamp(date.getTime());
		Long timestampVal=ts1.getTime();
		Logger.log("timestampVal :"+timestampVal, "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		String messageTimeStamp=timestampVal.toString().substring(0,12);
		
		APIHandler api = new APIHandler(groupId, "KCB_EMAIL");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		api.setReqMethod("POST");
		
		//specific for IMPS
		api.setPostQueryParamFlag(false);
		
		HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		try
		{
			propMap = intgCntrl.getApiPropDetails(groupId,"KCB_EMAIL");
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in GMTInsertTransaction   ", "EmailSmsNotification.java","EmailSmsNotification", t, Logger.CRITICAL, groupId);
		}
		
		String readTimeOut = "", connectionTimeOut = "",messageID="",featureCode="",featureName="",serviceCode="",serviceName="",serviceSubCategory="",minorServiceVersion="",
				channelCode="",channelName="",routeCode="",timeStamp="",serviceMode="",subscribeEvents="";
		String callBackURL="",destinationAddress="",subject="",message="",dispatcherType="",transactionId="0";
		
		if(null != propMap && propMap.size() > 0)
		{
			featureCode =  propMap.get("featureCode") == null ? "" :  propMap.get("featureCode");
			featureName =  propMap.get("featureName") == null ? "" :  propMap.get("featureName");
			serviceCode =  propMap.get("serviceCode") == null ? "" :  propMap.get("serviceCode");
			serviceName = propMap.get("serviceName") == null ? "" :  propMap.get("serviceName");
			serviceSubCategory = propMap.get("serviceSubCategory") == null ? "" :  propMap.get("serviceSubCategory");
			minorServiceVersion = propMap.get("minorServiceVersion") == null ? "" :  propMap.get("minorServiceVersion");
			channelCode = propMap.get("channelCode") == null ? "" :  propMap.get("channelCode");
			channelName = propMap.get("channelName") == null ? "" :  propMap.get("channelName");
			routeCode = propMap.get("routeCode") == null ? "" :  propMap.get("routeCode");
			serviceMode = propMap.get("serviceMode") == null ? "" :  propMap.get("serviceMode");
			subscribeEvents = propMap.get("subscribeEvents") == null ? "" :  propMap.get("subscribeEvents");
			callBackURL=propMap.get("callBackURL") == null ? "" :  propMap.get("callBackURL");
			destinationAddress=propMap.get("destinationAddress") == null ? "" :  propMap.get("destinationAddress");
			subject=propMap.get("subject") == null ? "" :  propMap.get("subject");
			message=propMap.get("message") == null ? "" :  propMap.get("message");
			dispatcherType=propMap.get("dispatcherType") == null ? "" :  propMap.get("dispatcherType");
			
			readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
			connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut"); 
		}
		else
		{
			Logger.log(" Api  properties not found  GMTInsertTransaction : " , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		}
		
//		These values are standard
		callBackURL="";
		subject=sub;
		message=msg;
		destinationAddress=destAddr;
		dispatcherType="1";

		
		reqPropertyMap.put("Content-Type", "application/json");
		reqPropertyMap.put("accept", "application/json");
		reqPropertyMap.put("Authorization", "Bearer "+authToken);
		api.setReqPropertyMap(reqPropertyMap);
		
		api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
		api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
		messageID=messageTimeStamp;
		timeStamp=messageTimeStamp;
		
		/* KCB_EMAIL Request in integrationPropDtl
		{"header":{"messageID":"{0}","featureCode":"{1}","featureName":"{2}","serviceCode":"{3}","serviceName":"{4}","serviceSubCategory":"{5}",
			"minorServiceVersion":"{6}","channelCode":"{7}","channelName":"{8}","routeCode":"{9}","timeStamp":"{10}","serviceMode":"{11}",
			"subscribeEvents":"{12}","callBackURL":"{13}"},"requestPayload":{"destinationAddress":"{14}","subject":"{15}","message":"{16}"}}
		 */
		ArrayList<String> reqValueList = new ArrayList<String>();
		reqValueList.add(messageID); // messageTimeStamp 0
		reqValueList.add(featureCode); //featureCode  1
		reqValueList.add(featureName); //featureName 2
		reqValueList.add(serviceCode); //serviceCode 3
		reqValueList.add(serviceName); //serviceName 4
		reqValueList.add(serviceSubCategory); //serviceSubCategory 5
		reqValueList.add(minorServiceVersion); //minorServiceVersion 6
		reqValueList.add(channelCode); //channelCode 7
		reqValueList.add(channelName); //channelName 8
		reqValueList.add(routeCode); //routeCode 9
		reqValueList.add(timeStamp); //timeStamp 10
		reqValueList.add(serviceMode); //serviceMode 11
		reqValueList.add(subscribeEvents); //subscribeEvents 12
		reqValueList.add(callBackURL); //callBackURL 13
		reqValueList.add(destinationAddress); //destinationAddress 14
		reqValueList.add(subject); //subject 15
		reqValueList.add(message); //message 16
		
		
		
		api.setReqValueList(reqValueList);	
				
		String res = "";

		api.setRequestBodyData();
		
		requestbody=api.getRequestBody();
		
		Logger.log("requestbody :" + requestbody+":", "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		
		if("N".equals(api.getStopFlag()))
		{
			api.setReqValueList(reqValueList);
			
			res = api.executeApi();
			
			Logger.log("res : " + res , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
			
			
			formattedSOAPResponse = res;
			Logger.log("Output String :"+formattedSOAPResponse, "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("Daemon is stopped : " + api.toString() , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);	
		}
		
		
		ArrayList<String> reqresp=new ArrayList<String>();
		reqresp.add(requestbody);
		reqresp.add(formattedSOAPResponse);
		
		String statusCode="", statusDescription="", statusMessage="";
		JSONObject resObj;
		try{
			resObj=new JSONObject(res);
			if(resObj!=null && resObj.has("header")){
				JSONObject headerObj=resObj.getJSONObject("header");
			
				statusCode= headerObj.has("statusCode")?headerObj.getString("statusCode"):""; 
				statusDescription = headerObj.has("statusDescription")?headerObj.getString("statusDescription"):"";
				statusMessage = headerObj.has("statusMessage")?headerObj.getString("statusMessage"):"";
			}
			
			if(resObj!=null && resObj.has("responsePayload")) {
				if(resObj.getJSONObject("responsePayload").has("transactionID")) {
					transactionId=resObj.getJSONObject("responsePayload").getString("transactionID");
				}
				else {
					transactionId="0";
				}
			}
			
		}catch(Throwable t)
		{	
			Logger.log( "4003 Error in GMTInsertTransaction   ", "EmailSmsNotification.java","EmailSmsNotification", t, Logger.CRITICAL, groupId);
		}
		
		responseStrArray[0]=statusCode;
		responseStrArray[1]=statusDescription;
		responseStrArray[2]=statusMessage;
		/*
		 * insQry.append("		groupId,							"); //0
		 * insQry.append("		loginId,							"); //1
		 * insQry.append("		request,							"); //2
		 * insQry.append("		response,							"); //3
		 * insQry.append("		destinationNumber,						"); //4
		 * insQry.append("		subject,						"); //5
		 * insQry.append("		message,						"); //6
		 * insQry.append("		transactionId,					"); //7
		 * insQry.append("		statusDescription,					"); //8
		 * insQry.append("		statusMessage,					"); //9
		 * insQry.append("		statusCode,								"); //10
		 */		
		ArrayList<String> EMAILList=new ArrayList<>();
		EMAILList.add(groupId); //0
		EMAILList.add("0");//1
		EMAILList.add(requestbody);//2
		EMAILList.add(res);//3
		EMAILList.add(destinationAddress);//4
		EMAILList.add(subject);//5
		EMAILList.add(message);//6
		EMAILList.add(transactionId);//7
		EMAILList.add(statusDescription);//8
		EMAILList.add(statusMessage);//9
		EMAILList.add(statusCode);//10
		
		int rowAffected=insertEMAILRequestResponseData(EMAILList);
		if(rowAffected>0)
			Logger.log("data inserted into KcbEMAILDispatcher table", "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);
		else
			Logger.log("data failed to insert into KcbEMAILDispatcher table!", "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupId);

		return responseStrArray;
	}

	public String  getAuthToken(String groupid) 
	{
		
		HashMap<String, String> resultHM = new HashMap<String, String>();
		String respResult="";
		APIHandler api = new APIHandler(groupid, "KCB_AUTHTOKEN");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			Logger.log("Inside getIntgCallFlag: "+  api.getIntgCallFlag(), "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupid);
			
			api.setReqMethod("POST");	
		
			IntegrationsController intgCntrl = new IntegrationsController();
		
			HashMap<String,String> propMap = new HashMap<String,String>();
		
			String readTimeOut = "",connectionTimeOut = "",userName="",password="";			
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TU_Integration getApiPropDetails()  ", "EmailSmsNotification.java", "EmailSmsNotification", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,api.getGroupId());
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				userName = propMap.get("userName") == null ? "" : propMap.get("userName");
				password = propMap.get("password") == null ? "" : propMap.get("password");
			}
			else
			{
				Logger.log("FIBENEIntegration  Api  properties not found  ", "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,api.getGroupId());
			}
			
			Logger.log("\n  readTimeOut "+ readTimeOut + "\n connectionTimeOut"+ connectionTimeOut, "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,api.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
			String userCredentials = userName + ":" + password;
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("Authorization", "Basic "+ basicAuth);
			api.setReqPropertyMap(reqPropertyMap);	
			
			
			HashMap<String, String> parsedResponse = new HashMap<String, String>();
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			ArrayList<String> reqData = new ArrayList<String>();
			int insertResult = 1;
			String res="";
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("After api.getStopFlag() :"+api.getStopFlag(), "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupid);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupid);	
				}
				
				if(res!=null &&  !"".equals(res))
				{
					try 
					{
						reqData.add(res);
						parsedResponse = trjsonp.readJSONRequestData(reqData);
						
						respResult=(String)parsedResponse.get("access_token");
					} 
					catch (Exception e) 
					{
						Logger.log("Error in reading response " + res + "\n api : " + api.toString(), "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.CRITICAL,groupid);	
					}
				}
						
			}
			else
			{
				Logger.log("KCB_AUTHTOKENIntegration Error in insert rib session data : "  + reqData , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupid);
			}
		}
		else
		{
			Logger.log("KCB_AUTHTOKENIntegration  is stopped due to issues " + api.toString() , "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,groupid);
		}		
				
		return respResult;
	}

	
	public int insertSMSRequestResponseData(ArrayList<String> SMSList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" INSERT INTO KcbSMSDispatcher( 		");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		destinationNumber,						");	//4
			insQry.append("		subject,						");	//5
			insQry.append("		message,						");	//6
			insQry.append("		transactionId,					");	//7
			insQry.append("		statusDescription,					");	//8
			insQry.append("		statusMessage,					");	//9
			insQry.append("		statusCode,								");	//10
			insQry.append("		createdBy,createdDate,updatedDate ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? ,'-7',GETDATE(),GETDATE()) ");

			params.add((String)SMSList.get(0));
			paramTypes.add(0);
			params.add((String)SMSList.get(1));
			paramTypes.add(0);
			params.add((String)SMSList.get(2));
			paramTypes.add(0);
			params.add((String)SMSList.get(3));
			paramTypes.add(0);
			params.add((String)SMSList.get(4));
			paramTypes.add(0);
			params.add((String)SMSList.get(5));
			paramTypes.add(0);
			params.add((String)SMSList.get(6));
			paramTypes.add(0);
			params.add((String)SMSList.get(7));
			paramTypes.add(0);
			params.add((String)SMSList.get(8));
			paramTypes.add(0);
			params.add((String)SMSList.get(9));
			paramTypes.add(0);
			params.add((String)SMSList.get(10));
			paramTypes.add(0);
			
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)SMSList.get(0));

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "EmailSmsNotification.java", "EmailSmsNotification",null, Logger.INFO,(String)SMSList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "EmailSmsNotification.java", "EmailSmsNotification", t, Logger.CRITICAL,(String)SMSList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "EmailSmsNotification.java", "EmailSmsNotification", t, Logger.CRITICAL,(String)SMSList.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}

	public int insertEMAILRequestResponseData(ArrayList<String> EMAILList) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" INSERT INTO KcbEMAILDispatcher( 		");
			insQry.append("		groupId,							");	//0
			insQry.append("		loginId,							");	//1
			insQry.append("		request,							");	//2
			insQry.append("		response,							");	//3
			insQry.append("		destinationAddress,						");	//4
			insQry.append("		subject,						");	//5
			insQry.append("		message,						");	//6
			insQry.append("		transactionId,					");	//7
			insQry.append("		statusDescription,					");	//8
			insQry.append("		statusMessage,					");	//9
			insQry.append("		statusCode,								");	//10
			insQry.append("		createdBy,createdDate,updatedDate ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? ,'-7',GETDATE(),GETDATE()) ");

			params.add((String)EMAILList.get(0));
			paramTypes.add(0);
			params.add((String)EMAILList.get(1));
			paramTypes.add(0);
			params.add((String)EMAILList.get(2));
			paramTypes.add(0);
			params.add((String)EMAILList.get(3));
			paramTypes.add(0);
			params.add((String)EMAILList.get(4));
			paramTypes.add(0);
			params.add((String)EMAILList.get(5));
			paramTypes.add(0);
			params.add((String)EMAILList.get(6));
			paramTypes.add(0);
			params.add((String)EMAILList.get(7));
			paramTypes.add(0);
			params.add((String)EMAILList.get(8));
			paramTypes.add(0);
			params.add((String)EMAILList.get(9));
			paramTypes.add(0);
			params.add((String)EMAILList.get(10));
			paramTypes.add(0);
			
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)EMAILList.get(0));

				Logger.log(" insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult, "EmailSmsNotification.java", "EmailSmsNotification", null, Logger.INFO,(String)EMAILList.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in KcbFundTransferInfo Inner : ", "EmailSmsNotification.java", "EmailSmsNotification", t, Logger.CRITICAL,(String)EMAILList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in KcbFundTransferInfo : ", "EmailSmsNotification.java", "EmailSmsNotification", t, Logger.CRITICAL,(String)EMAILList.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}
}

/*
 * @(#)SMSPool.java	21-JUN-2012
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenues*******.
 * Use is subject to license terms.
 *
 */
package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.CharacterData;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.api.remitGuru.web.controller.EventController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;

public class SMSPool {

	
	String authToken="";


	/**
	 *	Default no parameter constructor
	 */
	public SMSPool(){

	}

	public String eventId = null;

	/**
	 * This method is to generate the sms in specified format
	 * and update the SMS_POOL table for the send_flag
	 *
	 */

	public int generateSMS(String groupId)
	{
		String smsId="";
		String smsTo="";
		String smsFrom="";
		String smsText="";
		String smsProvider="";
		String result="";
		int output = 0 ;
		RGUserController rgUser = new RGUserController();

		ArrayList smsData=null;
		try
		{
			smsData= rgUser.getSMSData(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting data from getSMSData. ", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
		}

		if(smsData != null && smsData.size() > 0)
		{
			if("KCB".equals(groupId)) {
				EmailSmsNotification emailSmsNotification=new EmailSmsNotification();
				authToken=emailSmsNotification.getAuthToken(groupId);
			}
			
			for(int i=0; i<smsData.size(); i++)
			{
				smsId = ((String [])smsData.get(i))[1];
				smsTo = (((String [])smsData.get(i))[2]).replaceAll("-","");
				smsFrom = ((String [])smsData.get(i))[3];
				smsText = ((String [])smsData.get(i))[4];
				smsProvider = ((String [])smsData.get(i))[5];

				result = smsSend(smsId,smsTo,smsFrom,smsText,smsProvider,groupId);

            	if(result!= null && (result.contains("Platform Accepted")|| result.contains("Sent.")|| result.contains("\"success\":true\")")|| result.contains("00 Successful Send")|| result.contains("SMSSent")|| result.contains("sent") || result.contains("success")))
				{
					try
					{
						output = rgUser.updateSmsPool(result,smsId,"Y",groupId);
					}
					catch(Throwable t)
					{
						output = -1;
						Logger.log("SMSPool.java  -->  generateSMS()  : unable Update the send flags to Y : smsId : " + smsId, "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
					}

				}
				else
				{
					try
					{
						output = rgUser.updateSmsPool(result,smsId,"F",groupId);
					}
					catch(Throwable t)
					{
						output = -1;
						Logger.log("SMSPool.java  -->  generateSMS()  : unable Update the send flags to F: smsId : " + smsId, "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
					}
				}
			}
		}
		return output;
	}

	/*
	* This method will actually send the SMS corresponding to the service provider.
	*/
	public String smsSend(String smsId,String smsTo,String smsFrom,String smsText,String smsProvider, String groupId)
	{
		String URLString = null;
		ArrayList smsProviderDtls = new ArrayList();
		RGUserController rgUser = new RGUserController();
//		For KCB project, use KCB's API's to send SMS
		String[] responseArr = new String[3];
		

		try
		{
			smsProviderDtls = rgUser.getSmsProviderDtls(smsProvider, "", groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting sms provider details for sms provider id " + smsProvider, "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
		}
	
		
		if(smsProviderDtls != null && smsProviderDtls.size() > 0)
		{
			String smsPostingURL = ((String[])smsProviderDtls.get(0))[3];
			String smsUserId = ((String[])smsProviderDtls.get(0))[1];
			String smsUserPassword = ((String[])smsProviderDtls.get(0))[2];
			String smsResponseURL = ((String[])smsProviderDtls.get(0))[5];
			String smsProviderName = ((String[])smsProviderDtls.get(0))[0];
			String smsUdh = "0";
			String dlr_mask = "19";
			String dlr_url = smsResponseURL+smsId;
			
			if(smsProviderName.equalsIgnoreCase("KCB")) {
				try {
					EmailSmsNotification emailSmsNotification=new EmailSmsNotification();
					responseArr=emailSmsNotification.sendSMS(smsTo,smsText,authToken);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getting emailSmsNotification.sendSMS() ", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
				}
			}
			else {
	
				if(smsProviderName.contains("Karix"))
		        {
		            URLString = "&key=" + RGUtil.urlEncoder(smsUserPassword) + "&dest=" + RGUtil.urlEncoder(smsTo) + "&send=" + RGUtil.urlEncoder(smsFrom) + "&text=" + RGUtil.urlEncoder(smsText);
		        }
				else if(smsProviderName.equalsIgnoreCase("ValueFirst_International") || smsProviderName.equalsIgnoreCase("ValueFirst_India"))
				{
					URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&to=" + RGUtil.urlEncoder(smsTo) + "&udh=" + smsUdh + "&from=" + RGUtil.urlEncoder(smsFrom) + "&text=" + RGUtil.urlEncoder(smsText) + "&dlr-mask=" + RGUtil.urlEncoder(dlr_mask) + "&dlr-url=" + RGUtil.urlEncoder(dlr_url);
				}
				else if(smsProviderName.equalsIgnoreCase("MyCoolSms"))
				{
					URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&function=" + RGUtil.urlEncoder("sendSms")+ "&message=" + RGUtil.urlEncoder(smsText) + "&number=" + RGUtil.urlEncoder(smsTo.replace("-","")) + "&senderid=" + RGUtil.urlEncoder(smsFrom) + "&callbackurl=" + RGUtil.urlEncoder(smsResponseURL);
				}
				else if(smsProviderName.equalsIgnoreCase("Anchor_Mobile") || smsProviderName.equalsIgnoreCase("Maple_Leaf_Mobile"))
				{
					URLString = "cid=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&shortmessage=" + RGUtil.urlEncoder(smsText) + "&destnumber=" + RGUtil.urlEncoder(smsTo.replace("-",""));
				}
	        	else if(smsProviderName.equalsIgnoreCase("DoveSoft"))
	        	{
	           		URLString = "&user=" + RGUtil.urlEncoder(smsUserId) + "&key=" + RGUtil.urlEncoder(smsUserPassword) + "&mobile=" + RGUtil.urlEncoder(smsTo) + "&message=" + RGUtil.urlEncoder(smsText);
	        	}
	        	else if(smsProviderName.equalsIgnoreCase("netCORE"))
				{
					URLString = "&username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&to=" + RGUtil.urlEncoder(smsTo) + "&text=" + RGUtil.urlEncoder(smsText);
				}
				else if(smsProviderName.equalsIgnoreCase("ALFARDAN"))
				{
					URLString = "user=" + RGUtil.urlEncoder(smsUserId) + "&pwd=" + RGUtil.urlEncoder(smsUserPassword) + "&mobileno=" + RGUtil.urlEncoder(smsTo) + "&msgtext=" + RGUtil.urlEncoder(smsText);
				}
	        	else if(smsProviderName.equalsIgnoreCase("GupShup"))
				{
	        		if(!"".equals(smsTo) && null != smsTo && !smsTo.startsWith("91") && "IFR".equals(groupId))
					{
						if(smsTo.indexOf("-") > -1)
						{
							try
							{
								smsTo = "00"+smsTo.split("-")[0]+smsTo.split("-")[1];
							}
							catch(Throwable t)
							{
								Logger.log("Error occurred in apending zero : " + smsTo, "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
							}
						}
					}
	        		
					URLString = "method=SendMessage&send_to="+ RGUtil.urlEncoder(smsTo) +"&msg="+RGUtil.urlEncoder(smsText)+"&msg_type=TEXT&userid="+RGUtil.urlEncoder(smsUserId)+"&auth_scheme=plain&password=" + RGUtil.urlEncoder(smsUserPassword) + "&v=1.1&format=text";
				}
	        	else if(smsProviderName.equalsIgnoreCase("BATELCO"))
	        	{
	        		URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&from=" + RGUtil.urlEncoder(smsFrom) + "&to=" + RGUtil.urlEncoder("00"+smsTo.replace("-", "")) + "&text=" + RGUtil.urlEncoder(smsText);
				}
	        	else if(smsProviderName.equalsIgnoreCase("AXIOM")) 
				{
	        		//call integration to send SMS via AXIOM	
	        		responseArr = sendSMSViaAxiom(groupId, smsId, smsTo, smsText, smsProviderName, smsUserId, smsUserPassword, smsPostingURL, smsResponseURL, eventId);
				}
	        	else
	        	{
	           		URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&to=" + RGUtil.urlEncoder(smsTo) + "&udh=" + smsUdh + "&from=" + RGUtil.urlEncoder(smsFrom) + "&text=" + RGUtil.urlEncoder(smsText) + "&dlr-mask=" + RGUtil.urlEncoder(dlr_mask) + "&dlr-url=" + RGUtil.urlEncoder(dlr_url);
	        	}
	
				try
				{
					if(!smsProviderName.equalsIgnoreCase("AXIOM")) 
						responseArr = postURLSMS(smsPostingURL,URLString,groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error occurred in postURLSMS", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
				}
				
				if(smsProviderName.equalsIgnoreCase("netCORE"))
				{
					String smsResultRes = checkSmsQueryBackResponse(responseArr[2], groupId);
					
					Logger.log("netcore smsResultRes:"+smsResultRes, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
					
					if("1".equals(smsResultRes))
					{
						responseArr[2] = "SMSSent" + "~" +responseArr[2];
					}
				}
				
				if(smsProviderName.equalsIgnoreCase("GupShup"))
				{
					if(responseArr[0]!=null && "success".equals(responseArr[0]))
					responseArr[2] =  "success";
				}
			}
		}
		else
		{
			Logger.log("Error No sms provider details found for sms provider id " + smsProvider, "SMSPool.java", "SMSPool", null, Logger.CRITICAL, groupId);
		}
		

		return responseArr != null ? (responseArr[2] == null ? "" : responseArr[2]) : "";
	}

	public String[] postURLSMS(String postURL, String URLString,String groupId)
	{
		String responseStrArray[] = new String[3];
		int responseCode  = 0;
		String responseMsg = "";
		String responseStr = "";

		try
		{
			Logger.log("postURLSMS postURL : " + postURL + " URLString : " + URLString, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);

//			System.setProperty("java.protocol.handler.pkgs", "com.sun.net.ssl.internal.www.protocol");
//			Security.addProvider(new com.sun.net.ssl.internal.ssl.Provider());

			OutputStream printout = null;
	        BufferedReader	input = null;
	        
	        URL url = new URL(postURL);
	        
	        if("BT".equals(groupId) || "BPI".equals(groupId) || "SDD".equals(groupId) || "MBME".equals(groupId))
	        {
	        	 String smsURL =  postURL+URLString;
	        	 URI uri = new URI(smsURL);
	   		  	 smsURL = uri.toASCIIString();
	   	         url = new URL(smsURL);
	        }
	       
	        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
	        //conn.setRequestMethod("GET"); //GET is set by default, but using this method we can change it to POST.

            StringBuffer sbResponse = new StringBuffer();
            
            if("BT".equals(groupId) || "BPI".equals(groupId) || "SDD".equals(groupId)|| "MBME".equals(groupId))
	        {
            	conn.setRequestMethod("GET");
				// Sets the value of the doOutput field for this URLConnection to the specified value. Invoking the method setDoOutput(true) on the URLConnection, will always use the POST method.
	            conn.setDoOutput(true);
				// No caching. Sets the value of the useCaches field of this URLConnection to the specified value.
				conn.setUseCaches(false);
	        }
            else
            {
	            conn.setRequestMethod("POST");
				// Sets the value of the doOutput field for this URLConnection to the specified value. Invoking the method setDoOutput(true) on the URLConnection, will always use the POST method.
	            conn.setDoOutput(true);
				// No caching. Sets the value of the useCaches field of this URLConnection to the specified value.
				conn.setUseCaches(false);
				// Specify the content type. Sets the general request property
				conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
	            printout = conn.getOutputStream();
	            printout.write(URLString.getBytes());
	            printout.flush();
	            printout.close();
            }

            responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_ACCEPTED) // success
            {
                input = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;

                while ((inputLine = input.readLine()) != null)
                {
                    sbResponse.append(inputLine);
                }
                responseStr = input.readLine();
                input.close();
            }
            responseMsg = conn.getResponseMessage();
            responseStr = sbResponse.toString();
			responseStrArray[0] = responseCode + "";
			responseStrArray[1] = responseMsg;
			responseStrArray[2] = responseStr;

			Logger.log("postURLSMS " + responseStrArray[0]+"\t"+responseStrArray[1]+"\t"+responseStrArray[2], "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in postURLSMS." , "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);

		}
		return responseStrArray;
	}

	public String sendInstantSms(String smsId,String smsTo,String smsFrom,String smsText,String smsProviderId,String smsProviderName,String groupId,String userId, String eventId)// change params to arraylist
	{
		this.eventId	= eventId == null ? "" : eventId;
		
		Logger.log("Activating InstantSMSThread 1....","InstantSMSThread.java","InstantSMSThread",null,Logger.INFO, groupId);
		InstantSMSThread imt = new InstantSMSThread(smsId, smsTo, smsFrom, smsText, smsProviderId, smsProviderName, groupId, userId, eventId);
		imt.start();
		
		//return sendInstantSms(smsId,smsTo,smsFrom,smsText,smsProviderId,smsProviderName,groupId,userId);
		return "Y";		
	}
	
	public String sendInstantSms(String smsId,String smsTo,String smsFrom,String smsText,String smsProviderId,String smsProviderName,String groupId,String userId, String eventId, String threads)
	{
		this.eventId	= eventId == null ? "" : eventId;
		
		return sendInstantSms(smsId,smsTo,smsFrom,smsText,smsProviderId,smsProviderName,groupId,userId);
	}
	
	public String sendInstantSms(String smsId,String smsTo,String smsFrom,String smsText,String smsProviderId,String smsProviderName,String groupId,String userId)// change params to arraylist
	{
		RGSMS rgSms = new RGSMS();
		ArrayList<String[]> smsProviderDtls = new ArrayList<String[]>();
		RGUserController rgUser = new RGUserController();
		String smsResponse = "", sendFlag = "F";
		int smsUniqueId = -1;
		String[] responseArr = new String[3];
		
		try
		{
			smsProviderDtls = rgUser.getSmsProviderDtls(smsProviderId, smsProviderName, groupId);//rgUser
		}
		catch(Throwable t)
		{
			Logger.log("Error in getting sms provider details for sms provider id " + smsProviderId, "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
		}
		
		APIHandler api = null;
		
		if(smsProviderDtls != null && smsProviderDtls.size() > 0)
		{
			try
			{
				smsProviderId = ((String[])smsProviderDtls.get(0))[6];
				smsProviderName = ((String[])smsProviderDtls.get(0))[0];
				
				api = new APIHandler(groupId, smsProviderName);
				
				ArrayList<String> smsData = new ArrayList<String>();
				smsData.add(groupId);				//0 groupId
				smsData.add(userId);				//userId
				smsData.add("I");					//sendFlag - Initiated
				smsData.add(smsTo);					//smsTo
				smsData.add(smsFrom);				//smsFrom
				smsData.add(smsText);				//msg
				
				if(null != this.eventId)
					smsData.add(this.eventId);		//eventId
				else
					smsData.add("");				//eventId
				
				smsData.add(smsProviderId);			//smsProviderId
				smsData.add(smsId);			//otp pool Id
				
				try
				{
					smsUniqueId = rgSms.addSMSRequestData(smsData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling addSMSRequestData provider : "+smsProviderName+": providerId : "+smsProviderId , "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while sending sms via tcp channel for provider :"+smsProviderName+": providerId :"+smsProviderId+": smsUniqueId :"+smsUniqueId+":", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			Logger.log("No sms provider details found for sms provider id " + smsProviderId +"\tsmsProviderName:" + smsProviderName, "SMSPool.java", "SMSPool", null, Logger.CRITICAL, groupId);
		}
		
		if("KCB".equals(smsProviderName) && smsUniqueId > 0) {
			try {
				EmailSmsNotification emailSmsNotification=new EmailSmsNotification();
				authToken=emailSmsNotification.getAuthToken(groupId);
				responseArr=emailSmsNotification.sendSMS(smsTo,smsText,authToken);
				smsResponse=responseArr[2];
				sendFlag=responseArr[2].equalsIgnoreCase("Success")?"Y":"F";
			}
			catch(Throwable t)
			{
				Logger.log("Error in getting emailSmsNotification.sendSMS() ", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
			}
		}
		else {
			
			if("SMS_ICICI_TCP".equals(smsProviderName) && smsUniqueId > 0) 
			{
				Logger.log("eventId  :"+eventId, "SMSPool.java","SMSPool", null, Logger.INFO, groupId);
				
				EventController evntCntrl = new EventController();
				ArrayList<String[]> eventDtls = new ArrayList<String[]>();
				
				String eventName = "", apiName = "";
				try
				{
					eventDtls = evntCntrl.getEventMasterDetails(eventId, groupId);//rgUser
				}
				catch(Throwable t)
				{
					Logger.log("Error in getting sms provider details for sms provider id " + smsProviderId, "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
				}
				
				if(eventDtls != null && eventDtls.size() > 0)
				{
					eventName = ((String[])eventDtls.get(0))[1];
				}
				
				Logger.log("eventName  :"+eventName, "SMSPool.java","SMSPool", null, Logger.INFO, groupId);
				
				if(eventName.contains("_OTP_"))
				{
					apiName = "SMS_ICICI_TCP_OTP";
				}
				else
				{
					apiName = "SMS_ICICI_TCP";
				}	
				
				api = new APIHandler(groupId, apiName);
				
				try
				{				
					api.getIntegrationDetails(api.getGroupId(), api.getApiName());
					Logger.log("SMSPool smsUniqueId :"+smsUniqueId+": SMS Parameters :" +api.toString()+":", "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
					
					// for international sms apending 00 as per sms document.
					if(!smsTo.startsWith("91"))
					{
						smsTo = "00" + smsTo;
					}
					
					
					
					if("Y".equals(api.getIntgCallFlag()))
					{
						//need to decide where to keep
						String deptId = "", appId = "",depMsgId = "", deptId_otp = "",appId_otp = "" ;
						
						IntegrationsController intgCntrl = new IntegrationsController();
						
						HashMap<String,String> propMap = new HashMap<String,String>();
						try
						{
							propMap = intgCntrl.getApiPropDetails(api.getGroupId(), api.getApiName());
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getApiPropDetails()  ", "SMSPool.java","SMSPool", t, Logger.CRITICAL, groupId);
						}
						
						if(null != propMap && propMap.size() > 0)
						{
							deptId 	   = propMap.get("DEPTID") == null ? "" : propMap.get("DEPTID"); 
							appId 	   = propMap.get("APPID") == null ? "" : propMap.get("APPID");
							deptId_otp = propMap.get("DEPTID_OTP") == null ? "" : propMap.get("DEPTID_OTP"); 
							appId_otp  = propMap.get("APPID_OTP") == null ? "" : propMap.get("APPID_OTP");
						}
						else
						{
							Logger.log(" Api  properties not found  : " , "SMSPool.java", "SMSPool", null, Logger.INFO,groupId);
						}
						
						Logger.log("propMap  :"+propMap, "SMSPool.java","SMSPool", null, Logger.INFO, groupId);
						
						api.setReqMethod("POST");
						api.setConnectionTimeOut(5000);
						api.setReadTimeOut(5000);
						
						ArrayList<String> reqValueList = new ArrayList<String>();
						
						if(eventName.contains("_OTP_"))
						{
							reqValueList.add(deptId_otp);//DEPT
							reqValueList.add(appId_otp);//APPID
						}
						else
						{
							reqValueList.add(deptId);//DEPT
							reqValueList.add(appId);//APPID
						}
						
						reqValueList.add(smsTo);//MOBILE mobileNo logic as per doc
						reqValueList.add(""+smsUniqueId);//smsUniqueId  need to write logic
						reqValueList.add(smsText);//MESSAGE
						/*reqValueList.add("");//FROMDATETIME
						reqValueList.add("");//TODATETIME
						reqValueList.add("");//NODELIVERYTIMETO
						reqValueList.add("N");//HTTPMODE
						reqValueList.add("");//REMARKS
						reqValueList.add("");//SOUCETIMESTAMP
						reqValueList.add("N");//DUPLICATE_CHECK*/
						api.setReqValueList(reqValueList);
						
						api.setRequestBodyData();
						
						Logger.log("requestBody :" + api.getRequestBody()+":", "SMSPool.java", "SMSPool", null, Logger.DEBUG, groupId);
						
						Logger.log("Api Details after modification :" + api.toString()+":", "SMSPool.java", "SMSPool", null, Logger.DEBUG, groupId);
						
						IntegrationsController integContrl = new IntegrationsController();
						
						// insert integration SMSTCP data 
						
						ArrayList<String> smsData = new ArrayList<String>();
						
						smsData.add(groupId); //groupId
						smsData.add(smsTo); //smsTo						
						smsData.add(api.getRequestBody()); //apiRequest
						smsData.add("P"); //status
						smsData.add(""); //sendFlag
						smsData.add(userId); //userId
						smsData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
												
						int insertResult = -1;
						
						try
						{
							insertResult = integContrl.insertSMSTCPIntegration(smsData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling insertSMSTCPIntegration", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("insertResult : " + insertResult , "SMSPool.java", "SMSPool", null, Logger.INFO,groupId);
						
						if("N".equals(api.getStopFlag()))
						{
							//res = api.executeApi();
							smsResponse = api.sendSmsViaTCP();
							//smsResponse = api.getResponseStr();
							
						    sendFlag = APIHandler.getSMSStatusFlag(smsResponse, smsProviderName);
						
							smsData = new ArrayList<String>();
							
							smsData.add(groupId); //groupId 0
							smsData.add(""+insertResult); //Id 1
							smsData.add(smsResponse == null ? "": smsResponse); //response 2
							smsData.add(sendFlag == null ? "": sendFlag); //sendFlag 3
							
							if(smsResponse == null || (smsResponse.equals("")))
						    {	
							
								smsData.add("F"); // apistatus 4
							}
							else
							{

								smsData.add("S");  // apiStatus 4
							}
							
							smsData.add(userId); //updatedBy 5
							smsData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId 6
							
							int updateResult = -1;
							
							try
							{
								updateResult = integContrl.updateSMSTCPIntegration(smsData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateSMSTCPIntegration", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log("smsResponse  TCP:" + smsResponse+":"+"updateResult :"+ updateResult , "SMSPool.java", "SMSPool", null, Logger.DEBUG, groupId);
						
						}
						else
						{
							Logger.log("SMS call stopped for smsUniqueId :"+smsUniqueId+": due to stopFlag :" + api.toString()+":" , "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);	
						}
					}
					else
					{
						Logger.log("Integartion is stopped for smsUniqueId :"+smsUniqueId+": due to issues :"+ api.toString()+":", "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while sending sms via tcp channel for provider :"+smsProviderName+": providerId :"+smsProviderId+": smsUniqueId :"+smsUniqueId+":", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
				}	
				
				Logger.log("smsResponse  TCP:" + smsResponse+":", "SMSPool.java", "SMSPool", null, Logger.DEBUG, groupId);
	
				//to write statusFlag Update logic or should we write it in ApiHandler itself
				sendFlag = APIHandler.getSMSStatusFlag(smsResponse, smsProviderName);		
				
				//return smsResponse;
			}
			else if(smsUniqueId > 0 && !("AU".equals(groupId) || "IAU".equals(groupId) || "DTBK".equals(groupId) || "DTBU".equals(groupId) || "DTBT".equals(groupId))) //else if(smsUniqueId > 0)
			{
				String URLString = null;
				
							
				int smsResult = -1;
		
				if(smsProviderDtls != null && smsProviderDtls.size() > 0)
				{
					String smsPostingURL = ((String[])smsProviderDtls.get(0))[3];
					String smsUserId = ((String[])smsProviderDtls.get(0))[1];
					String smsUserPassword = ((String[])smsProviderDtls.get(0))[2];
					String smsResponseURL = ((String[])smsProviderDtls.get(0))[5];
					smsProviderId = ((String[])smsProviderDtls.get(0))[6];
					smsProviderName = ((String[])smsProviderDtls.get(0))[0];
		
					String smsUdh = "0";
					String dlr_mask = "19";
					String dlr_url = smsResponseURL+smsUniqueId; //smsId;
		
					if(smsProviderName.contains("Karix"))
			        {
			            URLString = "&key=" + RGUtil.urlEncoder(smsUserPassword) + "&dest=" + RGUtil.urlEncoder(smsTo) + "&send=" + RGUtil.urlEncoder(smsFrom) + "&text=" + RGUtil.urlEncoder(smsText);
			        }
					else if(smsProviderName.equalsIgnoreCase("ValueFirst_International") || smsProviderName.equalsIgnoreCase("ValueFirst_India"))
					{
						URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&to=" + RGUtil.urlEncoder(smsTo.replace("-","")) + "&udh=" + smsUdh + "&from=" + RGUtil.urlEncoder(smsFrom) + "&text=" + RGUtil.urlEncoder(smsText) + "&dlr-mask=" + RGUtil.urlEncoder(dlr_mask) + "&dlr-url=" + RGUtil.urlEncoder(dlr_url);
					}
					else if(smsProviderName.equalsIgnoreCase("MyCoolSms"))
					{
						URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&function=" + RGUtil.urlEncoder("sendSms")+ "&message=" + RGUtil.urlEncoder(smsText) + "&number=" + RGUtil.urlEncoder(smsTo.replace("-","")) + "&senderid=" + RGUtil.urlEncoder(smsFrom) + "&callbackurl=" + RGUtil.urlEncoder(smsResponseURL);
					}
					else if(smsProviderName.equalsIgnoreCase("Anchor_Mobile") || smsProviderName.equalsIgnoreCase("Maple_Leaf_Mobile"))
					{
						URLString = "cid=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&shortmessage=" + RGUtil.urlEncoder(smsText) + "&destnumber=" + RGUtil.urlEncoder(smsTo.replace("-",""));
					}
					else if(smsProviderName.equalsIgnoreCase("DoveSoft"))
					{
							URLString = "&user=" + RGUtil.urlEncoder(smsUserId) + "&key=" + RGUtil.urlEncoder(smsUserPassword) + "&mobile=" + RGUtil.urlEncoder(smsTo) + "&message=" + RGUtil.urlEncoder(smsText);
					}
					else if(smsProviderName.equalsIgnoreCase("netCORE"))
					{
							URLString = "&username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&to=" + RGUtil.urlEncoder(smsTo) + "&text=" + RGUtil.urlEncoder(smsText);
					}
					else if(smsProviderName.equalsIgnoreCase("ALFARDAN"))
					{
						URLString = "user=" + RGUtil.urlEncoder(smsUserId) + "&pwd=" + RGUtil.urlEncoder(smsUserPassword) + "&mobileno=" + RGUtil.urlEncoder(smsTo) + "&msgtext=" + RGUtil.urlEncoder(smsText);
					}
					else if(smsProviderName.equalsIgnoreCase("GupShup"))
					{
						if(!"".equals(smsTo) && null != smsTo && !smsTo.startsWith("91") && "IFR".equals(groupId))
						{
							if(smsTo.indexOf("-") > -1)
							{
								try
								{
									smsTo = "00"+smsTo.split("-")[0]+smsTo.split("-")[1];
								}
								catch(Throwable t)
								{
									Logger.log("Error occurred in apending zero : " + smsTo, "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
								}
							}
						}
							
						URLString = "method=SendMessage&send_to="+ RGUtil.urlEncoder(smsTo) +"&msg="+RGUtil.urlEncoder(smsText)+"&msg_type=TEXT&userid="+RGUtil.urlEncoder(smsUserId)+"&auth_scheme=plain&password=" + RGUtil.urlEncoder(smsUserPassword) + "&v=1.1&format=text";
					}
					else if(smsProviderName.equalsIgnoreCase("BATELCO"))
		        	{
		        		URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&from=" + RGUtil.urlEncoder(smsFrom) + "&to=" + RGUtil.urlEncoder("00"+smsTo.replace("-", "")) + "&text=" + RGUtil.urlEncoder(smsText);
					}
					else if(smsProviderName.equalsIgnoreCase("BATELCO_BH"))
		        	{
		        		URLString = "&to=" + RGUtil.urlEncoder("00"+smsTo.replace("-", "")) + "&text=" + RGUtil.urlEncoder(smsText);
					}
					else if(smsProviderName.equalsIgnoreCase("AXIOM")) 
					{
		        		//call integration to send SMS via AXIOM	
		        		responseArr = sendSMSViaAxiom(groupId, smsId, smsTo, smsText, smsProviderName, smsUserId, smsUserPassword, smsPostingURL, smsResponseURL, eventId);
					}
		            else
		            {
		                URLString = "username=" + RGUtil.urlEncoder(smsUserId) + "&password=" + RGUtil.urlEncoder(smsUserPassword) + "&to=" + RGUtil.urlEncoder(smsTo) + "&udh=" + smsUdh + "&from=" + RGUtil.urlEncoder(smsFrom) + "&text=" + RGUtil.urlEncoder(smsText) + "&dlr-mask=" + RGUtil.urlEncoder(dlr_mask) + "&dlr-url=" + RGUtil.urlEncoder(dlr_url);
		            }
		
					Logger.log("URLString : " + URLString + "\nsmsProviderId :" + smsProviderId+ "\nsmsProviderName :" + smsProviderName, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		
					try
					{
						if(!smsProviderName.equalsIgnoreCase("AXIOM")) 
							responseArr = postURLSMS(smsPostingURL,URLString,groupId);
					}
					catch(Throwable t)
					{
						Logger.log("Error occurred in postURLSMS", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
					}
				}
				else
				{
					Logger.log("No sms provider details found for sms provider id " + smsProviderId +"\tsmsProviderName:" + smsProviderName, "SMSPool.java", "SMSPool", null, Logger.CRITICAL, groupId);
				}
		
				if(smsProviderName.equalsIgnoreCase("netCORE"))
				{
					String smsResultRes = checkSmsQueryBackResponse(responseArr[2], groupId);
					
					if("1".equals(smsResultRes))
					{
						responseArr[2] = "SMSSent" + "~" +responseArr[2];
					}
				}
				if(responseArr.length > 1 && (responseArr[2].contains("SMSSent")
										  || responseArr[2].contains("Platform Accepted")
										  || responseArr[2].contains("Sent.")
										  || responseArr[2].contains("\"success\":true\")")
										  || responseArr[2].contains("00 Successful Send")
										  || responseArr[2].contains("0: Accepted for delivery")
										  || responseArr[2].contains(",Send Successful")
										  || responseArr[2].contains("sent")))
				{
					sendFlag = "Y";
				}
				else
				{
					sendFlag = "F";
				}	
				
				Logger.log("Response for mobile no " + smsTo + " : " + responseArr[0] + " " + responseArr[1] + " " + responseArr[2] + "\nSms pool id : " + smsResult, "SMSPool.java", "SMSPool", null, Logger.INFO,groupId);
		
			
				/* Sms_pool add End*/
		
				smsResponse = responseArr[2];
			}
			else if("AU".equals(groupId) || "IAU".equals(groupId)) 
			{
				try 
				{
					AUBankIntegration auBankIntegration = new AUBankIntegration();
					
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(groupId);
					reqData.add(smsTo);
					reqData.add(smsText);
					
					smsResponse = auBankIntegration.sendSMS(reqData);
					
					if("Success".equalsIgnoreCase(smsResponse))
					{
						sendFlag = "Y";
					}
					
					Logger.log("final responseSMS : " + smsResponse + "\n sendFlag : " + sendFlag + "\n smsTo : " + smsTo + "\n smsUniqueId : " + smsUniqueId, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getting AU sendSMS ", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
				}
			}
			else if(smsUniqueId > 0 && ("DTBK".equals(groupId) || "DTBU".equals(groupId) || "DTBT".equals(groupId))) 
			{
				try 
				{
					DTBIntegration dtbInt = new DTBIntegration();
					
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(groupId);
					reqData.add(userId);
					reqData.add(smsTo);
					reqData.add(smsText);
					
					smsResponse = dtbInt.dtbSMSIntegration(reqData);
					
					if("Success".equalsIgnoreCase(smsResponse))
					{
						sendFlag = "Y";
					}
					
					Logger.log("final responseSMS : " + smsResponse + "\n sendFlag : " + sendFlag + "\n smsTo : " + smsTo + "\n smsUniqueId : " + smsUniqueId, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getting dtbSMSIntegration ", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("SMS api not called as failed to insert data in SMSPool", "SMSPool.java", "SMSPool", null, Logger.CRITICAL, groupId);
			}
		}
		
		if(smsUniqueId > 0)
		{		
			int updResult = -1;
			try
			{
				updResult = rgUser.updateSmsPool(smsResponse, ""+smsUniqueId, ("".equals(sendFlag) ? "F" : sendFlag), groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling updateGenesysResponseData", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
			}
			Logger.log("SMS Response update result :"+updResult+":", "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		}
		
		return sendFlag; //smsResponse
	}
	
	public String sendInstantEOTP(String smsId,String smsTo, String mailTo, String smsText, String subject, String groupId, String eventId, String rpId,String otpType,String homePhoneNo,String deliveryModeType, String otpOption)// change params to arraylist
	{
		//eotp integration start
		Logger.log("smsTo :"+ smsTo + " mailTo :"+ mailTo + " subject : "+subject+" deliveryModeType :"+deliveryModeType+" oOption"+otpOption+"homePhoneNo : "+homePhoneNo +"oType :" +otpType, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		
		Integrations integrations = new Integrations();
		
		////integrationFlag~status~firstName~lastName
		String response1 = "";
		
		if("ICA".equals(groupId) && (homePhoneNo != null  && !"".equals(homePhoneNo)))// && subject.contains("IVR_PHONE")))
			homePhoneNo  = "1"+homePhoneNo;
		
		ArrayList<String> reqData = new ArrayList<String>();
		
		reqData.add(groupId);
		reqData.add("EOTP_CREATE");
		reqData.add(smsId);
		reqData.add(smsTo.replaceAll("-", ""));
		reqData.add(mailTo);
		reqData.add("C");//action
		reqData.add("ICICI");//sender name
		reqData.add("");//enteredOtp
		reqData.add(homePhoneNo);//homePhoneNo
		
		String deliveryMode = "",deliveryAddress = "";
		
		Logger.log("smsTo :"+ smsTo + " mailTo :"+ mailTo + " subject : "+subject+" deliveryModeType :"+deliveryModeType+" oOption :"+otpOption +"homePhoneNo :"+homePhoneNo, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			
		if((smsTo != null && !"".equals(smsTo) && deliveryModeType.equalsIgnoreCase("EOTP_SMS")))
		{
			if (!"IM".equals(otpOption) && !"IP".equals(otpOption)) 
			{
				Logger.log("oOption :"+ otpOption + " smsTo :"+ smsTo + "homePhoneNo :"+homePhoneNo, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
				
				if(smsTo.startsWith("91"))
				{
					deliveryMode = deliveryMode + "SMS" + "|";
				}
				else
				{
					deliveryMode = deliveryMode + "ISD_SMS"+ "|";
				}	
				
				deliveryAddress = deliveryAddress + smsTo.replaceAll("-", "") + "|";
			
			}
		
			if("IM".equals(otpOption))
			{
				deliveryMode = ""; // Reset to blank
				deliveryAddress="";
				
				deliveryMode = deliveryMode + "IVR"+ "|";
				deliveryAddress = deliveryAddress + smsTo.replaceAll("-", "") + "|";
				Logger.log("smsTo :"+ smsTo + " deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryModeType+" deliveryAddress :"+deliveryAddress +"oOption :"+otpOption, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			}	
			
			if("IP".equals(otpOption) && (homePhoneNo != null && !"".equals(homePhoneNo)))
			{
				deliveryMode = ""; // Reset to blank
				deliveryAddress="";
				
				deliveryMode = deliveryMode + "IVR"+ "|";
				deliveryAddress = deliveryAddress + homePhoneNo.replaceAll("-", "") + "|";
				Logger.log("homePhoneNo :"+ homePhoneNo + " deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryModeType+" deliveryAddress :"+deliveryAddress +"oOption :"+otpOption, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			}
			Logger.log("smsTo :"+ smsTo + " homePhoneNo :"+homePhoneNo+" deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryAddress+" deliveryAddress :"+deliveryModeType +"oOption :"+otpOption, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		}
		 
		if(mailTo != null && !"".equals(mailTo) && smsTo != null && !"".equals(smsTo) && deliveryModeType.equalsIgnoreCase("EOTP_SMS_MAIL"))
		{	
			if(smsTo.startsWith("91"))
			{
				deliveryMode = deliveryMode + "SMS" + "|" + "EMAIL"+ "|";
			}
			else
			{
				deliveryMode = deliveryMode + "ISD_SMS"+ "|" + "EMAIL"+ "|";
			}	
			
			deliveryAddress = deliveryAddress + smsTo.replaceAll("-", "") + "|" + mailTo + "|";	
			
			if("IM".equals(otpOption))
			{
				deliveryMode = "EMAIL"+ "|" + "IVR"+ "|";
				deliveryAddress = mailTo + "|" + smsTo.replaceAll("-", "") + "|";
				Logger.log("smsTo :"+ smsTo + " deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryAddress+" deliveryAddress :"+deliveryModeType, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			}	
			
			if("IP".equals(otpOption) && (homePhoneNo != null && !"".equals(homePhoneNo)))
			{
				deliveryMode = "EMAIL"+ "|" + "IVR"+ "|";
				deliveryAddress = mailTo + "|" + homePhoneNo.replaceAll("-", "") + "|";
				Logger.log("smsTo :"+ smsTo + " deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryAddress+" deliveryAddress :"+deliveryModeType, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			}
			
			Logger.log("smsTo :"+ smsTo + " deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryAddress+" deliveryAddress :"+deliveryModeType, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		}
		
		/*if((smsTo != null && !"".equals(smsTo) && subject.contains("IVR_MOBILE")))
		{
			deliveryMode = deliveryMode + "IVR"+ "|";
			deliveryAddress = deliveryAddress + smsTo.replaceAll("-", "") + "|";
			Logger.log("smsTo :"+ smsTo + " deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryAddress+" deliveryAddress :"+deliveryModeType, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		}
		
		if((homePhoneNo != null  && !"".equals(homePhoneNo) && subject.contains("IVR_PHONE")))
		{
			deliveryMode = deliveryMode + "IVR"+ "|";
			deliveryAddress = deliveryAddress + homePhoneNo.replaceAll("-", "") + "|";
			Logger.log("smsTo :"+ smsTo + " deliveryMode : "+deliveryMode+" deliveryModeType :"+deliveryAddress+" deliveryAddress :"+deliveryModeType, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		}*/
		
		Logger.log("final deliveryMode :"+ deliveryMode + " deliveryAddress :"+ deliveryAddress + " Type : "+otpType, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		
		reqData.add(deliveryMode.substring(0, deliveryMode.length() - 1));
		reqData.add(deliveryAddress.substring(0, deliveryAddress.length() - 1));
		reqData.add(otpType);
		reqData.add(otpOption);
			
		Logger.log("ep deliveryMode :"+ deliveryMode + " deliveryAddress : "+deliveryAddress + " reqData : "+reqData, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		
		response1 = integrations.EotpIntegration(reqData);

		Logger.log("EtpIntegration>> etp response :"+ response1, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);

		String eotpId = "",actCode = "",receviedOtp = "",status = "",integrationFlag = "";
		
		if(response1.indexOf("~") > -1)
		{
			String temp[] = response1.split("~", -1);
			
			integrationFlag = temp[0];
			
			if("Y".equals(integrationFlag))
			{
				eotpId =  temp[1] == null ? "" : temp[1];
				status = temp[2] == null ? "" : temp[2];
				actCode = temp[3] == null ? "" : temp[3];
			}
		}
		
		//eotp integration end	
		String otp_msg = "failed";
		if("Y".equals(integrationFlag))
		{
			if("000".equals(actCode))
			{
				otp_msg = "success";
			}
			else
			{
				otp_msg = "failed";
				eotpId = "-1";
			}

			if(!"".equals(receviedOtp))
			{
				ArrayList<String> userSMSData = new ArrayList<String>();
				
				com.api.remitGuru.component.domain.RGUser rgUser = new com.api.remitGuru.component.domain.RGUser();
				
				userSMSData.add(String.valueOf(receviedOtp));
				userSMSData.add(""+rpId);
				userSMSData.add(groupId);
				
				int otpResult = rgUser.updateOtpInOTPPool(userSMSData);
			}
		}
		Logger.log("eId>> :"+ eotpId, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		return eotpId;
		
	}
	
	public String[] sendSMSViaAxiom(String groupId, String smsId, String smsTo, String smsText, String smsProviderName, String smsUserId, String smsUserPassword, String smsPostingURL, String smsResponseURL, String eventId)
	{
		Integrations integrations = new Integrations();
		String[] responseArr = new String[3];
		
		ArrayList<String> reqData = new ArrayList<>();
		reqData.add(groupId);
		reqData.add(smsId);
		reqData.add(smsTo.replaceAll("-", ""));
		reqData.add(smsText);
		reqData.add(smsProviderName);
		reqData.add(smsUserId);
		reqData.add(smsUserPassword);
		reqData.add(smsPostingURL); // SMS_URL
		reqData.add(smsResponseURL); // SMS_DEPT_CODE
		
		Logger.log("smsTo :"+ smsTo + " reqData : "+reqData, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			
		if(smsTo != null && !smsTo.isEmpty() && smsText != null && !smsText.isEmpty())
		{
			
			// get event names, check if event id ends with _OTP_SMS 
			boolean isSMSForOTP = false;
			
			if (eventId != null && !eventId.isEmpty()) {
				Logger.log("Event ID found while sending OTP via AXIOM", "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
				EventController eventController = new EventController();
				try {
					ArrayList<String[]> eventMasterDetails = eventController.getEventMasterDetails(eventId, groupId);
					if (eventMasterDetails != null && !eventMasterDetails.isEmpty()) {
						// String[] temp = eventMasterDetails.get(0);
						String eventName = eventMasterDetails.get(0)[1];
						if (eventName.endsWith("_OTP_SMS")) {
							isSMSForOTP = true;
						}
					}
				} catch (Throwable e) {
					Logger.log("Error occurred while getting EventMasterDetails", "SMSPool.java", "SMSPool", e, Logger.INFO, groupId);
				}
			} else {
				Logger.log("Event ID not found while sending OTP via AXIOM", "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			}
			
			HashMap<String, String> responseMap = integrations.sentSMSViaAxiom(reqData, isSMSForOTP);		
			Logger.log("Response of send OTP via AXIOM : "+ responseMap, "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
			
			if(responseMap != null && !responseMap.isEmpty() && responseMap.containsKey("responsecode")) {
				 String responsecode =	responseMap.get("responsecode");
				 //String message =	responseMap.get("message"); 
				 if(responsecode.equals("00")) {
					 responseArr[2] = "sent";
				 } else {
					 responseArr[2] = "fail";
				 }
			} else {
				 responseArr[2] = "fail";
			}
		} else {
			responseArr[2] = "fail";
			Logger.log("Failed to send OTP via AXIOM ", "SMSPool.java", "SMSPool", null, Logger.INFO, groupId);
		}
		 
		return responseArr; 
	}
	
	public static String getCharacterDataFromElement(Element e,String groupId) 
	{
		String val = "";
		try
		{
			Node child = e.getFirstChild();
			if (child instanceof CharacterData) 
			{
				CharacterData cd = (CharacterData) child;
				val = cd.getData();
				//return cd.getData();
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error calling getCharacterDataFromElement", "SMSPool.java", "SMSPool", t, Logger.CRITICAL, groupId);
		}
		return val;
	}
	
	public static String checkSmsQueryBackResponse(String serviceResponse,String groupId)
	{
		String result = "";

		try 
		{
			if("SCB".equals(groupId))
				serviceResponse = serviceResponse.replaceAll("<!DOCTYPE RESULT SYSTEM 'https://bulkpush.mytoday.com/BulkSms/BulkSmsRespV1.01.dtd'>","");
			
			DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();

			DocumentBuilder db = dbf.newDocumentBuilder();
			InputSource is = new InputSource();
			is.setCharacterStream(new StringReader(serviceResponse));

			Document doc = db.parse(is);
			NodeList nodes = doc.getElementsByTagName("MID");

			if (nodes.getLength() > 0)
			{
				Element element = (Element) nodes.item(0);

				try
				{
					result = element.getAttribute("ID").trim();
				}
				catch(Exception ex)
				{
					Logger.log("Error while fetching result", "SMSPool.java", "SMSPool", ex, Logger.CRITICAL,groupId);
				}
			}
	    }
		catch(Throwable t)
		{
			Logger.log("Error calling checkSmsQueryBackResponse", "SMSPool.java", "SMSPool", t, Logger.CRITICAL,groupId);
		}
		return result; 
	}
	
	/**
	 * This main method is to start the daemon
	 *
	 */
	public static void main(String [] args)
	{
		while(true)
		{
			try
			{
				SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
				java.util.Date currdt = new java.util.Date();

				String datetime = bartDateFormat.format(currdt);

				Logger.log("Daemon started from main at : " + datetime, "SMSPool.java", "SMSPool", null, Logger.INFO);

				SMSPool sms = new SMSPool();
				
				String argument = "";

				if(args != null && args.length > 0)
				{
					Logger.log("args [] : " + args, "SMSPool.java", "SMSPool", null, Logger.INFO);

					try
					{
						argument = args[0];
					}
					catch(Throwable t)
					{
						Logger.log("Some error occured while creating input param : "+t, "SMSPool.java", "SMSPool", t, Logger.CRITICAL);
					}
				}
				
				//GroupController group = new GroupController();

				//ArrayList groupList = group.getActiveGroupList(args[0]);

				//if(groupList != null && groupList.size() > 0)
				//{
					//for(int i=0; i<groupList.size(); i++)
					//{
						//String[] grpArr = (String[])groupList.get(i);			
				
				String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
				
				if(null != argument && !"".equals(argument))
				{
					activeGroupIds = argument;
				}
				
				if(!activeGroupIds.equals(""))
				{
					String [] grpArr = activeGroupIds.split(",");
					for(int i=1 ; i < grpArr.length; i++)
					{
						Logger.log(i + " : Daemon Started main for Group Id : " + (String)grpArr[i], "SMSPool.java", "SMSPool", null, Logger.INFO, (String)grpArr[i]);
						sms.generateSMS((String)grpArr[i]);
						Logger.log(i + " : Daemon End main for Group Id : " + (String)grpArr[i], "SMSPool.java", "SMSPool", null, Logger.INFO, (String)grpArr[i]);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in starting main SMS Daemon ", "SMSPool.java", "SMSPool", t, Logger.CRITICAL);
			}

			//code for delay
			try
			{
				Logger.log("inside delay main code()", "SMSPool.java", "SMSPool", null, Logger.INFO);
				int interval = Integer.parseInt(EnvProperties.getValue("SMS_DELAY"));
				Logger.log("inside delay main code() interval : " + interval, "SMSPool.java", "SMSPool", null, Logger.INFO);
				Logger.log("Thread Sleep", "SMSPool.java", "SMSPool", null, Logger.INFO);

				Thread.sleep(1000*interval);
				Logger.log("Thread main Activated", "SMSPool.java", "SMSPool", null, Logger.INFO);
			}
			catch(Exception e)
			{
				Logger.log("SMSPool.java :  main() : Error Exception : ", "SMSPool.java", "SMSPool", e, Logger.CRITICAL);
			}
			//end code for delay
		}// end of while
	}
	
	public void run() {
		

		while(true)
		{
			Logger.log("SMS Daemon started with Sleep", "SMSPool.java", "SMSPool", null, Logger.INFO);
			//code for delay
			try
			{
				Logger.log("inside delay code()", "SMSPool.java", "SMSPool", null, Logger.INFO);
				int interval = Integer.parseInt(EnvProperties.getValue("SMS_DELAY"));
				Logger.log("inside delay code() interval : " + interval, "SMSPool.java", "SMSPool", null, Logger.INFO);
				Logger.log("Thread Sleep", "SMSPool.java", "SMSPool", null, Logger.INFO);

				Thread.sleep(1000*interval);
				Logger.log("Thread Activated", "SMSPool.java", "SMSPool", null, Logger.INFO);
			}
			catch(Exception e)
			{
				Logger.log("SMSPool.java :  main() : Error Exception : ", "SMSPool.java", "SMSPool", e, Logger.CRITICAL);
			}
			//end code for delay
			
			try
			{
				SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
				java.util.Date currdt = new java.util.Date();

				String datetime = bartDateFormat.format(currdt);

				Logger.log("Daemon started at : " + datetime, "SMSPool.java", "SMSPool", null, Logger.INFO);

				SMSPool sms = new SMSPool();
				//GroupController group = new GroupController();

				//ArrayList groupList = group.getActiveGroupList(args[0]);

				//if(groupList != null && groupList.size() > 0)
				//{
					//for(int i=0; i<groupList.size(); i++)
					//{
						//String[] grpArr = (String[])groupList.get(i);

				String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";

				if(!activeGroupIds.equals(""))
				{
					String [] grpArr = activeGroupIds.split(",");
					for(int i=1 ; i < grpArr.length; i++)
					{
						Logger.log(i + " : Daemon Started for Group Id : " + (String)grpArr[i], "SMSPool.java", "SMSPool", null, Logger.INFO, (String)grpArr[i]);
						sms.generateSMS((String)grpArr[i]);
						Logger.log(i + " : Daemon End for Group Id : " + (String)grpArr[i], "SMSPool.java", "SMSPool", null, Logger.INFO, (String)grpArr[i]);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in starting SMS Daemon ", "SMSPool.java", "SMSPool", t, Logger.CRITICAL);
			}

			
		}// end of while
	
	}
	
	
	class InstantSMSThread extends Thread{
		
		private String smsId = "", smsTo = "", smsFrom = "", smsText = "", smsProviderId = "", smsProviderName = "", groupId = "", userId = "", eventId = "";
		
		public InstantSMSThread(String smsId,String smsTo,String smsFrom,String smsText,String smsProviderId,String smsProviderName,String groupId,String userId, String eventId)
        {
			this.smsId = smsId;
			this.smsTo = smsTo; 
			this.smsFrom = smsFrom;
			this.smsText = smsText;
			this.smsProviderId = smsProviderId;
			this.smsProviderName = smsProviderName;
			this.groupId = groupId;
			this.userId = userId;
			this.eventId = eventId;		
        }	

		@Override
		public void run() {
			SMSPool instantSMSPool = new SMSPool();
			Logger.log("Activating InstantSMSThread","InstantSMSThread.java","InstantSMSThread",null,Logger.INFO, groupId);
			
			String sendFlag = instantSMSPool.sendInstantSms(smsId,smsTo,smsFrom,smsText,smsProviderId,smsProviderName,groupId,userId, eventId, "THREAD");
			
			Logger.log("Done InstantSMSThread : " + sendFlag + " smsId : "+ smsId+ " smsTo : " + smsTo + " smsFrom : "+ smsFrom	+ " smsProviderId  : "+ smsProviderId + " smsProviderName : "+ smsProviderName + " groupId : " + groupId + " userId : " +userId,"InstantSMSThread.java","InstantSMSThread",null,Logger.INFO, groupId);
		}
		
	}
}

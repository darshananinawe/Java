package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.YesBankEncryptDecrypt;

public class YesBankCallbackService {
	
	public void updateRemitterStatus(String groupId, String data) 
	{
		Map<String, String> parsedResponse = new HashMap<String, String>();

		String decRequestBody = "",content = "",status = "";
		try
		{
			decRequestBody = generateDecryptedBody(groupId,data);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling encryptedrequestBody " , "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		if(null != decRequestBody && !"".equals(decRequestBody))
			content = decRequestBody;
		
		try 
		{
			parsedResponse = parseJSONResponse(content, groupId);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while parsing updateRemitterStatus response ", "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("updateRemitterStatus parsedResponse : " + parsedResponse , "YesBAnkCallBackService.java", "YesBAnkCallBackService", null, Logger.INFO,groupId);
		
		String res = "",errorMessage="",statusCode="",subStatus="",subStatusCode="",remitterid= "",partnerid = "";
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			partnerid = parsedResponse.get("partnerid") == null ? ""  : parsedResponse.get("partnerid");
			remitterid = parsedResponse.get("remitterid") == null ? ""  : parsedResponse.get("remitterid");
			statusCode = parsedResponse.get("statuscode") == null ? ""  : parsedResponse.get("statuscode");
			status = parsedResponse.get("status") == null ? ""  : parsedResponse.get("status");
			subStatus = parsedResponse.get("substatus") == null ? ""  : parsedResponse.get("substatus");
			subStatusCode = parsedResponse.get("substatuscode") == null ? ""  : parsedResponse.get("substatuscode");
			
			if(null != remitterid && !"".equals(remitterid))
			{
			 // logic to update kyc status	
			}
		}
	}
	
	public void updateConfirmPayinStatus(String groupId, String data) 
	{
		Map<String, String> parsedResponse = new HashMap<String, String>();

		String decRequestBody = "",content = "",status = "";
		try
		{
			decRequestBody = generateDecryptedBody(groupId,data);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling generateDecryptedBody " , "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		if(null != decRequestBody && !"".equals(decRequestBody))
			content = decRequestBody;
		
		try 
		{
			parsedResponse = parseJSONResponse(content, groupId);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while parsing updateConfirmPayinStatus response ", "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("updateConfirmPayinStatus parsedResponse : " + parsedResponse , "YesBAnkCallBackService.java", "YesBAnkCallBackService", null, Logger.INFO,groupId);
		
		String res = "",errorMessage="",payinamount="",payintransactionreference="",timestamp="",remitterid= "",partnerid = "";
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			partnerid = parsedResponse.get("partnerid") == null ? ""  : parsedResponse.get("partnerid");
			remitterid = parsedResponse.get("remitterid") == null ? ""  : parsedResponse.get("remitterid");
			payinamount = parsedResponse.get("payinamount") == null ? ""  : parsedResponse.get("payinamount");
			payintransactionreference = parsedResponse.get("payintransactionreference") == null ? ""  : parsedResponse.get("spayintransactionreferencetatus");
			timestamp = parsedResponse.get("timestamp") == null ? ""  : parsedResponse.get("timestamp");
			
			if(null != remitterid && !"".equals(remitterid))
			{
			 // logic to update payin status	
			}
		}
	}
	
	public void updatePayinRejectedStatus(String groupId, String data) 
	{
		Map<String, String> parsedResponse = new HashMap<String, String>();

		String decRequestBody = "",content = "",status = "";
		try
		{
			decRequestBody = generateDecryptedBody(groupId,data);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling generateDecryptedBody " , "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		if(null != decRequestBody && !"".equals(decRequestBody))
			content = decRequestBody;
		
		try 
		{
			parsedResponse = parseJSONResponse(content, groupId);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while parsing updatePayinRejectedStatus response ", "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("updatePayinRejectedStatus parsedResponse : " + parsedResponse , "YesBAnkCallBackService.java", "YesBAnkCallBackService", null, Logger.INFO,groupId);
		
		String res = "",errorMessage="",payinamount="",payintransactionreference="",timestamp="",remitterid= "",partnerid = "",subStatus = "",subStatusCode = "";
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			partnerid = parsedResponse.get("partnerid") == null ? ""  : parsedResponse.get("partnerid");
			remitterid = parsedResponse.get("remitterid") == null ? ""  : parsedResponse.get("remitterid");
			payinamount = parsedResponse.get("payinamount") == null ? ""  : parsedResponse.get("payinamount");
			payintransactionreference = parsedResponse.get("payintransactionreference") == null ? ""  : parsedResponse.get("spayintransactionreferencetatus");
			timestamp = parsedResponse.get("timestamp") == null ? ""  : parsedResponse.get("timestamp");
			subStatus = parsedResponse.get("substatus") == null ? ""  : parsedResponse.get("substatus");
			subStatusCode = parsedResponse.get("substatuscode") == null ? ""  : parsedResponse.get("substatuscode");
			
			if(null != remitterid && !"".equals(remitterid))
			{
			 // logic to update payin reject status	
			}
		}
	}
	
	public void updateTCSAmount(String groupId, String data) 
	{
		Map<String, String> parsedResponse = new HashMap<String, String>();

		String decRequestBody = "",content = "",status = "";
		try
		{
			decRequestBody = generateDecryptedBody(groupId,data);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling generateDecryptedBody " , "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		if(null != decRequestBody && !"".equals(decRequestBody))
			content = decRequestBody;
		
		try 
		{
			parsedResponse = parseJSONResponse(content, groupId);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while parsing updateTCSAmount response ", "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		
		Logger.log("updateTCSAmount parsedResponse : " + parsedResponse , "YesBAnkCallBackService.java", "YesBAnkCallBackService", null, Logger.INFO,groupId);
		
		String res = "",errorMessage="",payinamount="",payintransactionreference="",timestamp="",remitterid= "",partnerid = "";
		String tcscheckid = "",panno = "", principalinr = "",tcsamount = "",panAadharLinkStatus = "",specifiedPersonUS206Ab206Cca = "";
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			partnerid = parsedResponse.get("partnerid") == null ? ""  : parsedResponse.get("partnerid");
			remitterid = parsedResponse.get("remitterid") == null ? ""  : parsedResponse.get("remitterid");
			tcscheckid = parsedResponse.get("tcscheckid") == null ? ""  : parsedResponse.get("tcscheckid");
			payinamount = parsedResponse.get("payinamount") == null ? ""  : parsedResponse.get("payinamount");
			principalinr = parsedResponse.get("principalinr") == null ? ""  : parsedResponse.get("principalinr");
			tcsamount = parsedResponse.get("tcsamount") == null ? ""  : parsedResponse.get("tcsamount");
			panAadharLinkStatus = parsedResponse.get("panAadharLinkStatus") == null ? ""  : parsedResponse.get("panAadharLinkStatus");
			specifiedPersonUS206Ab206Cca = parsedResponse.get("specifiedPersonUS206Ab206Cca") == null ? ""  : parsedResponse.get("specifiedPersonUS206Ab206Cca");
			
			if(null != remitterid && !"".equals(remitterid))
			{
			 // logic to update payin status	
			}
		}
	}
	
	public void updatePayinRefundStatus(String groupId, String data) 
	{
		Map<String, String> parsedResponse = new HashMap<String, String>();

		String decRequestBody = "",content = "",status = "";
		try
		{
			decRequestBody = generateDecryptedBody(groupId,data);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling generateDecryptedBody " , "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		if(null != decRequestBody && !"".equals(decRequestBody))
			content = decRequestBody;
		
		try 
		{
			parsedResponse = parseJSONResponse(content, groupId);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while parsing updateRefundStatus response ", "YesBAnkCallBackService.java", "YesBAnkCallBackService", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("updateRefundStatus parsedResponse : " + parsedResponse , "YesBAnkCallBackService.java", "YesBAnkCallBackService", null, Logger.INFO,groupId);
		
		String res = "",errorMessage="",payinamount="",payintransactionreference="",timestamp="",remitterid= "",partnerid = "",subStatus = "",subStatusCode = "";
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			partnerid = parsedResponse.get("partnerid") == null ? ""  : parsedResponse.get("partnerid");
			remitterid = parsedResponse.get("remitterid") == null ? ""  : parsedResponse.get("remitterid");
			payinamount = parsedResponse.get("payinamount") == null ? ""  : parsedResponse.get("payinamount");
			payintransactionreference = parsedResponse.get("payintransactionreference") == null ? ""  : parsedResponse.get("spayintransactionreferencetatus");
			timestamp = parsedResponse.get("timestamp") == null ? ""  : parsedResponse.get("timestamp");
			subStatus = parsedResponse.get("substatus") == null ? ""  : parsedResponse.get("substatus");
			subStatusCode = parsedResponse.get("substatuscode") == null ? ""  : parsedResponse.get("substatuscode");
			
			if(null != remitterid && !"".equals(remitterid))
			{
			 // logic to update payin reject status	
			}
		}
	}
	
	private Map<String, String> parseJSONResponse(String jsonString ,String groupId)
	{
		ArrayList<String> regData =new ArrayList<String>();
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		JSONObject jsonObject = null;
		try 
		{
			jsonObject = new JSONObject(jsonString);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling ParseJSONResponse", "API_Integrations.java", "YES_BANK_Integrations", t, Logger.CRITICAL, groupId);
		}

		Logger.log("webserviceResponse: "+jsonString+"\n jsonObject : "+jsonObject.toString(), "API_Integrations.java", "YES_BANK_Integrations",null, Logger.INFO);	

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(jsonString);
		Map<String,String> responseHm = trjsonp.readJSONRequestData(reqData);	
		
		return responseHm;
	}
	
	private String generateDecryptedBody(String groupId, String encryptedBody) 
	{
		String decryptedData = "";
		
		try 
		{
			JSONObject object = new JSONObject(encryptedBody);

			String content = object.has("content") ? object.getString("content") : "";
			
			YesBankEncryptDecrypt yesEncDec = new YesBankEncryptDecrypt();
			decryptedData = yesEncDec.decryptData(content);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in generateEncryptedBody ", "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", t, Logger.CRITICAL, groupId);
		}
		
		return decryptedData;
	}
}

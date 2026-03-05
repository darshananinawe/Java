package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.YesBankIntegrationsController;

public class YesBankIntegrations {

	static String token = "token";
	static String readTimedOut = "readTimeOut";
	static String connectionTimedOut = "connectionTimeOut";
	static String apiBaseUrl = "baseUrl";
		
	private String getPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			IntegrationsController intCntrl = new IntegrationsController();
		
			HashMap<String,String> propMap = intCntrl.getApiPropDetails(groupId,"GET_ACCESS_TOKEN");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails for getting propName :" + propName ,"API_Integrations.java", "GET_ACCESS_TOKEN", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}
	
	public Map<String,String> saveRemitter(ArrayList<String> reqData)
	{
		String groupId = "",apiName = "",userId="",loginId="",apiStatus="",status = "F";
		
		Map<String, String> parsedResponse = new HashMap<String, String>();
		
		groupId = (String) reqData.get(0) == null ? "" : (String) reqData.get(0);
		userId = (String) reqData.get(1) == null ? "" : (String) reqData.get(1);
		
		apiName = "SAVE_REMITTER"; 
	 
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("EotpIntegration api handler : " + api.toString(), "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
		
		RGUserController  usrCntrl = new RGUserController();
        ArrayList<String[]> result = new ArrayList<String[]>();
		
        try
        {
            loginId = usrCntrl.getLoginId(groupId,userId);
        }
        catch(Throwable t)
        {
            Logger.log( "4003 Error in getLoginId()  ", "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL,groupId);
        }
        
        try
        {
            result  = usrCntrl.getSenderDetails(groupId,loginId,userId);
        }
        catch(Throwable t)
        {
            Logger.log( "4003 Error in getSenderCIFDetails()  ", "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL,groupId);
        }
        
        String firstName="",middleName="",lastName="",dob="",incomeName="420000",homePhoneNo = "" ,address1 = "", address2 = "",cityCode="",pan="ACYPC7626G",stateCode="",prfId="",profCode="",cntry = "", pin = "",mobile="" , email= "", custId = "",gender = "" ;

        if(result != null && result.size() > 0)
        {
        	String [] temp    = (String [])result.get(0); 
            
        	firstName        =  temp[0]  == null ? "" : temp[0];
        	middleName       =  temp[1]  == null ? "" : temp[1];
        	lastName         =  temp[2]  == null ? "" : temp[2];
        	dob         	 =  temp[4]  == null ? "" : temp[4];
        	mobile           =  temp[7]  == null ? "" : temp[7];
            homePhoneNo      =  temp[34]  == null ? "" : temp[34];
        	email            =  temp[5]  == null ? "" : temp[5];
            address1         =  temp[8]  == null ? "" : temp[8];
            address2         =  temp[20]  == null ? "" : temp[20];
            cityCode         =  temp[9]  == null ? "" : temp[9];
            stateCode        =  temp[10]  == null ? "" : temp[10];
            cntry            =  temp[12]  == null ? "" : temp[12];
            pin              =  temp[11]  == null ? "" : temp[11];
            incomeName       =  temp[45]  == null ? "420000" : temp[45];
            profCode         =  temp[47]  == null ? "" : temp[47]; 
            gender			 =  temp[3]  == null ? "M" : temp[3]; 
            
        }
        
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setConnectionTimeOut(5000);
			api.setReadTimeOut(5000);
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getLoginId()  ", "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);		
			
			Logger.log("SAVE_REMITTER_Integrations api handler : " + api.toString() + " reqPropertyMap :" +reqPropertyMap, "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(userId);//userId
			reqValueList.add(firstName);
			reqValueList.add(lastName);
			reqValueList.add(middleName);
			reqValueList.add(dob);
			reqValueList.add(mobile.split("-")[1]);
			reqValueList.add(homePhoneNo);
			reqValueList.add(email);
			reqValueList.add(address1);
			reqValueList.add(address2);
			reqValueList.add(cityCode);
			reqValueList.add(stateCode);
			reqValueList.add(cntry);
			reqValueList.add(pin);
			reqValueList.add(pan);
			reqValueList.add(incomeName);
			reqValueList.add(profCode);
			reqValueList.add(gender);
			
			api.setReqValueList(reqValueList);
			
			String res = "",errorMessage="",statusCode="",micrositeUrl="",subStatus="",subStatusCode="";

			api.setRequestBodyData();
			
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(groupId);	//0 groupId
			insData.add(userId);	//1 userId
			insData.add(api.getRequestBody());		//2 request
			insData.add("P");		//3 request
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //4-createdUlId 

			YesBankIntegrationsController intgCntrl = new YesBankIntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertSaveRemitDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertSaveRemitDetails tfData : " + insData, "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(" insertResult :" + insertResult , "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);

			String encryptedrequestBody = "";
			try
			{
				encryptedrequestBody = generateEncryptedBody(groupId,api.getRequestBody());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			if(null != encryptedrequestBody && !"".equals(encryptedrequestBody))
				api.setRequestBody(encryptedrequestBody.toString().trim());
			
			Logger.log("latest : getRequestBody() :" + api.getRequestBody()+":", "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
			
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag "+api.getStopFlag(), "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("EOTPIntegration Daemon is stopped "+ api.toString(), "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);	
				}
			}
			Logger.log("SAVE_REMITTER_Integrations Response : " + res , "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
			
			if(null != res && !"".equals(res))
			{
				String decRequestBody = "";
				try
				{
					decRequestBody = generateDecryptedBody(groupId,res);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				if(null != decRequestBody && !"".equals(decRequestBody))
					res = decRequestBody;
				
				try 
				{
					parsedResponse = parseJSONResponse(res, groupId);
					
				} 
				catch (Throwable t) 
				{
					Logger.log("Error while parsing SAVE_REMITTER_Integrations response ", "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
				
				if(null != parsedResponse && parsedResponse.size() > 0)
				{
					errorMessage = parsedResponse.get("errormessage") == null ? ""  : parsedResponse.get("errormessage");
					statusCode = parsedResponse.get("statuscode") == null ? ""  : parsedResponse.get("statuscode");
					micrositeUrl = parsedResponse.get("micrositeurl") == null ? ""  : parsedResponse.get("micrositeurl");
					apiStatus = parsedResponse.get("status") == null ? ""  : parsedResponse.get("status");
					subStatus = parsedResponse.get("substatus") == null ? ""  : parsedResponse.get("substatus");
					subStatusCode = parsedResponse.get("substatuscode") == null ? ""  : parsedResponse.get("substatuscode");
					
					if(!"".equals(apiStatus))
						status="S";
					else
						status="F";
				}
				
				Logger.log("errorMessage  :" + errorMessage +"statusCode :"+statusCode +"micrositeUrl :" + micrositeUrl + "apiStatus :"+apiStatus, "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData = new ArrayList<String>();

					insData.add(groupId);	//0
					insData.add(""+insertResult);	//1
					insData.add(res);				//2
					insData.add(status);			//3
					insData.add(apiStatus);			//4			
					insData.add(statusCode);		//5	
					insData.add(subStatus);			//6	
					insData.add(subStatusCode);		//7	
					insData.add(micrositeUrl);		//8
					insData.add(errorMessage);		//9
					insData.add(userId);			//10
					insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11-updatedUlId 

					try
					{
						updateResult = intgCntrl.updateSaveRemitDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSaveRemitDetails data : " + insData, "API_Integrations.java", "SAVE_REMITTER_Integrations", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log(" updateResult :" + updateResult , "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
					
				}
			}
			
			parsedResponse.put(apiStatus, apiStatus);
			
			Logger.log("apiStatus :" + apiStatus + "Response :"+res , "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("SAVE_REMITTER_Integrations Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
		}
		
		Logger.log("Final Return Result :" + api.getIntgCallFlag() +"~"+status + "~" + apiStatus, "API_Integrations.java", "SAVE_REMITTER_Integrations", null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	private String generateEncryptedBody(String groupId, String requestBody) 
	{
		String encryptedData = "";
		JSONObject jsonObj = new JSONObject();
		
		try 
		{
			YesBankEncryptDecrypt yesEncDec = new YesBankEncryptDecrypt();
			encryptedData = yesEncDec.encryptData(requestBody);
			
			jsonObj.put("content", encryptedData);
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in generateEncryptedBody ", "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", t, Logger.CRITICAL, groupId);
		}
		
		return jsonObj.toString();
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

	public HashMap<String,String> getRemitterStatus(ArrayList<String> reqData)
	{
		String groupId = "",apiName = "",userId="",loginId="",mobileNo = "",status = "F",apiStatus ="";
		
		groupId = (String) reqData.get(0) == null ? "" : (String) reqData.get(0);
		userId = (String) reqData.get(1) == null ? "" : (String) reqData.get(1);
		HashMap<String, String> parsedResponse = new HashMap<String, String>();

		
		apiName = "GET_REMITTER_STATUS"; 
	 
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("GET_REMITTER_STATUS_Integrations api handler : " + api.toString(), "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
		
		RGUserController  usrCntrl = new RGUserController();
        ArrayList<String[]> result = new ArrayList<String[]>();
		   
        
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setConnectionTimeOut(5000);
			api.setReadTimeOut(5000);
			
			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getLoginId()  ", "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			
			api.setReqPropertyMap(reqPropertyMap);		
			
			Logger.log("GET_REMITTER_STATUS_Integrations api handler : " + api.toString() + " reqPropertyMap :" +reqPropertyMap, "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(userId);//userId
			
			api.setReqValueList(reqValueList);
			
			String res = "",errorMessage="",statusCode="",micrositeUrl="";

			api.setRequestBodyData();
			
			String plainRequest = api.getRequestBody();
			String encryptedrequestBody = "";
			try
			{
				encryptedrequestBody = generateEncryptedBody(groupId,api.getRequestBody());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			if(null != encryptedrequestBody && !"".equals(encryptedrequestBody))
				api.setRequestBody(encryptedrequestBody.toString().trim());
			
			Logger.log("latest : getRequestBody() :" + api.getRequestBody()+":", "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
			
			if("N".equals(api.getStopFlag()))
			{
				Logger.log("Inside getStopFlag "+api.getStopFlag(), "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
				
				res = api.executeApi();
			}
			else
			{
				Logger.log("GET_REMITTER_STATUS_Integrations  is stopped "+ api.toString(), "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);	
			}
			
			Logger.log("GET_REMITTER_STATUS_Integrations Response : " + res , "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
			
			
			if(null != res && !"".equals(res))
			{
				String decRequestBody = "";
				try
				{
					decRequestBody = generateDecryptedBody(groupId,res);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				if(null != decRequestBody && !"".equals(decRequestBody))
					res = decRequestBody;
				
				try 
				{
					parsedResponse = parseJSONResponse(res, groupId);
					
				} 
				catch (Throwable t) 
				{
					Logger.log("Error while parsing GET_REMITTER_STATUS_Integrations response ", "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" GET_REMITTER_STATUS_Integrations parsedResponse : " + parsedResponse , "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
				
				if(null != parsedResponse && parsedResponse.size() > 0)
				{
					errorMessage = parsedResponse.get("errormessage") == null ? ""  : parsedResponse.get("errormessage");
					statusCode = parsedResponse.get("statuscode") == null ? ""  : parsedResponse.get("statuscode");
					micrositeUrl = parsedResponse.get("micrositeurl") == null ? ""  : parsedResponse.get("micrositeurl");
					apiStatus = parsedResponse.get("status") == null ? ""  : parsedResponse.get("status");
				}
				
				Logger.log("errorMessage  :" + errorMessage +"statusCode :"+statusCode +"micrositeUrl :" + micrositeUrl + "apiStatus :"+apiStatus, "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
				
				ArrayList<String> insData = new ArrayList<String>();

				int updateResult = -1;
				YesBankIntegrationsController intgCntrl = new YesBankIntegrationsController();

				if(null != res && !"".equals(res))
				{
					insData.add(groupId); //0
					insData.add(plainRequest); //1
					insData.add(res);				//2				
					insData.add(userId);			//3
					insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5-updatedUlId 

					try
					{
						updateResult = intgCntrl.updateRemitterStatusDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSaveRemitDetails data : " + insData, "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log(" updateResult :" + updateResult , "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
					
				}
			}
			
			parsedResponse.put("apiStatus", apiStatus);
			parsedResponse.put("micrositeUrl", micrositeUrl);
			parsedResponse.put("statusCode", statusCode);
			parsedResponse.put("errorMessage", errorMessage);
			
			Logger.log("apiStatus :" + apiStatus + "Response :"+res , "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("EOTP Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
		}
		
		Logger.log("Final Return Result :" + api.getIntgCallFlag() +"~"+status + "~" +apiStatus, "API_Integrations.java", "GET_REMITTER_STATUS_Integrations", null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public  HashMap<String,String> createTransaction(ArrayList<String> reqData)
	{
		String groupId = "",apiName = "",userId="",rgtn="",sendAmount="",recvAccNo="",bankRoutingNo="",recvBankSwiftCode="",recvBankAddress="",recvCountry="",recvBankName="",receiverName="",receiverId="",recvCurrency="",senderName="",purposeOfTxn="",recvAmount="";
		String	loginId="",apiStatus="",status = "F";
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();

		groupId = (String) reqData.get(0) == null ? "" : (String) reqData.get(0);
		userId = (String) reqData.get(1) == null ? "" : (String) reqData.get(1);
		rgtn = (String) reqData.get(2) == null ? "" : (String) reqData.get(2);
		senderName = (String) reqData.get(3) == null ? "" : (String) reqData.get(3);
		sendAmount = (String) reqData.get(4) == null ? "" : (String) reqData.get(4);
		recvCurrency = (String) reqData.get(5) == null ? "" : (String) reqData.get(5);
		purposeOfTxn = (String) reqData.get(6) == null ? "" : (String) reqData.get(6);
		receiverId = (String) reqData.get(7) == null ? "" : (String) reqData.get(7);
		receiverName = (String) reqData.get(8) == null ? "" : (String) reqData.get(8);
		recvBankName = (String) reqData.get(9) == null ? "" : (String) reqData.get(9);
		recvAccNo = (String) reqData.get(10) == null ? "" : (String) reqData.get(10);
		recvCountry = (String) reqData.get(11) == null ? "" : (String) reqData.get(11);
		recvBankAddress = (String) reqData.get(12) == null ? "" : (String) reqData.get(12);
		recvBankSwiftCode = (String) reqData.get(13) == null ? "" : (String) reqData.get(13);
		bankRoutingNo = (String) reqData.get(14) == null ? "" : (String) reqData.get(14);

		
		apiName = "CREATE_TRANSACTION"; 
	 
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("CREATE_TRANSACTION_Integrations api handler : " + api.toString(), "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
		
		RGUserController  usrCntrl = new RGUserController();
        ArrayList<String[]> result = new ArrayList<String[]>();
		
        try
        {
            loginId = usrCntrl.getLoginId(groupId,userId);
        }
        catch(Throwable t)
        {
            Logger.log( "4003 Error in getLoginId()  ", "API_Integrations.java", "CREATE_TRANSACTION_Integrations", t, Logger.CRITICAL,groupId);
        }        
        
        
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setConnectionTimeOut(5000);
			api.setReadTimeOut(5000);
			

			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getLoginId()  ", "API_Integrations.java", "CREATE_TRANSACTION_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);		
			
			Logger.log("CREATE_TRANSACTION_Integrations api handler : " + api.toString() + " reqPropertyMap :" +reqPropertyMap, "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(rgtn);//userId
			reqValueList.add(userId);//userId
			reqValueList.add(senderName);
			reqValueList.add(sendAmount);
			reqValueList.add(recvCurrency);
			reqValueList.add(purposeOfTxn);
			reqValueList.add(receiverId);
			reqValueList.add(receiverName);
			reqValueList.add(recvBankName);
			reqValueList.add(recvAccNo);
			reqValueList.add(recvCountry);
			reqValueList.add(recvBankAddress);
			reqValueList.add(recvBankSwiftCode);
			reqValueList.add(bankRoutingNo);
			
			
			api.setReqValueList(reqValueList);
			
			String res = "",errorMessage="",statusCode="",originatorid="",subStatus="",subStatusCode="";

			api.setRequestBodyData();
			ArrayList<String> insData = new ArrayList<String>();
			int insertResult = -1;
			
			insData.add(groupId);	//0 groupId
			insData.add(userId);	//1 userId
			insData.add(rgtn);	//2 rgtn
			insData.add(receiverId);	//3 nickname
			insData.add(api.getRequestBody());		//4 request
			insData.add("P");		//5 status
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6-createdUlId 

			YesBankIntegrationsController intgCntrl = new YesBankIntegrationsController();
			
			try
			{
				insertResult = intgCntrl.insertTxnDetails(insData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertTxnDetails tfData : " + insData, "API_Integrations.java", "CREATE_TRANSACTION_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(" insertResult :" + insertResult , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);

			Logger.log("plain request :" + api.getRequestBody() , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);

			String encryptedrequestBody = "";
			try
			{
				encryptedrequestBody = generateEncryptedBody(groupId,api.getRequestBody());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			if(null != encryptedrequestBody && !"".equals(encryptedrequestBody))
				api.setRequestBody(encryptedrequestBody.toString().trim());
			
			Logger.log("latest : getRequestBody() :" + api.getRequestBody()+":", "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
						
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					Logger.log("Inside getStopFlag "+api.getStopFlag(), "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
					
					res = api.executeApi();
				}
				else
				{
					Logger.log("CREATE_TRANSACTION_Integrations Daemon is stopped "+ api.toString(), "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);	
				}
			}
			Logger.log("CREATE_TRANSACTION_Integrations Response : " + res , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
			
			
			if(null != res && !"".equals(res))
			{
				String decRequestBody = "";
				try
				{
					decRequestBody = generateDecryptedBody(groupId,res);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				if(null != decRequestBody && !"".equals(decRequestBody))
					res = decRequestBody;
				
				Logger.log("plain response :" + res , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);

				try 
				{
					parsedResponse = parseJSONResponse(res, groupId);
					
				} 
				catch (Throwable t) 
				{
					Logger.log("Error while parsing CREATE_TRANSACTION_Integrations response ", "API_Integrations.java", "CREATE_TRANSACTION_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" EOTP parsedResponse : " + parsedResponse , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
				
				if(null != parsedResponse && parsedResponse.size() > 0)
				{
					errorMessage = parsedResponse.get("errormessage") == null ? ""  : parsedResponse.get("errormessage");
					statusCode = parsedResponse.get("statuscode") == null ? ""  : parsedResponse.get("statuscode");
					originatorid = parsedResponse.get("originatorid") == null ? ""  : parsedResponse.get("originatorid");
					apiStatus = parsedResponse.get("status") == null ? ""  : parsedResponse.get("status");
					subStatus = parsedResponse.get("substatus") == null ? ""  : parsedResponse.get("substatus");
					subStatusCode = parsedResponse.get("substatuscode") == null ? ""  : parsedResponse.get("substatuscode");
					
					if(!"".equals(apiStatus))
						status="S";
					else
						status="F";
				}
				
				Logger.log("errorMessage  :" + errorMessage +"statusCode :"+statusCode +"originatorid :" + originatorid + "apiStatus :"+apiStatus, "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{
					insData = new ArrayList<String>();
					
					insData.add(groupId);	//0
					insData.add(""+insertResult);	//1
					insData.add(res);				//2
					insData.add(status);			//3
					insData.add(apiStatus);			//4			
					insData.add(statusCode);		//5	
					insData.add(subStatus);			//6	
					insData.add(subStatusCode);		//7	
					insData.add(errorMessage);		//8
					insData.add(userId);			//9
					insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10-updatedUlId 

					try
					{
						updateResult = intgCntrl.updateTxnDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSaveRemitDetails data : " + insData, "API_Integrations.java", "CREATE_TRANSACTION_Integrations", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log(" updateResult :" + updateResult , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
					
				}

			}
			
			parsedResponse.put("apiStatus", apiStatus);
			parsedResponse.put("status", status);
			parsedResponse.put("statusCode", statusCode);
			parsedResponse.put("subStatus", subStatus);
			parsedResponse.put("subStatusCode", subStatusCode);
			parsedResponse.put("errorMessage", errorMessage);
			
			Logger.log("apiStatus :" + apiStatus + "Response :"+res , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("EOTP Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
		}
		
		Logger.log("Final Return Result :" + api.getIntgCallFlag() +"~"+status + "~" + apiStatus, "API_Integrations.java", "CREATE_TRANSACTION_Integrations", null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public  HashMap<String,String> checkTransactionStatus(ArrayList<String> reqData)
	{
		String groupId = "",apiName = "",userId="",rgtn="",receiverId="",loginId="",mobileNo = "",status = "F",apiStatus ="",substatus="";
		
		groupId = (String) reqData.get(0) == null ? "" : (String) reqData.get(0);
		userId = (String) reqData.get(1) == null ? "" : (String) reqData.get(1);
		rgtn = (String) reqData.get(2) == null ? "" : (String) reqData.get(2);
		receiverId = (String) reqData.get(3) == null ? "" : (String) reqData.get(3);
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		apiName = "CHECK_TRANSACTION_STATUS"; 
	 
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("CHECK_TRANSACTION_STATUS api handler : " + api.toString(), "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
		
		RGUserController  usrCntrl = new RGUserController();
        ArrayList<String[]> result = new ArrayList<String[]>();
		   
		ArrayList<String> insData = new ArrayList<String>();

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setConnectionTimeOut(5000);
			api.setReadTimeOut(5000);

			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getLoginId()  ", "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);		
			
			Logger.log("CHECK_TRANSACTION_STATUS_Integrations api handler : " + api.toString() + " reqPropertyMap :" +reqPropertyMap, "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(rgtn);//rgtn
			reqValueList.add(userId);//userId
			reqValueList.add(receiverId);//userId
			
			api.setReqValueList(reqValueList);
			
			String res = "",errorMessage="",statusCode="",substatuscode="";

			api.setRequestBodyData();
			
			String plainRequest = api.getRequestBody();
			
			String encryptedrequestBody = "";
			try
			{
				encryptedrequestBody = generateEncryptedBody(groupId,api.getRequestBody());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			if(null != encryptedrequestBody && !"".equals(encryptedrequestBody))
				api.setRequestBody(encryptedrequestBody.toString().trim());
			
			Logger.log("latest : getRequestBody() :" + api.getRequestBody()+":", "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
			
			if("N".equals(api.getStopFlag()))
			{
				Logger.log("Inside getStopFlag "+api.getStopFlag(), "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
				
				res = api.executeApi();
			}
			else
			{
				Logger.log("CHECK_TRANSACTION_STATUS_Integrations  is stopped "+ api.toString(), "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);	
			}
			
			Logger.log("CHECK_TRANSACTION_STATUS_Integrations Response : " + res , "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
						
			if(null != res && !"".equals(res))
			{
				String decRequestBody = "";
				try
				{
					decRequestBody = generateDecryptedBody(groupId,res);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				if(null != decRequestBody && !"".equals(decRequestBody))
					res = decRequestBody;
				
				try 
				{
					parsedResponse = parseJSONResponse(res, groupId);
					
				} 
				catch (Throwable t) 
				{
					Logger.log("Error while parsing CHECK_TRANSACTION_STATUS_Integrations response ", "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" CHECK_TRANSACTION_STATUS_Integrations parsedResponse : " + parsedResponse , "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
				
				if(null != parsedResponse && parsedResponse.size() > 0)
				{
					errorMessage = parsedResponse.get("errormessage") == null ? ""  : parsedResponse.get("errormessage");
					statusCode = parsedResponse.get("statuscode") == null ? ""  : parsedResponse.get("statuscode");
					substatus = parsedResponse.get("substatus") == null ? ""  : parsedResponse.get("substatus");
					substatuscode = parsedResponse.get("substatuscode") == null ? ""  : parsedResponse.get("substatuscode");
					apiStatus = parsedResponse.get("status") == null ? ""  : parsedResponse.get("status");
				}
				
				Logger.log("errorMessage  :" + errorMessage +"statusCode :"+statusCode +"statusCode :" + statusCode + "apiStatus :"+apiStatus, "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				YesBankIntegrationsController intgCntrl = new YesBankIntegrationsController();

				if(null != res && !"".equals(res))
				{
								
					insData.add(groupId);			//0
					insData.add(userId);			//1
					insData.add(rgtn);				//2
					insData.add(receiverId);		//3
					insData.add(plainRequest); //4
					insData.add(res);				//5
					insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5-updatedUlId 

					try
					{
						updateResult = intgCntrl.updateCheckTxnDetails(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSaveRemitDetails data : " + insData, "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log(" updateResult :" + updateResult , "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
					
				}
			}
			
			parsedResponse.put("apiStatus", apiStatus);
			parsedResponse.put("statusCode", statusCode);
			parsedResponse.put("errorMessage", errorMessage);
						
			Logger.log("apiStatus :" + apiStatus + "Response :"+res , "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("CHECK_TRANSACTION_STATUS_Integrations Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
		}
		
		Logger.log("Final Return Result :" + api.getIntgCallFlag() +"~"+status + "~" +apiStatus, "API_Integrations.java", "CHECK_TRANSACTION_STATUS_Integrations", null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	public String getAccessToken(String groupId ,String userId) 
	{
		String apiname = "GET_ACCESS_TOKEN", res = "",access_token="", status = "F", readTimeOut = "", connectionTimeOut = "", userName = "", password = "", grantType = "", expires_in = "";
		
		APIHandler api = new APIHandler(groupId, apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		Map<String, String> respResult = new HashMap<String, String>();
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", null, Logger.INFO,groupId);
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
	
			try
			{
				readTimeOut			= getPropVal(groupId,readTimedOut);
				connectionTimeOut	= getPropVal(groupId,connectionTimedOut);
				userName 			= getPropVal(groupId,"username");
				password 			= getPropVal(groupId,"password");
				grantType 			= getPropVal(groupId,"grantType");
			}
			catch (Throwable t) 
			{
				Logger.log("Error while getting prop values : ", "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n grantType : " + grantType,"API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", null, Logger.INFO, groupId);
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(groupId,apiBaseUrl),grantType));
			
			String userCredentials = userName + ":" + password;
			
			Base64Coder base64 = new Base64Coder();
			String basicAuth = new String(base64.encodeString(userCredentials));
			
			Logger.log("basicAuth :" + basicAuth+":", "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", null, Logger.CONF,groupId);
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Basic "+basicAuth);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", null, Logger.INFO,groupId);
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", null, Logger.INFO,groupId);
			
			if(!"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(res);						
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
										
					if(res.contains("access_token"))
					{		
						status = "S";
						 access_token = resultHM.get("access_token") == null ? "" :resultHM.get("access_token");				
						expires_in = resultHM.get("expires_in") == null ? "" :resultHM.get("expires_in");
						
						respResult.put("access_token", access_token);
						respResult.put("expires_in", expires_in);
					}
					else
					{
						String error = resultHM.get("Error") == null ? "" :resultHM.get("Error");
						respResult.put("error", error);
					}	
				}
				catch(Throwable t)
				{
					Logger.log("Error in parsing response : " + res, "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", t, Logger.CRITICAL,groupId);
				}
				
				//respResult.put("status", status);						
			}			
		}		

		Logger.log("acccessToken :" + access_token, "API_Integrations.java", "GET_ACCESS_TOKEN_Integrations", null, Logger.INFO,groupId);			
		
		return access_token;
	}
	
	public  HashMap<String,String> confirmPayoutNotification(ArrayList<String> reqData)
	{
		String groupId = "",apiName = "",userId="",rgtn="",transactionDate="",payoutRef="",loginId="",mobileNo = "",status = "F",apiStatus ="",substatus="";
		
		groupId = (String) reqData.get(0) == null ? "" : (String) reqData.get(0);
		rgtn = (String) reqData.get(1) == null ? "" : (String) reqData.get(1);
		userId = (String) reqData.get(2) == null ? "" : (String) reqData.get(2);
		transactionDate = (String) reqData.get(3) == null ? "" : (String) reqData.get(3);
		payoutRef = (String) reqData.get(4) == null ? "" : (String) reqData.get(4);
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		apiName = "CONFIRM_PAYOUT_NOTIFICATION"; 
	 
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("CONFIRM_PAYOUT_NOTIFICATION api handler : " + api.toString(), "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
		
		RGUserController  usrCntrl = new RGUserController();
        ArrayList<String[]> result = new ArrayList<String[]>();
		   
		ArrayList<String> insData = new ArrayList<String>();

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			api.setConnectionTimeOut(5000);
			api.setReadTimeOut(5000);
			

			String accessToken = "";
			try
	        {
	            accessToken = getAccessToken(groupId,userId);
	        }
	        catch(Throwable t)
	        {
	            Logger.log( "4003 Error in getLoginId()  ", "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", t, Logger.CRITICAL,groupId);
	        }
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);		
			
			Logger.log("CONFIRM_PAYOUT_NOTIFICATION_Integrations api handler : " + api.toString() + " reqPropertyMap :" +reqPropertyMap, "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(rgtn);//rgtn
			reqValueList.add(userId);//userId
			reqValueList.add(transactionDate);//transactionDate
			reqValueList.add(payoutRef);//payoutRef
			
			api.setReqValueList(reqValueList);
			
			String res = "",errorMessage="",statusCode="",substatuscode="",benefinciaryId="";

			api.setRequestBodyData();
			
			String plainRequest = api.getRequestBody();
			
			String encryptedrequestBody = "";
			try
			{
				encryptedrequestBody = generateEncryptedBody(groupId,api.getRequestBody());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			if(null != encryptedrequestBody && !"".equals(encryptedrequestBody))
				api.setRequestBody(encryptedrequestBody.toString().trim());
			
			Logger.log("latest : getRequestBody() :" + api.getRequestBody()+":", "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
			
			if("N".equals(api.getStopFlag()))
			{
				Logger.log("Inside getStopFlag "+api.getStopFlag(), "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
				
				res = api.executeApi();
			}
			else
			{
				Logger.log("CONFIRM_PAYOUT_NOTIFICATION_Integrations  is stopped "+ api.toString(), "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);	
			}
			
			Logger.log("CONFIRM_PAYOUT_NOTIFICATION_Integrations Response : " + res , "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
			
			
			if(null != res && !"".equals(res))
			{
				
				String decRequestBody = "";
				try
				{
					decRequestBody = generateDecryptedBody(groupId,res);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling encryptedrequestBody " , "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				if(null != decRequestBody && !"".equals(decRequestBody))
					res = decRequestBody;
				
				try 
				{
					parsedResponse = parseJSONResponse(res, groupId);
					
				} 
				catch (Throwable t) 
				{
					Logger.log("Error while parsing CONFIRM_PAYOUT_NOTIFICATION_Integrations response ", "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" CONFIRM_PAYOUT_NOTIFICATION_Integrations parsedResponse : " + parsedResponse , "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
				
				if(null != parsedResponse && parsedResponse.size() > 0)
				{
					errorMessage = parsedResponse.get("errormessage") == null ? ""  : parsedResponse.get("errormessage");
					statusCode = parsedResponse.get("statuscode") == null ? ""  : parsedResponse.get("statuscode");
					substatus = parsedResponse.get("substatus") == null ? ""  : parsedResponse.get("substatus");
					substatuscode = parsedResponse.get("substatuscode") == null ? ""  : parsedResponse.get("substatuscode");
					apiStatus = parsedResponse.get("status") == null ? ""  : parsedResponse.get("status");
					benefinciaryId = parsedResponse.get("benefinciaryid") == null ? ""  : parsedResponse.get("benefinciaryid");
				}
				
				Logger.log("errorMessage  :" + errorMessage +"statusCode :"+statusCode +"statusCode :" + statusCode + "apiStatus :"+apiStatus, "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
				
				int updateResult = -1;
				YesBankIntegrationsController intgCntrl = new YesBankIntegrationsController();

				if(null != res && !"".equals(res))
				{
								
					insData.add(groupId);			//0
					insData.add(userId);			//1
					insData.add(rgtn);				//2
					//insData.add("");		//3
					insData.add(plainRequest); //3
					insData.add(res);				//4
					insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5-updatedUlId 


					try
					{
						updateResult = intgCntrl.updatePaymentNotificationDtls(insData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSaveRemitDetails data : " + insData, "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log(" updateResult :" + updateResult , "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
					
				}
			}
			
			parsedResponse.put("apiStatus", apiStatus);
			parsedResponse.put("statusCode", statusCode);
			parsedResponse.put("errorMessage", errorMessage);
				
			Logger.log("apiStatus :" + apiStatus + "Response :"+res , "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
			
		}
		else
		{
			Logger.log("CONFIRM_PAYOUT_NOTIFICATION_Integrations Integartion is stopped due to issues " + api.toString() , "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
		}
		
		Logger.log("Final Return Result :" + api.getIntgCallFlag() +"~"+status + "~" +apiStatus, "API_Integrations.java", "CONFIRM_PAYOUT_NOTIFICATION_Integrations", null, Logger.INFO,groupId);
		
		return parsedResponse;
	}
	
	private HashMap<String, String> parseJSONResponse(String jsonString ,String groupId)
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
		HashMap<String,String> responseHm = trjsonp.readJSONRequestData(reqData);	
		
		return responseHm;
	}
}

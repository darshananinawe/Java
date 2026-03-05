package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.ViAmericaIntegrationController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.ViAmericaBeneficiaryRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaCountryRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnVerifyRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaUpdateSenderRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaUploadDocRequestDTO;
import com.api.remitGuru.webapi.entity.ViapagosRequestDTO;

public class ViAmericaIntegrations {

	static String baseUrl				= "baseUrl";
	static String viaChainId			= "chainId";
	static String readTimedOut			= "readTimeOut";
	static String connectionTimedOut	= "connectionTimeOut";
	static String viaApiKey				= "apiKey";

	private String getPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
			HashMap<String,String> propMap = viaQryCntrl.getApiPropDetails(groupId,"VIA_SIGNIN");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails for getting propName :" + propName ,"ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}
	
	private String getViapagosPropVal(String groupId, String propName) 
	{
		String propVal = "";
		
		try
		{		
			ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
			HashMap<String,String> propMap = viaQryCntrl.getApiPropDetails(groupId,"VIAPAGOS_LOGIN");
			
			if(null != propMap && propMap.size() > 0)
				propVal = (propMap.get(propName) == null ? "" : propMap.get(propName));
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getViapagosPropVal for getting propName :" + propName ,"ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		return propVal;
	}
	
	public Map<String, String> viaSignup(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "SIGNUP-ORIGINATORS-2", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "", useCookie = "", X_Client_Headers = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaSignup : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
						
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				X_Client_Headers 	= propMap.get("X_Client_Headers")	== null ? "" : propMap.get("X_Client_Headers");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n X_Client_Headers : " + X_Client_Headers ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
						
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			
			if(null != requestDto.getHeaderData() && requestDto.getHeaderData().size() > 0 && !"".equals(X_Client_Headers))
			{
				Map<String, String> headerMap = requestDto.getHeaderData();
								
				if(null != headerMap && headerMap.size() > 0)				
					X_Client_Headers = String.format(X_Client_Headers, (headerMap.get("Remote-Address") == null ? "" : headerMap.get("Remote-Address")),(headerMap.get("User-Agent") == null ? "" : headerMap.get("User-Agent")));
				
				reqPropertyMap.put("X-Client-Headers",X_Client_Headers);				
			}
			
			api.setReqPropertyMap(reqPropertyMap);
			
			if("".equals(requestDto.getLastName() == null ? "" : requestDto.getLastName()) && !"".equals(requestDto.getFirstName() == null ? "" : requestDto.getFirstName()))
			{
				String firstName = (requestDto.getFirstName() == null ? "" : requestDto.getFirstName()).trim();
				String lastName = "", middleName = "";
						
				String[] splitStr = firstName.split("\\s+");
				
				if(splitStr.length == 2)
				{
					firstName  = splitStr[0];
					lastName   = splitStr[1];
				}
				else if(splitStr.length == 3)
				{
					firstName  = splitStr[0];
					middleName = splitStr[1];
					lastName   = splitStr[2];
				}
				else if(splitStr.length == 4)
				{
					firstName  = splitStr[0] + " " + splitStr[1];
					middleName = splitStr[2];
					lastName   = splitStr[3];
				}
				else if(splitStr.length > 4)
				{
					String name = firstName;
					int start = name.indexOf(' ');
			        int end = name.lastIndexOf(' ');
			      
					if (start >= 0) 
					{
			        	firstName = name.substring(0, start);
			           	
						if (end > start)
			                middleName = name.substring(start + 1, end).replaceAll("\\s+", " ");
			            
						lastName = name.substring(end + 1, name.length());
			        } 
				}
				else
				{
					firstName = firstName;
				}
				
				requestDto.setMiddleName(middleName);
				requestDto.setLastName(lastName);
				requestDto.setFirstName(firstName);
			}
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add((requestDto.getFirstName()+" "+requestDto.getMiddleName()).trim()); //givenNames
			reqValueList.add(requestDto.getLastName());	//familyNames		
			reqValueList.add(requestDto.getEmailId());		//email
			reqValueList.add(requestDto.getPhone());		//phone
			reqValueList.add(requestDto.getDevicekey()); 	//devicekey			
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();
			ArrayList viaData 	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					api.setReqValueList(reqValueList);
					
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String cookieHeader = "", errMsg = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
					errMsg = tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "";
										
					if("success".equalsIgnoreCase(status))
						status = "S";
					else
						status = "F";
					
					respMap.put("status", status);
					respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					
					if("S".equalsIgnoreCase(status))
					{
						respMap.put("uuid", (String)tempRespMap.get("uuid") == null ? "" : (String)tempRespMap.get("uuid"));
						
						String MFA = (String)tempRespMap.get("MFA") == null ? "" : (String)tempRespMap.get("MFA");
						
						if(!"".equals(MFA))
						{
							reqData = new ArrayList();
							reqData.add(MFA);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("session", (String)tempRespMap.get("session") == null ? "" : (String)tempRespMap.get("session"));
						}
												
						MFA = (String)tempRespMap.get("mfa") == null ? "" : (String)tempRespMap.get("mfa");
						
						if(!"".equals(MFA))
						{
							reqData = new ArrayList();
							reqData.add(MFA);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							respMap.put("EventID", (String)tempRespMap.get("EventID") == null ? "" : (String)tempRespMap.get("EventID"));
							respMap.put("SetCookie", (String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie"));
							
							if(!"".equals((String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie")))
								cookieHeader = (String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie");
							else
								cookieHeader = (String)tempRespMap.get("Cookie") == null ? "" : (String)tempRespMap.get("Cookie");
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add((String)respMap.get("uuid") == null ? "" : (String)respMap.get("uuid"));	//8
				viaData.add((String)respMap.get("session") == null ? "" : (String)respMap.get("session")); //session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//id_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16
				viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));// 17
				viaData.add((String)respMap.get("EventID") == null ? "" : (String)respMap.get("EventID"));// 18
				viaData.add(cookieHeader);					// 19
				viaData.add(X_Client_Headers);				// 20
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				if("S".equalsIgnoreCase(status) || "User exist".equalsIgnoreCase(errMsg))
				{
					viaData = new ArrayList();
					
					viaData.add(requestDto.getGroupId());	//groupId	0	
					viaData.add(requestDto.getUserId());	//userId	1
					viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId	2
					viaData.add("");	//needID	3				
					viaData.add("");	//needKYC	4			
					viaData.add((String)respMap.get("uuid") == null ? "" : (String)respMap.get("uuid"));	//idSenderGlobal	5			
					viaData.add((String)respMap.get("EventID") == null ? "" : (String)respMap.get("EventID"));	//mfaEventID	6			
					viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));	//signupDone	7			
					viaData.add("");	//id_token	8		
					viaData.add("");	//access_token	9		
					viaData.add("");	//refresh_token	10		
					viaData.add("");	//expiryTokenDate	11		
					viaData.add("");	//mfaOptionId	12	
					viaData.add("");	//customerStatus	13	
					viaData.add("");	//isViaMobVerified	14
					viaData.add(cookieHeader == null ? "" : cookieHeader);		//cookieHeader	15
					viaData.add(X_Client_Headers == null ? "" : X_Client_Headers);	//X_Client_Headers	16
					
					try
					{
						updateResult = viaQryCntrl.updateViaDetailsInfo(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateViaDetailsInfo for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viaLogin(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_SIGNIN", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "", cookieHeader = "", useCookie = "", signupCookie = "", mfaOptionType = "", X_Client_Headers = "", isMigCustomer = "", senderUUID = "", idSenderGlobal = "", id_token = "", expTokenDate = "", mfaOptionId = "", customerStatus = "", needKYC = "", xClientHeaders = "", cookieHeaders = "";
		
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		requestDto.setSenderUUID("");
		requestDto.setViaIdToken("");
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			// check already logged in if yes the loggedout
			ArrayList userData = new ArrayList();
			
			try
			{
				userData = viaQryCntrl.getSenderDetails(requestDto.getUserId(), requestDto.getGroupId());
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: in calling getSenderDetails method for loginId : " + requestDto.getUserId(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL,requestDto.getGroupId());
			}
			
			if(userData.size() > 0 && userData != null)
			{
				for(int x = 0; x < userData.size(); x++) // loop for row
				{
					String [] temp = (String [])userData.get(x);
					
					requestDto.setViaIdToken(temp[14] == null ? "" :  temp[14]);
					requestDto.setEmailId(temp[9] == null ? "" :  temp[9]);
					
					senderUUID		= (temp[12] == null ? "" :  temp[12]).trim();
					isMigCustomer	= (temp[26] == null ? "" :  temp[26]).trim();
					idSenderGlobal	= (temp[16] == null ? "" :  temp[16]).trim();
					customerStatus	= (temp[27] == null ? "" :  temp[27]).trim();
					needKYC			= (temp[21] == null ? "" :  temp[21]).trim();
					cookieHeaders	= (temp[28] == null ? "" :  temp[28]).trim();
					xClientHeaders	= (temp[29] == null ? "" :  temp[29]).trim();
					
					respMap.put("senderUUID", (senderUUID == null ? "" : senderUUID).trim());
				}
			}

			if("null".equalsIgnoreCase(requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()))
				requestDto.setViaIdToken("");
			
			Logger.log("\n exist token : "+ requestDto.getViaIdToken(),"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != requestDto.getViaIdToken() && !"".equals(requestDto.getViaIdToken()))
			{
				try
				{			
					//respMap = viaSignout(requestDto);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling viaSignout for loginId : " + requestDto.getEmailId(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL,requestDto.getGroupId());
				}
				
				respMap.put("status", "S");
				respMap.put("idSenderGlobal", idSenderGlobal == null ? "" : idSenderGlobal);
				respMap.put("customerStatus", customerStatus == null ? "" : customerStatus);
				respMap.put("id_token", (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()).trim());
				respMap.put("access_token", "");
				respMap.put("refresh_token", "");
				respMap.put("loginId", (requestDto.getEmailId() == null ? "" : requestDto.getEmailId()).trim());
				respMap.put("needKYC", (needKYC == null ? "" : needKYC).trim());
				
				Logger.log("\n exist token response : "+ respMap,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
				return respMap;
			}
			
			respMap = new HashMap<String, String>();
			
			api.setReqMethod("POST");
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaLogin : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				mfaOptionType		= propMap.get("mfaOptionType")		== null ? "" : propMap.get("mfaOptionType"); //to get which details to b verified phone or email
				X_Client_Headers	= propMap.get("X_Client_Headers")	== null ? "" : propMap.get("X_Client_Headers");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString(),"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			//code for cookie header
			useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());
			List<String> cookieList = new ArrayList<String>();
			cookieList.add(useCookie == "" ? "false" : useCookie);
			
			api.setCookie(cookieList);
			
			if(!"".equals(cookieHeaders == null ? "" : cookieHeaders))
				signupCookie = cookieHeaders;
			else
				signupCookie = viaQryCntrl.getCookieDetails("SIGNUP-ORIGINATORS-2",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
			//code for cookie header ends
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n useCookie : " + useCookie + "\n api.getCookie() : " + api.getCookie() + "\n signupCookie : " + signupCookie + "\n X_Client_Headers : " + X_Client_Headers + "\n headerMap : " + requestDto.getHeaderData() + "\n cookieHeaders : " + cookieHeaders + "\n xClientHeaders : " + xClientHeaders,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "Avenues ORP/1.0.0");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
				
			if(!"".equals(xClientHeaders == null ? "" : xClientHeaders) && (xClientHeaders.toUpperCase().indexOf("COOKIE") > -1))
				X_Client_Headers = xClientHeaders;
			else if(!"".equals(xClientHeaders == null ? "" : xClientHeaders) && !(xClientHeaders.toUpperCase().indexOf("COOKIE") > -1))
			{
				Logger.log("\n in create cookie : " + " cookieHeaders : " + cookieHeaders + "\n xClientHeaders : " + xClientHeaders,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
				try
				{
					if(!"".equals(cookieHeaders == null ? "" : cookieHeaders))
					{
						org.json.JSONObject jsonObject = new org.json.JSONObject(xClientHeaders);
						
						jsonObject.put("Cookie", cookieHeaders);
						 
						if(null != jsonObject)
							xClientHeaders = (jsonObject.toString().trim());
					}
				}
				catch(Throwable t)
				{
					Logger.log( "4003 Error in xClientHeaders creating : " + cookieHeaders ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}	
				
				Logger.log("\n after create cookie : " + " xClientHeaders : " + xClientHeaders ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
				if(!"".equals(xClientHeaders == null ? "" : xClientHeaders) && (xClientHeaders.toUpperCase().indexOf("COOKIE") > -1))
					X_Client_Headers = xClientHeaders;
				else
				{
					if(null != requestDto.getHeaderData() && requestDto.getHeaderData().size() > 0 && !"".equals(X_Client_Headers))
					{
						Map<String, String> headerMap = requestDto.getHeaderData();
										
						if(null != headerMap && headerMap.size() > 0)				
							X_Client_Headers = String.format(X_Client_Headers,signupCookie, (headerMap.get("Remote-Address") == null ? "" : headerMap.get("Remote-Address")),(headerMap.get("User-Agent") == null ? "" : headerMap.get("User-Agent")));
						
						X_Client_Headers = X_Client_Headers.replace("\"Cookie\": \"\",", "");
					}
					else
					{
						X_Client_Headers = viaQryCntrl.getClientHeadersDetails("SIGNUP-ORIGINATORS-2",requestDto.getUserId(),requestDto.getGroupId());
						
						if("".equals(X_Client_Headers == null ? "" : X_Client_Headers) || !(X_Client_Headers.toUpperCase().indexOf("COOKIE") > -1))
							X_Client_Headers = viaQryCntrl.getClientHeadersDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId());
					}
				}
			}
			
			if(!"".equals(X_Client_Headers))
			{
				reqPropertyMap.put("X-Client-Headers",X_Client_Headers);
			}
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getEmailId() == null ? "" : requestDto.getEmailId());
			reqValueList.add(requestDto.getPassword() == null ? "" : requestDto.getPassword());
			reqValueList.add(requestDto.getDevicekey() == null ? "" : requestDto.getDevicekey());
			
			//login with uuid for migrated customer
			if((api.getRequestBody()).contains("uuid"))
			{
				if(requestDto.getUserId().startsWith("1111") && ("Y".equalsIgnoreCase(isMigCustomer) || "V".equalsIgnoreCase(isMigCustomer)))
					requestDto.setSenderUUID(senderUUID);
					
				reqValueList.add(requestDto.getSenderUUID() == null ? "" : requestDto.getSenderUUID());		
			}
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			//delete old signin api data
			try
			{
				int deleteResult = viaQryCntrl.deleteViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling deleteViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					api.setReqValueList(reqValueList);
					
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}

			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					if(res.toUpperCase().indexOf("MFA AUTHENTICATION IS REQUIRED") > -1)
					{						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						cookieHeader	= (String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie");
						String options	= (String)tempRespMap.get("options")	== null ? "" : (String)tempRespMap.get("options");
						
						org.json.JSONArray arrJson = new org.json.JSONArray(options);
						
						for(int i=0; i<arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

							if(mfaOptionType.equalsIgnoreCase((jsonProductObject.getString("type") == null ? "" : jsonProductObject.getString("type")).trim()))				
								mfaOptionId = (jsonProductObject.getString("id") == null ? "" : jsonProductObject.getString("id")).trim();
						}
						
						if(!"".equals(mfaOptionId))
						{
							status = "S";
							respMap.put("message", "OTP Sent");
						}
						else
						{
							status = "F";
							respMap.put("message", "OTP Send Failed");
						}
					}					
					else
					{						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						
						if("success".equalsIgnoreCase(status))
						{
							status = "S";
							respMap.put("id_token", (String)tempRespMap.get("id_token") == null ? "" : (String)tempRespMap.get("id_token"));
							respMap.put("access_token", (String)tempRespMap.get("access_token") == null ? "" : (String)tempRespMap.get("access_token"));
							respMap.put("refresh_token", (String)tempRespMap.get("refresh_token") == null ? "" : (String)tempRespMap.get("refresh_token"));
							
							customerStatus = tempRespMap.containsKey("customerStatus") ? (String)tempRespMap.get("customerStatus") : "";
							 
							id_token = (String)tempRespMap.get("id_token") == null ? "" : (String)tempRespMap.get("id_token");
							
							if("true".equalsIgnoreCase(useCookie))
							{
								Logger.log("api.getCookie() : " + api.getCookie(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
								
								if(null != api.getCookie())
								{
									cookieList = new ArrayList<String>();
									
									cookieList		= api.getCookie();
									cookieHeader	= cookieList.get(0) == null ? "" : cookieList.get(0);
								}
							}
							
							try 
							{
								if(null != id_token && !"".equals(id_token))
								{
									java.util.Base64.Decoder decoder = java.util.Base64.getUrlDecoder();
						            String[] parts = id_token.split("\\."); // split out the "parts" (header, payload and signature)
		
						            String payloadJson = new String(decoder.decode(parts[1]));
									
						            trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
									
									tempRespMap = new HashMap();
									reqData = new ArrayList();
									reqData.add(payloadJson);
									
									tempRespMap = trjsonp.readJSONRequestData(reqData);
									
									idSenderGlobal = (String)tempRespMap.get("custom:idSenderGlobal") == null ? "" : (String)tempRespMap.get("custom:idSenderGlobal");								
									String expToken = (String)tempRespMap.get("exp") == null ? "" : (String)tempRespMap.get("exp");
									
									long seconds = Long.valueOf(expToken);
									long millis = seconds * 1000;
									
									Date date = new Date(millis);
									
									//decrease token exp time
									Calendar cal = Calendar.getInstance();
									cal.setTime(date);
									
									if("IAU".equalsIgnoreCase(requestDto.getGroupId()))
										cal.add(Calendar.MINUTE, -5);
									else
										cal.add(Calendar.MINUTE, -3);
									
									date = cal.getTime();
									
									SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ENGLISH);
									sdf.setTimeZone(TimeZone.getTimeZone("IST"));
									expTokenDate = sdf.format(date);
								}
							} 
							catch (Throwable t) 
							{
								idSenderGlobal = "";
								Logger.log("Error in decoding JWT data : " , "ViAmericaIntegrations.java","ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL,requestDto.getGroupId());
							}
							
							respMap.put("idSenderGlobal", idSenderGlobal == null ? "" : idSenderGlobal);
							respMap.put("customerStatus", customerStatus == null ? "" : customerStatus);
						}
						else if("fail".equalsIgnoreCase(status))
						{
							status = "F";
							String mfa = (String)tempRespMap.get("mfa") == null ? "" : (String)tempRespMap.get("mfa");
							
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
							
							if(!"".equals(mfa == null ? "" : mfa))
							{
								tempRespMap = new HashMap();
								reqData = new ArrayList();
								reqData.add(mfa);
								
								tempRespMap = trjsonp.readJSONRequestData(reqData);
															
								respMap.put("EventID", (String)tempRespMap.get("EventID") == null ? "" : (String)tempRespMap.get("EventID"));
								respMap.put("SetCookie", (String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie"));
								
								if(!"".equals((String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie")))
									cookieHeader = (String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie");
							}
						}
						else if("SMS_MFA".equalsIgnoreCase(status))
						{
							status = "S";
							respMap.put("message", "OTP Sent");
							respMap.put("session", (String)tempRespMap.get("session") == null ? "" : (String)tempRespMap.get("session"));						
						}
						else
						{
							status = "F";
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						}
					}
					
					if("BLACK".equalsIgnoreCase(customerStatus)) //block black customer for transaction
					{
						respMap.put("status", "F");
						respMap.put("message", "BlACK customer");
					}
					else
					{
						respMap.put("status", status);
						respMap.put("expTokenDate", expTokenDate);					
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("".equals((cookieHeader == null ? "" : cookieHeader).trim()))
					cookieHeader = signupCookie.trim();
				
				respMap.put("loginId", (requestDto.getEmailId() == null ? "" : requestDto.getEmailId()).trim());
				respMap.put("needKYC", (needKYC == null ? "" : needKYC).trim());
								
				Logger.log("cookieHeader : " + cookieHeader, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add((String)respMap.get("session") == null ? "" : (String)respMap.get("session")); 		//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add((String)respMap.get("id_token") == null ? "" : (String)respMap.get("id_token")); 	//id_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add((String)respMap.get("access_token") == null ? "" : (String)respMap.get("access_token"));	// 16
				viaData.add((String)respMap.get("refresh_token") == null ? "" : (String)respMap.get("refresh_token"));	// 17
				viaData.add((String)respMap.get("idSenderGlobal") == null ? "" : (String)respMap.get("idSenderGlobal"));// 18
				viaData.add(expTokenDate); // 19 expiryTokenDate
				viaData.add(cookieHeader);	// 20 cookieHeader
				viaData.add(mfaOptionId);	// 21 mfaOptionId
				viaData.add((String)respMap.get("EventID") == null ? "" : (String)respMap.get("EventID"));// 22 mfaEventID
				viaData.add(X_Client_Headers);// 23 X_Client_Headers
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				/*if(!"".equals(cookieHeader))
				{
					viaData	= new ArrayList();
					
					viaData.add(requestDto.getGroupId());		// 0-groupId
					viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
					viaData.add(cookieHeader); 					// 2 
					
					try
					{
						int updCkResult = viaQryCntrl.updateCookieDetails(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateCookieDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}*/
				
				if("S".equalsIgnoreCase(status))
				{
					viaData = new ArrayList();
					
					viaData.add(requestDto.getGroupId());	//groupId	0	
					viaData.add(requestDto.getUserId());	//userId	1
					viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId	2
					viaData.add("");	//needID	3				
					viaData.add("");	//needKYC	4			
					viaData.add((String)respMap.get("idSenderGlobal") == null ? "" : (String)respMap.get("idSenderGlobal"));	//idSenderGlobal	5			
					viaData.add((String)respMap.get("EventID") == null ? "" : (String)respMap.get("EventID"));	//mfaEventID	6			
					viaData.add("");	//signupDone	7
					viaData.add((String)respMap.get("id_token") == null ? "" : (String)respMap.get("id_token")); 			//id_token 8
					viaData.add((String)respMap.get("access_token") == null ? "" : (String)respMap.get("access_token"));	//access_token 9
					viaData.add((String)respMap.get("refresh_token") == null ? "" : (String)respMap.get("refresh_token"));	//refresh_token 10
					viaData.add(expTokenDate);	// 11 expiryTokenDate
					viaData.add(mfaOptionId);	// 12 mfaOptionId
					viaData.add(customerStatus);	// 13 customerStatus
					viaData.add("");	//isViaMobVerified	14
					viaData.add(cookieHeader == null ? "" : cookieHeader);		//cookieHeader	15
					viaData.add(X_Client_Headers == null ? "" : X_Client_Headers);	//X_Client_Headers	16
					
					try
					{
						updateResult = viaQryCntrl.updateViaDetailsInfo(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateViaDetailsInfo for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viaGetRate(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_PAYOUTS", res = "", status = "", readTimeOut = "", connectionTimeOut = "", chainId = "", countryId = "", useCookie = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaGetRate : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaGetRate : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				countryId			= propMap.get("countryId")			== null ? "" : propMap.get("countryId");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),viaChainId), countryId));
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			try
			{
				int deleteResult = viaQryCntrl.deleteViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling deleteViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("exchangeRate") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						String[] jsonArr = null;
												
						for (int i=0; i<arrJson.length(); i++) //arrJson.length()
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

							if((String.valueOf(jsonProductObject.get("namePayout")) == null ? "" : String.valueOf(jsonProductObject.get("namePayout"))).toUpperCase().indexOf("INDUSIND BANK") > -1)
							{
								String conversionRate	= String.valueOf(jsonProductObject.get("exchangeRate"))	== null ? "0.0" : String.valueOf(jsonProductObject.get("exchangeRate"));
								String totalFee			= String.valueOf(jsonProductObject.get("fee"))			== null ? "" : String.valueOf(jsonProductObject.get("fee"));
								String minAmount		= String.valueOf(jsonProductObject.get("minAmount"))	== null ? "" : String.valueOf(jsonProductObject.get("minAmount"));
								String maxAmount		= String.valueOf(jsonProductObject.get("maxAmount"))	== null ? "" : String.valueOf(jsonProductObject.get("maxAmount"));
								String idPayer			= String.valueOf(jsonProductObject.get("idPayer"))	== null ? "" : String.valueOf(jsonProductObject.get("idPayer"));
								
								if(!"".equalsIgnoreCase(conversionRate))
									status = "S";
								else
									status = "F";
								
								respMap.put("status", status);
								respMap.put("conversionRate", conversionRate);
								respMap.put("totalFee", totalFee);
								respMap.put("minAmount", minAmount);
								respMap.put("maxAmount", maxAmount);
								respMap.put("idPayer", idPayer);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));					
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//id_token 11
				viaData.add((String)respMap.get("conversionRate") == null ? "" : (String)respMap.get("conversionRate"));// 12
				viaData.add((String)respMap.get("fee") == null ? "" : (String)respMap.get("fee"));  					// 13
				viaData.add((String)respMap.get("minAmount") == null ? "" : (String)respMap.get("minAmount"));  		// 14
				viaData.add((String)respMap.get("maxAmount") == null ? "" : (String)respMap.get("maxAmount"));  		// 15
				viaData.add("");							// 16
				viaData.add("");							// 17
				viaData.add((String)respMap.get("idPayer") == null ? "" : (String)respMap.get("idPayer"));				// 18
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viaVerifyPhone(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_VERIFICATION", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaVerification : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");						
			HashMap<String,String> propMap = new HashMap<String,String>();
						
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			//reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("x-api-key", propMap.get("apiKey") == null ? "ql2umkxb0k" : propMap.get("apiKey"));
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getSignupSession());
			reqValueList.add(requestDto.getOtp());
			reqValueList.add(requestDto.getEmailId());
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					api.setReqValueList(reqValueList);
					
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
					
					if("success".equalsIgnoreCase(status))
						status = "S";
					else
						status = "F";
					
					respMap.put("status", status);
					respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));					
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//id_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16
				viaData.add("");							// 17
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("S".equalsIgnoreCase(status))
				{
					viaData = new ArrayList();
					
					viaData.add(requestDto.getGroupId());	//groupId	0	
					viaData.add(requestDto.getUserId());	//userId	1
					viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId	2
					viaData.add("");	//needID	3				
					viaData.add("");	//needKYC	4			
					viaData.add("");	//idSenderGlobal	5			
					viaData.add("");	//mfaEventID	6			
					viaData.add("");	//signupDone	7			
					viaData.add("");	//id_token	8		
					viaData.add("");	//access_token	9		
					viaData.add("");	//refresh_token	10		
					viaData.add("");	//expiryTokenDate	11		
					viaData.add("");	//mfaOptionId	12	
					viaData.add("");	//customerStatus	13	
					viaData.add("Y");	//isViaMobVerified	14	
					viaData.add("");	//cookieHeader	15
					viaData.add("");	//X_Client_Headers	16
					
					try
					{
						updateResult = viaQryCntrl.updateViaDetailsInfo(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateViaDetailsInfo for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}


	//	Manage beneficiaries for a sender
	//	1. Add a new beneficiary for a specific sender 
	//	POST /:chainId/senders/:idSenderGlobal/recipients	- ADD_BENEFICIARY
	public Map<String, String> addBeneficiary(ViAmericaBeneficiaryRequestDTO requestDto) 
	{
		String apiname = "ADD_BENEFICIARY", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";
		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			// String stringWithPlaceHolder = "test String with placeholders {0} {1} {2} {3}";
			// String formattedStrin = java.text.MessageFormat.format(stringWithPlaceHolder, "place-holder-1", "place-holder-2", "place-holder-3", "place-holder-4");
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add((requestDto.getName() == null ? "" : requestDto.getName()).trim());
			reqValueList.add((requestDto.getLastName() == null ? "" : requestDto.getLastName()).trim());
			reqValueList.add((requestDto.getSecondLastName() == null ? "" : requestDto.getSecondLastName()).trim());
			reqValueList.add((requestDto.getPhone() == null ? "" : requestDto.getPhone()).trim());
			reqValueList.add((requestDto.getBirthDate() == null ? "" : requestDto.getBirthDate()).trim());
			reqValueList.add((requestDto.getAddressLine1() == null ? "" : requestDto.getAddressLine1()).trim());
			reqValueList.add((requestDto.getAddressLine2() == null ? "" : requestDto.getAddressLine2()).trim());
			reqValueList.add((requestDto.getCountryId() == null ? "" : requestDto.getCountryId()).trim());
			reqValueList.add((requestDto.getStateId() == null ? "" : requestDto.getStateId()).trim());
			reqValueList.add((requestDto.getCityName() == null ? "" : requestDto.getCityName()).trim());
			reqValueList.add((requestDto.getNickName() == null ? "" : requestDto.getNickName()).trim());
			reqValueList.add((requestDto.getRelationship() == null ? "" : requestDto.getRelationship()).trim());
			reqValueList.add((requestDto.getIntendedUseFounds() == null ? "" : requestDto.getIntendedUseFounds()).trim());
			reqValueList.add((requestDto.getRoutingNumber() == null ? "" : requestDto.getRoutingNumber()).trim());
			reqValueList.add((requestDto.getAccountNumber() == null ? "" : requestDto.getAccountNumber()).trim());
			reqValueList.add((requestDto.getAccountType() == null ? "" : requestDto.getAccountType()).trim());
						
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(res);
				
				tempRespMap = trjsonp.readJSONRequestData(reqData);
				
				if(null != tempRespMap && tempRespMap.containsKey("status"))
				{
					try
					{
						status	= (tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "").trim();
						String uid	= (tempRespMap.containsKey("uid") ? (String)tempRespMap.get("uid") : "").trim();
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("message", (tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "").trim());
						
						if(((tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "").trim().toUpperCase()).indexOf("ALREADY EXISTS") > -1)
						{
							String detailsErrors = (tempRespMap.containsKey("detailsErrors") ? (String)tempRespMap.get("detailsErrors") : "").trim();
							
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(detailsErrors);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);

							if(null != tempRespMap && tempRespMap.containsKey("uuid"))
							{
								if("".equals((uid == null ? "" : uid).trim()))
								{
									uid = (tempRespMap.containsKey("uuid") ? (String)tempRespMap.get("uuid") : "").trim();									
									requestDto.setRecipientuuid((tempRespMap.containsKey("uuid") ? (String)tempRespMap.get("uuid") : "").trim());
								}
							}
							
							//Map<String, String> respMapDel = deleteBeneficiary(requestDto); 
							
							//if(null != respMapDel && "S".equalsIgnoreCase(respMapDel.get("status") == null ? "" : respMapDel.get("status")))
							if(!"".equals(uid))
							{
								status = "S";
							}
						}
						
						respMap.put("status", status);
						respMap.put("uid", uid);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("validations") > -1)
				{
					try
					{
						String validations = (String)tempRespMap.get("validations") == null ? "" : (String)tempRespMap.get("validations");
						
						org.json.JSONArray arrJson = new org.json.JSONArray(validations);
						String[] jsonArr = null;
						String message = "";
						
						for (int i=0; i<arrJson.length(); i++) //arrJson.length()
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
	
							message	+= String.valueOf(jsonProductObject.get("message"))	== null ? "" : String.valueOf(jsonProductObject.get("message"))+",";
						}
						
						status = "F";
						respMap.put("status", status);
						
						if(!"".equals(message) && message.endsWith(",")) 
							message = message.substring(0,message.length()-1);
						
						respMap.put("message", message);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1 && false)
				{
					try
					{
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code	= String.valueOf(tempRespMap.get("code"))	== null ? "" : String.valueOf(tempRespMap.get("code"));
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}					
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add((String)respMap.get("uid") == null ? "" : (String)respMap.get("uid"));	// 18 recipientUuid
				viaData.add(requestDto.getNickName().toUpperCase());		// 19 nickName
				viaData.add(requestDto.getCountryId());		// 20 idCountry
				viaData.add(requestDto.getStateId());		// 21 stateOrigin
				viaData.add(requestDto.getReceiverCountry()); //22-receiverCountryCode 
				
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}


	//	2. When a second beneficiary is being added, we use a SMS token process that can be implemented using the following endpoints.
	//	POST /:chainId/security  - GENERATE_OTP	
	public Map<String, String> genrateOTP(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "GENERATE_OTP", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";
		
		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
						
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");			
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
//			reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken());

			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestDto.getEmailId());
			reqValueList.add(requestDto.getDevicekey());
			 			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getEmailId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("session") > -1)
				{
					try 
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String session	= String.valueOf(tempRespMap.get("session"))	== null ? "" : String.valueOf(tempRespMap.get("session"));
						String phone	= String.valueOf(tempRespMap.get("phone"))	== null ? "" : String.valueOf(tempRespMap.get("phone"));
						
						if ("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("session", session);
						respMap.put("phone", phone);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code	= String.valueOf(tempRespMap.get("code"))	== null ? "" : String.valueOf(tempRespMap.get("code"));
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	
	//	POST/:chainId/security/verification	 - VERIFY_OTP
	public Map<String, String> verifyOTP(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VERIFY_OTP", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
						
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestDto.getCurrentSession());
			reqValueList.add(requestDto.getOtp());
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getEmailId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				 
				if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code	= String.valueOf(tempRespMap.get("code"))	== null ? "" : String.valueOf(tempRespMap.get("code"));
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}


	//	3. After adding the beneficiary they can be managed using the following endpoints
	//	Update a recipient: 
	//	PUT /:chainId/senders/:idSenderGlobal/recipients/:recipientuuid - UPDATE_BENEFICIARY
	public Map<String, String> updateBeneficiary(ViAmericaBeneficiaryRequestDTO requestDto) 
	{
		String apiname = "UPDATE_BENEFICIARY", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");

			ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
			
			requestDto1.setGroupId(requestDto.getGroupId());
			requestDto1.setUserId(requestDto.getUserId());
			
			Map<String, String> loginResMap = viaLogin(requestDto1);
			
			if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
			{
				requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
				requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
				requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
			}
			else
			{
				String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
									
				respMap.put("status", "F");
				respMap.put("actualResponse", "");
				respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
				
				return respMap;
			}
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal(), requestDto.getRecipientuuid()));
						
						
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add((requestDto.getName() == null ? "" : requestDto.getName()).trim());
			reqValueList.add((requestDto.getLastName() == null ? "" : requestDto.getLastName()).trim());
			reqValueList.add((requestDto.getSecondLastName() == null ? "" : requestDto.getSecondLastName()).trim());
			reqValueList.add((requestDto.getPhone() == null ? "" : requestDto.getPhone()).trim());
			reqValueList.add((requestDto.getBirthDate() == null ? "" : requestDto.getBirthDate()).trim());
			reqValueList.add((requestDto.getAddressLine1() == null ? "" : requestDto.getAddressLine1()).trim());
			reqValueList.add((requestDto.getAddressLine2() == null ? "" : requestDto.getAddressLine2()).trim());
			reqValueList.add((requestDto.getCountryId() == null ? "" : requestDto.getCountryId()).trim());
			reqValueList.add((requestDto.getStateId() == null ? "" : requestDto.getStateId()).trim());
			reqValueList.add((requestDto.getCityName() == null ? "" : requestDto.getCityName()).trim());
			reqValueList.add((requestDto.getNickName() == null ? "" : requestDto.getNickName()).trim());
			reqValueList.add((requestDto.isFavorite()+"").trim());
			reqValueList.add((requestDto.getRoutingNumber()==null ? "":requestDto.getRoutingNumber()).trim());
			reqValueList.add((requestDto.getAccountNumber()==null ? "":requestDto.getAccountNumber()).trim());
			reqValueList.add((requestDto.getAccountType()==null ? "":requestDto.getAccountType()).trim());
			reqValueList.add((requestDto.getRelationship()==null ? "":requestDto.getRelationship()).trim());
			reqValueList.add((requestDto.getIntendedUseFounds()==null ? "":requestDto.getIntendedUseFounds()).trim());
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("validations", (String)tempRespMap.get("validations")); 
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}


	//	Delete - we do not really delete them, we just make them unavailable or the retrieve endpoint
	//	DELETE /:chainId/senders/:idSenderGlobal/recipients/:idRecipient  - DELETE_BENEFICIARY
	public Map<String, String> deleteBeneficiary(ViAmericaBeneficiaryRequestDTO requestDto) 
	{
		String apiname = "DELETE_BENEFICIARY", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("DELETE");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
		
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal(), requestDto.getRecipientuuid()));
						
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	
	//	1. Query the country: this will probably do not make sense under Indusind integration, and it shall be India (IND) always - however for vianex website it will be need it.
	//	GET /:chainId/countries/ - GET_COUNTRIES
	public Map<String, Object> getCountries(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "GET_COUNTRIES", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				
				if(res.indexOf("idCountry") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(arrJson.length()>0)
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("countries", arrJson); // country array
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}


	//	2. Query the delivery methods; if is always going to be Bank deposit then send always C and it is not necessary to call the API but it will be need it for.
	//	GET /:chainId/countries/:idCountry/deliver-methods - GET_DELIVERY_METHODS
	public Map<String, Object> getDeliveryMethods(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "GET_DELIVERY_METHODS", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdCountry()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("idDelivery") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(arrJson.length()>0)
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("deliverMethods", arrJson); // country array
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}


	//	3. Query the funding mechanism. If is always going to be ACH, then please always send payment = A.  If fees are going to change over time, it is required to call this endpoint on each transaction 
	//	GET. /:chainId/countries/:idCountry/payment-options?stateOrigin={State}&amount={amountToSend} - GET_PAYMENT_OPTIONS
	public Map<String, Object> getPaymentOptions(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "GET_PAYMENT_OPTIONS", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdCountry(), requestDto.getStateOrigin(), requestDto.getAmountToSend()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("idPayment") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(arrJson.length()>0)
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("paymentOptions", arrJson); // country array
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	
	//	4. Add the amount and get the FX
	//	For Vianex integration, it is require to call the endpoint to query all of our payout options using the endpoint below and it will return the FX and Fee.
	//	GET /:chainId/countries/:idCountry/deliver-methods/:idDelivery/payouts/ - GET_DELIVERY_METHODS
	public Map<String, Object> getPayouts(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "GET_PAYOUTS", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdCountry(), requestDto.getIdDelivery()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
						
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("idpayout") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(arrJson.length()>0)
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("payouts", arrJson);  
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	
	//	5. Select the beneficiary information.
	//	To retrieve all beneficiary information for an specific sender 
	//	GET /:chainId/senders/:idSenderGlobal/recipients - GET_BENEFICIARIES
	public Map<String, Object> getBeneficiaries(ViAmericaBeneficiaryRequestDTO requestDto) 
	{
		String apiname = "GET_BENEFICIARIES", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
			
			requestDto1.setGroupId(requestDto.getGroupId());
			requestDto1.setUserId(requestDto.getUserId());
			
			Map<String, String> loginResMap = viaLogin(requestDto1);
			
			if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
			{
				requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
				requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
				requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
			}
			else
			{
				String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
									
				respMap.put("status", "F");
				respMap.put("actualResponse", "");
				respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
				
				return respMap;
			}
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("recipientuuid") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(arrJson.length()>0)
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("beneficiaries", arrJson);  
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	//	6. After the transaction has been setup; it is important to show the pre-receipt information,  to do that, use the following endpoint to make sure we have the most updated values
	//	/:chainId/countries/:idCountry/deliver-methods/:idDelivery/payouts/:idpayout/calculate-costs?amount=1050.51&stateOrigin=OK&currencyMode=N&idSenderGlobal=4b73b1b2-2459-4478-9233-2179b93e9d24&recipientName=TEST&couponCode=GOVIANEXJULY2021
	public Map<String, Object> calculateCosts(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "CALCULATE_COSTS", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdCountry(), requestDto.getIdDelivery(), requestDto.getIdpayout(), requestDto.getAmountToSend(), requestDto.getStateOrigin(), requestDto.getCurrencyMode(), requestDto.getIdSenderGlobal(), requestDto.getRecipientName(), requestDto.getCouponCode()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("exchangeRate"))
					{
						status = "S";
						respMap.put("exchangeRate", (String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate"));
						respMap.put("fees", (String)tempRespMap.get("fees") == null ? "" : (String)tempRespMap.get("fees"));
						respMap.put("discounts", (String)tempRespMap.get("discounts") == null ? "" : (String)tempRespMap.get("discounts"));
						respMap.put("totalToPay", (String)tempRespMap.get("totalToPay") == null ? "" : (String)tempRespMap.get("totalToPay"));
						respMap.put("totalToBePay", (String)tempRespMap.get("totalToBePay") == null ? "" : (String)tempRespMap.get("totalToBePay"));
						respMap.put("minAmount", (String)tempRespMap.get("minAmount") == null ? "" : (String)tempRespMap.get("minAmount"));
						respMap.put("maxAmount", (String)tempRespMap.get("maxAmount") == null ? "" : (String)tempRespMap.get("maxAmount"));
						respMap.put("isoCurrency", (String)tempRespMap.get("isoCurrency") == null ? "" : (String)tempRespMap.get("isoCurrency"));
						respMap.put("validAmount", (String)tempRespMap.get("validAmount") == null ? "" : (String)tempRespMap.get("validAmount"));
						respMap.put("senderLimit", (String)tempRespMap.get("senderLimit") == null ? "" : (String)tempRespMap.get("senderLimit"));
						respMap.put("fixFee", (String)tempRespMap.get("fixFee") == null ? "" : (String)tempRespMap.get("fixFee"));
						respMap.put("percentageFee", (String)tempRespMap.get("percentageFee") == null ? "" : (String)tempRespMap.get("percentageFee"));
						respMap.put("taxes", (String)tempRespMap.get("taxes") == null ? "" : (String)tempRespMap.get("taxes"));
						respMap.put("validationMessage", (String)tempRespMap.get("validationMessage") == null ? "" : (String)tempRespMap.get("validationMessage"));
					}
					else
					{
						status = "F";
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("validationMessage", (String)tempRespMap.get("validationMessage") == null ? "" : (String)tempRespMap.get("validationMessage"));
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add("");							// 18-payer
				viaData.add("");							// 19-achAccountId
				viaData.add("");							// 20-taxes
				viaData.add("");							// 21-promoCode
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

		
	//	7. After the sender confirms that the pre-receipt is correct, the transactions can be validated using the endpoint, this have to be done before posting the transaction
	//	POST /:chainId/transactions/validate - VALIDATE_TRANSACTION
	public Map<String, String> validateTransaction(ViAmericaTxnVerifyRequestDTO requestDto) 
	{
		String apiname = "VALIDATE_TRANSACTION", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";
		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
			
			requestDto1.setGroupId(requestDto.getGroupId());
			requestDto1.setUserId(requestDto.getUserId());
			
			Map<String, String> loginResMap = viaLogin(requestDto1);
			
			if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
			{
				requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
				requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
				requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
			}
			else
			{
				String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
									
				respMap.put("status", "F");
				respMap.put("actualResponse", "");
				respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
				
				return respMap;
			}
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestDto.getIdSenderGlobal());
			reqValueList.add(requestDto.getCountryReceiver());
			reqValueList.add(requestDto.getAmount());
			reqValueList.add(requestDto.getPayer());
			reqValueList.add(requestDto.getState());
			 
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap && tempRespMap.containsKey("needKYC"))
					{
						status = "S";
						
						respMap.put("needID", (String)tempRespMap.get("needID") == null ? "" : (String)tempRespMap.get("needID"));
						respMap.put("needKYC", (String)tempRespMap.get("needKYC") == null ? "" : (String)tempRespMap.get("needKYC"));
						respMap.put("needImage", (String)tempRespMap.get("needImage") == null ? "" : (String)tempRespMap.get("needImage"));
						respMap.put("requiredDocumentInfo", (String)tempRespMap.get("requiredDocumentInfo") == null ? "" : (String)tempRespMap.get("requiredDocumentInfo"));
						respMap.put("complianceEngine", (String)tempRespMap.get("complianceEngine") == null ? "" : (String)tempRespMap.get("complianceEngine"));
					}
					else
					{
						status = "F";
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("validationMessage", (String)tempRespMap.get("validationMessage") == null ? "" : (String)tempRespMap.get("validationMessage"));
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("S".equalsIgnoreCase(status))
				{
					viaData = new ArrayList();
					
					viaData.add(requestDto.getGroupId());	//groupId	0	
					viaData.add(requestDto.getUserId());	//userId	1
					viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId	2
					viaData.add((respMap.get("needID") == null ? "" : respMap.get("needID")).trim());	//needID	3				
					viaData.add((respMap.get("needKYC") == null ? "" : respMap.get("needKYC")).trim());	//needKYC	4			
					viaData.add("");	//idSenderGlobal	5		
					viaData.add("");	//mfaEventID	6		
					viaData.add("");	//signupDone	7		
					viaData.add("");	//id_token	8		
					viaData.add("");	//access_token	9		
					viaData.add("");	//refresh_token	10		
					viaData.add("");	//expiryTokenDate	11		
					viaData.add("");	//mfaOptionId	12		
					viaData.add("");	//customerStatus	13		
					viaData.add("");	//isViaMobVerified	14	
					viaData.add("");	//cookieHeader	15
					viaData.add("");	//X_Client_Headers	16
					
					try
					{
						updateResult = viaQryCntrl.updateViaDetailsInfo(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateViaDetailsInfo for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	//	9. When all data has been gathered, you can use the endpoint below to post the transaction
	//	POST /:chainId/transactions - TRANSACTION
	//	After a successful post of the transaction.  Our system will send a receipt to the email on the sender�s profile
	public Map<String, String> transaction(ViAmericaTxnRequestDTO requestDto) 
	{
		String apiname = "TRANSACTION", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "", fundingType = "", payerDeliveryMode = "", payerDeliveryName = "", payerCurrencyMode = "", payerId = "", paymentLocationCode = "";;
		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
					requestDto.setKycRequire((loginResMap.containsKey("needKYC") ? loginResMap.get("needKYC") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				fundingType			= propMap.get("fundingType")		== null ? "" : propMap.get("fundingType");
				payerDeliveryMode	= propMap.get("payerDeliveryMode")	== null ? "" : propMap.get("payerDeliveryMode");
				payerDeliveryName	= propMap.get("payerDeliveryName")	== null ? "" : propMap.get("payerDeliveryName");
				payerCurrencyMode	= propMap.get("payerCurrencyMode")	== null ? "" : propMap.get("payerCurrencyMode");
				payerId				= propMap.get("payerId")			== null ? "" : propMap.get("payerId");
				paymentLocationCode	= propMap.get("paymentLocationCode")== null ? "" : propMap.get("paymentLocationCode");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			if("CGPN".equals(requestDto.getGroupId()))
			{
				try
				{
					BankController bankObj = new BankController();
					
					ArrayList<String[]> bankList = bankObj.getBankName(requestDto.getGroupId().trim(), requestDto.getRecvCountryCode().trim(), requestDto.getRecvBankName().trim(), "D");
					
					if(bankList.size() > 0 && bankList != null)
					{
						for(int x = 0; x < bankList.size(); x++) // loop for row
						{
							String [] temp = (String [])bankList.get(x);
							
							if(requestDto.getRecvBankName().trim().equalsIgnoreCase((temp[1] == null ? "" :  temp[1]).trim()))
							{
								paymentLocationCode = (temp[6] == null ? "" :  temp[6]).trim();
								break;
							}
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in calling method getBankName","ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			
			requestDto.getFunding().setType(fundingType);
			requestDto.getPayer().setDeliveryMode(payerDeliveryMode);
			requestDto.getPayer().setDeliveryName(payerDeliveryName);
			requestDto.getPayer().setCurrencyMode(payerCurrencyMode);
			requestDto.getPayer().setId(payerId);
			requestDto.getPayer().setPaymentLocationCode(paymentLocationCode);
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			//if("true".equals(useCookie))
			siginCookie = viaQryCntrl.getClientHeadersDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("X-Client-Headers", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			if(null != requestDto.getCustomerType() && !"".equals(requestDto.getCustomerType()) && "IFR".equals(requestDto.getGroupId()))
				requestDto.setStateOrigin(requestDto.getCustomerType().trim());
				
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			
			String refNumber = requestDto.getRgtn() == null ? "" : requestDto.getRgtn();
			
			reqValueList.add(requestDto.getAppVersion() == null ? "" : requestDto.getAppVersion());
			reqValueList.add(requestDto.getIdSenderGlobal() == null ? "" : requestDto.getIdSenderGlobal());
			reqValueList.add(requestDto.getStateOrigin() == null ? "" : requestDto.getStateOrigin());
			reqValueList.add(requestDto.getNetAmount() == null ? "" : requestDto.getNetAmount());
			reqValueList.add(requestDto.getTotalAmount() == null ? "" : requestDto.getTotalAmount());
			
			reqValueList.add(requestDto.getCosts().getFixFee() == null ? "" : requestDto.getCosts().getFixFee());
			reqValueList.add(requestDto.getCosts().getFundingMode() == null ? "" : requestDto.getCosts().getFundingMode());
			reqValueList.add(requestDto.getCosts().getFundingFee() == null ? "" : requestDto.getCosts().getFundingFee());
			reqValueList.add(requestDto.getCosts().getOriginalRate() == null ? "" : requestDto.getCosts().getOriginalRate());
			reqValueList.add(requestDto.getCosts().getOtherFees() == null ? "" : requestDto.getCosts().getOtherFees());
			reqValueList.add(requestDto.getCosts().getPercentageFee() == null ? "" : requestDto.getCosts().getPercentageFee());
			reqValueList.add(requestDto.getCosts().getViaTasa() == null ? "" : requestDto.getCosts().getViaTasa());
			reqValueList.add(requestDto.getCosts().getIdDiscount() == null ? "0" : requestDto.getCosts().getIdDiscount());
			reqValueList.add(requestDto.getCosts().getDiscountValue() == null ? "" : requestDto.getCosts().getDiscountValue());

			//recipient
			reqValueList.add(requestDto.getRecipient().getRecipientuuid() == null ? "" : requestDto.getRecipient().getRecipientuuid());

			//funding
			reqValueList.add(requestDto.getFunding().getIdPayment() == null ? "" : requestDto.getFunding().getIdPayment());
			reqValueList.add(requestDto.getFunding().getName() == null ? "" : requestDto.getFunding().getName());
			reqValueList.add(requestDto.getFunding().getType() == null ? "" : requestDto.getFunding().getType());
			
			//kyc
			reqValueList.add(requestDto.getEmployerName() == null ? "" : requestDto.getEmployerName());
			reqValueList.add(requestDto.getEmployerPhone() == null ? "" : requestDto.getEmployerPhone());
			reqValueList.add(requestDto.getOccupation() == null ? "" : requestDto.getOccupation());
			reqValueList.add(requestDto.getIndustry() == null ? "" : requestDto.getIndustry());
			reqValueList.add(requestDto.getJob() == null ? "" : requestDto.getJob());
			reqValueList.add(requestDto.getOriginFounds() == null ? "" : requestDto.getOriginFounds());
			reqValueList.add("true"); //isCompleted
			
			//recipient
			reqValueList.add(requestDto.getIntendedUseFounds() == null ? "" : requestDto.getIntendedUseFounds());
			reqValueList.add(requestDto.getRelationship() == null ? "" : requestDto.getRelationship());
			
			//sender
			reqValueList.add(requestDto.getBirthDate() == null ? "" : requestDto.getBirthDate());
			reqValueList.add(requestDto.getCountryIssuerId() == null ? "" : requestDto.getCountryIssuerId());
			reqValueList.add(requestDto.getDocumentNumber() == null ? "" : requestDto.getDocumentNumber());
			reqValueList.add(requestDto.getDocumentType() == null ? "" : requestDto.getDocumentType());
			reqValueList.add(requestDto.getExpirationDate() == null ? "" : requestDto.getExpirationDate());
			reqValueList.add(requestDto.getHasSSN() == null ? "" : requestDto.getHasSSN());
			reqValueList.add(requestDto.getPhone1() == null ? "" : requestDto.getPhone1());
			reqValueList.add(requestDto.getSsnNumber() == null ? "" : requestDto.getSsnNumber());
			reqValueList.add(requestDto.getStateIssuerId() == null ? "" : requestDto.getStateIssuerId());
			reqValueList.add(requestDto.getTermsAndConditions() == null ? "" : requestDto.getTermsAndConditions());
			
			//payer
			//reqValueList.add(requestDto.getPayer().getCountryId());
			//reqValueList.add(requestDto.getPayer().getSubDivisionCode());
			//reqValueList.add(requestDto.getPayer().getCityId());
			reqValueList.add(requestDto.getPayer().getDeliveryMode() == null ? "" : requestDto.getPayer().getDeliveryMode());
			reqValueList.add(requestDto.getPayer().getDeliveryName() == null ? "" : requestDto.getPayer().getDeliveryName());
			reqValueList.add(requestDto.getPayer().getCurrencyMode() == null ? "" : requestDto.getPayer().getCurrencyMode());
			reqValueList.add(requestDto.getPayer().getCurrencyISO() == null ? "" : requestDto.getPayer().getCurrencyISO());
			reqValueList.add(requestDto.getPayer().getId() == null ? "" : requestDto.getPayer().getId());
			reqValueList.add(requestDto.getPayer().getPaymentLocationCode() == null ? "" : requestDto.getPayer().getPaymentLocationCode());
			
			/*reqValueList.add(requestDto.getPayer().getPaymentLocationName());
			reqValueList.add(requestDto.getPayer().getPayerName());
			reqValueList.add(requestDto.getPayer().getProcessedByCode());
			reqValueList.add(requestDto.getPayer().getAccountType());
			reqValueList.add(requestDto.getPayer().getAccountNumber());
			reqValueList.add(requestDto.getPayer().getLocation());
			reqValueList.add(requestDto.getPayer().getNetworkPayment());
			reqValueList.add(requestDto.getPayer().getAddressBranch());*/

//			reqValueList.add(requestDto.getRequiredDocumentInfo());
//			reqValueList.add(requestDto.getKyc());
//			reqValueList.add(requestDto.getAdditionalFields());
			
			if((api.toString().toUpperCase()).indexOf("REFERENCENUMBER") > -1)
			{
				if("CGPN".equalsIgnoreCase(requestDto.getGroupId()))
					refNumber = ("URCG"+refNumber.trim()).trim();
				else
				{
					refNumber = requestDto.getGroupId()+refNumber;	
					
					if(!"RXM".equalsIgnoreCase(requestDto.getGroupId()))
						refNumber = refNumber.substring(Math.max(refNumber.length(),14) - 16);
				}
				
				reqValueList.add(refNumber);
			}

			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			//Code for - If needKYC is 'false' from validate transaction api then kyc inner section from transaction request should be removed
			String kycVeriRes = requestDto.getKycRequire() == null ? "" : requestDto.getKycRequire();
			String needKYC = "false";
			
			if(!"".equals(kycVeriRes == null ? "" : kycVeriRes) && kycVeriRes.contains("needKYC"))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(kycVeriRes);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("needKYC"))
					{
						needKYC = (String)tempRespMap.get("needKYC") == null ? "" : (String)tempRespMap.get("needKYC");
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing kycVeriRes " + apiname + " kycVeriRes : " + kycVeriRes, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
				needKYC = requestDto.getKycRequire() == null ? "false" : requestDto.getKycRequire();
			
			if("false".equalsIgnoreCase(needKYC) || "".equals(requestDto.getEmployerPhone() == null ? "" : requestDto.getEmployerPhone()))
			{
				try
				{
					org.json.JSONObject jsonObject = new org.json.JSONObject(api.getRequestBody() == null ? "" : api.getRequestBody());
	
					jsonObject.getJSONObject("kyc").remove("fundOrigins");
	
					jsonObject.getJSONObject("kyc").remove("isCompleted");
				
					jsonObject.getJSONObject("kyc").remove("recipient");
				
					jsonObject.getJSONObject("kyc").remove("sender");
				
					jsonObject.getJSONObject("kyc").remove("termsAndConditions");
					 
					if(null != jsonObject)
						api.setRequestBody(jsonObject.toString().trim());
				}
				catch(Throwable t)
				{
					Logger.log("Error while removing kyc section " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("transactionId"))
					{
						status = "S";
						respMap.put("folio", (String)tempRespMap.get("folio") == null ? "" : (String)tempRespMap.get("folio"));
						respMap.put("transactionId", (String)tempRespMap.get("transactionId") == null ? "" : (String)tempRespMap.get("transactionId"));
						respMap.put("transaction_uuid", (String)tempRespMap.get("transaction_uuid") == null ? "" : (String)tempRespMap.get("transaction_uuid"));	 
					}
					else
					{
						status = "F";
						
						if(tempRespMap!=null && tempRespMap.containsKey("PriceQuoteStatus"))
							respMap.put("message", (String)tempRespMap.get("PriceQuoteStatus") == null ? "" : (String)tempRespMap.get("PriceQuoteStatus"));
						else						
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						
						respMap.put("validationMessage", (String)tempRespMap.get("validationMessage") == null ? "" : (String)tempRespMap.get("validationMessage"));
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add((String)respMap.get("transaction_uuid"));	// 18-transactionUuid
				viaData.add((String)respMap.get("transactionId"));		// 19-transactionId
				viaData.add((String)respMap.get("folio"));				// 20-folio
				viaData.add(requestDto.getRgtn());						// 21-rgtn
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if(updateResult!=-1)
				{
					if(respMap.get("transactionId")!=null && !"".equals(respMap.get("transactionId")))
					{
						
						ArrayList<String> updTxnData = new ArrayList<String>();
						WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
						updTxnData.add(requestDto.getGroupId());//0 groupId
						updTxnData.add((String)respMap.get("transaction_uuid"));//1 transaction_uuid
						updTxnData.add((String)respMap.get("transactionId"));//2 transactionId
						updTxnData.add((String)respMap.get("folio"));//2 folio
						updTxnData.add(requestDto.getRgtn());//3 rgtn
						try
						{
							updateResult = intgCntrl.updateTransactionViAmericaDetails(updTxnData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateTransactionViAmericaDetails tfData : " + updTxnData, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
						
						if("RXM".equals(requestDto.getGroupId()))
						{
							updTxnData = new ArrayList<String>();
							intgCntrl = new WiseIntegrationsController();
							
							updTxnData.add(requestDto.getGroupId());//0 groupId
							updTxnData.add("152");//1 Status
							updTxnData.add("15201");//2 SubStatus
							updTxnData.add(requestDto.getRgtn());//3 rgtn
							
							try
							{
								updateResult = intgCntrl.updateTransactionStatus(updTxnData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateTransactionStatus 152 status : " + updTxnData, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
							}
						}
						
						Logger.log("\n Transaction Succefully update " + apiname + " : " + res + "\n Update Result : " + updateResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());	 
					}
					else
					{
						ArrayList<String> updTxnData = new ArrayList<String>();
						WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
						updTxnData.add(requestDto.getGroupId());//0 groupId
						updTxnData.add("301");//1 Status
						updTxnData.add("30101");//2 SubStatus
						updTxnData.add(requestDto.getRgtn());//3 rgtn
						try
						{
							updateResult = intgCntrl.updateTransactionStatus(updTxnData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
				}
			}
			else
			{
				ArrayList<String> updTxnData = new ArrayList<String>();
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
				updTxnData.add(requestDto.getGroupId());//0 groupId
				updTxnData.add("301");//1 Status
				updTxnData.add("30101");//2 SubStatus
				updTxnData.add(requestDto.getRgtn());//3 rgtn
				try
				{
					int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	
	//	10. Get the transaction status
	//	GET /:chainId/senders/:idSenderGlobal/activity?stateOrigin=FL - GET_TRANSACTION_STATUS_ACTIVITY
	public Map<String, Object> getTransactionStatus(ViAmericaTxnRequestDTO requestDto) 
	{
		String apiname = "GET_TRANSACTION_STATUS_ACTIVITY", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, Object> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();

			requestDto1.setGroupId(requestDto.getGroupId());
			requestDto1.setUserId(requestDto.getUserId());
			
			Map<String, String> loginResMap = viaLogin(requestDto1);
			
			if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
			{
				requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
				requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
				requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
			}
			else
			{
				String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
									
				respMap.put("status", "F");
				respMap.put("actualResponse", "");
				respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
				
				return respMap;
			}
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal(), requestDto.getStateOrigin()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			/*if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);*/
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(apiname); 						// 2-requestType 
			viaData.add(api.getApiUrl());				// 3-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 4-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails_activity(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails_activity for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				if(res.indexOf("idReceiver") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(arrJson.length()>0)
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("activities", arrJson);  
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
						respMap.put("activities", res);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
				
				viaData.add(res);				// 5-response
				viaData.add(status);			// 6-status
				viaData.add(""+insertResult); 	// 7-txnViaId 
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails_activity(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails_activity for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> getCountriesState(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "GET_COUNTRIES_STATES", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());				
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdCountry() == null ? "" : requestDto.getIdCountry()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
				
			try
			{
				int deleteResult = viaQryCntrl.deleteViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling deleteViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{				
				if(res.indexOf("id") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
						
						if(arrJson.length()>0)
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
																	
						String[] jsonArr = null;

						for (int i=0; i<arrJson.length(); i++) //String.valueOf(
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
							
							String stateValue = ""; 
							
							if((String.valueOf(jsonProductObject.get("value")) == null ? "" : String.valueOf(jsonProductObject.get("value")).trim()).indexOf("-") > -1)
							{
								stateValue = (String.valueOf(jsonProductObject.get("value")) == null ? "" : String.valueOf(jsonProductObject.get("value")).trim()).split("-")[1];
							}
							else
							{
								stateValue = (String.valueOf(jsonProductObject.get("value")) == null ? "" : String.valueOf(jsonProductObject.get("value")).trim());
							}
							
							respMap.put(stateValue.trim().toUpperCase(), String.valueOf(jsonProductObject.get("id")) == null ? "" : String.valueOf(jsonProductObject.get("id")).trim());
							
							if(null != requestDto.getState() && !"".equals(requestDto.getState()) && null != stateValue && !"".equals(stateValue) && stateValue.contains(requestDto.getState()))
							{
								respMap.put("stateId", String.valueOf(jsonProductObject.get("id")) == null ? "" : String.valueOf(jsonProductObject.get("id")).trim());
								break;
							}							
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else if(res.indexOf("message") > -1)
				{
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						String code = (String)tempRespMap.get("code") == null ? "" : (String)tempRespMap.get("code");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						respMap.put("code", code);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> cancelTransaction(ViAmericaTxnRequestDTO requestDto) 
	{
		String apiname = "CANCEL_TRANSACTION", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);			
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			String transactionUuid = "";
			
			ArrayList txnData = new ArrayList();
			
			txnData.add(requestDto.getGroupId());
			txnData.add(requestDto.getUserId());
			txnData.add(requestDto.getRgtn());
			txnData.add("viaTransactionUuid");			
			
			try
			{
				transactionUuid = viaQryCntrl.getViaAmericaTransactionId(txnData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(transactionUuid!=null && !"".equals(transactionUuid))
			{
				// set path parameters to API URL, example
				api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), transactionUuid == null ? "" : transactionUuid));
				
				HashMap<String,String> reqPropertyMap = new HashMap<>();
				reqPropertyMap.put("Accept", "application/json");
				reqPropertyMap.put("Content-Type", "application/json");
				//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
				reqPropertyMap.put("language", "en");
				reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
				reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken());
	
				//Cookie section
				String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

				String siginCookie = "";
				if("true".equals(useCookie))
					siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
					
				if(null != siginCookie && !"".equals(siginCookie))
					reqPropertyMap.put("Cookie", siginCookie);
				//Cookie section ends
				
				api.setReqPropertyMap(reqPropertyMap);
							
				Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
				viaQryCntrl 		= new ViAmericaIntegrationController();			
				ArrayList viaData	= new ArrayList();
				
				viaData.add(requestDto.getGroupId());		// 0-groupId
				viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
				viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
				viaData.add(apiname); 						// 3-requestType 
				viaData.add(api.getRequestBody());			// 4-apiRequest 
				viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
							
				int insertResult = -1;
				
				try
				{
					insertResult = viaQryCntrl.insertViaDetails(viaData);				
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						res = api.executeApi();
					}
					else
					{
						status = "U";
						
						Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
					}
				}
				
				Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
				if(null != res && !"".equals(res))
				{				
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap!=null && tempRespMap.containsKey("status") && "success".equalsIgnoreCase((tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "").trim()))
						{
							status = "S";
							respMap.put("status", (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status"));
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						}
						else
						{
							status = "F";
							respMap.put("status", "Fail");
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						}
						
						respMap.put("status", status);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
									
					viaData.add(res);							// 6-viaResponse
					viaData.add(status);						// 7-viaApiStatus/api response 
					viaData.add("");							// 8-viaUuid
					viaData.add(""); 							// 9-session/viaSession 9
					viaData.add(""+insertResult); 				// 10-txnViaId 
					viaData.add(""); 							// 11-id_token/viaId_token 
					viaData.add(""); 							// 12-conversionRate
					viaData.add("");  							// 13-fee
					viaData.add("");  							// 14-minAmount
					viaData.add("");  							// 15-maxAmount
					viaData.add("");							// 16-access_token
					viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));// 17
					viaData.add("");							// 18-transactionUuid
					viaData.add("");							// 19-transactionId
					viaData.add("");							// 20-folio
					viaData.add(requestDto.getRgtn());			// 21-rgtn
									
					int updateResult = -1;
					
					try
					{
						updateResult = viaQryCntrl.updateViaDetails(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					respMap.put("status", "Fail");
					respMap.put("message","ViAmerica Transaction cannot be blank !");
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, Object> getTransactionStatusIndividual(ViAmericaTxnRequestDTO requestDto) 
	{
		String apiname = "GET_TRANSACTION_STATUS_ACTIVITY_INDV", status = "", res = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";
	
		Map<String, Object> respMap = new HashMap<>();
		ViAmericaRequestDTO viAmericaRequestDTO		= new ViAmericaRequestDTO();
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		ArrayList userData = new ArrayList();
				
		try
		{
			userData = viaQryCntrl.getSenderDetails(requestDto.getUserId(), requestDto.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: in calling via getSenderDetails method for loginId : " + requestDto.getUserId(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL,requestDto.getGroupId());
		}
		
		String id_token = "", idSenderGlobal = "";
		
		if(userData.size() > 0 && userData != null)
		{
			for(int x = 0; x < userData.size(); x++) // loop for row
			{
				String [] temp = (String [])userData.get(x);
				
				id_token		= temp[14] == null ? "" :  temp[14];
				idSenderGlobal	= temp[16] == null ? "" :  temp[16];
			}
		}
		
		Logger.log("1.  " + requestDto.getUserId() + "  id_token : " + id_token + "\n idSenderGlobal : " + idSenderGlobal, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

		
		if("".equals(id_token))
		{
			viAmericaRequestDTO.setGroupId(requestDto.getGroupId());
			viAmericaRequestDTO.setUserId(requestDto.getUserId());
			viAmericaRequestDTO.setEmailId(requestDto.getLoginId());
			viAmericaRequestDTO.setPassword("");
			viAmericaRequestDTO.setDevicekey("123456");
			
			Map<String, String> viaLogin = (Map<String, String>)viaLogin(viAmericaRequestDTO) ;
		
			Logger.log(" viaLogin : " + viaLogin, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			id_token		= (String)viaLogin.get("id_token")			== null ? "" : (String)viaLogin.get("id_token");
			idSenderGlobal	= (String)viaLogin.get("idSenderGlobal")	== null ? "" : (String)viaLogin.get("idSenderGlobal");
		}
		
		Logger.log("2.  " + requestDto.getUserId() + "  id_token : " + id_token + "\n idSenderGlobal : " + idSenderGlobal, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

		if(null != id_token && !"".equals(id_token))
		{
			requestDto.setViaIdToken(id_token);

			if(idSenderGlobal != null && !"".equals(idSenderGlobal))
			{
				requestDto.setIdSenderGlobal(idSenderGlobal);
				
				viaQryCntrl = new ViAmericaIntegrationController();
				
				APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
				api.getIntegrationDetails(api.getGroupId(), api.getApiName());
				
				Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				
				if("Y".equals(api.getIntgCallFlag()))
				{
					api.setReqMethod("GET");
					
					readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
					connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
							
					Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
					
					api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
					api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
					
					// set path parameters to API URL, example
					api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal(), requestDto.getStateOrigin(), requestDto.getTransactionUUID()));
					
					HashMap<String,String> reqPropertyMap = new HashMap<>();
					reqPropertyMap.put("Accept", "application/json");
					reqPropertyMap.put("Content-Type", "application/json");
					//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
					reqPropertyMap.put("language", "en");
					reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
					reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

					//Cookie section
					String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

					String siginCookie = "";
					if("true".equals(useCookie))
						siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
						
					if(null != siginCookie && !"".equals(siginCookie))
						reqPropertyMap.put("Cookie", siginCookie);
					//Cookie section ends
					
					api.setReqPropertyMap(reqPropertyMap);
								
					Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());								
					
					viaQryCntrl 		= new ViAmericaIntegrationController();			
					ArrayList viaData	= new ArrayList();
					
					viaData.add(requestDto.getGroupId());		// 0-groupId
					viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
					viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
					viaData.add(apiname); 						// 3-requestType 
					viaData.add(api.getApiUrl());				// 4-apiRequest 
					viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
								
					int insertResult = -1;
					
					try
					{
						insertResult = viaQryCntrl.insertViaDetails(viaData);				
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
					
					if(insertResult > 0)
					{
						if("N".equals(api.getStopFlag()))
						{
							res = api.executeApi();
						}
						else
						{
							status = "U";
							
							Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
						}
					}
					
					Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
					
					String folio = "";
					
					if(null != res && !"".equals(res))
					{
						if(res.indexOf("status") > -1)
						{
							try 
							{
								org.json.JSONArray arrJson = new org.json.JSONArray(res);
								
								for (int i = 0; i < arrJson.length(); i++)
								{
									org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
									folio += ((String) jsonProductObject.get("Folio") == null ? "" : (String) jsonProductObject.get("Folio"))+",";
								}
								
								if(arrJson.length()>0)
									status = "S";
								else
									status = "F";
								
								respMap.put("status", status);
								respMap.put("activities", arrJson); 

								if(!"".equals(folio) && folio.endsWith(",")) 
									folio = folio.substring(0,folio.length()-1);
							}
							catch(Throwable t)
							{
								Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
							}
						}
						else
						{
							status = "F";
							respMap.put("status", status);
						}
										
						viaData.add(res);							// 6-viaResponse
						viaData.add(status);						// 7-viaApiStatus/api response 
						viaData.add("");							// 8-viaUuid
						viaData.add(""); 							// 9-session/viaSession 9
						viaData.add(""+insertResult); 				// 10-txnViaId 
						viaData.add(""); 							// 11-id_token/viaId_token 
						viaData.add(""); 							// 12-conversionRate
						viaData.add("");  							// 13-fee
						viaData.add("");  							// 14-minAmount
						viaData.add("");  							// 15-maxAmount
						viaData.add("");							// 16-access_token
						viaData.add("");							// 17
						viaData.add(requestDto.getTransactionUUID());	// 18-transactionUuid
						viaData.add("");							// 19-transactionId
						viaData.add(folio);							// 20-folio
						viaData.add(requestDto.getRgtn());			// 21-rgtn
										
						int updateResult = -1;
						
						try
						{
							updateResult = viaQryCntrl.updateViaDetails(viaData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
					else
					{
						status = "F";
						respMap.put("status", status);
					}
				}
				else
				{
					Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
				respMap.put("error", "IdSenderGlobal cannot be blank or null");
			}
		}
		else
		{
			status = "F";
			respMap.put("status", status);
			respMap.put("error", "Id Token cannot be blank or null");
		}
		
		return respMap;
	}
	
	//	update sender deatils on via
	public Map<String, String> updateSender(ViAmericaUpdateSenderRequestDTO requestDto) 
	{
		String apiname = "SENDER_UPDATE_2", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";
		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("PUT");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			// String stringWithPlaceHolder = "test String with placeholders {0} {1} {2} {3}";
			// String formattedStrin = java.text.MessageFormat.format(stringWithPlaceHolder, "place-holder-1", "place-holder-2", "place-holder-3", "place-holder-4");
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add((requestDto.getName() == null ? "" : requestDto.getName()).trim()); //givenNames
			reqValueList.add((requestDto.getLastName() == null ? "" : requestDto.getLastName()).trim()); //familyNames
			reqValueList.add((requestDto.getPhone() == null ? "" : requestDto.getPhone()).trim()); //phone
			reqValueList.add((requestDto.getPhoneCountryCode() == null ? "" : requestDto.getPhoneCountryCode()).trim()); //phoneCountryCode
			reqValueList.add((requestDto.getBirthDate() == null ? "" : requestDto.getBirthDate()).trim()); //birthDate
			reqValueList.add((requestDto.getAddressLine1() == null ? "" : requestDto.getAddressLine1()).trim()); //addressLine1
			reqValueList.add((requestDto.getAddressLine2() == null ? "" : requestDto.getAddressLine2()).trim()); //addressLine2
			reqValueList.add((requestDto.getStateId() == null ? "" : requestDto.getStateId()).trim()); //stateId
			reqValueList.add((requestDto.getCityName() == null ? "" : requestDto.getCityName()).trim()); //cityName
			reqValueList.add((requestDto.getCountryId() == null ? "" : requestDto.getCountryId()).trim()); //countryId
			reqValueList.add((requestDto.getZipCode() == null ? "" : requestDto.getZipCode()).trim()); //zipCode
			reqValueList.add((requestDto.getEmployer() == null ? "" : requestDto.getEmployer()).trim()); //employer
			reqValueList.add((requestDto.getEmployerPhoneNumber() == null ? "" : requestDto.getEmployerPhoneNumber()).trim()); //employerPhoneNumber
			reqValueList.add((requestDto.getEmployerPNCountryCode() == null ? "" : requestDto.getEmployerPNCountryCode()).trim()); //employerPNCountryCode
			reqValueList.add((requestDto.getIndustry() == null ? "" : requestDto.getIndustry()).trim()); //industry
			reqValueList.add((requestDto.getIdIndustry() == null ? "" : requestDto.getIdIndustry()).trim()); //idIndustry
			reqValueList.add((requestDto.getOccupation() == null ? "" : requestDto.getOccupation()).trim()); //occupation
			reqValueList.add((requestDto.getIdJob() == null ? "" : requestDto.getIdJob()).trim()); //idJob
			reqValueList.add((requestDto.getOriginFounds() == null ? "" : requestDto.getOriginFounds()).trim()); //originFounds
			reqValueList.add((requestDto.getSsnNumber() == null ? "" : requestDto.getSsnNumber()).trim()); //ssnNumber
			reqValueList.add((requestDto.getCountryIssuerId() == null ? "" : requestDto.getCountryIssuerId()).trim()); //countryIssuerId
			reqValueList.add((requestDto.getDocumentNumber() == null ? "" : requestDto.getDocumentNumber()).trim()); //documentNumber
			reqValueList.add((requestDto.getDocumentType() == null ? "" : requestDto.getDocumentType()).trim()); //documentType
			reqValueList.add((requestDto.getExpirationDate() == null ? "" : requestDto.getExpirationDate()).trim()); //expirationDate
			reqValueList.add((requestDto.getStateIssuerId() == null ? "" : requestDto.getStateIssuerId()).trim()); //stateIssuerId
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(res.indexOf("validations") > -1)
					{
						status = "F";
						respMap.put("status", status);
						respMap.put("message", res.trim());
					}
					else if(res.indexOf("status") > -1)
					{
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
					else
					{
						status = "F";
						respMap.put("status", status);
						respMap.put("message", res.trim());
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));							// 17-message
				viaData.add("");							// 18 recipientUuid
				viaData.add("");							// 19 nickName
				viaData.add((requestDto.getCountryId() == null ? "" : requestDto.getCountryId()).trim());	// 20 idCountry
				viaData.add((requestDto.getStateId() == null ? "" : requestDto.getStateId()).trim());		// 21 stateOrigin
				viaData.add(""); 							//22-receiverCountryCode 
				
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}	

	//	upload sender doc on via
	public Map<String, String> uploadDocumnet(ViAmericaUploadDocRequestDTO requestDto) 
	{
		String apiname = "VIA_UPLOAD_ID", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";
		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			// String stringWithPlaceHolder = "test String with placeholders {0} {1} {2} {3}";
			// String formattedStrin = java.text.MessageFormat.format(stringWithPlaceHolder, "place-holder-1", "place-holder-2", "place-holder-3", "place-holder-4");
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add(requestDto.getIddoc() == null ? "" : requestDto.getIddoc());
			reqValueList.add(requestDto.getImageToUpload() == null ? "" : requestDto.getImageToUpload()); 
						
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(res.indexOf("validations") > -1)
					{
						status = "F";
					}
					else if(res.indexOf("status") > -1)
					{
						status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
						
						if("success".equalsIgnoreCase(status))
							status = "S";
						else
							status = "F";
						
						respMap.put("status", status);
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
					else
					{
						status = "F";
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));	// 17-message
				viaData.add("");							// 18 recipientUuid
				viaData.add("");							// 19 nickName
				viaData.add("");							// 20 idCountry
				viaData.add("");							// 21 stateOrigin
				viaData.add(""); 							//22-receiverCountryCode 
				
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> viAmericaCreateLinkToken(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_LINK_TOKEN_CREATE", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "",tokenVal="",idSenderGlobal="";
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setEmailId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(null != requestDto.getMethod() && !"".equals(requestDto.getMethod()))
				api.setReqMethod(requestDto.getMethod());
			else
				api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			tokenVal = requestDto.getViaIdToken() == null ? "" : (String)requestDto.getViaIdToken();
			idSenderGlobal = requestDto.getIdSenderGlobal()==null ? "" : (String)requestDto.getIdSenderGlobal();
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Authorization", "Bearer "+tokenVal);
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			//if("true".equals(useCookie))
			siginCookie = viaQryCntrl.getClientHeadersDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("X-Client-Headers", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), idSenderGlobal));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			if(null != requestDto.getIdPayment() && !"".equals(requestDto.getIdPayment()))
			{
				ArrayList<String> reqValueList = new ArrayList<>();
				
				reqValueList.add(requestDto.getIdPayment() == null ? "" : requestDto.getIdPayment());
							
				api.setReqValueList(reqValueList);	
				
				api.setRequestBodyData();				
			}
			else
			{
				api.setRequestBody("");
			}
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
						
			String link_token="", id_token = "", expTokenDate = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errors = tempRespMap.containsKey("errors") ? (String)tempRespMap.get("errors") : ""; 
					
					if(res.indexOf("redirectUrl") > -1)
					{
						link_token = (String)tempRespMap.get("redirectUrl") == null ? "" : (String)tempRespMap.get("redirectUrl"); //response of plaid init api
					}
					else
					{
						link_token = (String)tempRespMap.get("link_token") == null ? "" : (String)tempRespMap.get("link_token");
						expTokenDate = (String)tempRespMap.get("expiration") == null ? "" : (String)tempRespMap.get("expiration");
					}
					
					if(link_token!=null && !"".equalsIgnoreCase(link_token))
					{
						status = "S";
						respMap.put("status", status);
						respMap.put("link_token", link_token);
						respMap.put("message", "Token Generated Successfully");
						respMap.put("actualResponse", res.trim());
					}
					else
					{
						String message = "";
						
						if(null != errors && !"".equals(errors) && errors.startsWith("["))
						{	
							org.json.JSONArray arrJson = new org.json.JSONArray(errors);
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

								message += (((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message"))+",").trim();
							}
						}
						else if(null != errors && !"".equals(errors))
							message = ((String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors")).trim();
						else						
							message = ((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")).trim();
						
						if("".equals(message))
							message = "Error in sending otp.";
						else if(message.endsWith(",")) 
							message = message.substring(0,message.length()-1);
												
						status = "F";
						respMap.put("status", status);
						respMap.put("message", message);
						respMap.put("actualResponse", res.trim());
					}
				}
				catch(Throwable t)
				{
					respMap.put("actualResponse", res.trim());
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(link_token); 					//link_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16
				viaData.add("");							// 17
				viaData.add("");							// 18
				viaData.add(expTokenDate); // 19 expiryTokenDate
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> viAmericaLinkTokenExchange(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_TOKEN_CREATE_EXCHANGE", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "",tokenVal="",idSenderGlobal="";
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			tokenVal=requestDto.getLoginToken()==null ? "" : (String)requestDto.getLoginToken();
			idSenderGlobal=requestDto.getIdSenderGlobal()==null ? "" : (String)requestDto.getIdSenderGlobal();
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Authorization", "Bearer "+tokenVal);
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), idSenderGlobal));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
						
			reqValueList.add(requestDto.getPublicToken() == null ? "" : requestDto.getPublicToken()); //PublicToken
						
			api.setReqValueList(reqValueList);
			
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
						
			String accessToken="", itemId = "", expTokenDate = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					accessToken = (String)tempRespMap.get("accessToken") == null ? "" : (String)tempRespMap.get("accessToken");
					itemId = (String)tempRespMap.get("itemId") == null ? "" : (String)tempRespMap.get("itemId");
					
					if(accessToken!=null && !"".equalsIgnoreCase(accessToken))
					{
						status = "S";
						respMap.put("status", status);
						respMap.put("accessToken", accessToken);
						respMap.put("itemId", itemId);
						respMap.put("message", "Access Token Generated Successfully");
						respMap.put("actualResponse", res.trim());
					}
					else
					{
						status = "F";
						respMap.put("status", status);
						respMap.put("message", "Access Token Generate Fail");
						respMap.put("actualResponse", res.trim());
					}
				}
				catch(Throwable t)
				{
					respMap.put("actualResponse", res.trim());
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//link_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add(accessToken);					// 16 accessToken
				viaData.add("");							// 17
				viaData.add("");							// 18
				viaData.add(expTokenDate); // 19 expiryTokenDate
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> viAmericaAddGetBankAccounts(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "",tokenVal="",idSenderGlobal="",method="";
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		method=requestDto.getMethod()==null ? "GET":(String)requestDto.getMethod();
		
		if(method!=null && "POST".equals(method))
		{
			apiname = "VIA_ADD_BANK_ACCOUNTS";
		}
		else
		{
			apiname = "VIA_GET_BANK_ACCOUNTS";
		}
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod(method);
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			tokenVal=requestDto.getLoginToken()==null ? "" : (String)requestDto.getLoginToken();
			idSenderGlobal=requestDto.getIdSenderGlobal()==null ? "" : (String)requestDto.getIdSenderGlobal();
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Authorization", "Bearer "+tokenVal);
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			//if("true".equals(useCookie))
			siginCookie = viaQryCntrl.getClientHeadersDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("X-Client-Headers", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), idSenderGlobal));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			// set request parameters - set in admin pannel
			if(method!=null && "POST".equals(method))
			{
				ArrayList<String> reqValueList = new ArrayList<>();
							
				reqValueList.add(requestDto.getAccessToken() == null ? "" : requestDto.getAccessToken()); //AccessToken
				reqValueList.add(requestDto.getItemId() == null ? "" : requestDto.getItemId()); //ItemId
				reqValueList.add(requestDto.getAccountId() == null ? "" : requestDto.getAccountId()); //AccountId
				
				api.setReqValueList(reqValueList);
				api.setRequestBodyData();
			}
			
			
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
						
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String accessToken="", itemId = "", expTokenDate = "", message="", name="", accountHolderName="", accountNumber="", accountType="", routingNumber="", bankName="";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					if(method!=null && "POST".equals(method))
					{
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						message = (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message");
						
						Logger.log("message :: " + message, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
						if(message!=null && !"".equals(message))
						{
							status = "S";
							respMap.put("status", status);
							respMap.put("bankResponse", message);
							respMap.put("actualResponse", res.trim());
							respMap.put("message", "Bank Details Add or Get Successfully");							
						}
						else
						{
							status = "F";
							respMap.put("status", status);
							respMap.put("actualResponse", res.trim());
							respMap.put("message", "Bank Details Add or Get Fail");
						}
					}
					else
					{
						status = "S";
						respMap.put("status", status);
						respMap.put("bankResponse", res);
						respMap.put("actualResponse", res.trim());
						respMap.put("message", "Bank Details Add or Get Successfully");
					}
					
				}
				catch(Throwable t)
				{
					respMap.put("actualResponse", res.trim());
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//link_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16 accessToken
				viaData.add("");							// 17
				viaData.add("");							// 18
				viaData.add(""); 							// 19 expiryTokenDate
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> notesApi(ViAmericaTxnRequestDTO requestDto) 
	{
		String apiname = "VIA_NOTES", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "", note = "", code = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				note				= propMap.get("note")				== null ? "" : propMap.get("note");
				code				= propMap.get("code")				== null ? "" : propMap.get("code");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}			
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			String folio = "";
			ArrayList txnData = new ArrayList();
			
			txnData.add(requestDto.getGroupId());
			txnData.add(requestDto.getUserId());
			txnData.add(requestDto.getRgtn());
			txnData.add("folio");			
			
			try
			{
				//folio = viaQryCntrl.getViaAmericaTransactionId(txnData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			folio = requestDto.getTransactionNumber() == null ? "" : requestDto.getTransactionNumber();
			
			if(folio!=null && !"".equals(folio))
			{
				// set path parameters to API URL, example
				api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), (folio == null ? "" : folio)));
				
				HashMap<String,String> reqPropertyMap = new HashMap<>();
				reqPropertyMap.put("Accept", "application/json");
				reqPropertyMap.put("Content-Type", "application/json");
				//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
				reqPropertyMap.put("language", "en");
				reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
				reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken());
	
				//Cookie section
				String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

				String siginCookie = "";
				if("true".equals(useCookie))
					siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
					
				if(null != siginCookie && !"".equals(siginCookie))
					reqPropertyMap.put("Cookie", siginCookie);
				//Cookie section ends
				
				api.setReqPropertyMap(reqPropertyMap);
				
				ArrayList<String> reqValueList = new ArrayList<String>();

				reqValueList.add(note);
				reqValueList.add(code);		
				
				api.setReqValueList(reqValueList);
				
				Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
				api.setRequestBodyData();
					
				Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				viaQryCntrl 		= new ViAmericaIntegrationController();			
				ArrayList viaData	= new ArrayList();
				
				viaData.add(requestDto.getGroupId());		// 0-groupId
				viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
				viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
				viaData.add(apiname); 						// 3-requestType 
				viaData.add(api.getRequestBody());			// 4-apiRequest 
				viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
							
				int insertResult = -1;
				
				try
				{
					insertResult = viaQryCntrl.insertViaDetails(viaData);				
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if(insertResult > 0)
				{
					if("N".equals(api.getStopFlag()))
					{
						api.setReqValueList(reqValueList);
						res = api.executeApi();
					}
					else
					{
						status = "U";
						
						Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
					}
				}
				
				Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
				if(null != res && !"".equals(res))
				{				
					try
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap!=null && tempRespMap.containsKey("status"))
						{
							status = "S";
							respMap.put("status", (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status"));
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						}
						else
						{
							status = "F";
							respMap.put("status", "Fail");
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
						}
						
						respMap.put("status", status);
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
									
					viaData.add(res);							// 6-viaResponse
					viaData.add(status);						// 7-viaApiStatus/api response 
					viaData.add("");							// 8-viaUuid
					viaData.add(""); 							// 9-session/viaSession 9
					viaData.add(""+insertResult); 				// 10-txnViaId 
					viaData.add(""); 							// 11-id_token/viaId_token 
					viaData.add(""); 							// 12-conversionRate
					viaData.add("");  							// 13-fee
					viaData.add("");  							// 14-minAmount
					viaData.add("");  							// 15-maxAmount
					viaData.add("");							// 16-access_token
					viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));// 17
					viaData.add("");							// 18
					viaData.add("");							// 19-transactionId
					viaData.add(folio);							// 20-folio
					viaData.add(requestDto.getRgtn());			// 21-rgtn
									
					int updateResult = -1;
					
					try
					{
						updateResult = viaQryCntrl.updateViaDetails(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("status", status);
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> viAmericaSenderBalanceCheck(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_CHECK_BALANCE", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "",tokenVal="",idSenderGlobal="",method="";
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n apiKey : " + propMap.get("apiKey"),"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			tokenVal=requestDto.getLoginToken()==null ? "" : (String)requestDto.getLoginToken();
			idSenderGlobal=requestDto.getIdSenderGlobal()==null ? "" : (String)requestDto.getIdSenderGlobal();
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Authorization", "Bearer "+tokenVal);
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), idSenderGlobal));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			// set request parameters - set in admin pannel
			
			ArrayList<String> reqValueList = new ArrayList<>();
						
			reqValueList.add(requestDto.getAccessToken() == null ? "" : requestDto.getAccessToken()); //AccessToken
			reqValueList.add(requestDto.getAccountId() == null ? "" : requestDto.getAccountId()); //AccountId
			reqValueList.add(requestDto.getAmount() == null ? "" : requestDto.getAmount()); //ItemId
			
			api.setReqValueList(reqValueList);
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "F";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}

			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String accessToken="", itemId = "", expTokenDate = "", message="";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					message = (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message");
					String fundsAvailable = (String)tempRespMap.get("fundsAvailable") == null ? "" : (String)tempRespMap.get("fundsAvailable");
					
					Logger.log("message :: " + message + "\n fundsAvailable : " + fundsAvailable, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
					
					if(fundsAvailable!=null && !"".equals(fundsAvailable))
					{
						if("true".equals(fundsAvailable))
						{
							status = "S";
							respMap.put("message", "funds available");
						}
						else if(message != null && !"".equals(message)) 
						{
							status = "F";	
							respMap.put("message", message);
						}
						else
						{
							status = "F";	
							respMap.put("message", "Insufficient funds");
						}
					}
					else
					{
						status = "F";
						respMap.put("message", "Check Sender Acc Balance Fail");
					}
					
					respMap.put("status", status);					
				}
				catch(Throwable t)
				{
					respMap.put("actualResponse", res.trim());
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//link_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16 accessToken
				viaData.add("");							// 17
				viaData.add("");							// 18
				viaData.add(""); 							// 19 expiryTokenDate
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> viAmericaBestRates(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_BEST_RATES", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "",tokenVal="",idSenderGlobal="",method="";
		
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
						
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key",getPropVal(requestDto.getGroupId(),viaApiKey));
						
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId),requestDto.getAmount()));
									
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			int insertResult = -1;
						
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " res : " + res , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			String bestRate = "", bestRateFormatted = "", minAmount = "", message ="", maxAmount = "", fees = "", totalToPay = "", amount = "", totalToBePay = "",  isoCurrency = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					
					if(res.toUpperCase().indexOf("BESTRATE") > -1)
					{	
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						bestRate			= (String)tempRespMap.get("bestRate") == null ? "" : (String)tempRespMap.get("bestRate");
						bestRateFormatted	= (String)tempRespMap.get("bestRateFormatted") == null ? "" : (String)tempRespMap.get("bestRateFormatted");
						minAmount 			= (String)tempRespMap.get("minAmount") == null ? "" : (String)tempRespMap.get("minAmount");
						maxAmount 			= (String)tempRespMap.get("maxAmount") == null ? "" : (String)tempRespMap.get("maxAmount");
						    
						status = "S";
						message = "Viamerica Best rates fetch successfully.";
					}
					else if(res.toUpperCase().indexOf("EXCHANGERATE") > -1)
					{
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						bestRate		= (String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate");
						bestRateFormatted	= (String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate");
						fees			= (String)tempRespMap.get("fees") == null ? "" : (String)tempRespMap.get("fees");
						totalToPay 		= (String)tempRespMap.get("totalToPay") == null ? "" : (String)tempRespMap.get("totalToPay");
						amount 			= (String)tempRespMap.get("amount") == null ? "" : (String)tempRespMap.get("amount");
						totalToBePay 	= (String)tempRespMap.get("totalToBePay") == null ? "" : (String)tempRespMap.get("totalToBePay");
						isoCurrency 	= (String)tempRespMap.get("isoCurrency") == null ? "" : (String)tempRespMap.get("isoCurrency");
						    
						status = "S";
						message = "Viamerica Best rates fetch successfully.";
					}
					
					else
					{
						status = "F";
						message = "Failed in getting Rate";
					}
					
					respMap.put("status", status);
					respMap.put("bestRate", bestRate.trim());
					respMap.put("bestRateFormatted", bestRateFormatted.trim());
					respMap.put("minAmount", minAmount.trim());
					respMap.put("maxAmount", maxAmount.trim());
					respMap.put("message", message);	
					respMap.put("fees", fees);	
					respMap.put("totalToPay", totalToPay);	
					respMap.put("amount", amount);	
					respMap.put("totalToBePay", totalToBePay);	
					respMap.put("isoCurrency", isoCurrency);	
				}
				catch(Throwable t)
				{
					respMap.put("status", "F");
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				respMap.put("status", "F");
				respMap.put("message", "Failed in getting Rate");
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}	
	
	//	request-token-mfa-signin	 - VERIFY_OTP
	public Map<String, String> viaSendOTP(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "REQUEST_TOKEN_MFA_SIGNIN", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "", X_Client_Headers = "", X_Client_Headers_Updated = "";

		if(null != requestDto.getOtpType() && "SMS".equalsIgnoreCase(requestDto.getOtpType())) //SMS, MAIL, LOGINMFA
			apiname = "REQUEST_TOKEN_PHONE_MFA";
		
		if(null != requestDto.getOtpType() && "MAIL".equalsIgnoreCase(requestDto.getOtpType())) //SMS, MAIL, LOGINMFA
			apiname = "REQUEST_TOKEN_EMAIL_MFA";
		
		if(null != requestDto.getOtpType() && "SEND".equalsIgnoreCase(requestDto.getOtpType())) //SMS, MAIL, LOGINMFA, SEND
			apiname = "SEND_TOKEN_MFA";
				
		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//get signin token
			try
			{
				Map<String, String> loginResMap = viaLogin(requestDto);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setLoginToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setCustomerID((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setEmailId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}			
			
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				X_Client_Headers	= propMap.get("X_Client_Headers")	== null ? "" : propMap.get("X_Client_Headers");
				X_Client_Headers_Updated	= propMap.get("X_Client_Headers_Updated")	== null ? "" : propMap.get("X_Client_Headers_Updated");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
						
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			
			if("REQUEST_TOKEN_PHONE_MFA".equalsIgnoreCase(apiname) || "REQUEST_TOKEN_EMAIL_MFA".equalsIgnoreCase(apiname))
				reqPropertyMap.put("Authorization", "Bearer "+(requestDto.getLoginToken() == null ? "" : requestDto.getLoginToken()));
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			if(null != requestDto.getHeaderData() && requestDto.getHeaderData().size() > 0 && !"".equals(X_Client_Headers))
			{
				Map<String, String> headerMap = requestDto.getHeaderData();
								
				if(null != headerMap && headerMap.size() > 0)				
					X_Client_Headers = String.format(X_Client_Headers, (headerMap.get("Remote-Address") == null ? "" : headerMap.get("Remote-Address")),(headerMap.get("User-Agent") == null ? "" : headerMap.get("User-Agent")));
				
				reqPropertyMap.put("X-Client-Headers",X_Client_Headers);				
			}
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestDto.getCustomerID());
			
			if("REQUEST_TOKEN_MFA_SIGNIN".equalsIgnoreCase(apiname) || "SEND_TOKEN_MFA".equalsIgnoreCase(apiname))
				reqValueList.add(requestDto.getOptionID());
			
			if("REQUEST_TOKEN_PHONE_MFA".equalsIgnoreCase(apiname))
				reqValueList.add(requestDto.getPhone());
			
			if("REQUEST_TOKEN_EMAIL_MFA".equalsIgnoreCase(apiname))
				reqValueList.add(requestDto.getEmailId());
			  
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getEmailId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String eventID = "", optionId = "", SetCookie = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(res.indexOf("EventID") > -1)
					{						
						eventID		= (String)tempRespMap.get("EventID") == null ? "" : (String)tempRespMap.get("EventID");
						SetCookie	= (String)tempRespMap.get("Set-Cookie") == null ? "" : (String)tempRespMap.get("Set-Cookie");
												
						if(!"".equals(eventID))
						{
							status = "S";
							respMap.put("message", "OTP Sent");
						}
						else
						{
							status = "F";
							respMap.put("message", "OTP Send failed");
						}
						
						respMap.put("status", status);						
						respMap.put("EventID", eventID.trim());
					}
					else if(!"".equals((String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors")))
					{
						String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");
						String message = "";
						
						if(null != errors && !"".equals(errors) && errors.startsWith("["))
						{	
							org.json.JSONArray arrJson = new org.json.JSONArray(errors);
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

								message += (((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message"))+",").trim();
							}
						}
						else if(null != errors && !"".equals(errors))
							message = ((String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors")).trim();
						else						
							message = ((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")).trim();
						
						if("".equals(message))
							message = "Error in sending otp.";
						else if(message.endsWith(",")) 
							message = message.substring(0,message.length()-1);
						
						status = "F";
						respMap.put("status", status);
						respMap.put("message", message.trim());
					}
					else
					{	
						String Message = (String)tempRespMap.get("Message") == null ? "" : (String)tempRespMap.get("Message");
							
						if("".equals(Message))
							Message = "Error in sending otp.";
						
						status = "F";
						respMap.put("status", status);
						respMap.put("message", Message.trim());
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add(eventID.trim());				// 18-eventID
												
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if(!"".equals(SetCookie))
				{
					if(null != requestDto.getHeaderData() && requestDto.getHeaderData().size() > 0 && !"".equals(X_Client_Headers_Updated))
					{
						Map<String, String> headerMap = requestDto.getHeaderData();
										
						if(null != headerMap && headerMap.size() > 0)				
							X_Client_Headers_Updated = String.format(X_Client_Headers_Updated,SetCookie, (headerMap.get("Remote-Address") == null ? "" : headerMap.get("Remote-Address")),(headerMap.get("User-Agent") == null ? "" : headerMap.get("User-Agent")));			
					}
					
					viaData	= new ArrayList();
					
					viaData.add(requestDto.getGroupId());		// 0-groupId
					viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
					viaData.add(SetCookie); 					// 2 
					viaData.add("Signin"); 						// 3 
					viaData.add(X_Client_Headers_Updated); 		// 4
					
					try
					{
						int updCkResult = viaQryCntrl.updateCookieDetails(viaData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateCookieDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> verifyTokenMFA(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VERIFY_TOKEN_MFA", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "", X_Client_Headers = "", X_Client_Headers_Updated = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(), apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				X_Client_Headers	= propMap.get("X_Client_Headers")	== null ? "" : propMap.get("X_Client_Headers");
				X_Client_Headers_Updated = propMap.get("X_Client_Headers_Updated")	== null ? "" : propMap.get("X_Client_Headers_Updated");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
						
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			//if("true".equals(useCookie))
			siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			//if(null != siginCookie && !"".equals(siginCookie))
				//reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			if(null != requestDto.getHeaderData() && requestDto.getHeaderData().size() > 0 && !"".equals(X_Client_Headers))
			{
				Map<String, String> headerMap = requestDto.getHeaderData();
								
				if(null != headerMap && headerMap.size() > 0)				
					X_Client_Headers = String.format(X_Client_Headers, (headerMap.get("Remote-Address") == null ? "" : headerMap.get("Remote-Address")),(headerMap.get("User-Agent") == null ? "" : headerMap.get("User-Agent")));
				
				reqPropertyMap.put("X-Client-Headers",X_Client_Headers);				
			}
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			// set request parameters - set in admin pannel
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add(requestDto.getOptionID()); //EventID
			reqValueList.add(requestDto.getOtp()); //token
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getEmailId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			
			if(null != res && !"".equals(res))
			{	
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String errors	= (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");
					String message	= (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message");
											
					if(!"".equals(message) && message.indexOf("Success") > -1)
					{
						status = "S";
						respMap.put("message", "OTP verified Successfully!");
						
						if(!"".equals(siginCookie))
						{
							if(null != requestDto.getHeaderData() && requestDto.getHeaderData().size() > 0 && !"".equals(X_Client_Headers_Updated))
							{
								Map<String, String> headerMap = requestDto.getHeaderData();
																		
								if(null != headerMap && headerMap.size() > 0)				
									X_Client_Headers_Updated = String.format(X_Client_Headers_Updated,siginCookie, (headerMap.get("Remote-Address") == null ? "" : headerMap.get("Remote-Address")),(headerMap.get("User-Agent") == null ? "" : headerMap.get("User-Agent")));		
							}
							
							ArrayList viaData1	= new ArrayList();
							
							viaData1.add(requestDto.getGroupId());		// 0-groupId
							viaData1.add(requestDto.getUserId());		// 1-userId/createdBy 
							viaData1.add(siginCookie); 					// 2 
							viaData1.add("Both"); 						// 3 
							viaData1.add(X_Client_Headers_Updated); 	// 4
							
							try
							{
								int updCkResult = viaQryCntrl.updateCookieDetails(viaData1);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateCookieDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
							}
						}
					}
					else if(!"".equals(errors))
					{
						status = "F";
						
						org.json.JSONArray arrJson = new org.json.JSONArray(errors);
												
						for(int i=0; i<arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
				
							message = (jsonProductObject.getString("message") == null ? "" : jsonProductObject.getString("message")).trim();
						}
						
						respMap.put("message", message);
					}
					else
					{
						status = "F";
						respMap.put("message", "Error in otp verification.");
					}	
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}	
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
												
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> calculateCosts2(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "CALCULATE_COSTS", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setSenderuuid((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdCountry(), requestDto.getIdDelivery(), requestDto.getIdpayout(), requestDto.getAmountToSend(), requestDto.getStateOrigin(), requestDto.getCurrencyMode(), requestDto.getIdSenderGlobal(), requestDto.getSenderuuid(), requestDto.getIdPayment(),requestDto.getCustomerType(),requestDto.getCouponCode(),requestDto.getRecipientuuid()));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getApiUrl());				// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("exchangeRate"))
					{
						status = "S";
						respMap.put("exchangeRate", (String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate"));
						respMap.put("fees", (String)tempRespMap.get("fees") == null ? "" : (String)tempRespMap.get("fees"));
						respMap.put("totalToPay", (String)tempRespMap.get("totalToPay") == null ? "" : (String)tempRespMap.get("totalToPay"));
						respMap.put("amount", String.valueOf(tempRespMap.get("amount")) == null ? "" : String.valueOf(tempRespMap.get("amount")));
						respMap.put("totalToBePay", (String)tempRespMap.get("totalToBePay") == null ? "" : (String)tempRespMap.get("totalToBePay"));
						respMap.put("isoCurrency", (String)tempRespMap.get("isoCurrency") == null ? "" : (String)tempRespMap.get("isoCurrency"));
						respMap.put("taxes", (String)tempRespMap.get("taxes") == null ? "" : (String)tempRespMap.get("taxes"));
						respMap.put("pricing_rule_id", String.valueOf(tempRespMap.get("pricing_rule_id")) == null ? "" : String.valueOf(tempRespMap.get("pricing_rule_id")));
						respMap.put("limitedAmount", String.valueOf(tempRespMap.get("limitedAmount")) == null ? "" : String.valueOf(tempRespMap.get("limitedAmount")));
						respMap.put("riskLevel", String.valueOf(tempRespMap.get("riskLevel")) == null ? "" : String.valueOf(tempRespMap.get("riskLevel")));
						respMap.put("availabilityDate", String.valueOf(tempRespMap.get("availabilityDate")) == null ? "" : String.valueOf(tempRespMap.get("availabilityDate")));
						respMap.put("pre_receipt", String.valueOf(tempRespMap.get("pre_receipt")) == null ? "" : String.valueOf(tempRespMap.get("pre_receipt")));
						respMap.put("message", String.valueOf(tempRespMap.get("messages")) == null ? "" : String.valueOf(tempRespMap.get("messages")));
						respMap.put("calculateCostId", (""+insertResult));
						
						String limitedAmount	= String.valueOf(tempRespMap.get("limitedAmount")) == null ? "" : String.valueOf(tempRespMap.get("limitedAmount"));
						String message 			= String.valueOf(tempRespMap.get("messages")) == null ? "" : String.valueOf(tempRespMap.get("messages"));
						
						if(null != requestDto.getCheckLimitExceed() && "Y".equalsIgnoreCase(requestDto.getCheckLimitExceed()) && null != requestDto.getAmountToSend() && !"".equals(limitedAmount))
						{
							if(Double.parseDouble(requestDto.getAmountToSend()) > Double.parseDouble(limitedAmount))
							{
								respMap.put("checkLimitExceed",EnvProperties.getMessage("message.user.ccExceedLimit_"+requestDto.getGroupId(),language));
							}
						}

						if(null != message && !"".equals(message) && !"null".equalsIgnoreCase(message))
						{						
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(message);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							String Promo	= (String)tempRespMap.get("Promo")	== null ? "" : (String)tempRespMap.get("Promo");
							String Bank		= (String)tempRespMap.get("Bank")	== null ? "" : (String)tempRespMap.get("Bank");
							String Limit	= (String)tempRespMap.get("Limit")	== null ? "" : (String)tempRespMap.get("Limit");
							
							if(null != Promo && !"".equals(Promo))
							{
								if("Invalid".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoInvalid_"+requestDto.getGroupId(),language);
								
								if("Empty".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoEmpty_"+requestDto.getGroupId(),language);
								
								if("Expired".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoExpired_"+requestDto.getGroupId(),language);
								
								/*if("Used".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoUsed_"+requestDto.getGroupId(),language);*/
							}
							
							if(null != Bank && !"".equals(Bank))
							{
								if("NSF".equalsIgnoreCase(Bank))
									Bank = EnvProperties.getMessage("message.user.ccBankNSF_"+requestDto.getGroupId(),language);
								
								if("Invalid".equalsIgnoreCase(Bank))
									Bank = EnvProperties.getMessage("message.user.ccBankInvalid_"+requestDto.getGroupId(),language);
							}
							
							if(null != Limit && !"".equals(Limit))
							{
								if("Payer".equalsIgnoreCase(Limit))
									Limit = EnvProperties.getMessage("message.user.ccLimitPayer_"+requestDto.getGroupId(),language);
								
								if("Compliance".equalsIgnoreCase(Limit))
									Limit = EnvProperties.getMessage("message.user.ccLimitCompliance_"+requestDto.getGroupId(),language);
								
								if("Funding".equalsIgnoreCase(Limit))
									Limit = EnvProperties.getMessage("message.user.ccLimitFunding_"+requestDto.getGroupId(),language);

								if("Company".equalsIgnoreCase(Limit))
									Limit = EnvProperties.getMessage("message.user.ccLimitCompany_"+requestDto.getGroupId(),language);
							}
							
							respMap.put("Promo",Promo);
							respMap.put("Bank",Bank);
							respMap.put("Limit",Limit);
						}
					}
					else
					{
						status = "F";
												
						String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");						
						String message = "";
						
						if(null != errors && !"".equals(errors) && errors.startsWith("["))
						{	
							org.json.JSONArray arrJson = new org.json.JSONArray(errors);
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

								if(jsonProductObject.has("location"))
									message += (((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message"))+":"+((String)jsonProductObject.get("location") == null ? "" : (String)jsonProductObject.get("location"))+",").trim();
								else
									message += (((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message"))+",").trim();	
							}
						}
						else if(null != errors && !"".equals(errors))
							message = ((String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors")).trim();
						else						
							message = ((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")).trim();
						
						if("".equals(message))
							message = "Something went wrong. Please try again later!";
						else if(message.endsWith(",")) 
							message = message.substring(0,message.length()-1);
							
						respMap.put("message", message);
						respMap.put("validationMessage", (String)tempRespMap.get("validationMessage") == null ? "" : (String)tempRespMap.get("validationMessage"));
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add(requestDto.getSenderuuid());	// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add((String)respMap.get("exchangeRate") == null ? "" : (String)respMap.get("exchangeRate")); // 12-conversionRate
				viaData.add((String)respMap.get("fees") == null ? "" : (String)respMap.get("fees")); // 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add(requestDto.getIdpayout());		// 18 payer
				viaData.add(requestDto.getIdPayment() == null ? "" : requestDto.getIdPayment()); // 19 achAccountId
				viaData.add((String)respMap.get("taxes") == null ? "" : (String)respMap.get("taxes")); // 20-taxes
				viaData.add(requestDto.getCouponCode() == null ? "" : requestDto.getCouponCode()); // 21-promoCode
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viAmericaGetFundingAccounts(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "",tokenVal="",idSenderGlobal="";
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		apiname = "VIA_GET_FUNDING_ACCOUNTS";
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//get signin token
			try
			{
				Map<String, String> loginResMap = viaLogin(requestDto);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setLoginToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			tokenVal=requestDto.getLoginToken()==null ? "" : (String)requestDto.getLoginToken();
			idSenderGlobal=requestDto.getIdSenderGlobal()==null ? "" : (String)requestDto.getIdSenderGlobal();
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Authorization", "Bearer "+tokenVal);
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			//if("true".equals(useCookie))
			siginCookie = viaQryCntrl.getClientHeadersDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("X-Client-Headers", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), idSenderGlobal));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
						
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}

			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{	
					if(res.startsWith("{"))
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap!=null && tempRespMap.containsKey("funding_accounts"))
						{
							res = ((String)tempRespMap.get("funding_accounts") == null ? "" : (String)tempRespMap.get("funding_accounts")).trim();
						}
					}
					
					status = "S";
					respMap.put("status", status);
					respMap.put("actualResponse", res.trim());
					respMap.put("message", "Funding accounts Get Successfully");					
				}
				catch(Throwable t)
				{
					respMap.put("actualResponse", res.trim());
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//link_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16 accessToken
				viaData.add("");							// 17
				viaData.add("");							// 18
				viaData.add(""); 							// 19 expiryTokenDate
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viaJumioInit(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_JUMIO_INIT", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "", tokenVal = "",idSenderGlobal = "", sessionExpiredInMin = "";
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
			
			requestDto1.setGroupId(requestDto.getGroupId());
			requestDto1.setUserId(requestDto.getUserId());
			
			Map<String, String> loginResMap = viaLogin(requestDto1);
			
			if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
			{
				requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
				requestDto.setLoginToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
				requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
			}
			else
			{
				String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
									
				respMap.put("status", "F");
				respMap.put("actualResponse", "");
				respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
				
				return respMap;
			}
			
			if(null != requestDto.getMethod() && !"".equals(requestDto.getMethod()))
				api.setReqMethod(requestDto.getMethod());
			else
				api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaLogin : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				sessionExpiredInMin	= propMap.get("sessionExpiredInMin")== null ? "" : propMap.get("sessionExpiredInMin");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			tokenVal=requestDto.getLoginToken()==null ? "" : (String)requestDto.getLoginToken();
			idSenderGlobal=requestDto.getIdSenderGlobal()==null ? "" : (String)requestDto.getIdSenderGlobal();
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("Authorization", "Bearer "+tokenVal);
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			//if("true".equals(useCookie))
			siginCookie = viaQryCntrl.getClientHeadersDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("X-Client-Headers", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), idSenderGlobal));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}

			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String redirectUrl ="", id_token = "", message = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(res.indexOf("redirectUrl") > -1)
					{
						redirectUrl = (String)tempRespMap.get("redirectUrl") == null ? "" : (String)tempRespMap.get("redirectUrl"); //response of plaid init api
					}
					else if(res.indexOf("errors") > -1)
					{
						String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors"); 
						
						if(null != errors && !"".equals(errors) && errors.startsWith("["))
						{	
							org.json.JSONArray arrJson = new org.json.JSONArray(errors);
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

								if(jsonProductObject.has("location"))
									message += (((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message"))+":"+((String)jsonProductObject.get("location") == null ? "" : (String)jsonProductObject.get("location"))+",").trim();
								else
									message += (((String)jsonProductObject.get("message") == null ? "" : (String)jsonProductObject.get("message"))+",").trim();	
							}
						}
						else if(null != errors && !"".equals(errors))
							message = ((String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors")).trim();
						else						
							message = ((String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message")).trim();
						
						if("".equals(message))
							message = "Something went wrong. Please try again later!";
						else if(message.endsWith(",")) 
							message = message.substring(0,message.length()-1);
					}
					if(null != redirectUrl && !"".equalsIgnoreCase(redirectUrl))
					{
						status = "S";
						respMap.put("status", status);
						respMap.put("redirectUrl", redirectUrl);
						respMap.put("message", "Jumio init Success");
						respMap.put("actualResponse", res.trim());
					}
					else
					{
						status = "F";
						respMap.put("status", status);
						respMap.put("message", message);
						respMap.put("actualResponse", res.trim());
					}
				}
				catch(Throwable t)
				{
					respMap.put("actualResponse", res.trim());
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(redirectUrl); 					//link_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16
				viaData.add("");							// 17
				viaData.add("");							// 18
				viaData.add(sessionExpiredInMin); 			// 19 expiryTokenDate
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viaJumioStatus(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_JUMIO_STATUS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", chainId = "",tokenVal="",idSenderGlobal="";
		Map<String, String> respMap = new HashMap<String, String>();
		Map<String, String> propMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler viaLogin : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			if(null != requestDto.getMethod() && !"".equals(requestDto.getMethod()))
				api.setReqMethod(requestDto.getMethod());
			else
				api.setReqMethod("GET");

			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			tokenVal=requestDto.getLoginToken()==null ? "" : (String)requestDto.getLoginToken();
			idSenderGlobal=requestDto.getIdSenderGlobal()==null ? "" : (String)requestDto.getIdSenderGlobal();
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("Authorization", "Bearer "+tokenVal);
			
			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			//if("true".equals(useCookie))
			siginCookie = viaQryCntrl.getClientHeadersDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("X-Client-Headers", siginCookie);
			//Cookie section ends
			
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), idSenderGlobal));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData 	= new ArrayList();
						
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(requestDto.getEmailId().toUpperCase()); 		//loginId 2
			viaData.add(apiname); 						//requestType 3
			viaData.add(api.getRequestBody());			//apiRequest 4
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}

			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap.containsKey("status"))
					{
						status = "S";
						respMap.put("status", status);
						respMap.put("message", (tempRespMap.containsKey("message") ? (String)  tempRespMap.get("message") : "").trim());
						respMap.put("shouldInitSession", (tempRespMap.containsKey("shouldInitSession") ? (String)  tempRespMap.get("shouldInitSession") : "").trim());
						respMap.put("apiStatus", (tempRespMap.containsKey("status") ? (String)  tempRespMap.get("status") : "").trim());
					}
					else
					{
						status = "F";
						respMap.put("status", status);
						respMap.put("message", "Jumio status Failed");
					}
				}
				catch(Throwable t)
				{
					respMap.put("actualResponse", res.trim());
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							//6
				viaData.add(status);						//api response 7
				viaData.add("");							//8
				viaData.add(""); 							//session 9
				viaData.add(""+insertResult); 				//txnViaId 10
				viaData.add(""); 							//link_token 11
				viaData.add(""); 							// 12
				viaData.add(""); 							// 13
				viaData.add(""); 							// 14
				viaData.add(""); 							// 15
				viaData.add("");							// 16
				viaData.add("");							// 17
				viaData.add("");							// 18
				viaData.add(""); 							// 19 expiryTokenDate
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viAmericaPriceQuote(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "PRICE_QUOTE", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
				
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setSenderuuid((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
					requestDto.setLoginId((loginResMap.containsKey("loginId") ? loginResMap.get("loginId") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}			
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdCountry(), requestDto.getIdDelivery(), requestDto.getIdpayout(), requestDto.getSenderuuid(), requestDto.getAmountToSend(),(requestDto.getCouponCode() == null ? "" : requestDto.getCouponCode())));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getApiUrl());				// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("exchangeRate"))
					{
						status = "S";
												
						respMap.put("exchangeRate", (String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate"));
						respMap.put("fees", (String)tempRespMap.get("fees") == null ? "" : (String)tempRespMap.get("fees"));
						respMap.put("totalToPay", (String)tempRespMap.get("totalToPay") == null ? "" : (String)tempRespMap.get("totalToPay"));
						respMap.put("amount", String.valueOf(tempRespMap.get("amount")) == null ? "" : String.valueOf(tempRespMap.get("amount")));
						respMap.put("totalToBePay", (String)tempRespMap.get("totalToBePay") == null ? "" : (String)tempRespMap.get("totalToBePay"));
						respMap.put("isoCurrency", (String)tempRespMap.get("isoCurrency") == null ? "" : (String)tempRespMap.get("isoCurrency"));
						respMap.put("taxes", (String)tempRespMap.get("taxes") == null ? "" : (String)tempRespMap.get("taxes"));
						respMap.put("message", String.valueOf(tempRespMap.get("messages")) == null ? "" : String.valueOf(tempRespMap.get("messages")));
						
						String message = String.valueOf(tempRespMap.get("messages")) == null ? "" : String.valueOf(tempRespMap.get("messages"));
						
						if(null != message && !"".equals(message) && !"null".equalsIgnoreCase(message))
						{						
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(message);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
							
							String Promo	= (String)tempRespMap.get("Promo")	== null ? "" : (String)tempRespMap.get("Promo");
							
							if(null != Promo && !"".equals(Promo))
							{
								if("Invalid".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoInvalid_"+requestDto.getGroupId(),language);
								
								if("Empty".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoEmpty_"+requestDto.getGroupId(),language);
								
								if("Expired".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoExpired_"+requestDto.getGroupId(),language);
								
								/*if("Used".equalsIgnoreCase(Promo))
									Promo = EnvProperties.getMessage("message.user.ccPromoUsed_"+requestDto.getGroupId(),language);*/
								
							}
							
							respMap.put("Promo",Promo);
						}
					}
					else
					{
						if(null != tempRespMap && tempRespMap.containsKey("errors"))
						{
							status = "F";
							String errors = (String)tempRespMap.get("errors") == null ? "" : (String)tempRespMap.get("errors");
							
							try 
							{
								if(!"".equals(errors == null ? "" : errors) && errors.startsWith("["))
								{
									org.json.JSONArray arrJson = new org.json.JSONArray(errors);
																										
									String[] jsonArr = null;
	
									for (int i=0; i<arrJson.length(); i++) //String.valueOf(
									{
										org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
											
										tempRespMap = new HashMap();
										reqData = new ArrayList();
										reqData.add(jsonProductObject.toString());
										
										tempRespMap = trjsonp.readJSONRequestData(reqData);
										
										String message = tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "";	
										
										if(null != message && !"".equals(message))
										{
											if(message.contains("Pricing rule does not exist"))
												message = EnvProperties.getMessage("message.user.pricingLimit_"+requestDto.getGroupId(),language);
											
											respMap.put("message", message);
											break;
										}
									}
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
							}
						}
						else
						{
							status = "F";
							respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
							respMap.put("validationMessage", (String)tempRespMap.get("validationMessage") == null ? "" : (String)tempRespMap.get("validationMessage"));
						}							
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add(requestDto.getSenderuuid());	// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add((String)respMap.get("exchangeRate") == null ? "" : (String)respMap.get("exchangeRate")); // 12-conversionRate
				viaData.add((String)respMap.get("fees") == null ? "" : (String)respMap.get("fees")); // 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add(requestDto.getIdpayout());		// 18 payer
				viaData.add(requestDto.getIdPayment() == null ? "" : requestDto.getIdPayment()); // 19 achAccountId
				viaData.add(requestDto.getCouponCode() == null ? "" : requestDto.getCouponCode()); // 20 promoCode
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> viaSignout(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_SIGNOUT", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getEmailId());			
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
							
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getEmailId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{	
						if("success".equalsIgnoreCase((String)tempRespMap.get("exchangeRate") == null ? "" : (String)tempRespMap.get("exchangeRate")))
							status = "S";
						else
							status = "F";
					}
					else
					{
						status = "F";
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add("");							// 12-conversionRate
				viaData.add("");							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add("");							// 18 payer
				viaData.add(""); 							// 19 achAccountId
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> getViaPromoLists(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIA_PROMO_LIST", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId)));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getEmailId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
				
			//delete old promo list api data
			try
			{
				int deleteResult = viaQryCntrl.deleteViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling deleteViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap && tempRespMap.containsKey("promoCode"))
					{	
						String promoCode = (String)tempRespMap.get("promoCode") == null ? "" : (String)tempRespMap.get("promoCode");
							
						respMap.put("promoList", promoCode);
						
						if(!"".equals(promoCode))
							status = "S";
						else
							status = "F";
					}
					else
					{
						status = "F";
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add("");							// 12-conversionRate
				viaData.add("");							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add("");							// 18 payer
				viaData.add(""); 							// 19 achAccountId
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> getCityStateExist(ViAmericaCountryRequestDTO requestDto) 
	{
		String apiname = "GET_CITIES_STATES", res = "", status = "F", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			api.setReqMethod("GET");
			HashMap<String,String> propMap = new HashMap<>();
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), (requestDto.getIdCountry() == null ? "" : requestDto.getIdCountry()), requestDto.getIdState()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
				
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}			
			
			Logger.log("\n Response for api " + apiname + " : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{				
				if(res.indexOf("id") > -1)
				{
					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(res);
																							
						String[] jsonArr = null;

						for (int i=0; i<arrJson.length(); i++) //String.valueOf(
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
																					
							if((String.valueOf(jsonProductObject.get("value")) == null ? "" : String.valueOf(jsonProductObject.get("value")).trim()).equalsIgnoreCase((requestDto.getCity() == null ? "" : requestDto.getCity()).trim()))
							{
								status = "S";
								break;
							}							
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}			
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}

		respMap.put("status", status);	
		
		return respMap;
	}
	
	public Map<String, String> viapagosLogin(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIAPAGOS_LOGIN", res = "", status = "F", companyCode = "", username = "", password = "", readTimeOut = "", connectionTimeOut = "", expTokenDate = "", token = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
			
			readTimeOut			= getViapagosPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getViapagosPropVal(requestDto.getGroupId(),connectionTimedOut);
			companyCode			= getViapagosPropVal(requestDto.getGroupId(),"companyCode");
			username			= getViapagosPropVal(requestDto.getGroupId(),"username");
			password			= getViapagosPropVal(requestDto.getGroupId(),"password");
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getViapagosPropVal(requestDto.getGroupId(),baseUrl)));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");

			api.setReqPropertyMap(reqPropertyMap);
			
			// set request parameters
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add(companyCode);	//companyCode
			reqValueList.add(username);		//username
			reqValueList.add(password);		//password
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

			viaQryCntrl 		= new ViAmericaIntegrationController();
			ArrayList viaData 	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(apiname); 						//requestType 2
			viaData.add(api.getRequestBody());			//apiRequest 3
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaPagosDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaPagosDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > -1)
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}			
			
			Logger.log("\n Response for api " + apiname + " : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{	
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(res);
				
				tempRespMap = trjsonp.readJSONRequestData(reqData);
				
				status = (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status");
				
				if("success".equalsIgnoreCase(status))
				{
					status = "S";
					respMap.put("id_token", (String)tempRespMap.get("token") == null ? "" : (String)tempRespMap.get("token"));
											
					token = (String)tempRespMap.get("token") == null ? "" : (String)tempRespMap.get("token");
					
					try 
					{
						if(null != token && !"".equals(token))
						{
							java.util.Base64.Decoder decoder = java.util.Base64.getUrlDecoder();
				            String[] parts = token.split("\\."); // split out the "parts" (header, payload and signature)

				            String payloadJson = new String(decoder.decode(parts[1]));
							
				            trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
							
							tempRespMap = new HashMap();
							reqData = new ArrayList();
							reqData.add(payloadJson);
							
							tempRespMap = trjsonp.readJSONRequestData(reqData);
														
							String expToken = (String)tempRespMap.get("exp") == null ? "" : (String)tempRespMap.get("exp");
							
							long seconds = Long.valueOf(expToken);
							long millis = seconds * 1000;
							
							Date date = new Date(millis);
							
							//decrease token exp time
							Calendar cal = Calendar.getInstance();
							cal.setTime(date);
							cal.add(Calendar.MINUTE, -3);
							date = cal.getTime();
							
							SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ENGLISH);
							sdf.setTimeZone(TimeZone.getTimeZone("IST"));
							expTokenDate = sdf.format(date);
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error in decoding JWT data : " , "Receiver.java","Receiver_VIA_Service", t, Logger.CRITICAL,requestDto.getGroupId());
					}
				}
				else
				{
					status = "F";
					respMap.put("message", (String)tempRespMap.get("responseMessage") == null ? "" : (String)tempRespMap.get("responseMessage"));
				}
				
				viaData.add(res);			//5
				viaData.add(status);		//6
				viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));	//7
				viaData.add(token);			//8
				viaData.add(expTokenDate);	//9
				viaData.add(""+insertResult);	//10 txnViaPid
				viaData.add("");	//11 rgtn
				viaData.add("");	//12 transactionNumber
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaPagosDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaPagosDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}

		respMap.put("status", status);	
		
		return respMap;
	}

	public Map<String, String> getTransactions(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIAPAGOS_TRANSACTIONS", res = "", status = "F", transactionCount = "", readTimeOut = "", connectionTimeOut = "", transactionStatus = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getViapagosPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getViapagosPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				transactionCount = propMap.get("transactionCount")	== null ? "" : propMap.get("transactionCount");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
							
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getViapagosPropVal(requestDto.getGroupId(),"baseUrlrs")));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken());

			api.setReqPropertyMap(reqPropertyMap);
			
			// set request parameters
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add(transactionCount);	//companyCode
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString() + "\n api Request : " + api.getRequestBody(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

			viaQryCntrl 		= new ViAmericaIntegrationController();
			ArrayList viaData 	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(apiname); 						//requestType 2
			viaData.add(api.getRequestBody());			//apiRequest 3
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaPagosDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaPagosDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > -1)
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}			
			
			Logger.log("\n Response for api " + apiname + " : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{	
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				try 
				{
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap && res.contains("transactionInfo"))
					{
						String transactionInfo = (String)tempRespMap.get("transactionInfo") == null ? "" : (String)tempRespMap.get("transactionInfo");
					
						if(transactionInfo.startsWith("["))
						{
							status = "S";							
						}
					}
					else
					{
						status = "F";
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in decoding JWT data : " , "Receiver.java","Receiver_VIA_Service", t, Logger.CRITICAL,requestDto.getGroupId());
				}				
				
				respMap.put("res", res);	
				
				viaData.add(res);			//5
				viaData.add(status);		//6
				viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));	//7
				viaData.add("");			//8
				viaData.add("");			//9
				viaData.add(""+insertResult);	//10 txnViaPid
				viaData.add("");	//11 rgtn
				viaData.add("");	//12 transactionNumber
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaPagosDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaPagosDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}

		respMap.put("status", status);	
		
		return respMap;
	}

	public Map<String, String> transactionConfirm(ViAmericaTxnRequestDTO requestDto) 
	{
		String apiname = "VIAPAGOS_TRANSACTIONS_CONFIRM", res = "", status = "F", transactionCount = "", readTimeOut = "", connectionTimeOut = "", transactionStatus = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("DELETE");
			
			try
			{
				readTimeOut			= getViapagosPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getViapagosPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getViapagosPropVal(requestDto.getGroupId(),"baseUrlrs")));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken());

			api.setReqPropertyMap(reqPropertyMap);
			
			String txnList		= requestDto.getTransactionNumber() == null ? "" : requestDto.getTransactionNumber();
			String statusList	= requestDto.getStatusCode() == null ? "" : requestDto.getStatusCode();
			String statusDesc	= requestDto.getStatusDesc() == null ? "" : requestDto.getStatusDesc();
			String requestBody	= api.getRequestBody() == null ? "" : api.getRequestBody();

			Logger.log("\n requestBody : "+ requestBody,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			try
			{
				if(txnList.lastIndexOf(",") > -1)
					txnList = txnList.substring(0,txnList.length()-1);
				
				if(statusList.lastIndexOf(",") > -1)
					statusList = statusList.substring(0,statusList.length()-1);
				
				if(statusDesc.lastIndexOf(",") > -1)
					statusDesc = statusDesc.substring(0,statusDesc.length()-1);
				
				// set request parameters
				ArrayList<String> reqValueList = new ArrayList<>();
				
				String txnListArr[]		= txnList.split(",",-1);
				String statusListArr[]	= statusList.split(",",-1);
				String statusDescarr[]	= statusDesc.split(",",-1);
				
				Logger.log("txnListArr.length : "+ txnListArr.length,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				
				if(txnListArr.length > 1)
				{
					//code to pass values in json array
					org.json.JSONObject jsonObject = new org.json.JSONObject(requestBody);
					
					JSONArray transactionListArr = (JSONArray)jsonObject.get("transactionList");
				
					List<JSONObject> jsonReqObj = new ArrayList<JSONObject> (txnListArr.length); 
					
					String transactionList = String.valueOf(transactionListArr.get(0)) == null ? "" : String.valueOf(transactionListArr.get(0));
		
					transactionListArr.remove(0);
					
					Logger.log("transactionList : "+ transactionList,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
										
					String key = "";
							
					//get get name
					Iterator<String> iterator = jsonObject.keys();
					while (iterator.hasNext()) 
					{
						key = iterator.next();	
					}
			        
					try
					{
						for (int i = 0; i < txnListArr.length; i++) 
						{
							String transactionListVal = transactionList.replace("{0}", txnListArr[i]).replace("{1}", statusListArr[i]).replace("{2}", statusDescarr[i]);
							
							JSONObject obj = new JSONObject(transactionListVal);
							    
							jsonReqObj.add(obj);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error while setting values of transactionList for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
										
					Logger.log("jsonReqObj : "+ jsonReqObj,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
					
					jsonObject.put(key,jsonReqObj);
					
					api.setReqParamCount(0);
					api.setRequestBody(jsonObject.toString());
					
					Logger.log("jsonObject : "+ jsonObject,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				}
				else
				{
					reqValueList.add(txnList);		//transactionNumber
					reqValueList.add(statusList);	//statusCode
					reqValueList.add(statusDesc);	//statusDescription
					
					api.setReqValueList(reqValueList);
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error while generating array json for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString() + "\n api Request : " + api.getRequestBody(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

			viaQryCntrl 		= new ViAmericaIntegrationController();
			ArrayList viaData 	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(apiname); 						//requestType 2
			viaData.add(api.getRequestBody());			//apiRequest 3
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaPagosDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaPagosDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > -1)
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}			
			
			Logger.log("\n Response for api " + apiname + " : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String responseCode = "", responseMessage = "", transactionNumber = "";
			
			if(null != res && !"".equals(res))
			{	
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				try 
				{
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap && res.contains("transactionInfo"))
					{
						String transactionInfo = (String)tempRespMap.get("transactionInfo") == null ? "" : (String)tempRespMap.get("transactionInfo");
					
						if(transactionInfo.startsWith("["))
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(transactionInfo);
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

								responseCode += ((String)jsonProductObject.get("responseCode") == null ? "" : (String)jsonProductObject.get("responseCode")).trim()+",";
								responseMessage += ((String)jsonProductObject.get("responseMessage") == null ? "" : (String)jsonProductObject.get("responseMessage")).trim()+",";
								transactionNumber += ((String)jsonProductObject.get("transactionNumber") == null ? "" : (String)jsonProductObject.get("transactionNumber")).trim()+",";				            	
							}
						}
					}
					else
					{
						status = "F";
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in parsing response data : " , "Receiver.java","Receiver_VIA_Service", t, Logger.CRITICAL,requestDto.getGroupId());
				}				
				
				if(responseCode.lastIndexOf(",") > -1)
					responseCode = responseCode.substring(0,responseCode.length()-1);
				
				if(responseMessage.lastIndexOf(",") > -1)
					responseMessage = responseMessage.substring(0,responseMessage.length()-1);
				
				if(transactionNumber.lastIndexOf(",") > -1)
					transactionNumber = transactionNumber.substring(0,transactionNumber.length()-1);
				
	            respMap.put("responseCode", responseCode.trim());
				respMap.put("responseMessage", responseMessage.trim());
				respMap.put("transactionNumber", transactionNumber.trim());	
				
				if(!"".equalsIgnoreCase((String)respMap.get("responseCode") == null ? "" : (String)respMap.get("responseCode")))
					status = "S";
				
				viaData.add(res);			//5
				viaData.add(status);		//6
				viaData.add((String)respMap.get("responseMessage") == null ? "" : (String)respMap.get("responseMessage"));	//7
				viaData.add("");			//8
				viaData.add("");			//9
				viaData.add(""+insertResult);	//10 txnViaPid
				viaData.add(requestDto.getRgtn());	//11 rgtn
				viaData.add((String)respMap.get("transactionNumber") == null ? "" : (String)respMap.get("transactionNumber"));	//12 transactionNumber
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaPagosDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaPagosDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}

		respMap.put("status", status);	
		
		return respMap;
	}

	public Map<String, String> transactionConfirmPayment(ViapagosRequestDTO requestDto) 
	{
		String apiname = "VIAPAGOS_TRANSACTIONS_CONFIRM_PAYMENT", res = "", status = "F", transactionCount = "", readTimeOut = "", connectionTimeOut = "", transactionStatus = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				readTimeOut			= getViapagosPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getViapagosPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getViapagosPropVal(requestDto.getGroupId(),"baseUrlrs")));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken());

			api.setReqPropertyMap(reqPropertyMap);
			
			// set request parameters
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add(requestDto.getTransactionNumber());			//transactionNumber
			reqValueList.add(requestDto.getPayerInternalTransactionNumber());	//payerInternalTransactionNumber
			reqValueList.add(requestDto.getCashierProcessPayment());		//cashierProcessPayment
			reqValueList.add(requestDto.getIdentificationType());			//identificationType
			reqValueList.add(requestDto.getIdentificationDesc());			//identificationDesc
			reqValueList.add(requestDto.getIdentificationNumber());			//identificationNumber
			reqValueList.add(requestDto.getPhone());						//phone
			
			reqValueList.add(requestDto.getPaymentDate());				//paymentDate
			reqValueList.add(requestDto.getLocationCity());				//locationCity
			reqValueList.add(requestDto.getLocationStateISO());			//locationStateISO
			reqValueList.add(requestDto.getLocationCode());				//locationCode
			reqValueList.add(requestDto.getLocationLongitude());		//locationLongitude
			reqValueList.add(requestDto.getLocationLatitude());			//locationLatitude
			
			reqValueList.add(requestDto.getSettlementAmount());			//settlementAmount
			reqValueList.add(requestDto.getSettlementRate());			//settlementRate
			reqValueList.add(requestDto.getSettlementCurrencyIso());	//settlementCurrencyIso
						
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString() + "\n api Request : " + api.getRequestBody(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

			viaQryCntrl 		= new ViAmericaIntegrationController();
			ArrayList viaData 	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(apiname); 						//requestType 2
			viaData.add(api.getRequestBody());			//apiRequest 3
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaPagosDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaPagosDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > -1)
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}			
			
			Logger.log("\n Response for api " + apiname + " : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{	
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				try 
				{
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
										    		
					if(null != tempRespMap && res.contains("transactionInfo"))
					{
						String transactionInfo = (String)tempRespMap.get("transactionInfo") == null ? "" : (String)tempRespMap.get("transactionInfo");
					
						if(transactionInfo.startsWith("["))
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(transactionInfo);
							
							for(int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

					            respMap.put("responseCode", String.valueOf(jsonProductObject.get("responseCode") == null ? "" : jsonProductObject.get("responseCode")).trim());
								respMap.put("responseMessage", String.valueOf(jsonProductObject.get("responseMessage") == null ? "" : jsonProductObject.get("responseMessage")).trim());
								respMap.put("transactionNumber", String.valueOf(jsonProductObject.get("transactionNumber") == null ? "" : jsonProductObject.get("transactionNumber")).trim());					            	
							}
						}
					}
					else
					{
						status = "F";
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in decoding JWT data : " , "Receiver.java","Receiver_VIA_Service", t, Logger.CRITICAL,requestDto.getGroupId());
				}				
				
				if("000".equalsIgnoreCase((String)respMap.get("responseCode") == null ? "" : (String)respMap.get("responseCode")))
					status = "S";
				
				viaData.add(res);			//5
				viaData.add(status);		//6
				viaData.add((String)respMap.get("responseMessage") == null ? "" : (String)respMap.get("responseMessage"));	//7
				viaData.add("");			//8
				viaData.add("");			//9
				viaData.add(""+insertResult);	//10 txnViaPid
				viaData.add(requestDto.getRgtn());	//11 rgtn
				viaData.add((String)respMap.get("transactionNumber") == null ? "" : (String)respMap.get("transactionNumber"));	//12 transactionNumber
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaPagosDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaPagosDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}

		respMap.put("status", status);	
		
		return respMap;
	}

	public Map<String, String> getChangesList(ViAmericaRequestDTO requestDto) 
	{
		String apiname = "VIAPAGOS_CHANGES_LIST", res = "", status = "F", transactionCount = "", readTimeOut = "", connectionTimeOut = "", transactionStatus = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			HashMap<String,String> propMap = new HashMap<>();
			
			try
			{
				propMap = viaQryCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
				
				readTimeOut			= getViapagosPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getViapagosPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				transactionCount = propMap.get("transactionCount")	== null ? "" : propMap.get("transactionCount");
			}
			else
			{
				Logger.log( "Api  properties not found for viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
							
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getViapagosPropVal(requestDto.getGroupId(),"baseUrlrs")));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken());

			api.setReqPropertyMap(reqPropertyMap);
			
			// set request parameters
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add(transactionCount);	//companyCode
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString() + "\n api Request : " + api.getRequestBody(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

			viaQryCntrl 		= new ViAmericaIntegrationController();
			ArrayList viaData 	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(apiname); 						//requestType 2
			viaData.add(api.getRequestBody());			//apiRequest 3
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaPagosDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaPagosDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > -1)
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}			
			
			Logger.log("\n Response for api " + apiname + " : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{	
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				try 
				{
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap && res.contains("orderChanges"))
					{
						String orderChanges = (String)tempRespMap.get("orderChanges") == null ? "" : (String)tempRespMap.get("orderChanges");
					
						if(orderChanges.startsWith("["))
						{
							status = "S";							
						}
					}
					else
					{
						status = "F";
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in decoding JWT data : " , "Receiver.java","Receiver_VIA_Service", t, Logger.CRITICAL,requestDto.getGroupId());
				}				
				
				respMap.put("res", res);	
				
				viaData.add(res);			//5
				viaData.add(status);		//6
				viaData.add((String)respMap.get("message") == null ? "" : (String)respMap.get("message"));	//7
				viaData.add("");			//8
				viaData.add("");			//9
				viaData.add(""+insertResult);	//10 txnViaPid
				viaData.add("");	//11 rgtn
				viaData.add("");	//12 transactionNumber
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaPagosDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaPagosDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}

		respMap.put("status", status);	
		
		return respMap;
	}

	public Map<String, String> confirmChange(ViAmericaTxnRequestDTO requestDto) 
	{

		String apiname = "VIAPAGOS_CONFIRM_CHANGE", res = "", status = "F", transactionCount = "", readTimeOut = "", connectionTimeOut = "", transactionStatus = "";

		Map<String, String> respMap = new HashMap<String, String>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			try
			{
				readTimeOut			= getViapagosPropVal(requestDto.getGroupId(),readTimedOut);
				connectionTimeOut	= getViapagosPropVal(requestDto.getGroupId(),connectionTimedOut);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() viaSignup : " + api.toString() ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),getViapagosPropVal(requestDto.getGroupId(),"baseUrlrs")));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("Authorization", "Bearer " + requestDto.getViaIdToken());

			api.setReqPropertyMap(reqPropertyMap);
			
			// set request parameters
			ArrayList<String> reqValueList = new ArrayList<>();
			
			reqValueList.add(requestDto.getTransactionNumber());	//transactionNumber
			reqValueList.add(requestDto.getStatusCode());			//statusCode
			reqValueList.add(requestDto.getStatusDesc());			//statusDescription
			reqValueList.add(requestDto.getTypeOperation());		//typeOperation
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString() + "\n api Request : " + api.getRequestBody(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());

			viaQryCntrl 		= new ViAmericaIntegrationController();
			ArrayList viaData 	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		//0
			viaData.add(requestDto.getUserId());		//userId createdBy 1
			viaData.add(apiname); 						//requestType 2
			viaData.add(api.getRequestBody());			//apiRequest 3
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaPagosDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaPagosDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > -1)
			{
				res = api.executeApi();
			}
			else
			{
				status = "U";
				
				Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
			}			
			
			Logger.log("\n Response for api " + apiname + " : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{	
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				try 
				{
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(null != tempRespMap)
					{
						respMap.put("responseCode", String.valueOf(tempRespMap.get("responseCode") == null ? "" : tempRespMap.get("responseCode")).trim());
						respMap.put("responseMessage", String.valueOf(tempRespMap.get("responseMessage") == null ? "" : tempRespMap.get("responseMessage")).trim());					
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in decoding JWT data : " , "Receiver.java","Receiver_VIA_Service", t, Logger.CRITICAL,requestDto.getGroupId());
				}				
				
				if("000".equalsIgnoreCase((String)respMap.get("responseCode") == null ? "" : (String)respMap.get("responseCode")))
					status = "S";
				
				viaData.add(res);			//5
				viaData.add(status);		//6
				viaData.add((String)respMap.get("responseMessage") == null ? "" : (String)respMap.get("responseMessage"));	//7
				viaData.add("");			//8
				viaData.add("");			//9
				viaData.add(""+insertResult);	//10 txnViaPid
				viaData.add(requestDto.getRgtn());	//11 rgtn
				viaData.add((String)respMap.get("transactionNumber") == null ? "" : (String)respMap.get("transactionNumber"));	//12 transactionNumber
							
				int updateResult = -1;

				try
				{
					updateResult = viaQryCntrl.updateViaPagosDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaPagosDetails for api " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}

		respMap.put("status", status);	
		
		return respMap;
	}

	public Map<String, String> getRRSRule(ViAmericaRequestDTO requestDto)
	{
		String apiname = "GET_RRS_RULE", res = "", status = "", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId), requestDto.getIdSenderGlobal(), requestDto.getRecipientUUID()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));

			//Cookie section
			String useCookie = EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("VIA_USE_COOKIES_"+requestDto.getGroupId());

			String siginCookie = "";
			if("true".equals(useCookie))
				siginCookie = viaQryCntrl.getCookieDetails("VIA_SIGNIN",requestDto.getUserId(),requestDto.getGroupId()); //get cookie details
				
			if(null != siginCookie && !"".equals(siginCookie))
				reqPropertyMap.put("Cookie", siginCookie);
			//Cookie section ends
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getEmailId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getApiUrl());				// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap!=null && tempRespMap.containsKey("customer"))
					{
						String customer = (String)tempRespMap.get("customer") == null ? "" : (String)tempRespMap.get("customer");
						
						tempRespMap = new HashMap();
						reqData = new ArrayList();
						reqData.add(customer);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						status = "S";
						respMap.put("customerStatus", (String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status"));
					}
					else
					{
						status = "F";
						respMap.put("message", (String)tempRespMap.get("message") == null ? "" : (String)tempRespMap.get("message"));
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add(""); 							// 12-conversionRate
				viaData.add("");  							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add(requestDto.getRecipientUUID());	// 18-payer
				viaData.add(requestDto.getSendUserId());	// 19-nickName
				viaData.add("");							// 20-taxes
				viaData.add("");							// 21-promoCode
				viaData.add("IN");							// 22-receiverCountryCode
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> receiptGenerator(ViAmericaTxnRequestDTO requestDto)
	{
		String apiname = "VIA_RECEIPT_GENERATOR", res = "", status = "F", chainId = "", apiKey = "", readTimeOut = "", connectionTimeOut = "";

		Map<String, String> respMap = new HashMap<>();
		
		ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler : " + api.toString() + "\n apiname : " + apiname, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			//get signin token
			try
			{
				ViAmericaRequestDTO requestDto1 = new ViAmericaRequestDTO();
				
				requestDto1.setGroupId(requestDto.getGroupId());
				requestDto1.setUserId(requestDto.getUserId());
				
				Map<String, String> loginResMap = viaLogin(requestDto1);
				
				if(null != loginResMap && "S".equals((loginResMap.containsKey("status") ? loginResMap.get("status") : "").trim()))
				{
					requestDto.setViaIdToken((loginResMap.containsKey("id_token") ? loginResMap.get("id_token") : "").trim());
					requestDto.setIdSenderGlobal((loginResMap.containsKey("idSenderGlobal") ? loginResMap.get("idSenderGlobal") : "").trim());					
				}
				else
				{
					String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
										
					respMap.put("status", "F");
					respMap.put("actualResponse", "");
					respMap.put("message", EnvProperties.getMessage("message.user.viaSigninTokenExpired_"+requestDto.getGroupId(),language));	
					
					return respMap;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling viaLogin for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			api.setReqMethod("POST");
			
			readTimeOut			= getPropVal(requestDto.getGroupId(),readTimedOut);
			connectionTimeOut	= getPropVal(requestDto.getGroupId(),connectionTimedOut);
					
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
							
			// set path parameters to API URL, example
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(), getPropVal(requestDto.getGroupId(),baseUrl), getPropVal(requestDto.getGroupId(),viaChainId),requestDto.getTransactionUUID()));
				
			HashMap<String,String> reqPropertyMap = new HashMap<>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("language", "en");
			reqPropertyMap.put("x-api-key", getPropVal(requestDto.getGroupId(),viaApiKey));
			reqPropertyMap.put("Authorization", "Bearer " + (requestDto.getViaIdToken() == null ? "" : requestDto.getViaIdToken()));
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(requestDto.getExtension());			
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
							
			viaQryCntrl 		= new ViAmericaIntegrationController();			
			ArrayList viaData	= new ArrayList();
			
			viaData.add(requestDto.getGroupId());		// 0-groupId
			viaData.add(requestDto.getUserId());		// 1-userId/createdBy 
			viaData.add(requestDto.getLoginId().toUpperCase()); 		// 2-loginId 
			viaData.add(apiname); 						// 3-requestType 
			viaData.add(api.getRequestBody());			// 4-apiRequest 
			viaData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 5-createdUlId 
						
			int insertResult = -1;
			
			try
			{
				insertResult = viaQryCntrl.insertViaDetails(viaData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					if(tempRespMap != null)
					{	
						if("success".equalsIgnoreCase((String)tempRespMap.get("status") == null ? "" : (String)tempRespMap.get("status")))
							status = "S";
						
						String receiptUrl = tempRespMap.containsKey("receiptUrl") ? (String)tempRespMap.get("receiptUrl") : "";
						
						respMap.put("receiptUrl", receiptUrl);
					}
					
					respMap.put("status", status);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				viaData.add(res);							// 6-viaResponse
				viaData.add(status);						// 7-viaApiStatus/api response 
				viaData.add("");							// 8-viaUuid
				viaData.add(""); 							// 9-session/viaSession 9
				viaData.add(""+insertResult); 				// 10-txnViaId 
				viaData.add(""); 							// 11-id_token/viaId_token 
				viaData.add("");							// 12-conversionRate
				viaData.add("");							// 13-fee
				viaData.add("");  							// 14-minAmount
				viaData.add("");  							// 15-maxAmount
				viaData.add("");							// 16-access_token
				viaData.add("");							// 17-refresh_token
				viaData.add("");							// 18 payer
				viaData.add(""); 							// 19 achAccountId
								
				int updateResult = -1;
				
				try
				{
					updateResult = viaQryCntrl.updateViaDetails(viaData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "ViAmericaIntegrations.java", "ViAmericaIntegrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
}

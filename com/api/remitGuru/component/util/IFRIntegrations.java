package com.api.remitGuru.component.util;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import javax.xml.bind.JAXBElement;
import javax.xml.datatype.XMLGregorianCalendar;

import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.webapi.entity.CrmLeadsRequestDTO;
import com.api.remitGuru.webapi.entity.IBLAccountEnquiry;
import com.api.remitGuru.webapi.entity.LoginRequestDTO;
import com.crmnext.api.ArrayOfActionResult;
import com.crmnext.api.ArrayOfObjectSearchCondition;
import com.crmnext.api.ArrayOfSaveRequest;
import com.crmnext.api.CRMnextApi;
import com.crmnext.api.ObjectFactory;
import com.crmnext.api.ProcessMode;
import com.crmnext.api.SaveObject;
import com.crmnext.api.SaveRequest;
import com.crmnext.api.UserContext;
import com.indusind.dev.service.IBLWebServiceProxy;
import com.microsoft.schemas._2003._10.serialization.arrays.ArrayOfKeyValueOfstringstring;
import com.microsoft.schemas._2003._10.serialization.arrays.ArrayOfstring;

public class IFRIntegrations {

	public HashMap<String, String> netBankingApi(ArrayList userData)
	{	
		String groupId = (String)userData.get(0) == null ? "" : (String)userData.get(0);
		String loginId = (String)userData.get(1) == null ? "" : (String)userData.get(1);
		String password = (String)userData.get(2) == null ? "" : (String)userData.get(2);
		
		String apiName = "NETBANKING_API", encKey = "", encLoginId = "", encPassword = "", ifrUserId = "", ifrPassword = "", AppId = "", Channel = "", ServiceName = "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		HashMap<String, String> map = new HashMap<String, String>();
		
		Logger.log("api handler : " + api.toString(), "Integrations.java", apiName, null, Logger.INFO,groupId);
		
		int insertResult = -1;
		
		if("Y".equals(api.getIntgCallFlag()))
		{	
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(groupId,apiName);
				
				if(null != propMap && propMap.size() > 0)
				{
					encKey		= propMap.get("key")			== null ? "" : propMap.get("key");
					ifrUserId	= propMap.get("ifrUserId")		== null ? "" : propMap.get("ifrUserId");
					ifrPassword = propMap.get("ifrPassword")	== null ? "" : propMap.get("ifrPassword");
					AppId 		= propMap.get("AppId")			== null ? "" : propMap.get("AppId");
					Channel 	= propMap.get("Channel")		== null ? "" : propMap.get("Channel");
					ServiceName = propMap.get("ServiceName")	== null ? "" : propMap.get("ServiceName");
				}
				else
				{
					Logger.log(" Api properties not found : " , "Integrations.java", apiName, null, Logger.INFO,groupId);
				} 
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails()", "Integrations.java",apiName, t, Logger.CRITICAL, groupId);
			}				
			
			try
			{
				encLoginId = IIBEncrypter.getAESEncrypted(loginId, encKey);
				encPassword = IIBEncrypter.getAESEncrypted(password, encKey);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling getAESEncrypted", "Integrations.java",apiName, t, Logger.CRITICAL, groupId);
			}
			
			ArrayList<String> reqValueList = new ArrayList<>();
						
			reqValueList.add(""+System.currentTimeMillis()); //RequestID
			reqValueList.add(AppId); //AppId
			reqValueList.add(Channel); //Channel
			reqValueList.add(ServiceName); //ServiceName
			reqValueList.add(ifrUserId); //UserId
			reqValueList.add(ifrPassword); //Password			
			reqValueList.add(""+new Timestamp(System.currentTimeMillis())); //RequestDateTime
			reqValueList.add(encLoginId); //UserId
			reqValueList.add(encPassword); //Password   
			
			api.setReqValueList(reqValueList);
			api.setRequestBodyData();
			
			//Logger.log("getRequestBody() :" + api.getRequestBody()+":", "Integrations.java", apiName, null, Logger.INFO,groupId);
	
			//insert in to Audit table 
			
			IntegrationsController integContrl = new IntegrationsController();
			
			// insert integration SSO data 
			
			ArrayList ssoData = new ArrayList();
			
			ssoData.add(groupId); //groupId 0
			ssoData.add(loginId); //userId 1
			ssoData.add(apiName); //requestType 2
			ssoData.add(api.getRequestBody()); //ssoRequest 3
			ssoData.add(loginId); //createdBy 4
			ssoData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			try
			{
				insertResult = integContrl.insertSSOData(ssoData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertIMPSData", "Integrations.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertSSOData insertResult: " + insertResult , "Integrations.java", apiName, null, Logger.INFO,groupId);
			
			// insert integration SSO data end
			
			if(insertResult > 0)
			{
				try
				{
		            IBLWebServiceProxy proxy = new IBLWebServiceProxy();
		           
		            String response = proxy.executeService(api.getRequestBody());
		           
		            Logger.log("SSO response :" + response, "Integrations.java", apiName, null, Logger.INFO,groupId);
		            
		            HashMap<ArrayList,Object>  resultHM = null;
		            HashMap<ArrayList,Object>  resultHM1 = null;
		            
		            if(null != response && !"".equals(response))
					{
		            	try
		            	{
			            	XmlParser xmlParser = new XmlParser(response);
			
							Map<String,Object> xmlMap = xmlParser.parseXML(response);
							 
							resultHM	= (HashMap<ArrayList,Object>) xmlMap.get("IBLXML");												 
							resultHM1	= (HashMap<ArrayList,Object>) resultHM.get("Body");
							resultHM1	= (HashMap<ArrayList,Object>) resultHM1.get("IFRAUTHResponse");
							
							String Status	= (String) resultHM1.get("Status")	== null ? "" : (String) resultHM1.get("Status");
							String Desc		= (String) resultHM1.get("Desc")	== null ? "" : (String) resultHM1.get("Desc");
							
							map.put("Status", Status);
							map.put("Desc", Desc);
							
							Logger.log("Status :" + Status + "\n Desc : " + Desc, "Integrations.java", apiName, null, Logger.INFO,groupId);
							
							String apiStatus = "F";
							try
							{
								if("000".equals(Status == null ? "" : Status))
								{
									map.put("CIF", (String)resultHM1.get("CIF") == null ? "" : (String)resultHM1.get("CIF"));
									map.put("EmailId",(String)resultHM1.get("EmailId") == null ? "" : (String)resultHM1.get("EmailId"));
									map.put("Address",(String)resultHM1.get("Address") == null ? "" : (String)resultHM1.get("Address"));
									map.put("MobileCountryCode",(String)resultHM1.get("MobileCountryCode") == null ? "" : (String)resultHM1.get("MobileCountryCode"));
									map.put("PostalCode",(String)resultHM1.get("PostalCode") == null ? "" : (String)resultHM1.get("PostalCode"));
									map.put("City",(String)resultHM1.get("City") == null ? "" : (String)resultHM1.get("City"));
									map.put("CustomerType",(String)resultHM1.get("CustomerType") == null ? "" : (String)resultHM1.get("CustomerType"));
									map.put("AccountNumber",(String)resultHM1.get("AccountNumber") == null ? "" : (String)resultHM1.get("AccountNumber"));
									map.put("BeneficiryBank",(String)resultHM1.get("BeneficiryBank") == null ? "" : (String)resultHM1.get("BeneficiryBank"));
									map.put("MobileNumber",(String)resultHM1.get("MobileNumber") == null ? "" : (String)resultHM1.get("MobileNumber"));
									map.put("State",(String)resultHM1.get("State") == null ? "" : (String)resultHM1.get("State"));
									map.put("DOB",(String)resultHM1.get("DOB") == null ? "" : (String)resultHM1.get("DOB"));
									map.put("FullName",(String)resultHM1.get("FullName") == null ? "" : (String)resultHM1.get("FullName"));
									map.put("SchemeCode",(String)resultHM1.get("SchemeCode") == null ? "" : (String)resultHM1.get("SchemeCode"));
									map.put("Country",(String)resultHM1.get("Country") == null ? "" : (String)resultHM1.get("Country"));
									
									if("SUCCESS".equalsIgnoreCase(Desc) && "Y".equalsIgnoreCase((String)map.get("CustomerType") == null ? "" : (String)map.get("CustomerType")))
										apiStatus = "S";								
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error in set response", "Integrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							
							map.put("apiStatus",apiStatus == null ? "" : apiStatus);
							
							int updateResult = -1;
							
							ssoData.add(response); //ssoResponse 6
							ssoData.add(apiStatus); //status 7
							ssoData.add((String)map.get("Desc") == null ? "" : (String)map.get("Desc")); //statusDesc 8
							ssoData.add((String)map.get("CustomerType") == null ? "" : (String)map.get("CustomerType")); //customerType 9
							ssoData.add((String)map.get("CIF") == null ? "" : (String)map.get("CIF")); //CIF 10			
							ssoData.add((String)map.get("FullName") == null ? "" : (String)map.get("FullName")); //fullName 11		
							ssoData.add((String)map.get("EmailId") == null ? "" : (String)map.get("EmailId")); //emailId 12	
							ssoData.add((String)map.get("AccountNumber") == null ? "" : (String)map.get("AccountNumber")); //accountNumber 13		
							ssoData.add((String)map.get("BeneficiryBank") == null ? "" : (String)map.get("BeneficiryBank")); //beneBank 14		
							ssoData.add((String)map.get("SchemeCode") == null ? "" : (String)map.get("SchemeCode")); //schemeCode 15		
							ssoData.add((String)map.get("Address") == null ? "" : (String)map.get("Address")); //address 16		
							ssoData.add((String)map.get("City") == null ? "" : (String)map.get("City")); //city 17		
							ssoData.add((String)map.get("State") == null ? "" : (String)map.get("State")); //state 18		
							ssoData.add((String)map.get("Country") == null ? "" : (String)map.get("Country")); //country 19		
							ssoData.add((String)map.get("PostalCode") == null ? "" : (String)map.get("PostalCode")); //postalCode 20		
							ssoData.add((String)map.get("MobileCountryCode") == null ? "" : (String)map.get("MobileCountryCode")); //mobileCountryCode 21		
							ssoData.add((String)map.get("MobileNumber") == null ? "" : (String)map.get("MobileNumber")); //mobileNumber 22
							ssoData.add(""+insertResult); //ssoId 23
							ssoData.add(""); //sessionId 24
							ssoData.add(""); //merchantId 25
							ssoData.add(""); //backRedirectUrl 26
							ssoData.add(""); //sessionValidateUrl 27
														
							try
							{
								insertResult = integContrl.updateSSOData(ssoData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateSSOData", "Integrations.java", apiName, t, Logger.CRITICAL, groupId);
							}
							
							map.put("insertResult", (""+insertResult));
						}
		            	catch (Throwable t) 
		            	{
		            		Logger.log("Error in parsing response : " + response, "Integrations.java", apiName, t, Logger.CRITICAL, groupId);
		                }
					}
		            else
		            {
		            	Logger.log("Error in getting response : ", "Integrations.java", apiName, null, Logger.INFO, groupId);
		            } 
				}
				catch (Throwable t) 
            	{
            		Logger.log("Error in executeService : ", "Integrations.java",apiName, t, Logger.CRITICAL, groupId);
                }
			}
			else
			{
				Logger.log("SSO Data insertion failed : ", "Integrations.java",apiName, null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "Integrations.java",apiName, null, Logger.INFO,groupId);
		}
		return map;
	}

	public Map<String, String> callCRMLeadService(CrmLeadsRequestDTO crmLeadsRequestDTO) 
	{
		String groupId = crmLeadsRequestDTO.getGroupId() == null ? "" : crmLeadsRequestDTO.getGroupId();
	
		String apiName = "CRMNRLEAD", encKey = "", encLoginId = "", encPassword = "", outputFieldListVal = "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		HashMap<String, String> resMap = new HashMap<String, String>();
		
		Logger.log("api handler : " + api.toString(), "Integrations.java", apiName, null, Logger.INFO,groupId);
		
		int insertResult = -1;
		
		double clientTimeOffSet = 0;
		boolean isSuccess = true, isUTC = false;
		Integer itemId = 0, mapperId = 0;
		
		String apiStatus = "F", itemType = "", processModeValue = "Create", token = "", StatusCodeID = "", Team_Name_Lead = "", RatingID = "", Existing_Customer_Lead = "", Product_Sub_Type_Lead = "", ProductID = "", LeadSource = "", ProductCategoryID = "", LayoutID = "";
		 
		if("Y".equals(api.getIntgCallFlag()))
		{	
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(groupId,apiName);
				
				if(null != propMap && propMap.size() > 0)
				{
					clientTimeOffSet 	= Double.valueOf(propMap.get("clientTimeOffSet") == null ? "" : propMap.get("clientTimeOffSet"));
					isSuccess		 	= Boolean.valueOf(propMap.get("isSuccess") == null ? "" : propMap.get("isSuccess"));
					isUTC 				= Boolean.valueOf(propMap.get("isUTC") == null ? "" : propMap.get("isUTC"));
					itemId				= Integer.valueOf(propMap.get("itemId") == null ? "" : propMap.get("itemId"));
					mapperId 			= Integer.valueOf(propMap.get("mapperId") == null ? "" : propMap.get("mapperId"));
					itemType 			= String.valueOf(propMap.get("itemType") == null ? "" : propMap.get("itemType"));
					token 				= String.valueOf(propMap.get("token") == null ? token : propMap.get("token"));
					StatusCodeID 		= String.valueOf(propMap.get("StatusCodeID") == null ? "" : propMap.get("StatusCodeID"));
					Team_Name_Lead 		= String.valueOf(propMap.get("Team_Name_Lead") == null ? "" : propMap.get("Team_Name_Lead"));
					RatingID 			= String.valueOf(propMap.get("RatingID") == null ? "" : propMap.get("RatingID"));
					Existing_Customer_Lead	= String.valueOf(propMap.get("Existing_Customer_Lead") == null ? "" : propMap.get("Existing_Customer_Lead"));
					Product_Sub_Type_Lead	= String.valueOf(propMap.get("Product_Sub_Type_Lead") == null ? "" : propMap.get("Product_Sub_Type_Lead"));
					ProductID 			= String.valueOf(propMap.get("ProductID") == null ? "" : propMap.get("ProductID"));
					ProductCategoryID	= String.valueOf(propMap.get("ProductCategoryID") == null ? "" : propMap.get("ProductCategoryID"));
					LeadSource 			= String.valueOf(propMap.get("LeadSource") == null ? "" : propMap.get("LeadSource"));
					LayoutID 			= String.valueOf(propMap.get("LayoutID") == null ? "" : propMap.get("LayoutID"));
					outputFieldListVal 	= String.valueOf(propMap.get("outputFieldList") == null ? "" : propMap.get("outputFieldList"));
					
					Logger.log("clientTimeOffSet : " + clientTimeOffSet + "\n isSuccess : " + isSuccess + "\n isUTC : " + isUTC + "\n itemId : " + itemId + "\n mapperId : " + mapperId + "\n itemType : " + itemType + "\n StatusCodeID : " + StatusCodeID + "\n Team_Name_Lead : " + Team_Name_Lead + "\n RatingID : " + RatingID + "\n LeadSource : " + Existing_Customer_Lead + "\n Product_Sub_Type_Lead : " + Product_Sub_Type_Lead + "\n ProductID : " + ProductID + "\n Existing_Customer_Lead : " + LeadSource + "\n ProductCategoryID : " + ProductCategoryID + "\n LayoutID : " + LayoutID + "\n outputFieldListVal : " + outputFieldListVal, "Integrations.java", apiName, null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log(" Api properties not found : " , "Integrations.java", apiName, null, Logger.INFO,groupId);
				} 
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails()", "Integrations.java",apiName, t, Logger.CRITICAL, groupId);
			}				
			
			String outputFieldList [] = {outputFieldListVal};
			
			ArrayList<String> response = new ArrayList<>();            
	        HashMap<String,String> map = new HashMap<String,String>();
            ArrayList<String> customerData = new ArrayList<String>();        	
	            
	        try
	        {
	            if(null != crmLeadsRequestDTO.getProcessModeValue() && !"".equals(crmLeadsRequestDTO.getProcessModeValue()))
	            	processModeValue = crmLeadsRequestDTO.getProcessModeValue();
	            else
	            	processModeValue = "Create";	
	            
	            customerData.add(token == null ? "" : token);
	            customerData.add(itemType == null ? "" : itemType);
	            customerData.add(processModeValue == null ? "" : processModeValue);
	            customerData.add(crmLeadsRequestDTO.getUniqueRefNo() == null ? "" : crmLeadsRequestDTO.getUniqueRefNo());
	            customerData.add(crmLeadsRequestDTO.getCustomerName() == null ? "" : crmLeadsRequestDTO.getCustomerName());
	            customerData.add(crmLeadsRequestDTO.getCustomerMobileNo() == null ? "" : crmLeadsRequestDTO.getCustomerMobileNo());
	            customerData.add(crmLeadsRequestDTO.getCustomerEmailId() == null ? "" : crmLeadsRequestDTO.getCustomerEmailId());
	            customerData.add(crmLeadsRequestDTO.getOtherMobileNo() == null ? "" : crmLeadsRequestDTO.getOtherMobileNo());
	            customerData.add(crmLeadsRequestDTO.getMobileCountryCode() == null ? "" : crmLeadsRequestDTO.getMobileCountryCode());
	            customerData.add(crmLeadsRequestDTO.getCountryName() == null ? "" : crmLeadsRequestDTO.getCountryName());
	            	            
	        	XMLGregorianCalendar expiresOn = null;

	        	//setting Header values
	        	UserContext uc = new UserContext();

	        	uc.setIsSuccess(isSuccess);
	        	uc.setClientTimeOffSet(clientTimeOffSet);
	        	uc.setExpiresOn(expiresOn);
	        	uc.setIsUTC(isUTC);

	        	ObjectFactory objectFactory = new ObjectFactory();

	        	//Setting Token Value
	        	JAXBElement<String> jaxbElement = objectFactory.createUserContextToken((customerData.get(0) == null ? token : customerData.get(0)).toString());
	        	uc.setToken(jaxbElement);	           	            	
	            
	        	//Setting Search Condition Value
	            //ObjectSearchCondition objSearch1 = new ObjectSearchCondition();
	            ArrayOfObjectSearchCondition arrOFObjSearchCond = new ArrayOfObjectSearchCondition();

	            JAXBElement<ArrayOfObjectSearchCondition> jaxSearchCond = objectFactory.createArrayOfObjectSearchCondition(arrOFObjSearchCond);
	            	
	            map.put("Unique_Ref_ No_Lead",customerData.get(3).toString());
	            map.put("LeadSource", LeadSource);//Hard Coded
	            map.put("Customer_Name_Lead", customerData.get(4).toString());
	            map.put("ProductCategoryID", ProductCategoryID);//Hard Coded
	            map.put("ProductID", ProductID);//Hard Coded
	            map.put("Product_Sub_Type_Lead", Product_Sub_Type_Lead);//Hard Coded
	            map.put("MobilePhone", customerData.get(5).toString());
	            map.put("Email", customerData.get(6).toString());
	            map.put("Alternate_Contact_Number_Lead", customerData.get(7).toString());
	            map.put("ISD _Code_Lead", customerData.get(8).toString());
	            map.put("Country_Lead", customerData.get(9).toString());       
	           
	            map.put("Existing_Customer_Lead", Existing_Customer_Lead);//Hard Coded
	            map.put("Remark_Lead", crmLeadsRequestDTO.getRemark_Lead() == null ? "" : crmLeadsRequestDTO.getRemark_Lead());
	            map.put("RatingID", RatingID);//Hard Coded
	            map.put("Team_Name_Lead", Team_Name_Lead);//Hard Coded
	            map.put("LayoutID", LayoutID);//Hard Coded
	            map.put("StatusCodeID", StatusCodeID);//Hard Coded
	            map.put("Lastname", crmLeadsRequestDTO.getLastname() == null ? "0" : crmLeadsRequestDTO.getLastname());
	            
	            Logger.log("request map :" + map, "Integrations.java", apiName, null, Logger.INFO,groupId);
	            
	            ArrayOfKeyValueOfstringstring.KeyValueOfstringstring keyValueOfstringstring;
	            ArrayOfKeyValueOfstringstring arrayOfKey = new ArrayOfKeyValueOfstringstring();


	            for(Map.Entry<String, String> arrlist : map.entrySet()) {
	                keyValueOfstringstring = new ArrayOfKeyValueOfstringstring.KeyValueOfstringstring();
	                keyValueOfstringstring.setKey(arrlist.getKey());
	keyValueOfstringstring.setValue(arrlist.getValue());
	                //obj1.add(keyValueOfstringstring);
	arrayOfKey.getKeyValueOfstringstring().add(keyValueOfstringstring);
	            }

	            JAXBElement<ArrayOfKeyValueOfstringstring> jaxbElementkeyVal = objectFactory.createSaveRequestObjectData(arrayOfKey);

	            ArrayOfstring arrayOfString = new ArrayOfstring();
	arrayOfString.getString().addAll(Arrays.asList(outputFieldList));

	            JAXBElement<ArrayOfstring> outputFieldListNew = objectFactory.createRequestOutputFieldList(arrayOfString);

	            SaveRequest saveReq = new SaveRequest();
	            ArrayOfSaveRequest saveReqArray = new ArrayOfSaveRequest();

	            saveReq.setCondition(jaxSearchCond);//condition
	            saveReq.setItemId(itemId);//itemId
	saveReq.setItemType(customerData.get(1).toString());//itemType
	            saveReq.setMapperId(mapperId);//mapperId
	            saveReq.setObjectData(jaxbElementkeyVal);//objectData
	saveReq.setOutputFieldList(outputFieldListNew);//outputFieldList
	saveReq.setProcessMode(ProcessMode.CREATE);//processMode

	            saveReqArray.getSaveRequest().add(saveReq);

	            JAXBElement<UserContext> jaxUserContext = objectFactory.createSaveObjectUserContext(uc);

	            JAXBElement<ArrayOfSaveRequest> jaxSaveRequest = objectFactory.createArrayOfSaveRequest(saveReqArray);

	            SaveObject sb = new SaveObject();
	            sb.setUserContext(jaxUserContext);
	            sb.setObjectInfo(jaxSaveRequest);

	            CRMnextApi crmApi = new CRMnextApi();

	            ArrayOfActionResult error = crmApi.getBASIC().saveObject(uc, saveReqArray);

	            if(null != error)
	            {  
	                resMap.put("ItemKey", error.getActionResult().get(0).getObjectKey().getValue().getItemKey().getValue().toString());
	                resMap.put("Message", error.getActionResult().get(0).getMessage().getValue().toString());
	                resMap.put("IsSuccess", error.getActionResult().get(0).isIsSuccess().toString());
	            }
	            
				Logger.log(" Message : " + error.getActionResult().get(0).getMessage().getValue().toString() + "\n Is Success : " + error.getActionResult().get(0).isIsSuccess() + "\n Object : " + error.getActionResult().get(0).getObjectKey().getValue().getItemKey().getValue().toString(), "IFRIntegrations.java", apiName, null, Logger.INFO);	            
	        }
	        catch (Throwable t) 
	        {
	        	Logger.log("Error in crm integration method calling", "IFRIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
	        }
	        
	        if("true".equals(resMap.get("IsSuccess") == null ? "" : resMap.get("IsSuccess")))
	        	apiStatus = "S";
			
	        resMap.put("status",apiStatus);
	        		
			Logger.log("resMap :" + resMap, "Integrations.java", apiName, null, Logger.INFO,groupId);
			
			IntegrationsController integContrl = new IntegrationsController();
			
			// insert integration crm data 
			
			ArrayList crmData = new ArrayList();
			
			crmData.add(groupId); //groupId 0
			crmData.add(crmLeadsRequestDTO.getUserId()); //userId 1
			crmData.add(crmLeadsRequestDTO.getCustomerEmailId()); //loginId 2
			crmData.add(apiName); //requestType 3
			crmData.add(""+map.toString().trim()); //request 4
			crmData.add(""+resMap.toString().trim()); //response 5
			crmData.add(apiStatus); //status 6
			crmData.add(resMap.get("ItemKey") == null ? "" : resMap.get("ItemKey")); // 7
			crmData.add(resMap.get("Message") == null ? "" : resMap.get("Message")); // 8
			crmData.add(resMap.get("IsSuccess") == null ? "" : resMap.get("IsSuccess")); // 9
			crmData.add(crmLeadsRequestDTO.getUserId()); //createdBy 10
			crmData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 11
			crmData.add((map.get("Customer_Name_Lead") == null ? "" : map.get("Customer_Name_Lead")).trim()); //customerName 12
			crmData.add((map.get("MobilePhone") == null ? "" : map.get("MobilePhone")).trim()); //mobilePhone 13
			crmData.add((map.get("Country_Lead") == null ? "" : map.get("Country_Lead")).trim()); //countryCode 14
			
			try
			{
				insertResult = integContrl.insertCRMData(crmData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCRMData", "Integrations.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("insertCRMData insertResult: " + insertResult , "Integrations.java", apiName, null, Logger.INFO,groupId);			
		}
		else
		{
			Logger.log("Integartion is stopped due to issues " + api.toString() , "Integrations.java",apiName, null, Logger.INFO,groupId);
		}
		
		return resMap;
	}
		 
 	public String iblAccountEnquiry(IBLAccountEnquiry recvAPIReqDto)
	{
		String apiName="IBL_ACCOUNT_ENQUIRY";
		APIHandler api = new APIHandler(recvAPIReqDto.getGroupId(), "IBL_ACCOUNT_ENQUIRY");
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		/*Logger.log("Daemon Parameters : apiSimulatorFlag : " + api.getApiSimulatorFlagDB() + " intgId : " +  api.getIntgId() + " stopFlag : " + api.getStopFlag() +
				" retryFlag : " + api.getRetryFlag()  + " threshHoldCount : " + api.getThreshHoldCount() + " failCount : " + api.getFailCount() + 
				" intgCallFlag : " + api.getIntgCallFlag() + " intgStopTime : " + api.getStopFlag(), "API_Integrations.java", "API_Integrations", null, Logger.INFO,recvAPIReqDto.getGroupId());*/

		Logger.log(api.toString(), "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());

		String apiStatusRes="",custName="";
		String requestUUID=UUID.randomUUID().toString();
		String serviceRequestId="";
		String serviceRequestVersion="";
		String channelId="";
		String date1=RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
		String date2=RGUtil.getFomattedDate("HH:mm:ss:SSS", new Date());
		String MessageDateTime=date1+"T"+date2;
		String branchId="";
		String soapAction="", readTimeOut = "", connectionTimeOut = "";
		
			
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			IntegrationsController intgCntrl = new IntegrationsController();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(recvAPIReqDto.getGroupId(),apiName);
				
				if(null != propMap && propMap.size() > 0)
				{
					serviceRequestId    	= String.valueOf(propMap.get("serviceRequestId") == null ? "" : propMap.get("serviceRequestId"));
					serviceRequestVersion	= String.valueOf(propMap.get("serviceRequestVersion") == null ? "" : propMap.get("serviceRequestVersion"));
					channelId 				= String.valueOf(propMap.get("channelId") == null ? "" : propMap.get("channelId"));
					branchId 				= String.valueOf(propMap.get("branchId") == null ? "" : propMap.get("branchId"));
					soapAction				= String.valueOf(propMap.get("soapAction") == null ? "" : propMap.get("soapAction"));
					readTimeOut				= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
					connectionTimeOut		= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				}
				else
				{
					Logger.log(" Api properties not found : " , "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());
				} 
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails()", "IFRIntegrations.java",apiName, t, Logger.CRITICAL, recvAPIReqDto.getGroupId());
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "text/xml; charset=utf-8");
			reqPropertyMap.put("SOAPAction", soapAction);
			api.setReqPropertyMap(reqPropertyMap);		

			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(requestUUID); // requestUUID
			reqValueList.add(serviceRequestId); // serviceRequestId
			reqValueList.add(serviceRequestVersion);//serviceRequestVersion
			reqValueList.add(channelId);//channelId
			reqValueList.add(MessageDateTime);//MessageDateTime
			reqValueList.add(recvAPIReqDto.getAccountNo());//accountNo
			reqValueList.add(branchId);//branchId
			
			api.setReqValueList(reqValueList);
			
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());
			
			String res = "";
			
			api.setRequestBodyData();
	
			//insert in to Audit table 
			
			IntegrationsController integContrl = new IntegrationsController();
			
			int insertResult=-1;
			ArrayList iblAccountDtls = new ArrayList();
			
			iblAccountDtls.add(recvAPIReqDto.getGroupId()); //groupId 0
			iblAccountDtls.add(recvAPIReqDto.getUserId()); //userId 1
			iblAccountDtls.add(recvAPIReqDto.getAccountNo()); //accountNo 2
			iblAccountDtls.add(api.getRequestBody()); //ssoRequest 3
			iblAccountDtls.add(recvAPIReqDto.getUserId()); //createdBy 4
			iblAccountDtls.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			try
			{
				insertResult = integContrl.insertiblAccountdtls(iblAccountDtls);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertiblAccountdtls", "IFRIntegrations.java", apiName, t, Logger.CRITICAL, recvAPIReqDto.getGroupId());
			}
			
			Logger.log("insertiblAccountdtls insertResult: " + insertResult , "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());
										
			// insert integration CDCI data end
			if(insertResult > 0)
			{
				api.setReqValueList(reqValueList);
				
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					Logger.log("Daemon is stopped : " + api.toString() , "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());	
				}
				Logger.log("executeApi response() : " + res , "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());
				
				//parse the response							
				
				if(!"".equals(res) && res != null)
				{
					res = res.replace("&lt;", "<").replace("&quot;", "\"").replace("&gt;", ">").replace("&nbsp;", " ").replace("&apos;", "'").replace("&#39;", "'").replace("&amp;", "&");
					
					if(res.contains("<Status>SUCCESS</Status>"))
					{
						HashMap<String, Object> xmlMap = new XmlParser().parseXML(res);
			        	
						//Logger.log("xmlMap : " + xmlMap.toString() , "IFRIntegrations.java", apiName, null, Logger.INFO);
						//Logger.log("soapenv : " + xmlMap.get("soapenv:Envelope") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						
						HashMap<String,Object> body =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
						
						//Logger.log("body : " + body.get("soapenv:Body") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						
						HashMap<String,Object> executeServiceResponse =  (HashMap<String,Object>)body.get("soapenv:Body");
						
						//Logger.log("executeServiceResponse : " + executeServiceResponse.get("p594:executeServiceResponse") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						
						HashMap<String,Object> executeServiceReturn = null;
						
						if(executeServiceResponse.containsKey("p594:executeServiceResponse"))
							executeServiceReturn =  (HashMap<String,Object>)executeServiceResponse.get("p594:executeServiceResponse");
						else						
							executeServiceReturn = (HashMap<String,Object>)executeServiceResponse.get("dlwmin:executeServiceResponse");
						
						//Logger.log("executeServiceReturn : " + executeServiceReturn.get("executeServiceReturn") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> FIXML =  (HashMap<String,Object>)executeServiceReturn.get("executeServiceReturn");
						//Logger.log("FIXML : " + FIXML.get("FIXML") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> Header =  (HashMap<String,Object>)FIXML.get("FIXML");
						//Logger.log("Header : " + Header.get("Header") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> ResponseHeader =  (HashMap<String,Object>)Header.get("Header");
						//Logger.log("ResponseHeader : " + ResponseHeader.get("ResponseHeader") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> HostTransaction =  (HashMap<String,Object>)ResponseHeader.get("ResponseHeader");
						//Logger.log("HostTransaction : " + HostTransaction.get("HostTransaction") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> statusRes =  (HashMap<String,Object>)HostTransaction.get("HostTransaction");
						//Logger.log("Status : " + statusRes.get("Status") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						apiStatusRes=(String)statusRes.get("Status");
						
						HashMap<String,Object> Body =  (HashMap<String,Object>)FIXML.get("FIXML");
						//Logger.log("Body : " + Body.get("Body") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> doGeneralAcctInquiryResponse =  (HashMap<String,Object>)Body.get("Body");
						//Logger.log("doGeneralAcctInquiryResponse : " + doGeneralAcctInquiryResponse.get("doGeneralAcctInquiryResponse") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> GeneralAcctInquiryOutputVO =  (HashMap<String,Object>)doGeneralAcctInquiryResponse.get("doGeneralAcctInquiryResponse");
						//Logger.log("GeneralAcctInquiryOutputVO : " + GeneralAcctInquiryOutputVO.get("GeneralAcctInquiryOutputVO") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> custNamevalue =  (HashMap<String,Object>)GeneralAcctInquiryOutputVO.get("GeneralAcctInquiryOutputVO");
						//Logger.log("custName : " + custNamevalue.get("custName") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						custName=(String)custNamevalue.get("custName");
					}
					else if(res.contains("<Status>FAILURE</Status>"))
					{
						HashMap<String, Object> xmlMap = new XmlParser().parseXML(res);
			        	//Logger.log("xmlMap : " + xmlMap.toString() , "IFRIntegrations.java", apiName, null, Logger.INFO);
						//Logger.log("soapenv : " + xmlMap.get("soapenv:Envelope") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> body =  (HashMap<String,Object>)xmlMap.get("soapenv:Envelope");
						//Logger.log("body : " + body.get("soapenv:Body") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> executeServiceResponse =  (HashMap<String,Object>)body.get("soapenv:Body");
						//Logger.log("executeServiceResponse : " + executeServiceResponse.get("p594:executeServiceResponse") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)executeServiceResponse.get("p594:executeServiceResponse");
						//Logger.log("executeServiceReturn : " + executeServiceReturn.get("executeServiceReturn") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> FIXML =  (HashMap<String,Object>)executeServiceReturn.get("executeServiceReturn");
						//Logger.log("FIXML : " + FIXML.get("FIXML") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> Header =  (HashMap<String,Object>)FIXML.get("FIXML");
						//Logger.log("Header : " + Header.get("Header") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> ResponseHeader =  (HashMap<String,Object>)Header.get("Header");
						//Logger.log("ResponseHeader : " + ResponseHeader.get("ResponseHeader") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> HostTransaction =  (HashMap<String,Object>)ResponseHeader.get("ResponseHeader");
						//Logger.log("HostTransaction : " + HostTransaction.get("HostTransaction") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						HashMap<String,Object> statusRes =  (HashMap<String,Object>)HostTransaction.get("HostTransaction");
						//Logger.log("Status : " + statusRes.get("Status") , "IFRIntegrations.java", apiName, null, Logger.INFO);
						
						apiStatusRes=(String)statusRes.get("Status");
					}
					else
					{
						apiStatusRes="FAILURE";
					}
					
					int updateResult = -1;
					
					ArrayList iblUpdateAccountDtls = new ArrayList();
					
					iblUpdateAccountDtls.add(recvAPIReqDto.getGroupId()); //groupId 0
					iblUpdateAccountDtls.add(recvAPIReqDto.getUserId()); //userId 1
					iblUpdateAccountDtls.add(res.trim()); //iblResponse 2
					iblUpdateAccountDtls.add(apiStatusRes.trim()); //iblAccountStatus 3
					iblUpdateAccountDtls.add(custName.trim()); //custName 4
					iblUpdateAccountDtls.add(recvAPIReqDto.getUserId()); //updatedBy 5
					iblUpdateAccountDtls.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //updatedUlId 6
					iblUpdateAccountDtls.add(""+insertResult);
					
					try
					{
						updateResult = integContrl.updateiblAccountdtls(iblUpdateAccountDtls);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateiblAccountdtls", "IFRIntegrations.java", apiName, t, Logger.CRITICAL, recvAPIReqDto.getGroupId());
					}
					
					Logger.log("updateiblAccountdtls updateResult: " + updateResult , "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());
				}
			}
			else
			{
				Logger.log("Integartion is stopped due to issues " + api.toString() , "IFRIntegrations.java", apiName, null, Logger.INFO,recvAPIReqDto.getGroupId());
			}
		
			return apiStatusRes;
		}
		
		return apiStatusRes;
	}

	public HashMap<String, String> getNetbankingData(String ssoResData, String groupId)
	{
		HashMap<String, String> map = new HashMap<String, String>();
		String apiName = "D2D_SSO", encKey = "", backRedirectUrl = "", sessionValidateUrl = "";
		
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
		
		try
		{
			propMap = intgCntrl.getApiPropDetails(groupId,"NETBANKING_API");
			
			if(null != propMap && propMap.size() > 0)
			{
				encKey = propMap.get("key") == null ? "" : propMap.get("key");
				backRedirectUrl = propMap.get("backUrl") == null ? "" : propMap.get("backUrl");
				sessionValidateUrl	= propMap.get("sessionValidateUrl") == null ? "" : propMap.get("sessionValidateUrl");
			}
			else
			{
				Logger.log(" Api properties not found : " , "Integrations.java", apiName, null, Logger.INFO,groupId);
			} 
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getApiPropDetails()", "Integrations.java",apiName, t, Logger.CRITICAL, groupId);
		}				
		
		try
		{	
			JSONObject jObject = new JSONObject(ssoResData);
			JSONObject  menu = jObject.getJSONObject("ssoResponse");
		
		    Iterator iter = menu.keys();
		    while(iter.hasNext())
		    {
		        String key = (String)iter.next();
		        String value = menu.getString(key);
		        
		        if(!"".equals(value))
		        	value = IIBEncrypter.getAESDecrypted(value, encKey);
		        	
		        map.put(key,value);
		    }
		} 
		catch(Throwable t)
		{
			Logger.log("Error while parsing ssoData", "IFRIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
		}

		if(!"".equals(backRedirectUrl))
			backRedirectUrl = java.text.MessageFormat.format(backRedirectUrl, ((String)map.get("sessionId") == null ? "" : (String)map.get("sessionId")),((String)map.get("merchantId") == null ? "" : (String)map.get("merchantId")));
		
		if(!"".equals(sessionValidateUrl))
			sessionValidateUrl = java.text.MessageFormat.format(sessionValidateUrl, ((String)map.get("sessionId") == null ? "" : (String)map.get("sessionId")),((String)map.get("merchantId") == null ? "" : (String)map.get("merchantId")));
		
		map.put("backRedirectUrl", backRedirectUrl);
		
		String insertResultId = ((String)map.get("dataResultId") == null ? "" : (String)map.get("dataResultId")).trim();
		
		IntegrationsController integContrl = new IntegrationsController();
		
		if(null != map && map.size() > 0)
		{
			try
			{
				int updateResult = -1, insertResult = -1;
				
				ArrayList ssoData = new ArrayList();
				
				ssoData.add(groupId); //groupId 0
				ssoData.add((String)map.get("CIF") == null ? "" : (String)map.get("CIF")); //userId 1
				ssoData.add(apiName); //requestType 2
				ssoData.add(""); //ssoRequest 3
				ssoData.add((String)map.get("CIF") == null ? "" : (String)map.get("CIF")); //createdBy 4
				ssoData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
				
				try
				{
					insertResult = integContrl.insertSSOData(ssoData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertSSOData", "Integrations.java", apiName, t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("insertSSOData insertResult: " + insertResult , "Integrations.java", apiName, null, Logger.INFO,groupId);
				
				// insert integration SSO data end
				
				if(insertResult > 0)
				{
					ssoData.add(map.toString()); //ssoResponse 6
					ssoData.add((String)map.get("apiStatus") == null ? "" : (String)map.get("apiStatus")); //status 7
					ssoData.add((String)map.get("Desc") == null ? "" : (String)map.get("Desc")); //statusDesc 8
					ssoData.add((String)map.get("CustomerType") == null ? "" : (String)map.get("CustomerType")); //customerType 9
					ssoData.add((String)map.get("CIF") == null ? "" : (String)map.get("CIF")); //CIF 10			
					ssoData.add((String)map.get("FullName") == null ? "" : (String)map.get("FullName")); //fullName 11		
					ssoData.add((String)map.get("EmailId") == null ? "" : (String)map.get("EmailId")); //emailId 12	
					ssoData.add((String)map.get("AccountNumber") == null ? "" : (String)map.get("AccountNumber")); //accountNumber 13		
					ssoData.add((String)map.get("BeneficiryBank") == null ? "" : (String)map.get("BeneficiryBank")); //beneBank 14		
					ssoData.add((String)map.get("SchemeCode") == null ? "" : (String)map.get("SchemeCode")); //schemeCode 15		
					ssoData.add((String)map.get("Address") == null ? "" : (String)map.get("Address")); //address 16		
					ssoData.add((String)map.get("City") == null ? "" : (String)map.get("City")); //city 17		
					ssoData.add((String)map.get("State") == null ? "" : (String)map.get("State")); //state 18		
					ssoData.add((String)map.get("Country") == null ? "" : (String)map.get("Country")); //country 19		
					ssoData.add((String)map.get("PostalCode") == null ? "" : (String)map.get("PostalCode")); //postalCode 20		
					ssoData.add((String)map.get("MobileCountryCode") == null ? "" : (String)map.get("MobileCountryCode")); //mobileCountryCode 21		
					ssoData.add((String)map.get("MobileNumber") == null ? "" : (String)map.get("MobileNumber")); //mobileNumber 22
					ssoData.add(""+insertResult); //ssoId 23
					ssoData.add((String)map.get("sessionId") == null ? "" : (String)map.get("sessionId")); //sessionId 24
					ssoData.add((String)map.get("merchantId") == null ? "" : (String)map.get("merchantId")); //merchantId 25
					ssoData.add(backRedirectUrl.trim()); //backRedirectUrl 26
					ssoData.add(sessionValidateUrl.trim()); //sessionValidateUrl 27
					
					map.put("insertResult", (""+insertResult));
					
					try
					{
						insertResult = integContrl.updateSSOData(ssoData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateSSOData", "Integrations.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error while inserting ssoData", "IFRIntegrations.java", apiName, t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			map.put("apiStatus", "F");
		}
		
		Logger.log("Generated map " + map, "IFRIntegrations.java", apiName, null, Logger.INFO,groupId);
		
		return map;
	}
	
	public Map<String, String> generateNotificationRequest(LoginRequestDTO requestDto) 
	{
		String apiname = "GENERATE_NOTIFICATION_REQ", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", accessToken = "", enterprise_id = "", expires_in = "", baseUrl = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		String logName = "GENERATE_NOTIFICATION_REQ_Integration";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler generateNotificationRequest : " + api.toString() + "\n apiname : " + apiname, "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			IntegrationsController intgCntrl = new 	IntegrationsController();
				
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in WISE_INTEGRATIONS getApiPropDetails()  ", "IFRIntegrations.java",logName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl				= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
				accessToken			= propMap.get("accessToken") == null ? "" : propMap.get("accessToken");
				enterprise_id		= propMap.get("enterprise_id") == null ? "" : propMap.get("enterprise_id");
				expires_in			= propMap.get("expires_in") == null ? "" : propMap.get("expires_in");
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("Api  properties not found  for userId : " + requestDto.getUserId(), "IFRIntegrations.java",logName, null, Logger.CRITICAL, api.getGroupId());
			}
				
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"IFRIntegrations.java", logName, null, Logger.INFO, requestDto.getGroupId());
						
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			String msgId = (""+new SecureRandom().nextInt()).replace("-", "");
			
			reqValueList.add((msgId == null ? "" : msgId).trim()); //msgId
			reqValueList.add((enterprise_id == null ? "" : enterprise_id).trim()); //msgId
			reqValueList.add((requestDto.getLoginId() == null ? "" : requestDto.getLoginId()).trim()); //msgId		
			reqValueList.add((expires_in == null ? "" : expires_in).trim()); //expires_in		
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());
			
			intgCntrl  = new IntegrationsController();
			ArrayList apiData  = new ArrayList();
			
			apiData.add(requestDto.getGroupId());		//0
			apiData.add(requestDto.getUserId());		//userId createdBy 1
			apiData.add(apiname); 						//apiName 2
			apiData.add("REL-ID");						//mfaType 3
			apiData.add(api.getRequestBody());			//apiRequest 4
			apiData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertUserMfaDetails(apiData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertViaDetails for api " + apiname , "IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult,"IFRIntegrations.java", logName, null, Logger.INFO, requestDto.getGroupId());
			
			String notification_uuid = "", tokenExpiryDate = "", user_status = "", error_message = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					notification_uuid = tempRespMap.containsKey("notification_uuid") ? (String)tempRespMap.get("notification_uuid") : "";
					user_status = tempRespMap.containsKey("user_status") ? (String)tempRespMap.get("user_status") : "";
					error_message = tempRespMap.containsKey("error_message") ? (String)tempRespMap.get("error_message") : "";
					
					if(!"".equals(notification_uuid == null ? "" : notification_uuid))
						status = "S";
					
					if(!"".equals(expires_in))
					{
						Calendar cal = Calendar.getInstance(); // creates calendar
						cal.setTime(new Date());               // sets calendar time/date
						cal.add(Calendar.SECOND, Integer.valueOf(expires_in));      // adds seconds
						cal.getTime();
	
						tokenExpiryDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(cal.getTime());
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("".equals(user_status == null ? "" : user_status))
					user_status = error_message;
				
				respMap.put("status", status);
				respMap.put("user_status", user_status);
				respMap.put("notification_uuid", notification_uuid.trim());
				respMap.put("tokenExpiryDate", tokenExpiryDate.trim());
				respMap.put("insertResult", (""+insertResult).trim());
				respMap.put("expires_in", expires_in.trim());
												
				apiData.add(res);							//6
				apiData.add(status);						//7
				apiData.add(""+insertResult);				//8
				apiData.add((notification_uuid == null ? "" : notification_uuid).trim()); //9
				apiData.add(tokenExpiryDate);				//10
				apiData.add(user_status);					//11
							
				int updateResult = -1;

				try
				{
					updateResult = intgCntrl.updateUserMfaDetails(apiData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname, "IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> checkNotificationStatus(LoginRequestDTO requestDto) 
	{
		String apiname = "CHECK_NOTIFICATION_STATUS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", baseUrl = "", accessToken = "", rejectMaxCount = "", rejectCount = "0", blockTimeInterval = "", userBlockedExpiredTime = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		String logName = "CHECK_NOTIFICATION_STATUS_Integration";
		
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler checkNotificationStatus : " + api.toString() + "\n apiname : " + apiname, "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			IntegrationsController intgCntrl = new 	IntegrationsController();
				
			try
			{
				propMap = intgCntrl.getApiPropDetails(api.getGroupId(),"GENERATE_NOTIFICATION_REQ");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails()  ", "IFRIntegrations.java",logName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				baseUrl				= propMap.get("baseUrl") == null ? "" : propMap.get("baseUrl");
				accessToken			= propMap.get("accessToken") == null ? "" : propMap.get("accessToken");
				rejectMaxCount		= propMap.get("rejectMaxCount") == null ? "" : propMap.get("rejectMaxCount");
				blockTimeInterval	= propMap.get("blockTimeInterval") == null ? "" : propMap.get("blockTimeInterval");
				userBlockedExpiredTime	= propMap.get("userBlockedExpiredTime") == null ? "" : propMap.get("userBlockedExpiredTime");
			}
			else
			{
				Logger.log("Api  properties not found  for userId : " + requestDto.getUserId(), "IFRIntegrations.java",logName, null, Logger.CRITICAL, api.getGroupId());
			}
				
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut,"IFRIntegrations.java", logName, null, Logger.INFO, requestDto.getGroupId());
						
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			//set api url
			api.setApiUrl(java.text.MessageFormat.format(api.getApiUrl(),baseUrl,requestDto.getMerchantData()));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("Authorization", "Bearer " + accessToken);
			
			api.setReqPropertyMap(reqPropertyMap);
						
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());
			
			String insRes = (requestDto.getMpin() == null ? "" :  requestDto.getMpin()).trim();
			
			intgCntrl  = new IntegrationsController();
			ArrayList apiData  = new ArrayList();
			
			apiData.add(requestDto.getGroupId());		//0
			apiData.add(requestDto.getUserId());		//userId createdBy 1
			apiData.add(apiname); 						//apiName 2
			apiData.add("REL-ID");						//mfaType 3
			apiData.add(api.getApiUrl());				//apiRequest 4
			apiData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			int insertResult = -1;
			
			if("".equals(insRes == null ? "" : insRes))
			{
				try
				{
					insertResult = intgCntrl.insertUserMfaDetails(apiData);				
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling insertViaDetails for api " + apiname , "IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
				insertResult = Integer.valueOf(insRes);
			
			if(insertResult > 0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
				}
				else
				{
					status = "U";
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "IFRIntegrations.java", logName, null, Logger.INFO, requestDto.getGroupId());
			
			String notification_uuid = "", tokenExpiryDate = "", user_status = "", action_response = "", delivery_status = "", expiry_timestamp = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					notification_uuid	= tempRespMap.containsKey("notification_uuid") ? (String)tempRespMap.get("notification_uuid") : "";
					user_status 		= tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
					delivery_status		= tempRespMap.containsKey("delivery_status") ? (String)tempRespMap.get("delivery_status") : "";
					action_response		= tempRespMap.containsKey("action_response") ? (String)tempRespMap.get("action_response") : "";
					expiry_timestamp	= tempRespMap.containsKey("expiry_timestamp") ? (String)tempRespMap.get("expiry_timestamp") : "";
										
					if(!"".equals(notification_uuid == null ? "" : notification_uuid))
						status = "S";
					
					if(!"".equals(expiry_timestamp))
					{
						try 
						{
							Date expiry_timestampDt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZZ").parse(expiry_timestamp);	
							
							tokenExpiryDate = ""+new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(expiry_timestampDt);
						}
						catch(Throwable t)
						{
							Logger.log("Error while parsing SimpleDateFormat expiry_timestamp : " + expiry_timestamp, "IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				respMap.put("status", status);
				respMap.put("notification_uuid", notification_uuid.trim());
				respMap.put("user_status", user_status.trim());
				respMap.put("delivery_status", delivery_status.trim());
				respMap.put("action_response", action_response.trim());					
				respMap.put("expiry_timestamp", tokenExpiryDate.trim());
				respMap.put("insertResult", (""+insertResult).trim());
				
				apiData.add(res);							//6
				apiData.add(status);						//7
				apiData.add(""+insertResult);				//8
				apiData.add((notification_uuid == null ? "" : notification_uuid).trim()); //9
				apiData.add(tokenExpiryDate);				//10
				apiData.add(user_status);					//11
				apiData.add(action_response.trim());		//12
							
				int updateResult = -1;

				try
				{
					updateResult = intgCntrl.updateUserMfaDetails(apiData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateViaDetails for api " + apiname,"IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if(updateResult > -1 && "UPDATED".equalsIgnoreCase(user_status) && "Disapproved".equalsIgnoreCase(action_response))
				{
					ArrayList mfaData = new ArrayList();
					
					mfaData.add(requestDto.getGroupId());
					mfaData.add(requestDto.getUserId());
					mfaData.add(blockTimeInterval);
					mfaData.add(rejectMaxCount);
					mfaData.add(userBlockedExpiredTime);
					
					rejectCount = intgCntrl.selectUserMfaDetails(mfaData);
								
					Logger.log("rejectCount : " + rejectCount + " : rejectMaxCount : " + rejectMaxCount + " : blockTimeInterval : " + blockTimeInterval, "IFRIntegrations.java", logName, null, Logger.INFO, requestDto.getGroupId());
					
					if("Block".equalsIgnoreCase(rejectCount == null ? "" : rejectCount))
					{
						updateResult = -1;

						try
						{
							updateResult = intgCntrl.updateMfaUserBlockDetails(mfaData);
						}
						catch(Throwable t)
						{
							Logger.log("Error while calling updateMfaUserBlockDetails for api " + apiname,"IFRIntegrations.java", logName, t, Logger.CRITICAL, requestDto.getGroupId());
						}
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "IFRIntegrations.java", logName, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public Map<String, String> netbankingLogin(LoginRequestDTO requestDto) 
	{
		String apiname = "NETBANKING_LOGIN_API", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", iblClientId = "", iblClientSecret = "", channelId = "", txnid = "", operationCode = "", apServer = "", xapiuuid = "";
		
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler npciCheckName : " + api.toString() + "\n apiname : " + apiname, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
						
			try
			{
				propMap = intgCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails npciCheckName : " + api.toString() ,"Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
						
			if(null != propMap && propMap.size() > 0)
			{				
				readTimeOut			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				iblClientId			= propMap.get("iblClientId") == null ? "" : propMap.get("iblClientId");
				iblClientSecret		= propMap.get("iblClientSecret") == null ? "" : propMap.get("iblClientSecret");
				channelId			= propMap.get("channelId") == null ? "" : propMap.get("channelId");
				operationCode		= propMap.get("operationCode") == null ? "" : propMap.get("operationCode");
				apServer			= propMap.get("apServer") == null ? "" : propMap.get("apServer");
				xapiuuid			= propMap.get("xapiuuid") == null ? "" : propMap.get("xapiuuid");
			}
			else
			{
				Logger.log("Api properties not found for viaSignup : " + api.toString() ,"Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}

			String timeStamp = new SimpleDateFormat("yyMMddhhmmssSS").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 14);
			
			String requestUUID = (timeStamp+uuid).trim();
			
			txnid = (channelId+requestUUID).trim();
						
			if(txnid.length() >= 15)
				txnid = txnid.substring(0, 15);
			
			String requestTimeStamp = getLocalTime(requestDto.getGroupId());
						
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n txnid : " + txnid, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
						
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("IBL-Client-Id", iblClientId);
			reqPropertyMap.put("IBL-Client-Secret", iblClientSecret);
			reqPropertyMap.put("xapiuuid", xapiuuid);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add((operationCode == null ? "" : operationCode).trim());							//operationCode
			reqValueList.add((requestTimeStamp == null ? "" : requestTimeStamp).trim());					//requestTimeStamp
			reqValueList.add((requestDto.getLoginId() == null ? "" : requestDto.getLoginId()).trim());		//userId
			reqValueList.add((requestDto.getPassword() == null ? "" : requestDto.getPassword()).trim());	//password
			reqValueList.add((requestDto.getLoginId() == null ? "" : requestDto.getLoginId()).trim());		//cifId
			reqValueList.add((channelId == null ? "" : channelId).trim());									//channelId
			reqValueList.add((txnid == null ? "" : txnid).trim()); 											//requestId
						
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			// insert integration SSO data 
			
			ArrayList ssoData = new ArrayList();
			int insertResult = -1;
			
			ssoData.add(requestDto.getGroupId()); //groupId 0
			ssoData.add(requestDto.getLoginId()); //userId 1
			ssoData.add(apiname); //requestType 2
			ssoData.add(api.getRequestBody()); //ssoRequest 3
			ssoData.add(requestDto.getLoginId()); //createdBy 4
			ssoData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			try
			{
				insertResult = intgCntrl.insertSSOData(ssoData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertIMPSData", "Integrations.java", apiname, t, Logger.CRITICAL, requestDto.getLoginId());
			}

			IIBEncrypter iibEnc = new IIBEncrypter();
			
			if(!"".equals(api.getRequestBody() == null ? "" : api.getRequestBody()))
			{
				try 
				{
					String iblpayload = iibEnc.getIBLPayload(api.getRequestBody(), apServer);
					
					api.setRequestBody(iblpayload.trim());
					
					Logger.log("Encrypted request : " + api.getRequestBody() , "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
				} 
				catch(Throwable t)
				{
					Logger.log("Error while calling getIBLPayload for api " + apiname , "Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String message = "", decryptedResponse = "", response = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					String apires = tempRespMap.containsKey("data") ? (String)tempRespMap.get("data") : "";
					
					Logger.log("apires : " + apires, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
					
					if(!"".equals(apires == null ? "" : apires))
					{
						try
						{
							decryptedResponse = iibEnc.decrypt(apires.trim());
							
							Logger.log("decryptedResponse : " + decryptedResponse, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());							
						}
						catch(Exception t) 
						{		
							Logger.log("Error while decrypt api " + apiname + " response : " + res, "Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}
						
					if(!"".equals(decryptedResponse == null ? "" : decryptedResponse))
					{
						tempRespMap = new HashMap();
						reqData = new ArrayList();
						reqData.add(decryptedResponse);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
					
						status = tempRespMap.containsKey("status") ? (String)tempRespMap.get("status") : "";
						message = tempRespMap.containsKey("message") ? (String)tempRespMap.get("message") : "";
						
						if("success".equalsIgnoreCase(status))
							status = "S";
					}
											
					respMap.put("status", status);
					respMap.put("message", message);					
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				int updateResult = -1;
				
				ssoData.add(res); //ssoResponse 6
				ssoData.add(status); //status 7
				ssoData.add(message); //statusDesc 8
				ssoData.add(""); //customerType 9
				ssoData.add(requestDto.getLoginId()); //CIF 10			
				ssoData.add(""); //fullName 11		
				ssoData.add(""); //emailId 12	
				ssoData.add(""); //accountNumber 13		
				ssoData.add(""); //beneBank 14		
				ssoData.add(""); //schemeCode 15		
				ssoData.add(""); //address 16		
				ssoData.add(""); //city 17		
				ssoData.add(""); //state 18		
				ssoData.add(""); //country 19		
				ssoData.add(""); //postalCode 20		
				ssoData.add(""); //mobileCountryCode 21		
				ssoData.add(""); //mobileNumber 22
				ssoData.add(""+insertResult); //ssoId 23
				ssoData.add(""); //sessionId 24
				ssoData.add(""); //merchantId 25
				ssoData.add(""); //backRedirectUrl 26
				ssoData.add(""); //sessionValidateUrl 27
											
				try
				{
					insertResult = intgCntrl.updateSSOData(ssoData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateSSOData", "Integrations.java", apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				if("S".equalsIgnoreCase(status))
				{
					try
					{
						respMap = getCustomerAccounts(requestDto);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getCustomerAccounts", "Integrations.java", apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}			

			Logger.log("respMap : " + respMap, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}

	public String getLocalTime(String groupId) 
	{
		String finalString = "";
		
		try
		{
			// Create a date object for the current time
	        Date now = new Date();
	
	        // Define the format similar to "Tue Apr 29 2025 16:48:11"
	        SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd yyyy HH:mm:ss", Locale.ENGLISH);
	        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
	
	        // Format the date
	        String datePart = sdf.format(now);
	
	        // Get the raw offset (in milliseconds) and convert to +0530 style
	        TimeZone tz = TimeZone.getTimeZone("Asia/Kolkata");
	        int offset = tz.getRawOffset();
	        String gmtOffset = String.format("GMT%+03d%02d",
	                offset / (60 * 60 * 1000),
	                Math.abs((offset / (60 * 1000)) % 60));
	
	        // Get time zone display name
	        String timeZoneName = tz.getDisplayName(false, TimeZone.LONG, Locale.ENGLISH);
	
	        // Combine all parts
	        finalString = datePart + " " + gmtOffset + " (" + timeZoneName + ")";
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getLocalTime", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		
		return finalString;
	}
		
	public Map<String, String> getCustomerAccounts(LoginRequestDTO requestDto) throws JSONException
	{
		String apiname = "CUSTOMER_ACC_BY_CIF", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", iblClientId = "", iblClientSecret = "";
		
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler npciCheckName : " + api.toString() + "\n apiname : " + apiname, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
						
			try
			{
				propMap = intgCntrl.getApiPropDetails(requestDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails npciCheckName : " + api.toString() ,"Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
						
			if(null != propMap && propMap.size() > 0)
			{				
				readTimeOut			= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				iblClientId			= propMap.get("iblClientId") == null ? "" : propMap.get("iblClientId");
				iblClientSecret		= propMap.get("iblClientSecret") == null ? "" : propMap.get("iblClientSecret");
			}
			else
			{
				Logger.log("Api properties not found for viaSignup : " + api.toString() ,"Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}

			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
						
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("IBL-Client-Id", iblClientId);
			reqPropertyMap.put("IBL-Client-Secret", iblClientSecret);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add((requestDto.getLoginId() == null ? "" : requestDto.getLoginId()).trim());	//cifId
						
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			// insert integration SSO data 
			
			ArrayList ssoData = new ArrayList();
			int insertResult = -1;
			
			ssoData.add(requestDto.getGroupId()); //groupId 0
			ssoData.add(requestDto.getLoginId()); //userId 1
			ssoData.add(apiname); //requestType 2
			ssoData.add(api.getRequestBody()); //ssoRequest 3
			ssoData.add(requestDto.getLoginId()); //createdBy 4
			ssoData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 5
			
			try
			{
				insertResult = intgCntrl.insertSSOData(ssoData);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertIMPSData", "Integrations.java", apiname, t, Logger.CRITICAL, requestDto.getLoginId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String message = "", decryptedResponse = "", response = "";
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
																					
					if(!"".equals((tempRespMap.containsKey("cifId") ? (String)tempRespMap.get("cifId") : "").trim()))
						status = "S";
					
					respMap.put("apiStatus", status);
					respMap.put("status", status);
					respMap.put("message", message);
					
					respMap.put("CIF", (tempRespMap.containsKey("cifId") ? (String)tempRespMap.get("cifId") : "").trim());
					respMap.put("EmailId",(tempRespMap.containsKey("emailId") ? (String)tempRespMap.get("emailId") : "").trim());
					respMap.put("Address",(tempRespMap.containsKey("addressline1") ? (String)tempRespMap.get("addressline1") : "").trim());
					respMap.put("Address2",(tempRespMap.containsKey("addressline2") ? (String)tempRespMap.get("addressline2") : "").trim());
					respMap.put("Address3",(tempRespMap.containsKey("addressline3") ? (String)tempRespMap.get("addressline3") : "").trim());
					respMap.put("PostalCode",(tempRespMap.containsKey("pincode") ? (String)tempRespMap.get("pincode") : "").trim());
					respMap.put("CustomerType",(tempRespMap.containsKey("customerType") ? (String)tempRespMap.get("customerType") : "").trim());
					respMap.put("MobileNumber",(tempRespMap.containsKey("mobileNumber") ? (String)tempRespMap.get("mobileNumber") : "").trim());
					respMap.put("MobileCountryCode",(tempRespMap.containsKey("countryCode") ? (String)tempRespMap.get("countryCode") : "").trim());
					respMap.put("State",(tempRespMap.containsKey("state") ? (String)tempRespMap.get("state") : "").trim());
					respMap.put("City",(tempRespMap.containsKey("city") ? (String)tempRespMap.get("city") : "").trim());
					respMap.put("Country",(tempRespMap.containsKey("country") ? (String)tempRespMap.get("country") : "").trim());
					respMap.put("FullName",(tempRespMap.containsKey("customerName") ? (String)tempRespMap.get("customerName") : "").trim());	
										
					//parse date of birth
			        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");

			        String dob = (tempRespMap.containsKey("DOBorDOI") ? (String)tempRespMap.get("DOBorDOI") : "").trim();
			       
			        try 
			        {
			            Date date = inputFormat.parse(dob);
			            dob = outputFormat.format(date);
			        } 
			        catch(Throwable t)
					{
						Logger.log("Error while parsing dob " + dob, "Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
					}
			        
			        respMap.put("DOB",dob.trim());
			        
					String accountNo = (tempRespMap.containsKey("accounts") ? (String)tempRespMap.get("accounts") : "").trim();
					String accountNumber = "", schemeCode = "";
					
					if(!"".equals(accountNo == null ? "" : accountNo) && accountNo.startsWith("["))
					{
						try 
						{
							org.json.JSONArray arrJson = new org.json.JSONArray(accountNo);
																								
							String[] jsonArr = null;
	
							for (int i=0; i<arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
								
								String BankAcctStatusCode = String.valueOf(jsonProductObject.get("accountStatus")) == null ? "" : String.valueOf(jsonProductObject.get("accountStatus")).trim();
								
								if(!"".equals(BankAcctStatusCode) && "A,I,F,".indexOf(BankAcctStatusCode.toUpperCase().trim()+",") > -1)
								{
									accountNumber += (String.valueOf(jsonProductObject.get("accountNumber")) == null ? "" : String.valueOf(jsonProductObject.get("accountNumber")).trim())+"|"; 
									schemeCode += (String.valueOf(jsonProductObject.get("schemeCode")) == null ? "" : String.valueOf(jsonProductObject.get("schemeCode")).trim())+"|"; 
								}							
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error while parsing accountNo " + accountNo, "Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
						}
					}					
					
					respMap.put("AccountNumber",accountNumber.trim());	
					respMap.put("SchemeCode",schemeCode.trim());	
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res, "Integrations.java", "Integrations_"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
								
				int updateResult = -1;
				
				ssoData.add(res); //ssoResponse 6
				ssoData.add(status); //status 7
				ssoData.add(""); //statusDesc 8
				ssoData.add(""); //customerType 9
				ssoData.add(requestDto.getLoginId()); //CIF 10			
				ssoData.add((respMap.containsKey("FullName") ? respMap.get("FullName") : "").trim()); //fullName 11		
				ssoData.add((respMap.containsKey("EmailId") ? respMap.get("EmailId") : "").trim()); //emailId 12	
				ssoData.add((respMap.containsKey("AccountNumber") ? respMap.get("AccountNumber") : "").trim()); //accountNumber 13
				ssoData.add(""); //beneBank 14		
				ssoData.add((respMap.containsKey("SchemeCode") ? respMap.get("SchemeCode") : "").trim()); //schemeCode 15		
				ssoData.add((respMap.containsKey("Address") ? respMap.get("Address") : "").trim()); //address 16		
				ssoData.add((respMap.containsKey("City") ? respMap.get("City") : "").trim()); //city 17		
				ssoData.add((respMap.containsKey("State") ? respMap.get("State") : "").trim()); //state 18		
				ssoData.add((respMap.containsKey("Country") ? respMap.get("Country") : "").trim()); //country 19		
				ssoData.add((respMap.containsKey("PostalCode") ? respMap.get("PostalCode") : "").trim()); //postalCode 20		
				ssoData.add((respMap.containsKey("MobileCountryCode") ? respMap.get("MobileCountryCode") : "").trim()); //mobileCountryCode 21		
				ssoData.add((respMap.containsKey("MobileNumber") ? respMap.get("MobileNumber") : "").trim()); //mobileNumber 22
				ssoData.add(""+insertResult); //ssoId 23
				ssoData.add(""); //sessionId 24
				ssoData.add(""); //merchantId 25
				ssoData.add(""); //backRedirectUrl 26
				ssoData.add(""); //sessionValidateUrl 27
											
				try
				{
					insertResult = intgCntrl.updateSSOData(ssoData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateSSOData", "Integrations.java", apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}				
			}
			else
			{
				status = "F";
				respMap.put("status", status);
			}			

			Logger.log("respMap : " + respMap, "Integrations.java", "Integrations_"+apiname, null, Logger.INFO, requestDto.getGroupId());			
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "Integrations.java", "Integrations_"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}	
}

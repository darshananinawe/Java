package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.GZIPInputStream;

import javax.net.ssl.HttpsURLConnection;

import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.DTBIntegrationController;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class DTBIntegration {

	static String propApiName ="DTB_INTEGRATIONS";
	
	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
	LocalDateTime now = LocalDateTime.now();
	String requestDate =dtf.format(now);

	DTBIntegrationController dtbCnt= new DTBIntegrationController();
	//paymentStatus
	public HashMap<String,String> DtbQueryCustomerByID(ArrayList <String> exData)
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "DTB_QUERYCUSTOMERBYID";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String idType		    	= exData.get(2) == null ? "" : exData.get(2); //Id Type
		String idNumber		    	= exData.get(3) == null ? "" : exData.get(3); //Id Number
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String responseId = "", timestamp = "",errorDescription="", response = "",responseCode="", message = "",id="",order="";
			String customerNumber="",status="",isSenderUpdate="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				isSenderUpdate			= propMap.get("isSenderUpdate") == null ? "false" : propMap.get("isSenderUpdate");
			}
			else
			{
				Logger.log("DtbQueryCustomerByID   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(idType);	//0
			reqValueList.add(idNumber); //1
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryCustomerReqData = new ArrayList<String>(); 
			
			queryCustomerReqData.add(groupId);//0			
			queryCustomerReqData.add(userId);	//1
			queryCustomerReqData.add(api.getReqMethod());//2
			queryCustomerReqData.add(api.getApiUrl());//3
			queryCustomerReqData.add(api.getRequestBody());//4
			queryCustomerReqData.add(idType);//5
			queryCustomerReqData.add(idNumber);	//6
			queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryCustomerByID(queryCustomerReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBQueryCustomerByID()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbQueryCustomerByID-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
						status 			=  resultHM.get("status") == null ? "" : resultHM.get("status").trim();
						response 		=  resultHM.get("response") == null ? "" : resultHM.get("response") ;
						responseCode 	= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode") ;	
						
						Logger.log("Parsed Response  : " + response , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
							
						if (status.equalsIgnoreCase("SUCCESS"))
						{
							apiStatus="S";
							JSONArray ary = new JSONArray(response);	
							JSONObject jsonobject = ary.getJSONObject(0);
							ArrayList<String> resData = new ArrayList<String>();
							resData.add(jsonobject.toString());
							//return respResult
							Map<String, String> responseHM = trjsonp.readJSONRequestData(resData);
							respResult.put("accNumber", responseHM.get("accNumber") == null ? "" : responseHM.get("accNumber").trim());
							respResult.put("customerNumber", responseHM.get("customerNumber") == null ? "" : responseHM.get("customerNumber").trim());
							respResult.put("accOpenDate", responseHM.get("accOpenDate") == null ? "" : responseHM.get("accOpenDate").trim());
							respResult.put("customerType", responseHM.get("customerType") == null ? "" : responseHM.get("customerType").trim());
							respResult.put("fullName", responseHM.get("fullName") == null ? "" : responseHM.get("fullName").trim());
							respResult.put("shortName", responseHM.get("shortName") == null ? "" : responseHM.get("shortName").trim());
							respResult.put("customerPrefix", responseHM.get("customerPrefix") == null ? "" : responseHM.get("customerPrefix").trim());
							respResult.put("firstName", responseHM.get("firstName") == null ? "" : responseHM.get("firstName").trim());
							respResult.put("middleName", responseHM.get("middleName") == null ? "" : responseHM.get("middleName").trim());
							respResult.put("lastName", responseHM.get("lastName") == null ? "" : responseHM.get("lastName").trim());
							respResult.put("customerCategory", responseHM.get("customerCategory") == null ? "" : responseHM.get("customerCategory").trim());
							respResult.put("language", responseHM.get("language") == null ? "" : responseHM.get("language").trim());
							respResult.put("addressLine1", responseHM.get("addressLine1") == null ? "" : responseHM.get("addressLine1").trim());
							respResult.put("addressLine2", responseHM.get("addressLine2") == null ? "" : responseHM.get("addressLine2").trim());
							respResult.put("addressLine3", responseHM.get("addressLine3") == null ? "" : responseHM.get("addressLine3").trim());
							respResult.put("addressLine4", responseHM.get("addressLine4") == null ? "" : responseHM.get("addressLine4").trim());
							respResult.put("country", responseHM.get("country") == null ? "" : responseHM.get("country").trim());
							respResult.put("nationality", responseHM.get("nationality") == null ? "" : responseHM.get("nationality").trim());
							respResult.put("dateOfBirth", responseHM.get("dateOfBirth") == null ? "" : responseHM.get("dateOfBirth").trim());
							respResult.put("placeOfBirth", responseHM.get("placeOfBirth") == null ? "" : responseHM.get("placeOfBirth").trim());
							respResult.put("birthCountry", responseHM.get("birthCountry") == null ? "" : responseHM.get("birthCountry").trim());
							respResult.put("sex", responseHM.get("sex") == null ? "" : responseHM.get("sex").trim());
							respResult.put("email", responseHM.get("email") == null ? "" : responseHM.get("email").trim());
							respResult.put("mobileNumber", responseHM.get("mobileNumber") == null ? "" : responseHM.get("mobileNumber").trim());
							respResult.put("telephone", responseHM.get("telephone") == null ? "" : responseHM.get("telephone").trim());
							respResult.put("accBranchCode", responseHM.get("accBranchCode") == null ? "" : responseHM.get("accBranchCode").trim());
							respResult.put("accClass", responseHM.get("accClass") == null ? "" : responseHM.get("accClass").trim());
							respResult.put("accClassDesc", responseHM.get("accClassDesc") == null ? "" : responseHM.get("accClassDesc").trim());
							respResult.put("accCurrency", responseHM.get("accCurrency") == null ? "" : responseHM.get("accCurrency").trim());
							respResult.put("accDormant", responseHM.get("accDormant") == null ? "" : responseHM.get("accDormant").trim());
							respResult.put("accStatus", responseHM.get("accStatus") == null ? "" : responseHM.get("accStatus").trim());
							respResult.put("accRecordStatus", responseHM.get("accRecordStatus") == null ? "" : responseHM.get("accRecordStatus").trim());
							respResult.put("accStatBlock", responseHM.get("accStatBlock") == null ? "" : responseHM.get("accStatBlock").trim());
							respResult.put("accFrozen", responseHM.get("accFrozen") == null ? "" : responseHM.get("accFrozen").trim());
							respResult.put("accNoDebit", responseHM.get("accNoDebit") == null ? "" : responseHM.get("accNoDebit").trim());
							respResult.put("accNoCredit", responseHM.get("accNoCredit") == null ? "" : responseHM.get("accNoCredit").trim());
							respResult.put("accStopPay", responseHM.get("accStopPay") == null ? "" : responseHM.get("accStopPay").trim());
							respResult.put("accTotalAvlBal", responseHM.get("accTotalAvlBal") == null ? "" : responseHM.get("accTotalAvlBal").trim());
							respResult.put("idType", responseHM.get("idType") == null ? "" : responseHM.get("idType").trim());
							respResult.put("idValue", responseHM.get("idValue") == null ? "" : responseHM.get("idValue").trim());
							respResult.put("jointAccIndicator", responseHM.get("jointAccIndicator") == null ? "" : responseHM.get("jointAccIndicator").trim());
							respResult.put("customerRecordStatus", responseHM.get("customerRecordStatus") == null ? "" : responseHM.get("customerRecordStatus").trim());
							respResult.put("accDateLastCredit", responseHM.get("accDateLastCredit") == null ? "" : responseHM.get("accDateLastCredit").trim());
							respResult.put("accDateLastDebit", responseHM.get("accDateLastDebit") == null ? "" : responseHM.get("accDateLastDebit").trim());

							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("responseCode", responseCode);
							respResult.put("response", response);
							respResult.put("status", status);
							respResult.put("apistatus", apiStatus);
							respResult.put("senderUpdate", isSenderUpdate);
						}
						else 
						{
							//failed status
							errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
							errorCode			=responseCode;
							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", responseCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("DtbQueryCustomerByID Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("DtbQueryCustomerByID parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				respResult.put("status", status);
				respResult.put("apiStatus", apiStatus);
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryCustomerReqData = new ArrayList<String>();
					
					queryCustomerReqData.add(groupId);			//0
					queryCustomerReqData.add(userId);   		//1
					queryCustomerReqData.add(""+insertResult);  //2
					queryCustomerReqData.add(res);				//3
					queryCustomerReqData.add(apiStatus);		//4
					queryCustomerReqData.add(customerNumber);	//5
					queryCustomerReqData.add(errorDescription);	//6
					queryCustomerReqData.add(errorCode);		//7
					queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryCustomerByID(queryCustomerReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBQueryCustomerByID- Error while calling updateDTBQueryCustomerByID exrateData : " + queryCustomerReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("updateDTBQueryCustomerByID Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("updateDTBQueryCustomerByID Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//dtbGetCustomerByNumber
	public HashMap<String,String> DtbGetCustomerByNumber(ArrayList <String> exData)
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "DTB_GET_CUSTOMER_BY_NO";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String custno		    	= exData.get(2) == null ? "" : exData.get(2); //custno
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String responseId = "", timestamp = "",errorDescription="", customerdetails = "",responseCode="", message = "",id="",order="";
			String parseCustNo="",status="",passportNo="",passportExpiry="",custDob="",nationIdNo="",nationIdExpiry="";
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("DtbGetCustomerByNumber   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty means header contains
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(custno);	//0
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryCustomerReqData = new ArrayList<String>(); 
			
			queryCustomerReqData.add(groupId);//0			
			queryCustomerReqData.add(userId);	//1
			queryCustomerReqData.add(api.getReqMethod());//2
			queryCustomerReqData.add(api.getApiUrl());//3
			queryCustomerReqData.add(api.getRequestBody());//4
			queryCustomerReqData.add(custno);//5
			queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBGetCustomerByNumber(queryCustomerReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBGetCustomerByNumber()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbGetCustomerByNumber-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
						customerdetails	= resultHM.get("customerdetails") == null ? "" : resultHM.get("customerdetails") ;
						
						Logger.log("Parsed Response :" +customerdetails , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						String custpersonal="";
						
						if (null!=customerdetails && !"".equalsIgnoreCase(customerdetails))
						{
							apiStatus="S";
							try 
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> customerDetailsMap = new HashMap<>();	
								reqData.add(customerdetails);
										
								try
								{
									customerDetailsMap = trjsonp.readJSONRequestData(reqData);	
								}
								catch(Throwable t)
								{	
									Logger.log( "Error in readJSONRequestData ", "DTBIntegration.java",apiName, t, Logger.CRITICAL,groupId);
								}
										
								if (null != customerDetailsMap && customerDetailsMap.size()>0) 
								{
									parseCustNo 	=  customerDetailsMap.get("custno") == null ? "" : customerDetailsMap.get("custno") ;
									custpersonal 	=  customerDetailsMap.get("custpersonal") == null ? "" : customerDetailsMap.get("custpersonal") ;
								}
								
								if (null != custpersonal && !"".equalsIgnoreCase(custpersonal)&& parseCustNo.equalsIgnoreCase(custno))
								{
									reqData = new ArrayList<String>();
									HashMap<String,String> custpersonalMap = new HashMap<>();	
									reqData.add(custpersonal);
									
									try
									{
										custpersonalMap = trjsonp.readJSONRequestData(reqData);	
									}
									catch(Throwable t)
									{	
										Logger.log( "Error in readJSONRequestData ", "DTBIntegration.java",apiName, t, Logger.CRITICAL,groupId);
									}
									if (null != custpersonalMap && custpersonalMap.size()>0) 
									{
										passportNo 		=  custpersonalMap.get("pptno") == null ? "" : custpersonalMap.get("pptno") ;
										
										if (custpersonalMap.containsKey("pptexpdt")) 
										{
											passportExpiry 	=  (custpersonalMap.get("pptexpdt") == null || "null".equalsIgnoreCase(custpersonalMap.get("pptexpdt"))) ? "" : custpersonalMap.get("pptexpdt") ;
										}
										/*
										if(custpersonalMap.containsKey("pptissdt") && "DTBU".equalsIgnoreCase(groupId))
										{
											passportExpiry 	=  (custpersonalMap.get("pptissdt") == null || "null".equalsIgnoreCase(custpersonalMap.get("pptissdt"))) ? "" : custpersonalMap.get("pptissdt") ;
										}
										*/
										custDob		 	=  custpersonalMap.get("dob") == null ? "" : custpersonalMap.get("dob") ;
										nationIdNo    	=  (custpersonalMap.get("nationid") == null || "null".equalsIgnoreCase(custpersonalMap.get("nationid"))) ? "" : custpersonalMap.get("nationid") ;
										nationIdExpiry 	=  (custpersonalMap.get("nationidexpdt") == null || "null".equalsIgnoreCase(custpersonalMap.get("nationidexpdt"))) ? "" : custpersonalMap.get("nationidexpdt") ;
										
										respResult.put("passportNo", passportNo);
										respResult.put("passportExpiry", passportExpiry);
										respResult.put("custDob", custDob);
										respResult.put("nationIdNo", nationIdNo);
										respResult.put("nationIdExpiry", nationIdExpiry);
									}
								}
								Logger.log("Parsed Response (custno) : "+custno , "DTBIntegration.java",apiName, null, Logger.INFO,groupId);	
							}
							catch (Throwable t) 
							{
								Logger.log("Error while calling parseResponse card", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}
							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("status", "Success");
						}
						else 
						{
							//failed status
							errorDescription 	= resultHM.get("Error_Desc") == null ? "" : resultHM.get("Error_Desc") ;
							errorCode 			= resultHM.get("response_code") == null ? "" : resultHM.get("response_code") ;

							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", responseCode);
							respResult.put("errorDescription", errorDescription);
							respResult.put("status", "Failure");

						}
						
					}
					catch(Throwable t)
					{
						Logger.log("DtbGetCustomerByNumber Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("DtbGetCustomerByNumber parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				respResult.put("apiStatus", apiStatus);
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryCustomerReqData = new ArrayList<String>();
					
					queryCustomerReqData.add(groupId);			//0
					queryCustomerReqData.add(userId);   		//1
					queryCustomerReqData.add(""+insertResult);  //2
					queryCustomerReqData.add(res);				//3
					queryCustomerReqData.add(apiStatus);		//4
					queryCustomerReqData.add(passportExpiry);	//5
					queryCustomerReqData.add(errorDescription);	//6
					queryCustomerReqData.add(errorCode);		//7
					queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = dtbCnt.updateDTBGetCustomerByNumber(queryCustomerReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBGetCustomerByNumber- Error while calling updateDTBGetCustomerByNumber exrateData : " + queryCustomerReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("updateDTBGetCustomerByNumber Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("updateDTBGetCustomerByNumber Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public String generateAuthToken(String groupId,HashMap<String,String> propMap)
	{
		String apiName			= "GENERATE_AUTHTOKEN_API";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		String authTokenStatus = "", accessTokenVal = "",issuedAt ="" , expiresIn ="",tokenType="";
		String refTokenExpiry="",refresh_token="";

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			//HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "",clientId="",clientSecret="",grantType="";
			
			/*try
			{
				propMap = DTBIntegrationCntrl.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getApiPropDetails ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}*/
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				clientId				= propMap.get("client_id") == null ? "" : propMap.get("client_id");
				clientSecret			= propMap.get("client_secret") == null ? "" : propMap.get("client_secret");
				grantType				= propMap.get("grantType") == null ? "client_credentials" : propMap.get("grantType");
			}	
			else
			{
				Logger.log(apiName+" Api  properties not found:", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(grantType);//0
			reqValueList.add(clientId);//1
			reqValueList.add(clientSecret);//2
			
			api.setReqValueList(reqValueList);			
			
			String res = "";
			
			api.setRequestBodyData();
			
			Logger.log("getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			
			Logger.log("getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
			}
			else
			{
				Logger.log(apiName+" api stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			
			if(null!=res && !"".equals(res)) 
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
			
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(res);
				
				try
				{
					Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
					
					Logger.log("DTB_INTEGRATION_API parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					if (null != resultHM && resultHM.size()>0)
					{
						accessTokenVal 		=  resultHM.get("access_token") == null ? "" : resultHM.get("access_token") ;
						expiresIn 			=  resultHM.get("expires_in") == null ? "" : resultHM.get("expires_in") ;
						refresh_token 		=  resultHM.get("refresh_token") == null ? "" : resultHM.get("refresh_token") ;
						refTokenExpiry 		=  resultHM.get("refresh_token_expires_in") == null ? "" : resultHM.get("refresh_token_expires_in") ;
					}
				}
				catch(Throwable t)
				{
						Logger.log("ERROR: "+apiName+" in read response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
				
		Logger.log("authTokenStatus :"+authTokenStatus+",accessTokenVal"+accessTokenVal,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
	 }
	else
	{
		Logger.log("Integration is stopped due to issues " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
	}	
		
	Logger.log("Integration final response: " + accessTokenVal, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
	return accessTokenVal;
	
	}
	
	public String dtbSMSIntegration(ArrayList<String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName 		= "DTB_SMS_INTEGRATION";
		String apiStatus 	= "F";
		String groupId   	= exData.get(0) == null ? "" : exData.get(0);
		String userId    	= exData.get(1) == null ? "" : exData.get(1);
		String mobileNumber = exData.get(2) == null ? "" : exData.get(2); // destinationmobilenumber
		String message  	= exData.get(3) == null ? "" : exData.get(3).trim(); // message
		
		String country ="KE",messageId = "",senderId = "DTB";

		String res = "",code = "Failed";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		messageId = UUID.randomUUID().toString().replaceAll("-", "");

		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", authToken = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", response = "", responseCode = "",smsStatus="",
						message1 = "", id = "", order = "";
			String sender="",phone="",description="",message_id="";
			
			try 
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}

			if (null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				senderId = propMap.get("senderId") == null ? "DTB" : propMap.get("senderId");
				country = propMap.get("country") == null ? "KE" : propMap.get("country");
			}
			else 
			{
				Logger.log("DTB_SMS_INTEGRATION   Api  properties not found  for userId  :", "DTBIntegration.java",apiName, null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// generate Auth Token
			try 
			{
					authToken = generateAuthToken(groupId,propMap);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "4003 Error getting authToken ()  ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("authorizationToken :" + authToken, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);

			// RequestProperty
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer " + authToken);

			api.setReqPropertyMap(reqPropertyMap);

			if(mobileNumber.indexOf("-") > -1)
			{
				mobileNumber = mobileNumber.replaceAll("-", "");
			}
			// requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(country); // 0
			reqValueList.add(messageId); // 1
			reqValueList.add(senderId); // 2
			reqValueList.add(mobileNumber); // 3
			reqValueList.add(message); // 4

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "DTBIntegration.java", apiName, null,Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "DTBIntegration.java", apiName,null, Logger.CONF, groupId);

			// insert integration Experian data
			ArrayList<String> querydtbSMSIntegrationData = new ArrayList<String>();

			querydtbSMSIntegrationData.add(groupId);// 0
			querydtbSMSIntegrationData.add(userId); // 1
			querydtbSMSIntegrationData.add(api.getReqMethod());// 2
			querydtbSMSIntegrationData.add(api.getApiUrl());// 3
			querydtbSMSIntegrationData.add(api.getRequestBody());// 4
			querydtbSMSIntegrationData.add(country);// 5
			querydtbSMSIntegrationData.add(messageId); // 6
			querydtbSMSIntegrationData.add(senderId); // 7
			querydtbSMSIntegrationData.add(mobileNumber); // 8
			querydtbSMSIntegrationData.add(message); // 9
			querydtbSMSIntegrationData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 7

			int insertResult = -1;

			try 
			{
					insertResult = dtbCnt.insertDTBQuerySmsIntrigration(querydtbSMSIntegrationData);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "Error in calling insertDTBQuerySmsIntrigration()", "DTBIntegration.java", apiName,t, Logger.CRITICAL, groupId);
			}

			Logger.log(apiName + "-" + userId + ",insertResult:" + insertResult, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);

			if (insertResult > 0) 
			{
					if ("N".equals(api.getStopFlag())) {
						res = api.executeApi();
						Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
					} else {
						Logger.log("dtbSMSIntegration-  stopped : " + api.toString(), "DTBIntegration.java", apiName, null,
								Logger.INFO, groupId);
					}

					if (null != res && !"".equals(res)) 
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						HashMap<String, String> resultHM = new HashMap<String, String>();
						ArrayList<String> reqData = new ArrayList<String>();

						reqData.add(res);

						try 
						{
							resultHM = trjsonp.readJSONRequestData(reqData); // parse json into hashmap

							Logger.log("Parsed Response : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
							
							code = resultHM.get("code") == null ? "Failed" : resultHM.get("code").trim();

							Logger.log("Parsed Response  : " + response, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);

							if (code.equalsIgnoreCase("Success")) 
							{
								apiStatus = "S";
								sender 		= resultHM.get("sender") == null ? "" : resultHM.get("sender");
								phone 		= resultHM.get("phone") == null ? "" : resultHM.get("phone");
								description = resultHM.get("description") == null ? "" : resultHM.get("description");
								message_id 	= resultHM.get("message_id") == null ? "" : resultHM.get("message_id");
								timestamp 	= resultHM.get("timestamp") == null ? "" : resultHM.get("timestamp");
								smsStatus 	= resultHM.get("status") == null ? "" : resultHM.get("status");
								
							} 
							else 
							{
								errorDescription = resultHM.get("Error_Desc") == null ? "": resultHM.get("Error_Desc");
								if ("".equalsIgnoreCase(errorDescription))
									errorDescription = resultHM.get("errorDesc") == null ? "": resultHM.get("errorDesc");

								errorCode = resultHM.get("Error_Code") == null ? "": resultHM.get("Error_Code");
								if ("".equalsIgnoreCase(errorCode))
									errorCode = resultHM.get("errorDesc") == null ? "": resultHM.get("errorDesc");
							}

						} 
						catch (Throwable t) 
						{
							Logger.log("dtbSMSIntegration Response- Error in read Error Response", "DTBIntegration.java",
									apiName, t, Logger.CRITICAL, groupId);
						}

						Logger.log("dtbSMSIntegration parsedResponse : " + resultHM, "DTBIntegration.java", apiName, null,
								Logger.INFO, groupId);
					}

					int updateResult = -1;

					if (null != res && !"".equals(res)) 
					{
						querydtbSMSIntegrationData = new ArrayList<String>();

						querydtbSMSIntegrationData.add(groupId); // 0
						querydtbSMSIntegrationData.add(userId); // 1
						querydtbSMSIntegrationData.add("" + insertResult); // 2
						querydtbSMSIntegrationData.add(res); // 3
						querydtbSMSIntegrationData.add(apiStatus); // 4
						querydtbSMSIntegrationData.add(smsStatus); // 5
						querydtbSMSIntegrationData.add(description); //6 SMS description
						querydtbSMSIntegrationData.add(errorCode); //7
						querydtbSMSIntegrationData.add(errorDescription); //8
						querydtbSMSIntegrationData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 8
						
						try 
						{
							updateResult = dtbCnt.updateDTBQuerySmsIntrigration(querydtbSMSIntegrationData);
						} 
						catch (Throwable t) 
						{
							Logger.log("updateDTBQueryCustomerByID- Error while calling updateDTBQueryCustomerByID exrateData : "+ querydtbSMSIntegrationData,"DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
				}
			}
		else 
		{
			Logger.log("updateDTBQueryCustomerByID Integration is stopped due to issues " + api.toString(),"DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		}

		Logger.log("updateDTBQueryCustomerByID Integration final feeResponse : " + code, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);

		return code;
	}
	
	//IFT- createTransactionWC
	public HashMap<String, String> CreateTransactionWC(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName             = "Create_TransactionWC";
		String status              = "F";
		String groupId             = exData.get(0)  == null ? "" : exData.get(0);
		String userId              = exData.get(1)  == null ? "" : exData.get(1);
		String externalReference   = exData.get(2)  == null ? "" : exData.get(2);
		String transactionDate     = exData.get(3) == null ? "" : exData.get(3);
		String debitAccount        = exData.get(4) == null ? "" : exData.get(4);
		String debitAmount         = exData.get(5)  == null ? "" : exData.get(5);
		String debitBranch         = exData.get(6)  == null ? "" : exData.get(6);
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="";
			String externalRef="", cbsRef="",responseCode="",errorDescription="",errorCode="",paymentStatus="";
			String debitCurrency="",creditCurrency="",creditBranch="",source ="";
			String creditAccount="",productCode="",chequeNo="",charges="",dtbUserId="";
			
			String narration=externalReference;
			String valueDate=transactionDate;
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				authToken			= propMap.get("authToken") == null ? "" : propMap.get("authToken");
				debitCurrency		= propMap.get("debitCurrency") == null ? "KES" : propMap.get("debitCurrency");
				creditCurrency		= propMap.get("creditCurrency") == null ? "KES" : propMap.get("creditCurrency");
				creditBranch		= propMap.get("iftCreditBranch") == null ? "018" : propMap.get("iftCreditBranch");
				source				= propMap.get("source") == null ? "XMLFIOESB" : propMap.get("source");
				creditAccount		= propMap.get("iftCreditAccount") == null ? "5037811001" : propMap.get("iftCreditAccount");
				productCode			= propMap.get("productCode") == null ? "DBBC" : propMap.get("productCode");
				dtbUserId			= propMap.get("dtbUserId") == null ? "XMLFIOESBUSR" : propMap.get("dtbUserId");
				chequeNo			= propMap.get("chequeNo") == null ? "" : propMap.get("chequeNo");
				charges				= propMap.get("charges") == null ? "" : propMap.get("charges");
			}
			else
			{
				Logger.log("CreateTransactionWC   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(externalReference);      // 0
			reqValueList.add(debitCurrency);          // 1
			reqValueList.add(creditCurrency);         // 2
			reqValueList.add(debitAmount);            // 3
			reqValueList.add(debitBranch);            // 4
			reqValueList.add(creditBranch);           // 5
			reqValueList.add(valueDate);              // 6
			reqValueList.add(source);                 // 7
			reqValueList.add(dtbUserId);              // 8
			reqValueList.add(transactionDate);        // 9
			reqValueList.add(narration);              // 10
			reqValueList.add(debitAccount);           // 11
			reqValueList.add(creditAccount);          // 12
			reqValueList.add(productCode);            // 13
			reqValueList.add(chequeNo);               // 14
			reqValueList.add(charges);                // 15

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data   
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(debitCurrency);//2
			exrateData.add(creditCurrency);//3
			exrateData.add(debitAmount);//4
			exrateData.add(debitBranch);//5
		    exrateData.add(creditBranch);//6
			exrateData.add(api.getRequestBody());//7
			exrateData.add(status);	//8
			exrateData.add(externalReference);//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
			exrateData.add(api.getReqMethod());//11
			exrateData.add(api.getApiUrl());//12
		
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertIFTCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertCreateTransaction()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("CreateTransactionWC-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					responseCode	= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					paymentStatus	= resultHM.get("status") == null ? "" : resultHM.get("status");
					if ("200".equals(responseCode)) 
					{
					    status = "S";
					    externalRef 	= resultHM.get("externalRef") == null ? "" : resultHM.get("externalRef");
						cbsRef	        = resultHM.get("cbsRef") == null ? "" : resultHM.get("cbsRef");
					} 
					else 
					{
					    status = "F";
					    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						errorCode			=  responseCode;
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("externalRef", externalRef);
					respResult.put("cbsRef", cbsRef);
					respResult.put("errorCode", errorCode);
					respResult.put("responseCode", responseCode);
					respResult.put("errorDescription", errorDescription);
				}
				else
				{
					Logger.log("CreateTransactionWC API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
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
					exrateData.add(cbsRef);				//5 
					exrateData.add(errorDescription);	//6
					exrateData.add(errorCode);			//7 
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = dtbCnt.updateIFTCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatecreateTransactionWC- Error while calling updateCreateTransaction exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("CreateTransactionWC Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("CreateTransactionWC Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//currency exchange
	public HashMap<String,String> DtbCurrencyExchange(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 	
		String apiName				= "DTB_CURRENCY_EXCHANGE";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String fromCurrency	    	= exData.get(2) == null ? "" : exData.get(2); //from Country
		String toCurrency		    = exData.get(3) == null ? "" : exData.get(3); //to Country
		String res 					= "";
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");	
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String errorDescription="", response = "",responseCode="";
			String 	externalRef="",rateMasterIo="",brn="",rateType="",midRate="",buySpread="",saleSpread="",buyRate="", saleRate="",rateDate="",status="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("DtbCurrencyExchange   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			api.setReqPropertyMap(reqPropertyMap);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(fromCurrency);	//0
			reqValueList.add(toCurrency); //1
			
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			// insert currency Exchange integration data  
			ArrayList<String> currencyExchangeReqData = new ArrayList<String>(); 
			currencyExchangeReqData.add(groupId);//0			
			currencyExchangeReqData.add(userId);	//1
			currencyExchangeReqData.add(api.getReqMethod());//2
			currencyExchangeReqData.add(api.getApiUrl());//3
			currencyExchangeReqData.add(api.getRequestBody());//4
			currencyExchangeReqData.add(fromCurrency);//5
			currencyExchangeReqData.add(toCurrency);	//6
			currencyExchangeReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
			
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDtbCurrencyExchange(currencyExchangeReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDtbCurrencyExchange()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbCurrencyExchange-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);									
						
						status 			=  resultHM.get("STATUS") == null ? "" : resultHM.get("STATUS");
						responseCode 	=  resultHM.get("Response_Code") == null ? "" : resultHM.get("Response_Code") ;
						externalRef 	=  resultHM.get("ExternalRef") == null ? "" : resultHM.get("ExternalRef") ;	
						rateMasterIo 	=  resultHM.get("Rate-Master-IO") == null ? "" : resultHM.get("Rate-Master-IO") ;	
						
						Logger.log("rateMasterIo Response  : " + rateMasterIo , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);								
						
						if (status.equalsIgnoreCase("SUCCESS"))
						{
							apiStatus="S";
							reqData = new ArrayList<String>();
							reqData.add(rateMasterIo);
							
							Map<String, String> rateResponseMap = trjsonp.readJSONRequestData(reqData);	
							
							brn         = rateResponseMap.get("BRN") == null ? "" : rateResponseMap.get("BRN");
							rateType    = rateResponseMap.get("RATETYPE") == null ? "" : rateResponseMap.get("RATETYPE");
							midRate     = rateResponseMap.get("MIDRATE") == null ? "" : rateResponseMap.get("MIDRATE");
							buySpread   = rateResponseMap.get("BUYSPREAD") == null ? "" : rateResponseMap.get("BUYSPREAD");
							saleSpread  = rateResponseMap.get("SALESPREAD") == null ? "" : rateResponseMap.get("SALESPREAD");
							buyRate     = rateResponseMap.get("BUYRATE") == null ? "" : rateResponseMap.get("BUYRATE");
							saleRate    = rateResponseMap.get("SALERATE") == null ? "" : rateResponseMap.get("SALERATE");
							rateDate    = rateResponseMap.get("RATEDATE") == null ? "" : rateResponseMap.get("RATEDATE");
							
							respResult.put("brn", brn);
							respResult.put("rateType", rateType);
							respResult.put("midRate", midRate);
							respResult.put("buySpread", buySpread);
							respResult.put("saleSpread", saleSpread);
							respResult.put("buyRate", buyRate);
							respResult.put("saleRate", saleRate);
							respResult.put("rateDate", rateDate);
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("responseCode", responseCode);
						}
						else 
						{
							//failed status
							status 			=  resultHM.get("Status") == null ? "" : resultHM.get("Status");
							errorDescription 	=  resultHM.get("Error Description") == null ? "" : resultHM.get("Error Description") ;
							errorCode 			=  resultHM.get("Response Code") == null ? "" : resultHM.get("Response Code") ;
							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);                
							respResult.put("errorDescription", errorDescription);     
						}
					}
					catch(Throwable t)
					{
						Logger.log("DtbCurrencyExchange Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("DtbCurrencyExchange parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else {
					//Empty Response Received from DtbQueryCustomerByID API
					Logger.log("DtbCurrencyExchange API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				respResult.put("status", status);
				respResult.put("apiStatus", apiStatus);
				
				int updateResult = -1;
				if(null != res && !"".equals(res))
				{	 
					currencyExchangeReqData = new ArrayList<String>();
					currencyExchangeReqData.add(groupId);					//0
					currencyExchangeReqData.add(userId);   					//1
					currencyExchangeReqData.add(""+insertResult);   		//2
					currencyExchangeReqData.add(res);						//3
					currencyExchangeReqData.add(apiStatus);					//4
					currencyExchangeReqData.add(brn);						//5
					currencyExchangeReqData.add(rateType);					//6
					currencyExchangeReqData.add(midRate);					//7
					currencyExchangeReqData.add(buySpread);					//8
					currencyExchangeReqData.add(saleSpread);				//9
					currencyExchangeReqData.add(buyRate);					//10
					currencyExchangeReqData.add(saleRate);					//11
					currencyExchangeReqData.add(rateDate);					//12
					currencyExchangeReqData.add(errorDescription);			//13
					currencyExchangeReqData.add(errorCode);					//14
					currencyExchangeReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//15
					try
					{
						updateResult = dtbCnt.updateDtbCurrencyExchange(currencyExchangeReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDtbCurrencyExchange- Error while calling updateDTBQueryCustomerByID exrateData : " + currencyExchangeReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
			else {
				Logger.log(apiName+ "Error while insertDtbCurrencyExchange(), response received as -1", "DTBIntegration.java", apiName,null,Logger.CRITICAL, groupId);
			}
		}	
		else
		{
			Logger.log("updateDtbCurrencyExchange Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("DtbCurrencyExchange Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}	
	
	//QUERY ACCOUNT 
	public HashMap<String, String> DtbQueryAccount(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName             = "DTB_QUERY_ACCOUNT"; 
		String status              = "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String accountNo		    = exData.get(2) == null ? "" : exData.get(2); //accountNo

		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="",authToken="";
			String responseCode= "", errorDescription="",errorCode="",branchCode = "", accountNumber= "", customerName= "", accType= "", accStat= "", acyAvailableBal= "",dtbStatus="";

			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				username				= propMap.get("username") == null ? "" : propMap.get("username");
				password				= propMap.get("password") == null ? "" : propMap.get("password");
				authToken				= propMap.get("authToken") == null ? "" : propMap.get("authToken");
				
			}
			else
			{
				Logger.log("DtbQueryAccount   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	

			//requestBody
            ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(accountNo);//0
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(api.getReqMethod());//2
			exrateData.add(api.getApiUrl());//3
			exrateData.add(api.getRequestBody());//4
			exrateData.add(accountNo);//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryAccount(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBQueryAccount()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbQueryAccount-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					responseCode     = resultHM.get("responseCode")     == null ? "" : resultHM.get("responseCode");
					branchCode       = resultHM.get("branchCode")       == null ? "" : resultHM.get("branchCode");
					accountNumber    = resultHM.get("accountNumber")    == null ? "" : resultHM.get("accountNumber");
					customerName     = resultHM.get("customerName")     == null ? "" : resultHM.get("customerName");
					accType          = resultHM.get("accType")         == null ? "" : resultHM.get("accType");
					accStat          = resultHM.get("accStat")          == null ? "" : resultHM.get("accStat");
					acyAvailableBal  = resultHM.get("acyAvailableBal")  == null ? "" : resultHM.get("acyAvailableBal");
					dtbStatus  		 = resultHM.get("status")  == null ? "" : resultHM.get("status");

					if ("200".equals(responseCode)) {
					    status = "S";
					} else {
					    status = "F";
					    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						errorCode			=  responseCode;
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("branchCode", branchCode);
					respResult.put("accountNumber", accountNumber);
					respResult.put("customerName", customerName);
					respResult.put("accType", accType);
					respResult.put("accStat", accStat);
					respResult.put("acyAvailableBal", acyAvailableBal);
					respResult.put("errorCode", errorCode);
					respResult.put("errorDescription", errorDescription);
					respResult.put("status", dtbStatus);
					
				}
				else
				{
					Logger.log("DtbQueryAccount API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//dtbId
					exrateData.add(res);				//3
					exrateData.add(status);				//4
					exrateData.add(branchCode);			//5
					exrateData.add(accountNumber);		//6
					exrateData.add(customerName);		//7
					exrateData.add(accType);			//8
					exrateData.add(accStat);		    //9
					exrateData.add(acyAvailableBal);	//10
					exrateData.add(errorDescription);	//11
					exrateData.add(errorCode);			//12
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//13
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryAccount(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBQueryAccount- Error while calling updateCreateTransaction exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("DtbQueryAccount Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("DtbQueryAccount Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public int addDTBSenderAccounts(String groupId,String userId,String dtbCustByIdResponse)
	{
		DTBIntegrationController DTBIntegrationCntrl = new DTBIntegrationController();
		AccountController accCntrl= new AccountController();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		String apiName			= "addDTBSenderAccounts";
		int noOfAccountAdded	= 0;
		int addResult 			= -1;
		String grantType = "";

		try
		{
			propMap = DTBIntegrationCntrl.getApiPropDetails(groupId,propApiName);
		}
		catch(Throwable t)
		{	
			Logger.log( "Error in getApiPropDetails ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, groupId);
		}
		
		if(null != propMap && propMap.size() > 0)
		{
			grantType	= propMap.get("grantType") == null ? "client_credentials" : propMap.get("grantType");
			//need to discuss to add property
		}	
		else
		{
			Logger.log(apiName+" Api  properties not found:", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
		}
		
		
		if (null != dtbCustByIdResponse && !"".equalsIgnoreCase(dtbCustByIdResponse))
		{
			try 
			{
				JSONArray ary = new JSONArray(dtbCustByIdResponse);
										
				for (int i = 0; i < ary.length(); i++) 
				{
					JSONObject jsonobject = ary.getJSONObject(i);
					
					ArrayList<String> reqData = new ArrayList<String>();
					
					reqData.add(jsonobject.toString());
				
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

					Map<String,String> responseHM = trjsonp.readJSONRequestData(reqData);	
								
					Logger.log("Parsed map Record: "+i+"-)"+ responseHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
					
					String accHolderName	= responseHM.get("fullName") == null ? "" : responseHM.get("fullName");
					String nickName			= responseHM.get("shortName") == null ? "" : responseHM.get("shortName");
					String accNumber 		= responseHM.get("accNumber") == null ? "" : responseHM.get("accNumber");
					String customerNumber 	= responseHM.get("customerNumber") == null ? "" : responseHM.get("customerNumber");
					String accOpenDate 		= responseHM.get("accOpenDate") == null ? "" : responseHM.get("accOpenDate");
					String customerCategory = responseHM.get("customerCategory") == null ? "" : responseHM.get("customerCategory");
					String country 			= responseHM.get("country") == null ? "" : responseHM.get("country");
					String accBranchCode 	= responseHM.get("accBranchCode") == null ? "" : responseHM.get("accBranchCode");
					String accClass 		= responseHM.get("accClass") == null ? "" : responseHM.get("accClass");
					String accClassDesc 	= responseHM.get("accClassDesc") == null ? "" : responseHM.get("accClassDesc");
					String accCurrency 		= responseHM.get("accCurrency") == null ? "" : responseHM.get("accCurrency");
					String accDormant 		= responseHM.get("accDormant") == null ? "" : responseHM.get("accDormant");
					String accStatus 		= responseHM.get("accStatus") == null ? "" : responseHM.get("accStatus");
					String accRecordStatus 	= responseHM.get("accRecordStatus") == null ? "" : responseHM.get("accRecordStatus");
					String accStatBlock 	= responseHM.get("accStatBlock") == null ? "" : responseHM.get("accStatBlock");
					String accFrozen 		= responseHM.get("accFrozen") == null ? "" : responseHM.get("accFrozen");
					String accNoDebit 		= responseHM.get("accNoDebit") == null ? "" : responseHM.get("accNoDebit");
					String accNoCredit 		= responseHM.get("accNoCredit") == null ? "" : responseHM.get("accNoCredit");
					String accStopPay 		= responseHM.get("accStopPay") == null ? "" : responseHM.get("accStopPay");
					String accTotalAvlBal 	= responseHM.get("accTotalAvlBal") == null ? "" : responseHM.get("accTotalAvlBal");
					String jointAccIndicator= responseHM.get("jointAccIndicator") == null ? "" : responseHM.get("jointAccIndicator");
					String customerRecordStatus = responseHM.get("customerRecordStatus") == null ? "" : responseHM.get("customerRecordStatus");
					String accDateLastCredit 	= responseHM.get("accDateLastCredit") == null ? "" : responseHM.get("accDateLastCredit");
					String accDateLastDebit 	= responseHM.get("accDateLastDebit") == null ? "" : responseHM.get("accDateLastDebit");

					
					//need to discuss filter and condition to add accounts
					
					
					//checkDuplicateSenderAccount
					ArrayList<String> bankData = new ArrayList<String>();
					ArrayList<String> accResult = new ArrayList<String>();
					
					bankData.add(groupId);
					bankData.add(userId);
					bankData.add("Diamond Trust Bank"); //bankname- time being hardcoded
					bankData.add(accNumber); //accountNo
					bankData.add(""); //nickname
					
					try
					{
						accResult  = accCntrl.checkDuplicateSenderAccount(bankData);
					}
					catch(Throwable t)
					{
						Logger.log("4003 Error in checkDuplicateSenderAccount", "DTBIntegration",apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("INFO: signUpOutwards- checkDuplicateSenderAccount:"+accResult, "DTBIntegration", apiName, null, Logger.INFO, groupId);
					
					if (accResult != null && accResult.size() > 0)
					{
						Logger.log("INFO: SenderAccount already exists"+i+")"+accResult, "DTBIntegration",apiName, null, Logger.INFO, groupId);
						continue;
					}
					else
					{
						//addSenderAccount
						if (!"Y".equalsIgnoreCase(accDormant))
						{
							ArrayList addAccountReqData = new ArrayList();
							
							addAccountReqData.add(groupId);
							addAccountReqData.add(userId);
							addAccountReqData.add(userId); // loginId//Pan
							addAccountReqData.add(nickName);
							addAccountReqData.add("2"); // roleId
							addAccountReqData.add(country);//country
							addAccountReqData.add(accCurrency);//currency
							addAccountReqData.add("N"); // outwardFlag
							addAccountReqData.add(accHolderName);//name
							addAccountReqData.add("Diamond Trust Bank"); // 10 Bank Name
							addAccountReqData.add(accNumber);//acct Number
							addAccountReqData.add("");//AccountTYpe
							addAccountReqData.add("");//getProcessType
							addAccountReqData.add(accCurrency);//getAccCurrencyCode
							addAccountReqData.add("");//getRoutingNumber
							addAccountReqData.add("");//getTransitNumber
							addAccountReqData.add("");//getSwiftCode
							addAccountReqData.add("");//getIban
							addAccountReqData.add("");//getBsbCode
							addAccountReqData.add(""); // 20//getSortCode
							addAccountReqData.add(accBranchCode);//getIfsc
							addAccountReqData.add("123456");//getBankNumber need to discuss
							addAccountReqData.add("");//getBranchCode
							addAccountReqData.add(accBranchCode);//getBankBranch
							addAccountReqData.add("");//getBankCity
							addAccountReqData.add("");//getBankState
							addAccountReqData.add(country);//getBankCountry
							addAccountReqData.add(""); // creditValue
							addAccountReqData.add(""); // creditValue2
							addAccountReqData.add(""); // creditValue3   // 30
							addAccountReqData.add(""); // debitValue
							addAccountReqData.add("0"); // noOfAttempts
							addAccountReqData.add("N");//getIsSwiftCodeValid
							addAccountReqData.add("Y"); // isSameBank
							addAccountReqData.add("N");//getIsDefaultAcc
							addAccountReqData.add(""); // txnPurpose
							addAccountReqData.add("Y");//getTncAgree
							addAccountReqData.add("A"); // authStatus
							addAccountReqData.add("R"); // recordStatus
							addAccountReqData.add(""); // 40 getRemark
							addAccountReqData.add("Y"); // isActive
							addAccountReqData.add("");//getUserId
							addAccountReqData.add(""); // updatedBy
							addAccountReqData.add(""); // authorizedBy
							addAccountReqData.add(""); // userRole
							addAccountReqData.add("");//getProcessingPartner
							addAccountReqData.add("");//getProcessingMode
							addAccountReqData.add(""); // verifiedBy
							addAccountReqData.add(""); // field1
							addAccountReqData.add(""); // field2  // 50
							
							try
							{
								addResult  = accCntrl.addSenderAccount(addAccountReqData);
							}
							catch(Throwable t)
							{
								Logger.log("4003 Error in addSenderAccount ", "DTBIntegration",apiName, t, Logger.CRITICAL, groupId);
							}
							
							Logger.log("INFO: SenderAccount addSenderAccount:"+addResult, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);
						}
					}
					if(addResult > 0)
					{
						noOfAccountAdded=noOfAccountAdded+1;
					}
				}
			} 
			catch (JSONException t) 
			{
				Logger.log("Error while calling parse ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("INFO: Final Sender Account added to  UserId:"+userId+",accountAdded"+noOfAccountAdded, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);
		}
		
		return noOfAccountAdded;
	}

//DtbQueryTransactionAll
	public HashMap<String,String> DtbQueryTransactionAll(ArrayList <String> exData)
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "DTB_QUERY_TRANSACTION_ALL";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String rgtn		    	    = exData.get(2) == null ? "" : exData.get(2); //rgtn
		String type		    	    = exData.get(3) == null ? "" : exData.get(3); //type
		String uniqueId		    	= exData.get(4) == null ? "" : exData.get(4); //uniqueId

		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String responseId = "", timestamp = "",errorDescription="", statusMessage = "",responseCode="", message = "",id="",order="";
			String status="",paymentType="",paymentReference="",cbsReference="",endToEndId="";
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut")       == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("DtbQueryTransactionAll   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty means header contains
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//RequestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(type);	//0
			reqValueList.add(uniqueId);	//1

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryCustomerReqData = new ArrayList<String>(); 
			
			queryCustomerReqData.add(groupId);//0			
			queryCustomerReqData.add(userId);	//1
			queryCustomerReqData.add(api.getReqMethod());//2
			queryCustomerReqData.add(api.getApiUrl());//3
			queryCustomerReqData.add(api.getRequestBody());//4
			queryCustomerReqData.add(type);//5
			queryCustomerReqData.add(uniqueId);//6
			queryCustomerReqData.add(rgtn);//7
			queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryTransactionAll(queryCustomerReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBQueryTransactionAll()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbQueryTransactionAll-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);									
						status 			    = resultHM.get("status")           == null ? "" : resultHM.get("status");
						responseCode 	    = resultHM.get("responseCode")    == null ? "" : resultHM.get("responseCode") ;
						//Logger.log("rateMasterIo Response  : " + rateMasterIo , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);								
						if (status.equalsIgnoreCase("SUCCESS") || ("400".equalsIgnoreCase(responseCode) && "KE_MOMO_B2C".equalsIgnoreCase(type)))
						{
							//response success
							apiStatus="S";
							
							//parse Response
							statusMessage 	    = resultHM.get("statusMessage")    == null ? "" : resultHM.get("statusMessage") ;	
							type 	            = resultHM.get("type")             == null ? "" : resultHM.get("type") ;	
							uniqueId 	        = resultHM.get("uniqueId")         == null ? "" : resultHM.get("uniqueId") ;	
							paymentType 	    = resultHM.get("paymentType")      == null ? "" : resultHM.get("paymentType") ;	
							paymentReference 	= resultHM.get("paymentReference") == null ? "" : resultHM.get("paymentReference") ;	
							cbsReference 		= resultHM.get("cbsReference") == null ? "" : resultHM.get("cbsReference") ;	
							endToEndId 		= resultHM.get("endToEndId") == null ? "" : resultHM.get("endToEndId") ;	

							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("responseCode", responseCode);
							respResult.put("statusMessage", statusMessage);
							respResult.put("type", type);
							respResult.put("uniqueId", uniqueId);
							respResult.put("paymentType", paymentType);
							respResult.put("paymentReference", paymentReference);
							respResult.put("cbsReference", cbsReference);
							respResult.put("endToEndId", endToEndId);

						}
						else 
						{
							//failed status
							errorCode			=  responseCode;
							errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("responseCode", errorCode);                
							respResult.put("errorDescription", errorDescription);     
						}
					}
					catch(Throwable t)
					{
						Logger.log("DtbQueryTransactionAll Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("DtbQueryTransactionAll parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				respResult.put("status", status);
				respResult.put("apiStatus", apiStatus);
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryCustomerReqData = new ArrayList<String>();
					
					queryCustomerReqData.add(groupId);			//0
					queryCustomerReqData.add(userId);   		//1
					queryCustomerReqData.add(""+insertResult);  //2
					queryCustomerReqData.add(res);				//3
					queryCustomerReqData.add(apiStatus);		//4
					queryCustomerReqData.add(errorDescription);	//5
					queryCustomerReqData.add(errorCode);		//6
					queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryTransactionAll(queryCustomerReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBQueryTransactionAll- Error while calling updateDTBQueryTransactionAll exrateData : " + queryCustomerReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("updateDTBQueryTransactionAll Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("updateDTBQueryTransactionAll Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	//DtbBalanceInquiry
	public HashMap<String,String> dtbBalanceInquiry(ArrayList <String> exData)
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "DTB_BALANCE_INQUIRY";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendAcctId		    = exData.get(2) == null ? "" : exData.get(2); //sendAcctId
		String accNumber	    	= exData.get(3) == null ? "" : exData.get(3); //accno
		String accBranch	    	= exData.get(4) == null ? "" : exData.get(4); //accbrn
		
		String res 					= "", status="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			
			String responseId = "", timestamp = "",errorDescription="", response = "",responseCode="", message = "",id="",order="";
			String Status="",balenceDetails="";
			String availableBalence="";
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("DTB_BALANCE_INQUIRY   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(sendAcctId);//0
			reqValueList.add(accNumber); //1
			reqValueList.add(accBranch); //2
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryBalanceInquiryReqData = new ArrayList<String>(); 
			
			queryBalanceInquiryReqData.add(groupId);//0			
			queryBalanceInquiryReqData.add(userId);	//1
			queryBalanceInquiryReqData.add(sendAcctId);//2
			queryBalanceInquiryReqData.add(api.getReqMethod());//3
			queryBalanceInquiryReqData.add(api.getApiUrl());//4
			queryBalanceInquiryReqData.add(api.getRequestBody());//5
			queryBalanceInquiryReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryBalanceInquiry(queryBalanceInquiryReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBQueryBalanceInquiry()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbBalanceInquiry-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
					    response	= resultHM.get("Response") == null ? "" : resultHM.get("Response") ;
						
						Logger.log("Parsed Response :" +response , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						String custpersonal="";
						
						if (null!=response && !"".equalsIgnoreCase(response))
						{
							apiStatus="S";
							try 
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> customerDetailsMap = new HashMap<>();	
								reqData.add(response);
										
								try
								{
									customerDetailsMap = trjsonp.readJSONRequestData(reqData);	
								}
								catch(Throwable t)
								{	
									Logger.log( "Error in readJSONRequestData ", "DTBIntegration.java",apiName, t, Logger.CRITICAL,groupId);
								}
										
								if (null != customerDetailsMap && customerDetailsMap.size()>0) 
								{
									status 			=  customerDetailsMap.get("Status") == null ? "" : customerDetailsMap.get("Status") ;
									responseCode 	=  customerDetailsMap.get("Response_Code") == null ? "" : customerDetailsMap.get("Response_Code") ;
									balenceDetails 	=  customerDetailsMap.get("BALANCE_DETAILS") == null ? "" : customerDetailsMap.get("BALANCE_DETAILS") ;
								
									if (null != balenceDetails && !"".equalsIgnoreCase(balenceDetails) && "SUCCESS".equalsIgnoreCase(status))
									{
										apiStatus= "S";
										reqData = new ArrayList<String>();
										HashMap<String,String> custAccountDtlsMap = new HashMap<>();	
										reqData.add(balenceDetails);
										
										try
										{
											custAccountDtlsMap = trjsonp.readJSONRequestData(reqData);	
										}
										catch(Throwable t)
										{	
											Logger.log( "Error in readJSONRequestData ", "DTBIntegration.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != custAccountDtlsMap && custAccountDtlsMap.size()>0) 
										{
											availableBalence =  custAccountDtlsMap.get("DIS_TOT_AVL_AMOUNT") == null ? "" : custAccountDtlsMap.get("DIS_TOT_AVL_AMOUNT") ;
											respResult.put("availableBalence", availableBalence);
											Logger.log("Parsed Response  : "+availableBalence, "DTBIntegration.java",apiName, null, Logger.INFO,groupId);	
										}
									}
								}
								respResult.put("status", status);
								respResult.put("responseCode", responseCode);
								respResult.put("apiStatus", apiStatus);
								
							}
							catch (Throwable t) 
							{
								Logger.log("Error while calling parseResponse card", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}
						}
						else 
						{
							//failed status
							errorDescription 	=  resultHM.get("Error Description") == null ? "" : resultHM.get("Error Description") ;
							errorCode 			=  resultHM.get("Response Code") == null ? "" : resultHM.get("Response Code") ;
							status 				=  resultHM.get("Status") == null ? "" : resultHM.get("Status") ;

							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
							respResult.put("status", status);
							respResult.put("apiStatus", apiStatus);
						}
					}
					catch(Throwable t)
					{
						Logger.log("DTB_BALANCE_INQUIRY Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("DTB_BALANCE_INQUIRY parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryBalanceInquiryReqData = new ArrayList<String>();
					
					queryBalanceInquiryReqData.add(groupId);		//0
					queryBalanceInquiryReqData.add(userId);   		//1
					queryBalanceInquiryReqData.add(""+insertResult); //2
					queryBalanceInquiryReqData.add(res);				//3
					queryBalanceInquiryReqData.add(apiStatus);		//4
					queryBalanceInquiryReqData.add(availableBalence);	//5
					queryBalanceInquiryReqData.add(errorDescription);	//6
					queryBalanceInquiryReqData.add(errorCode);		//7
					queryBalanceInquiryReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryBalanceInquiry(queryBalanceInquiryReqData);
					}
					catch(Throwable t)
					{
						Logger.log("DTB_BALANCE_INQUIRY- Error while calling updateDTBQueryBalanceInquiry exrateData : " + queryBalanceInquiryReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("DTB_BALANCE_INQUIRY Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("DTB_BALANCE_INQUIRY Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	
	//dtbPesalinkTxnStatus
	public HashMap<String,String> dtbPesalinkTxnStatus(ArrayList <String> exData)
	{
		
		HashMap<String, String> respResult = new HashMap<String, String>(); 
			
		String apiName				= "DTB_PESALINK_TXN_STATUS";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String tfpin				= exData.get(1) == null ? "" : exData.get(1); //tfpin
		String endToEndId		    = exData.get(2) == null ? "" : exData.get(2); //endtoendid
			
		String res 					= "";
			
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
			
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("GET");
				
			api.setPostQueryParamFlag(true);
				
			HashMap<String,String> propMap = new HashMap<String,String>();
		
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String responseId = "", timestamp = "",errorDescription="",responseCode="";
			String status="",txnStatus="",txnRefNo="",createDate="",acceptTime="";
				
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
				
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut")       == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("dtbPesalinkTxnStatus   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
				
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			
			//RequestProperty means header contains
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
				
			api.setReqPropertyMap(reqPropertyMap);	
				
			//RequestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
				
			reqValueList.add(endToEndId);	//0

			api.setReqValueList(reqValueList);			
									
			api.setRequestBodyData();
							
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
					
			// insert integration Experian data  
			ArrayList<String> queryCustomerReqData = new ArrayList<String>(); 
				
			queryCustomerReqData.add(groupId);//0			
			queryCustomerReqData.add(tfpin);	//1
			queryCustomerReqData.add(api.getReqMethod());//2
			queryCustomerReqData.add(api.getApiUrl());//3
			queryCustomerReqData.add(api.getRequestBody());//4
			queryCustomerReqData.add(endToEndId);//5
			queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
							
			int insertResult	= -1;
				
			try
			{
				insertResult = dtbCnt.insertDTBPesalinkTxnStatus(queryCustomerReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBPesalinkTxnStatus()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
				
			Logger.log(apiName+"-"+tfpin+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
							
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DTBPesalinkTxnStatus-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);									
						
                        responseCode 	     = resultHM.get("responseCode")      == null ? "" : resultHM.get("responseCode") ;
                    	txnStatus 	         = resultHM.get("txnStatus")         == null ? "" : resultHM.get("txnStatus") ;	
                        
                        if (txnStatus.equalsIgnoreCase("ACCP") || txnStatus.equalsIgnoreCase("Accepted"))
						{
							apiStatus="S";
							status 			     = "success";
					 		txnRefNo 	         = resultHM.get("txnRefNo")          == null ? "" : resultHM.get("txnRefNo") ;	
	                        createDate 	         = resultHM.get("createDate")        == null ? "" : resultHM.get("createDate") ;	
	                        acceptTime 	         = resultHM.get("acceptTime")        == null ? "" : resultHM.get("acceptTime") ;	
							
	                        respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("status", status);
							respResult.put("txnStatus", txnStatus);
							respResult.put("txnRefNo", txnRefNo);
							respResult.put("responseCode", responseCode);
							respResult.put("createDate", createDate);
							respResult.put("acceptTime", acceptTime);
						}
						else 
						{
							errorCode 		 = resultHM.get("responseCode")          == null ? "" : resultHM.get("responseCode") ;
							
							if (resultHM.containsKey("errorDescription")) {
						    	errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						    } else if (resultHM.containsKey("msg")) {
						    	errorDescription 	=  resultHM.get("msg") == null ? "" : resultHM.get("msg") ;
						    }
							
							
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("status", "Failure");
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("DTBPesalinkTxnStatus Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
						
					Logger.log("DTBPesalinkTxnStatus parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				respResult.put("apiStatus", apiStatus);
					
				int updateResult = -1;
		
				if(null != res && !"".equals(res))
				{	 
					queryCustomerReqData = new ArrayList<String>();
						
					queryCustomerReqData.add(groupId);			//0
					queryCustomerReqData.add(tfpin);   		    //1
					queryCustomerReqData.add(""+insertResult);  //2
					queryCustomerReqData.add(res);				//3
					queryCustomerReqData.add(apiStatus);		//4
					queryCustomerReqData.add(txnStatus);		//5
					queryCustomerReqData.add(txnRefNo);			//6
					queryCustomerReqData.add(errorDescription);	//7
					queryCustomerReqData.add(errorCode);		//8
					queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
						
					try
					{
						updateResult = dtbCnt.updateDTBPesalinkTxnStatus(queryCustomerReqData);
					}
					catch(Throwable t)
					{
							Logger.log("updateDTBPesalinkTxnStatus- Error while calling updateDTBPesalinkTxnStatus exrateData : " + queryCustomerReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("updateDTBPesalinkTxnStatus Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
			
		Logger.log("updateDTBPesalinkTxnStatus Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			
		return respResult;
	}

	// DtbQueryTransaction
	public HashMap<String, String> dtbQueryTransaction(ArrayList<String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName 		= "DTB_QUERY_TRANSACTION";
		String apiStatus 	= "F";
		String groupId 		= exData.get(0) == null ? "" : exData.get(0);
		String userId 		= exData.get(1) == null ? "" : exData.get(1);
		String rgtn 		= exData.get(2) == null ? "" : exData.get(2); // rgtn
		String refno 		= exData.get(3) == null ? "" : exData.get(3); // refno

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("GET");

			api.setPostQueryParamFlag(true);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", authToken = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", statusMessage = "", responseCode = "",
					message = "", id = "", order = "";
			String status = "", paymentType = "", paymentReference = "";

			try 
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t,
						Logger.CRITICAL, api.getGroupId());
			}

			if (null != propMap && propMap.size() > 0) 
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} 
			else 
			{
				Logger.log("DtbQueryTransaction   Api  properties not found  for userId  :", "DTBIntegration.java",
						apiName, null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// generate Auth Token
			try 
			{
				authToken = generateAuthToken(groupId, propMap);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + "4003 Error getting authToken ()  ", "DTBIntegration.java", apiName, t,
						Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :" + authToken, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);

			// RequestProperty means header contains
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer " + authToken);

			api.setReqPropertyMap(reqPropertyMap);

			// RequestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(refno); // 0

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "DTBIntegration.java", apiName, null,Logger.CONF, groupId);

			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "DTBIntegration.java", apiName,null, Logger.CONF, groupId);

			// insert integration Experian data
			ArrayList<String> queryCustomerReqData = new ArrayList<String>();

			queryCustomerReqData.add(groupId);// 0
			queryCustomerReqData.add(userId); // 1
			queryCustomerReqData.add(api.getReqMethod());// 2
			queryCustomerReqData.add(api.getApiUrl());// 3
			queryCustomerReqData.add(api.getRequestBody());// 4
			queryCustomerReqData.add(rgtn);// 5
			queryCustomerReqData.add(refno);// 6
			queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 7

			int insertResult = -1;

			try 
			{
				insertResult = dtbCnt.insertDTBQueryTransaction(queryCustomerReqData);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + "Error in calling insertDTBQueryTransaction()", "DTBIntegration.java", apiName, t,Logger.CRITICAL, groupId);
			}

			Logger.log(apiName + "-" + userId + ",insertResult:" + insertResult, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);

			if (insertResult > 0) 
			{
				if ("N".equals(api.getStopFlag())) 
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
				} 
				else 
				{
					Logger.log("DtbQueryTransaction   stopped : " + api.toString(), "DTBIntegration.java", apiName,null, Logger.INFO, groupId);
				}

				if (null != res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();

					reqData.add(res);

					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData); // parse json into hashmap
						Logger.log("Parsed Response : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,
								groupId);
						status = resultHM.get("status") == null ? "" : resultHM.get("status");
						responseCode = resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
						statusMessage = resultHM.get("statusMessage") == null ? "" : resultHM.get("statusMessage");
						refno = resultHM.get("refno") == null ? "" : resultHM.get("refno");
						paymentType = resultHM.get("paymentType") == null ? "" : resultHM.get("paymentType");
						paymentReference = resultHM.get("paymentReference") == null ? "": resultHM.get("paymentReference");

						// Logger.log("rateMasterIo Response : " + rateMasterIo , "DTBIntegration.java",
						// apiName, null, Logger.INFO,groupId);
						if (status.equalsIgnoreCase("SUCCESS")) {
							// response success
							apiStatus = "S";
							// return Hashmap
							respResult.put("apiCallFlag", api.getIntgCallFlag());
							respResult.put("responseCode", responseCode);
							respResult.put("statusMessage", statusMessage);
							respResult.put("refno", refno);
							respResult.put("paymentType", paymentType);
							respResult.put("paymentReference", paymentReference);

						} else {
							// failed status
							errorCode = responseCode;
							errorDescription = resultHM.get("Error Description") == null ? "": resultHM.get("Error Description");
							// return Hashmap
							respResult.put("apiCallFlag", api.getIntgCallFlag());
							respResult.put("responseCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					} catch (Throwable t) {
						Logger.log("DtbQueryTransaction Response- Error in read Error Response", "DTBIntegration.java",
								apiName, t, Logger.CRITICAL, groupId);
					}

					Logger.log("DtbQueryTransaction parsedResponse : " + resultHM, "DTBIntegration.java", apiName, null,
							Logger.INFO, groupId);
				}
				respResult.put("status", status);
				respResult.put("apiStatus", apiStatus);

				int updateResult = -1;

				if (null != res && !"".equals(res)) 
				{
					queryCustomerReqData = new ArrayList<String>();

					queryCustomerReqData.add(groupId); // 0
					queryCustomerReqData.add(userId); // 1
					queryCustomerReqData.add("" + insertResult); // 2
					queryCustomerReqData.add(res); // 3
					queryCustomerReqData.add(apiStatus); // 4
					queryCustomerReqData.add(errorDescription); // 5
					queryCustomerReqData.add(errorCode); // 6
					queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 7

					try 
					{
						updateResult = dtbCnt.updateDTBQueryTransaction(queryCustomerReqData);
					} 
					catch (Throwable t) 
					{
						Logger.log("updateDTBQueryTransaction- Error while calling updateDTBQueryTransactionAll exrateData : "+ queryCustomerReqData,"DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
			}
		} 
		else 
		{
			Logger.log("updateDTBQueryTransactionAll Integration is stopped due to issues " + api.toString(),"DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		}

		Logger.log("updateDTBQueryTransactionAll Integration final feeResponse : " + respResult, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);

		return respResult;
	}
	
	//dtbPesalinkAcctValidate
	public HashMap<String, String> dtbPesalinkAcctValidate(ArrayList<String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>();
	
		String apiName 		= "DTB_PESALINK_ACCT_VALIIDATE";
		String apiStatus 	= "F";
		String groupId 		= exData.get(0) == null ? "" : exData.get(0);
		String tfpin 		= exData.get(1) == null ? "" : exData.get(1);//tfpin
		String benaccountno = exData.get(2) == null ? "" : exData.get(2); // benaccountno
		String bankcode 	= exData.get(3) == null ? "" : exData.get(3); // bankcode
	
		String res = "";
	
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("GET");
	
			api.setPostQueryParamFlag(true);
	
			HashMap<String, String> propMap = new HashMap<String, String>();
	
			String readTimeOut = "", connectionTimeOut = "", authToken = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", statusMessage = "", responseCode = "",
					message = "", id = "", order = "";
			String status = "", msgid="",benName="",benAccountNo="",receiverBankCode="";
	
			try 
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
	
			if (null != propMap && propMap.size() > 0) 
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} 
			else 
			{
				Logger.log("dtbPesalinkAcctValidate   Api  properties not found  for userId  :", "DTBIntegration.java",apiName, null, Logger.DEBUG, groupId);
			}
	
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
	
			// generate Auth Token
			try 
			{
				authToken = generateAuthToken(groupId, propMap);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + "4003 Error getting authToken ()  ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("authorizationToken :" + authToken, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
	
			// RequestProperty means header contains
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer " + authToken);
	
			api.setReqPropertyMap(reqPropertyMap);
	
			// RequestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
	
			reqValueList.add(benaccountno); // 0
			reqValueList.add(bankcode); // 1
	
			api.setReqValueList(reqValueList);
	
			api.setRequestBodyData();
	
			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "DTBIntegration.java", apiName, null,Logger.CONF, groupId);
	
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "DTBIntegration.java", apiName,null, Logger.CONF, groupId);
	
			// insert integration Experian data
			ArrayList<String> queryCustomerReqData = new ArrayList<String>();
	
			queryCustomerReqData.add(groupId);// 0
			queryCustomerReqData.add(tfpin); // 1
			queryCustomerReqData.add(api.getReqMethod());// 2
			queryCustomerReqData.add(api.getApiUrl());// 3
			queryCustomerReqData.add(api.getRequestBody());// 4
			queryCustomerReqData.add(bankcode);// 5
			queryCustomerReqData.add(benaccountno);// 6
			queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 7
	
			int insertResult = -1;
	
			try 
			{
				insertResult = dtbCnt.insertDTBQueryPesalinkAcctValidate(queryCustomerReqData);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + "Error in calling insertDTBQueryPesalinkAcctValidate()", "DTBIntegration.java", apiName, t,Logger.CRITICAL, groupId);
			}
	
			Logger.log(apiName + "-" + tfpin + ",insertResult:" + insertResult, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
	
			if (insertResult > 0) 
			{
				if ("N".equals(api.getStopFlag())) 
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
				} 
				else 
				{
					Logger.log("dtbPesalinkAcctValidate   stopped : " + api.toString(), "DTBIntegration.java", apiName,null, Logger.INFO, groupId);
				}
	
				if (null != res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
	
					reqData.add(res);
	
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData); // parse json into hashmap
						
						Logger.log("Parsed Response : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
						
						status 				= resultHM.get("status") == null ? "" : resultHM.get("status");
						responseCode 		= resultHM.get("responsecode") == null ? "" : resultHM.get("responsecode");
						msgid 				= resultHM.get("msgid") == null ? "" : resultHM.get("msgid");
						benAccountNo 		= resultHM.get("benAccountNo") == null ? "" : resultHM.get("benAccountNo");
						receiverBankCode 	= resultHM.get("receiverBankCode") == null ? "" : resultHM.get("receiverBankCode");
						
						if (status.equalsIgnoreCase("SUCCESS")) 
						{
							// response success
							apiStatus = "S";
							benName = resultHM.get("benname") == null ? "" : resultHM.get("benname");
							
							// return Hashmap
							respResult.put("apiCallFlag", api.getIntgCallFlag());
							respResult.put("status", status);
							respResult.put("responseCode", responseCode);
							respResult.put("msgid", msgid);
							respResult.put("benName", benName);
							respResult.put("receiverBankCode", receiverBankCode);
							respResult.put("benAccountNo", benAccountNo);
						} 
						else 
						{
							// failed status
							errorCode = responseCode;
							errorDescription = resultHM.get("Error Description") == null ? "": resultHM.get("Error Description");
							
							// return Hashmap
							respResult.put("apiCallFlag", api.getIntgCallFlag());
							respResult.put("msgid",msgid);
							respResult.put("status", status);
							respResult.put("receiverBankCode", receiverBankCode);
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
							respResult.put("benAccountNo", benAccountNo);
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("dtbPesalinkAcctValidate Response- Error in read Error Response", "DTBIntegration.java",apiName, t, Logger.CRITICAL, groupId);
					}
	
					Logger.log("dtbPesalinkAcctValidate parsedResponse : " + resultHM, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
				}
				
				respResult.put("apiStatus", apiStatus);
	
				int updateResult = -1;
	
				if (null != res && !"".equals(res)) 
				{
					queryCustomerReqData = new ArrayList<String>();
	
					queryCustomerReqData.add(groupId); // 0
					queryCustomerReqData.add(tfpin); // 1
					queryCustomerReqData.add("" +insertResult); // 2
					queryCustomerReqData.add(res); // 3
					queryCustomerReqData.add(apiStatus); // 4
					queryCustomerReqData.add(msgid); // 5
					queryCustomerReqData.add(status); // 6
					queryCustomerReqData.add(errorCode); // 7
					queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 8
	
					try 
					{
						updateResult = dtbCnt.updateDTBQueryPesalinkAcctValidate(queryCustomerReqData);
					} 
					catch (Throwable t) 
					{
						Logger.log("updateDTBQueryPesalinkAcctValidate- Error while calling updateDTBQueryTransactionAll exrateData : "+ queryCustomerReqData,
								"DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
			}
		} 
		else 
		{
			Logger.log("updateDTBQueryPesalinkAcctValidate Integration is stopped due to issues " + api.toString(),"DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		}
	
		Logger.log("updateDTBQueryPesalinkAcctValidate Integration final feeResponse : " + respResult, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);
	
		return respResult;
	}
		
	//DTB_PESALINK_SINGLETRANSFER
	public HashMap<String,String> dtbPesaLinkSingleTransfer(ArrayList <String> exData)	
	{
		HashMap<String, String> respResult = new HashMap<String, String>();  
 		String apiName				= "DTB_PESALINK_SINGLETRANSFER";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String tfpin				= exData.get(1) == null ? "" : exData.get(1);
		String txnAmount      		= exData.get(2) == null ? "" : exData.get(2);
		String receiverBankCode     = exData.get(3) == null ? "" : exData.get(3);
		String benAccountNo			= exData.get(4) == null ? "" : exData.get(4);
		String benPhoneNb   		= exData.get(5) == null ? "" : exData.get(5);
		String sender_msisdn   		= exData.get(6) == null ? "" : exData.get(6);
		String senderName     		= exData.get(7) == null ? "" : exData.get(7);
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String errorDescription="",responseCode="";
			String status="",msg="",externalRef="",endToEndId="";
			String sendToPhone="",narration="",pesalinkPoolAccount="",pesalinkProductCode="",pesalinkCallback="";;
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				sendToPhone 		    = propMap.get("sendToPhone") == null ? "N" : propMap.get("sendToPhone");
				narration               = propMap.get("pesalinkNarration") == null ? "SEND TO ACCOUNT" : propMap.get("pesalinkNarration");
				pesalinkPoolAccount     = propMap.get("pesalinkPoolAccount") == null ? "5037811001" : propMap.get("pesalinkPoolAccount");
				pesalinkProductCode     = propMap.get("pesalinkProductCode") == null ? "" : propMap.get("pesalinkProductCode");
				pesalinkCallback     	= propMap.get("pesalinkCallback") == null ? "" : propMap.get("pesalinkCallback");
				sender_msisdn           = propMap.get("pesalinkSenderPhoneNo") == null ? "" : propMap.get("pesalinkSenderPhoneNo");
			}
			else
			{
				Logger.log("dtbPesaLinkSingleTransfer Api  properties not found   :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(txnAmount);        // 0
			reqValueList.add(tfpin);   // 1
			reqValueList.add(""); // 2
			reqValueList.add(sender_msisdn);    // 3
			reqValueList.add(pesalinkPoolAccount);     // 4
			reqValueList.add(senderName);       // 5
			reqValueList.add(receiverBankCode); // 6
			reqValueList.add(sendToPhone);      // 7
			reqValueList.add(benPhoneNb);       // 8
			reqValueList.add(benAccountNo);     // 9
			reqValueList.add(narration);        //10
			reqValueList.add(pesalinkProductCode);      //11
			reqValueList.add(pesalinkCallback);      //12

			api.setReqValueList(reqValueList);					
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration singleTransferReq data  
			ArrayList<String> singleTransferReqData = new ArrayList<String>(); 
			
			singleTransferReqData.add(groupId);                     //0			
			singleTransferReqData.add(tfpin);						//1
			singleTransferReqData.add(api.getReqMethod());			//2
			singleTransferReqData.add(api.getApiUrl());				//3
			singleTransferReqData.add(api.getRequestBody());		//4
			singleTransferReqData.add(tfpin);					//5
			singleTransferReqData.add(tfpin);			//6
			singleTransferReqData.add(txnAmount);					//7
			singleTransferReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  	//8
						
			int insertResult	= -1;
			try
			{
				insertResult = dtbCnt.insertDtbPesaLinkSingleTransfer(singleTransferReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDtbPesaLinkSingleTransfer()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+tfpin+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbPesaLinkSingleTransfer -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData);
						
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
						status 			=  resultHM.get("status") == null ? "" : resultHM.get("status");
						msg 			=  resultHM.get("msg") == null ? "" : resultHM.get("msg") ;
						externalRef 	= resultHM.get("externalRef") == null ? "" : resultHM.get("externalRef") ;
						endToEndId		= resultHM.get("endToEndId") == null ? "" : resultHM.get("endToEndId") ;
						
						if (!"".equalsIgnoreCase(endToEndId))
						{
							apiStatus="S";
							respResult.put("status", status);
							respResult.put("msg",msg);
							respResult.put("externalRef", externalRef);
							respResult.put("endToEndId", endToEndId);
							respResult.put("apistatus", apiStatus);
						}
						else
						{
							apiStatus="F";
							errorDescription	= resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
							errorCode			= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode") ;
							
							respResult.put("status", status);
							respResult.put("msg",msg);
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
							respResult.put("externalRef", externalRef);
							respResult.put("apistatus", apiStatus);
						}						
						
					}
					catch(Throwable t)
					{
						Logger.log("DtbPesaLinkSingleTransfer Response- Error in reading Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("DtbPesaLinkSingleTransfer parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
								
				int updateResult = -1;
				if(null != res && !"".equals(res))
				{	 
					singleTransferReqData = new ArrayList<String>();
					
					singleTransferReqData.add(groupId);				//0
					singleTransferReqData.add(tfpin);   			//1
					singleTransferReqData.add(""+insertResult); 	//2
					singleTransferReqData.add(res);					//3
					singleTransferReqData.add(apiStatus);			//4
					singleTransferReqData.add(msg);					//5
					singleTransferReqData.add(status);				//6
					singleTransferReqData.add(endToEndId);			//7
					singleTransferReqData.add(errorCode);			//8
					singleTransferReqData.add(errorDescription);	//9
					singleTransferReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));   //10					
					try
					{
						updateResult = dtbCnt.updateDtbPesaLinkSingleTransfer(singleTransferReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDtbPesaLinkSingleTransfer- Error while calling updateDtbPesaLinkSingleTransfer exrateData : " + singleTransferReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult for updateDtbPesaLinkSingleTransfer :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbPesaLinkSingleTransfer Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbPesaLinkSingleTransfer Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		return respResult;
	}
	
	
	//dtbMpesaAndAirtelB2c
	public HashMap<String,String> dtbMpesaAndAirtelB2c(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String,String>(); 
		
		String groupId			   = exData.get(0) == null ? "" : exData.get(0);
		String userId			   = exData.get(1) == null ? "" : exData.get(1);
		String tfpin         	   = exData.get(2) == null ? "" : exData.get(2); 
		String beneficiaryMsisdn   = exData.get(3) == null ? "" : exData.get(3);
		String transactionAmount   = exData.get(4) == null ? "" : exData.get(4); 
		String customerMsisdn      = exData.get(5) == null ? "" : exData.get(5);
		String customerName        = exData.get(6) == null ? "" : exData.get(6);
		String recvCurrencyCode    = exData.get(7) == null ? "" : exData.get(7); 
		String walletType          = exData.get(8) == null ? "" : exData.get(8); 
	
		String apiName = "", apiStatus= "F", res= "", status="" ;
		
		if("MPESA".equalsIgnoreCase(walletType)) 
		{
			apiName="DTB_MPESA_B2c";
		}
		else if("Airtel Money".equalsIgnoreCase(walletType)) 
		{
			apiName="DTB_Airtel_B2c";
		}
		else 
		{
			respResult.put("status", "Failure");
		    respResult.put("errorDescription", "Unsupported MNO Code: " + walletType);
		    Logger.log("Selected API: for mnoCode: " + walletType, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		    return respResult;
		}
		
		Logger.log("Selected API: " + apiName + " for mnoCode: " + walletType, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			String readTimeOut = "", connectionTimeOut = "", username="", password="",authToken="";
			String externalRef="",responseCode="",errorDescription="",errorCode="",responseMessage="",cbsReference="";
			String walletPoolAcctNumber="",walletPoolAcctBranch="",walletNarration="",walletTxnType="",mpesaCallBack="",channel="";
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				channel                 = propMap.get("channel") == null ? "masterlink" : propMap.get("channel");
				walletNarration    		= propMap.get("walletNarration") == null ? "PAYMENT FROM BANK TO MOBILE" : propMap.get("walletNarration");
				walletTxnType    		= propMap.get("walletTxnType") == null ? "B2C TEST 3" : propMap.get("walletTxnType");
				walletPoolAcctNumber    = propMap.get("walletPoolAccount") == null ? "5037811001" : propMap.get("walletPoolAccount");
				walletPoolAcctBranch    = propMap.get("walletPoolAccountBranchCode") == null ? "018" : propMap.get("walletPoolAccountBranchCode");
				mpesaCallBack    		= propMap.get("mpesaCallBack") == null ? "018" : propMap.get("mpesaCallBack");
			}
			else
			{
				Logger.log(apiName+"Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(tfpin);      			//0
			reqValueList.add(channel);          	//1
			reqValueList.add(beneficiaryMsisdn); 	//2
			reqValueList.add(transactionAmount); 	//3
			reqValueList.add(customerMsisdn);    	//4
			reqValueList.add(customerName);      	//5
			reqValueList.add(walletPoolAcctNumber); //6
			reqValueList.add(walletPoolAcctBranch); //7
			reqValueList.add(recvCurrencyCode);     //8
			reqValueList.add(walletType);        	//9
			reqValueList.add(walletNarration);      //10
			reqValueList.add(walletTxnType);   		//11
			if("DTB_MPESA_B2c".equals(apiName)) 
			{
				reqValueList.add(mpesaCallBack);    //12
			}
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryB2cReqData = new ArrayList<String>(); 
			
			queryB2cReqData.add(groupId);             //0			
			queryB2cReqData.add(tfpin);	              //1
			queryB2cReqData.add(tfpin);         //2
			queryB2cReqData.add(walletType);          //3 
			queryB2cReqData.add(walletTxnType);     //4         
			queryB2cReqData.add(api.getReqMethod());  //5
			queryB2cReqData.add(api.getApiUrl());     //6
			queryB2cReqData.add(api.getRequestBody());//7
			queryB2cReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryMpesaAndAirtelB2c(queryB2cReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error inserting API request log", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+tfpin+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbMpesaAndAirtelB2c-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+" Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					
					responseCode	= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					 
					if (resultHM.containsKey("Status")) 
					{
						status     	= resultHM.get("Status") == null ? "" : resultHM.get("Status");
					}
					else if (resultHM.containsKey("status")) 
					{
					   status		= resultHM.get("status") == null ? "" : resultHM.get("status");
					}
					 
					if (resultHM.containsKey("externalRef")) 
					{
						externalRef 	=  resultHM.get("externalRef") == null ? "" : resultHM.get("externalRef") ;
					}
					else if (resultHM.containsKey("externalReference")) 
					{
					    externalRef 	=  resultHM.get("externalReference") == null ? "" : resultHM.get("externalReference") ;
					}
					
					if (resultHM.containsKey("cbsReference")) 
					{
						cbsReference 	=  resultHM.get("cbsReference") == null ? "" : resultHM.get("cbsReference") ;
					}
					
					if(status.equalsIgnoreCase("SUCCESS") || status.equalsIgnoreCase("Pending")) 
					{
						apiStatus= "S";
					    responseMessage	= resultHM.get("responseDescription") == null ? "" : resultHM.get("responseDescription");
						
						respResult.put("status", status);
						respResult.put("responseCode", responseCode);
						respResult.put("responseDescription", responseMessage);
						respResult.put("externalRef", externalRef);
						respResult.put("apiStatus", apiStatus);
						respResult.put("cbsReference", cbsReference);
					    
					} 
					else 
					{
						
					    if (resultHM.containsKey("errorDescription")) {
					    	errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
					    } else if (resultHM.containsKey("error_Description")) {
					    	errorDescription 	=  resultHM.get("error_Description") == null ? "" : resultHM.get("error_Description") ;
					    } else if (resultHM.containsKey("error Description")) {
					    	errorDescription 	=  resultHM.get("error Description") == null ? "" : resultHM.get("error Description") ;
					    }else if (resultHM.containsKey("Error Description")) {
					    	errorDescription 	=  resultHM.get("Error Description") == null ? "" : resultHM.get("Error Description") ;
					    }else if (resultHM.containsKey("Error_Desc")) {
					    	errorDescription 	=  resultHM.get("Error_Desc") == null ? "" : resultHM.get("Error_Desc") ;
					    }else if (resultHM.containsKey("responseDescription")) {
					    	errorDescription 	=  resultHM.get("responseDescription") == null ? "" : resultHM.get("responseDescription") ;
					    }
					    
						errorCode	=  resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode") ;
						
						//return Hashmap
						respResult.put("apiCallFlag",api.getIntgCallFlag());
						respResult.put("status", status);
						respResult.put("errorCode", errorCode);
						respResult.put("errorDescription", errorDescription);
						respResult.put("apiStatus", apiStatus);
						respResult.put("externalRef", externalRef);
						respResult.put("cbsReference", cbsReference);
					}
					
				}
				else
				{
					Logger.log("dtbMpesaAndAirtelB2c API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryB2cReqData = new ArrayList<String>();
					
					queryB2cReqData.add(groupId);		    //0
					queryB2cReqData.add(tfpin);   		    //1
					queryB2cReqData.add(""+insertResult);   //2
					queryB2cReqData.add(res);		        //3	
					queryB2cReqData.add(apiStatus);	        //4
					queryB2cReqData.add(errorDescription);	//5
					queryB2cReqData.add(externalRef);	    //6
					queryB2cReqData.add(errorCode);		    //7
					queryB2cReqData.add(status);            //8
					queryB2cReqData.add(responseMessage);   //9
					queryB2cReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryMpesaAndAirtelB2c(queryB2cReqData);
					}
					catch(Throwable t)
					{
						Logger.log(apiName+"- Error while calling updateDTBQueryMpesaAndAirtelB2c exrateData : " + queryB2cReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log(apiName+" Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log(apiName+" Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	//DTB_WORLDCHECK_AML
	public HashMap<String,String> dtbWorldCheckAML(ArrayList <String> exData)	
	{
		HashMap<String, String> respResult = new HashMap<String, String>();  
		String apiName			 = "DTB_WORLDCHECK_AML";
		String apiStatus 		 = "F";
		String groupId           = exData.get(0) == null ? "" : exData.get(0);
		String userId            = exData.get(1) == null ? "" : exData.get(1);
		String rgtn              = exData.get(2) == null ? "" : exData.get(2);
		String senderName        = exData.get(3) == null ? "" : exData.get(3);
		String senderCountry 	 = exData.get(4) == null ? "" : exData.get(4);
		String senderDob         = exData.get(5) == null ? "" : exData.get(5);
		String senderIdNumber    = exData.get(6) == null ? "" : exData.get(6);
		String type				 = exData.get(7) == null ? "INDIVIDUAL" : exData.get(7);
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String errorDescription="",responseCode="",responseStatus="",results="",caseSystemId="";
			String status="",senderNationality="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("dtbWorldCheckAML Api  properties not found   :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Apache-HttpClient/4.1.1 (java 1.5)");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("Accept-Encoding", "gzip,deflate");
			
			api.setReqPropertyMap(reqPropertyMap);
			
			//get ISO Code
			ArrayList countryInfo = new ArrayList();
			CountryController countryCntrl = new CountryController();
			
			try
			{
				countryInfo = countryCntrl.getCountryDetails(senderCountry,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "API_User.java", "UserEP", t, Logger.CRITICAL, groupId);
			}
			
			if(countryInfo != null && countryInfo.size() > 0)
			{
				String [] temp	= (String [])countryInfo.get(0);			 
				senderNationality	= (temp[2] == null) ? "" : temp[2];
			}
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(type);        	// 0
			reqValueList.add(senderName);       	// 5
			reqValueList.add(senderNationality);    // 8
			reqValueList.add(senderIdNumber);      	//11
			reqValueList.add(senderDob);      		//15
			
			api.setReqValueList(reqValueList);					
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration singleTransferReq data  
			ArrayList<String> worldCheckAMLReqData = new ArrayList<String>(); 
			
			worldCheckAMLReqData.add(groupId);                 		//0			
			worldCheckAMLReqData.add(rgtn);							//1
			worldCheckAMLReqData.add(api.getReqMethod());			//2
			worldCheckAMLReqData.add(api.getApiUrl());				//3
			worldCheckAMLReqData.add(api.getRequestBody());			//4
			worldCheckAMLReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  	//5
				
			int insertResult	= -1;
			try
			{
				insertResult = dtbCnt.insertDtbWorldCheckAML(worldCheckAMLReqData);
	
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDtbWorldCheckAML()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+rgtn+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					
					try 
					{
						//res =executeWorldCheck(groupId,api.getApiUrl(),api.getRequestBody(),authToken);
						res = api.executeApi();
						//worldCheckResponse= testObj.callWorldCheckTest(groupId,api.getApiUrl(),api.getRequestBody());
					} 
					catch (Exception t) {
						Logger.log(apiName+"4003 executeWorldCheck ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
					}
					
					Logger.log("executeApi :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
					//Logger.log("worldCheckResponse :" + worldCheckResponse, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbWorldCheckAML -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					try 
					{
						resultHM = trjsonp.readJSONRequestDataNative(reqData);	// parse json into hashmap
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
					}
					catch(Throwable t)
					{
						Logger.log("dtbWorldCheckAML Response- Error in reading Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					//IF SUCCESS			
					results=resultHM.get("results") == null ? "" : resultHM.get("results") ;
					caseSystemId=resultHM.get("caseId") == null ? "" : resultHM.get("caseId");
					apiStatus="S";
					respResult.put("results", results);
					respResult.put("caseId", caseSystemId);
					respResult.put("apistatus", apiStatus);
					
					//ELSE IF FAILURE		
					errorDescription= resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
					responseCode= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode") ;
					errorCode=responseCode;
					respResult.put("apistatus", apiStatus);				
					respResult.put("errorCode", errorCode);		
					respResult.put("errorDescription",errorDescription);		
				}
				else 
				{
					Logger.log("dtbWorldCheckAML Empty Response received : " + res , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
								
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	 
					worldCheckAMLReqData = new ArrayList<String>();
					
					worldCheckAMLReqData.add(groupId);				//0
					worldCheckAMLReqData.add(rgtn);   				//1
					worldCheckAMLReqData.add(""+insertResult); 		//2
					worldCheckAMLReqData.add(res);					//3
					worldCheckAMLReqData.add(apiStatus);			//4
					worldCheckAMLReqData.add(responseStatus);		//5
					worldCheckAMLReqData.add(caseSystemId);			//6
					worldCheckAMLReqData.add(errorCode);			//7
					worldCheckAMLReqData.add(errorDescription);		//8
					worldCheckAMLReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));   //9	
					
					try
					{
						updateResult = dtbCnt.updateDtbWorldCheckAML(worldCheckAMLReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDtbWorldCheckAML- Error while calling updateDtbPesaLinkSingleTransfer exrateData : " + worldCheckAMLReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult for updateDtbWorldCheckAML :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbWorldCheckAML Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbWorldCheckAML Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		return respResult;
	}
	
	//DTB_WORLDCHECK_AML_RECEIVER
	public HashMap<String,String> dtbWorldCheckAMLReceiver(ArrayList <String> exData)	
	{
		HashMap<String, String> respResult = new HashMap<String, String>();  
		String apiName			= "DTB_WORLDCHECK_AML_RECEIVER";
		String apiStatus 		= "F";
		String groupId          = exData.get(0) == null ? "" : exData.get(0);
		String userId           = exData.get(1) == null ? "" : exData.get(1);
		String rgtn             = exData.get(2) == null ? "" : exData.get(2);
		String receiverName     = exData.get(3) == null ? "" : exData.get(3);	
		String type     		= exData.get(4) == null ? "" : exData.get(4);	
		String res 				= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String errorDescription="",responseCode="",responseStatus="",results="",caseSystemId="";
			String status="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("dtbWorldCheckAML Api  properties not found   :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Apache-HttpClient/4.1.1 (java 1.5)");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("Accept-Encoding", "gzip,deflate");
			
			api.setReqPropertyMap(reqPropertyMap);

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(type);        			// 0
			reqValueList.add(receiverName);       	// 1
			
			api.setReqValueList(reqValueList);					
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration singleTransferReq data  
			ArrayList<String> worldCheckAMLReqData = new ArrayList<String>(); 
			
			worldCheckAMLReqData.add(groupId);                 		//0			
			worldCheckAMLReqData.add(rgtn);							//1
			worldCheckAMLReqData.add(api.getReqMethod());			//2
			worldCheckAMLReqData.add(api.getApiUrl());				//3
			worldCheckAMLReqData.add(api.getRequestBody());			//4
			worldCheckAMLReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  	//5
				
			int insertResult	= -1;
			try
			{
				insertResult = dtbCnt.insertDtbWorldCheckAML(worldCheckAMLReqData);
	
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDtbWorldCheckAML()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+rgtn+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					try 
					{
						//res =executeWorldCheck(groupId,api.getApiUrl(),api.getRequestBody(),authToken);
						res = api.executeApi();
						//worldCheckResponse= testObj.callWorldCheckTest(groupId,api.getApiUrl(),api.getRequestBody());
					} 
					catch (Exception t) {
						Logger.log(apiName+"4003 executeWorldCheck ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
					}
					
					Logger.log("executeApi :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
					//Logger.log("worldCheckResponse :" + worldCheckResponse, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbWorldCheckAML -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
					}
					catch(Throwable t)
					{
						Logger.log("dtbWorldCheckAML Response- Error in reading Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					//IF SUCCESS			
					results=resultHM.get("results") == null ? "" : resultHM.get("results") ;
					caseSystemId=resultHM.get("caseSystemId") == null ? "" : resultHM.get("caseSystemId");
					apiStatus="S";
					respResult.put("results", results);
					respResult.put("caseId", caseSystemId);
					respResult.put("apistatus", apiStatus);
					
					//ELSE IF FAILURE		
					errorDescription= resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
					responseCode= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode") ;
					errorCode=responseCode;
					respResult.put("apistatus", apiStatus);				
					respResult.put("errorCode", errorCode);		
					respResult.put("errorDescription",errorDescription);		
				}
				else 
				{
					Logger.log("dtbWorldCheckAML Empty Response received : " + res , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
								
				int updateResult = -1;
				
				if(null != res && !"".equals(res))
				{	 
					worldCheckAMLReqData = new ArrayList<String>();
					
					worldCheckAMLReqData.add(groupId);				//0
					worldCheckAMLReqData.add(rgtn);   				//1
					worldCheckAMLReqData.add(""+insertResult); 		//2
					worldCheckAMLReqData.add(res);					//3
					worldCheckAMLReqData.add(apiStatus);			//4
					worldCheckAMLReqData.add(responseStatus);		//5
					worldCheckAMLReqData.add(caseSystemId);			//6
					worldCheckAMLReqData.add(errorCode);			//7
					worldCheckAMLReqData.add(errorDescription);		//8
					worldCheckAMLReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));   //9	
					
					try
					{
						updateResult = dtbCnt.updateDtbWorldCheckAML(worldCheckAMLReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDtbWorldCheckAML- Error while calling updateDtbPesaLinkSingleTransfer exrateData : " + worldCheckAMLReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult for updateDtbWorldCheckAML :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbWorldCheckAML Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbWorldCheckAML Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		return respResult;
	}

	//dtbWorldCheckRetriveRecord
	public HashMap<String, String> dtbWorldCheckRetriveRecord(ArrayList<String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();
		
		String apiName 		= "DTB_WORLDCHECK_RETRIVE_RECORD";
		String apiStatus 	= "F";
		String groupId 		= exData.get(0) == null ? "" : exData.get(0);//groupId
		String userId 		= exData.get(1) == null ? "" : exData.get(1);//userId
		String rgtn 		= exData.get(2) == null ? "" : exData.get(2);//rgtn
		String referenceId 	= exData.get(3) == null ? "" : exData.get(3);//refId
		
		String res = "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("GET");
		
			api.setPostQueryParamFlag(true);
		
			HashMap<String, String> propMap = new HashMap<String, String>();
		
			String readTimeOut = "", connectionTimeOut = "", authToken = "", errorCode = "";
			String responseId  = "", timestamp = "", errorDescription = "", responseCode = "",id = "", order = "",status = "";
			String city="",addresses="",actions="",active="",country="",code="",name="",postCode="",region="",street="",category="",associates="";
		
			try 
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
		
			if (null != propMap && propMap.size() > 0) 
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} 
			else 
			{
				Logger.log("dtbWorldCheckRetriveRecord Api  properties not found  for userId  :", "DTBIntegration.java",apiName, null, Logger.DEBUG, groupId);
			}
		
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			// generate Auth Token
			try 
			{
				authToken = generateAuthToken(groupId, propMap);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + "4003 Error getting authToken ()  ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
				
			Logger.log("authorizationToken :" + authToken, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		
			// RequestProperty means header contains
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer " + authToken);
		
			api.setReqPropertyMap(reqPropertyMap);
				
			// RequestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(referenceId); // 0

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "DTBIntegration.java", apiName, null,Logger.CONF, groupId);

			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "DTBIntegration.java", apiName,null, Logger.CONF, groupId);
				
			// insert integration Experian data
			ArrayList<String> worldCheckRetriveRecordReqData = new ArrayList<String>();
		
			worldCheckRetriveRecordReqData.add(groupId);// 0
			worldCheckRetriveRecordReqData.add(userId); // 1
			worldCheckRetriveRecordReqData.add(rgtn);// 2
			worldCheckRetriveRecordReqData.add(referenceId);// 3
			worldCheckRetriveRecordReqData.add(api.getReqMethod());// 4
			worldCheckRetriveRecordReqData.add(api.getApiUrl());// 5
			worldCheckRetriveRecordReqData.add(api.getRequestBody());// 6
			worldCheckRetriveRecordReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 7
		
			int insertResult = -1;
		
			try 
			{
				insertResult = dtbCnt.insertDTBQueryWorldCheckRetriveRecord(worldCheckRetriveRecordReqData);
			} 
			catch (Throwable t) 
			{
				Logger.log(apiName + "Error in calling insertDTBQueryWorldCheckRetriveRecord()", "DTBIntegration.java", apiName, t,Logger.CRITICAL, groupId);
			}
		
			Logger.log(apiName + "-" + userId + ",insertResult:" + insertResult, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
		
			if (insertResult > 0) 
			{
				if ("N".equals(api.getStopFlag())) 
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
				} 
				else 
				{
					Logger.log("dtbWorldCheckRetriveRecord   stopped : " + api.toString(), "DTBIntegration.java", apiName,null, Logger.INFO, groupId);
				}
	
				if (null != res && !"".equals(res)) 
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
		
					reqData.add(res);
		
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData); // parse json into hashmap
							
						Logger.log("Parsed Response : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
							
						active = resultHM.get("active")  ==  null ? "" : resultHM.get("active");
						responseCode = resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
						category = resultHM.get("category")  ==  null ? "" : resultHM.get("category");
							
						if (active.equalsIgnoreCase("true")) 
						{
							apiStatus = "S";
							respResult.put("apiCallFlag", api.getIntgCallFlag());
							respResult.put("category", category);
							respResult.put("res", res);
						} 
						else 
						{
							errorCode = responseCode;
							errorDescription = resultHM.get("Error Description") == null ? "": resultHM.get("Error Description");
							respResult.put("apiCallFlag", api.getIntgCallFlag());
							respResult.put("responseCode", errorCode);
							respResult.put("errorDescription", errorDescription);
						}
					} 
					catch (Throwable t) 
					{
							Logger.log("dtbWorldCheckRetriveRecord Response- Error in read Error Response", "DTBIntegration.java",apiName, t, Logger.CRITICAL, groupId);
					}
		
					Logger.log("dtbWorldCheckRetriveRecord parsedResponse : " + resultHM, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
				}
					
				respResult.put("apiStatus", apiStatus);
		
				int updateResult = -1;
		
				if (null != res && !"".equals(res)) 
				{
					worldCheckRetriveRecordReqData = new ArrayList<String>();
		
					worldCheckRetriveRecordReqData.add(groupId); // 0
					worldCheckRetriveRecordReqData.add(userId); // 1
					worldCheckRetriveRecordReqData.add("" + insertResult); // 2
					worldCheckRetriveRecordReqData.add(res); // 3
					worldCheckRetriveRecordReqData.add(apiStatus); // 4
					worldCheckRetriveRecordReqData.add(active); // 5	
					worldCheckRetriveRecordReqData.add(errorDescription); // 6
					worldCheckRetriveRecordReqData.add(errorCode); // 7
					worldCheckRetriveRecordReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 8
		
					try 
					{
						updateResult = dtbCnt.updateDTBQueryWorldCheckRetriveRecord(worldCheckRetriveRecordReqData);
					} 
					catch (Throwable t) 
					{
						Logger.log("updateDTBQueryWorldCheckRetriveRecord - Error while calling updateDTBQueryWorldCheckRetriveRecord  exrateData : "+ worldCheckRetriveRecordReqData,"DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
					
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
			}
		} 
		else 
		{
			Logger.log("updateDTBQueryWorldCheckRetriveRecord Integration is stopped due to issues " + api.toString(),"DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		}
		
		Logger.log("updateDTBQueryWorldCheckRetriveRecord Integration final Response : " + respResult, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);
		
		return respResult;
	}
	
	
	//dtbRtgsQueryFTContract
	
	public HashMap<String,String> dtbRtgsQueryFTContract(ArrayList <String> exData)
	{
	
        HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "DTB_RTGS_FT_CONTRACT";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String tfPin				= exData.get(1) == null ? "" : exData.get(1);
		String refNo		    	= exData.get(2) == null ? "" : exData.get(2); //refno
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String responseId = "", timestamp = "",errorDescription="", response = "",responseCode="";
			String status="",externalRef="",contractDetails="",contRefNo="";
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("dtbRtgsQueryFTContract  Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty means header contains
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(refNo);	//0
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
            ArrayList<String> queryRtsContractReqData = new ArrayList<String>(); 
			
			queryRtsContractReqData.add(groupId);//0			
			queryRtsContractReqData.add(tfPin);	//1
			queryRtsContractReqData.add(refNo); //2
			queryRtsContractReqData.add(api.getReqMethod());//3
			queryRtsContractReqData.add(api.getApiUrl());//4
			queryRtsContractReqData.add(api.getRequestBody());//5
			queryRtsContractReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBRtgsQueryFtContract(queryRtsContractReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBRtgsQueryFtContract()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+tfPin+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbRtgsQueryFTContract-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
						
						status 			=  resultHM.get("Status") == null ? "" : resultHM.get("Status") ;
						responseCode 	=  resultHM.get("Response_Code") == null ? "" : resultHM.get("Response_Code") ;
						externalRef 	=  resultHM.get("External_Reference") == null ? "" : resultHM.get("External_Reference") ;
						contractDetails =  resultHM.get("Contract-Details-Full") == null ? "" : resultHM.get("Contract-Details-Full") ;
						
						Logger.log("Parsed Response :" +responseCode , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						if (null != contractDetails && !"".equalsIgnoreCase(contractDetails) && "SUCCESS".equalsIgnoreCase(status))
						{
							
							apiStatus= "S";
							errorCode=responseCode;
							reqData = new ArrayList<String>();
							HashMap<String,String> rtgsContractDtlsMap = new HashMap<>();	
							reqData.add(contractDetails);
										
							try
							{
								rtgsContractDtlsMap = trjsonp.readJSONRequestData(reqData);	
							}
							catch(Throwable t)
							{	
								Logger.log( "Error in readJSONRequestData ", "DTBIntegration.java",apiName, t, Logger.CRITICAL,groupId);
							}
										
							if (null != rtgsContractDtlsMap && rtgsContractDtlsMap.size()>0) 
							{
								contRefNo =  rtgsContractDtlsMap.get("CONTREFNO") == null ? "" : rtgsContractDtlsMap.get("CONTREFNO") ;
								respResult.put("contRefNo", contRefNo);
								Logger.log("Parsed Response  : "+contRefNo, "DTBIntegration.java",apiName, null, Logger.INFO,groupId);	
							}
							respResult.put("status", status);
							respResult.put("responseCode", errorCode);
							respResult.put("externalRef", externalRef);
							respResult.put("apiStatus", apiStatus);
						}
						else 
						{
							//failed status
							errorDescription 	= resultHM.get("Error_Description") == null ? "" : resultHM.get("Error_Description") ;
							errorCode 			= resultHM.get("Response_Code") == null ? "" : resultHM.get("Response_Code") ;
							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
							respResult.put("externalRef", externalRef);
							respResult.put("status", status);
							respResult.put("apiStatus", apiStatus);
						}
					}
					catch(Throwable t)
					{
						Logger.log("dtbRtgsQueryFTContract Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("dtbRtgsQueryFTContract parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
			}
				
			int updateResult = -1;
			
			if(null != res && !"".equals(res))
			{	 
				queryRtsContractReqData = new ArrayList<String>();
				
				queryRtsContractReqData.add(groupId);			//0
				queryRtsContractReqData.add(tfPin);   		//1
				queryRtsContractReqData.add(""+insertResult);  //2
				queryRtsContractReqData.add(res);				//3
				queryRtsContractReqData.add(apiStatus);		//4
				queryRtsContractReqData.add(externalRef);	//5
				queryRtsContractReqData.add(errorDescription);	//6
				queryRtsContractReqData.add(errorCode);		//7
				queryRtsContractReqData.add(status);		//8
				queryRtsContractReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
				
				try
				{
					updateResult = dtbCnt.updateDTBRtgsQueryFtContract(queryRtsContractReqData);
				}
				catch(Throwable t)
				{
					Logger.log("updateDTBRtgsQueryFtContract- Error while calling updateDTBRtgsQueryFtContract exrateData : " + queryRtsContractReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}
		else 
		{
			Logger.log("updateDTBRtgsQueryFtContract Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
	    }	
	
	    Logger.log("updateDTBRtgsQueryFtContract Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
	    
	    return respResult;
   }
	
	//dtbSendRtgsRequest
	public HashMap<String,String> dtbSendRtgsRequest(ArrayList <String> exData)
	{
        HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName         = "DTB_SEND_RTGS_REQUEST";
		String apiStatus       = "F";
		String groupId         = exData.get(0) == null ? "" : exData.get(0);
		String userId          = exData.get(1) == null ? "" : exData.get(1);
		String tfPin           = exData.get(2) == null ? "" : exData.get(2);
		String creditCurrency  = exData.get(3) == null ? "" : exData.get(3);
		String debitAmount     = exData.get(4) == null ? "" : exData.get(4);
		String ultBen2         = exData.get(5) == null ? "" : exData.get(5);//recvName
		String ultBen1         = exData.get(6) == null ? "" : exData.get(6);//recvAcctNo
		String byOrderOf2      = exData.get(7) == null ? "" : exData.get(7); //sender name
		String byOrderOf3      = exData.get(8) == null ? "" : exData.get(8); // sender address
		String ultiBen6        = exData.get(9) == null ? "" : exData.get(9);//sendCountry
		String purposeCode     = exData.get(10) == null ? "" : exData.get(10); //code
		String rtgsPurposeDesc = exData.get(11) == null ? "" : exData.get(11); // purposeDesc
		String ultBen3         = exData.get(11) == null ? "" : exData.get(11); //remark - purpose Desc
		String byOrderOf4      = "";
		
	
		String paymentDet1="",paymentDetail="";
		
		if (rtgsPurposeDesc.length()>35)
		{
			paymentDet1     = rtgsPurposeDesc.substring(0,34);
			paymentDetail   = rtgsPurposeDesc.substring(35,rtgsPurposeDesc.length());
		}
		else
		{
			paymentDet1     = rtgsPurposeDesc;
			paymentDetail   = "";
		}
		
	
		String debitBranch="",debitAcc="",receiver= "",byOrderOf1="",debitCurrency="";
		String res = "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="",source="";
			String responseId = "", timestamp = "",errorDescription="", response = "",responseCode="",responseMessage="";
			String status="",fldNam="",ultBen6="";
			String narration="",tag="",swiftRef="";
			String chequeNumber="",fldVal="",cbsRef="",chrgBearer="",productCode="";
			String intermediary2="", intermediary1="", ordInst1="", ordCust1="" ,drCrInd="",tagCcy="",accBrn="",acc="",accCcy="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				source                  = propMap.get("rtgsSource") == null ? "XMLFIORTGS" : propMap.get("rtgsSource");
				narration               = propMap.get("rtgsNarration") == null ? "Test" : propMap.get("rtgsNarration");
				fldNam                  = propMap.get("fldNam") == null ? "ACUMEN_CODE" : propMap.get("fldNam");
				fldVal                  = propMap.get("fldVal") == null ? "NONE" : propMap.get("fldVal");
				chequeNumber            = propMap.get("chequeNumber") == null ? "" : propMap.get("chequeNumber");
				chrgBearer              = propMap.get("chrgBearer") == null ? "U" : propMap.get("chrgBearer");
				productCode             = propMap.get("rtgsProductCode") == null ? "RTG1" : propMap.get("rtgsProductCode");
				debitBranch             = propMap.get("rtgsDebitBranch") == null ? "001" : propMap.get("rtgsDebitBranch");
				debitAcc             	= propMap.get("rtgsDebitAccount") == null ? "5113889006" : propMap.get("rtgsDebitAccount");
				receiver             	= propMap.get("rtgsReceiver") == null ? "DTKEKENA" : propMap.get("rtgsReceiver");
				debitCurrency           = propMap.get("rtgsDebitCurrency") == null ? "KES" : propMap.get("rtgsDebitCurrency");
				byOrderOf1              = propMap.get("byOrderOf1") == null ? "5113889006" : propMap.get("byOrderOf1");
				byOrderOf4              = propMap.get("byOrderOf4") == null ? "MOMBASA" : propMap.get("byOrderOf4");
				
			}
			else
			{
				Logger.log("dtbSendRtgsRequest  Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty means header contains
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(source);
			reqValueList.add(debitCurrency);
			reqValueList.add(creditCurrency);
			reqValueList.add(debitAmount);
			reqValueList.add(debitBranch);
			reqValueList.add(debitAcc);
			reqValueList.add(chrgBearer);
			reqValueList.add(tfPin);
			reqValueList.add(receiver);
			reqValueList.add(byOrderOf1);
			reqValueList.add(byOrderOf2);
			reqValueList.add(byOrderOf3);
			reqValueList.add(byOrderOf4);
			reqValueList.add(ultBen1);
			reqValueList.add(ultBen2);
			reqValueList.add(ultBen3);
			reqValueList.add(ultiBen6);	
			reqValueList.add(productCode);
			reqValueList.add(purposeCode);
			reqValueList.add(paymentDet1);
			reqValueList.add(paymentDetail);
			reqValueList.add(chequeNumber);
			reqValueList.add(narration);
			reqValueList.add(fldNam);
			reqValueList.add(fldVal);

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
            ArrayList<String> querySendRtsReqData = new ArrayList<String>(); 
			
            querySendRtsReqData.add(groupId);       //0			
            querySendRtsReqData.add(tfPin);	        //1
            querySendRtsReqData.add(ultBen1);      //2
            querySendRtsReqData.add(debitBranch);   //3
            querySendRtsReqData.add(debitAmount);   //4
            querySendRtsReqData.add(debitCurrency); //5
            querySendRtsReqData.add(creditCurrency); //6
            querySendRtsReqData.add(tfPin);          //7
            querySendRtsReqData.add(api.getReqMethod());//8
            querySendRtsReqData.add(api.getApiUrl());//9
            querySendRtsReqData.add(api.getRequestBody());//10
            querySendRtsReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //11
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBSendRtgsRequest(querySendRtsReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBSendRtgsRequest()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+tfPin+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbSendRtgsRequest-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
						response    	=  resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
						status          =  resultHM.get("status")       == null ? "" : resultHM.get("status");
						
						Logger.log("Parsed Response :" +response , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						if (status.equalsIgnoreCase("SUCCESS"))
						{
							apiStatus= "S";
						    
						    cbsRef          = resultHM.get("cbsRef")      == null ? "" : resultHM.get("cbsRef");
							swiftRef	    = resultHM.get("swiftRef")     == null ? "" : resultHM.get("swiftRef");    
							
							respResult.put("status", status);
							respResult.put("responseCode", response);
							respResult.put("cbsRef", cbsRef);
							respResult.put("swiftRef", swiftRef);
							respResult.put("apiStatus", apiStatus);
						   
						} 
						else
						{
						    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
							errorCode			=  response;
							
						//return Hashmap
						respResult.put("apiCallFlag",api.getIntgCallFlag());
						respResult.put("status", status);
						respResult.put("errorCode", errorCode);
						respResult.put("errorDescription", errorDescription);
						respResult.put("apiStatus", apiStatus);
						}
						
					}
					
					catch(Throwable t)
					{
						Logger.log("dtbSendRtgsRequest Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("dtbSendRtgsRequest parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
			}
				
			int updateResult = -1;
				
			if(null != res && !"".equals(res))
			{	 
				querySendRtsReqData = new ArrayList<String>();
					
				querySendRtsReqData.add(groupId);			//0
				querySendRtsReqData.add(tfPin);   		    //1
				querySendRtsReqData.add(""+insertResult);   //2
				querySendRtsReqData.add(res);				//3
				querySendRtsReqData.add(apiStatus);		    //4
				querySendRtsReqData.add(cbsRef);	        //5
				querySendRtsReqData.add(errorDescription);	//6
				querySendRtsReqData.add(errorCode);		    //7
				querySendRtsReqData.add(status);		     //8
				querySendRtsReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//9
					
				try
				{
					updateResult = dtbCnt.updateDTBSendRtgsRequest(querySendRtsReqData);
				}
				catch(Throwable t)
				{
					Logger.log("updateDTBSendRtgsRequest- Error while calling updateDTBSendRtgsRequest exrateData : " + querySendRtsReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
				}
			}
			Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}
		else 
		{
			Logger.log("updateDTBSendRtgsRequest Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
	
	    Logger.log("updateDTBSendRtgsRequest Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
	
	return respResult;
	
   }
	
	public String executeWorldCheck(String groupId,String apiUrl,String jsonBody , String authToken ) throws Exception
	{
		URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        // Disable SSL certificate validation (for testing only!)
        if (conn instanceof HttpsURLConnection) 
        {
            trustAllHosts((HttpsURLConnection) conn);
        } 

        // Set headers
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept-Encoding", "gzip,deflate");
        conn.setRequestProperty("Authorization", "Bearer "+authToken);
        conn.setRequestProperty("User-Agent", "Apache-HttpClient/4.1.1 (java 1.5)");
        conn.setDoOutput(true);

        // Send request
        try (OutputStream os = conn.getOutputStream()) 
        {
            byte[] input = jsonBody.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        // Handle response
        int statusCode = conn.getResponseCode();
        InputStream is = statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream();

        String encoding = conn.getContentEncoding();
        if ("gzip".equalsIgnoreCase(encoding)) {
            is = new GZIPInputStream(is);
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(is, "utf-8"));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            response.append(line.trim());
        }
		Logger.log( "statusCode:"+ statusCode, "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, groupId);
		
		Logger.log( "response.toString():"+ response.toString(), "DTBIntegration.java", "DTB_INTEGRATIONS", null, Logger.INFO, groupId);
		
		return response.toString();
		
	}
	
	private static void trustAllHosts(HttpsURLConnection httpsConn) throws Exception {
        javax.net.ssl.TrustManager[] trustAllCerts = new javax.net.ssl.TrustManager[]{
            new javax.net.ssl.X509TrustManager() {
                public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
                public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
                public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {}
            }
        };
        //next four need to uncomment in tomcat only
        /*
        javax.net.ssl.SSLContext sc = javax.net.ssl.SSLContext.getInstance("TLS");
        sc.init(null, trustAllCerts, new java.security.SecureRandom());
        httpsConn.setSSLSocketFactory(sc.getSocketFactory());
        httpsConn.setHostnameVerifier((hostname, session) -> true);
        */
    }
	
	public HashMap<String, String> dtbIFTChargeIntegrationReceiveFlow(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName             = "Create_TransactionWC";
		String status              = "F";
		String groupId             = exData.get(0)  == null ? "" : exData.get(0);
		String userId              = exData.get(1)  == null ? "" : exData.get(1);
		String externalReference   = exData.get(2)  == null ? "" : exData.get(2);
		String transactionDate     = exData.get(3) == null ? "" : exData.get(3);
		String creditAccount        = exData.get(4) == null ? "" : exData.get(4);
		String creditAmount         = exData.get(5)  == null ? "" : exData.get(5);
		String creditBranch         = exData.get(6)  == null ? "" : exData.get(6);
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="";
			String externalRef="", cbsRef="",responseCode="",errorDescription="",errorCode="",paymentStatus="";
			String debitCurrency="",creditCurrency="",source ="";
			String productCode="",chequeNo="",charges="",dtbUserId="";
			String debitAccount="",debitBranch="";
			String narration=externalReference;
			String valueDate=transactionDate;
			int decimalPlaces = 0;
			int roundUpOption= 0;
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				authToken			= propMap.get("authToken") == null ? "" : propMap.get("authToken");
				debitCurrency		= propMap.get("debitCurrency") == null ? "KES" : propMap.get("debitCurrency");
				creditCurrency		= propMap.get("creditCurrency") == null ? "KES" : propMap.get("creditCurrency");
				debitBranch			= propMap.get("iftDebitBranchRecv") == null ? "018" : propMap.get("iftDebitBranchRecv");
				source				= propMap.get("source") == null ? "XMLFIOESB" : propMap.get("source");
				debitAccount		= propMap.get("iftDebitAccountRecv") == null ? "5037811001" : propMap.get("iftDebitAccountRecv");
				productCode			= propMap.get("productCode") == null ? "DBBC" : propMap.get("productCode");
				dtbUserId			= propMap.get("dtbUserId") == null ? "XMLFIOESBUSR" : propMap.get("dtbUserId");
				chequeNo			= propMap.get("chequeNo") == null ? "" : propMap.get("chequeNo");
				charges				= propMap.get("charges") == null ? "" : propMap.get("charges");
				decimalPlaces 		= propMap.get("NoOfDecimal") == null ? 2 : Integer.parseInt(propMap.get("NoOfDecimal"));
				roundUpOption 		= propMap.get("RoundUpOption") == null ? 4 : Integer.parseInt(propMap.get("RoundUpOption"));
			}
			else
			{
				Logger.log("CreateTransactionWC   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			
			RoundingMode roundingMode 		= RoundingMode.valueOf(roundUpOption);
			BigDecimal creditAmountBD 		= new BigDecimal(creditAmount).setScale(decimalPlaces,roundingMode);
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(externalReference);      // 0
			reqValueList.add(debitCurrency);          // 1
			reqValueList.add(creditCurrency);         // 2
			reqValueList.add(""+creditAmountBD);      // 3
			reqValueList.add(debitBranch);            // 4
			reqValueList.add(creditBranch);           // 5
			reqValueList.add(valueDate);              // 6
			reqValueList.add(source);                 // 7
			reqValueList.add(dtbUserId);              // 8
			reqValueList.add(transactionDate);        // 9
			reqValueList.add(narration);              // 10
			reqValueList.add(debitAccount);           // 11
			reqValueList.add(creditAccount);          // 12
			reqValueList.add(productCode);            // 13
			reqValueList.add(chequeNo);               // 14
			reqValueList.add(charges);                // 15

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data   
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(debitCurrency);//2
			exrateData.add(creditCurrency);//3
			exrateData.add(creditAmount);//4
			exrateData.add(debitBranch);//5
		    exrateData.add(creditBranch);//6
			exrateData.add(api.getRequestBody());//7
			exrateData.add(status);	//8
			exrateData.add(externalReference);	//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
			exrateData.add(api.getReqMethod());//11
			exrateData.add(api.getApiUrl());//12
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertIFTCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertCreateTransaction()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("CreateTransactionWC-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					responseCode	= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					paymentStatus	= resultHM.get("status") == null ? "" : resultHM.get("status");
					if ("200".equals(responseCode)) 
					{
					    status = "S";
					    externalRef 	= resultHM.get("externalRef") == null ? "" : resultHM.get("externalRef");
						cbsRef	        = resultHM.get("cbsRef") == null ? "" : resultHM.get("cbsRef");
					} 
					else 
					{
					    status = "F";
					    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						errorCode			=  responseCode;
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("externalRef", externalRef);
					respResult.put("cbsRef", cbsRef);
					respResult.put("errorCode", errorCode);
					respResult.put("responseCode", responseCode);
					respResult.put("errorDescription", errorDescription);
					respResult.put("status", paymentStatus);
				}
				else
				{
					Logger.log("CreateTransactionWC API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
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
					exrateData.add(cbsRef);				//5 
					exrateData.add(errorDescription);	//6
					exrateData.add(errorCode);			//7 
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //8
					
					try
					{
						updateResult = dtbCnt.updateIFTCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatecreateTransactionWC- Error while calling updateCreateTransaction exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("CreateTransactionWC Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("CreateTransactionWC Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	
	//dtbIFTChargeIntegrationSendFlow
	public HashMap<String, String> dtbIFTChargeIntegrationSendFlow(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName             = "IFT_CHARGE_SEND_FLOW";
		String status              = "F";
		String groupId             = exData.get(0)  == null ? "" : exData.get(0);
		String userId              = exData.get(1)  == null ? "" : exData.get(1);
		String externalReference   = exData.get(2)  == null ? "" : exData.get(2);
		String transactionDate     = exData.get(3) == null ? "" : exData.get(3);
		String debitAccount        = exData.get(4) == null ? "" : exData.get(4);
		String debitAmount         = exData.get(5)  == null ? "" : exData.get(5);
		String debitBranch         = exData.get(6)  == null ? "" : exData.get(6);
		String txnChargeAmount     = exData.get(7)  == null ? "" : exData.get(7);
		String txnTaxAmount        = exData.get(8)  == null ? "" : exData.get(8);
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="";
			String externalRef="", cbsRef="",responseCode="",errorDescription="",errorCode="",paymentStatus="";
			String debitCurrency="",creditCurrency="",creditBranch="",source ="",feeTxnCode="",feeTaxTxnCode="";
			String creditAccount="",productCode="",chequeNo="",charges="",dtbUserId="";
			int decimalPlaces = 0;
			int roundUpOption= 0;
			
			String narration=externalReference;
			String valueDate=transactionDate;
			LocalDateTime dateTime = LocalDateTime.now();
		    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		    valueDate = dateTime.format(outputFormatter);
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				authToken			= propMap.get("authToken") == null ? "" : propMap.get("authToken");
				debitCurrency		= propMap.get("debitCurrency") == null ? "KES" : propMap.get("debitCurrency");
				creditCurrency		= propMap.get("creditCurrency") == null ? "KES" : propMap.get("creditCurrency");
				creditBranch		= propMap.get("iftCreditBranch") == null ? "018" : propMap.get("iftCreditBranch");
				source				= propMap.get("source") == null ? "XMLMASTERLINK" : propMap.get("source");
				creditAccount		= propMap.get("iftCreditAccount") == null ? "5037811001" : propMap.get("iftCreditAccount");
				productCode			= propMap.get("productCode") == null ? "DBBC" : propMap.get("productCode");
				dtbUserId			= propMap.get("dtbUserId") == null ? "XMLMLINKUSR" : propMap.get("dtbUserId");
				chequeNo			= propMap.get("chequeNo") == null ? "" : propMap.get("chequeNo");
				charges				= propMap.get("charges") == null ? "" : propMap.get("charges");
				feeTxnCode			= propMap.get("IFT_FEE_TXN_CODE") == null ? "" : propMap.get("IFT_FEE_TXN_CODE");
				feeTaxTxnCode		= propMap.get("IFT_FEE_TAX_TXN_CODE") == null ? "" : propMap.get("IFT_FEE_TAX_TXN_CODE");
				decimalPlaces 		= propMap.get("NoOfDecimal") == null ? 2 : Integer.parseInt(propMap.get("NoOfDecimal"));
				roundUpOption 		= propMap.get("RoundUpOption") == null ? 4 : Integer.parseInt(propMap.get("RoundUpOption"));
			}
			else
			{
				Logger.log("dtbIFTChargeIntegrationSendFlow   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			RoundingMode roundingMode 		= RoundingMode.valueOf(roundUpOption);
			BigDecimal debitAmountBD 		= new BigDecimal(debitAmount).setScale(decimalPlaces,roundingMode);
			BigDecimal txnTaxAmountBD 		= new BigDecimal(txnTaxAmount).setScale(decimalPlaces, roundingMode);
			BigDecimal txnChargeAmountBD 	= new BigDecimal(txnChargeAmount).setScale(decimalPlaces, roundingMode);
			
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(externalReference);      // 0
			reqValueList.add(debitCurrency);          // 1
			reqValueList.add(creditCurrency);         // 2
			reqValueList.add(""+debitAmountBD);            // 3
			reqValueList.add(debitBranch);            // 4
			reqValueList.add(creditBranch);           // 5
			reqValueList.add(valueDate);              // 6
			reqValueList.add(source);                 // 7
			reqValueList.add(dtbUserId);              // 8
			reqValueList.add(transactionDate);        // 9
			reqValueList.add(narration);              // 10
			reqValueList.add(debitAccount);           // 11
			reqValueList.add(creditAccount);          // 12
			reqValueList.add(productCode);            // 13
			reqValueList.add(chequeNo);               // 14
			reqValueList.add(feeTxnCode);             // 15
			reqValueList.add(""+txnChargeAmountBD);        // 16
			reqValueList.add(feeTaxTxnCode);          // 17
			reqValueList.add(""+txnTaxAmountBD);           // 18
			
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data   
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(debitCurrency);//2
			exrateData.add(creditCurrency);//3
			exrateData.add(debitAmount);//4
			exrateData.add(debitBranch);//5
		    exrateData.add(creditBranch);//6
			exrateData.add(api.getRequestBody());//7
			exrateData.add(status);	//8
			exrateData.add(externalReference);	//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
			exrateData.add(api.getReqMethod());//11
			exrateData.add(api.getApiUrl());//12
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertIFTCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertCreateTransaction()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbIFTChargeIntegrationSendFlow-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					responseCode	= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					paymentStatus	= resultHM.get("status") == null ? "" : resultHM.get("status");
					if ("200".equals(responseCode)) 
					{
					    status = "S";
					    externalRef 	= resultHM.get("externalRef") == null ? "" : resultHM.get("externalRef");
						cbsRef	        = resultHM.get("cbsRef") == null ? "" : resultHM.get("cbsRef");
					} 
					else 
					{
					    status = "F";
					    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						errorCode			=  responseCode;
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("externalRef", externalRef);
					respResult.put("cbsRef", cbsRef);
					respResult.put("errorCode", errorCode);
					respResult.put("responseCode", responseCode);
					respResult.put("errorDescription", errorDescription);
				}
				else
				{
					Logger.log("dtbIFTChargeIntegrationSendFlow API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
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
					exrateData.add(cbsRef);				//5 
					exrateData.add(errorDescription);	//6
					exrateData.add(errorCode);			//7 
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = dtbCnt.updateIFTCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatecreateTransactionWC- Error while calling updateCreateTransaction exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbIFTChargeIntegrationSendFlow Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbIFTChargeIntegrationSendFlow Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	//dtbUgandaBalanceInquiry
	
	public HashMap<String,String> dtbUGBalanceInquiry(ArrayList <String> exData)
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "DTBU_BALANCE_INQUIRY";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String sendAcctId		    = exData.get(2) == null ? "" : exData.get(2); //sendAcctId
		String accNumber	    	= exData.get(3) == null ? "" : exData.get(3); //accno
		String accBranch	    	= exData.get(4) == null ? "" : exData.get(4); //accbrn
		
		String res 					= "", status="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			
			String responseId = "", timestamp = "",errorDescription="", response = "",responseCode="", message = "",id="",order="";
			String Status="",balenceDetails="";
			String availableBalence="";
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("DTBU_BALANCE_INQUIRY   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(sendAcctId);//0
			reqValueList.add(accNumber); //1
			reqValueList.add(accBranch); //2
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryBalanceInquiryReqData = new ArrayList<String>(); 
			
			queryBalanceInquiryReqData.add(groupId);//0			
			queryBalanceInquiryReqData.add(userId);	//1
			queryBalanceInquiryReqData.add(sendAcctId);//2
			queryBalanceInquiryReqData.add(api.getReqMethod());//3
			queryBalanceInquiryReqData.add(api.getApiUrl());//4
			queryBalanceInquiryReqData.add(api.getRequestBody());//5
			queryBalanceInquiryReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryBalanceInquiry(queryBalanceInquiryReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBQueryBalanceInquiry()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbUGBalanceInquiry-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
					    response	= resultHM.get("Response") == null ? "" : resultHM.get("Response") ;
						
						Logger.log("Parsed Response :" +response , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
						
						String custpersonal="";
						
						if (null!=response && !"".equalsIgnoreCase(response))
						{
							apiStatus="S";
							try 
							{
								reqData = new ArrayList<String>();
								HashMap<String,String> customerDetailsMap = new HashMap<>();	
								reqData.add(response);
										
								try
								{
									customerDetailsMap = trjsonp.readJSONRequestData(reqData);	
								}
								catch(Throwable t)
								{	
									Logger.log( "Error in readJSONRequestData ", "DTBIntegration.java",apiName, t, Logger.CRITICAL,groupId);
								}
										
								if (null != customerDetailsMap && customerDetailsMap.size()>0) 
								{
									status 			=  customerDetailsMap.get("Status") == null ? "" : customerDetailsMap.get("Status") ;								
									responseCode 	=  customerDetailsMap.get("Response_Code") == null ? "" : customerDetailsMap.get("Response_Code") ;
									balenceDetails 	=  customerDetailsMap.get("BALANCE_DETAILS") == null ? "" : customerDetailsMap.get("BALANCE_DETAILS") ;
								
									if (null != balenceDetails && !"".equalsIgnoreCase(balenceDetails) && "SUCCESS".equalsIgnoreCase(status))
									{
										apiStatus= "S";
										reqData = new ArrayList<String>();
										HashMap<String,String> custAccountDtlsMap = new HashMap<>();	
										reqData.add(balenceDetails);
										
										try
										{
											custAccountDtlsMap = trjsonp.readJSONRequestData(reqData);	
										}
										catch(Throwable t)
										{	
											Logger.log( "Error in readJSONRequestData ", "DTBIntegration.java",apiName, t, Logger.CRITICAL,groupId);
										}
										if (null != custAccountDtlsMap && custAccountDtlsMap.size()>0) 
										{
											availableBalence =  custAccountDtlsMap.get("DIS_TOT_AVL_AMOUNT") == null ? "" : custAccountDtlsMap.get("DIS_TOT_AVL_AMOUNT") ;
											respResult.put("availableBalence", availableBalence);
											Logger.log("Parsed Response  : "+availableBalence, "DTBIntegration.java",apiName, null, Logger.INFO,groupId);	
										}
									}
								}
								respResult.put("status", status);
								respResult.put("responseCode", responseCode);
								respResult.put("apiStatus", apiStatus);
								
							}
							catch (Throwable t) 
							{
								Logger.log("Error while calling parseResponse card", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
							}
						}
						else 
						{
							//failed status
							errorDescription 	=  resultHM.get("Error Description") == null ? "" : resultHM.get("Error Description") ;
							errorCode 			=  resultHM.get("Response Code") == null ? "" : resultHM.get("Response Code") ;
							status 				=  resultHM.get("Status") == null ? "" : resultHM.get("Status") ;

							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);
							respResult.put("errorDescription", errorDescription);
							respResult.put("status", status);
							respResult.put("apiStatus", apiStatus);
						}
					}
					catch(Throwable t)
					{
						Logger.log("DTBU_BALANCE_INQUIRY Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("DTBU_BALANCE_INQUIRY parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryBalanceInquiryReqData = new ArrayList<String>();
					
					queryBalanceInquiryReqData.add(groupId);		//0
					queryBalanceInquiryReqData.add(userId);   		//1
					queryBalanceInquiryReqData.add(""+insertResult); //2
					queryBalanceInquiryReqData.add(res);				//3
					queryBalanceInquiryReqData.add(apiStatus);		//4
					queryBalanceInquiryReqData.add(availableBalence);	//5
					queryBalanceInquiryReqData.add(errorDescription);	//6
					queryBalanceInquiryReqData.add(errorCode);		//7
					queryBalanceInquiryReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryBalanceInquiry(queryBalanceInquiryReqData);
					}
					catch(Throwable t)
					{
						Logger.log("DTBU_BALANCE_INQUIRY- Error while calling updateDTBQueryBalanceInquiry exrateData : " + queryBalanceInquiryReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("DTBU_BALANCE_INQUIRY Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("DTBU_BALANCE_INQUIRY Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//dtbUgandaQueryAccount
	
	public HashMap<String, String> dtbUGAccountDetails(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName             = "DTBU_ACCOUNT_DETAILS"; 
		String status              = "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String accountNo		    = exData.get(2) == null ? "" : exData.get(2); //accountNo

		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="",authToken="";
			String responseCode= "", errorDescription="",errorCode="",branchCode = "", accountNumber= "",dtbStatus="", customerName= "", accType= "", accStat= "", acyAvailableBal= "";

			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				
			}
			else
			{
				Logger.log("DTBU_ACCOUNT_DETAILS   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	

			//requestBody
            ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(accountNo);//0
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(api.getReqMethod());//2
			exrateData.add(api.getApiUrl());//3
			exrateData.add(api.getRequestBody());//4
			exrateData.add(accountNo);//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryAccount(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBQueryAccount()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbUGAccountDetails -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					responseCode     = resultHM.get("responseCode")     == null ? "" : resultHM.get("responseCode");
					branchCode       = resultHM.get("branchCode")       == null ? "" : resultHM.get("branchCode");
					accountNumber    = resultHM.get("accountNumber")    == null ? "" : resultHM.get("accountNumber");
					customerName     = resultHM.get("customerName")     == null ? "" : resultHM.get("customerName");
					accType          = resultHM.get("accType")          == null ? "" : resultHM.get("accType");
					accStat          = resultHM.get("accStat")          == null ? "" : resultHM.get("accStat");
					acyAvailableBal  = resultHM.get("acyAvailableBal")  == null ? "" : resultHM.get("acyAvailableBal");
					dtbStatus        = resultHM.get("status")           == null ? "" : resultHM.get("status");

					if ("200".equals(responseCode))
					{
					    status = "S";
					} 
					else
					{
						 status = "F";
					    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						errorCode			=  responseCode;
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("branchCode", branchCode);
					respResult.put("accountNumber", accountNumber);
					respResult.put("customerName", customerName);
					respResult.put("accType", accType);
					respResult.put("accStat", accStat);
					respResult.put("acyAvailableBal", acyAvailableBal);
					respResult.put("errorCode", errorCode);
					respResult.put("errorDescription", errorDescription);
					respResult.put("status", dtbStatus);
					
				}
				else
				{
					Logger.log("dtbUGAccountDetails API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//dtbId
					exrateData.add(res);				//3
					exrateData.add(status);				//4
					exrateData.add(branchCode);			//5
					exrateData.add(accountNumber);		//6
					exrateData.add(customerName);		//7
					exrateData.add(accType);			//8
					exrateData.add(accStat);		    //9
					exrateData.add(acyAvailableBal);	//10
					exrateData.add(errorDescription);	//11
					exrateData.add(errorCode);			//12
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//13
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryAccount(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBQueryAccount- Error while calling updateCreateTransaction exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbUGAccountDetails Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbUGAccountDetails Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//dtbUgandaCurrencyExchange
	
	public HashMap<String, String> dtbUGCurrencyExchange(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName              = "DTBU_Currency_Exchange"; 
		String apiStatus            = "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String toCurrency		    = exData.get(2) == null ? "" : exData.get(2); 
        
		String res 					= "", status="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="", password="",authToken="";
			String saleRate= "", errorDescription="",errorCode="",buyRate = "", fromCurrency= "";

			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				
			}
			else
			{
				Logger.log("DTBU_Currency_Exchange   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	

			//requestBody
            ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(toCurrency);//0
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(api.getReqMethod());//2
			exrateData.add(api.getApiUrl());//3
			exrateData.add(api.getRequestBody());//4
			exrateData.add(toCurrency);//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBUCurrencyExchange(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBUCurrencyExchange()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbUGCurrencyExchange -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					toCurrency   = resultHM.get("currency1") == null ? "" : resultHM.get("currency1");
					fromCurrency = resultHM.get("currency2") == null ? "" : resultHM.get("currency2");
					buyRate      = resultHM.get("buyRate")  == null ? "" : resultHM.get("buyRate");
				    saleRate     = resultHM.get("saleRate") == null ? "" : resultHM.get("saleRate");
				    
					if(!"".equals(buyRate) && !"".equals(saleRate) && null != buyRate && null != saleRate) 
					{
						status="SUCESS";
						apiStatus = "S";
						
						respResult.put("apiStatus", apiStatus);
						respResult.put("toCurrency", toCurrency);
						respResult.put("fromCurrency", fromCurrency);
						respResult.put("buyRate", buyRate);
						respResult.put("saleRate", saleRate);
						respResult.put("status", status);
						
						}
					else 
					{
						status           = resultHM.get("status")         == null ? "" : resultHM.get("status");
						errorCode        = resultHM.get("errorCode")         == null ? "" : resultHM.get("errorCode");
						errorDescription = resultHM.get("errorDescription")         == null ? "" : resultHM.get("errorDescription");
						
						respResult.put("apiCallFlag",api.getIntgCallFlag());
						respResult.put("status", status);
						respResult.put("errorCode", errorCode);
						respResult.put("errorDescription", errorDescription);			
						respResult.put("apiStatus", apiStatus);
					}
				
					
				}
				else
				{
					Logger.log("DTBU_Currency_Exchange API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//dtbId
					exrateData.add(res);				//3
					exrateData.add(apiStatus);			//4
					exrateData.add(fromCurrency);		//5
					exrateData.add(buyRate);		    //6
					exrateData.add(saleRate);		    //7					
					exrateData.add(errorDescription);	//8
					exrateData.add(errorCode);			//9
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//10
					
					try
					{
						updateResult = dtbCnt.updateDTBUCurrencyExchange(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBUCurrencyExchange- Error while calling CurrencyExchange exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbUGCurrencyExchange Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbUGCurrencyExchange Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//dtbUgandaSMSIntegration
	
	public String dtbUGSMSIntegration(ArrayList<String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName 		= "DTBU_SMS_INTEGRATION";
		String apiStatus 	= "F";
		String groupId   	= exData.get(0) == null ? "" : exData.get(0);
		String userId    	= exData.get(1) == null ? "" : exData.get(1);
		String mobileNumber = exData.get(2) == null ? "" : exData.get(2); // destinationmobilenumber
		String message  	= exData.get(3) == null ? "" : exData.get(3).trim(); // message
		
	
		String res = "",statusCode="";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		// String messageId = UUID.randomUUID().toString().replaceAll("-", "");

		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", authToken = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", response = "", statusDescription = "",reference="";
			String description="",vendorTranId="",responseMessage="";
			
			try 
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}

			if (null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				vendorTranId = propMap.get("vendorTranId") == null ? "1YH27241436" : propMap.get("vendorTranId");
			}
			else 
			{
				Logger.log("DTBU_SMS_INTEGRATION   Api  properties not found  for userId  :", "DTBIntegration.java",apiName, null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// generate Auth Token
			try 
			{
					authToken = generateAuthToken(groupId,propMap);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "4003 Error getting authToken ()  ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("authorizationToken :" + authToken, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);

			// RequestProperty
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer " + authToken);

			api.setReqPropertyMap(reqPropertyMap);

			if(mobileNumber.indexOf("-") > -1)
			{
				mobileNumber = mobileNumber.replaceAll("-", "");
			}
			// requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(vendorTranId); // 0
			reqValueList.add(mobileNumber); // 1
			reqValueList.add(message);      // 2

			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "DTBIntegration.java", apiName, null,Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "DTBIntegration.java", apiName,null, Logger.CONF, groupId);

			// insert integration Experian data
			ArrayList<String> querydtbSMSIntegrationData = new ArrayList<String>();

			querydtbSMSIntegrationData.add(groupId);// 0
			querydtbSMSIntegrationData.add(userId); // 1
			querydtbSMSIntegrationData.add(api.getReqMethod());// 2
			querydtbSMSIntegrationData.add(api.getApiUrl());// 3
			querydtbSMSIntegrationData.add(api.getRequestBody());// 4
			querydtbSMSIntegrationData.add(vendorTranId);// 5
			querydtbSMSIntegrationData.add(mobileNumber); // 6
			querydtbSMSIntegrationData.add(message); // 7
			querydtbSMSIntegrationData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 8

			int insertResult = -1;

			try 
			{
					insertResult = dtbCnt.insertDTBUSmsIntegration(querydtbSMSIntegrationData);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "Error in calling insertDTBUSmsIntegration()", "DTBIntegration.java", apiName,t, Logger.CRITICAL, groupId);
			}

			Logger.log(apiName + "-" + userId + ",insertResult:" + insertResult, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);

			if (insertResult > 0) 
			{
					if ("N".equals(api.getStopFlag())) {
						res = api.executeApi();
						Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
					} 
					else 
					{
						Logger.log("dtbUGSMSIntegration -  stopped : " + api.toString(), "DTBIntegration.java", apiName, null,
								Logger.INFO, groupId);
					}

					if (null != res && !"".equals(res)) 
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						HashMap<String, String> resultHM = new HashMap<String, String>();
						ArrayList<String> reqData = new ArrayList<String>();

						reqData.add(res);

						try 
						{
							resultHM = trjsonp.readJSONRequestData(reqData); // parse json into hashmap

							Logger.log("Parsed Response : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
							
							if (resultHM.containsKey("StatusDescription")) 
							{
								responseMessage     	= resultHM.get("StatusDescription") == null ? "" : resultHM.get("StatusDescription");
							}
							else if (resultHM.containsKey("statusDescription")) 
							{
								responseMessage		= resultHM.get("statusDescription") == null ? "" : resultHM.get("statusDescription");
							}
							
							if (resultHM.containsKey("StatusCode")) 
							{
								statusCode     	= resultHM.get("StatusCode") == null ? "" : resultHM.get("StatusCode");
							}
							else if (resultHM.containsKey("statusCode")) 
							{
								statusCode		= resultHM.get("statusCode") == null ? "" : resultHM.get("statusCode");
							}
							
							if (resultHM.containsKey("Reference")) 
							{
								reference     	= resultHM.get("Reference") == null ? "" : resultHM.get("Reference");
							}
							else if (resultHM.containsKey("reference")) 
							{
								reference		= resultHM.get("reference") == null ? "" : resultHM.get("reference");
							}
							

							if (statusCode.equalsIgnoreCase("200") || statusCode.equalsIgnoreCase("0") ) 
							{
								apiStatus = "S";							
							} 
							
//						     respResult.put("apiStatus", apiStatus);
//						     respResult.put("statusCode", statusCode);
//						     respResult.put("reference", reference);
//						     respResult.put("statusDescription", responseMessage);

						} 
						catch (Throwable t) 
						{
							Logger.log("dtbUGSMSIntegration Response- Error in read Error Response", "DTBIntegration.java",
									apiName, t, Logger.CRITICAL, groupId);
						}
					}

					int updateResult = -1;

					if (null != res && !"".equals(res)) 
					{
						querydtbSMSIntegrationData = new ArrayList<String>();

						querydtbSMSIntegrationData.add(groupId); // 0
						querydtbSMSIntegrationData.add(userId); // 1
						querydtbSMSIntegrationData.add("" + insertResult); // 2
						querydtbSMSIntegrationData.add(res); // 3
						querydtbSMSIntegrationData.add(apiStatus); // 4
						querydtbSMSIntegrationData.add(statusCode); // 5
						querydtbSMSIntegrationData.add(reference); //6 
						querydtbSMSIntegrationData.add(responseMessage); //7
						querydtbSMSIntegrationData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 8
						
						try 
						{
							updateResult = dtbCnt.updateDTBUSmsIntegration(querydtbSMSIntegrationData);
						} 
						catch (Throwable t) 
						{
							Logger.log("updateDTBUSmsIntegration- Error while calling updateDTBUQuerySmsIntegration exrateData : "+ querydtbSMSIntegrationData,"DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
				}
			}
		else 
		{
			Logger.log("updateDTBUSmsIntegration Integration is stopped due to issues " + api.toString(),"DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		}

		Logger.log("updateDTBUSmsIntegration Integration final Response : " + statusCode, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);

		return statusCode;
	}
	
	//dtbUgandaEmailIntegration
	
	public String dtbUGEmailIntegration(ArrayList<String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName 		= "DTBU_EMAIL_INTEGRATION";
		String apiStatus 	= "F";
		String groupId   	= exData.get(0) == null ? "" : exData.get(0);
		String userId    	= exData.get(1) == null ? "" : exData.get(1);
		String toReceiver   = exData.get(2) == null ? "" : exData.get(2); // destinationEmailnumber
		String fromSender   = exData.get(3) == null ? "" : exData.get(3);
		String addMoreReceiver = exData.get(4) == null ? "" : exData.get(4);
		String subject      = exData.get(5) == null ? "" : exData.get(5);
		String message  	= exData.get(6) == null ? "" : exData.get(6).trim(); // message
		
	
		String res = "",statusCode="";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		// String messageId = UUID.randomUUID().toString().replaceAll("-", "");

		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", authToken = "", errorCode = "";
			String responseId = "", timestamp = "", errorDescription = "", response = "", statusDescription = "",reference="";
			String responseMessage="",urlPath="",type="";
			
			try 
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}

			if (null != propMap && propMap.size() > 0)
			{
				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				urlPath           = propMap.get("urlPath") == null ? "" : propMap.get("urlPath");
				type              =  propMap.get("type") == null ? "" : propMap.get("type");
			}
			else 
			{
				Logger.log("DTBU_EMAIL_INTEGRATION   Api  properties not found  for userId  :", "DTBIntegration.java",apiName, null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			// generate Auth Token
			try 
			{
					authToken = generateAuthToken(groupId,propMap);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "4003 Error getting authToken ()  ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("authorizationToken :" + authToken, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);

			// RequestProperty
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer " + authToken);

			api.setReqPropertyMap(reqPropertyMap);

			
			// requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(type); // 0
			reqValueList.add(urlPath); // 1
			reqValueList.add(toReceiver); // 2
			reqValueList.add(fromSender); // 3
			reqValueList.add(addMoreReceiver); // 4
			reqValueList.add(subject); // 5
			reqValueList.add(message); // 6
			api.setReqValueList(reqValueList);

			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "DTBIntegration.java", apiName, null,Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "DTBIntegration.java", apiName,null, Logger.CONF, groupId);

			// insert integration Experian data
			ArrayList<String> querydtbEmailIntegrationData = new ArrayList<String>();

			querydtbEmailIntegrationData.add(groupId);// 0
			querydtbEmailIntegrationData.add(userId); // 1
			querydtbEmailIntegrationData.add(api.getReqMethod());// 2
			querydtbEmailIntegrationData.add(api.getApiUrl());// 3
			querydtbEmailIntegrationData.add(api.getRequestBody());// 4
			querydtbEmailIntegrationData.add(toReceiver);// 5
			querydtbEmailIntegrationData.add(fromSender); // 6
			querydtbEmailIntegrationData.add(type); // 6
			querydtbEmailIntegrationData.add(message); // 7
			querydtbEmailIntegrationData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 8

			int insertResult = -1;

			try 
			{
					insertResult = dtbCnt.insertDTBUEmailIntegration(querydtbEmailIntegrationData);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "Error in calling insertDTBUEmailIntegration()", "DTBIntegration.java", apiName,t, Logger.CRITICAL, groupId);
			}

			Logger.log(apiName + "-" + userId + ",insertResult:" + insertResult, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);

			if (insertResult > 0) 
			{
					if ("N".equals(api.getStopFlag())) {
						res = api.executeApi();
						Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
					} 
					else 
					{
						Logger.log("dtbUGEmailIntegration -  stopped : " + api.toString(), "DTBIntegration.java", apiName, null,
								Logger.INFO, groupId);
					}

					if (null != res && !"".equals(res)) 
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						HashMap<String, String> resultHM = new HashMap<String, String>();
						ArrayList<String> reqData = new ArrayList<String>();

						reqData.add(res);

						try 
						{
							resultHM = trjsonp.readJSONRequestData(reqData); // parse json into hashmap

							Logger.log("Parsed Response : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
							
							if (resultHM.containsKey("StatusCode")) 
							{
								statusCode     	= resultHM.get("StatusCode") == null ? "" : resultHM.get("StatusCode");
							}
							else if (resultHM.containsKey("statusCode")) 
							{
								statusCode		= resultHM.get("statusCode") == null ? "" : resultHM.get("statusCode");
							}
							
							if (resultHM.containsKey("message")) 
							{
								responseMessage     	= resultHM.get("message") == null ? "" : resultHM.get("message");
							}
							else if (resultHM.containsKey("Message")) 
							{
								responseMessage		= resultHM.get("Message") == null ? "" : resultHM.get("Message");
							}
							
							if (statusCode.equalsIgnoreCase("200") || statusCode.equalsIgnoreCase("0")) 
							{
								apiStatus = "S";	
												
							} 
							
//							respResult.put("errorDescription", errorDescription);
//							respResult.put("apiStatus", apiStatus);
//							respResult.put("statusCode", statusCode);
//							respResult.put("reference", reference);

						} 
						catch (Throwable t) 
						{
							Logger.log("dtbUGEmailIntegration Response- Error in read Error Response", "DTBIntegration.java",
									apiName, t, Logger.CRITICAL, groupId);
						}

					}

					int updateResult = -1;

					if (null != res && !"".equals(res)) 
					{
						querydtbEmailIntegrationData = new ArrayList<String>();

						querydtbEmailIntegrationData.add(groupId); // 0
						querydtbEmailIntegrationData.add(userId); // 1
						querydtbEmailIntegrationData.add("" + insertResult); // 2
						querydtbEmailIntegrationData.add(res); // 3
						querydtbEmailIntegrationData.add(apiStatus); // 4
						querydtbEmailIntegrationData.add(statusCode); // 5
						querydtbEmailIntegrationData.add(responseMessage); //6 
						querydtbEmailIntegrationData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 7
						
						try 
						{
							updateResult = dtbCnt.updateDTBUEmailIntegration(querydtbEmailIntegrationData);
						} 
						catch (Throwable t) 
						{
							Logger.log("updateDTBUEmailIntegration- Error while calling updateDTBUQuerySmsIntegration exrateData : "+ querydtbEmailIntegrationData,"DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
				}
			}
		else 
		{
			Logger.log("updateDTBUEmailIntegration Integration is stopped due to issues " + api.toString(),"DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		}

		Logger.log("updateDTBUEmailIntegration Integration final Response : " + statusCode, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);

		return statusCode;
	}
	
	//dtbUgandaDisbursementB2B
	public HashMap<String,String> dtbUGDisbursementB2B(ArrayList <String> exData)	
	{
		HashMap<String, String> respResult = new HashMap<String, String>();  
 		String apiName				= "DTBU_DISBURSEMENT_B2B";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String xref                 = exData.get(2) == null ? "" : exData.get(2);                    
		String beneAccountNumber    = exData.get(3) == null ? "" : exData.get(3);   
		String beneName             = exData.get(4) == null ? "" : exData.get(4);           
		String beneAddress          = exData.get(5) == null ? "" : exData.get(5);                  
		String beneMobile           = exData.get(6) == null ? "" : exData.get(6);        
		String beneEmail            = exData.get(7) == null ? "" : exData.get(7);        
		String bicCode              = exData.get(8) == null ? "" : exData.get(8);           
		String remitterAccountNumber = exData.get(9) == null ? "" : exData.get(9); 
		String remitterName          = exData.get(10) == null ? "" : exData.get(10);         
		String remitterAddress       = exData.get(11) == null ? "" : exData.get(11);     
		String remitterCountry       = exData.get(12) == null ? "" : exData.get(12);       
		String remitterMobile        = exData.get(13) == null ? "" : exData.get(13);      
		String remitterEmail         = exData.get(14) == null ? "" : exData.get(14);         
		String txnAmount             = exData.get(15) == null ? "" : exData.get(15);              
		String sourceOfFunds         = exData.get(16) == null ? "" : exData.get(16);       
		String purposeOfFunds        = exData.get(17) == null ? "" : exData.get(17);      
		String txnDateTime           = exData.get(18) == null ? "" : exData.get(18);    
        

		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String errorDescription="",response="",addlField3="",addlField2="",addlField1="",xApiKey="";
			String status="",serviceRef="",responseCode="",responseIdentifier="",beneCountry="",txnCurrency="";
			String narration="",responseData="",responseDescription="",reqUserId="",reqPassword="",reqChannel="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				reqUserId               = propMap.get("dtbuUserId") == null ? "" : propMap.get("dtbuUserId");           
				reqPassword             = propMap.get("dtbuB2Wpassword") == null ? "" : propMap.get("dtbuB2Wpassword");            
				reqChannel              = propMap.get("dtbuB2Wchannel") == null ? "WEB" : propMap.get("dtbuB2Wchannel"); 
				beneCountry             = propMap.get("dtbuB2WbeneCountry") == null ? "UG" : propMap.get("dtbuB2WbeneCountry"); 
				txnCurrency             = propMap.get("dtbuB2WtxnCurrency") == null ? "UGX" : propMap.get("dtbuB2WtxnCurrency"); 
				narration               = propMap.get("disbursementNarration") == null ? "" : propMap.get("disbursementNarration");
				addlField1              = propMap.get("addlField1") == null ? "" : propMap.get("addlField1");
				addlField2              = propMap.get("addlField2") == null ? "" : propMap.get("addlField2");
				addlField3              = propMap.get("addlField3") == null ? "" : propMap.get("addlField3");
				authToken               = propMap.get("authToken") == null ? "" : propMap.get("authToken");
				xApiKey              	= propMap.get("xApiKey") == null ? "" : propMap.get("xApiKey");
			}
			else
			{
				Logger.log("DTBU_DISBURSEMENT_B2B Api  properties not found   :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//generate Auth Token
			/*
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			*/
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-API-Key",xApiKey);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(xref);
			reqValueList.add(reqUserId);
			reqValueList.add(reqPassword);
			reqValueList.add(reqChannel);
			reqValueList.add(beneAccountNumber);
			reqValueList.add(beneName);
			reqValueList.add(beneAddress);
			reqValueList.add(beneCountry);
			reqValueList.add(beneMobile);
			reqValueList.add(beneEmail);
			reqValueList.add(bicCode);
			reqValueList.add(remitterAccountNumber);
			reqValueList.add(remitterName);
			reqValueList.add(remitterAddress);
			reqValueList.add(remitterCountry);
			reqValueList.add(remitterMobile);
			reqValueList.add(remitterEmail);
			reqValueList.add(txnAmount);
			reqValueList.add(txnCurrency);
			reqValueList.add(sourceOfFunds);
			reqValueList.add(purposeOfFunds);
			reqValueList.add(txnDateTime);
		    reqValueList.add(narration); 
		    reqValueList.add(addlField1);
			reqValueList.add(addlField2);
		    reqValueList.add(addlField3); 

			api.setReqValueList(reqValueList);					
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration singleTransferReq data  
			ArrayList<String> disbursementB2BReqData = new ArrayList<String>(); 
			
			disbursementB2BReqData.add(groupId);                    //0			
			disbursementB2BReqData.add(userId);						//1
			disbursementB2BReqData.add(api.getReqMethod());			//2
			disbursementB2BReqData.add(api.getApiUrl());			//3
			disbursementB2BReqData.add(api.getRequestBody());		//4
			disbursementB2BReqData.add(beneAccountNumber);			//5
			disbursementB2BReqData.add(beneName);			        //6
			disbursementB2BReqData.add(beneMobile);					//7
			disbursementB2BReqData.add(beneEmail);					//8
			disbursementB2BReqData.add(bicCode);			        //9
			disbursementB2BReqData.add(remitterAccountNumber);      //10	
			disbursementB2BReqData.add(remitterMobile);             //11
			disbursementB2BReqData.add(remitterEmail);              //12
			disbursementB2BReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //13
						
			int insertResult	= -1;
			try
			{
				insertResult = dtbCnt.insertDtbDisbursementB2B(disbursementB2BReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDtbDisbursementB2B()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbUGDisbursementB2B -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData);
						
						Logger.log("Parsed Response Map : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
						
						responseData = resultHM.get("response_data") == null ? "" : resultHM.get("response_data");
						
						Logger.log("Parsed Response response_data : " + responseData, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
						
							if(responseData != null && !"".equals(responseData)) 
							{
								ArrayList<String> resData = new ArrayList<String>();
								resData.add(responseData);
								HashMap<String, String> resultRespHM = new HashMap<String, String>();

								resultRespHM            = trjsonp.readJSONRequestData(resData); // parse json into hashmap
								responseDescription		= resultRespHM.get("response_description") == null ? "" : resultRespHM.get("response_description");
								responseCode			= resultRespHM.get("response_code") == null ? "" : resultRespHM.get("response_code");
								serviceRef		        = resultRespHM.get("service_reference") == null ? "" : resultRespHM.get("service_reference");									
								
								if (null!=responseCode && !"".equalsIgnoreCase(responseCode) && (responseCode.equalsIgnoreCase("0") || responseCode.equalsIgnoreCase("200")))
								{
									apiStatus = "S";
									Logger.log("Parsed Success Response of response_data : responseDescription -"+responseDescription+", responseCode ="+responseCode+" ,serviceReference= "+serviceRef , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
									respResult.put("apiStatus",apiStatus);
									respResult.put("responseDescription",responseDescription);
									respResult.put("responseCode",responseCode);
									respResult.put("serviceReference",serviceRef);
								}
								else
								{
									errorCode = responseCode;
									errorDescription = resultHM.get("Error Description") == null ? "" : resultHM.get("Error Description") ;
									
									respResult.put("apiStatus", apiStatus);
									respResult.put("errorCode", errorCode);
									respResult.put("errorDescription", errorDescription);
								}

							}
							else
							{
								Logger.log("dtbUGDisbursementB2B responseData is Empty  : " + responseData , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
								respResult.put("apiStatus", apiStatus);
								respResult.put("errorDescription", "Empty Response Receive");
							}
							
					}
					catch(Throwable t)
					{
						Logger.log("dtbUGDisbursementB2B Response- Error in reading Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
				}
		   }			
			
				int updateResult = -1;
				if(null != res && !"".equals(res))
				{	 
					disbursementB2BReqData = new ArrayList<String>();
					
					disbursementB2BReqData.add(groupId);			//0
					disbursementB2BReqData.add(userId);   			//1
					disbursementB2BReqData.add(""+insertResult); 	//2
					disbursementB2BReqData.add(res);				//3
					disbursementB2BReqData.add(apiStatus);			//4
					disbursementB2BReqData.add(serviceRef);			//5
					disbursementB2BReqData.add(errorCode);			//6
					disbursementB2BReqData.add(errorDescription);	//7
					disbursementB2BReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));   //8		
					try
					{
						updateResult = dtbCnt.updateDtbDisbursementB2B(disbursementB2BReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDtbDisbursementB2B- Error while calling updateDtbDisbursementB2B exrateData : " + disbursementB2BReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult for updateDtbDisbursementB2B :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		
		else
		{
			Logger.log("dtbUGDisbursementB2B Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbUGDisbursementB2B Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		return respResult;
	}
	
	//getDTBUQueryTransaction
	
	public HashMap<String, String> dtbUGQueryTransaction(ArrayList<String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>();

		String apiName 				= "DTB_QUERY_TRANSACTION";
		String apiStatus 			= "F";
		String groupId   			= exData.get(0) == null ? "" : exData.get(0);
		String userId    			= exData.get(1) == null ? "" : exData.get(1);
		String transactionType 		= exData.get(2) == null ? "" : exData.get(2); 
		String bicCode  			= exData.get(3) == null ? "" : exData.get(3); 
		String transactionXref 		= exData.get(4) == null ? "" : exData.get(4); 

		String res = "";

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
				

		if ("Y".equals(api.getIntgCallFlag())) 
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);

			HashMap<String, String> propMap = new HashMap<String, String>();

			String readTimeOut = "", connectionTimeOut = "", authToken = "",xApiKey="",xref="",reqUserId="",password="",channel="";
			String responseData = "", responseDescription = "", responseCode = "", serviceReference = "",errorCode="",errorDescription="";
			
			try 
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(), propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log(apiName + " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}

			if (null != propMap && propMap.size() > 0)
			{
				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				xref 				= propMap.get("xref") == null ? "" : propMap.get("xref"); 
				reqUserId  			= propMap.get("Query_Transaction_User_Id") == null ? "" : propMap.get("Query_Transaction_User_Id");
				password 			= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				channel  			= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				authToken           = propMap.get("authToken") == null ? "" : propMap.get("authToken");
				xApiKey             = propMap.get("xApiKey") == null ? "" : propMap.get("xApiKey");
			}
			else 
			{
				Logger.log("dtbUGQueryTransaction   Api  properties not found  for userId  :", "DTBIntegration.java",apiName, null, Logger.DEBUG, groupId);
			}

			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			//generate Auth Token
			/*
			try 
			{
					authToken = generateAuthToken(groupId,propMap);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "4003 Error getting authToken ()  ", "DTBIntegration.java", apiName, t,Logger.CRITICAL, api.getGroupId());
			}
			*/	
			Logger.log("authorizationToken :" + authToken, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);

			// RequestProperty
			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-API-Key",xApiKey);
			
			api.setReqPropertyMap(reqPropertyMap);

			// requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(xref); 			//0
			reqValueList.add(reqUserId); 			//1
			reqValueList.add(password); 		//2
			reqValueList.add(channel); 			//3
			reqValueList.add(transactionType); //4
			reqValueList.add(bicCode); 		//5
			reqValueList.add(transactionXref); //6

			api.setReqValueList(reqValueList);
			api.setRequestBodyData();

			Logger.log(apiName + " getURl() :" + api.getApiUrl() + ":", "DTBIntegration.java", apiName, null,Logger.CONF, groupId);
			Logger.log(apiName + " getRequestBody() :" + api.getRequestBody() + ":", "DTBIntegration.java", apiName,null, Logger.CONF, groupId);

			// insert integration Experian data
			ArrayList<String> dtbQueryTransactionData = new ArrayList<String>();

			dtbQueryTransactionData.add(groupId);				// 0
			dtbQueryTransactionData.add(userId); 				// 1
			dtbQueryTransactionData.add(api.getReqMethod());		// 2
			dtbQueryTransactionData.add(api.getApiUrl());		// 3
			dtbQueryTransactionData.add(api.getRequestBody());	// 4
			dtbQueryTransactionData.add(transactionType); 		// 5
			dtbQueryTransactionData.add(bicCode); 				// 6
			dtbQueryTransactionData.add(transactionXref); 		// 7
			dtbQueryTransactionData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 8

			int insertResult = -1;
			try 
			{
					insertResult = dtbCnt.insertDTBUQueryTransaction(dtbQueryTransactionData);
			} 
			catch (Throwable t) 
			{
					Logger.log(apiName + "Error in calling insertDTBUQueryTransaction()", "DTBIntegration.java", apiName,t, Logger.CRITICAL, groupId);
			}
			Logger.log(apiName + "-" + userId + ",insertResult:" + insertResult, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
			
			if (insertResult > 0) 
			{
					if ("N".equals(api.getStopFlag())) {
						res = api.executeApi();
						Logger.log("res :" + res, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
					}
					else
					{
						Logger.log("dtbUGQueryTransaction  -  stopped : " + api.toString(), "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
					}
					if (null != res && !"".equals(res)) 
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						HashMap<String, String> resultHM = new HashMap<String, String>();
						ArrayList<String> reqData = new ArrayList<String>();
						reqData.add(res);
						try 
						{
							resultHM = trjsonp.readJSONRequestData(reqData); // parse json into hashmap

							Logger.log("Parsed Response Map : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
							responseData = resultHM.get("response_data") == null ? "" : resultHM.get("response_data");
							Logger.log("Parsed Response response_data : " + responseData, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
							
							if(resultHM != null && !resultHM.isEmpty()){ 
								if(responseData != null && !"".equals(responseData)) 
								{
									ArrayList<String> resData = new ArrayList<String>();
									resData.add(responseData);
									HashMap<String, String> resultRespHM = new HashMap<String, String>();

									resultRespHM            = trjsonp.readJSONRequestData(resData); // parse json into hashmap
									responseDescription		= resultRespHM.get("response_description") == null ? "" : resultRespHM.get("response_description");
									responseCode			= resultRespHM.get("response_code") == null ? "" : resultRespHM.get("response_code");
									serviceReference		= resultRespHM.get("service_reference") == null ? "" : resultRespHM.get("service_reference");									
									
									if (null!=responseCode && !"".equalsIgnoreCase(responseCode) && responseCode.equalsIgnoreCase("0")){
										apiStatus = "S";
										Logger.log("Parsed Success Response of response_data : responseDescription -"+responseDescription+", responseCode ="+responseCode+" ,serviceReference= "+serviceReference , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
										respResult.put("apiStatus",apiStatus);
										respResult.put("responseDescription",responseDescription);
										respResult.put("responseCode",responseCode);
										respResult.put("serviceReference",serviceReference);
									}
									else 
									{
										errorCode=responseCode;
										errorDescription=responseDescription;
										Logger.log("Parsed Failure Response of response_data : responseDescription -"+responseDescription, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
										respResult.put("apiStatus",apiStatus);
										respResult.put("responseDescription",responseDescription);
									}
								}
								else
								{
									Logger.log("Key - response_data not  Received - dtbUGQueryTransaction :  " + resultHM, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
								}
							}
							else
							{
								Logger.log("Empty Response Received - dtbUGQueryTransaction :  " + resultHM, "DTBIntegration.java", apiName, null,Logger.INFO, groupId);
							}
						} 
						catch (Throwable t) 
						{
							Logger.log("dtbUGQueryTransaction  Response- Error in read Error Response", "DTBIntegration.java",
									apiName, t, Logger.CRITICAL, groupId);
							respResult.put("apiStatus", "F");
							respResult.put("responseDescription", "Parsing error");
						}

						Logger.log("dtbUGQueryTransaction  parsedResponse : " + resultHM, "DTBIntegration.java", apiName, null,
								Logger.INFO, groupId);
					}
					int updateResult = -1;
					if (null != res && !"".equals(res)) 
					{
						dtbQueryTransactionData = new ArrayList<String>();

						dtbQueryTransactionData.add(groupId); 				// 0
						dtbQueryTransactionData.add(userId); 				// 1
						dtbQueryTransactionData.add("" + insertResult);		// 2
						dtbQueryTransactionData.add(res); 					// 3
						dtbQueryTransactionData.add(apiStatus); 			// 4
						dtbQueryTransactionData.add(responseDescription); 	// 5
						dtbQueryTransactionData.add(serviceReference); 		// 6
						dtbQueryTransactionData.add(errorCode); 			// 7
						dtbQueryTransactionData.add(errorDescription); 		// 8
						dtbQueryTransactionData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 9			
						try 
						{
							updateResult = dtbCnt.updateDTBUQueryTransaction(dtbQueryTransactionData);
						} 
						catch (Throwable t) 
						{
							Logger.log("updateDTBUQueryTransaction- Error while calling updateDTBUQueryTransaction exrateData : "+ dtbQueryTransactionData,"DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
						}
					}
					Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
				}
			}
		else 
		{
			Logger.log("updateDTBUQueryTransaction Integration is stopped due to issues " + api.toString(),"DTBIntegration.java", apiName, null, Logger.INFO, groupId);
		}
		Logger.log("dtbUGQueryTransaction Integration final Response : " + respResult, "DTBIntegration.java",apiName, null, Logger.INFO, groupId);
		return respResult;
	}
	
	public HashMap<String,String> dtbUGQueryCustomerDetails(ArrayList <String> exData)
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName				= "DTBU_Customer_Details";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String idNumber		    	= exData.get(2) == null ? "" : exData.get(2); //Id Number
		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="";
			String responseId = "", timestamp = "",errorDescription="", response = "",responseCode="", message = "",id="",order="";
			String customerNumber="",status="",Response="",customer="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("DtbQueryCustomerByID   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(idNumber); //0
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> queryCustomerReqData = new ArrayList<String>(); 
			
			queryCustomerReqData.add(groupId);//0			
			queryCustomerReqData.add(userId);	//1
			queryCustomerReqData.add(api.getReqMethod());//2
			queryCustomerReqData.add(api.getApiUrl());//3
			queryCustomerReqData.add(api.getRequestBody());//4
			queryCustomerReqData.add("");//5
			queryCustomerReqData.add(idNumber);	//6
			queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBQueryCustomerByID(queryCustomerReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBQueryCustomerByID()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbQueryCustomerByID-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
							
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);							
							
						status 			=  resultHM.get("status") == null ? "" : resultHM.get("status").trim();
						customer 		=  resultHM.get("customer") == null ? "" : resultHM.get("customer").trim();
						Response 		=  resultHM.get("Response") == null ? "" : resultHM.get("Response").trim();

						response 		=  resultHM.get("response") == null ? "" : resultHM.get("response") ;
						responseCode 	= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode") ;	
						
						Logger.log("Parsed Response  : " + response , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
							
						if (!"".equalsIgnoreCase(customer) || null!=customer)
						{
							apiStatus="S";
							JSONArray ary = new JSONArray(customer);	
							JSONObject jsonobject = ary.getJSONObject(0);
							ArrayList<String> resData = new ArrayList<String>();
							resData.add(jsonobject.toString());
							//return respResult
							Map<String, String> responseHM = trjsonp.readJSONRequestData(resData);
							customerNumber= responseHM.get("customerNumber") == null ? "" : responseHM.get("customerNumber").trim();
							respResult.put("branchCode", responseHM.get("branchCode") == null ? "" : responseHM.get("branchCode").trim());
							respResult.put("customerPrefix", responseHM.get("customerPrefix") == null ? "" : responseHM.get("customerPrefix").trim());
							respResult.put("firstName", responseHM.get("firstName") == null ? "" : responseHM.get("firstName").trim());
							respResult.put("middleName", responseHM.get("middleName") == null ? "" : responseHM.get("middleName").trim());
							respResult.put("lastName", responseHM.get("lastName") == null ? "" : responseHM.get("lastName").trim());
							respResult.put("accountNumber", responseHM.get("accountNumber") == null ? "" : responseHM.get("accountNumber").trim());
							respResult.put("dateOfBirth", responseHM.get("dateOfBirth") == null ? "" : responseHM.get("dateOfBirth").trim());
							respResult.put("sex", responseHM.get("sex") == null ? "" : responseHM.get("sex").trim());
							respResult.put("customerNumber", responseHM.get("customerNumber") == null ? "" : responseHM.get("customerNumber").trim());
							respResult.put("nationalId", responseHM.get("nationalId") == null ? "" : responseHM.get("nationalId").trim());
							respResult.put("passportNo", responseHM.get("passportNo") == null ? "" : responseHM.get("passportNo").trim());
							respResult.put("telephone", responseHM.get("telephone") == null ? "" : responseHM.get("telephone").trim());
							respResult.put("accountOpenDat", responseHM.get("accountOpenDat") == null ? "" : responseHM.get("accountOpenDat").trim());
							respResult.put("nationality", responseHM.get("nationality") == null ? "" : responseHM.get("nationality").trim());
							respResult.put("idExpiryDate", responseHM.get("idExpiryDate") == null ? "" : responseHM.get("idExpiryDate").trim());
							respResult.put("email", responseHM.get("email") == null ? "" : responseHM.get("email").trim());
							respResult.put("occupation", responseHM.get("occupation") == null ? "" : responseHM.get("occupation").trim());
							respResult.put("accountClass", responseHM.get("accountClass") == null ? "" : responseHM.get("accountClass").trim());
							respResult.put("currency", responseHM.get("currency") == null ? "" : responseHM.get("currency").trim());
							respResult.put("accountStatusDormant", responseHM.get("accountStatusDormant") == null ? "" : responseHM.get("accountStatusDormant").trim());
							respResult.put("accountStatus", responseHM.get("accountStatus") == null ? "" : responseHM.get("accountStatus").trim());
							respResult.put("recordStatus", responseHM.get("recordStatus") == null ? "" : responseHM.get("recordStatus").trim());
							respResult.put("accountStatusFrozen", responseHM.get("accountStatusFrozen") == null ? "" : responseHM.get("accountStatusFrozen").trim());
							respResult.put("acyAvailableBalance", responseHM.get("acyAvailableBalance") == null ? "" : responseHM.get("acyAvailableBalance").trim());
							respResult.put("acyCurrentBalance", responseHM.get("acyCurrentBalance") == null ? "" : responseHM.get("acyCurrentBalance").trim());
							respResult.put("lcyCurrentBalance", responseHM.get("lcyCurrentBalance") == null ? "" : responseHM.get("lcyCurrentBalance").trim());

							
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("responseCode", responseCode);
							respResult.put("response", response);
							respResult.put("status", status);
							respResult.put("apistatus", apiStatus);
						}
						else if(!"".equalsIgnoreCase(Response) || null!=Response) 
						{
							apiStatus="S";
							ArrayList<String> resData = new ArrayList<String>();
							resData.add(Response);
							//return respResult
							Map<String, String> responseHM = trjsonp.readJSONRequestData(resData);
							customerNumber=responseHM.get("customerNumber") == null ? "" : responseHM.get("customerNumber").trim();
							respResult.put("branchCode", responseHM.get("branchCode") == null ? "" : responseHM.get("branchCode").trim());
							respResult.put("customerPrefix", responseHM.get("customerPrefix") == null ? "" : responseHM.get("customerPrefix").trim());
							respResult.put("firstName", responseHM.get("firstName") == null ? "" : responseHM.get("firstName").trim());
							respResult.put("middleName", responseHM.get("middleName") == null ? "" : responseHM.get("middleName").trim());
							respResult.put("lastName", responseHM.get("lastName") == null ? "" : responseHM.get("lastName").trim());
							respResult.put("accountNumber", responseHM.get("accountNumber") == null ? "" : responseHM.get("accountNumber").trim());
							respResult.put("dateOfBirth", responseHM.get("dateOfBirth") == null ? "" : responseHM.get("dateOfBirth").trim());
							respResult.put("sex", responseHM.get("sex") == null ? "" : responseHM.get("sex").trim());
							respResult.put("customerNumber", responseHM.get("customerNumber") == null ? "" : responseHM.get("customerNumber").trim());
							respResult.put("nationalId", responseHM.get("nationalId") == null ? "" : responseHM.get("nationalId").trim());
							respResult.put("passportNo", responseHM.get("passportNo") == null ? "" : responseHM.get("passportNo").trim());
							respResult.put("telephone", responseHM.get("telephone") == null ? "" : responseHM.get("telephone").trim());
							respResult.put("accountOpenDat", responseHM.get("accountOpenDat") == null ? "" : responseHM.get("accountOpenDat").trim());
							respResult.put("nationality", responseHM.get("nationality") == null ? "" : responseHM.get("nationality").trim());
							respResult.put("idExpiryDate", responseHM.get("idExpiryDate") == null ? "" : responseHM.get("idExpiryDate").trim());
							respResult.put("email", responseHM.get("email") == null ? "" : responseHM.get("email").trim());
							respResult.put("occupation", responseHM.get("occupation") == null ? "" : responseHM.get("occupation").trim());
							respResult.put("accountClass", responseHM.get("accountClass") == null ? "" : responseHM.get("accountClass").trim());
							respResult.put("currency", responseHM.get("currency") == null ? "" : responseHM.get("currency").trim());
							respResult.put("accountStatusDormant", responseHM.get("accountStatusDormant") == null ? "" : responseHM.get("accountStatusDormant").trim());
							respResult.put("accountStatus", responseHM.get("accountStatus") == null ? "" : responseHM.get("accountStatus").trim());
							respResult.put("recordStatus", responseHM.get("recordStatus") == null ? "" : responseHM.get("recordStatus").trim());
							respResult.put("accountStatusFrozen", responseHM.get("accountStatusFrozen") == null ? "" : responseHM.get("accountStatusFrozen").trim());
							respResult.put("acyAvailableBalance", responseHM.get("acyAvailableBalance") == null ? "" : responseHM.get("acyAvailableBalance").trim());
							respResult.put("acyCurrentBalance", responseHM.get("acyCurrentBalance") == null ? "" : responseHM.get("acyCurrentBalance").trim());
							respResult.put("lcyCurrentBalance", responseHM.get("lcyCurrentBalance") == null ? "" : responseHM.get("lcyCurrentBalance").trim());

							
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("responseCode", responseCode);
							respResult.put("response", response);
							respResult.put("status", status);
							respResult.put("apistatus", apiStatus);
						}
						else 
						{
							//failed status
							errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
							errorCode			=responseCode;
							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", responseCode);
							respResult.put("errorDescription", errorDescription);
						}
					}
					catch(Throwable t)
					{
						Logger.log("DtbQueryCustomerByID Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("DtbQueryCustomerByID parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				respResult.put("status", status);
				respResult.put("apiStatus", apiStatus);
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					queryCustomerReqData = new ArrayList<String>();
					
					queryCustomerReqData.add(groupId);			//0
					queryCustomerReqData.add(userId);   		//1
					queryCustomerReqData.add(""+insertResult);  //2
					queryCustomerReqData.add(res);				//3
					queryCustomerReqData.add(apiStatus);		//4
					queryCustomerReqData.add(customerNumber);	//5
					queryCustomerReqData.add(errorDescription);	//6
					queryCustomerReqData.add(errorCode);		//7
					queryCustomerReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = dtbCnt.updateDTBQueryCustomerByID(queryCustomerReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBQueryCustomerByID- Error while calling updateDTBQueryCustomerByID exrateData : " + queryCustomerReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("updateDTBQueryCustomerByID Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("updateDTBQueryCustomerByID Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	//dtbUGDisbursementB2W
	public HashMap<String,String> dtbUGDisbursementB2W(ArrayList <String> exData)	
	{
		HashMap<String, String> respResult = new HashMap<String, String>();  
 		String apiName				= "DTBU_DISBURSEMENT_B2W";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String xref                 = exData.get(2) == null ? "" : exData.get(2);   
		String mnoCode              = exData.get(3) == null ? "" : exData.get(2);    
		String beneWalletType       = exData.get(4) == null ? "" : exData.get(2);   
		String beneWalletNumber     = exData.get(5) == null ? "" : exData.get(2);    
		String beneName             = exData.get(7) == null ? "" : exData.get(4);           
		String beneAddress          = exData.get(8) == null ? "" : exData.get(5);                  
		String beneMobile           = exData.get(9) == null ? "" : exData.get(6);        
		String beneEmail            = exData.get(10) == null ? "" : exData.get(7);             
		String remitterAccountNumber = exData.get(11) == null ? "" : exData.get(9); 
		String remitterName          = exData.get(12) == null ? "" : exData.get(10);         
		String remitterAddress       = exData.get(13) == null ? "" : exData.get(11);     
		String remitterCountry       = exData.get(14) == null ? "" : exData.get(12);       
		String remitterMobile        = exData.get(15) == null ? "" : exData.get(13);      
		String remitterEmail         = exData.get(16) == null ? "" : exData.get(14);         
		String txnAmount             = exData.get(17) == null ? "" : exData.get(15);              
		String sourceOfFunds         = exData.get(18) == null ? "" : exData.get(16);       
		String purposeOfFunds        = exData.get(19) == null ? "" : exData.get(17);      
		String txnDateTime           = exData.get(20) == null ? "" : exData.get(18);  
         

		
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="",xApiKey="";
			String errorDescription="",response="",addlField3="",addlField2="",addlField1="";
			String status="",serviceRef="",responseCode="",responseIdentifier="",beneCountry="",txnCurrency="";
			String narration="",responseData="",responseDescription="",reqUserId="",reqPassword="",reqChannel="";
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				reqUserId               = propMap.get("dtbuUserId") == null ? "" : propMap.get("dtbuUserId");           
				reqPassword             = propMap.get("dtbuB2Wpassword") == null ? "" : propMap.get("dtbuB2Wpassword");            
				reqChannel              = propMap.get("dtbuB2Wchannel") == null ? "WEB" : propMap.get("dtbuB2Wchannel"); 
				beneCountry             = propMap.get("dtbuB2WbeneCountry") == null ? "UG" : propMap.get("dtbuB2WbeneCountry"); 
				txnCurrency             = propMap.get("dtbuB2WtxnCurrency") == null ? "UGX" : propMap.get("dtbuB2WtxnCurrency"); 
				narration               = propMap.get("disbursementNarration") == null ? "" : propMap.get("disbursementNarration");
				addlField1              = propMap.get("addlField1") == null ? "" : propMap.get("addlField1");
				addlField2              = propMap.get("addlField2") == null ? "" : propMap.get("addlField2");
				addlField3              = propMap.get("addlField3") == null ? "" : propMap.get("addlField3");
				authToken               = propMap.get("authToken") == null ? "" : propMap.get("authToken");
				xApiKey              	= propMap.get("xApiKey") == null ? "" : propMap.get("xApiKey");
			}
			else
			{
				Logger.log("DTBU_DISBURSEMENT_B2W Api  properties not found   :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			//generate Auth Token
			/*
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			*/
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-API-Key",xApiKey);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(xref);
			reqValueList.add(reqUserId);
			reqValueList.add(reqPassword);
			reqValueList.add(reqChannel);
			reqValueList.add(mnoCode);
			reqValueList.add(beneWalletType);
			reqValueList.add(beneWalletNumber);
			reqValueList.add(beneName);
			reqValueList.add(beneAddress);
			reqValueList.add(beneCountry);
			reqValueList.add(beneMobile);
			reqValueList.add(beneEmail);
			reqValueList.add(remitterAccountNumber);
			reqValueList.add(remitterName);
			reqValueList.add(remitterAddress);
			reqValueList.add(remitterCountry);
			reqValueList.add(remitterMobile);
			reqValueList.add(remitterEmail);
			reqValueList.add(txnAmount);
			reqValueList.add(txnCurrency);
			reqValueList.add(sourceOfFunds);
			reqValueList.add(purposeOfFunds);
			reqValueList.add(txnDateTime);
		    reqValueList.add(narration); 
		    reqValueList.add(addlField1);
			reqValueList.add(addlField2);
		    reqValueList.add(addlField3); 

			api.setReqValueList(reqValueList);					
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration singleTransferReq data  
			ArrayList<String> disbursementB2WReqData = new ArrayList<String>(); 
			
			disbursementB2WReqData.add(groupId);                    //0			
			disbursementB2WReqData.add(userId);						//1
			disbursementB2WReqData.add(api.getReqMethod());			//2
			disbursementB2WReqData.add(api.getApiUrl());			//3
			disbursementB2WReqData.add(api.getRequestBody());		//4
			disbursementB2WReqData.add(mnoCode);			        //5
			disbursementB2WReqData.add(beneName);			        //6
			disbursementB2WReqData.add(beneMobile);					//7
			disbursementB2WReqData.add(beneEmail);					//8
			disbursementB2WReqData.add(beneWalletType);			    //9
			disbursementB2WReqData.add(beneWalletNumber);            //10	
			disbursementB2WReqData.add(remitterMobile);             //11
			disbursementB2WReqData.add(remitterEmail);              //12
			disbursementB2WReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //13
						
			int insertResult	= -1;
			try
			{
				insertResult = dtbCnt.insertDtbDisbursementB2W(disbursementB2WReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDtbDisbursementB2W()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbUGDisbursementB2W -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
				}
				
				if(null!=res && !"".equals(res))
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
					HashMap<String, String> resultHM = new HashMap<String, String>();
					ArrayList<String> reqData = new ArrayList<String>();
					reqData.add(res);
					try 
					{
						resultHM = trjsonp.readJSONRequestData(reqData);
						
						Logger.log("Parsed Response Map : " + resultHM, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
						
						responseData = resultHM.get("response_data") == null ? "" : resultHM.get("response_data");
						
						Logger.log("Parsed Response response_data : " + responseData, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
						
							if(responseData != null && !"".equals(responseData)) 
							{
								ArrayList<String> resData = new ArrayList<String>();
								resData.add(responseData);
								HashMap<String, String> resultRespHM = new HashMap<String, String>();

								resultRespHM            = trjsonp.readJSONRequestData(resData); // parse json into hashmap
								responseDescription		= resultRespHM.get("response_description") == null ? "" : resultRespHM.get("response_description");
								responseCode			= resultRespHM.get("response_code") == null ? "" : resultRespHM.get("response_code");
								serviceRef		        = resultRespHM.get("service_reference") == null ? "" : resultRespHM.get("service_reference");									
								
								if (null!=responseCode && !"".equalsIgnoreCase(responseCode) && (responseCode.equalsIgnoreCase("0") || responseCode.equalsIgnoreCase("200")))
								{
									apiStatus = "S";
									Logger.log("Parsed Success Response of response_data : responseDescription -"+responseDescription+", responseCode ="+responseCode+" ,serviceReference= "+serviceRef , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
									respResult.put("apiStatus",apiStatus);
									respResult.put("responseDescription",responseDescription);
									respResult.put("responseCode",responseCode);
									respResult.put("serviceReference",serviceRef);
								}
								else
								{
									errorCode = responseCode;
									errorDescription = resultHM.get("Error Description") == null ? "" : resultHM.get("Error Description") ;
									
									respResult.put("apiStatus", apiStatus);
									respResult.put("errorCode", errorCode);
									respResult.put("errorDescription", errorDescription);
								}

							}
							else
							{
								Logger.log("dtbUGDisbursementB2W responseData is Empty  : " + responseData , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
								respResult.put("apiStatus", apiStatus);
								respResult.put("errorDescription", "Empty Response Receive");
							}
							
					}
					catch(Throwable t)
					{
						Logger.log("dtbUGDisbursementB2W Response- Error in reading Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
				}
		   }			
			
				int updateResult = -1;
				if(null != res && !"".equals(res))
				{	 
					disbursementB2WReqData = new ArrayList<String>();
					
					disbursementB2WReqData.add(groupId);			//0
					disbursementB2WReqData.add(userId);   			//1
					disbursementB2WReqData.add(""+insertResult); 	//2
					disbursementB2WReqData.add(res);				//3
					disbursementB2WReqData.add(apiStatus);			//4
					disbursementB2WReqData.add(serviceRef);			//5
					disbursementB2WReqData.add(errorCode);			//6
					disbursementB2WReqData.add(errorDescription);	//7
					disbursementB2WReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));   //8		
					try
					{
						updateResult = dtbCnt.updateDtbDisbursementB2W(disbursementB2WReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDtbDisbursementB2W- Error while calling updateDtbDisbursementB2W exrateData : " + disbursementB2WReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult for updateDtbDisbursementB2W :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		
		else
		{
			Logger.log("dtbUGDisbursementB2W Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbUGDisbursementB2W Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		return respResult;
	}
	
	public HashMap<String, String> dtbUGQueryAccount(ArrayList <String> exData) 
	{
	
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName             = "DTBU_QUERY_ACCOUNT"; 
		String apiStatus              = "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String xref                 = exData.get(2) == null ? "" : exData.get(2);               
		String accountNumber        = exData.get(3) == null ? "" : exData.get(3);   
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "", username="",authToken="",reqUserId="",reqPassword="",reqChannel="",xApiKey="";
			String responseCode= "", errorDescription="",errorCode="",branchCode = "",status="", customerName= "", accType= "", accStat= "", acyAvailableBal= "";

			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				reqUserId               = propMap.get("dtbuQueryUserId") == null ? "" : propMap.get("dtbuQueryUserId");           
				reqPassword             = propMap.get("dtbuQuerypassword") == null ? "" : propMap.get("dtbuQuerypassword");            
				reqChannel              = propMap.get("dtbuQuerychannel") == null ? "WEB" : propMap.get("dtbuQuerychannel"); 
				authToken               = propMap.get("authToken") == null ? "" : propMap.get("authToken");
				xApiKey              	= propMap.get("xApiKey") == null ? "" : propMap.get("xApiKey");
			}
			else
			{
				Logger.log("dtbUGQueryAccount   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
		
			//generate Auth Token
			/*
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			*/
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			reqPropertyMap.put("X-API-Key",xApiKey);
			
			api.setReqPropertyMap(reqPropertyMap);	

			//requestBody
            ArrayList<String> reqValueList = new ArrayList<String>();
            reqValueList.add(xref);
			reqValueList.add(reqUserId);
			reqValueList.add(reqPassword);
			reqValueList.add(reqChannel);
			reqValueList.add(accountNumber);
						
			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
						
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data  
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(api.getReqMethod());//2
			exrateData.add(api.getApiUrl());//3
			exrateData.add(api.getRequestBody());//4
			exrateData.add(accountNumber);//5
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //6
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDTBUGQueryAccount(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDTBUGQueryAccount()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbUGQueryAccount -  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					responseCode     = resultHM.get("responseCode")     == null ? "" : resultHM.get("responseCode");
					status           = resultHM.get("status")           == null ? "" : resultHM.get("status");

					if ("200".equals(responseCode))
					{
						apiStatus = "S";
					} 
					else
					{
						apiStatus = "F";
					    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						errorCode			=  responseCode;
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", apiStatus);
					respResult.put("accountNumber", accountNumber);
					respResult.put("errorCode", errorCode);
					respResult.put("errorDescription", errorDescription);
					respResult.put("status", status);
					
				}
				else
				{
					Logger.log("dtbUGQueryAccount API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				int updateResult = -1;
	
				if(null != res && !"".equals(res))
				{	 
					exrateData = new ArrayList<String>();
					exrateData.add(groupId);			//0
					exrateData.add(userId);   			//1
					exrateData.add(""+insertResult);	//2//dtbId
					exrateData.add(res);				//3
					exrateData.add(apiStatus);			//4
					exrateData.add(errorCode);	        //5
					exrateData.add(errorDescription);	//6
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					
					try
					{
						updateResult = dtbCnt.updateDTBUGQueryAccount(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDTBUGQueryAccount- Error while calling updateCreateTransaction exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbUGQueryAccount Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbUGQueryAccount Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}

	public HashMap<String, String> dtbIFTChargeIntegrationReceiveFlowV1(ArrayList <String> exData) 
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 
		
		String apiName             = "DTB_IFT_RECEIVE_FLOW";
		String status              = "F";
		String groupId             = exData.get(0)  == null ? "" : exData.get(0);
		String userId              = exData.get(1)  == null ? "" : exData.get(1);
		String externalReference   = exData.get(2)  == null ? "" : exData.get(2);
		String transactionDate     = exData.get(3) == null ? "" : exData.get(3);
		String creditAccount       = exData.get(4) == null ? "" : exData.get(4);
		String creditAmount        = exData.get(5)  == null ? "" : exData.get(5);
		String creditBranch        = exData.get(6)  == null ? "" : exData.get(6);
		String txnChargeAmount     = exData.get(7)  == null ? "" : exData.get(7);
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
	
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");
			
			api.setPostQueryParamFlag(false);
			
			HashMap<String,String> propMap = new HashMap<String,String>();
	
			String readTimeOut = "", connectionTimeOut = "",authToken="";
			String externalRef="", cbsRef="",responseCode="",errorDescription="",errorCode="",paymentStatus="";
			String debitCurrency="",creditCurrency="",source ="";
			String productCode="",chequeNo="",charges="",dtbUserId="";
			String debitAccount="",debitBranch="",feeTxnCode="",feeTaxTxnCode="";
			String iftTaxPer = "" ;
			String narration=externalReference;
			String valueDate=transactionDate;
			int decimalPlaces = 0;
			int roundUpOption= 0;
			
			LocalDateTime dateTime = LocalDateTime.now();
		    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		    valueDate = dateTime.format(outputFormatter);
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  	= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
				authToken			= propMap.get("authToken") == null ? "" : propMap.get("authToken");
				debitCurrency		= propMap.get("debitCurrency") == null ? "KES" : propMap.get("debitCurrency");
				creditCurrency		= propMap.get("creditCurrency") == null ? "KES" : propMap.get("creditCurrency");
				debitBranch			= propMap.get("iftDebitBranchRecv") == null ? "018" : propMap.get("iftDebitBranchRecv");
				source				= propMap.get("source") == null ? "XMLFIOESB" : propMap.get("source");
				debitAccount		= propMap.get("iftDebitAccountRecv") == null ? "5037811001" : propMap.get("iftDebitAccountRecv");
				productCode			= propMap.get("iftReceiveProductCode") == null ? "DBBC" : propMap.get("iftReceiveProductCode");
				dtbUserId			= propMap.get("dtbUserId") == null ? "XMLFIOESBUSR" : propMap.get("dtbUserId");
				chequeNo			= propMap.get("chequeNo") == null ? "" : propMap.get("chequeNo");
				charges				= propMap.get("charges") == null ? "" : propMap.get("charges");
				feeTxnCode			= propMap.get("IFT_FEE_TXN_CODE") == null ? "" : propMap.get("IFT_FEE_TXN_CODE");
				feeTaxTxnCode		= propMap.get("IFT_FEE_TAX_TXN_CODE") == null ? "" : propMap.get("IFT_FEE_TAX_TXN_CODE");
				iftTaxPer    		= propMap.get("IFT_TAX_PERCENTAGE") == null ? "15" : propMap.get("IFT_TAX_PERCENTAGE");
				decimalPlaces 		= propMap.get("NoOfDecimal") == null ? 2 : Integer.parseInt(propMap.get("NoOfDecimal"));
				roundUpOption 		= propMap.get("RoundUpOption") == null ? 4 : Integer.parseInt(propMap.get("RoundUpOption"));
			}
			else
			{
				Logger.log("dtbIFTChargeIntegrationReceiveFlow   Api  properties not found  for userId  :", ".java", apiName, null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			
			RoundingMode roundingMode 		= RoundingMode.valueOf(roundUpOption);
			BigDecimal creditAmountBD 		= new BigDecimal(creditAmount).setScale(decimalPlaces,roundingMode);
			BigDecimal txnChargeAmountBD 	= new BigDecimal(txnChargeAmount).setScale(decimalPlaces, roundingMode);
			BigDecimal txnTaxAmountBD 		= new BigDecimal(0.00);
		
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			double txnTaxAmount=0.0;
			
			if (null != txnChargeAmount && !"".equalsIgnoreCase(txnChargeAmount))
			{
				double chargeAmount 	= Double.parseDouble(txnChargeAmount);
				
				double iftTaxPerDouble 	= Double.parseDouble(iftTaxPer);
				
				if (chargeAmount > 0)
				{
					txnTaxAmount = Math.round(((chargeAmount / 100) * iftTaxPerDouble) * 100000.0) / 100000.0;
				}
				else
				{
					txnTaxAmount =0.00;
				}
				
				txnTaxAmountBD 		= new BigDecimal(txnTaxAmount).setScale(decimalPlaces, roundingMode);
			}

			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(externalReference);      // 0
			reqValueList.add(debitCurrency);          // 1
			reqValueList.add(creditCurrency);         // 2
			reqValueList.add(""+creditAmountBD);      // 3
			reqValueList.add(debitBranch);            // 4
			reqValueList.add(creditBranch);           // 5
			reqValueList.add(valueDate);              // 6
			reqValueList.add(source);                 // 7
			reqValueList.add(dtbUserId);              // 8
			reqValueList.add(transactionDate);        // 9
			reqValueList.add(narration);              // 10
			reqValueList.add(debitAccount);           // 11
			reqValueList.add(creditAccount);          // 12
			reqValueList.add(productCode);            // 13
			reqValueList.add(chequeNo);               // 14
			reqValueList.add(feeTxnCode);             // 15
			reqValueList.add(""+txnChargeAmountBD);   // 16
			reqValueList.add(feeTaxTxnCode);          // 17
			reqValueList.add(""+txnTaxAmountBD);      // 18

			api.setReqValueList(reqValueList);			
								
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
				
			// insert integration Experian data   
			ArrayList<String> exrateData = new ArrayList<String>(); 
			
			exrateData.add(groupId);//0			
			exrateData.add(userId);	//1
			exrateData.add(debitCurrency);//2
			exrateData.add(creditCurrency);//3
			exrateData.add(creditAmount);//4
			exrateData.add(debitBranch);//5
		    exrateData.add(creditBranch);//6
			exrateData.add(api.getRequestBody());//7
			exrateData.add(status);	//8
			exrateData.add(externalReference);	//9
			exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //10
			exrateData.add(api.getReqMethod());//11
			exrateData.add(api.getApiUrl());//12
						
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertIFTCreateTransaction(exrateData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertCreateTransaction()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
						
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("dtbIFTChargeIntegrationReceiveFlow-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log(apiName+"Error in calling json parser", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					
					Logger.log(apiName+" parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
					
					responseCode	= resultHM.get("responseCode") == null ? "" : resultHM.get("responseCode");
					paymentStatus	= resultHM.get("status") == null ? "" : resultHM.get("status");
					if ("200".equals(responseCode)) 
					{
					    status = "S";
					    externalRef 	= resultHM.get("externalRef") == null ? "" : resultHM.get("externalRef");
						cbsRef	        = resultHM.get("cbsRef") == null ? "" : resultHM.get("cbsRef");
					} 
					else 
					{
					    status = "F";
					    errorDescription 	=  resultHM.get("errorDescription") == null ? "" : resultHM.get("errorDescription") ;
						errorCode			=  responseCode;
					}
								
					//return Hashmap
					respResult.put("apiCallFlag",api.getIntgCallFlag());
					respResult.put("apiStatus", status);
					respResult.put("externalRef", externalRef);
					respResult.put("cbsRef", cbsRef);
					respResult.put("errorCode", errorCode);
					respResult.put("responseCode", responseCode);
					respResult.put("errorDescription", errorDescription);
					respResult.put("status", paymentStatus);
				}
				else
				{
					Logger.log("dtbIFTChargeIntegrationReceiveFlow API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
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
					exrateData.add(cbsRef);				//5 
					exrateData.add(errorDescription);	//6
					exrateData.add(errorCode);			//7 
					exrateData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//8
					
					try
					{
						updateResult = dtbCnt.updateIFTCreateTransaction(exrateData);
					}
					catch(Throwable t)
					{
						Logger.log("updatecreateTransactionWC- Error while calling updateCreateTransaction exrateData : " + exrateData, "SwiftXIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
		}	
		else
		{
			Logger.log("dtbIFTChargeIntegrationReceiveFlow Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		
		Logger.log("dtbIFTChargeIntegrationReceiveFlow Integration final Response : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}
	
	public HashMap<String,String> dtbIPRSIntegration(ArrayList <String> exData)
	{
		HashMap<String, String> respResult = new HashMap<String, String>(); 	
		String apiName				= "DTB_IPRS";
		String apiStatus 			= "F";
		String groupId				= exData.get(0) == null ? "" : exData.get(0);
		String userId				= exData.get(1) == null ? "" : exData.get(1);
		String idNumber	    		= exData.get(2) == null ? "" : exData.get(2); //Id_Number
		String serialNumber		    = exData.get(3) == null ? "" : exData.get(3); //Serial_Number
		String passportNumber		    = exData.get(4) == null ? "" : exData.get(4); //Passport_Number
		String res 					= "";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		if("Y".equals(api.getIntgCallFlag()) )
		{
			api.setReqMethod("POST");	
			api.setPostQueryParamFlag(false);
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			String readTimeOut = "", connectionTimeOut = "",authToken="",errorCode="", errorMessage="";
			String errorDescription="", response = "",responseCode="";
			String respEnvelope="",respBody="",getDataByIdCardResponse="",getDataByIdCardResult="", status="";
			String errorOcurred="", citizenship="", clan="", dateOfBirth="", dateOfDeath="", ethnicGroup="", family="", fingerprint="", firstName="", gender="", occupation="", otherName="", photo="", pin="", placeOfBirth="", placeOfDeath="", placeOfLive="", signature="", surname="", dateOfIssue="", regOffice="";
			
			try
			{
				propMap = dtbCnt.getApiPropDetails(api.getGroupId(),propApiName);
			}
			catch(Throwable t)
			{	
				Logger.log( apiName+ " Error in getApiPropDetails() ", "DTBIntegration.java", apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 		= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("DtbIPRS   Api  properties not found  for userId  :", "DTBIntegration.java", apiName, null, Logger.DEBUG, groupId);
			}
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));
			//generate Auth Token
			try
			{
				authToken = generateAuthToken(groupId,propMap);				
			}
			catch (Throwable t) 
			{
				Logger.log(apiName+"4003 Error getting authToken ()  ", "DTBIntegration.java",apiName, t, Logger.CRITICAL, api.getGroupId());
			}
			Logger.log("authorizationToken :"+authToken, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			
			//RequestProperty
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "Fable ORP/1.0.0");
			reqPropertyMap.put("Authorization", "Bearer "+authToken);
			api.setReqPropertyMap(reqPropertyMap);
			
			//requestBody
			ArrayList<String> reqValueList = new ArrayList<String>();
			reqValueList.add(idNumber);	//0
			reqValueList.add(serialNumber); //1
			reqValueList.add(passportNumber); //2
			
			api.setReqValueList(reqValueList);			
			
			api.setRequestBodyData();
			
			Logger.log(apiName+" getURl() :" + api.getApiUrl()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			Logger.log(apiName+" getRequestBody() :" + api.getRequestBody()+":", "DTBIntegration.java", apiName, null, Logger.CONF,groupId);
			
			// insert IPRS integration data  
			ArrayList<String> IPRSReqData = new ArrayList<String>(); 
			IPRSReqData.add(groupId);//0			
			IPRSReqData.add(userId);	//1
			IPRSReqData.add(api.getReqMethod());//2
			IPRSReqData.add(api.getApiUrl());//3
			IPRSReqData.add(api.getRequestBody());//4
			IPRSReqData.add(idNumber);//5
			IPRSReqData.add(serialNumber);	//6
			IPRSReqData.add(passportNumber);	//7
			IPRSReqData.add(apiName);	//8
			IPRSReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //9
			
			int insertResult	= -1;
			
			try
			{
				insertResult = dtbCnt.insertDtbIPRS(IPRSReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertDtbIPRS()", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
			}
			
			Logger.log(apiName+"-"+userId+",insertResult:"+insertResult, "DTBIntegration.java", apiName, null, Logger.INFO, groupId);
			if(insertResult>0)
			{
				if("N".equals(api.getStopFlag()))
				{
					res = api.executeApi();
					Logger.log("res :" + res, "DTBIntegration.java", apiName,null, Logger.INFO,groupId);
				}
				else
				{
					Logger.log("DtbIPRS-  stopped : " + api.toString() , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);	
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
						Logger.log("Parsed Response : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);									
																							
						if (resultHM.containsKey("Envelope"))
						{
							respEnvelope =  resultHM.get("Envelope") == null ? "" : resultHM.get("Envelope");
							
							if (null != respEnvelope && !"".equalsIgnoreCase(respEnvelope))
							{
								reqData = new ArrayList<String>();
								reqData.add(respEnvelope);
								Map<String, String> resultHM1 	= trjsonp.readJSONRequestData(reqData);
								respBody =  resultHM1.get("Body") == null ? "" : resultHM1.get("Body") ;
							}
							
							if (null != respBody && !"".equalsIgnoreCase(respBody))
							{
								reqData = new ArrayList<String>();
								reqData.add(respBody);
								Map<String, String> resultHM2 	= trjsonp.readJSONRequestData(reqData);	
								getDataByIdCardResponse 		=  resultHM2.get("GetDataByIdCardResponse") == null ? "" : resultHM2.get("GetDataByIdCardResponse") ;	
							}
							
							if (null != getDataByIdCardResponse && !"".equalsIgnoreCase(getDataByIdCardResponse))
							{
								reqData = new ArrayList<String>();
								reqData.add(getDataByIdCardResponse);
								Map<String, String> resultHM3 	= trjsonp.readJSONRequestData(reqData);	
								getDataByIdCardResult 			= resultHM3.get("GetDataByIdCardResult") == null ? "" : resultHM3.get("GetDataByIdCardResult") ;
							}
							
							if (null != getDataByIdCardResult && !"".equalsIgnoreCase(getDataByIdCardResult))
							{
								reqData = new ArrayList<String>();
								reqData.add(getDataByIdCardResult);
								Map<String, String> iprsResponseMap = trjsonp.readJSONRequestData(reqData);	
								
								if (null !=iprsResponseMap && iprsResponseMap.size()>0)
								{
									apiStatus			= "S";
									citizenship    		= iprsResponseMap.get("Citizenship") == null ? "" : iprsResponseMap.get("Citizenship");
									clan     			= iprsResponseMap.get("Clan") == null ? "" : iprsResponseMap.get("Clan");
									dateOfBirth     	= iprsResponseMap.get("Date_of_Birth") == null ? "" : iprsResponseMap.get("Date_of_Birth");
									dateOfDeath     	= iprsResponseMap.get("Date_of_Death") == null ? "" : iprsResponseMap.get("Date_of_Death");
									ethnicGroup     	= iprsResponseMap.get("Ethnic_Group") == null ? "" : iprsResponseMap.get("Ethnic_Group");
									family     			= iprsResponseMap.get("Family") == null ? "" : iprsResponseMap.get("Family");
									firstName     		= iprsResponseMap.get("First_Name") == null ? "" : iprsResponseMap.get("First_Name");
									gender     			= iprsResponseMap.get("Gender") == null ? "" : iprsResponseMap.get("Gender");
									idNumber     		= iprsResponseMap.get("ID_Number") == null ? "" : iprsResponseMap.get("ID_Number");
									occupation     		= iprsResponseMap.get("Occupation") == null ? "" : iprsResponseMap.get("Occupation");
									otherName     		= iprsResponseMap.get("Other_Name") == null ? "" : iprsResponseMap.get("Other_Name");
									pin     			= iprsResponseMap.get("Pin") == null ? "" : iprsResponseMap.get("Pin");
									placeOfBirth    	= iprsResponseMap.get("Place_of_Birth") == null ? "" : iprsResponseMap.get("Place_of_Birth");
									placeOfDeath     	= iprsResponseMap.get("Place_of_Death") == null ? "" : iprsResponseMap.get("Place_of_Death");
									placeOfLive     	= iprsResponseMap.get("Place_of_Live") == null ? "" : iprsResponseMap.get("Place_of_Live");
									signature     		= iprsResponseMap.get("Signature") == null ? "" : iprsResponseMap.get("Signature");
									surname     		= iprsResponseMap.get("Surname") == null ? "" : iprsResponseMap.get("Surname");
									dateOfIssue     	= iprsResponseMap.get("Date_of_Issue") == null ? "" : iprsResponseMap.get("Date_of_Issue");
									regOffice     		= iprsResponseMap.get("RegOffice") == null ? "" : iprsResponseMap.get("RegOffice");
									serialNumber     	= iprsResponseMap.get("Serial_Number") == null ? "" : iprsResponseMap.get("Serial_Number");
								
									//map
									respResult.put("citizenship", citizenship);
									respResult.put("clan", clan);
									respResult.put("dateOfBirth", dateOfBirth);
									respResult.put("dateOfDeath", dateOfDeath);
									respResult.put("ethnicGroup", ethnicGroup);
									respResult.put("family", family);
									respResult.put("firstName", firstName);
									respResult.put("gender", gender);
									respResult.put("idNumber", idNumber);
									respResult.put("occupation", occupation);
									respResult.put("otherName", otherName);
									respResult.put("pin", pin);
									respResult.put("placeOfBirth", placeOfBirth);
									respResult.put("placeOfDeath", placeOfDeath);
									respResult.put("placeOfLive", placeOfLive);
									respResult.put("signature", signature);
									respResult.put("surname", surname);
									respResult.put("dateOfIssue", dateOfIssue);
									respResult.put("regOffice", regOffice);
									respResult.put("serialNumber", serialNumber);
									respResult.put("apiCallFlag",api.getIntgCallFlag());
									respResult.put("responseCode", responseCode);
		                            respResult.put("apiStatus", apiStatus);
								}
							}
						}
						else 
						{
							//failed status
							apiStatus = "F";
							errorCode 			=  resultHM.get("Error_Code") == null ? "" : resultHM.get("Error_Code") ;
							errorMessage 		=  resultHM.get("Error_Message") == null ? "" : resultHM.get("Error_Message") ;
							
							//return Hashmap
							respResult.put("apiCallFlag",api.getIntgCallFlag());
							respResult.put("errorCode", errorCode);                
							respResult.put("errorMessage", errorMessage);
							respResult.put("apiStatus", apiStatus); 
						}
					}
					catch(Throwable t)
					{
						Logger.log("DtbIPRS Response- Error in read Error Response", "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
					Logger.log("DtbIPRS parsedResponse : " + resultHM , "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				else {
					//Empty Response Received from DtbQueryCustomerByID API
					Logger.log("DtbIPRS API Response Blank: " + res, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
				}
				
				//respResult.put("status", status);
				respResult.put("apiStatus", apiStatus);
				
				int updateResult = -1;
				if(null != res && !"".equals(res))
				{	 
					IPRSReqData = new ArrayList<String>();
					IPRSReqData.add(groupId);					   // 0
					IPRSReqData.add(userId);   					   // 1
					IPRSReqData.add(""+insertResult);   		   // 2
					IPRSReqData.add(res);						   // 3
					IPRSReqData.add(apiStatus);					   // 4
					IPRSReqData.add(errorCode);			   		// 5
					IPRSReqData.add(errorMessage);				// 6
					IPRSReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//7
					try
					{
						updateResult = dtbCnt.updateDtbIPRS(IPRSReqData);
					}
					catch(Throwable t)
					{
						Logger.log("updateDtbIPRS- Error while calling updateDtbIPRS exrateData : " + IPRSReqData, "DTBIntegration.java", apiName, t, Logger.CRITICAL, groupId);
					}
				}
				Logger.log("updateResult :" + updateResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
			}
			else {
				Logger.log(apiName+ "Error while insertDtbIPRS(), response received as -1", "DTBIntegration.java", apiName,null,Logger.CRITICAL, groupId);
			}
		}	
		else
		{
			Logger.log("updateDtbIPRS Integration is stopped due to issues " + api.toString() ,"DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		}	
		Logger.log("DtbIPRS Integration final feeResponse : " + respResult, "DTBIntegration.java", apiName, null, Logger.INFO,groupId);
		
		return respResult;
	}	
}

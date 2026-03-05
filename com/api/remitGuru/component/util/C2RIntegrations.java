package com.api.remitGuru.component.util;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.webapi.entity.C2RCRNDataRequestDTO;

public class C2RIntegrations {
	public Map<String, String> generateAccessToken(C2RCRNDataRequestDTO requestDto) 
	{
		String apiname = "GENERATE_ACCESS_TOKEN", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", client_id = "", client_secret = "", access_token = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler generateAccessToken : " + api.toString() + "\n apiname : " + apiname, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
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
				Logger.log( "4003 Error in getApiPropDetails() generateAccessToken : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				client_id			= propMap.get("Client_id")			== null ? "" : propMap.get("Client_id");
				client_secret		= propMap.get("Client_secret")		== null ? "" : propMap.get("Client_secret");
			}
			else
			{
				Logger.log( "Api  properties not found for generateAccessToken : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			if(!"".equals(requestDto.getClient_id() == null ? "" : requestDto.getClient_id()))
				client_id = requestDto.getClient_id();
			
			if(!"".equals(requestDto.getClient_secret() == null ? "" : requestDto.getClient_secret()))
				client_secret = requestDto.getClient_secret();
			
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut ,"C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/x-www-form-urlencoded");
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			reqValueList.add(client_id);
			reqValueList.add(client_secret);		
			
			api.setReqValueList(reqValueList);
			
			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.toString(), "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());
						
			api.setRequestBodyData();
			
			Logger.log("getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
			intgCntrl = new IntegrationsController();
			ArrayList apiData 	= new ArrayList();
			
			apiData.add(requestDto.getGroupId());		//0
			apiData.add(requestDto.getCrnNumber());		//userId createdBy 1
			apiData.add(apiname); 						//requestType 2
			apiData.add(api.getRequestBody());			//apiRequest 3
			apiData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
			apiData.add(""); 							//userId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertCrnAccDetails(apiData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCrnAccDetails for api " + apiname , "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try
				{
					com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
					
					Map tempRespMap = new HashMap();
					ArrayList reqData = new ArrayList();
					reqData.add(res);
					
					tempRespMap = trjsonp.readJSONRequestData(reqData);
					
					access_token = (String)tempRespMap.get("access_token") == null ? "" : (String)tempRespMap.get("access_token");
					
					if(!"".equals(access_token))
						status = "S";
					else
						status = "F";
					
					respMap.put("status", status);
					respMap.put("access_token", access_token);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				apiData.add(""+insertResult); 	//6
				apiData.add(res);		//7
				apiData.add(status);	//8
							
				int updateResult = -1;

				try
				{
					updateResult = intgCntrl.updateCrnAccDetails(apiData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCrnAccDetails for api " + apiname, "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> getCRNDetails(C2RCRNDataRequestDTO requestDto) 
	{
		String apiname = "CRN_DETAILS", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", client_id = "", client_secret = "", access_token = "", encryptedRequest = "", enc_key = "", sourceappcode = "", action_type = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
				
		APIHandler api = new APIHandler(requestDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler getCRNDetails : " + api.toString() + "\n apiname : " + apiname, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());
		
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
				Logger.log( "4003 Error in getApiPropDetails() getCRNDetails : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				client_id			= propMap.get("Client_id")			== null ? "" : propMap.get("Client_id");
				client_secret		= propMap.get("Client_secret")		== null ? "" : propMap.get("Client_secret");
				enc_key				= propMap.get("enc_key")			== null ? "" : propMap.get("enc_key");
				sourceappcode		= propMap.get("sourceappcode")		== null ? "" : propMap.get("sourceappcode");
				action_type			= propMap.get("action_type")		== null ? "" : propMap.get("action_type");
			}
			else
			{
				Logger.log( "Api  properties not found for getCRNDetails : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
			}
			
			Map<String, String> accessTokenMap = new HashMap<String, String>();
			
			try
			{
				requestDto.setClient_id(client_id);
				requestDto.setClient_secret(client_secret);
				requestDto.setEnc_key(enc_key);
				
				accessTokenMap = generateAccessToken(requestDto);
				
				if(null != accessTokenMap && accessTokenMap.size() > -1)
					access_token = accessTokenMap.get("access_token") == null ? "" : accessTokenMap.get("access_token");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling getCRNDetails : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n access_token : " + access_token ,"C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Authorization", "Bearer " + access_token);
			reqPropertyMap.put("Content-Type", "application/xml");
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			SecureRandom digi1 = new SecureRandom();
			int uniID1 = digi1.nextInt(10000);
			String uniqueId1 = String.valueOf(uniID1);	
			
			reqValueList.add(sourceappcode);
			reqValueList.add(uniqueId1);
			reqValueList.add(action_type);
			reqValueList.add(requestDto.getCrnNumber());		
			
			api.setReqValueList(reqValueList);
					
			api.setRequestBodyData();

			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.getRequestBody(), "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());

			intgCntrl = new IntegrationsController();
			ArrayList apiData 	= new ArrayList();
			
			apiData.add(requestDto.getGroupId());		//0
			apiData.add(requestDto.getCrnNumber());		//userId createdBy 1
			apiData.add(apiname); 						//requestType 2
			apiData.add(api.getRequestBody());			//apiRequest 3
			apiData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
			apiData.add(requestDto.getUserId() == null ? "" : requestDto.getUserId()); 	//userId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertCrnAccDetails(apiData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCrnAccDetails for api " + apiname , "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
							
			try
			{
				encryptedRequest = CryptoUtils.encryptData(api.getRequestBody(), enc_key, requestDto.getGroupId());
				encryptedRequest = encryptedRequest.trim();
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling encryptData for api " + apiname , "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
			}
			
			api.setRequestBody(encryptedRequest);
						
			Logger.log("encrypted getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());
			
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
			
			String address1 = "", address2 = "", address3 = "", city = "", state = "", country = "", zip = "", title = "", first_name = "", middle_name = "", last_name = "", date_of_birth = "", Gender = "", phone1 = "", pref_email_id = "", pref_mobile = "", error_flag = "", message = "", accountNumber = "", CRN_Status_code = "", accountNumberList = "", bankAcctStatusCodeList = "";
			
			String language = SQLRepository.getDBLanguage(requestDto.getGroupId()); 
			
			if(null != res && !"".equals(res))
			{
				try 
				{
					res = CryptoUtils.decryptData(res.trim(), enc_key, requestDto.getGroupId());
					res = res.trim();
				} 
				catch(Throwable t)
				{
					Logger.log("Error while calling decryptData for api " + apiname , "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				try
				{
					HashMap<String, Object> xmlMap = new XmlParser().parseXML(res);	
					
					if(res.indexOf("first_name") > -1)
					{
						HashMap<String,Object> CRNResponse = null;
						
						if(null != xmlMap.get("Response") && !"".equals((""+xmlMap.get("Response")).trim()))
							CRNResponse = (HashMap<String,Object>)xmlMap.get("Response");	
						
						if(null != CRNResponse)
						{
							HashMap<String,Object> CRNDetails		= null;
							HashMap<String,Object> party_address	= null;
							HashMap<String,Object> party_apac_dtls	= null;
							HashMap<String,Object> contact_details	= null;
							HashMap<String,Object> request_status	= null;
							HashMap<String,Object> Crn_Details		= null;
							
							if(null != CRNResponse.get("Crn_Details") && !"".equals((""+CRNResponse.get("Crn_Details")).trim()))
								Crn_Details		= (HashMap<String,Object>)CRNResponse.get("Crn_Details");
							
							if(null != CRNResponse.get("party_demographic") && !"".equals((""+CRNResponse.get("party_demographic")).trim()))
								CRNDetails		= (HashMap<String,Object>)CRNResponse.get("party_demographic");
														
							if(null != CRNResponse.get("party_address") && !"".equals((""+CRNResponse.get("party_address")).trim()))
								party_address	= (HashMap<String,Object>)CRNResponse.get("party_address");
							
							if(null != CRNResponse.get("contact_details") && !"".equals((""+CRNResponse.get("contact_details")).trim()))
								contact_details	= (HashMap<String,Object>)CRNResponse.get("contact_details");
							
							if(null != CRNResponse.get("request_status") && !"".equals((""+CRNResponse.get("request_status")).trim()))
								request_status	= (HashMap<String,Object>)CRNResponse.get("request_status");							
							
							if(null != CRNResponse.get("party_apac_dtls") && !"".equals((""+CRNResponse.get("party_apac_dtls")).trim()))
								party_apac_dtls	= (HashMap<String,Object>)CRNResponse.get("party_apac_dtls");
							
							if(null != request_status && request_status.size() > -1)
							{
								error_flag = (String) request_status.get("error_flag")	== null ? "" : (String) request_status.get("error_flag");
							}
							
							if(null != Crn_Details && Crn_Details.size() > -1)
								CRN_Status_code = ((String)Crn_Details.get("CRN_Status_code") == null ? "" : (String)Crn_Details.get("CRN_Status_code")).trim();
							
							if("".equals(CRN_Status_code) || "S".equalsIgnoreCase(CRN_Status_code) || "Success".equalsIgnoreCase(CRN_Status_code) || "active".equalsIgnoreCase(CRN_Status_code))
							{
								if(null != CRNDetails && CRNDetails.size() > -1)
								{
									title 			= (String) CRNDetails.get("title")			== null ? "" : (String) CRNDetails.get("title");
									first_name 		= (String) CRNDetails.get("first_name")		== null ? "" : (String) CRNDetails.get("first_name");
									middle_name 	= (String) CRNDetails.get("middle_name")	== null ? "" : (String) CRNDetails.get("middle_name");
									last_name 		= (String) CRNDetails.get("last_name")		== null ? "" : (String) CRNDetails.get("last_name");
									date_of_birth 	= (String) CRNDetails.get("date_of_birth")	== null ? "" : (String) CRNDetails.get("date_of_birth");
									Gender 			= (String) CRNDetails.get("Gender")			== null ? "" : (String) CRNDetails.get("Gender");
									  
									if(!"".equals(date_of_birth))
									{
										try 
										{
											java.util.Date date = new Date(date_of_birth);
											SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
											date_of_birth = formatter.format(date);
										} 
										catch (Throwable t) 
										{
											Logger.log("Error while formatting dob : " + date_of_birth + " for api " + apiname, "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
										}
									}
									
									//Logger.log("first_name : "+first_name + "  " + middle_name + "  " + last_name + "\n date_of_birth : " + date_of_birth + "\n Gender : " + Gender , "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
								}
								
								if(null != party_address && party_address.size() > -1)
								{
									address1	= (String) party_address.get("address1")	== null ? "" : (String) party_address.get("address1");
									address2	= (String) party_address.get("address2")	== null ? "" : (String) party_address.get("address2");
									address3	= (String) party_address.get("address3")	== null ? "" : (String) party_address.get("address3");
									city		= (String) party_address.get("city")		== null ? "" : (String) party_address.get("city");
									state		= (String) party_address.get("state")		== null ? "" : (String) party_address.get("state");
									country		= (String) party_address.get("country")		== null ? "" : (String) party_address.get("country");
									zip			= (String) party_address.get("zip")			== null ? "" : (String) party_address.get("zip");
									
									//Logger.log("address1 : "+address1 + "  " + address2 + "  " + address2 + "\n address3 : " + address3 + "\n city : " + city, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
								}
								
								if(null != contact_details && contact_details.size() > -1)
								{			    
								    phone1			= (String) contact_details.get("phone1")		== null ? "" : (String) contact_details.get("phone1");
								    pref_email_id	= (String) contact_details.get("pref_email_id")	== null ? "" : (String) contact_details.get("pref_email_id");
								    pref_mobile		= (String) contact_details.get("pref_mobile")	== null ? "" : (String) contact_details.get("pref_mobile");
									
								   // Logger.log("phone1 : "+phone1 + "\n pref_mobile : " + pref_mobile + "\n pref_email_id : " + pref_email_id, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, requestDto.getGroupId());
								}
								
								ArrayList apacList = new ArrayList();
								
								if(null != party_apac_dtls && party_apac_dtls.size() > -1)
								{
									try
									{
										if(null != party_apac_dtls.get("Apac_Dtls") && !"".equals((""+party_apac_dtls.get("Apac_Dtls")).trim()) && (""+party_apac_dtls.get("Apac_Dtls")).startsWith("["))
										{
											apacList = (ArrayList) party_apac_dtls.get("Apac_Dtls");
											
											Map<String, String> apacList1 = new HashMap<String, String>();
											
											for (int i = 0; i < apacList.size(); i++) 
											{
												apacList1 = (Map<String, String>) apacList.get(i);
												
												accountNumber = (String.valueOf(apacList1.get("Apac"))	== null ? "" : String.valueOf(apacList1.get("Apac"))).trim();
												
												if("Y".equalsIgnoreCase(requestDto.getBankAcctStatusCode() == null ? "" : requestDto.getBankAcctStatusCode()) && !"".equals(accountNumber))
												{
													C2RCRNDataRequestDTO kotakAccountEnquiryReqDto = new C2RCRNDataRequestDTO();
													
													kotakAccountEnquiryReqDto.setGroupId(requestDto.getGroupId());
													kotakAccountEnquiryReqDto.setAccountNo(accountNumber);
													
													HashMap<String, String> accDtlsMap = (HashMap<String, String>) getAccEnquiryDetails(kotakAccountEnquiryReqDto);
													
													if(null != accDtlsMap && accDtlsMap.size() > -1)
													{
														if(!"".equals((accDtlsMap.get("BankAcctStatusCode") == null ? "" : accDtlsMap.get("BankAcctStatusCode")).trim()) && "A,I,F,".indexOf((accDtlsMap.get("BankAcctStatusCode") == null ? "" : accDtlsMap.get("BankAcctStatusCode")).trim()+",") > -1)
														{
															status = "S";
															message = "Valid CRN";
														}
														
														accountNumberList += accountNumber+"~";
														bankAcctStatusCodeList += (accDtlsMap.get("BankAcctStatusCode") == null ? "" : accDtlsMap.get("BankAcctStatusCode")).trim()+"~";
													}
													else if(!"S".equals(status))
													{
														status = "F";
														message = "Error in getting account details";
													}
												}
											}
										}
										else
										{
											HashMap<String,Object> Apac_Dtls = null;
											
											if(null != party_apac_dtls.get("Apac_Dtls") && !"".equals((""+party_apac_dtls.get("Apac_Dtls")).trim()))									
												Apac_Dtls = (HashMap<String,Object>)party_apac_dtls.get("Apac_Dtls");
											
											if(null != Apac_Dtls.get("Apac") && !"".equals((""+Apac_Dtls.get("Apac")).trim()))
												accountNumber = ((String) Apac_Dtls.get("Apac") == null ? "" : (String) Apac_Dtls.get("Apac")).trim();
											
											if("Y".equalsIgnoreCase(requestDto.getBankAcctStatusCode() == null ? "" : requestDto.getBankAcctStatusCode()) && !"".equals(accountNumber))
											{
												C2RCRNDataRequestDTO kotakAccountEnquiryReqDto = new C2RCRNDataRequestDTO();
												
												kotakAccountEnquiryReqDto.setGroupId(requestDto.getGroupId());
												kotakAccountEnquiryReqDto.setAccountNo(accountNumber);
												
												HashMap<String, String> accDtlsMap = (HashMap<String, String>) getAccEnquiryDetails(kotakAccountEnquiryReqDto);
												
												if(null != accDtlsMap && accDtlsMap.size() > -1)
												{
													if(!"".equals((accDtlsMap.get("BankAcctStatusCode") == null ? "" : accDtlsMap.get("BankAcctStatusCode")).trim()) && "A,I,F,".indexOf((accDtlsMap.get("BankAcctStatusCode") == null ? "" : accDtlsMap.get("BankAcctStatusCode")).trim()+",") > -1)
													{
														status = "S";
														message = "Valid CRN";
													}
													else
													{
														status = "F";
														message = accDtlsMap.get("Message") == null ? "" : accDtlsMap.get("Message").trim();
													}
													
													accountNumberList += accountNumber+"~";
													bankAcctStatusCodeList += (accDtlsMap.get("BankAcctStatusCode") == null ? "" : accDtlsMap.get("BankAcctStatusCode")).trim()+"~";
												}
												else
												{
													status = "F";
													message = "Error in getting account details";
												}
											}
										}									
									}
									catch(Throwable t)
									{
										Logger.log("Error while parsing api " + apiname + " response : " + res,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
									}
								}
								
								if(!"Y".equalsIgnoreCase(requestDto.getBankAcctStatusCode() == null ? "" : requestDto.getBankAcctStatusCode()))
								{
									status = "S";
									message = "Valid CRN";
								}
							}
							else
							{
								status = "F";
								message = EnvProperties.getMessage("message.user.failCRN_"+requestDto.getGroupId(),language);
							}
						}
						else
						{
							status = "F";
							message = EnvProperties.getMessage("message.user.blankCRN_"+requestDto.getGroupId(),language);
						}
					}
					else
					{
						status = "F";
						message = EnvProperties.getMessage("message.user.failCRN_"+requestDto.getGroupId(),language);
					}
					
					respMap.put("status", status);
					respMap.put("title", title);
					respMap.put("first_name", first_name);
					respMap.put("middle_name", middle_name);
					respMap.put("last_name", last_name);
					respMap.put("date_of_birth", date_of_birth);
					respMap.put("Gender", Gender);
					respMap.put("address1", address1);
					respMap.put("address2", address2);
					respMap.put("address3", address3);
					respMap.put("city", city);
					respMap.put("state", state);
					respMap.put("country", country);
					respMap.put("zip", zip);
					respMap.put("phone1", phone1);
					respMap.put("pref_email_id", pref_email_id);
					respMap.put("pref_mobile", pref_mobile);
					respMap.put("message", message);
					respMap.put("accountNumber", accountNumberList);
					respMap.put("BankAcctStatusCode", bankAcctStatusCodeList);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
				
				apiData.add(""+insertResult); 	//6
				apiData.add(res);				//7
				apiData.add(status);			//8
				apiData.add((title + " "+first_name + " " + middle_name + " " + last_name).replaceAll("  ", " ").trim());	//9
				apiData.add("");				//10
				apiData.add("");				//11
				apiData.add("");				//12
				apiData.add(pref_mobile);		//13
				apiData.add(accountNumberList);	//14
				apiData.add(bankAcctStatusCodeList);	//15 accountStatus
							
				int updateResult = -1;

				try
				{
					updateResult = intgCntrl.updateCrnAccDetails(apiData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCrnAccDetails for api " + apiname, "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, requestDto.getGroupId());
				}
			}
			else
			{
				status = "F";
				respMap.put("status", status);
				respMap.put("message", "Something went wrong");
			}
		}
		else
		{
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,requestDto.getGroupId());
		}
		
		return respMap;
	}
	
	public Map<String, String> getAccEnquiryDetails(C2RCRNDataRequestDTO kotakAccountEnquiryReqDto) 
	{
		String apiname = "KOTAK_ACC_ENQUIRY", res = "", status = "F", readTimeOut = "", connectionTimeOut = "", client_id = "", client_secret = "", access_token = "", encryptedRequest = "", enc_key = "", SrcAppCd = "";
		Map<String, String> respMap = new HashMap<String, String>();
		
		IntegrationsController intgCntrl = new IntegrationsController();
				
		APIHandler api = new APIHandler(kotakAccountEnquiryReqDto.getGroupId(), apiname);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		Logger.log("\n api handler getAccEnquiryDetails : " + api.toString() + "\n apiname : " + apiname, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,kotakAccountEnquiryReqDto.getGroupId());
		
		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("POST");	
			
			HashMap<String,String> propMap = new HashMap<String,String>();
			
			try
			{
				propMap = intgCntrl.getApiPropDetails(kotakAccountEnquiryReqDto.getGroupId(),apiname);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getApiPropDetails() getAccEnquiryDetails : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
			}
							
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut			= propMap.get("readTimeOut")		== null ? "" : propMap.get("readTimeOut");
				connectionTimeOut	= propMap.get("connectionTimeOut")	== null ? "" : propMap.get("connectionTimeOut");
				client_id			= propMap.get("Client_id")			== null ? "" : propMap.get("Client_id");
				client_secret		= propMap.get("Client_secret")		== null ? "" : propMap.get("Client_secret");
				enc_key				= propMap.get("enc_key")			== null ? "" : propMap.get("enc_key");
				SrcAppCd			= propMap.get("SrcAppCd")			== null ? "" : propMap.get("SrcAppCd");
			}
			else
			{
				Logger.log( "Api  properties not found for getCRNDetails : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, kotakAccountEnquiryReqDto.getGroupId());
			}
			
			Map<String, String> accessTokenMap = new HashMap<String, String>();
			
			try
			{
				kotakAccountEnquiryReqDto.setClient_id(client_id);
				kotakAccountEnquiryReqDto.setClient_secret(client_secret);
				kotakAccountEnquiryReqDto.setEnc_key(enc_key);
				
				accessTokenMap = generateAccessToken(kotakAccountEnquiryReqDto);
				
				if(null != accessTokenMap && accessTokenMap.size() > -1)
					access_token = accessTokenMap.get("access_token") == null ? "" : accessTokenMap.get("access_token");
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in calling getCRNDetails : " + api.toString() ,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
			}
								
			Logger.log("\n readTimeOut : "+ readTimeOut + "\n connectionTimeOut : " + connectionTimeOut + "\n access_token : " + access_token ,"C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, kotakAccountEnquiryReqDto.getGroupId());
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Authorization", "Bearer " + access_token);
			reqPropertyMap.put("Content-Type", "application/xml");
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();

			SecureRandom digi1 = new SecureRandom();
			int uniID1 = digi1.nextInt(10000);
			String uniqueId1 = String.valueOf(uniID1);	
			
			reqValueList.add(SrcAppCd);
			reqValueList.add(uniqueId1);
			reqValueList.add(kotakAccountEnquiryReqDto.getAccountNo());		
			
			api.setReqValueList(reqValueList);
					
			api.setRequestBodyData();

			Logger.log("\n getIntegrationDetails for api " + apiname + " : " + api.getRequestBody(), "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,kotakAccountEnquiryReqDto.getGroupId());

			intgCntrl = new IntegrationsController();
			ArrayList apiData 	= new ArrayList();
			
			apiData.add(kotakAccountEnquiryReqDto.getGroupId());		//0
			apiData.add(kotakAccountEnquiryReqDto.getAccountNo());			//userId createdBy 1
			apiData.add(apiname); 										//requestType 2
			apiData.add(api.getRequestBody());							//apiRequest 3
			apiData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId 4
			apiData.add(kotakAccountEnquiryReqDto.getUserId() == null ? "" : kotakAccountEnquiryReqDto.getUserId()); 		//userId 5
						
			int insertResult = -1;
			
			try
			{
				insertResult = intgCntrl.insertCrnAccDetails(apiData);				
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling insertCrnAccDetails for api " + apiname , "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
			}
							
			try
			{
				encryptedRequest = CryptoUtils.encryptData(api.getRequestBody(), enc_key, kotakAccountEnquiryReqDto.getGroupId());
				encryptedRequest = encryptedRequest.trim();
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling encryptData for api " + apiname , "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
			}
			
			api.setRequestBody(encryptedRequest);
						
			Logger.log("encrypted getRequestBody() for api " + apiname + " : " + api.getRequestBody()+":", "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,kotakAccountEnquiryReqDto.getGroupId());
			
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
					
					Logger.log("Daemon is stopped for api " + apiname + " : " + api.toString(), "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,kotakAccountEnquiryReqDto.getGroupId());	
				}
			}
			
			Logger.log("\n Response for api " + apiname + " : " + res + "\n Insert Result : " + insertResult, "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO, kotakAccountEnquiryReqDto.getGroupId());
			
			String Message = "", BankAcctStatusCode = "", SchemeCode = "";
			
			String language = SQLRepository.getDBLanguage(kotakAccountEnquiryReqDto.getGroupId());
			
			if(null != res && !"".equals(res))
			{
				try 
				{
					res = CryptoUtils.decryptData(res.trim(), enc_key, kotakAccountEnquiryReqDto.getGroupId());
					res = res.trim();
				} 
				catch(Throwable t)
				{
					Logger.log("Error while calling decryptData for api " + apiname , "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
				}
				
				try
				{
					HashMap<String, Object> xmlMap = new XmlParser().parseXML(res);						

					if(res.indexOf("AccountInqRes") > -1)
					{
						HashMap<String,Object> AccountInqRes = (HashMap<String,Object>)xmlMap.get("AccountInqRes");	
												
						if(null != AccountInqRes)
						{
							HashMap<String,Object> AccountInq = (HashMap<String,Object>)AccountInqRes.get("AccountInq");
							
							if(null != AccountInq)
							{
								String Status = (String) AccountInq.get("Status") == null ? "" : (String) AccountInq.get("Status");
								BankAcctStatusCode = (String) AccountInq.get("BankAcctStatusCode") == null ? "" : (String) AccountInq.get("BankAcctStatusCode");
								
								if("FAILURE".equals(Status))
								{									
									HashMap<String,Object> Error = (HashMap<String,Object>)AccountInqRes.get("Error");
									
									if(null != Error)
									{
										status = "F";
										//Message = (String) Error.get("Message") == null ? "" : (String) Error.get("Message");
										Message = EnvProperties.getMessage("message.user.invalidAcc_"+kotakAccountEnquiryReqDto.getGroupId(),language);
									}
								}								
								else if("SUCCESS".equals(Status) && !"".equals(BankAcctStatusCode) && "A,I,F,".indexOf(BankAcctStatusCode.trim()+",") > -1)
								{
									respMap.put("AcctName", ((String) AccountInq.get("AcctName") == null ? "" : (String) AccountInq.get("AcctName")));
									
									status = "S";
									Message = "Valid account number";
								}
								else
								{
									status = "F";
									//Message = "Invalid account number";
									Message = EnvProperties.getMessage("message.user.invalidAcc_"+kotakAccountEnquiryReqDto.getGroupId(),language);
								}
								
								SchemeCode = AccountInq.containsKey("SchemeCode") ? (String) AccountInq.get("SchemeCode") : "";
							}
						}
					}
					else
					{
						status = "F";
					}						
					
					respMap.put("status", status);
					respMap.put("Message", Message);
					respMap.put("BankAcctStatusCode", BankAcctStatusCode);
					respMap.put("SchemeCode", SchemeCode);
				}
				catch(Throwable t)
				{
					Logger.log("Error while parsing api " + apiname + " response : " + res,"C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
				}
				
				apiData.add(""+insertResult); 	//6
				apiData.add(res);				//7
				apiData.add(status);			//8
				apiData.add(Message);			//9
				apiData.add("");				//10
				apiData.add("");				//11
				apiData.add("");				//12
				apiData.add("");				//13
				apiData.add(BankAcctStatusCode);	//14 accountStatus
							
				int updateResult = -1;

				try
				{
					updateResult = intgCntrl.updateCrnAccDetails(apiData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateCrnAccDetails for api " + apiname, "C2RIntegrations.java", "C2R"+apiname, t, Logger.CRITICAL, kotakAccountEnquiryReqDto.getGroupId());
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
			Logger.log("Integartion is stopped for api " + apiname + " due to issues " + api.toString() , "C2RIntegrations.java", "C2R"+apiname, null, Logger.INFO,kotakAccountEnquiryReqDto.getGroupId());
		}
		
		return respMap;
	}

	/*
	//kotak api encryption method
	public  String encryptData(String message, String key, String groupId) throws GeneralSecurityException, UnsupportedEncodingException 
	{
		byte[] encryptedBytes = null;
		
		try
		{
			if(message == null || key == null){
			  throw new IllegalArgumentException("text to be encrypted and key should not be null");
			}
		
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			byte[] messageArr = message.getBytes();
			byte[] keyparam=key.getBytes();
			SecretKeySpec keySpec = new SecretKeySpec(keyparam, "AES");
		    byte[] ivParams = new byte[16];
		    byte[] encoded = new byte[messageArr.length + 16];
		    System.arraycopy(ivParams,0,encoded,0,16);
		    System.arraycopy(messageArr, 0, encoded, 16, messageArr.length);
		    cipher.init(Cipher.ENCRYPT_MODE, keySpec, new IvParameterSpec(ivParams));
		    encryptedBytes = cipher.doFinal(encoded);
		    encryptedBytes = Base64.getEncoder().encode(encryptedBytes);	    
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling encryptData for message : " + message, "C2RIntegrations.java", "C2RIntegrations", t, Logger.CRITICAL, groupId);
		}
		
	    return new String(encryptedBytes);
	}	

	//kotak api decryption method
	public String decryptData(String encryptedStr, String key, String groupId) throws GeneralSecurityException, UnsupportedEncodingException 
	{
		byte[] decryptedBytes = null;
		
		try
		{
			if(encryptedStr == null || key == null){
			  throw new IllegalArgumentException("text to be decrypted and key should not be null");
			}
			
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			byte[] keyparam=key.getBytes();
			SecretKeySpec keySpec = new SecretKeySpec(keyparam, "AES");
			byte[] encoded = encryptedStr.getBytes();
			encoded = Base64.getDecoder().decode(encoded);
			byte[] decodedEncrypted = new byte[encoded.length-16];
			System.arraycopy(encoded, 16, decodedEncrypted, 0,encoded.length-16);
			byte[] ivParams = new byte[16];
			System.arraycopy(encoded,0, ivParams,0, ivParams.length);
			cipher.init(Cipher.DECRYPT_MODE, keySpec, new IvParameterSpec(ivParams));
			decryptedBytes = cipher.doFinal(decodedEncrypted);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling decryptData : ", "C2RIntegrations.java", "C2RIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		return new String(decryptedBytes);
	}
	*/
}

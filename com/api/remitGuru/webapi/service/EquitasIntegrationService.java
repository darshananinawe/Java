package com.api.remitGuru.webapi.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import com.api.remitGuru.component.domain.GroupPurpose;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EquitasIntegrations;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AccountController;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.EquitasIntegrationsController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupCurrencyRateController;
import com.api.remitGuru.web.controller.IntegrationsController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.TransactionController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.WiseIntegrationsController;
import com.api.remitGuru.webapi.entity.AUBankIntegrationResponseDTO;
import com.api.remitGuru.webapi.entity.EquitasIntegrationRequestDTO;
import com.api.remitGuru.webapi.entity.EquitasSinglepayoutReqDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.validation.validator.SiteValidationException;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import java.util.List;
import java.util.ArrayList;


public class EquitasIntegrationService {

	public RemitAPIResponseDTO fetch360Data(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "fetch360Data_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
        RGUserController usrCntrl = new RGUserController();
		String userId = usrCntrl.getUserId(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getCustomerId());
	    Logger.log("userId: " + userId,"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

		remitAPIReqDTO.setUserId(userId);
		
		try {
			String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			String referenceNo = timeStamp + uuid;

			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		} catch (Throwable t) {
			Logger.log("4003 Error in generating reference IDs", "EquitasIntegrationService.java", logname, t,
					Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		Map<String, String> resultMap = new HashMap<>();
		EquitasIntegrations etBankIntg = new EquitasIntegrations();

		try {
			resultMap = etBankIntg.getCustomer360Integration(remitAPIReqDTO);
		} catch (Throwable t) {
			Logger.log("4003 Error in calling getCustomer360Integration", "EquitasIntegrationService.java", logname, t,
					Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		int result = -1;
		int anyMatchFoundResult=-1;
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
			    String responseEmail = "",responseMobNo="",responseFirstname="",responsLastName="",responseMidName="";
				String customerResponse = resultMap.containsKey("customerResponse") ? (String)resultMap.get("customerResponse") : "";
				String customerAccountDetails = resultMap.containsKey("customerAccountDetails") ? (String)resultMap.get("customerAccountDetails") : "";
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("customerResponse", customerResponse);
				userMap.put("customerAccountDetails", customerAccountDetails);
				
				userList.add(userMap);			
	
				try {
				    JSONObject json = new JSONObject(customerResponse);
				   
				    JSONObject basic = json.optJSONObject("customerBasicInquiry");
				    Logger.log("basic: " +  (basic != null ? basic.toString() : "null"),"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
				    if (basic != null) 
				    {
				      
				        responseEmail = basic.optString("emailAddress", "").trim();
				        responseMobNo = basic.optString("mobileNumber", "").trim();

				        // nested name block
				        JSONObject nameObj = basic.optJSONObject("customerName");

				        if (nameObj != null) {
				            responseFirstname = nameObj.optString("firstName", "").trim();
				            responseMidName = nameObj.optString("midName", "").trim();
				            responsLastName = nameObj.optString("lastName", "").trim(); 
				        }

				        Logger.log("Extracted Data => First:" + responseFirstname + ", Mid:" + responseMidName + ", Last:" + responsLastName +
				                        ", Email:" + responseEmail + ", Mobile:" + responseMobNo,
				                "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
				    }

				    if (responseMobNo.length() > 2) {
				        responseMobNo = responseMobNo.substring(0, 2) + "-" + responseMobNo.substring(2);
				    }

				    Logger.log("Normalized Mobile: " + responseMobNo,"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

				} catch (JSONException e) {

				    Logger.log("JSON Parsing Error: " + e.getMessage(),"EquitasIntegrationService.java", logname, e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}


				// ==============================
				// GET SENDER DATA (DB)
				// ==============================

				ArrayList<String[]> senderData = new ArrayList<>();

				String dbEmail = "", dbMobile = "", dbFirstName = "", dbLastName = "", dbMidName = "";

				try {
				    senderData = usrCntrl.getSenderDetails(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getUserId());
				} catch (Throwable t) {
				    Logger.log("4003 Error in getSenderDetails()","API_User.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}

				if (senderData != null && senderData.size() > 0) {

				    String[] temp = senderData.get(0);

				    dbFirstName = temp[0] == null ? "" : temp[0];
				    dbMidName 	= temp[1] == null ? "" : temp[1];
				    dbLastName  = temp[2] == null ? "" : temp[2];
				    dbEmail	    = temp[5] == null ? "" : temp[5];
				    dbMobile    = temp[7] == null ? "" : temp[7];

				    Logger.log("DB Values => First:" + dbFirstName + ", Mid:" + dbMidName + ", Last:" + dbLastName + ", Email:" + dbEmail + ", Mobile:" + dbMobile,
				            "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
				}


				boolean emailMatch = dbEmail.equalsIgnoreCase(responseEmail);
				boolean mobileMatch = dbMobile.equalsIgnoreCase(responseMobNo);
				boolean firstNameMatch = dbFirstName.equalsIgnoreCase(responseFirstname);
				boolean lastNameMatch = dbLastName.equalsIgnoreCase(responsLastName);
				boolean midNameMatch = dbMidName.equalsIgnoreCase(responseMidName);

				Logger.log("Match Status => Email:" + emailMatch + ", Mobile:" + mobileMatch +", First:" + firstNameMatch + ", Mid:" + midNameMatch + ", Last:" + lastNameMatch,
				        "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
				
				// UPDATE IF ANY FIELD DOESN'T MATCH
				if (!emailMatch || !mobileMatch || !firstNameMatch || !lastNameMatch || !midNameMatch) {

				    Logger.log("Mismatch Found: Updating Contact Details",
				            "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

				    ArrayList<String> userData = new ArrayList<>();
				    userData.add(remitAPIReqDTO.getGroupId()); //0 
				    userData.add(remitAPIReqDTO.getUserId());  //1 
				    userData.add("");                          //2   
				    userData.add(responseEmail);             //3   
				    userData.add(responseMobNo);             //4   
				    userData.add("");                        //5   
				    userData.add("N");                      //6    
				    userData.add(responseFirstname);       //7     
				    userData.add(responseMidName);         //8     
				    userData.add(responsLastName);         //9     

				    Logger.log("userData: " + userData,
				            "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

				    try {
				        result = usrCntrl.updateSenderContactDtlsOEQ(userData);
				    } catch (Throwable t) {
				        Logger.log("4003 Error in updateSenderContactDtls()",
				                "API_User.java", "UserEP", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				    }

				} else {
				    Logger.log("Everything Match: No Update Required",
				            "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
				}
 
				 
				com.api.remitGuru.component.domain.EquitasIntegrations eqDBA = new com.api.remitGuru.component.domain.EquitasIntegrations();
				try {
				    String customerValidationData = (String) resultMap.getOrDefault("CustomerValidationData", "");
				    Logger.log("customerValidationData: " + customerValidationData, "EquitasIntegrationService.java", logname, null,
				            Logger.INFO, remitAPIReqDTO.getGroupId());
				    Logger.log("getUser_id  : "+remitAPIReqDTO.getUser_id()+"  getUserId :  "+remitAPIReqDTO.getUserId(), "EquitasIntegrationService.java", logname, null,
			                Logger.INFO, remitAPIReqDTO.getGroupId());
				    if (customerValidationData == null || customerValidationData.isEmpty()) {
				        Logger.log("customerValidationData no Data found.", "EquitasIntegrationService.java", logname, null,
				                Logger.INFO, remitAPIReqDTO.getGroupId());
				        remitAPIResDTO.setStatus("F");
				        remitAPIResDTO.setErrorMessage((String) resultMap.getOrDefault("error", "No customer Validation Data provided."));
				        return remitAPIResDTO;
				    }

				    JSONObject jsonResponse = new JSONObject(customerValidationData);
				    
				    if (jsonResponse.has("CustomerValidationData")) {
				        JSONArray customerArray = jsonResponse.getJSONArray("CustomerValidationData");

				        if (customerArray.length() == 0) {
				            remitAPIResDTO.setStatus("F");
				            remitAPIResDTO.setErrorMessage("CustomerValidationData array is empty.");
				            return remitAPIResDTO;
				        }
				        
				        List<String> unmatchedAccounts = new ArrayList<>();  
				        boolean isAnyMatchFound = false;  

				        Logger.log("Processing customer records...", "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

						for (int i = 0; i < customerArray.length(); i++) {
							JSONObject customerObject = customerArray.getJSONObject(i);

							String customerRelationship = customerObject.optString("customerRelationship", "").toUpperCase();
							String productName = customerObject.optString("productName", "").toUpperCase();
							String categoryType = customerObject.optString("categoryType", "").toUpperCase();
							String accountNo = customerObject.optString("accountId", "");

							if (!productName.isEmpty()) {
								if (eqDBA.isCustomerValidationDataMatch(customerRelationship, productName, categoryType,remitAPIReqDTO.getGroupId()))
								{
									isAnyMatchFound = true;

									Logger.log(
											"Matched Record => Relationship: " + customerRelationship + ", Product: "+ productName + ", Category: " + categoryType + ", Account No: "+ accountNo + "\n remitAPIReqDTO : " + remitAPIReqDTO,"EquitasIntegrationService.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());
									try {
										anyMatchFoundResult = eqDBA.updateSenderAccount(remitAPIReqDTO.getGroupId(),
												accountNo, remitAPIReqDTO.getUserId(), "Y", customerRelationship);

										Logger.log("Updated Account to active => Account No: " + accountNo+"  customerRelationship::  "+customerRelationship,"EquitasIntegrationService.java", logname, null, Logger.INFO,
												remitAPIReqDTO.getGroupId().toUpperCase());

									} catch (Throwable t) {
										Logger.log("4003 Error in updating active sender accounts","EquitasIntegrationService.java", logname, t, Logger.CRITICAL,
												remitAPIReqDTO.getGroupId().toUpperCase());
									}

								} else {
									try {
										result = eqDBA.updateSenderAccount(remitAPIReqDTO.getGroupId(), accountNo,
												remitAPIReqDTO.getUserId(), "N", customerRelationship);

										Logger.log("Updated Account to INACTIVE => Account No: " + accountNo+"  customerRelationship::  "+customerRelationship,"EquitasIntegrationService.java", logname, null, Logger.INFO,
												remitAPIReqDTO.getGroupId().toUpperCase());

									} catch (Throwable t) {
										Logger.log("4003 Error in updating inactive sender accounts","EquitasIntegrationService.java", logname, t, Logger.CRITICAL,
												remitAPIReqDTO.getGroupId().toUpperCase());
									}

								}
							}
						}
						Logger.log("Customer records processing completed.", "EquitasIntegrationService.java", logname,
								null, Logger.INFO, remitAPIReqDTO.getGroupId());

					} else {
				        remitAPIResDTO.setStatus("F");
				        remitAPIResDTO.setErrorMessage((String) resultMap.getOrDefault("error", "No 'CustomerValidationData' array found in the JSON response."));
				        return remitAPIResDTO;
				    }

				} catch (Exception e) {
				    Logger.log("Error processing CustomerValidationData", "EquitasIntegrationService.java", logname, e,
				            Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				    remitAPIResDTO.setStatus("F");
				    remitAPIResDTO.setErrorMessage("An error occurred while processing customer validation data.");
				    return remitAPIResDTO;
				}

				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);				
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO generateOTP(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "generateOTP_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", remitAPIReqDTO.getMobileNo());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", remitAPIReqDTO.getMobileNo());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getGenerateOTPIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getGenerateOTPIntegration ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage("OTP Sent Successfully");			
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage("Failed to send OTP");
			}
		}
		else {
            remitAPIResDTO.setStatus("F");
            remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
        }

	    if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {
	    	remitAPIReqDTO.setUser_id(remitAPIReqDTO.getCustomerId());
	    	remitAPIReqDTO.setChannel("web");

	        String lastLoginTimeTs = "";
	        Logger.log("Before Last Login TS fetch", "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
	        try {
	            ArrayList<String> lastLoginTsData = new ArrayList<>();
	            lastLoginTsData.add(remitAPIReqDTO.getGroupId());  // 0 - groupId
	            lastLoginTsData.add(remitAPIReqDTO.getUser_id()); // 1 - userId

	            ArrayList resultLastLoginTs = new EquitasIntegrationsController().getLastLoginTsData(lastLoginTsData);

	            if (resultLastLoginTs != null && !resultLastLoginTs.isEmpty()) {
	                String[] data = (String[]) resultLastLoginTs.get(0);
	                lastLoginTimeTs = (data[0] != null) ? data[0] : "";
	            }
	        } catch (Exception e) {
	            Logger.log("Error fetching last login TS", "EquitasIntegrationService.java", logname, e, Logger.CRITICAL);
	        }
	        Logger.log("Last Login TS :: " + lastLoginTimeTs, "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

	        String outputDate = "";
	        if (!lastLoginTimeTs.isEmpty()) {
	            try {
	                Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSSSSS").parse(lastLoginTimeTs);
	                outputDate = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS").format(date);
	            } catch (Exception e) {
	                Logger.log("Date conversion error", "EquitasIntegrationService.java", logname, e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	            }
	        }
	        remitAPIReqDTO.setLast_login_ts(outputDate);

	      
	        boolean isFailed = "F".equals(remitAPIResDTO.getStatus());
	        remitAPIReqDTO.setSucc_fail_Flg(isFailed ? "F" : "S");
	        remitAPIReqDTO.setPassword_mismatch("web".equalsIgnoreCase(remitAPIReqDTO.getChannel()) ? "NO" : "");

	        if (isFailed) {
	            remitAPIReqDTO.setError_code(
	                (remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty())
	                    ? "4951" : remitAPIResDTO.getErrorCode()
	            );
	            remitAPIReqDTO.setError_Desc(
	                (remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty())
	                    ? "Failed to send OTP" : remitAPIResDTO.getErrorMessage()
	            );
	        }

	        boolean apiCallSucceeded = (resultMap != null && !resultMap.isEmpty());
	        remitAPIReqDTO.setOtp_delivery_status(apiCallSucceeded ? "Delivered" : "Failed");

	        remitAPIReqDTO.setOtp_validation_status("Failed"); // F block  always Failed

	        Logger.log("OTP Monitoring Fields => otp=" + remitAPIReqDTO.getOtp()
	                + ", otp_sent_mobile_number=" + remitAPIReqDTO.getOtp_sent_mobile_number()
	                + ", otp_sent_email_address=" + remitAPIReqDTO.getOtp_sent_email_address()
	                + ", otp_delivery_status=" + remitAPIReqDTO.getOtp_delivery_status()
	                + ", otp_validation_status=" + remitAPIReqDTO.getOtp_validation_status(),
	                "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
	       
	        try {
	            UserDataListResponseDTO monitorResponse = 
	                (UserDataListResponseDTO) this.frmMonitoringNftFableLoginService(remitAPIReqDTO);
	            Logger.log("monitor_status_login response : " + monitorResponse, 
	                       "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

	            String monitorStatus = "";
	            ArrayList<?> responseData = monitorResponse.getResponseData();
	            if (responseData != null && !responseData.isEmpty()) {
	                monitorStatus = ((Map<String, String>) responseData.get(0)).getOrDefault("monitor_status", "");
	                Logger.log("monitor_status_login : " + monitorStatus, 
	                           "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
	            }
	        } catch (Exception e) {
	            Logger.log("Error in frmMonitoringNftFableLoginService", 
	                       "EquitasIntegrationService.java", logname, e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	        }
	    } 
         

        return remitAPIResDTO;  
    }
	
	public RemitAPIResponseDTO validateOTP(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "validateOTP_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", remitAPIReqDTO.getMobileNo());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", remitAPIReqDTO.getMobileNo());
		
		siteValidation.checkMandatoryTxtbox("otp", "otp", remitAPIReqDTO.getOtp());
		siteValidation.checkSpaceValueEntered("otp", "otp", remitAPIReqDTO.getOtp());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		 		
		IntegrationsController intCntrl = new IntegrationsController();
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		Map<String, String> resultMap = new HashMap<>();
		ArrayList otpValues = new ArrayList();

		String groupId = remitAPIReqDTO.getGroupId();
		String userId = remitAPIReqDTO.getUserId();
		String otpType = remitAPIReqDTO.getOtpType(); // e.g. "FORGOT_PASSWORD", "TXN_BOOKING", etc.
		String customerId=remitAPIReqDTO.getCustomerId();
		
		otpValues.add(groupId);
		otpValues.add(customerId);

		Logger.log("Starting verifyOtpWithLimit() for groupId=" + groupId + ", customerId=" + customerId + ", otpType=" + otpType,
		           "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		try {
		    // === STEP 1: Fetch OTP Attempt Data ===
		    ArrayList otpData = new ArrayList();
		    try {
		        otpData = intgCntrl.getOtpAttemptDetails(otpValues);
		        Logger.log("Fetched otpData from DB: " + otpData,
		                   "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);
		    } catch (Throwable t) {
		        Logger.log("Error fetching OTP attempt details",
		                   "EquitasIntegrationService.java", logname, t, Logger.CRITICAL, groupId);
		    }

		    int attemptCount = 0;
		    java.sql.Timestamp lastFailedAt = null;

		    // === STEP 2: Parse otpData (Supports String[] or ArrayList) ===
		    try {
		        if (otpData != null && otpData.size() > 0) {
		            Logger.log("Parsing otpData rows: size=" + otpData.size(),
		                       "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		            for (int i = 0; i < otpData.size(); i++) {
		                Object obj = otpData.get(i);
		                Logger.log("Processing otpData row[" + i + "] type=" + obj.getClass().getName(),
		                           "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		                if (obj instanceof String[]) {
		                    String[] temp = (String[]) obj;
		                    Logger.log("otpData[String[]] contents=" + java.util.Arrays.toString(temp),
		                               "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		                    if (temp.length > 0 && temp[0] != null && !temp[0].equals("")) {
		                        attemptCount = Integer.parseInt(temp[0]);
		                    }
		                    if (temp.length > 1 && temp[1] != null && !temp[1].equals("")) {
		                        lastFailedAt = java.sql.Timestamp.valueOf(temp[1]);
		                    }

		                } else if (obj instanceof ArrayList) {
		                    ArrayList row = (ArrayList) obj;
		                    Logger.log("otpData[ArrayList] contents=" + row,
		                               "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		                    if (row.size() > 0 && row.get(0) != null) {
		                        attemptCount = Integer.parseInt(row.get(0).toString());
		                    }
		                    if (row.size() > 1 && row.get(1) != null) {
		                        lastFailedAt = java.sql.Timestamp.valueOf(row.get(1).toString());
		                    }

		                } else {
		                    Logger.log("Unexpected otpData row type: " + obj.getClass().getName(),
		                               "EquitasIntegrationService.java", logname, null, Logger.WARNING, groupId);
		                }
		            }

		            Logger.log("Parsed OTP Attempt Data -> attemptCount=" + attemptCount + ", lastFailedAt=" + lastFailedAt,
		                       "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);
		        } else {
		            Logger.log("No OTP attempt data found for user.",
		                       "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);
		        }
		    } catch (Throwable parseEx) {
		        Logger.log("Error parsing OTP attempt data",
		                   "EquitasIntegrationService.java", logname, parseEx, Logger.CRITICAL, groupId);
		        attemptCount = 0;
		        lastFailedAt = null;
		    }
		    
		 // === STEP 3: Determine Lock Duration (Configurable) ===
		    int lockDuration = 5; // Default = 5 minutes

		    try {
		    	HashMap<String, String> propMap = intCntrl.getApiPropDetails(remitAPIReqDTO.getGroupId(), "VALIDATE_OTP");

		    	if (propMap != null && !propMap.isEmpty()) {
		    		String otherOp = propMap.get("otherOp") == null ? "" : propMap.get("otherOp").trim();
		    		String forgotOp = propMap.get("forgotOp") == null ? "" : propMap.get("forgotOp").trim();

		    		if ("FORGOT_PASSWORD".equalsIgnoreCase(otpType) && !"".equals(forgotOp)) {
		    			lockDuration = Integer.parseInt(forgotOp);
		    		} 
		    		else if (!"".equals(otherOp)) {
		    			lockDuration = Integer.parseInt(otherOp);
		    		}
		    	}

		    	Logger.log("Lock duration for otpType=" + otpType + " (from DB config) = " + lockDuration + " minutes.",
		    	           "EquitasIntegrationService.java", logname, null, Logger.INFO,
		    	           remitAPIReqDTO.getGroupId());

		    } catch (Throwable t) {
		    	Logger.log("4003 Error in determining configurable lock duration",
		    	           "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,
		    	           remitAPIReqDTO.getGroupId());
		    }
		    Logger.log("Lock duration for otpType=" + otpType + " is " + lockDuration + " minutes.",
		               "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		    // === STEP 4: Calculate Time Since Last Fail ===
		    long minutesSinceLastFail = 0;
		    long secondsSinceLastFail = 0;

		    if (lastFailedAt != null) {
		    	long diffMillis = System.currentTimeMillis() - lastFailedAt.getTime();
		    	minutesSinceLastFail = diffMillis / (60 * 1000);
		    	secondsSinceLastFail = (diffMillis / 1000) % 60;
		    }

		    Logger.log("Minutes since last OTP fail=" + minutesSinceLastFail + " min " + secondsSinceLastFail + " sec",
		               "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		    // === STEP 5: Lock Validation ===
		    if (attemptCount >= 3 && minutesSinceLastFail < lockDuration) {
		    	long remainingMillis = (lockDuration * 60 * 1000) - (System.currentTimeMillis() - lastFailedAt.getTime());
		    	long remainingMinutes = remainingMillis / (60 * 1000);
		    	long remainingSeconds = (remainingMillis / 1000) % 60;

		    	remitAPIResDTO.setStatus("F");
		    	remitAPIResDTO.setErrorMessage(
		    		    "You have exceeded the maximum number of OTP attempts. Please try again after " + 
		    		    remainingMinutes + " minute(s) and " + remainingSeconds + " second(s).");


		    	Logger.log("User locked for OTP verification. Remaining=" + remainingMinutes + "m " + remainingSeconds + "s (otpType=" + otpType + ")",
		    	           "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		    	return remitAPIResDTO;
		    }

		    // === STEP 6: Validate OTP via Integration ===
		    EquitasIntegrations etBankIntg = new EquitasIntegrations();
		    try {
		        Logger.log("Calling getValidateOTPIntegration() for groupId=" + groupId,
		                   "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		        resultMap = etBankIntg.getValidateOTPIntegration(remitAPIReqDTO);
		        Logger.log("OTP validation API response: " + resultMap,
		                   "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		    } catch (Throwable apiEx) {
		        Logger.log("Error calling getValidateOTPIntegration",
		                   "EquitasIntegrationService.java", logname, apiEx, Logger.CRITICAL, groupId);
		        remitAPIResDTO.setStatus("F");
		        remitAPIResDTO.setErrorMessage("Unable to verify OTP at the moment. Please try again later.");
		        return remitAPIResDTO;
		    }

		    // === STEP 7: Process OTP Validation Result ===
		    if (resultMap != null && "S".equalsIgnoreCase(resultMap.get("apiStatus"))) {
		        remitAPIResDTO.setStatus("S");
		        remitAPIResDTO.setMessage("OTP verified successfully");
		        Logger.log("OTP verified successfully for userId=" + customerId,
		                   "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		        // Reset attempt count after success
		        try {
		            Logger.log("Resetting OTP attempt count in DB...",
		                       "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);
		            int resetResult = intgCntrl.resetOtpAttempt(otpValues);
		            Logger.log("resetOtpAttempt() result=" + resetResult, 
		                       "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);
		        } catch (Throwable resetEx) {
		            Logger.log("Exception while resetting OTP attempts",
		                       "EquitasIntegrationService.java", logname, resetEx, Logger.CRITICAL, groupId);
		        }

		    } else {
		        
		        remitAPIResDTO.setStatus("F");
		        remitAPIResDTO.setErrorMessage("Invalid OTP. Please try again.");
		        attemptCount++;

		        Logger.log("Invalid OTP entered. Incrementing attempt count to " + attemptCount,
		                   "EquitasIntegrationService.java", logname, null, Logger.WARNING, groupId);

		        ArrayList updValues = new ArrayList();
		        updValues.add(String.valueOf(groupId));
		        updValues.add(String.valueOf(customerId));
		        updValues.add(String.valueOf(attemptCount));

		        try {
		            Logger.log("Updating OTP attempt count in DB -> updValues=" + updValues,
		                       "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		            int updResult = intgCntrl.insertOrUpdateOtpAttempt(updValues);
		            Logger.log("insertOrUpdateOtpAttempt() result=" + updResult,
		                       "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);

		            if (updResult <= 0) {
		                Logger.log("Failed to update OTP attempt counter after wrong OTP: " + updResult,
		                           "EquitasIntegrationService.java", logname, null, Logger.CRITICAL, groupId);
		            }
		        } catch (Throwable updEx) {
		            Logger.log("Error updating OTP attempt count",
		                       "EquitasIntegrationService.java", logname, updEx, Logger.CRITICAL, groupId);
		        }
		    }

		} catch (Throwable t) {
		    Logger.log("Unexpected error in verifyOtpWithLimit",
		               "EquitasIntegrationService.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		    remitAPIResDTO.setStatus("F");
		    remitAPIResDTO.setErrorMessage("System error occurred. Please try again later.");
		}

		Logger.log("Exiting verifyOtpWithLimit() for groupId=" + groupId + ", customerId=" + customerId + 
		            " => Status=" + remitAPIResDTO.getStatus() + ", Message=" + remitAPIResDTO.getErrorMessage(),
		            "EquitasIntegrationService.java", logname, null, Logger.INFO, groupId);
		
 	    if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {
	    	remitAPIReqDTO.setUser_id(customerId);
	    	remitAPIReqDTO.setChannel("web");

	        String lastLoginTimeTs = "";
	        Logger.log("Before Last Login TS fetch", "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
	        try {
	            ArrayList<String> lastLoginTsData = new ArrayList<>();
	            lastLoginTsData.add(remitAPIReqDTO.getGroupId());  // 0 - groupId
	            lastLoginTsData.add(remitAPIReqDTO.getUser_id()); // 1 - userId

	            ArrayList resultLastLoginTs = new EquitasIntegrationsController().getLastLoginTsData(lastLoginTsData);

	            if (resultLastLoginTs != null && !resultLastLoginTs.isEmpty()) {
	                String[] data = (String[]) resultLastLoginTs.get(0);
	                lastLoginTimeTs = (data[0] != null) ? data[0] : "";
	            }
	        } catch (Exception e) {
	            Logger.log("Error fetching last login TS", "EquitasIntegrationService.java", logname, e, Logger.CRITICAL);
	        }
	        Logger.log("Last Login TS :: " + lastLoginTimeTs, "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

	        String outputDate = "";
	        if (!lastLoginTimeTs.isEmpty()) {
	            try {
	                Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSSSSS").parse(lastLoginTimeTs);
	                outputDate = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS").format(date);
	            } catch (Exception e) {
	                Logger.log("Date conversion error", "EquitasIntegrationService.java", logname, e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	            }
	        }
	        remitAPIReqDTO.setLast_login_ts(outputDate);

	        boolean isFailed = "F".equals(remitAPIResDTO.getStatus());
	        remitAPIReqDTO.setSucc_fail_Flg(isFailed ? "F" : "S");
	        remitAPIReqDTO.setPassword_mismatch("web".equalsIgnoreCase(remitAPIReqDTO.getChannel()) ? "NO" : "");

	        if (isFailed) {
	            remitAPIReqDTO.setError_code(
	                (remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty())
	                    ? "4950" : remitAPIResDTO.getErrorCode()
	            );
	            remitAPIReqDTO.setError_Desc(
	                (remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty())
	                    ? "Failed to validate OTP" : remitAPIResDTO.getErrorMessage()
	            );
	        }

	        boolean apiCallSucceeded = (resultMap != null && !resultMap.isEmpty());
	        remitAPIReqDTO.setOtp_delivery_status(apiCallSucceeded ? "Delivered" : "Failed");

	        remitAPIReqDTO.setOtp_validation_status("Failed"); // F block  always Failed

	        Logger.log("OTP Monitoring Fields => otp=" + remitAPIReqDTO.getOtp()
	                + ", otp_sent_mobile_number=" + remitAPIReqDTO.getOtp_sent_mobile_number()
	                + ", otp_sent_email_address=" + remitAPIReqDTO.getOtp_sent_email_address()
	                + ", otp_delivery_status=" + remitAPIReqDTO.getOtp_delivery_status()
	                + ", otp_validation_status=" + remitAPIReqDTO.getOtp_validation_status(),
	                "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
	       
	        try {
	            UserDataListResponseDTO monitorResponse = 
	                (UserDataListResponseDTO) this.frmMonitoringNftFableLoginService(remitAPIReqDTO);
	            Logger.log("monitor_status_login response : " + monitorResponse, 
	                       "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

	            String monitorStatus = "";
	            ArrayList<?> responseData = monitorResponse.getResponseData();
	            if (responseData != null && !responseData.isEmpty()) {
	                monitorStatus = ((Map<String, String>) responseData.get(0)).getOrDefault("monitor_status", "");
	                Logger.log("monitor_status_login : " + monitorStatus, 
	                           "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
	            }
	        } catch (Exception e) {
	            Logger.log("Error in frmMonitoringNftFableLoginService", 
	                       "EquitasIntegrationService.java", logname, e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	        }
	    }
		return remitAPIResDTO;

    
	}
	
	public RemitAPIResponseDTO holdMarkingService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "holdMarking_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "rgtn", remitAPIReqDTO.getRgtn());
		
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl ::" , "EquitasIntegrationService.java",logname , t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		
		String accountNumber = "", sendAccId = "", sendUserId ="";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setHoldAmount(temp[67] == null ? "" : temp[67]);	
			accountNumber	= (temp[45] == null ? "" : temp[45]).trim();
			sendUserId	= (temp[53] == null ? "" : temp[53]).trim();
			
			remitAPIReqDTO.setUserId(sendUserId);
			
			Logger.log("sendUserId ::" + sendUserId , "EquitasIntegrationService.java",logname , null, Logger.INFO,remitAPIReqDTO.getGroupId());
		}
		
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(!"".equals(accountNumber))
			accountNumber = encDec.decryptString(accountNumber);
		
			remitAPIReqDTO.setAccountNumber(accountNumber);	
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
		UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
		
		
		try 
		{
			resultMap = etBankIntg.holdMarkingIntegration(remitAPIReqDTO);
			
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling holdMarkingIntegration ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("responseCode", resultMap.get("responseCode") == null ? "" : resultMap.get("responseCode"));
				userMap.put("holdNumber", resultMap.get("holdNumber") == null ? "" : resultMap.get("holdNumber"));
				userMap.put("transactionID", resultMap.get("transactionID") == null ? "" : resultMap.get("transactionID"));
				userMap.put("accountNumber", resultMap.get("accountNumber") == null ? "" : resultMap.get("accountNumber"));
				
				userList.add(userMap);
				remitAPIReqDTO2.setLien_mark("Success");
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);
			}
			else
			{
				String rgtn = "";
				ArrayList<String> updTxnData = new ArrayList<String>();
				ArrayList rgtnData = new ArrayList();
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
				txnQueryCntrl = new TransactionQueriesController();
				
				try
				{
					rgtnData = txnQueryCntrl.getRGTN(remitAPIReqDTO.getTxnRefNo(), remitAPIReqDTO.getGroupId());
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR: TRANSACTIONLIST Could Not Get Records By getRGTN() for rgtn : " + remitAPIReqDTO.getTxnRefNo(), "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
				}

				if(rgtnData != null && rgtnData.size() > 0)
				{
					String [] temp	= (String []) rgtnData.get(0);
					rgtn = temp[0];
				}
				
				if(!"".equals(rgtn))
				{
					updTxnData.add(remitAPIReqDTO.getGroupId());//0 groupId
					updTxnData.add("301");//1 Status
					updTxnData.add("30109");//2 SubStatus
					updTxnData.add(rgtn);//3 rgtn
					
					try
					{
						int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling updateTransactionStatus tfData : " + updTxnData, "AUBankIntegrationService.java", "holdMarking_service", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
					}
				}
				remitAPIReqDTO2.setLien_mark("Fail");
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIReqDTO2.setLien_mark("Fail");
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		
		
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {
			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-002"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}

			
			Logger.log("From HOLD_MARKING : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"HOLD_MARKING");
			Logger.log("monitor_status_outrem HOLD_MARKING: " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one HOLD_MARKING :: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		}
		
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO fetchAdhar(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "fetchAdhar_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.fetchAdhar(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling accountFundTransfer ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("panNo", resultMap.get("panNo") == null ? "" : resultMap.get("panNo"));
				userMap.put("panAadhaarLinkStatus", resultMap.get("panAadhaarLinkStatus") == null ? "" : resultMap.get("panAadhaarLinkStatus"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO fetchBalance(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "fetchBalance_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("accountId", "accountId", remitAPIReqDTO.getAccountId());
		siteValidation.checkSpaceValueEntered("accountId", "accountId", remitAPIReqDTO.getAccountId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.fetchBalance(remitAPIReqDTO);
			
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling accountFundTransfer ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			Logger.log("logname Integration Before updateGenerateOTP customerData : " + resultMap + "  | " +  resultMap.get("apiStatus"), "API_Integrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("netBalance", resultMap.get("netBalance") == null ? "" : resultMap.get("netBalance"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO getExRatesService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "getExRates_service";
		String currencyPair = "";
		Logger.log("1 after CurrencyPairs ", "EquitasIntegrationService.java","EquitasIntegrationService", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		Logger.log("2 after CurrencyPairs ", "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		Logger.log("3 after CurrencyPairs ", "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		siteValidation.checkMandatoryTxtbox("sendCurrCode", "sendCurrCode", remitAPIReqDTO.getSendCurrCode());
		siteValidation.checkSpaceValueEntered("sendCurrCode", "sendCurrCode", remitAPIReqDTO.getSendCurrCode());
		Logger.log("4 after CurrencyPairs ", "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		siteValidation.checkMandatoryTxtbox("recvCurrCode", "recvCurrCode", remitAPIReqDTO.getRecvCurrCode());
		siteValidation.checkSpaceValueEntered("recvCurrCode", "recvCurrCode", remitAPIReqDTO.getRecvCurrCode());
		Logger.log("5 after CurrencyPairs " , "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		Logger.log("6 after CurrencyPairs ", "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		Logger.log("7 after CurrencyPairs ", "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		Date todayeDate = new Date();
		String clientGeneratedRefNumber = (""+new SecureRandom().nextInt()).replace("-", "").substring(0, 4) + new SimpleDateFormat("yyyyMMddHHmmssSSS", Locale.ENGLISH).format(todayeDate);
		
		Logger.log("CurrencyPairs " + currencyPair, "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());				
		remitAPIReqDTO.setClientGenRefNo(clientGeneratedRefNumber.trim());	
		remitAPIReqDTO.setExRateCurrency(remitAPIReqDTO.getRecvCurrCode()+remitAPIReqDTO.getSendCurrCode());	
		Logger.log("after CurrencyPairs " + remitAPIReqDTO.getExRateCurrency(), "EquitasIntegrationService.java",logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getExRates(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getExRates ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				//userMap.put("rates", resultMap.get("rates") == null ? "" : resultMap.get("rates"));
				userMap.put("currencyPair", resultMap.get("currencyPair") == null ? "" : resultMap.get("currencyPair"));
				userMap.put("midRate", resultMap.get("midRate") == null ? "" : resultMap.get("midRate"));
				userMap.put("bidRate", resultMap.get("bidRate") == null ? "" : resultMap.get("bidRate"));
				userMap.put("askRate", resultMap.get("askRate") == null ? "" : resultMap.get("askRate"));
				
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO singleTxnFetch(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "singleTxnFetch_service";
		RemitAPIResponseDTO remitAPIResDTO = new RemitAPIResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("relatedRefNo", "relatedRefNo", remitAPIReqDTO.getRelatedRefNo());
		siteValidation.checkSpaceValueEntered("relatedRefNo", "relatedRefNo", remitAPIReqDTO.getRelatedRefNo());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
				
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.singleTxnFetch(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling singleTxnFetch ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("message") == null ? "" : resultMap.get("message"));
				remitAPIResDTO.setStatusFlag(resultMap.get("txnStatus") == null ? "" : resultMap.get("txnStatus"));
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong." : resultMap.get("message"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		//select
		
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		if("OEQ".equals(remitAPIReqDTO.getGroupId())) {

			EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
			UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From Deal booking : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-006"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");
			remitAPIReqDTO2.setLien_mark("Success");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"DEAL");
			Logger.log("monitor_status_outrem DEAL booking: " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one DEAL booking:: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		}
		
		return remitAPIResDTO;
	}
	public RemitAPIResponseDTO updateHoldMarkingService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "updateHoldMarking_service"; 
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
		UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
		
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		ArrayList txnData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl ::" , "EquitasIntegrationService.java",logname , t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		
		String accountNumber = "", sendAccId = "",txnAmount="";
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			accountNumber	= (temp[45] == null ? "" : temp[45]).trim();	
			txnAmount =(temp[7] == null ? "" : temp[7]).trim();	
		}
		
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
		
		if(!"".equals(accountNumber))
			accountNumber = encDec.decryptString(accountNumber);
		
			remitAPIReqDTO.setDebitAccountNumber(accountNumber);	
			remitAPIReqDTO.setTransactionAmount(txnAmount);
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.updateHoldMarkingIntegration(remitAPIReqDTO);
			
		} 
		catch(Throwable t)
		{	
			Logger.log("4005 Error in calling getUpdateHoldMarkingIntegration service ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			if("SUCCESS".equalsIgnoreCase(resultMap.get("responseCode") == null ? "" : resultMap.get("responseCode")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("responseCode", resultMap.get("responseCode") == null ? "" : resultMap.get("responseCode"));
				userMap.put("holdNumber", resultMap.get("holdNumber") == null ? "" : resultMap.get("holdNumber"));
				userMap.put("executionType", resultMap.get("executionType") == null ? "" : resultMap.get("executionType"));
				userMap.put("balanceHoldAmount", resultMap.get("balanceHoldAmount") == null ? "" : resultMap.get("balanceHoldAmount"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);
				remitAPIReqDTO2.setLien_mark("Success");
			}
			else
			{
				remitAPIReqDTO2.setLien_mark("Fail");
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIReqDTO2.setLien_mark("Fail");
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		//select
		
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		
			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From updateHoldMarkingService; : " + remitAPIReqDTO2,"EquitasIntegrationService.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-003"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"HOLD_MARKING");
			Logger.log("monitor_status_outrem updateHoldMarkingService: " + remitAPIResDTO2,"EquitasIntegrationService.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one updateHoldMarkingService :: " + monitor_status_outrem_one,"EquitasIntegrationService.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		
			
		}
		
		return remitAPIResDTO;
	}
	
	// Deal Utilies
	
	public RemitAPIResponseDTO dealUtiliseService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "dealUtiliseService_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		EquitasIntegrationsController integContrl = new EquitasIntegrationsController();

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getDealUtiliseIntegration(remitAPIReqDTO);
			
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling accountFundTransfer ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			Logger.log(" 1161 InsertUpdateAccountFundTransferData Integration parseIMPSResponse resultHM : " + resultMap.get("status") , "API_Integrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			if("SUCCESS".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("responseTimeStamp", resultMap.get("responseTimeStamp") == null ? "" : resultMap.get("responseTimeStamp"));
				userMap.put("status", resultMap.get("status") == null ? "" : resultMap.get("status"));
				userMap.put("fmDealId", resultMap.get("fmDealId") == null ? "" : resultMap.get("fmDealId"));
				userMap.put("message", resultMap.get("message") == null ? "" : resultMap.get("message"));
				userMap.put("eventType", resultMap.get("eventType") == null ? "" : resultMap.get("eventType"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);
				//transaction moved to 203 status
 
				int updateTxnCloseResult = -1;
				try
				{
					ArrayList txnStatusUpdReq = new ArrayList();
					txnStatusUpdReq.add(remitAPIReqDTO.getGroupId());
					txnStatusUpdReq.add(remitAPIReqDTO.getRgtn());
					
					updateTxnCloseResult = integContrl.updateTxnCompleteStatus(txnStatusUpdReq);
					
					Logger.log(logname+" updateTxnCloseStatus update query status : " + updateTxnCloseResult , "EquitasIntegrations.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());
				}
				catch(Throwable t)
				{
					Logger.log(logname+" Error while calling updateTxnCloseStatus : " + updateTxnCloseResult, "EquitasIntegrations.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		
		//select
		
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		

			EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
			UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From dealUtiliseService; : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-004"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"DEAL");
			Logger.log("monitor_status_outrem dealUtiliseService: " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one dealUtiliseService :: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		
			
		}
		
		return remitAPIResDTO;
	}
	
	// Deal cancel
	
	public RemitAPIResponseDTO dealCancelService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "dealCancelService_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			Logger.log(" GetGroupId Check  : " + remitAPIReqDTO.getGroupId() , "API_Integrations.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());
			resultMap = etBankIntg.getDealCancelIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in  calling dealCancel ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			Logger.log(" Integration Before dealCancelData : " + resultMap + "  | " +  resultMap.get("apiStatus"), "API_Integrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			if("SUCCESS".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("responseTimeStamp", resultMap.get("responseTimeStamp") == null ? "" : resultMap.get("responseTimeStamp"));
				userMap.put("status", resultMap.get("status") == null ? "" : resultMap.get("status"));
				userMap.put("fmDealId", resultMap.get("fmDealId") == null ? "" : resultMap.get("fmDealId"));
				userMap.put("message", resultMap.get("message") == null ? "" : resultMap.get("message"));
				userMap.put("eventType", resultMap.get("eventType") == null ? "" : resultMap.get("eventType"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		//select
		
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		

			EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
			UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From Deal Cance; : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-005"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"DEAL");
			Logger.log("monitor_status_outrem DEAL Cance: " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one DEAL Cance:: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		
			
		}
		
		return remitAPIResDTO;
	}
	
	// Deal Book
	
	public RemitAPIResponseDTO dealBookService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "dealBook_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for  Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId("EQ"+remitAPIReqDTO.getRgtn());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getDealBookIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling dealBook ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			Logger.log("1436 apiStatus EquitasIntegrationService : " + resultMap.get("status") , "API_Integrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
			if("SUCCESS".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("externalReferenceId", resultMap.get("externalReferenceId") == null ? "" : resultMap.get("externalReferenceId"));
				userMap.put("responseTimeStamp", resultMap.get("responseTimeStamp") == null ? "" : resultMap.get("responseTimeStamp"));
				userMap.put("status", resultMap.get("status") == null ? "" : resultMap.get("status"));
				userMap.put("fmDealId", resultMap.get("fmDealId") == null ? "" : resultMap.get("fmDealId"));
				userMap.put("message", resultMap.get("message") == null ? "" : resultMap.get("message"));
				userMap.put("eventType", resultMap.get("eventType") == null ? "" : resultMap.get("eventType"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("status") == null ? "" : resultMap.get("status"));
				remitAPIResDTO.setResponseData(userList);
				
			}
			else
			{
				Logger.log("1458 apiStatus EquitasIntegrationService : " + resultMap.get("status") , "API_Integrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		//select
		
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		

			EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
			UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From Deal booking : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-006"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"DEAL");
			Logger.log("monitor_status_outrem DEAL booking: " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one DEAL booking:: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		}
		
		return remitAPIResDTO;
	}

	public RemitAPIResponseDTO singlepayout(EquitasSinglepayoutReqDTO remitAPIReqDTO) throws Throwable
	{
		String logname = "singlepayout_service";
		
		AUBankIntegrationResponseDTO remitAPIResDTO = new AUBankIntegrationResponseDTO();
		CountryController cntCntrl = new CountryController();

		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
		siteValidation.checkSpaceValueEntered("rgtn", "label.common.rgtn", remitAPIReqDTO.getRgtn());
				
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		TransactionController txnCtrl = new TransactionController();
		String tcsSubPurCodeStr ="",detailsOfPayment= "";
		ArrayList txnData = new ArrayList();
		ArrayList custFetchData = new ArrayList();
		TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		
		try
		{
			txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By getTransactionDtl" , "EquitasIntegrationService.java",logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		try
		{
			custFetchData = txnQueryCntrl.getItDelaration(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getRgtn());
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: Could Not Get Records By custFetchData" , "EquitasIntegrationService.java",logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		String subPurposeId ="",sourceOfFund="",recvAccNumber = "", beneFName = "", beneMName = "", beneLName = "", senderFName = "", senderMName = "", senderLName = "", recvAmount = "", accountNo = "", address1 = "", address2 = "", remitterPAN = "", recvAddress = "", recvAddress2 = "", emailId = "", recvNickName = "", address3 = "", address4 = "", recvAddress3 = "", recvAddress4 = "", intrmyagt1adrline1 = "", intrmyagt1adrline2 = "", intrmyagt1adrline3 = "", intrmyagt1adrline4 = "", remarks = "", studentId = "", studentName = "", recvState = "", recvCity = "", custType = "", euroCountry = "";
		String senderZip="",senderCity="",senderState="",senderCountry="",recvZip="",recvCountry="",senderCountryCode="";
		if(txnData != null && txnData.size() > 0)
		{
			String [] temp = (String []) txnData.get(0);
			
			remitAPIReqDTO.setUserId(temp[53] == null ? "" : temp[53]);
			remitAPIReqDTO.setTxnRefNo(temp[35] == null ? "" : temp[35]);		//txnRefNo
			remitAPIReqDTO.setCredttm(temp[4] == null ? "" : temp[4]);			//bookingDate	
			remitAPIReqDTO.setCustomerNo(temp[150] == null ? "" : temp[150]);	//loginId/cif
			remitAPIReqDTO.setRecvr(temp[179] == null ? "" : temp[179]);			//recvMicr
			remitAPIReqDTO.setInstrid(temp[0] == null ? "" : temp[0]);		//txnRefNo
			remitAPIReqDTO.setInstrid(temp[0] == null ? "" : temp[0]);		//cdtraccothrid
			subPurposeId = temp[91] == null ? "" : temp[91]; //subPurposeId
			sourceOfFund = temp[81] == null ? "" : temp[81]; //sourceOfFund
			
			remitAPIReqDTO.setSendCountry(temp[24] == null ? "" : temp[24]);	//recvCountryCode
			
			recvAccNumber = (temp[18] == null ? "" : temp[18]).trim(); //recvAccNumber
			beneFName 	= (temp[11] == null ? "" : temp[11]).trim();
			beneMName	= (temp[12] == null ? "" : temp[12]).trim();
			beneLName 	= (temp[13] == null ? "" : temp[13]).trim();
			senderFName = (temp[160] == null ? "" : temp[160]).trim();
			senderMName = (temp[161] == null ? "" : temp[161]).trim();
			senderLName = (temp[162] == null ? "" : temp[162]).trim();
			accountNo 	= (temp[45] == null ? "" : temp[45]).trim();
			address1	= (temp[170] == null ? "" : temp[170]).trim();
			address2	= (temp[171] == null ? "" : temp[171]).trim();
			remitterPAN	= (temp[172] == null ? "" : temp[172]).trim();
			recvAddress	= (temp[14] == null ? "" : temp[14]).trim();
			recvAddress2	= (temp[135] == null ? "" : temp[135]).trim();
			emailId 		= (temp[177] == null ? "" : temp[177]).trim();
			recvNickName	= (temp[10] == null ? "" : temp[10]).trim();
			remarks			= (temp[51] == null ? "" : temp[51]).trim();
			studentId		= (temp[112] == null ? "" : temp[112]).trim();	//payModeType4
			studentName		= (temp[114] == null ? "" : temp[114]).trim();	//payModeType5
			recvState		= (temp[68] == null ? "" : temp[68]).trim();	//recvState
			recvCity		= (temp[69] == null ? "" : temp[69]).trim();	//recvCity
			recvZip			= (temp[70] == null ? "" : temp[70]).trim();	//recvZip
			recvCountry		= (temp[180] == null ? "" : temp[180]).trim();	//recvCountry
			euroCountry		= temp[24] == null ? "" : temp[24];// recvCountryCode
			detailsOfPayment		= temp[169] == null ? "" : temp[169];
			recvAddress3 	= (recvState + " " + recvCity).trim().replaceAll("\\s+", " ");
			
			senderCity 		= temp[175] == null ? "" : temp[175];
			senderState		= temp[213] == null ? "" : temp[213];
			senderCountry	= temp[176] == null ? "" : temp[176];
			senderZip		= temp[214] == null ? "" : temp[214];
			senderCountryCode = temp[5] == null ? "" : temp[5];
			Logger.log("1 recvAccNumber : " + recvAccNumber , "EquitasIntegrationService.java","singlePayout", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			remitAPIReqDTO.setCdtraccccy(temp[25] == null ? "" : temp[25]);			//recvCurrencyCode
			remitAPIReqDTO.setFieldValueUltimateService(temp[110] == null ? "" : temp[110]);		//payModeType3
			remitAPIReqDTO.setInstdamt(temp[23] == null ? "" : temp[23]);			//recvAmount
			remitAPIReqDTO.setInstdamtccy(temp[25] == null ? "" : temp[25]);		//recvCurrencyCode	
			remitAPIReqDTO.setSndrChgCcy1(temp[25] == null ? "" : temp[25]);		//recvCurrencyCode	
			remitAPIReqDTO.setSndrChgAmt1("000");									//hard coded	
			remitAPIReqDTO.setDbtraccccy(temp[6] == null ? "" : temp[6]);			//sendCurrencyCode
			remitAPIReqDTO.setChrgbr(temp[168] == null ? "" : temp[168]);			//swiftChargeType
			remitAPIReqDTO.setTxnFee(temp[39] == null ? "" : temp[39]);				//groupTxnFee
			remitAPIReqDTO.setGstOnCharges(temp[97] == null ? "" : temp[97]);		//feeTax
			remitAPIReqDTO.setCurrencyConversionTax(temp[167] == null ? "" : temp[167]);		//gstAmount
			remitAPIReqDTO.setTcsAmount(temp[164] == null ? "" : temp[164]);					//gstAmount
			remitAPIReqDTO.setTotalTcsTaxableAmount(temp[166] == null ? "" : temp[166]);		//isTCSApplied									//itDeclaration
			remitAPIReqDTO.setCdtrtwnnm(temp[69] == null ? "" : temp[69]);			//cdtrtwnnm
			remitAPIReqDTO.setCdtrctry(temp[24] == null ? "" : temp[24]);			//cdtrctry
			remitAPIReqDTO.setXchgrate(temp[71] == null ? "" : temp[71]);			//xchgrate CONVERSIONRATEAPPLIED
			//remitAPIReqDTO.setEqvtamt(temp[86] == null ? "" : temp[86]);			//enteredAmount
			remitAPIReqDTO.setEqvtamt("");											//enteredAmount
			remitAPIReqDTO.setCdtragtbicfi(temp[179] == null ? "" : temp[179]);		//recvMicr
			//remitAPIReqDTO.setCdtragtbicfi("");										//recvMicr
			remitAPIReqDTO.setPurpcd(temp[211] == null ? "" : temp[211]);				//purposeCode
			//remitAPIReqDTO.setPurpprtry(temp[55] == null ? "" : temp[55]);			//purposeDesc
			remitAPIReqDTO.setPurpprtry("");										//purposeDesc			
			remitAPIReqDTO.setDbtrtwnnm(temp[175] == null ? "" : temp[175]);		//city
			remitAPIReqDTO.setDbtrctry(temp[5] == null ? "" : temp[5]);				//country
			remitAPIReqDTO.setForeignBankCharges(temp[40] == null ? "" : temp[40]);	//custTxnFee
			remitAPIReqDTO.setLRSUtilizedAmt(temp[113]);
				
			 if("EU".equalsIgnoreCase(remitAPIReqDTO.getSendCountry()) && recvState.indexOf(",") > -1)
			 {
				 euroCountry = recvState.split(",",-1)[1];

				 if(null != euroCountry && !"".equals(euroCountry))
					 remitAPIReqDTO.setCdtrctry(euroCountry);						//cdtrctry
			}
			 			 			 
			address3 = (temp[173] == null ? "" : temp[173]).trim();		//address3
			address4 = (temp[174] == null ? "" : temp[174]).trim();		//address4
			
			remitAPIReqDTO.setAdditionalField1(temp[178] == null ? "" : temp[178]);		//customerType

			String customerType = temp[178] == null ? "" : temp[178];
			custType = temp[178] == null ? "" : temp[178];
			String isLrsApplication = "N";
			
			if("LRS".equalsIgnoreCase(temp[178] == null ? "" : temp[178]))
			{
				customerType = "OTHERS";
				isLrsApplication = "Y";
			}
			
			remitAPIReqDTO.setFieldValueCUSTOMER_TYPE(customerType);
			remitAPIReqDTO.setLrsApplication(temp[165]);
							
			if("S1107LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()))
				remitAPIReqDTO.setAdditionalField2("LOAN");		//source of funds
			else
				remitAPIReqDTO.setAdditionalField2((temp[143] == null ? "" : temp[143]).trim());	//source of funds
			
			if("S1107LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()))
				remitAPIReqDTO.setPurpcd(temp[187] == null ? "" : temp[187]);		//RbiPurposeCode
			
			String LRSTAXRULE_LRS1	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS1") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS1")).trim().toUpperCase();
			String LRSTAXRULE_LRS2	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS2") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS2")).trim().toUpperCase();
			String LRSTAXRULE_LRS3	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS3") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS3")).trim().toUpperCase();
			String LRSTAXRULE_LRS4	= (EnvProperties.getPropertyValue("LRSTAXRULE_LRS4") == null ? "" : EnvProperties.getPropertyValue("LRSTAXRULE_LRS4")).trim().toUpperCase();
			
			String purpose = (remitAPIReqDTO.getPurpcd() == null ? "" : remitAPIReqDTO.getPurpcd()).trim().toUpperCase();
			
			if(!"".equals(LRSTAXRULE_LRS1 == null ? "" : LRSTAXRULE_LRS1) && !"".equals(purpose) && LRSTAXRULE_LRS1.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS1");
			
			if(!"".equals(LRSTAXRULE_LRS2 == null ? "" : LRSTAXRULE_LRS2) && !"".equals(purpose) && LRSTAXRULE_LRS2.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS2");
			
			if(!"".equals(LRSTAXRULE_LRS3 == null ? "" : LRSTAXRULE_LRS3) && !"".equals(purpose) && LRSTAXRULE_LRS3.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS3");
			
			if(!"".equals(LRSTAXRULE_LRS4 == null ? "" : LRSTAXRULE_LRS4) && !"".equals(purpose) && LRSTAXRULE_LRS4.indexOf(","+(purpose)+",") > -1)
				remitAPIReqDTO.setLrsTaxRule("LRS4");
			
			if("S1107LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S1107WITHOUTLOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305WITHOUTLOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || "S0305LOAN".equalsIgnoreCase((temp[93] == null ? "" : temp[93]).trim()) || ((temp[93] == null ? "" : temp[93]).trim()).length() > 5)
				remitAPIReqDTO.setPurpcd(temp[211] == null ? "" : temp[211]);		//RbiPurposeCode
		}
		
		if(custFetchData != null && custFetchData.size() > 0)
		{
			String [] temp1 = (String []) custFetchData.get(0);
			String itDeclaration = temp1[0] == null ? "" : temp1[0];
			if("Y".equals(itDeclaration))
			{
				remitAPIReqDTO.setItDeclaration("YES");
			}
			else
			{
				remitAPIReqDTO.setItDeclaration("NO");
			}
		}
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption(); //recvAPIReqDto.getGroupId());
			
			if(!"".equals(recvAccNumber))
				recvAccNumber = encDec.decryptString(recvAccNumber);
			
			if(!"".equals(beneFName))
				beneFName = encDec.decryptString(beneFName);
			
			if(!"".equals(beneMName))
				beneMName = encDec.decryptString(beneMName);
			
			if(!"".equals(beneLName))
				beneLName = encDec.decryptString(beneLName);
			
			if(!"".equals(senderFName))
				senderFName = encDec.decryptString(senderFName);
			
			if(!"".equals(senderMName))
				senderMName = encDec.decryptString(senderMName);
			
			if(!"".equals(senderLName))
				senderLName = encDec.decryptString(senderLName);
			
			if(!"".equals(accountNo))
				accountNo = encDec.decryptString(accountNo);
			
			if(!"".equals(address1))
				address1 = encDec.decryptString(address1);
			
			if(!"".equals(address2))
				address2 = encDec.decryptString(address2);
			
			if(!"".equals(address3))
				address3 = encDec.decryptString(address3);
			
			if(!"".equals(address4))
				address4 = encDec.decryptString(address4);
			
			if(!"".equals(remitterPAN))
				remitterPAN = encDec.decryptString(remitterPAN);

			if(!"".equals(recvAddress))
				recvAddress = encDec.decryptString(recvAddress);

			if(!"".equals(recvAddress2))
				recvAddress2 = encDec.decryptString(recvAddress2);
			
			if(!"".equals(emailId))
				emailId = encDec.decryptString(emailId);
			
			if("null".equalsIgnoreCase(senderFName))
				senderFName = "";
			
			if("null".equalsIgnoreCase(senderMName))
				senderMName = "";
			
			if("null".equalsIgnoreCase(senderLName))
				senderLName = "";
			
			Logger.log("2 recvAccNumber : " + recvAccNumber , "EquitasIntegrationService.java","singlePayout", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			String beneName = ((beneFName == null ? "" : (beneFName+ " "))+(beneMName == null ? "" : (beneMName+ " "))+(beneLName == null ? "" : beneLName)).trim().replaceAll("\\s+", " ");
			String senderName = ((senderFName == null ? "" : (senderFName+ " "))+(senderMName == null ? "" : (senderMName+ " "))+(senderLName == null ? "" : senderLName)).trim().replaceAll("\\s+", " ");
			
			String ibanNo = "", recvAccNo = "";
			
			String regex = "^(?=.*[a-zA-Z])(?=.*[0-9])[A-Za-z0-9]+$";
			
			Pattern p = Pattern.compile(regex);
						
			if(!"".equals(recvAccNumber))
			{
				if((p.matcher(recvAccNumber)).matches())
				{
					ibanNo = recvAccNumber;
					remitAPIReqDTO.setCdtracctiban((ibanNo).trim());			//ibanNo
				}
				else
				{
					recvAccNo = recvAccNumber;
					remitAPIReqDTO.setCdtraccothrid((recvAccNo).trim()); //recvAccNumber
				}
			}
			
			Logger.log("3 recvAccNo : " + recvAccNo + "\n ibanNo : " + ibanNo , "EquitasIntegrationService.java","singlePayout", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			Logger.log("3 recvAccNo : " + remitAPIReqDTO.getCdtraccothrid() + "\n ibanNo : " + remitAPIReqDTO.getCdtracctiban() , "EquitasIntegrationService.java","singlePayout", null, Logger.INFO,remitAPIReqDTO.getGroupId());
						
			remitAPIReqDTO.setDbtraccnm(senderName);			
			
			remitAPIReqDTO.setDbtracctiban((accountNo).trim()); //accountNo
			remitAPIReqDTO.setDbtraccothrid((accountNo).trim()); //accountNo
			
			Logger.log("3 recvAccNo : " + recvAccNo + "\n ibanNo : " + ibanNo , "EquitasIntegrationService.java","singlePayout", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			
			String curremtDate = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(Calendar.getInstance().getTime());
			remitAPIReqDTO.setReqdexctndt((curremtDate).trim()); 		//curremtDate
			remitAPIReqDTO.setActivationDate((curremtDate).trim()); 	//curremtDate
			remitAPIReqDTO.setRemitterPAN((remitterPAN).trim()); 		//remitterPAN
			remitAPIReqDTO.setAadharSeedingStatus("NO");				//aadharSeedingStatus
			
			remitAPIReqDTO.setDbtremailadr(emailId);					//emailId
			
			//if("LRS".equalsIgnoreCase(custType))
				//address3 = "INDIA";
			
			if (senderName != null)
			{
			    senderName = senderName.trim();

			    if (senderName.length() > 140)
			    {
			        senderName = senderName.substring(0, 140);
			    }
			}

			remitAPIReqDTO.setDbtrnm(senderName);

			address1 = (address1 != null && !"NA".equalsIgnoreCase(address1.trim())) ? address1.trim().toUpperCase(): "";
			address2 = (address2 != null && !"NA".equalsIgnoreCase(address2.trim())) ? address2.trim().toUpperCase(): "";
			address3 = (address3 != null && !"NA".equalsIgnoreCase(address3.trim())) ? address3.trim().toUpperCase(): "";
			senderCity = (senderCity != null && !"NA".equalsIgnoreCase(senderCity.trim()))? senderCity.trim().toUpperCase()	: "";
			senderState = (senderState != null && !"NA".equalsIgnoreCase(senderState.trim()))? senderState.trim().toUpperCase()	: "";
			senderCountry = (senderCountry != null && !"NA".equalsIgnoreCase(senderCountry.trim()))	? senderCountry.trim().toUpperCase(): "";
			senderZip = (senderZip != null && !"NA".equalsIgnoreCase(senderZip.trim())) ? senderZip.trim().toUpperCase(): "";
			
			ArrayList txnSenderState = new ArrayList<String[]>();
			String senderStateDesc = "";
			try {
				txnSenderState = cntCntrl.getStateCodeDetailsFRM(senderCountryCode, senderState,remitAPIReqDTO.getGroupId());

			} catch (Throwable t) {
				Logger.log("4003 Error in getStateCodeDetails method ", "API_Receiver.java", logname, t,
						Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			if (txnSenderState != null && txnSenderState.size() > 0) {
				String[] temp1  = (String[]) txnSenderState.get(0);
				senderStateDesc   = temp1[1] == null ? "" : temp1[1];
			}


			String addressPart = (address1 + " " + address2 + " " + address3).replaceAll("\\s+", " ").trim();

			List<String> priorityChunks = new ArrayList<>();

			String cityZip = "";
			if (!senderCity.isEmpty() && !senderZip.isEmpty()) {
				cityZip = senderCity + "-" + senderZip;
			} else if (!senderCity.isEmpty()) {
				cityZip = senderCity;
			} else if (!senderZip.isEmpty()) {
				cityZip = senderZip;
			}
			if (!cityZip.isEmpty())
				priorityChunks.add(cityZip);

			String stateChunk = "";
			if (!senderStateDesc.isEmpty()) {
				stateChunk = senderStateDesc + ",";
			}
			if (!stateChunk.isEmpty())
				priorityChunks.add(stateChunk);

			if (!senderCountry.isEmpty())
				priorityChunks.add(senderCountry);

			Logger.log("addressPart: [" + addressPart + "] | priorityChunks: " + priorityChunks,"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

			String sline1 = "", sline2 = "", sline3 = "";
			String sline4 = ""; // Always empty

			StringBuilder line1 = new StringBuilder();
			StringBuilder line2Address = new StringBuilder();

			if (!addressPart.isEmpty()) {
				for (String word : addressPart.split(" ")) {
					if (word.isEmpty())
						continue;
					if (line1.length() == 0) {
						if (word.length() <= 35) {
							line1.append(word);
						} else {
							line1.append(word.substring(0, 35));
							String rest = word.substring(35);
							if (!rest.isEmpty()) {
								if (line2Address.length() == 0)
									line2Address.append(rest);
								else if (line2Address.length() + 1 + rest.length() <= 35)
									line2Address.append(" ").append(rest);
							}
						}
					} else if (line1.length() + 1 + word.length() <= 35) {
						line1.append(" ").append(word);
					} else {
						if (line2Address.length() == 0) {
							line2Address.append(word.length() <= 35 ? word : word.substring(0, 35));
						} else if (line2Address.length() + 1 + word.length() <= 35) {
							line2Address.append(" ").append(word);
						}

					}
				}
			}

			Logger.log("line1 filled: [" + line1 + "] | line2Address pool: [" + line2Address + "]",	"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

			boolean fitted = false;

			while (!fitted) {
				StringBuilder tempLine2 = new StringBuilder(line2Address.toString());
				StringBuilder tempLine3 = new StringBuilder();
				boolean overflow = false;

				for (String chunk : priorityChunks) {
					String c = chunk.length() > 35 ? chunk.substring(0, 35) : chunk;

					if (tempLine2.length() == 0) {
						tempLine2.append(c);
					} else if (tempLine2.length() + 1 + c.length() <= 35) {
						tempLine2.append(" ").append(c);
					} else if (tempLine3.length() == 0) {
						tempLine3.append(c);
					} else if (tempLine3.length() + 1 + c.length() <= 35) {
						tempLine3.append(" ").append(c);
					} else {
						overflow = true;
						break;
					}
				}

				if (!overflow) {
					sline2 = tempLine2.toString().trim();
					sline3 = tempLine3.toString().trim();
					fitted = true;
				} else {
					String l2 = line2Address.toString().trim();
					if (l2.isEmpty()) {
						Logger.log("Priority chunks too large for line2+line3, placing best fit.",
								"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
						StringBuilder tL2 = new StringBuilder();
						StringBuilder tL3 = new StringBuilder();
						for (String chunk : priorityChunks) {
							String c = chunk.length() > 35 ? chunk.substring(0, 35) : chunk;
							if (tL2.length() == 0)
								tL2.append(c);
							else if (tL2.length() + 1 + c.length() <= 35)
								tL2.append(" ").append(c);
							else if (tL3.length() == 0)
								tL3.append(c);
							else if (tL3.length() + 1 + c.length() <= 35)
								tL3.append(" ").append(c);
						}
						sline2 = tL2.toString().trim();
						sline3 = tL3.toString().trim();
						fitted = true;
					} else {
						int lastSpace = l2.lastIndexOf(" ");
						line2Address = lastSpace == -1 ? new StringBuilder()
								: new StringBuilder(l2.substring(0, lastSpace));

						Logger.log("Trimmed line2Address for priority space: [" + line2Address + "]",
								"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
					}
				}
			}

			sline1 = line1.toString().trim();

			if (sline1.length() > 35) {
				Logger.log("sline1 > 35 truncating: [" + sline1 + "]", "EquitasIntegrationService.java", logname, null,
						remitAPIReqDTO.getGroupId());
				sline1 = sline1.substring(0, 35).trim();
			}
			if (sline2.length() > 35) {
				Logger.log("sline2 > 35 truncating: [" + sline2 + "]", "EquitasIntegrationService.java", logname, null,
						remitAPIReqDTO.getGroupId());
				sline2 = sline2.substring(0, 35).trim();
			}
			if (sline3.length() > 35) {
				Logger.log("sline3 > 35 truncating: [" + sline3 + "]", "EquitasIntegrationService.java", logname, null,
						remitAPIReqDTO.getGroupId());
				sline3 = sline3.substring(0, 35).trim();
			}

			Logger.log(
					"Sender Address Lines => " + "sline1: [" + sline1 + "] len=" + sline1.length() + " | " + "sline2: ["
							+ sline2 + "] len=" + sline2.length() + " | " + "sline3: [" + sline3 + "] len="
							+ sline3.length(),
					"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

			remitAPIReqDTO.setDbtradrline1(sline1);
			remitAPIReqDTO.setDbtradrline2(sline2);
			remitAPIReqDTO.setDbtradrline3(sline3);
			remitAPIReqDTO.setDbtradrline4(sline4); // Always empty

			GroupPurpose purposeCntrl = new GroupPurpose();
 
		    ArrayList<String[]> tcsPurposeCodeList = new ArrayList<>();

			try {
			   
			    tcsPurposeCodeList = purposeCntrl.getSubPurposeTCS(remitAPIReqDTO.getGroupId(), subPurposeId);
			} catch (Throwable t) {
			    Logger.log(
			        "Exception while fetching OBPM TCS Sub-Purpose details: " + t.getMessage(),
			        "API_Transactions.java",
			        "Transactions_TCS_" + remitAPIReqDTO.getChannelId(),
			        t,
			        Logger.CRITICAL,
			        remitAPIReqDTO.getGroupId()
			    );
			    // Fallback to empty list to trigger controlled error flow
			    tcsPurposeCodeList = new ArrayList<>();
			}

			if (tcsPurposeCodeList == null || tcsPurposeCodeList.isEmpty()) {
			    Logger.log(
			        "OBPM  TCS sub-purpose code data is missing or not returned by controller",
			        "EquitasIntegrationService.java",logname,
			        null,
			        Logger.ERROR,
			        remitAPIReqDTO.getGroupId()
			    );
			    throw new Exception("OBPM TCS sub-purpose code data is missing");
			}

			String[] tcsSubPurposeCode = tcsPurposeCodeList.get(0);
				tcsSubPurCodeStr = (tcsSubPurposeCode != null && tcsSubPurposeCode.length > 1 && tcsSubPurposeCode[1] != null)
			        ? tcsSubPurposeCode[1].trim()
			        : "";

			Logger.log(
			    "Fetched TCS SubPurposeCode: " + tcsSubPurCodeStr,
			    "EquitasIntegrationService.java",logname,
			    null,
			    Logger.INFO,
			    remitAPIReqDTO.getGroupId()
			);

			String tcsDeclarationAmountInINR = null;
			try {
			    tcsDeclarationAmountInINR = txnCtrl.getExternalTransacvtionData(
			        remitAPIReqDTO.getGroupId(),
			        remitAPIReqDTO.getUserId()
			    );
			} catch (Throwable t) {
			    Logger.log(
			        "Error fetching external transaction amount: " + t.getMessage(),
			        "EquitasIntegrationService.java",logname,
			        t,
			        Logger.ERROR,
			        remitAPIReqDTO.getGroupId()
			    );
			}

			if (tcsDeclarationAmountInINR == null || tcsDeclarationAmountInINR.trim().isEmpty()) {
			    tcsDeclarationAmountInINR = "0.00";
			    Logger.log(
			        "External Transaction Amount is null/empty - defaulting to 0.00",
			        "EquitasIntegrationService.java",logname,
			        null,
			        Logger.WARNING,
			        remitAPIReqDTO.getGroupId()
			    );
			}

			remitAPIReqDTO.setA2Amount(tcsDeclarationAmountInINR);

			String finalSourceOfFund = "N"; 
			try {
			    if ("S0305".equals(tcsSubPurCodeStr) || "S1107".equals(tcsSubPurCodeStr)) {
			        if (sourceOfFund != null && !sourceOfFund.trim().isEmpty()) {
			            String src = sourceOfFund.trim().toLowerCase();
			            if ("savings".equals(src)) {
			                finalSourceOfFund = "S";
			            } else if ("education loan".equals(src)) {
			                finalSourceOfFund = "E";
			            } else {
			                finalSourceOfFund = "N";
			            }
			        }
			    }

			    remitAPIReqDTO.setSourceofFunds(finalSourceOfFund);

			    Logger.log(
			        "OBPM Resolved Source of Funds: Input=" + sourceOfFund + ", Final=" + finalSourceOfFund,
			        "EquitasIntegrationService.java",logname,
			        null,
			        Logger.INFO,
			        remitAPIReqDTO.getGroupId()
			    );

			} catch (Throwable t) {
			    Logger.log(
			        "OBPM Error while resolving Source of Funds: " + t.getMessage(),
			        "EquitasIntegrationService.java",logname,
			        t,
			        Logger.ERROR,
			        remitAPIReqDTO.getGroupId()
			    );
			    remitAPIReqDTO.setSourceofFunds("N");
			}

			remitAPIReqDTO.setMccCode("");

			Logger.log(
			    "OBPM TCS Data Prepared Successfully | A2Amount=" + remitAPIReqDTO.getA2Amount()
			    + " | SubPurposeCode=" + tcsSubPurCodeStr
			    + " | SourceOfFunds=" + remitAPIReqDTO.getSourceofFunds(),
			    "EquitasIntegrationService.java",logname,
			    null,
			    Logger.INFO,
			    remitAPIReqDTO.getGroupId()
			);
			
			if (beneName != null)
			{
			    beneName = beneName.trim();

			    if (beneName.length() > 140)
			    {
			        beneName = beneName.substring(0, 140);
			    }
			}

			remitAPIReqDTO.setCdtrnm(beneName);

			
			
			recvAddress  = (recvAddress != null && !"NA".equalsIgnoreCase(recvAddress.trim())) ? recvAddress.trim().toUpperCase() : "";
			recvAddress2 = (recvAddress2 != null && !"NA".equalsIgnoreCase(recvAddress2.trim())) ? recvAddress2.trim().toUpperCase() : "";
			recvAddress3 = (recvAddress3 != null && !"NA".equalsIgnoreCase(recvAddress3.trim())) ? recvAddress3.trim().toUpperCase() : "";
			recvAddress4 = (recvAddress4 != null && !"NA".equalsIgnoreCase(recvAddress4.trim())) ? recvAddress4.trim().toUpperCase() : "";
			recvCity     = (recvCity != null && !"NA".equalsIgnoreCase(recvCity.trim())) ? recvCity.trim().toUpperCase() : "";
			recvState    = (recvState != null && !"NA".equalsIgnoreCase(recvState.trim())) ? recvState.trim().toUpperCase() : "";
			recvCountry  = (recvCountry != null && !"NA".equalsIgnoreCase(recvCountry.trim())) ? recvCountry.trim().toUpperCase() : "";
			recvZip = (recvZip != null && !"NA".equalsIgnoreCase(recvZip.trim())) ? recvZip.trim().toUpperCase() : "";
			
			ArrayList txnRecvState = new ArrayList<String[]>();
			String recvStateDesc = "";
			try {
				txnRecvState = cntCntrl.getStateCodeDetailsFRM(euroCountry, recvState,remitAPIReqDTO.getGroupId());// recvCountryCode

			} catch (Throwable t) {
				Logger.log("4003 Error in getStateCodeDetails method ", "API_Receiver.java", logname, t,
						Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			if (txnRecvState != null && txnRecvState.size() > 0) {
				String[] temp1  = (String[]) txnRecvState.get(0);
				recvStateDesc   = temp1[1] == null ? "" : temp1[1];
			}

			String recvAddressPart = (recvAddress + " " + recvAddress2 + " " + recvAddress3 + " " + recvAddress4)
			                          .replaceAll("\\s+", " ").trim();

			List<String> recvPriorityChunks = new ArrayList<>();

			// Chunk 1: CITY-ZIP
			String recvCityZip = "";
			if (!recvCity.isEmpty() && !recvZip.isEmpty()) {
			    recvCityZip = recvCity + "-" + recvZip;
			} else if (!recvCity.isEmpty()) {
			    recvCityZip = recvCity;
			} else if (!recvZip.isEmpty()) {
			    recvCityZip = recvZip;
			}
			if (!recvCityZip.isEmpty()) recvPriorityChunks.add(recvCityZip);

			// Chunk 2: STATE,
			if (!recvStateDesc.isEmpty()) recvPriorityChunks.add(recvStateDesc + ",");

			// Chunk 3: COUNTRY
			if (!recvCountry.isEmpty()) recvPriorityChunks.add(recvCountry);

			Logger.log("recvAddressPart: [" + recvAddressPart + "] | recvPriorityChunks: " + recvPriorityChunks,
			    "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

			StringBuilder recvLine1        = new StringBuilder();
			StringBuilder recvLine2Address = new StringBuilder();

			if (!recvAddressPart.isEmpty()) {
			    for (String word : recvAddressPart.split(" ")) {
			        if (word.isEmpty()) continue;
			        if (recvLine1.length() == 0) {
			            if (word.length() <= 35) {
			                recvLine1.append(word);
			            } else {
			                recvLine1.append(word.substring(0, 35));
			                String rest = word.substring(35);
			                if (!rest.isEmpty()) {
			                    if (recvLine2Address.length() == 0) recvLine2Address.append(rest);
			                    else if (recvLine2Address.length() + 1 + rest.length() <= 35)
			                        recvLine2Address.append(" ").append(rest);
			                }
			            }
			        } else if (recvLine1.length() + 1 + word.length() <= 35) {
			            recvLine1.append(" ").append(word);
			        } else {
			            if (recvLine2Address.length() == 0) {
			                recvLine2Address.append(word.length() <= 35 ? word : word.substring(0, 35));
			            } else if (recvLine2Address.length() + 1 + word.length() <= 35) {
			                recvLine2Address.append(" ").append(word);
			            }
			            // else: lost
			        }
			    }
			}

			Logger.log("recvLine1 filled: [" + recvLine1 + "] | recvLine2Address pool: [" + recvLine2Address + "]",
			    "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

			String rLine1 = "", rLine2 = "", rLine3 = "";
			String rLine4 = ""; // Always empty
			boolean recvFitted = false;

			while (!recvFitted) {
			    StringBuilder recvTempLine2 = new StringBuilder(recvLine2Address.toString());
			    StringBuilder recvTempLine3 = new StringBuilder();
			    boolean recvOverflow = false;

			    for (String chunk : recvPriorityChunks) {
			        String c = chunk.length() > 35 ? chunk.substring(0, 35) : chunk;

			        if (recvTempLine2.length() == 0) {
			            recvTempLine2.append(c);
			        } else if (recvTempLine2.length() + 1 + c.length() <= 35) {
			            recvTempLine2.append(" ").append(c);
			        } else if (recvTempLine3.length() == 0) {
			            recvTempLine3.append(c);
			        } else if (recvTempLine3.length() + 1 + c.length() <= 35) {
			            recvTempLine3.append(" ").append(c);
			        } else {
			            recvOverflow = true;
			            break;
			        }
			    }

			    if (!recvOverflow) {
			        rLine2 = recvTempLine2.toString().trim();
			        rLine3 = recvTempLine3.toString().trim();
			        recvFitted = true;
			    } else {
			        String l2 = recvLine2Address.toString().trim();
			        if (l2.isEmpty()) {
			            // Priority itself too large - best fit
			            Logger.log("Recv priority chunks too large for rLine2+rLine3, placing best fit.",
			                "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
			            StringBuilder tL2 = new StringBuilder();
			            StringBuilder tL3 = new StringBuilder();
			            for (String chunk : recvPriorityChunks) {
			                String c = chunk.length() > 35 ? chunk.substring(0, 35) : chunk;
			                if (tL2.length() == 0) tL2.append(c);
			                else if (tL2.length() + 1 + c.length() <= 35) tL2.append(" ").append(c);
			                else if (tL3.length() == 0) tL3.append(c);
			                else if (tL3.length() + 1 + c.length() <= 35) tL3.append(" ").append(c);
			            }
			            rLine2 = tL2.toString().trim();
			            rLine3 = tL3.toString().trim();
			            recvFitted = true;
			        } else {
			            int lastSpace = l2.lastIndexOf(" ");
			            recvLine2Address = lastSpace == -1
			                ? new StringBuilder()
			                : new StringBuilder(l2.substring(0, lastSpace));

			            Logger.log("Trimmed recvLine2Address for priority space: [" + recvLine2Address + "]",
			                "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
			        }
			    }
			}

			rLine1 = recvLine1.toString().trim();

			if (rLine1.length() > 35) {
			    Logger.log("rLine1 > 35 truncating: [" + rLine1 + "]",
			        "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
			    rLine1 = rLine1.substring(0, 35).trim();
			}
			if (rLine2.length() > 35) {
			    Logger.log("rLine2 > 35 truncating: [" + rLine2 + "]",
			        "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
			    rLine2 = rLine2.substring(0, 35).trim();
			}
			if (rLine3.length() > 35) {
			    Logger.log("rLine3 > 35 truncating: [" + rLine3 + "]",
			        "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());
			    rLine3 = rLine3.substring(0, 35).trim();
			}

			Logger.log("Receiver Address Lines => "
			    + "rLine1: [" + rLine1 + "] len=" + rLine1.length() + " | "
			    + "rLine2: [" + rLine2 + "] len=" + rLine2.length() + " | "
			    + "rLine3: [" + rLine3 + "] len=" + rLine3.length(),
			    "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

			remitAPIReqDTO.setCdtradrline1(rLine1);
			remitAPIReqDTO.setCdtradrline2(rLine2);
			remitAPIReqDTO.setCdtradrline3(rLine3);
			remitAPIReqDTO.setCdtradrline4(rLine4); // Always empty
			
 
		}
		catch(Throwable t)
		{
			Logger.log("Error while decrypting data", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		if(null != recvNickName && !"".equals(recvNickName))
		{
			ArrayList<String> userData = new ArrayList<String>();
			userData.add(remitAPIReqDTO.getGroupId());
			userData.add(remitAPIReqDTO.getUserId());
			userData.add(""); //loginid
			userData.add(recvNickName);
			userData.add(""); // search
			
			ArrayList<String[]> result = new ArrayList<String[]>();
			ReceiverController recvCntrl = new ReceiverController();
			try
			{
				result  = recvCntrl.getReceiverDetails(userData);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getReceiverDetails method ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
	
			if(result != null && result.size() > 0)
			{	
				String [] temp	= (String [])result.get(0);				
				
				String cdtragtaccothridVal = temp[79] == null ? "" : temp[79];
				
				if(!"".equals((cdtragtaccothridVal)))
					cdtragtaccothridVal = cdtragtaccothridVal;
				
				remitAPIReqDTO.setIntrmyagt1bicfi(temp[75] == null ? "" : temp[75]);
				remitAPIReqDTO.setIntrmyagt1ctry(temp[78] == null ? "" : temp[78]);									
				remitAPIReqDTO.setCdtragtaccothrid(cdtragtaccothridVal);				
				intrmyagt1adrline1 = (temp[77] == null ? "" : temp[77]).trim().toUpperCase();
				
				// cr changes start from here
				String Rmtinfustrd1 = "";
				String Rmtinfustrd2 = "";
				String Rmtinfustrd3 = ""; 
				String Rmtinfustrd4 = "";
				String purposeCode = tcsSubPurCodeStr;
				String prefix = "PurpCode: " + purposeCode + ", ";
				String medicalInvoiceNo = studentId;
				
				// ================= EDUCATION PURPOSE =================
				if ("S0305".equals(purposeCode) || "S1107".equals(purposeCode)) {
				    
				    if ("".equals(studentId == null ? "" : studentId)) {
				        remitAPIResDTO.setStatus("F");
				        remitAPIResDTO.setErrorMessage("Student ID cannot be blank for Education purpose.");
				        return remitAPIResDTO;
				    }

				    if ("".equals(studentName == null ? "" : studentName)) {
				        remitAPIResDTO.setStatus("F");
				        remitAPIResDTO.setErrorMessage("Student Name cannot be blank for Education purpose.");
				        return remitAPIResDTO;
				    }

				    studentId = studentId.length() > 30 ? studentId.substring(0, 30) : studentId;
				    studentName = studentName.length() > 30 ? studentName.substring(0, 30) : studentName;

				    remarks = remarks == null ? "" : remarks;
				    remarks = remarks.length() > 50 ? remarks.substring(0, 50) : remarks;

				    String combined = prefix + remarks;
				    
				    Rmtinfustrd2 ="";
				    Rmtinfustrd3 = limit35("Student ID: " + studentId);
				    Rmtinfustrd4 = limit35("Student Name: " + studentName);
				    
				    Rmtinfustrd1=combined+" "+Rmtinfustrd2+" "+Rmtinfustrd3+" "+Rmtinfustrd4;
				}

				// ================= MEDICAL PURPOSE (S0304) =================
				else if ("S0304".equals(purposeCode)) {

					 if ("".equals(medicalInvoiceNo == null ? "" : medicalInvoiceNo)) {
					        remitAPIResDTO.setStatus("F");
					        remitAPIResDTO.setErrorMessage("Medical Invoice No cannot be blank for Medical purpose.");
					        return remitAPIResDTO;
					    }

				    medicalInvoiceNo = medicalInvoiceNo.length() > 30 ? medicalInvoiceNo.substring(0, 30) : medicalInvoiceNo;

				    remarks = remarks == null ? "" : remarks;
				    remarks = remarks.length() > 140 ? remarks.substring(0, 140) : remarks;

				    String combined = prefix + remarks;

				   // Rmtinfustrd1 = limit35(combined);
				    Rmtinfustrd2 = combined.length() > 35 ? limit35(combined.substring(35)) : "";
				    Rmtinfustrd3 = combined.length() > 70 ? limit35(combined.substring(70)) : "";
				    Rmtinfustrd4 = limit35("Medical Invoice No: " + medicalInvoiceNo);
				    
				    Rmtinfustrd1=combined+" "+Rmtinfustrd2+" "+Rmtinfustrd3+" "+Rmtinfustrd4;

				    
				}

				// ================= OTHER PURPOSES =================
				else {

				    remarks = remarks == null ? "" : remarks;

				    String combined = prefix + remarks;

				   // Rmtinfustrd1 = limit35(combined);
				    
				    combined = combined.length() > 140 ? combined.substring(0, 140) : combined;

				    Rmtinfustrd1 = combined;
				    Rmtinfustrd2 = "";
				    Rmtinfustrd3 = "";
				    Rmtinfustrd4 = "";
				}

				// ================= DETAILS OF PAYMENT =================
				detailsOfPayment = detailsOfPayment == null ? "" : detailsOfPayment;
				detailsOfPayment = detailsOfPayment.length() > 140 ? detailsOfPayment.substring(0, 140) : detailsOfPayment;

			 
				remitAPIReqDTO.setRmtinfustrd1(Rmtinfustrd1);
				remitAPIReqDTO.setRmtinfustrd2("");
				remitAPIReqDTO.setRmtinfustrd3("");
				remitAPIReqDTO.setRmtinfustrd4("");
				remitAPIReqDTO.setSndrToRcvrInfo1(detailsOfPayment);
 
			}
			String fullIntrAddr = (intrmyagt1adrline1 != null ? intrmyagt1adrline1.trim() : "");

			String intrLine1 = "";
			String intrLine2 = "";
			String intrLine3 = "";

			int len = fullIntrAddr.length();

			if (len > 0) {
			    intrLine1 = fullIntrAddr.substring(0, Math.min(35, len)).trim();

			    if (len > 35) {
			        intrLine2 = fullIntrAddr.substring(35, Math.min(70, len)).trim();
			    }

			    if (len > 70) {
			        intrLine3 = fullIntrAddr.substring(70, Math.min(105, len)).trim();
			    }
			}

			Logger.log("Intermediary Agent Address => "
			    + "intrLine1: [" + intrLine1 + "] len=" + intrLine1.length() + " | "
			    + "intrLine2: [" + intrLine2 + "] len=" + intrLine2.length() + " | "
			    + "intrLine3: [" + intrLine3 + "] len=" + intrLine3.length(),
			    "EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

			remitAPIReqDTO.setIntrmyagt1adrline1(intrLine1);
			remitAPIReqDTO.setIntrmyagt1adrline2(intrLine2);
			remitAPIReqDTO.setIntrmyagt1adrline3(intrLine3);
			
			remitAPIReqDTO.setIntrmyagt1adrline4("");
		}
		
		//get financial LRS utilzation amount
		String txnDateRange = "", txnDateFrom = "", txnDateTo = "";		
		BigDecimal totalFinancialAmountUS = new BigDecimal(0.00);
		BigDecimal txnLimitAmountTotal = new BigDecimal(0.00);
		
		try
		{
			txnDateRange = RGUtil.getFinancialYear();
			
			if(!"".equals(txnDateRange) && txnDateRange.indexOf("~") > -1)
			{	
				txnDateFrom = txnDateRange.split("~")[0];
				txnDateTo	= txnDateRange.split("~")[1];
			}
							
		    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
		    
		    if(!"".equals(txnDateFrom))
		    	txnDateFrom = (sdf2.format(sdf.parse(txnDateFrom)));
		    
		    if(!"".equals(txnDateTo))
		    	txnDateTo = (sdf2.format(sdf.parse(txnDateTo)));
							
			Logger.log(" getLoginId : " + remitAPIReqDTO.getUserId() + "\n txnDateRange : " + txnDateRange + " :: txnDateFrom :: " + txnDateFrom + " :: txnDateTo :: " + txnDateTo, "EquitasIntegrationService.java",logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getFinancialYear method : " + t, "EquitasIntegrationService.java",logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}

		String userid = remitAPIReqDTO.getUserId();
		
		String checkDplicatePan = (EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("CHECK_DUPLICATE_PAN_"+remitAPIReqDTO.getGroupId())).trim();
		
		if("Y".equalsIgnoreCase(checkDplicatePan))
		{
			//get duplicate pan user
			RGUserController rguser = new RGUserController();
			ArrayList userList = new ArrayList();
			
			try
			{
				userList = rguser.getDuplicatePan(remitAPIReqDTO.getGroupId(),remitAPIReqDTO.getUserId());
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getDuplicatePan method : " + t, "EquitasIntegrationService.java",logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			if(null != userList && userList.size() > 0)
			{
				userid = "";
				
				for (int i = 0; i < userList.size(); i++)
				{
					String [] temp = (String [])userList.get(i);
					
					userid += (temp[0] == null ? "" : temp[0])+",".trim();
				}
			}
			
			if(null != userid && !"".equals(userid))
			{
				userid = userid.replaceAll(",", "','");
				
				if(userid.endsWith(",'"))
					userid = userid.substring(0, userid.length()-2);
					
				userid = "'"+userid;
				
				if(!userid.endsWith("'"))
					userid = userid+"'";
			}
		}
		
		ArrayList txnLimit = new ArrayList();
		ArrayList txnLimitResultDaily = new ArrayList();
		String tcsDeclarationAmountInINR="";
		txnLimit.add(remitAPIReqDTO.getGroupId());
		txnLimit.add(userid);
		txnLimit.add(txnDateFrom);
		txnLimit.add(txnDateTo);
 
		GroupCurrencyRateController grcCntrl = new GroupCurrencyRateController();
		com.api.remitGuru.webapi.service.Transactions txnServ = new com.api.remitGuru.webapi.service.Transactions();		
		
		GroupController grpCntrl 	= new GroupController();
		ArrayList groupServiceData = new ArrayList<>();
		
		try
		{
			groupServiceData = grpCntrl.getGroupServiceList(remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in calling method getGroupServiceList ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
		int sendAmtDecimals = 0, roundingOption = 0; 
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] temp = (String[])groupServiceData.get(0);
			
			sendAmtDecimals	= Integer.parseInt(temp[29] == null ? "0" : temp[29]);
			roundingOption  = Integer.parseInt(temp[8] == null ? "0" : temp[8]);
		}
		
		if(null != remitAPIReqDTO.getLRSUtilizedAmt() && !"".equals(remitAPIReqDTO.getLRSUtilizedAmt()))
		{
			String LRSUtilizedAmt = ""+new BigDecimal(""+(remitAPIReqDTO.getLRSUtilizedAmt())).setScale(sendAmtDecimals,roundingOption);
			remitAPIReqDTO.setLRSUtilizedAmt(""+LRSUtilizedAmt);
		}
		
		if(null != remitAPIReqDTO.getXchgrate() && !"".equals(remitAPIReqDTO.getXchgrate()))
		{
			String xchgrate = ""+new BigDecimal(""+(remitAPIReqDTO.getXchgrate())).setScale(sendAmtDecimals,roundingOption);
			remitAPIReqDTO.setXchgrate(""+xchgrate);
		}
		
		//check mandatory request values
		String ORMMandateValueList = (EnvProperties.getPropertyValue("ORM_MANDATE_VALUE_LIST_"+remitAPIReqDTO.getGroupId()) == null ? "" : EnvProperties.getPropertyValue("ORM_MANDATE_VALUE_LIST_"+remitAPIReqDTO.getGroupId())).trim();

		if("".equals(remitAPIReqDTO.getCredttm() == null ? "" : remitAPIReqDTO.getCredttm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CREDTTM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CREDTTM Value cannot be blank.");			
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getCustomerNo() == null ? "" : remitAPIReqDTO.getCustomerNo()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CUSTOMERNO,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CUSTOMERNO Value cannot be blank.");
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getRecvr() == null ? "" : remitAPIReqDTO.getRecvr()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",RECVR,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("RECVR Value cannot be blank.");
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getInstrid() == null ? "" : remitAPIReqDTO.getInstrid()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",INSTRID,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("INSTRID Value cannot be blank.");
			return remitAPIResDTO;
		}	
		
		if("".equals(remitAPIReqDTO.getCdtraccothrid() == null ? "" : remitAPIReqDTO.getCdtraccothrid()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRACCOTHRID,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRACCOTHRID Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getCdtraccccy() == null ? "" : remitAPIReqDTO.getCdtraccccy()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRACCCCY,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRACCCCY Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getInstdamt() == null ? "" : remitAPIReqDTO.getInstdamt()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",INSTDAMT,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("INSTDAMT Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getInstdamtccy() == null ? "" : remitAPIReqDTO.getInstdamtccy()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",INSTDAMTCCY,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("INSTDAMTCCY Value cannot be blank.");
			return remitAPIResDTO;
		}
	
		if("".equals(remitAPIReqDTO.getCdtrnm() == null ? "" : remitAPIReqDTO.getCdtrnm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRNM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRNM Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getCdtradrline1() == null ? "" : remitAPIReqDTO.getCdtradrline1()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRADRLINE1,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRADRLINE1 Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getReqdexctndt() == null ? "" : remitAPIReqDTO.getReqdexctndt()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",REQDEXCTNDT,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("REQDEXCTNDT Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtraccccy() == null ? "" : remitAPIReqDTO.getDbtraccccy()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRACCCCY,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRACCCCY Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtraccnm() == null ? "" : remitAPIReqDTO.getDbtraccnm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRACCNM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRACCNM Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getChrgbr() == null ? "" : remitAPIReqDTO.getChrgbr()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CHRGBR,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CHRGBR Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtracctiban() == null ? "" : remitAPIReqDTO.getDbtracctiban()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRACCTIBAN,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRACCTIBAN Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtrnm() == null ? "" : remitAPIReqDTO.getDbtrnm()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRNM,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRNM Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtradrline1() == null ? "" : remitAPIReqDTO.getDbtradrline1()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRADRLINE1,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRADRLINE1 Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getDbtradrline2() == null ? "" : remitAPIReqDTO.getDbtradrline2()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",DBTRADRLINE2,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("DBTRADRLINE2 Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getActivationDate() == null ? "" : remitAPIReqDTO.getActivationDate()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",ACTIVATIONDATE,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("ACTIVATIONDATE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getPurpcd() == null ? "" : remitAPIReqDTO.getPurpcd()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",PURPCD,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("PURPCD Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getLrsTaxRule() == null ? "" : remitAPIReqDTO.getLrsTaxRule()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",LRSTAXRULE,") > -1 && "LRS".equalsIgnoreCase(custType))
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("LRSTAXRULE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getLrsApplication() == null ? "" : remitAPIReqDTO.getLrsApplication()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",LRSAPPLICATION,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("LRSAPPLICATION Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getRemitterPAN() == null ? "" : remitAPIReqDTO.getRemitterPAN()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",REMITTERPAN,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("REMITTERPAN Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getLRSUtilizedAmt() == null ? "" : remitAPIReqDTO.getLRSUtilizedAmt()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",LRSUTILIZEDAMT,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("LRSUTILIZEDAMT Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getCdtragtbicfi() == null ? "" : remitAPIReqDTO.getCdtragtbicfi()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CDTRAGTBICFI,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CDTRAGTBICFI Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getFieldValueUltimateService() == null ? "" : remitAPIReqDTO.getFieldValueUltimateService()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",COUNTRYPROVIDINGULTIMATESERVICE,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("COUNTRYPROVIDINGULTIMATESERVICE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		if("".equals(remitAPIReqDTO.getAdditionalField1() == null ? "" : remitAPIReqDTO.getAdditionalField1()) && !"".equals(ORMMandateValueList) && ORMMandateValueList.indexOf(",CUSTOMERTYPE,") > -1)
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("CUSTOMERTYPE Value cannot be blank.");
			return remitAPIResDTO;
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations equitasIntg = new EquitasIntegrations();
		/*
		AUBankIntegrationRequestDTO aubankAPIReqDTO = new AUBankIntegrationRequestDTO();
		
		aubankAPIReqDTO.setGroupId(remitAPIReqDTO.getGroupId());
		aubankAPIReqDTO.setUserId(remitAPIReqDTO.getUserId());
		aubankAPIReqDTO.setRgtn(remitAPIReqDTO.getRgtn());
		aubankAPIReqDTO.setTxnRefNo(remitAPIReqDTO.getTxnRefNo());
		*/
		
		try 
		{
			resultMap = equitasIntg.singlepayout(remitAPIReqDTO);	
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling singlepayout ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		String statusCode = "", subStatus = "";
		
		if(null != resultMap && resultMap.size() > 0)
		{
			ArrayList<Map<String,String>> customerList = new ArrayList<>();

			try
			{
				String MSGSTATUS = (String) resultMap.get("MSGSTATUS") == null ? "" : (String) resultMap.get("MSGSTATUS");
								
				Map<String, String> custDataMap = new HashMap<String, String>();
				
				custDataMap.put("txnrefno", (String) resultMap.get("txnrefno") == null ? "" : (String) resultMap.get("txnrefno"));
				custDataMap.put("endtoendid", (String) resultMap.get("endtoendid") == null ? "" : (String) resultMap.get("endtoendid"));
				custDataMap.put("sourceCode", (String) resultMap.get("sourceCode") == null ? "" : (String) resultMap.get("sourceCode"));
				custDataMap.put("instrid", (String) resultMap.get("instrid") == null ? "" : (String) resultMap.get("instrid"));
				custDataMap.put("TXNID", (String) resultMap.get("TXNID") == null ? "" : (String) resultMap.get("TXNID"));
				
				customerList.add(custDataMap);
				
				if(!"".equals((String) resultMap.get("resp") == null ? "" : (String) resultMap.get("resp")))
				{
					String resp = (String) resultMap.get("resp");
					
					if(!"".equals(resp) && resp.startsWith("["))
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(resp);
																					
						for (int i=0; i<arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
							
							custDataMap = new HashMap<String, String>();
							
							custDataMap.put("respCode", (String.valueOf(jsonProductObject.get("respCode")) == null ? "" : String.valueOf(jsonProductObject.get("respCode")).trim()));
							custDataMap.put("respDesc", (String.valueOf(jsonProductObject.get("respDesc")) == null ? "" : String.valueOf(jsonProductObject.get("respDesc")).trim()));
							
							if("PM-SAVE-002".equalsIgnoreCase( (String.valueOf(jsonProductObject.get("respCode")) == null ? "" : String.valueOf(jsonProductObject.get("respCode")).trim())))
							{
								statusCode = "190";
								subStatus = "19001";
							}
							else
							{
								statusCode = "192";
								subStatus = "19201";
							}
							
							customerList.add(custDataMap);
						}
					}				
				}
				
				if(!"".equals(MSGSTATUS == null ? "" : MSGSTATUS) && "FAILURE".equalsIgnoreCase(MSGSTATUS.trim()))
				{
					statusCode = "301";
					subStatus = "30104";
				}
			} 
			catch(Throwable t)
			{	
				Logger.log("4003 Error in parsing response data ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}
			
			if(!"".equals(subStatus) && !"".equals(statusCode))
			{				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setResponseData(customerList);
				remitAPIResDTO.setMessage(statusCode);
				remitAPIResDTO.setStatusFlag(subStatus);
				
				WiseIntegrationsController intgCntrl = new WiseIntegrationsController();
				ArrayList updTxnData = new ArrayList();
				
				updTxnData.add(remitAPIReqDTO.getGroupId());//0 groupId
				updTxnData.add(statusCode);//1 Status
				updTxnData.add(subStatus);//2 SubStatus
				updTxnData.add(remitAPIReqDTO.getRgtn());//3 rgtn
				
				try
				{
					//int updateResult = intgCntrl.updateTransactionStatus(updTxnData);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling updateTransactionStatus tfData : ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
				}
			}
			else
			{				
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("message") == null ? "Something went wrong. Please try after sometime." : resultMap.get("message"));
				remitAPIResDTO.setResponseData(customerList);
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		
		//select
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		
		EquitasIntegrationRequestDTO remitAPIReqDTO12 = new EquitasIntegrationRequestDTO();
		remitAPIReqDTO12.setUser_id(sendLoginIdOne);
		remitAPIReqDTO12.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		

			
			UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
			remitAPIReqDTO12.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO12.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-010"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO12.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			
			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("frmMonitoringNftFableOutRemService from txn booking 4097: ","EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.frmMonitoringNftFableOutRemService(remitAPIReqDTO12);
			Logger.log("monitor_status_outrem : " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_Single_Payout", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one :: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_Single_Payout", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
		}
		
		
		return remitAPIResDTO;
	}	
	public RemitAPIResponseDTO sendSms(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable {
	    String logname = "sendSms_service";
	    Logger.log("sendSms() method invoked. RequestDTO : " + String.valueOf(remitAPIReqDTO),
	            "EquitasIntegrationService.java", logname, null, Logger.INFO,
	            remitAPIReqDTO != null ? remitAPIReqDTO.getGroupId() : "");
 	    if (remitAPIReqDTO == null) {
	        Logger.log("Request DTO is NULL", "EquitasIntegrationService.java",
	                logname, null, Logger.CRITICAL, "");
	        throw new Exception("Request DTO cannot be null");
	    }
	    UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();

	    remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
	    remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
	    remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
	    remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

	    SiteValidations siteValidation = new SiteValidations();
	    siteValidation.initializeValidation();
	    siteValidation.setLocale("en");

	    RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
	    siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
	    siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
	    siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
	    siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

	    LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
	    ArrayList<Map<String, String>> errorList = new ArrayList<>();
	    String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());

	    if (returnErrorMessageText != null && !returnErrorMessageText.isEmpty()) {
	        StringBuilder validationErrors = new StringBuilder();
	        for (Map.Entry<String, String> entry : returnErrorMessageText.entrySet()) {
	            validationErrors.append(entry.getValue()).append("<br>");
	            Map<String, String> errorData = new HashMap<>();
	            errorData.put("field", entry.getKey());
	            errorData.put("error", entry.getValue());
	            errorList.add(errorData);
	        }

	        Logger.log("Site Validation error : " + validationErrors,
	                "EquitasIntegrationService.java", "SiteValidation", null,
	                Logger.WARNING, remitAPIReqDTO.getGroupId());

	        siteValidationRespDTO.setStatus("F");
	        siteValidationRespDTO.setErrorCode("2072");
	        siteValidationRespDTO.setErrorMessage(
	                EnvProperties.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
	        siteValidationRespDTO.setErrorList(errorList);
	        throw new SiteValidationException(siteValidationRespDTO);
	    }

	    String beneFName = "", beneLName = "", bookingDate = "", bookingDateWithoutTime = "",
	            beneMName = "", txnRefno = "", amount = "", docLinkDocReq = "", txncomments = "";
	    StringBuilder beneFullName = new StringBuilder();

	    String eventName = remitAPIReqDTO.getEventName();
	    Logger.log("EventName : " + eventName, "EquitasIntegrationService.java", logname, null,
	            Logger.DEBUG, remitAPIReqDTO.getGroupId());
	    if (eventName != null && !eventName.trim().isEmpty()) {

	        TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
	        RGUserController usrCntrl = new RGUserController();
    		EquitasIntegrationsController eqCntrl = new EquitasIntegrationsController();

	        if ("addReceiver".equals(eventName) || "modifyReceiver".equals(eventName) || "deleteReceiver".equals(eventName)) {

	            // Fetch beneficiary details using getReceiverRecords
	            ArrayList<String> userDataBene = new ArrayList<>();
	            ArrayList userDetailsBene = new ArrayList();

	            userDataBene.add(remitAPIReqDTO.getGroupId());    // 0 groupId
	            userDataBene.add(remitAPIReqDTO.getCustomerId());    // 1 login UCIC
	            userDataBene.add(remitAPIReqDTO.getNick_name());  // 2 Nick Name

	            Logger.log("Fetching receiver records for customerId : " + remitAPIReqDTO.getCustomerId(),
	                    "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	            try {
	                userDetailsBene = eqCntrl.getReceiverRecords(userDataBene);
	                Logger.log("ReceiverRecords response : " + String.valueOf(userDetailsBene),
	                        "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());

	                if (userDetailsBene != null && !userDetailsBene.isEmpty()) {
	                    String[] temp = (String[]) userDetailsBene.get(0);

 	                    beneFName = (temp.length > 0 && temp[0] != null) ? temp[0].trim() : "";
	                    beneMName = (temp.length > 1 && temp[1] != null) ? temp[1].trim() : "";
	                    beneLName = (temp.length > 2 && temp[2] != null) ? temp[2].trim() : "";

	                    if (!beneFName.isEmpty()) beneFullName.append(beneFName);
	                    if (!beneMName.isEmpty()) beneFullName.append(" ").append(beneMName);
	                    if (!beneLName.isEmpty()) beneFullName.append(" ").append(beneLName);
	                    Logger.log("Beneficiary Full Name : " + beneFullName.toString(),
	                            "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	                } else {
	                    Logger.log("No receiver records found for customerId : " + remitAPIReqDTO.getCustomerId(),
	                            "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	                }
	            } catch (Throwable t) {
	                Logger.log("Error in getReceiverRecords", "EquitasIntegrationService.java",
	                        logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	            }

	        } else {
	            // Transaction-related events: use original getTransactionDtl logic
	            ArrayList<String[]> txnData = new ArrayList<>();
	            Logger.log("Fetching transaction details for rgtn : " + remitAPIReqDTO.getRgtn(),
	                    "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	            try {
	                txnData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getRgtn());
	            } catch (Throwable t) {
	                Logger.log("Error in getTransactionDtl", "EquitasIntegrationService.java",
	                        logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	            }
	            if (txnData != null && !txnData.isEmpty()) {	                
					RGUtil.decryptRowData(txnData, 11, 12, 13, 14, 15, 18, 45);
					String[] temp = txnData.get(0);
	                Logger.log("Transaction data fetched. Array length : " + temp.length,
	                        "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
 	                txnRefno    = (temp.length > 35  && temp[35]  != null) ? temp[35].trim()  : "";

 	                amount      = ((temp.length > 25 && temp[25] != null) ? temp[25].trim() : "") + " " +
	                              ((temp.length > 23 && temp[23] != null) ? temp[23].trim() : "");
	                beneFName   = (temp.length > 11  && temp[11]  != null) ? temp[11].trim()  : "";
	                beneMName   = (temp.length > 12  && temp[12]  != null) ? temp[12].trim()  : "";
	                beneLName   = (temp.length > 13  && temp[13]  != null) ? temp[13].trim()  : "";
	                bookingDate = (temp.length > 101 && temp[101] != null) ? temp[101].trim() : "";
 	                txncomments = (temp.length > 212 && temp[212] != null) ? temp[212].trim() : "";
	                
	                
	                if (bookingDate.length() >= 10)
	                    bookingDateWithoutTime = bookingDate.substring(0, 10);

	                
	                if (!beneFName.isEmpty()) beneFullName.append(beneFName);
	                if (!beneMName.isEmpty()) beneFullName.append(" ").append(beneMName);
	                if (!beneLName.isEmpty()) beneFullName.append(" ").append(beneLName);
	                Logger.log("txnRefno : " + txnRefno + " | amount : " + amount + " | bookingDate : " + bookingDate +
	                        " | beneFullName : " + beneFullName.toString(),
	                        "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	            } else {
	                Logger.log("No transaction data found for rgtn : " + remitAPIReqDTO.getRgtn(),
	                        "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	            }
	        }

	        // Fetch User Data
	        ArrayList<String[]> senderData = usrCntrl.getSenderDetails(remitAPIReqDTO.getGroupId(), "", remitAPIReqDTO.getUserId());
	        Logger.log("Fetching sender details for userId : " + remitAPIReqDTO.getUserId(),
	                "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	        String userName = "", mobileNo = "";
	        if (senderData != null && !senderData.isEmpty()) {
	            String[] senderDetails = senderData.get(0);
	            mobileNo = senderDetails.length > 7 ? senderDetails[7] : "";

	            String firstName  = senderDetails.length > 0 ? senderDetails[0] : "";
	            String middleName = senderDetails.length > 1 ? senderDetails[1] : "";
	            String lastName   = senderDetails.length > 2 ? senderDetails[2] : "";

	            StringBuilder fullName = new StringBuilder();
 	            if (firstName  != null && !firstName.trim().isEmpty())  fullName.append(firstName.trim());
	            if (middleName != null && !middleName.trim().isEmpty()) fullName.append(" ").append(middleName.trim());
	            if (lastName   != null && !lastName.trim().isEmpty())   fullName.append(" ").append(lastName.trim());

	            userName = fullName.toString().trim();
	            Logger.log("Sender userName : " + userName + " | mobileNo : " + mobileNo,
	                    "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	        } else {
	            Logger.log("No sender data found for userId : " + remitAPIReqDTO.getUserId(),
	                    "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	        }

	        remitAPIReqDTO.setMobileNo(
	                (remitAPIReqDTO.getMobileNo() == null || remitAPIReqDTO.getMobileNo().isEmpty())
	                ? mobileNo : remitAPIReqDTO.getMobileNo());

	        // Load SMS Templates
	        String dbTemplate = "";
	        try {
	            String addReceiver       	 = EnvProperties.getPropertyValue("addReceiver") == null ? "" : EnvProperties.getPropertyValue("addReceiver");
	            String modifyReceiver    	 = EnvProperties.getPropertyValue("modifyReceiver") == null ? "" : EnvProperties.getPropertyValue("modifyReceiver");
	            String deleteReceiver    	 = EnvProperties.getPropertyValue("deleteReceiver") == null ? "" : EnvProperties.getPropertyValue("deleteReceiver");
	            String bookTransaction   	 = EnvProperties.getPropertyValue("bookTransaction") == null ? "" : EnvProperties.getPropertyValue("bookTransaction");
	            String transactionFailed  	 = EnvProperties.getPropertyValue("transactionFailed") == null ? "" : EnvProperties.getPropertyValue("transactionFailed");
	            String transactionCancelled  = EnvProperties.getPropertyValue("transactionCancelled") == null ? "" : EnvProperties.getPropertyValue("transactionCancelled");
	            String transactionRejected   = EnvProperties.getPropertyValue("transactionRejected") == null ? "" : EnvProperties.getPropertyValue("transactionRejected");
	            String amountDelivered       = EnvProperties.getPropertyValue("amountDelivered") == null ? "" : EnvProperties.getPropertyValue("amountDelivered");
	            String documentRequested     = EnvProperties.getPropertyValue("documentRequested") == null ? "" : EnvProperties.getPropertyValue("documentRequested");
	            docLinkDocReq   			 = EnvProperties.getPropertyValue("docLinkDocReq") == null ? "" : EnvProperties.getPropertyValue("docLinkDocReq");
	            Logger.log("Fetched SMS templates from EnvProperties for eventName : " + eventName,
	                    "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());

	            switch (eventName) {
	                case "addReceiver":          dbTemplate = addReceiver; break;
	                case "modifyReceiver":       dbTemplate = modifyReceiver; break;
	                case "deleteReceiver":       dbTemplate = deleteReceiver; break;
	                case "bookTransaction":      dbTemplate = bookTransaction; break;
	                case "transactionFailed":    dbTemplate = transactionFailed; break;
	                case "transactionCancelled": dbTemplate = transactionCancelled; break;
	                case "transactionRejected":  dbTemplate = transactionRejected; break;
	                case "amountDelivered":      dbTemplate = amountDelivered; break;
	                case "documentRequested":    dbTemplate = documentRequested; break;
	                default:
	                    Logger.log("No matching SMS template found for event: " + eventName,
	                            "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	                    dbTemplate = "";
	            }

	        } catch (Throwable t) {
	            Logger.log("Failed to fetch SMS template", "EquitasIntegrationService.java",
	                    logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	        }

	        if (dbTemplate != null && !dbTemplate.trim().isEmpty()) {

 	            String comment = remitAPIReqDTO.getComment() == null ? "" : remitAPIReqDTO.getComment();

	            String msg = dbTemplate
	                    .replace("{userName}", userName)
	                    .replace("{beneficiaryName}", beneFullName.toString().trim())
	                    .replace("{txnRef}", txnRefno)
	                    .replace("{amount}", amount)
	                    .replace("{docLink}", docLinkDocReq)
	            		.replace("{bookingDate}", bookingDate)
	            		.replace("{txncomments}", txncomments)
	                    .replace("{rermarks}",               comment)
	            		.replace("{bookingDateWithoutTime}",  bookingDateWithoutTime);
        				

	            remitAPIReqDTO.setRawMsg(msg);
	            Logger.log("Prepared SMS message : " + msg, "EquitasIntegrationService.java",
	                    logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
	        } else {
	            Logger.log("dbTemplate is empty, SMS message not prepared for eventName : " + eventName,
	                    "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	        }
	    } else {
	        Logger.log("EventName is null or empty, skipping SMS preparation",
	                "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	    }

	    Map<String, String> resultMap = new HashMap<>();
	    EquitasIntegrations etBankIntg = new EquitasIntegrations(); 
	    
	    Logger.log("Calling getSendSmsIntegration", "EquitasIntegrationService.java",
	            logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	    try {
	        resultMap = etBankIntg.getSendSmsIntegration(remitAPIReqDTO);
	    } catch (Throwable t) {
	        Logger.log("Error calling SMS Integration", "EquitasIntegrationService.java",
	                logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
 	        remitAPIResDTO.setStatus("F");
	        remitAPIResDTO.setErrorMessage("SMS service unavailable. Please try again later.");
	        return remitAPIResDTO;
	    }

 	    Logger.log("SEND_SMS resultMap : " + String.valueOf(resultMap),
	            "EquitasIntegrationService.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());

	    if (resultMap != null && !resultMap.isEmpty()) {

	        String apiStatus  = resultMap.getOrDefault("apiStatus", "");

	        if ("S".equalsIgnoreCase(apiStatus)) {

	            remitAPIResDTO.setStatus("S");
	            remitAPIResDTO.setMessage("Message Sent Successfully");

	            Logger.log("SMS sent successfully for groupId : " + remitAPIReqDTO.getGroupId(),
	                    "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

	        } else {

	            remitAPIResDTO.setStatus("F");
	            remitAPIResDTO.setErrorMessage("Failed to send Message");

	            Logger.log("SMS sending failed. apiStatus : " + apiStatus,
	                    "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	        }

	    } else {

	        remitAPIResDTO.setStatus("F");
	        remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");

	        Logger.log("resultMap is null or empty for groupId : " + remitAPIReqDTO.getGroupId(),
	                "EquitasIntegrationService.java", logname, null, Logger.WARNING, remitAPIReqDTO.getGroupId());
	    }

	    Logger.log("sendSms() completed. Status : " + remitAPIResDTO.getStatus(),
	            "EquitasIntegrationService.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

	    return remitAPIResDTO;
	}



	/*
	public RemitAPIResponseDTO sendSms(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "sendSms_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("mobileNo", "mobileNo", remitAPIReqDTO.getMobileNo());
		siteValidation.checkSpaceValueEntered("mobileNo", "mobileNo", remitAPIReqDTO.getMobileNo());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getSendSmsIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4004 Error in calling sendSms ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage("Message Sent Successfully");
				
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage("Failed to sent Message");
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	*/
	public RemitAPIResponseDTO newCustomerFetch360(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "NEW_CUSTOMER_FETCH360_SERVICE";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		siteValidation.checkMandatoryTxtbox("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		siteValidation.checkSpaceValueEntered("customerId", "customerId", remitAPIReqDTO.getCustomerId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getNewCustomer360InqIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling getNewCustomer360InqIntegration ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		ArrayList<Map<String,String>> userData = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				String customerId = resultMap.containsKey("customerId") ? (String)resultMap.get("customerId") : "";
				String itrCompliant = resultMap.containsKey("itrCompliant") ? (String)resultMap.get("itrCompliant") : "";
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("customerId", customerId);
				userMap.put("itrCompliant", itrCompliant);
				
				userData.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage("Successful");
				remitAPIResDTO.setResponseData(userData);
				
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setMessage("Failure");
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO customerSearchService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "customerSearchService_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getCustomerSearchIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling getCustomerSearchDetails ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			Logger.log("apiStatus isssssssss : " + resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"), "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());					
			if("S".equalsIgnoreCase(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus")))
			{
				
		//		
				try 
				{	
				JSONArray ary = new JSONArray(resultMap.get("customerDetails"));
				Logger.log("ary customerDetails Data : " + ary.length(), "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());		
				JSONObject jsonobject = null;
				EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
				Logger.log("Before For Loop : " , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
					for(int i=0; i < ary.length(); i++) 
					{
						Map<String, String> userMap = new HashMap<String, String>();
						jsonobject = ary.getJSONObject(i);					
						Logger.log("CustomerDetails jsonobject Data : " + jsonobject, "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());					
						Logger.log("Before String declaration : " , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());

						String aadhaarNo  = String.valueOf(jsonobject.get("aadhaarNo")) == null ? "" : String.valueOf(jsonobject.get("aadhaarNo"));
						String address  = String.valueOf(jsonobject.get("address")) == null ? "" : String.valueOf(jsonobject.get("address"));
						String birthDateOrDateOfIncorporation  = String.valueOf(jsonobject.get("birthDateOrDateOfIncorporation")) == null ? "" : String.valueOf(jsonobject.get("birthDateOrDateOfIncorporation"));
						String combWithdrawlBal  = String.valueOf(jsonobject.get("combWithdrawlBal")) == null ? "" : String.valueOf(jsonobject.get("combWithdrawlBal"));
						String createdOn  = String.valueOf(jsonobject.get("createdOn")) == null ? "" : String.valueOf(jsonobject.get("createdOn"));
						String customSearchResult9  = String.valueOf(jsonobject.get("customSearchResult9")) == null ? "" : String.valueOf(jsonobject.get("customSearchResult9"));
						String customerStatus  = String.valueOf(jsonobject.get("customerStatus")) == null ? "" : String.valueOf(jsonobject.get("customerStatus"));
						String customerType  = String.valueOf(jsonobject.get("customerType")) == null ? "" : String.valueOf(jsonobject.get("customerType"));
						String customerTypeDescription  = String.valueOf(jsonobject.get("customerTypeDescription")) == null ? "" : String.valueOf(jsonobject.get("customerTypeDescription"));
						String emailId  = String.valueOf(jsonobject.get("emailId")) == null ? "" : String.valueOf(jsonobject.get("emailId"));
						String empId  = String.valueOf(jsonobject.get("empId")) == null ? "" : String.valueOf(jsonobject.get("empId"));
						String fullName  = String.valueOf(jsonobject.get("fullName")) == null ? "" : String.valueOf(jsonobject.get("fullName"));
						String homeBranch  = String.valueOf(jsonobject.get("homeBranch")) == null ? "" : String.valueOf(jsonobject.get("homeBranch"));
						String homePhoneNumber  = String.valueOf(jsonobject.get("homePhoneNumber")) == null ? "" : String.valueOf(jsonobject.get("homePhoneNumber"));
						String iban  = String.valueOf(jsonobject.get("iban")) == null ? "" : String.valueOf(jsonobject.get("iban"));
						String icType  = String.valueOf(jsonobject.get("icType")) == null ? "" : String.valueOf(jsonobject.get("icType"));
						String customerId  = String.valueOf(jsonobject.get("customerId")) == null ? "" : String.valueOf(jsonobject.get("customerId"));
						String mfIcustFlg  = String.valueOf(jsonobject.get("mfIcustFlg")) == null ? "" : String.valueOf(jsonobject.get("mfIcustFlg"));
						String migCustId  = String.valueOf(jsonobject.get("migCustId")) == null ? "" : String.valueOf(jsonobject.get("migCustId"));
						String mobileNumber  = String.valueOf(jsonobject.get("mobileNumber")) == null ? "" : String.valueOf(jsonobject.get("mobileNumber"));
						String motherName  = String.valueOf(jsonobject.get("motherName")) == null ? "" : String.valueOf(jsonobject.get("motherName"));
						String mobileNoExist  = String.valueOf(jsonobject.get("mobileNoExist")) == null ? "" : String.valueOf(jsonobject.get("mobileNoExist"));
						String mobileNoExistForNoOfCustomer  = String.valueOf(jsonobject.get("mobileNoExistForNoOfCustomer")) == null ? "" : String.valueOf(jsonobject.get("mobileNoExistForNoOfCustomer"));
						String emailIdExist  = String.valueOf(jsonobject.get("emailIdExist")) == null ? "" : String.valueOf(jsonobject.get("emailIdExist"));
						String emailIdExistForNoOfCustomer  = String.valueOf(jsonobject.get("emailIdExistForNoOfCustomer")) == null ? "" : String.valueOf(jsonobject.get("emailIdExistForNoOfCustomer"));
						String nationalIdentificationCode  = String.valueOf(jsonobject.get("nationalIdentificationCode")) == null ? "" : String.valueOf(jsonobject.get("nationalIdentificationCode"));
						String lastName  = String.valueOf(jsonobject.get("lastName")) == null ? "" : String.valueOf(jsonobject.get("lastName"));
						String panNo  = String.valueOf(jsonobject.get("panNo")) == null ? "" : String.valueOf(jsonobject.get("panNo"));
						String riskCate  = String.valueOf(jsonobject.get("riskCate")) == null ? "" : String.valueOf(jsonobject.get("riskCate"));
						String shortName  = String.valueOf(jsonobject.get("shortName")) == null ? "" : String.valueOf(jsonobject.get("shortName"));
						String drivingLicense  = String.valueOf(jsonobject.get("drivingLicense")) == null ? "" : String.valueOf(jsonobject.get("drivingLicense"));
						String voterId  = String.valueOf(jsonobject.get("voterId")) == null ? "" : String.valueOf(jsonobject.get("voterId"));
						String passportNo  = String.valueOf(jsonobject.get("passportNo")) == null ? "" : String.valueOf(jsonobject.get("passportNo"));
						String entityFlag  = String.valueOf(jsonobject.get("entityFlag")) == null ? "" : String.valueOf(jsonobject.get("entityFlag"));
						String program  = String.valueOf(jsonobject.get("program")) == null ? "" : String.valueOf(jsonobject.get("program"));
						String currentStatus  = String.valueOf(jsonobject.get("currentStatus")) == null ? "" : String.valueOf(jsonobject.get("currentStatus"));
						String currentStatusDescription  = String.valueOf(jsonobject.get("currentStatusDescription")) == null ? "" : String.valueOf(jsonobject.get("currentStatusDescription"));
						String productCategory  = String.valueOf(jsonobject.get("productCategory")) == null ? "" : String.valueOf(jsonobject.get("productCategory"));
						String productCode  = String.valueOf(jsonobject.get("productCode")) == null ? "" : String.valueOf(jsonobject.get("productCode"));
						String accountId  = String.valueOf(jsonobject.get("accountId")) == null ? "" : String.valueOf(jsonobject.get("accountId"));
						String ckycrefNo  = String.valueOf(jsonobject.get("ckycrefNo")) == null ? "" : String.valueOf(jsonobject.get("ckycrefNo"));
						
						Logger.log("After String declarartion: " , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
						
						userMap.put("aadhaarNo",aadhaarNo); //0
						userMap.put("address",address); //1
						userMap.put("birthDateOrDateOfIncorporation",birthDateOrDateOfIncorporation); //2
						userMap.put("combWithdrawlBal",combWithdrawlBal); //3
						userMap.put("createdOn",createdOn); //4
						userMap.put("customSearchResult9",customSearchResult9); //5
						userMap.put("customerStatus",customerStatus); //6
						userMap.put("customerType",customerType); //7
						userMap.put("customerTypeDescription",customerTypeDescription); //8
						userMap.put("emailId",emailId); //9
						userMap.put("empId",empId); //10
						userMap.put("fullName",fullName); //11
						userMap.put("homeBranch",homeBranch); //12
						userMap.put("homePhoneNumber",homePhoneNumber); //13
						userMap.put("iban",iban); //14
						userMap.put("icType",icType); //15
						userMap.put("customerId",customerId); //16
						userMap.put("mfIcustFlg",mfIcustFlg); //17
						userMap.put("migCustId",migCustId); //18
						userMap.put("mobileNumber",mobileNumber); //19
						userMap.put("motherName",motherName); //20
						userMap.put("mobileNoExist",mobileNoExist); //21
						userMap.put("mobileNoExistForNoOfCustomer",mobileNoExistForNoOfCustomer); //22
						userMap.put("emailIdExist",emailIdExist); //23
						userMap.put("emailIdExistForNoOfCustomer",emailIdExistForNoOfCustomer); //24
						userMap.put("nationalIdentificationCode",nationalIdentificationCode); //25
						userMap.put("lastName",lastName); //26
						userMap.put("panNo",panNo); //27
						userMap.put("riskCate",riskCate); //28
						userMap.put("shortName",shortName); //29
						userMap.put("drivingLicense",drivingLicense); //30
						userMap.put("voterId",voterId); //31
						userMap.put("passportNo",passportNo); //32
						userMap.put("entityFlag",entityFlag); //33
						userMap.put("program",program); //34
						userMap.put("currentStatus",currentStatus); //35
						userMap.put("currentStatusDescription",currentStatusDescription); //36
						userMap.put("productCategory",productCategory); //37
						userMap.put("productCode",productCode); //38
						userMap.put("accountId",accountId); //39
						userMap.put("ckycrefNo",ckycrefNo); //40

						Logger.log("After putting values in userMap-- : " , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());

						
						ArrayList<String> custCheckReq = new ArrayList<String>();
						ArrayList<String> custCheckRes = new ArrayList<String>();							
						custCheckReq.add(remitAPIReqDTO.getGroupId());			//0 groupId
						custCheckReq.add(customerId);							//1 cutomerId
						Logger.log("before checkEquitasCustomerRegistration : " , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
						custCheckRes = integContrl.checkEquitasCustomerRegistration(custCheckReq);
						if(custCheckRes != null && custCheckRes.size()>0)
						{
							userMap.put("userRegStatus","Y"); //41
						}
						else
						{
							userMap.put("userRegStatus","N"); //41
						}
						Logger.log("afterr checkEquitasCustomerRegistration-->> : "+userMap.get("userRegStatus") , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());

						Logger.log("B444 Adding in userlist -- : "+userList.size() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
						userList.add(userMap);	
						Logger.log("After Adding in userlist -- : "+userList.size() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());

					}
					Logger.log("Afterrr  For Loop : ", "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
					Logger.log("Total USerList Size -->> : "+userList.size() , "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
				}
				catch (Exception e) 
				{
					Logger.log("Error in reading response customerDetails " + resultMap.get("customerDetails"), "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());	
				}
		//

				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);				
			}
			else
			{
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "Something went wrong." : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	//AML payment screening
	
	public RemitAPIResponseDTO amlNewPaymentScreeningService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "amlNewPaymentScreening_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
		UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			//remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setTranRefId("EQ" + remitAPIReqDTO.getRgtn());
			remitAPIReqDTO.setReqRefNo(referenceNo.trim());
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.amlNewPaymentScreeningIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling amlNewPaymentScreeningService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("tranRefId", resultMap.get("tranRefId") == null ? "" : resultMap.get("tranRefId")); //0
				userMap.put("reqRefNo", resultMap.get("reqRefNo") == null ? "" : resultMap.get("reqRefNo")); //0
				userMap.put("decision", resultMap.get("decision") == null ? "" : resultMap.get("decision")); //0
				userMap.put("resDateTime", resultMap.get("resDateTime") == null ? "" : resultMap.get("resDateTime")); //0
				
				remitAPIReqDTO2.setAml(resultMap.get("decision") == null ? "" : resultMap.get("decision"));
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		//select
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		

			
			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From AML amlNewPaymentScreeningService : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-007"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"AML");
			Logger.log("monitor_status_outrem amlNewPaymentScreeningService: " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one amlNewPaymentScreeningService:: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		
			
		}
		
		return remitAPIResDTO;
	}
	
	//Status
	
	public RemitAPIResponseDTO amlStatusService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "amlStatus_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
		UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
		
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			//remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
			
			remitAPIReqDTO.setReqRefNo(referenceNo.trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling  randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.amlStatusIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling amlStatusService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("tranRefId", resultMap.get("tranRefId") == null ? "" : resultMap.get("tranRefId")); //0
				userMap.put("reqRefNo", resultMap.get("reqRefNo") == null ? "" : resultMap.get("reqRefNo")); //0
				userMap.put("txnStatus", resultMap.get("txnStatus") == null ? "" : resultMap.get("txnStatus")); //0
				userMap.put("resDateTime", resultMap.get("resDateTime") == null ? "" : resultMap.get("resDateTime")); //0
				remitAPIReqDTO2.setAml(resultMap.get("txnStatus") == null ? "" : resultMap.get("txnStatus"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		//select
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="",CustLoginID="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			CustLoginID 			 = tempSender[4] == null ? "" : tempSender[4];
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		remitAPIReqDTO.setCustomerId(CustLoginID); 
		//FRM OUTREM 
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		

			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From AML status : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-008"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"AML");
			Logger.log("monitor_status_outrem status : " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one status:: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		
			
		}
		
		return remitAPIResDTO;
	}
	
	// Clousre
	
	public RemitAPIResponseDTO amlClosureService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "amlClosure_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			//remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
			remitAPIReqDTO.setReqRefNo(referenceNo.trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling amlClosureService randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.amlClosureIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling amlClosureService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("tranRefId", resultMap.get("tranRefId") == null ? "" : resultMap.get("tranRefId")); //0
				userMap.put("reqRefNo", resultMap.get("reqRefNo") == null ? "" : resultMap.get("reqRefNo")); //0
				userMap.put("closureStatus", resultMap.get("closureStatus") == null ? "" : resultMap.get("closureStatus")); //0
				userMap.put("errorDesc", resultMap.get("errorDesc") == null ? "" : resultMap.get("errorDesc")); //0
				userMap.put("resDateTime", resultMap.get("resDateTime") == null ? "" : resultMap.get("resDateTime")); //0
				
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
				remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		//select
		String sendUserIdOne ="",sendLoginIdOne ="", recvNickNameOne ="", txnRefNoOne ="";
		EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
		ArrayList<String> userDataInfo = new ArrayList<String>();
		ArrayList userDetailsInfo = new ArrayList();
		
		userDataInfo.add(remitAPIReqDTO.getGroupId()); //0 groupId
		userDataInfo.add(remitAPIReqDTO.getRgtn());	//1 rgtn 
		
		try
		{
			userDetailsInfo = intgCntrl.getUserDataInfo(userDataInfo);
			
			Logger.log("getUserDataInfo :: " + userDetailsInfo.size(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling InsertDealIdResulta", "EquitasIntegrationService.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
		}
		
			
		if(userDetailsInfo != null && userDetailsInfo.size() > 0)
		{
			String [] tempSender = (String []) userDetailsInfo.get(0);
			
			sendUserIdOne 			 = tempSender[0] == null ? "" : tempSender[0];
			sendLoginIdOne 		 	 = tempSender[1] == null ? "" : tempSender[1];
			recvNickNameOne 		 = tempSender[2] == null ? "" : tempSender[2];
			txnRefNoOne 			 = tempSender[3] == null ? "" : tempSender[3];
			
			Logger.log("sendLoginIdOne :" + sendLoginIdOne + " recvNickNameOne :: " +recvNickNameOne , "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
			 
		}
		
		remitAPIReqDTO.setUser_id(sendLoginIdOne);
		remitAPIReqDTO.setNick_name(recvNickNameOne);
		
		//FRM OUTREM 
		
		
		
		
		if ("F".equalsIgnoreCase(remitAPIResDTO.getStatus())) {		

			EquitasIntegrationRequestDTO remitAPIReqDTO2 = new EquitasIntegrationRequestDTO();
			UserDataListResponseDTO remitAPIResDTO2 = new UserDataListResponseDTO();
			
			remitAPIReqDTO2.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIReqDTO2.setRgtn(remitAPIReqDTO.getRgtn());
			remitAPIReqDTO2.setCustomerId(remitAPIReqDTO.getCustomerId());
			remitAPIReqDTO2.setIpAddress(remitAPIReqDTO.getIpAddress());
			Logger.log("From amlClosureService : " + remitAPIReqDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
			if ("F".equals(remitAPIResDTO.getStatus())) {

				remitAPIReqDTO2.setError_code(
			    		remitAPIResDTO.getErrorCode() == null || remitAPIResDTO.getErrorCode().trim().isEmpty()
			                    ? "ERR-009"
			                    : remitAPIResDTO.getErrorCode()
			    );

				remitAPIReqDTO2.setError_Desc(
			    		remitAPIResDTO.getErrorMessage() == null || remitAPIResDTO.getErrorMessage().trim().isEmpty()
			                    ? "Unable to process the request at the moment."
			                    : remitAPIResDTO.getErrorMessage()
			    );
			}
			remitAPIReqDTO2.setSucc_fail_Flg("F".equals(remitAPIResDTO.getStatus()) ? "F" : "S");

			EquitasIntegrationService equitService = new EquitasIntegrationService();
			Logger.log("afterTxnFrmMonitoringNftFableOutRemService from : " + logname,"EquitasIntegrationService.java", "FRMMonitoring", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			remitAPIResDTO2 =  (UserDataListResponseDTO)equitService.afterTxnFrmMonitoringNftFableOutRemService(remitAPIReqDTO2,"AML");
			Logger.log("monitor_status_outrem amlClosureService: " + remitAPIResDTO2,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());
										   
			String monitor_status_outrem_one = "";
			ArrayList<?> responseData = remitAPIResDTO2.getResponseData();

			if (responseData != null && !responseData.isEmpty()) {

				Map<String, String> userMap = (Map<String, String>) responseData.get(0);
				monitor_status_outrem_one = userMap.getOrDefault("monitor_status", "");
				Logger.log("monitor_status_outrem_one amlClosureService:: " + monitor_status_outrem_one,"EquitasIntegrationService.java", "API_Outrem_holdMarking", null, Logger.INFO,remitAPIReqDTO.getGroupId());

			}
			
		
			
		}
		
		
		return remitAPIResDTO;
	}
	
	//FRM Monitor RR
	
	public RemitAPIResponseDTO frmMonitoringNftFableRemRegService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "frmMonitoringNftFableRemReg_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.frmMonitoringNftFableRemRegIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling frmMonitoringNftFableRemRegService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			Map<String, String> userMap = new HashMap<String, String>();
				
			userMap.put("monitor_status", resultMap.get("monitor_status") == null ? "" : resultMap.get("monitor_status")); 
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	
	//FRM Monitor Login
	
		public RemitAPIResponseDTO frmMonitoringNftFableLoginService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
		{
			String logname = "frmMonitoringNftFableLogin_service";
			UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
	        RGUserController usrCntrl = new RGUserController();

			remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
			remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
			remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
			remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

			// SiteValidation
			RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
			SiteValidations siteValidation = new SiteValidations();
			siteValidation.initializeValidation();
			siteValidation.setLocale("en");
			siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
			siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
			siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
			siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
			
			LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
			ArrayList<Map<String, String>> errorList = new ArrayList<>();
			String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
			
			if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
				String validationErrors = "";
				Iterator it = returnErrorMessageText.entrySet().iterator();
				while (it.hasNext()) {

					Map.Entry pairs = (Map.Entry) it.next();
					validationErrors = validationErrors + pairs.getValue() + "<br>";

					Map<String, String> errorData = new HashMap<String, String>();
					errorData.put("field", (String) pairs.getKey());
					errorData.put("error", (String) pairs.getValue());

					errorList.add(errorData);
				}

				Logger.log("Site Validation   error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
						"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		String userId = usrCntrl.getUserId(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getCustomerId());
	    Logger.log("userId: " + userId,"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

		remitAPIReqDTO.setUserId(userId);
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.frmMonitoringNftFableLoginIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling  frmMonitoringNftFableLoginService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Logger.log("Channel ID IN Login service ::" + remitAPIReqDTO.getChannelId(), "EquitasIntegrationService.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			Map<String, String> userMap = new HashMap<String, String>();
				
			userMap.put("monitor_status", resultMap.get("monitor_status") == null ? "" : resultMap.get("monitor_status")); 
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	
	//FRM Monitor Bene Reg 3rd
	
	public RemitAPIResponseDTO frmMonitoringNftFableBeneRegService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "frmMonitoringNftFableBeneReg_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		remitAPIReqDTO.setChannelId(remitAPIReqDTO.getChannelId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation   error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.frmMonitoringNftFableBeneRegIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling  frmMonitoringNftFableBeneRegService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			
			Map<String, String> userMap = new HashMap<String, String>();
			
			userMap.put("monitor_status", resultMap.get("monitor_status") == null ? "" : resultMap.get("monitor_status")); //0
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went  wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	//FRM Monitor OutRem
	
	public RemitAPIResponseDTO frmMonitoringNftFableOutRemService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "frmMonitoringNftFableOutRem_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		Logger.log("getCust_id : from txn " + remitAPIReqDTO.getCust_id()+"\n"+
				remitAPIReqDTO, "EquitasIntegrationService.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());

		try 
		{
			resultMap = etBankIntg.frmMonitoringNftFableOutRemIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling frmMonitoringNftFableRemRegService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			
			Map<String, String> userMap = new HashMap<String, String>();
			
			userMap.put("monitor_status", resultMap.get("monitor_status") == null ? "" : resultMap.get("monitor_status")); //0
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	//FRM Preventive Reg
	
	//FRM Monitor OutRem
	
	public RemitAPIResponseDTO afterTxnFrmMonitoringNftFableOutRemService(EquitasIntegrationRequestDTO remitAPIReqDTO, String apiType) throws Throwable 
	{
		String logname = "frmMonitoringNftFableOutRem_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		EquitasIntegrationService equitService = new EquitasIntegrationService();
		UserDataListResponseDTO remitAPIResDTO1 = (UserDataListResponseDTO) equitService.fetch360Data(remitAPIReqDTO);
		EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
		
		ArrayList<?> responseData360 = remitAPIResDTO1.getResponseData();
		Logger.log("responseDataOne :: " + responseData360, "API_Transactions.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());

		String userMapForRegUserStr = "",userMapForRegPersonalUserStr = "", addressLine1 ="", addressLine2 ="", addressLine3 ="";
 
		if (responseData360 != null && !responseData360.isEmpty()) {
		    Map<String, String> userMapForRegUser = (Map<String, String>) responseData360.get(0);
		    userMapForRegUserStr = userMapForRegUser.getOrDefault("customerAccountDetails", "");
			userMapForRegPersonalUserStr = userMapForRegUser.getOrDefault("customerResponse", "");
		    Logger.log("fetch360 Data before afterTxnFrmMonitoringNftFableOutRemIntegration  : " + userMapForRegUserStr, "API_Transactions.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		}

		// Parse account open date
		String dateAcctOpen = "";
		try {
		    JSONObject customerAccountDetailsJson = new JSONObject(userMapForRegUserStr);
		    JSONArray accountDetails = customerAccountDetailsJson.getJSONArray("accountDetails");
 
		    if (accountDetails.length() > 0) {
		        JSONObject firstAccount = accountDetails.getJSONObject(0);
		        dateAcctOpen = firstAccount.optString("datAcctOpen", "");
		        
		        String isVintageCustomer = isAccountOpenWithinOneYear(dateAcctOpen);
		        // Y = within 1 year, N = more than 1 year

		        ArrayList<String> custReqData = new ArrayList<String>();
		        custReqData.add(remitAPIReqDTO.getGroupId());   // 0 groupId
		        custReqData.add("");                            // 1 itrCompliant (optional)
		        custReqData.add(remitAPIReqDTO.getCustomerId()); // 2 customerId
		        custReqData.add(isVintageCustomer);             // 3 IsVintageCustomer (Y/N)

		        try {
		            int updateResult = integContrl.updateEquitasCustDetails(custReqData);
		        } catch (Throwable t) {
		            Logger.log("Error while calling updateEquitasCustDetails : " + custReqData, "EquitasIntegrations.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		        }
		    }
		} catch (Exception e) {
		    Logger.log("Error parsing account details: " + e.getMessage(),"EquitasIntegrations.java", logname, e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		Logger.log("Transactions Preventive dateAcctOpen  :: " + dateAcctOpen, "API_Transactions.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		String formattedAcctOpenDate = "";

        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyyMMdd");

            SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss.SSS");

            Date date = inputFormat.parse(dateAcctOpen);
            formattedAcctOpenDate = outputFormat.format(date);

        } catch (Exception e) {
            Logger.log("Acct Open Date conversion error","User.java", "User", e, Logger.CRITICAL);
        }
        remitAPIReqDTO.setAcct_open_date(formattedAcctOpenDate); 
		
		//remitAPIReqDTO.setAcct_open_date(dateAcctOpen);
		
		try {
		    JSONObject json = new JSONObject(userMapForRegPersonalUserStr);
		    JSONObject address = json.optJSONObject("customerBasicInquiry")
		                             .optJSONObject("customerAddress");

		    if (address != null) {
		        String line1 = address.optString("line1", "").trim();
		        String line2 = address.optString("line2", "").trim();
		        String line3 = address.optString("line3", "").trim();

		        remitAPIReqDTO.setSender_address1(line2.isEmpty() ? line1 : line1 + " " + line2);
		        remitAPIReqDTO.setSender_address2(line3);
		    }
		} catch (JSONException e) {
 		    Logger.log("Error parsing JSONException: " + e.getMessage(), "API_Transactions.java", logname, e, Logger.CRITICAL, remitAPIReqDTO.getGroupId());

		}
 
		// Fetch transaction details
		ArrayList<String[]> txnDtlData = new ArrayList<>();
		try {
		    TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
		    txnDtlData = txnQueryCntrl.getTransactionDtl(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getUserId(), remitAPIReqDTO.getRgtn());
		} catch (Throwable t) {
		    Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for rgtn in afterTxnFrmMonitoringNftFableOutRemService : " + remitAPIReqDTO.getRgtn(),
		            "API_Transactions.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		String senderUserId = "",sendAccId="",recvNickeName="";
		if (txnDtlData != null && !txnDtlData.isEmpty()) {
		    RGUtil.decryptRowData(txnDtlData, 11, 12, 13, 14, 15, 18, 45);
		    String[] temp = txnDtlData.get(0);

		    if (remitAPIReqDTO.getUserId() == null || remitAPIReqDTO.getUserId().isEmpty()) {
		        remitAPIReqDTO.setUserId("0");
		    }

		    remitAPIReqDTO.setReceiving_amount(temp[23] != null ? temp[23] : "");
		    remitAPIReqDTO.setSender_bank_branch(temp[46] != null ? temp[46] : "");
		    remitAPIReqDTO.setCust_id(remitAPIReqDTO.getCustomerId());
		    remitAPIReqDTO.setCust_ID(remitAPIReqDTO.getCustomerId()); 
		    remitAPIReqDTO.setIpAddress(remitAPIReqDTO.getIpAddress());
		    senderUserId = temp[53] != null ? temp[53] : "";
		    sendAccId    =temp[74] != null ? temp[74] : "";		     
		    remitAPIReqDTO.setNick_name(temp[10] != null ? temp[10] : "");
		    Logger.log("before apiType :: " + apiType
		            + "\n Receiving_amount :: " + temp[23]
		            + "\n sendAccId :: " + sendAccId
		            + "\n setSender_bank_branch " + temp[46]
		            + " remitAPIReqDTO.getIpAddress() :: " + remitAPIReqDTO.getIpAddress()
		            + "\n remitAPIReqDTO------->" + remitAPIReqDTO,
		            "API_Transactions.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		}
		  Logger.log("After setting apiType :: " + apiType		           
		            + "\n sendAccId :: " + sendAccId		            
		            + " remitAPIReqDTO.getIpAddress() :: " + remitAPIReqDTO.getIpAddress()
		            + "\n remitAPIReqDTO------->" + remitAPIReqDTO,
		            "API_Transactions.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
		  
		  ArrayList senderAccDtl = new ArrayList();
			try
			{
				AccountController accCntrl = new AccountController();  
				senderAccDtl = accCntrl.getSenderAccountData(remitAPIReqDTO.getGroupId(), senderUserId,sendAccId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getSenderAccountData in  "+logname, "API_Transactions.java", logname, t, Logger.CRITICAL,remitAPIReqDTO.getGroupId());
			}
			
			if(null != senderAccDtl && senderAccDtl.size() >0)
			{
				String [] temp	= (String [])senderAccDtl.get(0);
				remitAPIReqDTO.setSender_bank_account_number(temp[11]);
				remitAPIReqDTO.setSender_bank_branch(temp[24]);	
				remitAPIReqDTO.setAvl_bal(temp[40]);
			} 
			
			try {
 				ArrayList data = integContrl.getMakerCheckerRecord(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getCustomerId(), remitAPIReqDTO.getRgtn());
				
				Logger.log(data != null && data.size() > 0 ? "Record Found | MakerStatus: " + ((String[]) data.get(0))[5] + " | CheckerStatus: " + ((String[]) data.get(0))[7] : "No Record Found | CustId: " + remitAPIReqDTO.getCustomerId() + " | RGTN: " + remitAPIReqDTO.getRgtn(), "TxnProcessor.java", "CheckerValidation", null, data != null && data.size() > 0 ? Logger.INFO : Logger.INFO, remitAPIReqDTO.getGroupId());

				if(data != null && data.size() > 0)
				{
				    String[] row = (String[]) data.get(0);

				    String makerStatus   = row[5];
				    String checkerStatus = row[7];
				    
				    remitAPIReqDTO.setMaker(makerStatus);
				    remitAPIReqDTO.setChecker(checkerStatus);
				}

	        } catch (Throwable t) {
	            Logger.log("Error while calling getMakerCheckerRecord : ", "EquitasIntegrations.java", logname, t,Logger.CRITICAL, remitAPIReqDTO.getGroupId());
	        } 
		// Call Equitas integration Monitoring 
		Map<String, String> resultMap = new HashMap<>();
		try {
		    EquitasIntegrations etBankIntg = new EquitasIntegrations();
		    resultMap = etBankIntg.afterTxnFrmMonitoringNftFableOutRemIntegration(remitAPIReqDTO, apiType, senderUserId);
		} catch (Throwable t) {
		    Logger.log("4001 Error in calling frmMonitoringNftFableRemRegService",
		            "EquitasIntegrationService.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		 
		if (resultMap != null && !resultMap.isEmpty()) {
		    Map<String, String> userMap = new HashMap<>();
		    userMap.put("monitor_status", resultMap.getOrDefault("monitor_status", ""));

		    ArrayList<Map<String, String>> userList = new ArrayList<>();
		    userList.add(userMap);

		    remitAPIResDTO.setStatus("S");
		    remitAPIResDTO.setMessage(resultMap.getOrDefault("apiStatus", ""));
		    remitAPIResDTO.setResponseData(userList);
		} else {
		 
			Logger.log("4001 Error in calling afterTxnFrmMonitoringNftFableOutRemIntegration :: ", "API_Transactions.java", logname, null, Logger.INFO, remitAPIReqDTO.getGroupId());
 
		    remitAPIResDTO.setStatus("F");
		    remitAPIResDTO.setErrorMessage("Service temporarily unavailable. Please contact support.");
		}
 
		return remitAPIResDTO;
	}
	
	//FRM Preventive Reg
	
	public RemitAPIResponseDTO frmPreventiveNftFableRemRegService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "frmPreventiveNftFableRemReg_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.frmPreventiveNftFableRemRegIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling frmPreventiveNftFableRemRegService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			Map<String, String> userMap = new HashMap<String, String>();
				
			userMap.put("preventive_status", resultMap.get("preventive_status") == null ? "" : resultMap.get("preventive_status")); 
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	//FRM Preventive Login
	
	public RemitAPIResponseDTO frmPreventiveNftFableLoginService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "frmPreventiveNftFableLogin_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
        RGUserController usrCntrl = new RGUserController();

		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		 
		String userId = usrCntrl.getUserId(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getCustomerId());
	    Logger.log("userId: " + userId,"EquitasIntegrationService.java", logname, null, remitAPIReqDTO.getGroupId());

		remitAPIReqDTO.setUserId(userId);
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.frmPreventiveNftFableLoginIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling frmPreventiveNftFableLoginService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			Map<String, String> userMap = new HashMap<String, String>();
				
			userMap.put("preventive_status", resultMap.get("preventive_status") == null ? "" : resultMap.get("preventive_status")); 
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	// FRM Preventive Bene Reg
	
	public RemitAPIResponseDTO frmPreventiveNftFableBeneRegService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "frmPreventiveNftFableBeneReg_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		remitAPIReqDTO.setChannelId(remitAPIReqDTO.getChannelId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation   error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.frmPreventiveNftFableBeneRegIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling  frmPreventiveNftFableBeneRegService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			
			Map<String, String> userMap = new HashMap<String, String>();
			
			userMap.put("preventive_status", resultMap.get("preventive_status") == null ? "" : resultMap.get("preventive_status")); //0
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);	
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went  wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	//FRM Preventive Outrem
	
	public RemitAPIResponseDTO frmPreventiveNftFableOutRemService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "frmPreventiveNftFableOutRem_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		Logger.log("frmPreventiveNftFableOutRemService req :" +remitAPIReqDTO, "EquitasIntegrations.java", logname, null, Logger.DEBUG,remitAPIReqDTO.getGroupId());

		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation  error for Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		
		Map<String, String> resultMap = new HashMap<String, String>();		 
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		Logger.log("remitAPIReqDTO in frmPreventiveNftFableOutRemService call :2: " + remitAPIReqDTO , "API_Transactions.java", logname, null, Logger.INFO,remitAPIReqDTO.getGroupId());

		try 
		{
			resultMap = etBankIntg.frmPreventiveNftFableOutRemIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4001 Error in calling frmPreventiveNftFableOutRemService ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		ArrayList<Map<String,String>> userList = new ArrayList<>();
		
		if(null != resultMap && resultMap.size() > 0)
		{
			Map<String, String> userMap = new HashMap<String, String>();
				
			userMap.put("preventive_status", resultMap.get("preventive_status") == null ? "" : resultMap.get("preventive_status")); //0
			userList.add(userMap);
			
			remitAPIResDTO.setStatus("S");
			remitAPIResDTO.setMessage(resultMap.get("apiStatus") == null ? "" : resultMap.get("apiStatus"));
			remitAPIResDTO.setResponseData(userList);				
			
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	
	//LRS TCS
	
	public RemitAPIResponseDTO lrsTcsService(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "lrsTcs_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for  Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		
		if("".equals(remitAPIReqDTO.getUserId() == null ? "" : remitAPIReqDTO.getUserId()))
			remitAPIReqDTO.setUserId("0");
		
		try
		{
			String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(Calendar.getInstance().getTime());			
			String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10);
			
			String referenceNo = timeStamp+uuid;
			
			remitAPIReqDTO.setExternalReferenceId(referenceNo.trim());	
			
			remitAPIReqDTO.setReqBranchId(UUID.randomUUID().toString().replaceAll("-", "").trim());
		}
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling randomAlphanumeric ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}
		
		Map<String, String> resultMap = new HashMap<String, String>();		
		EquitasIntegrations etBankIntg = new EquitasIntegrations();
		
		try 
		{
			resultMap = etBankIntg.getLrsTcsIntegration(remitAPIReqDTO);
		} 
		catch(Throwable t)
		{	
			Logger.log("4003 Error in calling dealBook ", "EquitasIntegrationService.java",logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
		}

		if(null != resultMap && resultMap.size() > 0)
		{
			Logger.log("1436 apiStatus EquitasIntegrationService : " + resultMap.get("status") , "API_Integrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
			if("SUCCESS".equalsIgnoreCase(resultMap.get("status") == null ? "" : resultMap.get("status")))
			{
				ArrayList<Map<String,String>> userList = new ArrayList<>();
				
				Map<String, String> userMap = new HashMap<String, String>();
				
				userMap.put("isOverriden", resultMap.get("isOverriden") == null ? "" : resultMap.get("isOverriden"));
				userMap.put("spReturnValue", resultMap.get("spReturnValue") == null ? "" : resultMap.get("spReturnValue"));
				userMap.put("externalReferenceNo", resultMap.get("externalReferenceNo") == null ? "" : resultMap.get("externalReferenceNo"));
				userMap.put("isServiceChargeApplied", resultMap.get("isServiceChargeApplied") == null ? "" : resultMap.get("isServiceChargeApplied"));
				userMap.put("status", resultMap.get("status") == null ? "" : resultMap.get("status"));
				userMap.put("FCYHangeHandlingApplied", resultMap.get("FCYHangeHandlingApplied") == null ? "" : resultMap.get("FCYHangeHandlingApplied"));
				userMap.put("replyCode", resultMap.get("replyCode") == null ? "" : resultMap.get("replyCode"));
				userMap.put("postingDate", resultMap.get("postingDate") == null ? "" : resultMap.get("postingDate"));
				userMap.put("custID", resultMap.get("custID") == null ? "" : resultMap.get("custID"));
				userMap.put("refCustItNum", resultMap.get("refCustItNum") == null ? "" : resultMap.get("refCustItNum"));
				userMap.put("datRequest", resultMap.get("datRequest") == null ? "" : resultMap.get("datRequest"));
				userMap.put("txnAmount", resultMap.get("txnAmount") == null ? "" : resultMap.get("txnAmount"));
				userMap.put("tcnCcy", resultMap.get("tcnCcy") == null ? "" : resultMap.get("tcnCcy"));
				userMap.put("tcsApplicability", resultMap.get("tcsApplicability") == null ? "" : resultMap.get("tcsApplicability"));
				userMap.put("tcsAmountINR", resultMap.get("tcsAmountINR") == null ? "" : resultMap.get("tcsAmountINR"));
				userMap.put("tcsRate", resultMap.get("tcsRate") == null ? "" : resultMap.get("tcsRate"));
				userMap.put("tcsUtilisedAmountINR", resultMap.get("tcsUtilisedAmountINR") == null ? "" : resultMap.get("tcsUtilisedAmountINR"));
				userMap.put("tcsUtilisedAmountUSD", resultMap.get("tcsUtilisedAmountUSD") == null ? "" : resultMap.get("tcsUtilisedAmountUSD"));
				userMap.put("lrsUtilisedAmountUSD", resultMap.get("lrsUtilisedAmountUSD") == null ? "" : resultMap.get("lrsUtilisedAmountUSD"));
				userMap.put("lrsThreshold", resultMap.get("lrsThreshold") == null ? "" : resultMap.get("lrsThreshold"));
				userMap.put("lrstxnStatus", resultMap.get("lrstxnStatus") == null ? "" : resultMap.get("lrstxnStatus"));
				
				userList.add(userMap);
				
				remitAPIResDTO.setStatus("S");
				remitAPIResDTO.setMessage(resultMap.get("status") == null ? "" : resultMap.get("status"));
				remitAPIResDTO.setResponseData(userList);
				
				Logger.log("1458 isOverriden  EquitasIntegrationService : " + resultMap.get("isOverriden") , "API_Integrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
				
			}
			else
			{
				Logger.log("1458 apiStatus EquitasIntegrationService : " + resultMap.get("status") , "API_Integrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
				remitAPIResDTO.setStatus("F");
				remitAPIResDTO.setErrorMessage(resultMap.get("error") == null ? "" : resultMap.get("error"));
			}
		}
		else
		{
			remitAPIResDTO.setStatus("F");
			remitAPIResDTO.setErrorMessage("Something went wrong. Please try again later.");
		}
		
		return remitAPIResDTO;
	}
	
	public RemitAPIResponseDTO customerAacountvalidation(EquitasIntegrationRequestDTO remitAPIReqDTO) throws Throwable 
	{
		String logname = "customerAacountvalidation_service";
		UserDataListResponseDTO remitAPIResDTO = new UserDataListResponseDTO();
		EquitasIntegrationsController integContrl = new EquitasIntegrationsController();
		
		remitAPIResDTO.setRequestId(remitAPIReqDTO.getRequestId());
		remitAPIResDTO.setResponseType(remitAPIReqDTO.getRequestType());
		remitAPIResDTO.setGroupId(remitAPIReqDTO.getGroupId());
		remitAPIResDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());

		// SiteValidation
		RemitAPIResponseDTO siteValidationRespDTO = new RemitAPIResponseDTO();
		SiteValidations siteValidation = new SiteValidations();
		siteValidation.initializeValidation();
		siteValidation.setLocale("en");
		siteValidationRespDTO.setRequestId(remitAPIReqDTO.getRequestId());
		siteValidationRespDTO.setResponseType(remitAPIReqDTO.getRequestType());
		siteValidationRespDTO.setGroupId(remitAPIReqDTO.getGroupId());
		siteValidationRespDTO.setResponseId(remitAPIReqDTO.getRemitRequestId());
		
		//siteValidation.checkMandatoryTxtbox("nick_name", "label.common.nick_name", remitAPIReqDTO.getNick_name());
  		//siteValidation.checkSpaceValueEntered("nick_name", "label.common.nick_name",remitAPIReqDTO.getNick_name());
		//siteValidation.checkMandatoryTxtbox("senderAccountId", "label.common.senderAccountId", remitAPIReqDTO.getSenderAccountId());

		
		LinkedHashMap<String, String> returnErrorMessageText = siteValidation.returnErrorMessageText();
		ArrayList<Map<String, String>> errorList = new ArrayList<>();
		String language = SQLRepository.getDBLanguage(remitAPIReqDTO.getGroupId());
		
		if (returnErrorMessageText != null && returnErrorMessageText.size() > 0) {
			String validationErrors = "";
			Iterator it = returnErrorMessageText.entrySet().iterator();
			while (it.hasNext()) {

				Map.Entry pairs = (Map.Entry) it.next();
				validationErrors = validationErrors + pairs.getValue() + "<br>";

				Map<String, String> errorData = new HashMap<String, String>();
				errorData.put("field", (String) pairs.getKey());
				errorData.put("error", (String) pairs.getValue());

				errorList.add(errorData);
			}

			Logger.log("Site Validation error for  Group ID \n Error : : " + validationErrors, "EquitasIntegrationService.java",
					"SiteValidation", null, Logger.WARNING, remitAPIReqDTO.getGroupId());

			siteValidationRespDTO.setStatus("F");
			siteValidationRespDTO.setErrorCode("2072");
			siteValidationRespDTO.setErrorMessage(EnvProperties
					.getMessage("message.sitevalidation.fail_" + remitAPIReqDTO.getGroupId(), language));
			siteValidationRespDTO.setErrorList(errorList);
			throw new SiteValidationException(siteValidationRespDTO);
		}
		// SiteValidation
		 
			
			ArrayList<String> requestData = new ArrayList<>();
			ArrayList<String[]> result = new ArrayList<>();
			EquitasIntegrationsController intgCntrl = new EquitasIntegrationsController();
			com.api.remitGuru.web.controller.AccountController accCntrl = new com.api.remitGuru.web.controller.AccountController();
 
			String accountHolder = "", receiverNickName = "", receiverFirstName = "",
			       receiverBankAccountNumber = "", receiverMiddleName = "", receiverLastName = "",customerAccType="";
 
			 
			try {
			    result = accCntrl.getSenderAccountData(remitAPIReqDTO.getGroupId(), remitAPIReqDTO.getUserId(),	 remitAPIReqDTO.getSenderAccountId() );
			} catch (Throwable t) {
			    Logger.log("4003 Error in getSenderAccountData", "API_Account.java", "AccountEP", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			 
			if (!result.isEmpty() && result.get(0) != null) {
			    String[] temp = result.get(0);
			    accountHolder = Optional.ofNullable(temp[9]).orElse("");
			    customerAccType = Optional.ofNullable(temp[43]).orElse("");
			}

			 
			ArrayList<String> userDataBene = new ArrayList<>();
			userDataBene.add(remitAPIReqDTO.getGroupId());     // 0: groupId
			userDataBene.add(remitAPIReqDTO.getCust_ID());     // 1: login UCIC
			userDataBene.add(remitAPIReqDTO.getNick_name());   // 2: Nick Name

			List<String[]> userDetailsBene = new ArrayList<>();
			try {
			    userDetailsBene = intgCntrl.getReceiverRecords(userDataBene);
			    Logger.log("getReceiverRecords Size: " + userDetailsBene.size(), "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
			} catch (Throwable t) {
			    Logger.log("Error while calling getReceiverRecords", "EquitasIntegrations.java", logname, t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			}

			 
			if (!userDetailsBene.isEmpty() && userDetailsBene.get(0) != null) {
			    String[] tempBene = userDetailsBene.get(0);

			    receiverNickName           = Optional.ofNullable(tempBene[0]).orElse("");
			    receiverFirstName          = Optional.ofNullable(tempBene[1]).orElse("");
			    receiverMiddleName         = Optional.ofNullable(tempBene[2]).orElse("");
			    receiverLastName           = Optional.ofNullable(tempBene[3]).orElse("");
			    receiverBankAccountNumber  = Optional.ofNullable(tempBene[5]).orElse("");

			    Logger.log("receiverNickName: " + receiverNickName, "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
			}
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
 
			  
			String accountRelationship = customerAccType; // e.g., "AUS" or "MPH"
 			String customerType = remitAPIReqDTO.getCust_type(); // e.g., "P", "WMN", etc.

			// Decrypted and cleaned names
			receiverFirstName = encDec.decryptString(receiverFirstName != null ? receiverFirstName : "");
			receiverMiddleName = encDec.decryptString(receiverMiddleName != null ? receiverMiddleName : "");
			receiverLastName = encDec.decryptString(receiverLastName != null ? receiverLastName : "");

			// Map full-form customer type to short code
			Map<String, String> customerTypeMap = new HashMap<>();
			customerTypeMap.put("Super Senior Citizen", "SS");
			customerTypeMap.put("Senior Citizen", "S");
			customerTypeMap.put("Women Proprietor", "WMN");
			customerTypeMap.put("Individual", "I");
			customerTypeMap.put("Proprietor", "P");
			customerTypeMap.put("Foreigners", "F");
			customerTypeMap.put("Non-Resident Individual", "NRI");

			// Convert incoming full form to short code
			String customerTypeCode = customerTypeMap.getOrDefault(customerType, "").toUpperCase();
			//String receiverFullName = (receiverFirstName + " " + receiverMiddleName + " " + receiverLastName)
                 //   .trim().replaceAll(" +", " ");
			
			Logger.log("receiverFirstName: " + receiverFirstName + "\n receiverMiddleName : " + receiverMiddleName + "\n receiverLastName : " + receiverLastName, "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
			String receiverFullName = "";

	        if (receiverFirstName != null && !receiverFirstName.trim().isEmpty()) {
	            receiverFullName = receiverFirstName.trim();
	        }

	        if (receiverMiddleName != null && !receiverMiddleName.trim().isEmpty()) {
	            receiverFullName += (receiverFullName.isEmpty() ? "" : " ") + receiverMiddleName.trim();
	        }

	        if (receiverLastName != null && !receiverLastName.trim().isEmpty()) {
	            receiverFullName += (receiverFullName.isEmpty() ? "" : " ") + receiverLastName.trim();
	        }
	        
	        Logger.log("receiverFullName: " + receiverFullName, "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());

	         String cleanedReceiverFullName = receiverFullName.toUpperCase();
			
			String cleanedAccountHolder = (accountHolder != null ? accountHolder : "").trim().toUpperCase();
		    Logger.log("cleanedAccountHolder: " + cleanedAccountHolder, "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());

		    Logger.log("cleanedReceiverFullName: " + cleanedReceiverFullName, "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
		    
			// Allowed types for AUS and MPH
			Set<String> allowedCustomerTypes = new HashSet<>(Arrays.asList("P", "WMN"));

			if ("AUS".equalsIgnoreCase(accountRelationship) || "MPH".equalsIgnoreCase(accountRelationship)) {

			    boolean isNameMatch = cleanedAccountHolder.equals(cleanedReceiverFullName);
 
			    if (!isNameMatch) {
			        remitAPIResDTO.setStatus("F");
			        remitAPIResDTO.setErrorMessage("Sender account holder name does not match the receiver's name.");
			    } else if (!allowedCustomerTypes.contains(customerTypeCode)) {
			        remitAPIResDTO.setStatus("F");
			        remitAPIResDTO.setErrorMessage("Customer type '" + customerType + "' not allowed for " + accountRelationship + ". Allowed types: P, WMN");
			    } else {
			        Logger.log(accountRelationship + " validation passed", "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
			        remitAPIResDTO.setStatus("S");
			        remitAPIResDTO.setMessage(accountRelationship + " validation passed.");
			    }
 
			} else {
				Logger.log("Validation Not Applicable for "+accountRelationship, "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
		        remitAPIResDTO.setStatus("S");
		        remitAPIResDTO.setMessage("Validation Not Applicable");
			}
			
			Logger.log("Validation Not Applicable for "+accountRelationship, "EquitasIntegrations.java", logname, null, Logger.DEBUG, remitAPIReqDTO.getGroupId());
	        remitAPIResDTO.setStatus("S");
	        remitAPIResDTO.setMessage("Validation Not Applicable");
	        
		 return remitAPIResDTO;
 
	}
	private String isAccountOpenWithinOneYear(String datAcctOpen) {

	    if (datAcctOpen == null || datAcctOpen.trim().isEmpty()) {
	        return "N";
	    }

	    try {
	        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	        sdf.setLenient(false);

	        Date acctOpenDate = sdf.parse(datAcctOpen);
	        Date today = new Date();

	        long diffInMillis = today.getTime() - acctOpenDate.getTime();
	        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);

	        return (diffInDays < 365) ? "Y" : "N";

	    } catch (Exception e) {
	        return "N"; // fallback
	    }
	}
	
	private static String limit35(String value) {
	    return value == null ? "" : (value.length() > 35 ? value.substring(0, 35) : value);
	}

}
